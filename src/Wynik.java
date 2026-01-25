import java.io.*;
import java.util.*;

public class Wynik {
    private static final String FILE_NAME = "wyniki.txt";

    public static void zapiszWynik(String nick, long sekundy,String poziom) {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILE_NAME, true)))) {
            out.println(nick + ";" + sekundy + ";" + poziom);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String> pobierzWyniki() {
        List<String> wyniki = new ArrayList<>();
        File file = new File("wyniki.txt");
        if (!file.exists()) return wyniki;

        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String linia = sc.nextLine().trim();
                if (!linia.isEmpty() && linia.contains(";")) {
                    wyniki.add(linia);
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        wyniki.sort((s1, s2) -> {
            try {
                int czas1 = Integer.parseInt(s1.split(";")[1]);
                int czas2 = Integer.parseInt(s2.split(";")[1]);
                return Integer.compare(czas1, czas2);
            } catch (Exception e) {
                return 0;
            }
        });

        return wyniki;
    }
}