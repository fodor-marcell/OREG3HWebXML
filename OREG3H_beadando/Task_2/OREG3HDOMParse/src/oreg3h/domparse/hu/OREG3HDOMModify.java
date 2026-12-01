package oreg3h.domparse.hu;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

public class OREG3HDOMModify {
    public static void main(String[] args) {
        File xmlFile = new File(args.length > 0 ? args[0] : "../../Task_1/XML/OREG3H_XML.xml");

        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));

            // Az XML dokumentum beolvasása és a DOM-fa létrehozása.
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            document.getDocumentElement().normalize();

            System.out.println("================================================================");
            System.out.println("2.3. ADATMÓDOSÍTÁS – ÁLLATKERTI NYILVÁNTARTÁS");
            System.out.println("================================================================");
            int changes = 0;

            // a.) A Nagymacska-karám férőhelyének módosítása.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("a.) Karám férőhelyének növelése");
            System.out.println("----------------------------------------------------------------");
            NodeList pens = document.getElementsByTagName("karam");
            for (int i = 0; i < pens.getLength(); i++) {
                Element pen = (Element) pens.item(i);
                if ("1".equals(pen.getAttribute("karam_id"))) {
                    NodeList children = pen.getChildNodes();
                    for (int j = 0; j < children.getLength(); j++) {
                        Node node = children.item(j);
                        if (node.getNodeType() == Node.ELEMENT_NODE && "ferohely".equals(node.getNodeName())) {
                            Element element = (Element) node;
                            System.out.println("  Karám: " + getSingleChildText(pen, "nev"));
                            System.out.println("  Módosítás előtt: " + element.getTextContent() + " db");
                            element.setTextContent("15");
                            System.out.println("  Módosítás után: " + element.getTextContent() + " db");
                            changes++;
                        }
                    }
                }
            }

            // b.) Új többértékű jellemző hozzáadása az oroszlánhoz.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("b.) Új állati jellemző hozzáadása");
            System.out.println("----------------------------------------------------------------");
            NodeList animals = document.getElementsByTagName("allat");
            for (int i = 0; i < animals.getLength(); i++) {
                Element animal = (Element) animals.item(i);
                if ("1".equals(animal.getAttribute("allat_id"))) {
                    System.out.println("  Állat: " + getSingleChildText(animal, "allat_nev"));
                    System.out.println("  Módosítás előtt:");
                    NodeList features = animal.getElementsByTagName("jellemzo");
                    for (int j = 0; j < features.getLength(); j++) {
                        System.out.println("    - " + features.item(j).getTextContent());
                    }
                    Element feature = document.createElement("jellemzo");
                    feature.setTextContent("Területvédő");
                    animal.appendChild(document.createComment(" jellemzo – új példány "));
                    animal.appendChild(feature);
                    System.out.println("  Módosítás után:");
                    for (int j = 0; j < features.getLength(); j++) {
                        System.out.println("    - " + features.item(j).getTextContent());
                    }
                    changes++;
                }
            }

            // c.) A marhahús raktárkészletének növelése 25 kg-mal.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("c.) Eledel raktárkészletének növelése");
            System.out.println("----------------------------------------------------------------");
            NodeList foods = document.getElementsByTagName("allat_eledel");
            for (int i = 0; i < foods.getLength(); i++) {
                Element food = (Element) foods.item(i);
                if ("Marhahús".equals(food.getAttribute("tipus"))) {
                    Element stock = (Element) food.getElementsByTagName("raktarkeszlet").item(0);
                    System.out.println("  Eledel: " + food.getAttribute("tipus"));
                    System.out.println("  Módosítás előtt: " + stock.getTextContent() + " kg");
                    double newStock = Double.parseDouble(stock.getTextContent()) + 25;
                    stock.setTextContent(String.valueOf(newStock));
                    System.out.println("  Módosítás után: " + stock.getTextContent() + " kg");
                    changes++;
                }
            }

            // d.) A flamingó gondozási tervében a gyakoriság átírása.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("d.) Gondozási gyakoriság módosítása");
            System.out.println("----------------------------------------------------------------");
            NodeList plans = document.getElementsByTagName("gondozasi_terv");
            for (int i = 0; i < plans.getLength(); i++) {
                Element plan = (Element) plans.item(i);
                if ("3".equals(plan.getAttribute("terv_id"))) {
                    Element frequency = (Element) plan.getElementsByTagName("gyakorisag").item(0);
                    System.out.println("  Terv azonosító: " + plan.getAttribute("terv_id"));
                    System.out.println("  Állat azonosító: " + plan.getAttribute("allat_id"));
                    System.out.println("  Felelős: " + getSingleChildText(plan, "felelos"));
                    System.out.println("  Módosítás előtt: " + frequency.getTextContent());
                    frequency.setTextContent("Naponta kétszer");
                    System.out.println("  Módosítás után: " + frequency.getTextContent());
                    changes++;
                }
            }

            // e.) Új telefonszám beszúrása a cím elé az XSD sorrendje szerint.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("e.) Új beszállítói telefonszám hozzáadása");
            System.out.println("----------------------------------------------------------------");
            NodeList suppliers = document.getElementsByTagName("beszallito");
            for (int i = 0; i < suppliers.getLength(); i++) {
                Element supplier = (Element) suppliers.item(i);
                if ("2".equals(supplier.getAttribute("beszallito_id"))) {
                    System.out.println("  Beszállító: " + getSingleChildText(supplier, "beszallito_nev"));
                    NodeList phones = supplier.getElementsByTagName("telefon");
                    System.out.println("  Módosítás előtt:");
                    for (int j = 0; j < phones.getLength(); j++) {
                        System.out.println("    - " + phones.item(j).getTextContent());
                    }
                    Element phone = document.createElement("telefon");
                    phone.setTextContent("+36 00 000 0005");
                    Node address = supplier.getElementsByTagName("cim").item(0);
                    supplier.insertBefore(document.createComment(" telefon – új példány "), address);
                    supplier.insertBefore(phone, address);
                    System.out.println("  Módosítás után:");
                    for (int j = 0; j < phones.getLength(); j++) {
                        System.out.println("    - " + phones.item(j).getTextContent());
                    }
                    changes++;
                }
            }

            // A módosított DOM-fa mentése külön XML fájlba.
            File outputDirectory = new File("output");
            outputDirectory.mkdirs();
            File modifiedFile = new File(outputDirectory, "OREG3HXML_modified.xml");
            // A mentett XML az output mappában van, a séma egy szinttel feljebb.
            document.getDocumentElement().setAttribute("xsi:noNamespaceSchemaLocation","../../../Task_1/XML/OREG3H_XMLSchema.xsd");
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.transform(new DOMSource(document), new StreamResult(modifiedFile));

            System.out.println("\n----------------------------------------------------------------");
            System.out.println("MENTÉS ÉS ÖSSZESÍTÉS");
            System.out.println("----------------------------------------------------------------");
            System.out.println("  Végrehajtott módosítások száma: " + changes);
            System.out.println("  Módosított XML: " + modifiedFile.getPath());
            System.out.println("  Eredeti XML: változatlan");
        } catch (ParserConfigurationException | IOException | SAXException | TransformerException e) {
            e.printStackTrace();
        }
    }

    // Egy elem első megadott nevű leszármazottjának szövege.
    private static String getSingleChildText(Element parent, String tagName) {
        NodeList children = parent.getElementsByTagName(tagName);
        if (children.getLength() > 0) {
            return children.item(0).getTextContent();
        }
        return "";
    }

}
