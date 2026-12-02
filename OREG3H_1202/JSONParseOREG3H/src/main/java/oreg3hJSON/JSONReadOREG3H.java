package oreg3hJSON;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class JSONReadOREG3H {

    public static void main(String[] args) {
        String fileName = "OREG3H_orarend.json";

        try (Reader reader = new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8)) {

            JSONParser parser = new JSONParser();
            JSONObject root = (JSONObject) parser.parse(reader);

            JSONObject schedule = (JSONObject) root.get("OREG3H_orarend");
            JSONArray classes = (JSONArray) schedule.get("ora");

            System.out.println("OREG3H órarend");
            System.out.println("==============================");

            for (int i = 0; i < classes.size(); i++) {
                JSONObject ora = (JSONObject) classes.get(i);
                JSONObject idopont = (JSONObject) ora.get("idopont");

                System.out.println();
                System.out.println("Óra " + (i + 1) + ":");
                System.out.println("  id: " + ora.get("_id"));
                System.out.println("  típus: " + ora.get("_tipus"));
                System.out.println("  tárgy: " + ora.get("targy"));
                System.out.println("  időpont:");
                System.out.println("    nap: " + idopont.get("nap"));
                System.out.println("    tól: " + idopont.get("tol"));
                System.out.println("    ig: " + idopont.get("ig"));
                System.out.println("  helyszín: " + ora.get("helyszin"));
                System.out.println("  oktató: " + ora.get("oktato"));
                System.out.println("  szak: " + ora.get("szak"));
            }

            System.out.println();
            System.out.println("Órák száma: " + classes.size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
