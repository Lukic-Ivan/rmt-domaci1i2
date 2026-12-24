package util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Fajl {

    public static List<String> procitajRedove(String putanja) throws IOException {
        List<String> redovi = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(putanja, StandardCharsets.UTF_8))) {
            String red = br.readLine();
            while (red != null) {
                if (!red.trim().isEmpty()) {
                    redovi.add(red);
                }
                red = br.readLine();
            }
        }
        return redovi;
    }

    public static void dodajRed(String putanja, String red) throws IOException {
        try (FileWriter fw = new FileWriter(putanja, StandardCharsets.UTF_8, true)) {
            fw.write(red + "\n");
        }
    }
}
