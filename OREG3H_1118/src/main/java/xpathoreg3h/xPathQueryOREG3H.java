package xpathoreg3h;

import java.io.File;
import java.io.IOException;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.*;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

public class xPathQueryOREG3H {

    public static void main(String[] args) {

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(new File("orarendOREG3H.xml"));

            document.getDocumentElement().normalize();

            XPath xPath = XPathFactory.newInstance().newXPath();

            // az eredmények új, strukturált XML dokumentumba kerülnek
            Document eredmeny = builder.newDocument();
            Element gyoker = eredmeny.createElement("lekerdezesek");
            eredmeny.appendChild(gyoker);

            // 1. lekérdezés: az összes gyakorlati óra
            lekerdez(xPath, document, eredmeny, gyoker,
                    "Az összes gyakorlati óra",
                    "/OREG3H_orarend/ora[@tipus='Gyakorlat']");

            // 2. lekérdezés: a hétfői órák
            lekerdez(xPath, document, eredmeny, gyoker,
                    "A hétfői órák",
                    "//ora[idopont/nap='Hétfő']");

            // 3. lekérdezés: az In/ kezdetű termekben tartott órák
            lekerdez(xPath, document, eredmeny, gyoker,
                    "Az In/ termekben tartott órák",
                    "//ora[starts-with(helyszin, 'In/')]");

            // 4. lekérdezés: az elméleti órák száma (szám eredmény)
            String kifejezes = "count(//ora[@tipus='Elmélet'])";
            Double darab = (Double) xPath
                    .compile(kifejezes)
                    .evaluate(document, XPathConstants.NUMBER);

            System.out.println("=== Az elméleti órák száma ===");
            System.out.println("XPath: " + kifejezes);
            System.out.println("Eredmény: " + darab.intValue());
            System.out.println();

            Element szamLekerdezes = eredmeny.createElement("lekerdezes");
            szamLekerdezes.setAttribute("nev", "Az elméleti órák száma");
            szamLekerdezes.setAttribute("kifejezes", kifejezes);
            szamLekerdezes.setTextContent(String.valueOf(darab.intValue()));
            gyoker.appendChild(szamLekerdezes);

            // mentés fájlba
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            transformer.transform(new DOMSource(eredmeny),
                    new StreamResult(new File("orarendOREG3H2.xml")));

            System.out.println("Az eredmény elmentve: orarendOREG3H2.xml");

        } catch (ParserConfigurationException |
                 SAXException |
                 IOException |
                 XPathExpressionException |
                 TransformerException e) {

            e.printStackTrace();
        }
    }

    private static void lekerdez(XPath xPath, Document document, Document eredmeny, Element gyoker, String nev, String kifejezes) throws XPathExpressionException {

        NodeList orak = (NodeList) xPath.compile(kifejezes).evaluate(document, XPathConstants.NODESET);

        System.out.println("=== " + nev + " ===");
        System.out.println("XPath: " + kifejezes);
        System.out.println("Találatok száma: " + orak.getLength());

        Element lekerdezes = eredmeny.createElement("lekerdezes");
        lekerdezes.setAttribute("nev", nev);
        lekerdezes.setAttribute("kifejezes", kifejezes);
        lekerdezes.setAttribute("talalatok", String.valueOf(orak.getLength()));
        gyoker.appendChild(lekerdezes);

        for (int i = 0; i < orak.getLength(); i++) {

            Node node = orak.item(i);

            if (node.getNodeType() == Node.ELEMENT_NODE) {

                Element ora = (Element) node;

                kiirOra(ora);

                Element masolat = (Element) eredmeny.importNode(ora, true);
                torolUresSzovegeket(masolat);
                lekerdezes.appendChild(masolat);
            }
        }

        System.out.println();
    }

    private static void kiirOra(Element ora) {

        System.out.println("Óra ID: " + ora.getAttribute("id"));
        System.out.println("Típus: " + ora.getAttribute("tipus"));
        System.out.println("Tárgy: " + szoveg(ora, "targy"));
        System.out.println("Nap: " + szoveg(ora, "nap"));
        System.out.println("Időpont: " + szoveg(ora, "tol") + " - " + szoveg(ora, "ig"));
        System.out.println("Helyszín: " + szoveg(ora, "helyszin"));
        System.out.println("Oktató: " + szoveg(ora, "oktato"));
        System.out.println("Szak: " + szoveg(ora, "szak"));
        System.out.println("-------------------");
    }

    private static String szoveg(Element szulo, String nev) {

        NodeList lista = szulo.getElementsByTagName(nev);
        return lista.getLength() > 0 ? lista.item(0).getTextContent() : "";
    }

    // a forrás behúzásából maradt üres szöveg csomópontok törlése,
    // hogy a kimenet behúzása egységes legyen
    private static void torolUresSzovegeket(Node node) {

        NodeList gyerekek = node.getChildNodes();

        for (int i = gyerekek.getLength() - 1; i >= 0; i--) {

            Node gyerek = gyerekek.item(i);

            if (gyerek.getNodeType() == Node.TEXT_NODE
                    && gyerek.getTextContent().trim().isEmpty()) {
                node.removeChild(gyerek);
            } else {
                torolUresSzovegeket(gyerek);
            }
        }
    }
}
