package oreg3hJSON;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.json.simple.parser.JSONParser;

public class JSONWriteOREG3H {

    private static final List<String> MEZO_SORREND = Arrays.asList(
            "ora", "targy", "idopont", "nap", "tol", "ig",
            "helyszin", "oktato", "szak", "_id", "_tipus");

    public static void main(String[] args) {
        String bemenet = "OREG3H_orarend.json";
        String kimenet = "OREG3H_orarend1.json";

        try (Reader reader = new InputStreamReader(new FileInputStream(bemenet), StandardCharsets.UTF_8)) {

            JSONParser parser = new JSONParser();
            JSONObject gyoker = (JSONObject) parser.parse(reader);
            JSONObject orarend = (JSONObject) gyoker.get("OREG3H_orarend");
            JSONArray orak = (JSONArray) orarend.get("ora");

            JSONArray ujOrak = new JSONArray();

            System.out.println("OREG3H órarend");
            System.out.println("==============================");

            for (int i = 0; i < orak.size(); i++) {
                JSONObject ora = (JSONObject) orak.get(i);
                JSONObject idopont = (JSONObject) ora.get("idopont");

                JSONObject ujIdopont = new JSONObject();
                ujIdopont.put("nap", idopont.get("nap"));
                ujIdopont.put("tol", idopont.get("tol"));
                ujIdopont.put("ig", idopont.get("ig"));

                JSONObject ujOra = new JSONObject();
                ujOra.put("targy", ora.get("targy"));
                ujOra.put("idopont", ujIdopont);
                ujOra.put("helyszin", ora.get("helyszin"));
                ujOra.put("oktato", ora.get("oktato"));
                ujOra.put("szak", ora.get("szak"));
                ujOra.put("_id", ora.get("_id"));
                ujOra.put("_tipus", ora.get("_tipus"));

                ujOrak.add(ujOra);

                System.out.println();
                System.out.println("Óra " + (i + 1) + ":");
                System.out.println("  id: " + ujOra.get("_id"));
                System.out.println("  típus: " + ujOra.get("_tipus"));
                System.out.println("  tárgy: " + ujOra.get("targy"));
                System.out.println("  időpont:");
                System.out.println("    nap: " + ujIdopont.get("nap"));
                System.out.println("    tól: " + ujIdopont.get("tol"));
                System.out.println("    ig: " + ujIdopont.get("ig"));
                System.out.println("  helyszín: " + ujOra.get("helyszin"));
                System.out.println("  oktató: " + ujOra.get("oktato"));
                System.out.println("  szak: " + ujOra.get("szak"));
            }

            JSONObject ujOrarend = new JSONObject();
            ujOrarend.put("ora", ujOrak);

            JSONObject ujGyoker = new JSONObject();
            ujGyoker.put("OREG3H_orarend", ujOrarend);

            try (Writer writer = new OutputStreamWriter(new FileOutputStream(kimenet), StandardCharsets.UTF_8)) {
                writer.write(formaz(ujGyoker, 0));
                writer.write(System.lineSeparator());
            }

            System.out.println();
            System.out.println("Órák száma: " + ujOrak.size());
            System.out.println("A JSON fájl elkészült: " + kimenet);

        } catch (Exception e) {
            System.err.println("Hiba a JSON feldolgozása közben: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String formaz(Object ertek, int szint) {
        String behuzas = "  ".repeat(szint + 1);
        String zaroBehuzas = "  ".repeat(szint);

        if (ertek instanceof JSONObject) {
            JSONObject obj = (JSONObject) ertek;
            List<String> kulcsok = new ArrayList<>();
            for (Object k : obj.keySet()) {
                kulcsok.add((String) k);
            }
            kulcsok.sort((a, b) -> Integer.compare(sorrend(a), sorrend(b)));

            StringBuilder sb = new StringBuilder("{\n");
            for (int i = 0; i < kulcsok.size(); i++) {
                String kulcs = kulcsok.get(i);
                sb.append(behuzas).append('"').append(JSONValue.escape(kulcs)).append("\": ")
                  .append(formaz(obj.get(kulcs), szint + 1));
                if (i < kulcsok.size() - 1) sb.append(',');
                sb.append('\n');
            }
            return sb.append(zaroBehuzas).append('}').toString();
        }

        if (ertek instanceof JSONArray) {
            JSONArray tomb = (JSONArray) ertek;
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < tomb.size(); i++) {
                sb.append(behuzas).append(formaz(tomb.get(i), szint + 1));
                if (i < tomb.size() - 1) sb.append(',');
                sb.append('\n');
            }
            return sb.append(zaroBehuzas).append(']').toString();
        }

        return JSONValue.toJSONString(ertek);
    }

    private static int sorrend(String kulcs) {
        int i = MEZO_SORREND.indexOf(kulcs);
        return i >= 0 ? i : MEZO_SORREND.size();
    }
}
