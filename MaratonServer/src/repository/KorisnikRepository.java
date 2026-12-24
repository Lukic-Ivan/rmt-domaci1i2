package repository;

import domen.Korisnik;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import util.Fajl;

public class KorisnikRepository {

    private static final String PUTANJA = "podaci/korisnici.txt";

    public List<Korisnik> vratiSve() throws IOException {
        List<Korisnik> korisnici = new ArrayList<>();
        if (!new File(PUTANJA).exists()) {
            return korisnici;
        }
        for (String red : Fajl.procitajRedove(PUTANJA)) {
            String[] d = red.split(";");
            if (d.length != 6) {
                throw new IOException("Neispravan red u " + PUTANJA + ": " + red);
            }
            korisnici.add(new Korisnik(d[0], d[1], d[2], d[3], d[4], d[5]));
        }
        return korisnici;
    }

    public void dodaj(Korisnik k) throws IOException {
        Fajl.dodajRed(PUTANJA, k.getUsername() + ";" + k.getSifra() + ";" + k.getIme() + ";"
                + k.getPrezime() + ";" + k.getJmbg() + ";" + k.getEmail());
    }
}
