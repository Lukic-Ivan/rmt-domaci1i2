package repository;

import domen.Trka;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import util.Fajl;

public class TrkaRepository {

    private static final String PUTANJA = "podaci/trke.txt";

    public List<Trka> vratiSve() throws IOException {
        List<Trka> trke = new ArrayList<>();
        for (String red : Fajl.procitajRedove(PUTANJA)) {
            try {
                String[] d = red.split(";");
                trke.add(new Trka(Integer.parseInt(d[0]), d[1], LocalDateTime.parse(d[2]),
                        Integer.parseInt(d[3]), Integer.parseInt(d[4])));
            } catch (RuntimeException ex) {
                throw new IOException("Neispravan red u " + PUTANJA + ": " + red);
            }
        }
        return trke;
    }

    public Trka nadji(int id) throws IOException {
        for (Trka t : vratiSve()) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }
}
