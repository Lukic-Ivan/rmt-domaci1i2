package klijent;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Klijent {

    private static final String ADRESA = "127.0.0.1";
    private static final int PORT = 9000;

    public static void main(String[] args) {
        try (Socket soket = new Socket(ADRESA, PORT)) {
            razgovor(soket);
        } catch (ConnectException ex) {
            System.out.println("Server nije dostupan.");
        } catch (IOException ex) {
            System.out.println("Veza sa serverom je prekinuta: " + ex.getMessage());
        }
    }

    private static void razgovor(Socket soket) throws IOException {
        BufferedReader ulaz = new BufferedReader(new InputStreamReader(soket.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter izlaz = new PrintWriter(new OutputStreamWriter(soket.getOutputStream(), StandardCharsets.UTF_8), true);
        BufferedReader tastatura = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            String linija = procitajRed(ulaz);
            if (linija.equals("KRAJ")) {
                return;
            } else if (linija.equals("UNOS")) {
                String unos = tastatura.readLine();
                if (unos == null) {
                    return;
                }
                izlaz.println(unos);
            } else if (linija.startsWith("FAJL ")) {
                primiFajl(linija.substring(5), ulaz);
            } else {
                System.out.println(linija);
            }
        }
    }

    private static String procitajRed(BufferedReader ulaz) throws IOException {
        String linija = ulaz.readLine();
        if (linija == null) {
            throw new IOException("server je zatvorio vezu");
        }
        return linija;
    }

    private static void primiFajl(String naziv, BufferedReader ulaz) throws IOException {
        List<String> redovi = new ArrayList<>();
        String linija = procitajRed(ulaz);
        while (!linija.equals("KRAJ_FAJLA")) {
            redovi.add(linija);
            linija = procitajRed(ulaz);
        }

        File folder = new File("potvrde");
        folder.mkdir();
        File fajl = new File(folder, naziv);
        try {
            Files.write(fajl.toPath(), redovi);
            System.out.println("Potvrda je sacuvana: " + fajl.getAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Potvrda nije sacuvana: " + ex.getMessage());
        }
    }
}
