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

public class xPathModifyOREG3H {

    public static void main(String[] args) {

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(new File("orarendOREG3H.xml"));

            document.getDocumentElement().normalize();

            XPath xPath = XPathFactory.newInstance().newXPath();

            // 1. módosítás: a 131-es óra új helyszínre kerül
            String kifejezes1 = "//ora[@id='131']/helyszin";
            Node helyszin = (Node) xPath
                    .compile(kifejezes1)
                    .evaluate(document, XPathConstants.NODE);

            if (helyszin != null) {
                System.out.println("1. módosítás (" + kifejezes1 + "): "
                        + helyszin.getTextContent() + " -> In/103");
                helyszin.setTextContent("In/103");
            }

            // 2. módosítás: a 8:00-s kezdési időpontok egységes, kétjegyű alakra
            String kifejezes2 = "//ora/idopont/tol[. = '8:00']";
            NodeList kezdesek = (NodeList) xPath
                    .compile(kifejezes2)
                    .evaluate(document, XPathConstants.NODESET);

            System.out.println("2. módosítás (" + kifejezes2 + "): "
                    + kezdesek.getLength() + " db időpont 8:00 -> 08:00");
            for (int i = 0; i < kezdesek.getLength(); i++) {
                kezdesek.item(i).setTextContent("08:00");
            }

            // 3. módosítás: minden gyakorlati óra új "letszam" attribútumot kap
            String kifejezes3 = "/OREG3H_orarend/ora[@tipus='Gyakorlat']";
            NodeList gyakorlatok = (NodeList) xPath
                    .compile(kifejezes3)
                    .evaluate(document, XPathConstants.NODESET);

            System.out.println("3. módosítás (" + kifejezes3 + "): "
                    + gyakorlatok.getLength() + " db gyakorlat kap letszam=\"20\" attribútumot");
            for (int i = 0; i < gyakorlatok.getLength(); i++) {
                ((Element) gyakorlatok.item(i)).setAttribute("letszam", "20");
            }

            // 4. módosítás: a szakhoz nem tartozó óra törlése
            String kifejezes4 = "//ora[targy='Egészséges gyermek gondozása']";
            NodeList torlendok = (NodeList) xPath
                    .compile(kifejezes4)
                    .evaluate(document, XPathConstants.NODESET);

            System.out.println("4. módosítás (" + kifejezes4 + "): "
                    + torlendok.getLength() + " db óra törölve");
            for (int i = torlendok.getLength() - 1; i >= 0; i--) {
                Node ora = torlendok.item(i);
                ora.getParentNode().removeChild(ora);
            }

            // 5. módosítás: új óra beszúrása az órarend végére
            Node gyoker = (Node) xPath
                    .compile("/OREG3H_orarend")
                    .evaluate(document, XPathConstants.NODE);

            Element ujOra = document.createElement("ora");
            ujOra.setAttribute("id", "134");
            ujOra.setAttribute("tipus", "Gyakorlat");
            ujOra.appendChild(ujElem(document, "targy", "Webes adatkezelő környezetek"));

            Element idopont = document.createElement("idopont");
            idopont.appendChild(ujElem(document, "nap", "Csütörtök"));
            idopont.appendChild(ujElem(document, "tol", "10:00"));
            idopont.appendChild(ujElem(document, "ig", "12:00"));
            ujOra.appendChild(idopont);

            ujOra.appendChild(ujElem(document, "helyszin", "In/101"));
            ujOra.appendChild(ujElem(document, "oktato", "Dr. Bednarik László"));
            ujOra.appendChild(ujElem(document, "szak", "Programtervező Informatikus (Bsc)"));
            gyoker.appendChild(ujOra);

            System.out.println("5. módosítás: új óra beszúrva (id=134)");
            System.out.println();

            // a forrás behúzásából maradt üres szöveg csomópontok törlése,
            // hogy a kimenet behúzása egységes legyen
            NodeList uresek = (NodeList) xPath
                    .compile("//text()[normalize-space(.) = '']")
                    .evaluate(document, XPathConstants.NODESET);
            for (int i = 0; i < uresek.getLength(); i++) {
                Node ures = uresek.item(i);
                ures.getParentNode().removeChild(ures);
            }

            // kiírás a konzolra és mentés fájlba, strukturált formában
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            System.out.println("=== A módosított dokumentum ===");
            transformer.transform(new DOMSource(document), new StreamResult(System.out));
            System.out.println();

            transformer.transform(new DOMSource(document),
                    new StreamResult(new File("orarendOREG3H3.xml")));

            System.out.println("A módosított dokumentum elmentve: orarendOREG3H3.xml");

        } catch (ParserConfigurationException |
                 SAXException |
                 IOException |
                 XPathExpressionException |
                 TransformerException e) {

            e.printStackTrace();
        }
    }

    private static Element ujElem(Document document, String nev, String ertek) {

        Element elem = document.createElement(nev);
        elem.setTextContent(ertek);
        return elem;
    }
}
