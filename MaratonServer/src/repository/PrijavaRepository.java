package repository;

import domen.Prijava;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.Fajl;

public class PrijavaRepository {

    private static final String PUTANJA = "podaci/prijave.txt";
    private static final String POMOCNI = "podaci/prijave.tmp";

    public List<Prijava> vratiSve() throws IOException {
        List<Prijava> prijave = new ArrayList<>();
        if (!new File(PUTANJA).exists()) {
            return prijave;
        }
        for (String red : Fajl.procitajRedove(PUTANJA)) {
            try {
                String[] d = red.split(";");
                prijave.add(new Prijava(Integer.parseInt(d[0]), d[1], d[2], d[3], d[4], Integer.parseInt(d[5]),
                        d[6], LocalDateTime.parse(d[7]), d[8], d[9].equals("otkazana")));
            } catch (RuntimeException ex) {
                throw new IOException("Neispravan red u " + PUTANJA + ": " + red);
            }
        }
        return prijave;
    }

    public int sledeciStartniBroj() throws IOException {
        int najveci = 0;
        for (Prijava p : vratiSve()) {
            if (p.getStartniBroj() > najveci) {
                najveci = p.getStartniBroj();
            }
        }
        return najveci + 1;
    }

    public void dodaj(Prijava p) throws IOException {
        Fajl.dodajRed(PUTANJA, napraviRed(p));
    }

    public void izmeni(Prijava izmenjena) throws IOException {
        List<Prijava> prijave = vratiSve();
        Files.deleteIfExists(Path.of(POMOCNI));
        for (Prijava p : prijave) {
            if (p.getStartniBroj() == izmenjena.getStartniBroj()) {
                p = izmenjena;
            }
            Fajl.dodajRed(POMOCNI, napraviRed(p));
        }
        Files.move(Path.of(POMOCNI), Path.of(PUTANJA), StandardCopyOption.REPLACE_EXISTING);
    }

    private String napraviRed(Prijava p) {
        String stanje = "aktivna";
        if (p.isOtkazana()) {
            stanje = "otkazana";
        }
        return p.getStartniBroj() + ";" + p.getIme() + ";" + p.getPrezime() + ";" + p.getJmbg() + ";"
                + p.getEmail() + ";" + p.getIdTrke() + ";" + p.getMajica() + ";" + p.getDatumPrijave() + ";"
                + p.getPaket() + ";" + stanje;
    }
}
