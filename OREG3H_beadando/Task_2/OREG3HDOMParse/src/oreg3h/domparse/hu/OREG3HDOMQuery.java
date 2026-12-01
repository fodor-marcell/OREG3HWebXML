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
import java.util.Locale;

public class OREG3HDOMQuery {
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
            System.out.println("2.2. ADATLEKÉRDEZÉS – ÁLLATKERTI NYILVÁNTARTÁS");
            System.out.println("================================================================");

            // a.) Az emlősök megkeresése az osztaly_id hivatkozás alapján.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("a.) Emlősök listázása");
            System.out.println("----------------------------------------------------------------");
            NodeList animalList = document.getElementsByTagName("allat");
            int mammals = 0;
            int mammalGroups = 0;
            for (int i = 0; i < animalList.getLength(); i++) {
                Element animal = (Element) animalList.item(i);
                String classId = animal.getAttribute("osztaly_id");
                String className = getNameById(document, "osztaly", "osztaly_id", classId, "megnevezes");
                if ("Emlősök".equals(className)) {
                    String name = getSingleChildText(animal, "allat_nev");
                    int count = Integer.parseInt(getSingleChildText(animal, "darabszam"));
                    mammals += count;
                    mammalGroups++;
                    System.out.println("\n[ " + name + " ]");
                    System.out.println("  Állat azonosító: " + animal.getAttribute("allat_id"));
                    System.out.println("  Osztály: " + className + " (" + classId + ")");
                    System.out.println("  Darabszám: " + count + " db");
                    System.out.println("  Napi ételmennyiség: " + getSingleChildText(animal, "etel_mennyiseg") + " kg");
                    NodeList features = animal.getElementsByTagName("jellemzo");
                    for (int j = 0; j < features.getLength(); j++) {
                        System.out.println("  Jellemző " + (j + 1) + ": " + features.item(j).getTextContent());
                    }
                }
            }
            System.out.println("\nTalált állatcsoport: " + mammalGroups);
            System.out.println("Összes emlős: " + mammals + " db");

            // b.) Számérték szerinti szűrés.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("b.) Napi 10 kg-nál több eledelt fogyasztó állatcsoportok");
            System.out.println("----------------------------------------------------------------");
            int found = 0;
            double foodTotal = 0;
            for (int i = 0; i < animalList.getLength(); i++) {
                Element animal = (Element) animalList.item(i);
                double food = Double.parseDouble(getSingleChildText(animal, "etel_mennyiseg"));
                if (food > 10) {
                    found++;
                    foodTotal += food;
                    System.out.println("\n[ " + getSingleChildText(animal, "allat_nev") + " ]");
                    System.out.println("  Állat azonosító: " + animal.getAttribute("allat_id"));
                    System.out.println("  Darabszám: " + getSingleChildText(animal, "darabszam") + " db");
                    System.out.println("  Napi ételmennyiség: " + food + " kg");
                }
            }
            System.out.println("\nTalálatok száma: " + found);
            System.out.println("Napi összes fogyasztás: " + foodTotal + " kg");

            // c.) Karámok és a hozzájuk tartozó Van benne kapcsolatok összekapcsolása.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("c.) Karámok foglaltsága és állatai");
            System.out.println("----------------------------------------------------------------");
            NodeList penList = document.getElementsByTagName("karam");
            NodeList containsList = document.getElementsByTagName("van_benne");
            for (int i = 0; i < penList.getLength(); i++) {
                Element pen = (Element) penList.item(i);
                String penId = pen.getAttribute("karam_id");
                int capacity = Integer.parseInt(getSingleChildText(pen, "ferohely"));
                int occupied = 0;
                System.out.println("\n[ " + getSingleChildText(pen, "nev") + " ]");
                System.out.println("  Karám azonosító: " + penId);
                System.out.println("  Elhelyezkedés: " + getSingleChildText(pen, "elhelyezkedes"));
                for (int j = 0; j < containsList.getLength(); j++) {
                    Element relation = (Element) containsList.item(j);
                    if (penId.equals(relation.getAttribute("karam_id"))) {
                        String animalId = relation.getAttribute("allat_id");
                        String name = getNameById(document, "allat", "allat_id", animalId, "allat_nev");
                        int count = Integer.parseInt(getSingleChildText(relation, "db"));
                        occupied += count;
                        System.out.println("  " + name + ": " + count + " db");
                    }
                }
                System.out.println("  Foglalt férőhely: " + occupied + " / " + capacity);
                System.out.println("  Szabad férőhely: " + (capacity - occupied) + " db");
                if (capacity > 0) {
                    System.out.printf(Locale.ROOT, "  Kihasználtság: %.1f %%\n", 100.0 * occupied / capacity);
                }
            }

