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

public class OREG3HDOMRead {
    public static void main(String[] args) {
        File xmlFile = new File(args.length > 0 ? args[0] : "../../Task_1/XML/OREG3H_XML.xml");

        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));

            // Az XML dokumentum beolvasása és a DOM-fa létrehozása.
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            document.getDocumentElement().normalize();

            // A teljes blokkos kiírás a konzolon és egy szövegfájlban is megjelenik.
            File outputDirectory = new File("output");
            outputDirectory.mkdirs();
            printDocument(document, System.out);
            try (PrintStream fileOut = new PrintStream(new File(outputDirectory, "DOMRead.txt"), "UTF-8")) {
                printDocument(document, fileOut);
            }
            System.out.println("Mentés: output/DOMRead.txt");
        } catch (ParserConfigurationException | IOException | SAXException e) {
            e.printStackTrace();
        }
    }

    private static void printDocument(Document document, PrintStream out) {
        out.println("================================================================");
        out.println("2.1. ADATOLVASÁS – ÁLLATKERTI NYILVÁNTARTÁS");
        out.println("================================================================");
        out.println("Gyökérelem: " + document.getDocumentElement().getNodeName());

        // 1. Karámok adatainak beolvasása.
        NodeList list1 = document.getElementsByTagName("karam");
        out.println("\n----------------------------------------------------------------");
        out.println("1. Karámok (" + list1.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list1.getLength(); i++) {
            Node node = list1.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getSingleChildText(element, "nev") + " ]");
                out.println("  Karám azonosító          : " + element.getAttribute("karam_id"));
                out.println("  Név                      : " + getSingleChildText(element, "nev"));
                out.println("  Méret                    : " + getSingleChildText(element, "meret") + " m²");
                out.println("  Férőhely                 : " + getSingleChildText(element, "ferohely") + " db");
                out.println("  Elhelyezkedés            : " + getSingleChildText(element, "elhelyezkedes"));
            }
        }

        // 2. Van benne kapcsolatok adatainak beolvasása.
        NodeList list2 = document.getElementsByTagName("van_benne");
        out.println("\n----------------------------------------------------------------");
        out.println("2. Van benne kapcsolatok (" + list2.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list2.getLength(); i++) {
            Node node = list2.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getNameById(document, "karam", "karam_id", element.getAttribute("karam_id"), "nev") + " – " + getNameById(document, "allat", "allat_id", element.getAttribute("allat_id"), "allat_nev") + " ]");
                out.println("  Karám azonosító          : " + element.getAttribute("karam_id"));
                out.println("  Állat azonosító          : " + element.getAttribute("allat_id"));
                out.println("  Darabszám                : " + getSingleChildText(element, "db") + " db");
            }
        }

        // 3. Állatok adatainak beolvasása.
        NodeList list3 = document.getElementsByTagName("allat");
        out.println("\n----------------------------------------------------------------");
        out.println("3. Állatok (" + list3.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list3.getLength(); i++) {
            Node node = list3.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getSingleChildText(element, "allat_nev") + " ]");
                out.println("  Állat azonosító          : " + element.getAttribute("allat_id"));
                out.println("  Név                      : " + getSingleChildText(element, "allat_nev"));
                out.println("  Osztály azonosító        : " + element.getAttribute("osztaly_id"));
                out.println("  Osztály                  : " + getNameById(document, "osztaly", "osztaly_id", element.getAttribute("osztaly_id"), "megnevezes"));
                out.println("  Darabszám                : " + getSingleChildText(element, "darabszam") + " db");
                out.println("  Napi ételmennyiség       : " + getSingleChildText(element, "etel_mennyiseg") + " kg");
                // Többértékű tulajdonság: az összes példány bejárása.
                NodeList values = element.getElementsByTagName("jellemzo");
                for (int j = 0; j < values.getLength(); j++) {
                    out.println("  Jellemző " + (j + 1) + ": " + values.item(j).getTextContent());
                }
            }
        }

        // 4. Állatosztályok adatainak beolvasása.
        NodeList list4 = document.getElementsByTagName("osztaly");
        out.println("\n----------------------------------------------------------------");
        out.println("4. Állatosztályok (" + list4.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list4.getLength(); i++) {
            Node node = list4.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getSingleChildText(element, "megnevezes") + " ]");
                out.println("  Osztály azonosító        : " + element.getAttribute("osztaly_id"));
                out.println("  Megnevezés               : " + getSingleChildText(element, "megnevezes"));
                out.println("  Darabszám                : " + getSingleChildText(element, "darabszam") + " db");
                out.println("  Leírás                   : " + getSingleChildText(element, "leiras"));
            }
        }

        // 5. Gondozási tervek adatainak beolvasása.
        NodeList list5 = document.getElementsByTagName("gondozasi_terv");
        out.println("\n----------------------------------------------------------------");
        out.println("5. Gondozási tervek (" + list5.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list5.getLength(); i++) {
            Node node = list5.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getNameById(document, "allat", "allat_id", element.getAttribute("allat_id"), "allat_nev") + " ]");
                out.println("  Terv azonosító           : " + element.getAttribute("terv_id"));
                out.println("  Állat azonosító          : " + element.getAttribute("allat_id"));
                out.println("  Felelős                  : " + getSingleChildText(element, "felelos"));
                out.println("  Ellenőrzés dátuma        : " + getSingleChildText(element, "ellenorzes"));
                out.println("  Gyakoriság               : " + getSingleChildText(element, "gyakorisag"));
                out.println("  Megjegyzés               : " + getSingleChildText(element, "megjegyzes"));
            }
        }

        // 6. Eszik kapcsolatok adatainak beolvasása.
        NodeList list6 = document.getElementsByTagName("eszik");
        out.println("\n----------------------------------------------------------------");
        out.println("6. Eszik kapcsolatok (" + list6.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list6.getLength(); i++) {
            Node node = list6.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getNameById(document, "allat", "allat_id", element.getAttribute("allat_id"), "allat_nev") + " – " + element.getAttribute("tipus") + " ]");
                out.println("  Állat azonosító          : " + element.getAttribute("allat_id"));
                out.println("  Eledel típusa            : " + element.getAttribute("tipus"));
                out.println("  Napi mennyiség           : " + getSingleChildText(element, "napi_kg") + " kg");
            }
        }

        // 7. Állateledelek adatainak beolvasása.
        NodeList list7 = document.getElementsByTagName("allat_eledel");
        out.println("\n----------------------------------------------------------------");
        out.println("7. Állateledelek (" + list7.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list7.getLength(); i++) {
            Node node = list7.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + element.getAttribute("tipus") + " ]");
                out.println("  Típus                    : " + element.getAttribute("tipus"));
                out.println("  Raktárkészlet            : " + getSingleChildText(element, "raktarkeszlet") + " kg");
                out.println("  Energiatartalom          : " + getSingleChildText(element, "energia_kcal") + " kcal/kg");
                out.println("  Tárolási hely            : " + getSingleChildText(element, "tarolasi_hely"));
            }
        }

        // 8. Hoz kapcsolatok adatainak beolvasása.
        NodeList list8 = document.getElementsByTagName("hoz");
        out.println("\n----------------------------------------------------------------");
        out.println("8. Hoz kapcsolatok (" + list8.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list8.getLength(); i++) {
            Node node = list8.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getNameById(document, "beszallito", "beszallito_id", element.getAttribute("beszallito_id"), "beszallito_nev") + " – " + element.getAttribute("tipus") + " ]");
                out.println("  Beszállító azonosító     : " + element.getAttribute("beszallito_id"));
                out.println("  Eledel típusa            : " + element.getAttribute("tipus"));
                out.println("  Szállítás időpontja      : " + getSingleChildText(element, "idopont"));
                out.println("  Mennyiség                : " + getSingleChildText(element, "mennyiseg_kg") + " kg");
            }
        }

        // 9. Beszállítók adatainak beolvasása.
        NodeList list9 = document.getElementsByTagName("beszallito");
        out.println("\n----------------------------------------------------------------");
        out.println("9. Beszállítók (" + list9.getLength() + " rekord)");
        out.println("----------------------------------------------------------------");
        for (int i = 0; i < list9.getLength(); i++) {
            Node node = list9.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                out.println("\n[ " + getSingleChildText(element, "beszallito_nev") + " ]");
                out.println("  Beszállító azonosító     : " + element.getAttribute("beszallito_id"));
                out.println("  Név                      : " + getSingleChildText(element, "beszallito_nev"));
                out.println("  E-mail                   : " + getSingleChildText(element, "e_mail"));
                // Többértékű tulajdonság: az összes példány bejárása.
                NodeList values = element.getElementsByTagName("telefon");
                for (int j = 0; j < values.getLength(); j++) {
                    out.println("  Telefon " + (j + 1) + ": " + values.item(j).getTextContent());
                }
                // Összetett tulajdonság: a cím részei.
                Element cim = (Element) element.getElementsByTagName("cim").item(0);
                out.println("  Cím:");
                out.println("    Irányítószám: " + getSingleChildText(cim, "iranyitoszam"));
                out.println("    Város: " + getSingleChildText(cim, "varos"));
                out.println("    Utca, házszám: " + getSingleChildText(cim, "utca_hazszam"));
            }
        }

        // Összesítés az XML-ben szereplő rekordok és állatok alapján.
        int total = 0;
        for (int i = 0; i < list3.getLength(); i++) {
            Element animal = (Element) list3.item(i);
            total += Integer.parseInt(getSingleChildText(animal, "darabszam"));
        }
        out.println("\n----------------------------------------------------------------");
        out.println("ÖSSZESÍTÉS");
        out.println("----------------------------------------------------------------");
        out.println("Egyedrekordok: " + (list1.getLength() + list3.getLength()
                + list4.getLength() + list5.getLength() + list7.getLength() + list9.getLength()));
        out.println("Kapcsolórekordok: " + (list2.getLength() + list6.getLength() + list8.getLength()));
        out.println("Összes állat: " + total + " db");
    }

    // Egy elem első megadott nevű leszármazottjának szövege.
    private static String getSingleChildText(Element parent, String tagName) {
        NodeList children = parent.getElementsByTagName(tagName);
        if (children.getLength() > 0) {
            return children.item(0).getTextContent();
        }
        return "";
    }

    // Hivatkozott rekord megkeresése az azonosítója alapján, XPath nélkül.
    private static String getNameById(Document document, String tagName,
                                      String idAttribute, String id, String nameTag) {
        NodeList list = document.getElementsByTagName(tagName);
        for (int i = 0; i < list.getLength(); i++) {
            Element element = (Element) list.item(i);
            if (id.equals(element.getAttribute(idAttribute))) {
                return getSingleChildText(element, nameTag);
            }
        }
        return "Ismeretlen";
    }
}
