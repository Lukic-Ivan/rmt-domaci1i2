package repository;

import domen.Gradjanin;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import util.Fajl;

public class GradjaninRepository {

    private static final String PUTANJA = "podaci/gradjani.txt";

    public List<Gradjanin> vratiSve() throws IOException {
        List<Gradjanin> gradjani = new ArrayList<>();
        for (String red : Fajl.procitajRedove(PUTANJA)) {
            String[] d = red.split(";");
            if (d.length != 3) {
                throw new IOException("Neispravan red u " + PUTANJA + ": " + red);
            }
            gradjani.add(new Gradjanin(d[0], d[1], d[2]));
        }
        return gradjani;
    }

    public Gradjanin nadji(String jmbg, String ime, String prezime) throws IOException {
        for (Gradjanin g : vratiSve()) {
            if (g.getJmbg().equals(jmbg) && g.getIme().equalsIgnoreCase(ime)
                    && g.getPrezime().equalsIgnoreCase(prezime)) {
                return g;
            }
        }
        return null;
    }
}