            // d.) Az Eszik kapcsolat és az állateledel rekordok összekapcsolása.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("d.) Állatcsoportok napi étrendje és energiatartalma");
            System.out.println("----------------------------------------------------------------");
            NodeList eatsList = document.getElementsByTagName("eszik");
            NodeList foods = document.getElementsByTagName("allat_eledel");
            for (int i = 0; i < animalList.getLength(); i++) {
                Element animal = (Element) animalList.item(i);
                String animalId = animal.getAttribute("allat_id");
                double totalKg = 0;
                double totalEnergy = 0;
                System.out.println("\n[ " + getSingleChildText(animal, "allat_nev") + " ]");
                for (int j = 0; j < eatsList.getLength(); j++) {
                    Element eats = (Element) eatsList.item(j);
                    if (animalId.equals(eats.getAttribute("allat_id"))) {
                        String type = eats.getAttribute("tipus");
                        double kg = Double.parseDouble(getSingleChildText(eats, "napi_kg"));
                        for (int k = 0; k < foods.getLength(); k++) {
                            Element food = (Element) foods.item(k);
                            if (type.equals(food.getAttribute("tipus"))) {
                                double kcalPerKg = Double.parseDouble(getSingleChildText(food, "energia_kcal"));
                                double kcal = kg * kcalPerKg;
                                totalKg += kg;
                                totalEnergy += kcal;
                                System.out.printf(Locale.ROOT, "  %s: %.1f kg | %.0f kcal\n", type, kg, kcal);
                                break;
                            }
                        }
                    }
                }
                System.out.printf(Locale.ROOT, "  Napi teljes adag: %.1f kg\n", totalKg);
                System.out.printf(Locale.ROOT, "  Napi összes energia: %.0f kcal\n", totalEnergy);
            }

            // e.) A szállítások összegzése beszállítónként.
            System.out.println("\n----------------------------------------------------------------");
            System.out.println("e.) Beszállítónkénti szállítási összesítő");
            System.out.println("----------------------------------------------------------------");
            NodeList suppliers = document.getElementsByTagName("beszallito");
            NodeList deliveries = document.getElementsByTagName("hoz");
            double grandTotal = 0;
            for (int i = 0; i < suppliers.getLength(); i++) {
                Element supplier = (Element) suppliers.item(i);
                String id = supplier.getAttribute("beszallito_id");
                int count = 0;
                double total = 0;
                System.out.println("\n[ " + getSingleChildText(supplier, "beszallito_nev") + " ]");
                System.out.println("  Beszállító azonosító: " + id);
                System.out.println("  E-mail: " + getSingleChildText(supplier, "e_mail"));
                for (int j = 0; j < deliveries.getLength(); j++) {
                    Element delivery = (Element) deliveries.item(j);
                    if (id.equals(delivery.getAttribute("beszallito_id"))) {
                        double kg = Double.parseDouble(getSingleChildText(delivery, "mennyiseg_kg"));
                        total += kg;
                        count++;
                        System.out.println("  " + delivery.getAttribute("tipus") + ": " + kg
                                + " kg | " + getSingleChildText(delivery, "idopont"));
                    }
                }
                grandTotal += total;
                System.out.println("  Szállítások száma: " + count);
                System.out.println("  Szállított összmennyiség: " + total + " kg");
            }
            System.out.println("\nÖsszes beszállítás: " + grandTotal + " kg");
            System.out.println("----------------------------------------------------------------");
        } catch (ParserConfigurationException | IOException | SAXException e) {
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
