import java.math.BigInteger;
import java.util.*;
import java.util.regex.*;

public class Hashira_Assignment_Solution {
    static class Entry {
        int key;
        int base;
        String value;
        BigInteger root;
        Entry(int key, int base, String value){ this.key = key; this.base = base; this.value = value; }
    }

    public static void main(String[] args) throws Exception {
        // Read whole stdin
        Scanner sc = new Scanner(System.in, "UTF-8");
        StringBuilder sb = new StringBuilder();
        while (sc.hasNextLine()) sb.append(sc.nextLine()).append("\n");
        String json = sb.toString();
        if (json.trim().isEmpty()){
            System.err.println("No input read. Provide JSON via stdin.");
            return;
        }

        // Try to find k (and n) inside "keys" block first, otherwise anywhere
        Integer nVal = findIntInKeysBlock(json, "\"n\"\\s*:\\s*(\\d+)");
        Integer kVal = findIntInKeysBlock(json, "\"k\"\\s*:\\s*(\\d+)");
        if (kVal == null) { // fallback: search entire json
            kVal = extractInt(json, "\"k\"\\s*:\\s*(\\d+)");
        }
        if (nVal == null) {
            nVal = extractInt(json, "\"n\"\\s*:\\s*(\\d+)");
        }
        if (kVal == null) {
            System.err.println("Could not find 'k' in the JSON; aborting.");
            return;
        }

        // Find all numbered entries of the form "123": { "base": "B", "value": "V" }
        Pattern entryPat = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{[^}]*?\"base\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([^\"]+)\"[^}]*?\\}", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher me = entryPat.matcher(json);
        // Use LinkedHashMap to preserve first-seen insertion order but ensure unique keys
        Map<Integer,Entry> map = new LinkedHashMap<>();
        while (me.find()){
            int key = Integer.parseInt(me.group(1));
            String baseS = me.group(2).trim();
            String valS  = me.group(3).trim();
            int base = Integer.parseInt(baseS);
            // only add if not already present (first occurrence wins)
            if (!map.containsKey(key)) {
                map.put(key, new Entry(key, base, valS));
            } else {
                // duplicate numeric key encountered — ignore duplicate
            }
        }

        if (map.isEmpty()){
            System.err.println("No numbered base/value entries found. Check your JSON structure.");
            return;
        }

        // Convert values to BigInteger
        for (Entry e : map.values()){
            try {
                e.root = new BigInteger(e.value, e.base);
            } catch (NumberFormatException ex){
                System.err.println("Failed to parse value '" + e.value + "' in base " + e.base + " for key " + e.key);
                throw ex;
            }
        }

        // Sort keys numerically
        List<Entry> entries = new ArrayList<>(map.values());
        Collections.sort(entries, Comparator.comparingInt(x -> x.key));

        int k = kVal;
        if (k > entries.size()){
            System.err.println("Warning: requested k=" + k + " but only found " + entries.size() + " entries. Using all entries.");
            k = entries.size();
        }

        List<Entry> chosen = entries.subList(0, k);
        List<Entry> wrong = entries.subList(k, entries.size());

        // Build polynomial P(x) = product (x - r_i) ; coeffs as BigInteger list (leading -> constant)
        List<BigInteger> poly = new ArrayList<>();
        poly.add(BigInteger.ONE); // start with polynomial = 1
        for (Entry e : chosen){
            BigInteger r = e.root;
            List<BigInteger> next = new ArrayList<>(Collections.nCopies(poly.size() + 1, BigInteger.ZERO));
            for (int i = 0; i < next.size(); ++i){
                BigInteger term1 = (i < poly.size()) ? poly.get(i) : BigInteger.ZERO;
                BigInteger term2 = (i-1 >= 0 && i-1 < poly.size()) ? poly.get(i-1).multiply(r) : BigInteger.ZERO;
                next.set(i, term1.subtract(term2));
            }
            poly = next;
        }

        // Output
        System.out.print("COEFFICIENTS: ");
        for (int i=0;i<poly.size();++i){
            System.out.print(poly.get(i).toString());
            if (i+1<poly.size()) System.out.print(" ");
        }
        System.out.println();

        System.out.print("WRONG_KEYS: ");
        if (wrong.isEmpty()) System.out.print("none");
        else {
            boolean first=true;
            for (Entry e: wrong){
                if (!first) System.out.print(",");
                System.out.print(e.key);
                first=false;
            }
        }
        System.out.println();

        System.out.print("CHOSEN_KEYS: ");
        for (int i=0;i<chosen.size();++i){
            if (i>0) System.out.print(",");
            System.out.print(chosen.get(i).key);
        }
        System.out.println();

        System.out.print("CHOSEN_ROOTS_DEC: ");
        for (int i=0;i<chosen.size();++i){
            if (i>0) System.out.print(",");
            System.out.print(chosen.get(i).root.toString());
        }
        System.out.println();
    }

    private static Integer extractInt(String s, String pattern){
        Pattern p = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(s);
        if (m.find()) return Integer.parseInt(m.group(1));
        return null;
    }

    private static Integer findIntInKeysBlock(String json, String patternInside){
        Pattern keysBlock = Pattern.compile("\"keys\"\\s*:\\s*\\{(.*?)\\}", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher mk = keysBlock.matcher(json);
        if (mk.find()){
            String inside = mk.group(1);
            Pattern p = Pattern.compile(patternInside, Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(inside);
            if (m.find()) return Integer.parseInt(m.group(1));
        }
        return null;
    }
}
