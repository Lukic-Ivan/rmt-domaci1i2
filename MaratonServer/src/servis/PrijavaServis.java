package servis;

import domen.Gradjanin;
import domen.Prijava;
import domen.Trka;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import repository.GradjaninRepository;
import repository.PrijavaRepository;
import repository.TrkaRepository;
import util.Validacija;

public class PrijavaServis {

    private static final int SATI_PRE_STARTA = 48;

    private GradjaninRepository gradjaninRepository = new GradjaninRepository();
    private TrkaRepository trkaRepository = new TrkaRepository();
    private PrijavaRepository prijavaRepository = new PrijavaRepository();

    public synchronized void proveriPodatke() throws IOException {
        gradjaninRepository.vratiSve();
        trkaRepository.vratiSve();
        for (Prijava p : prijavaRepository.vratiSve()) {
            if (trkaRepository.nadji(p.getIdTrke()) == null) {
                throw new IOException("prijava " + p.getStartniBroj() + " je za trku koja ne postoji");
            }
        }
    }

    public synchronized List<Trka> vratiTrke() throws IOException {
        return trkaRepository.vratiSve();
    }

    public synchronized Trka nadjiTrku(int id) throws IOException {
        return trkaRepository.nadji(id);
    }

    public synchronized int preostalaMesta(Trka trka, String paket) throws IOException {
        int slobodno = trka.getBrojMesta();
        if (paket.equals(Prijava.VIP)) {
            slobodno = trka.getBrojVipMesta();
        }
        for (Prijava p : prijavaRepository.vratiSve()) {
            if (!p.isOtkazana() && p.getIdTrke() == trka.getId() && p.getPaket().equals(paket)) {
                slobodno--;
            }
        }
        return slobodno;
    }

    public synchronized Prijava prijavi(String ime, String prezime, String jmbg, String email,
            int idTrke, String majica, String paket) throws MaratonException, IOException {
        Gradjanin g = gradjaninRepository.nadji(jmbg, ime, prezime);
        if (g == null) {
            throw new MaratonException("Ime i prezime ne odgovaraju unetom JMBG-u.");
        }
        Prijava nova = new Prijava(prijavaRepository.sledeciStartniBroj(), g.getIme(), g.getPrezime(), jmbg,
                email, idTrke, majica, LocalDateTime.now().withNano(0), paket, false);
        proveriPravila(nova);
        prijavaRepository.dodaj(nova);
        return nova;
    }

    private void proveriPravila(Prijava prijava) throws MaratonException, IOException {
        Trka trka = trkaRepository.nadji(prijava.getIdTrke());
        if (trka == null) {
            throw new MaratonException("Trka ne postoji.");
        }
        if (prijaveZatvorene(trka)) {
            throw new MaratonException("Prijave za ovu trku su zatvorene (" + SATI_PRE_STARTA + "h pre starta).");
        }
        for (Prijava p : vratiPrijave(prijava.getJmbg())) {
            if (!p.isOtkazana() && p.getStartniBroj() != prijava.getStartniBroj()) {
                Trka druga = trkaRepository.nadji(p.getIdTrke());
                if (istiDan(druga, trka)) {
                    throw new MaratonException("Vec imate prijavu za taj dan: " + druga.getNaziv() + ".");
                }
            }
        }
        if (preostalaMesta(trka, prijava.getPaket()) <= 0) {
            throw new MaratonException("Nema vise slobodnih mesta za ovu trku i paket.");
        }
    }

    public synchronized List<Prijava> vratiPrijave(String jmbg) throws IOException {
        List<Prijava> rezultat = new ArrayList<>();
        for (Prijava p : prijavaRepository.vratiSve()) {
            if (p.getJmbg().equals(jmbg)) {
                rezultat.add(p);
            }
        }
        return rezultat;
    }

    public synchronized List<Prijava> vratiPrijave(String jmbg, String email) throws IOException {
        List<Prijava> rezultat = new ArrayList<>();
        for (Prijava p : vratiPrijave(jmbg)) {
            if (p.getEmail().equalsIgnoreCase(email)) {
                rezultat.add(p);
            }
        }
        return rezultat;
    }

    public synchronized Prijava nadjiZaIzmenu(int startniBroj, String jmbg) throws MaratonException, IOException {
        for (Prijava p : vratiPrijave(jmbg)) {
            if (p.getStartniBroj() == startniBroj && !p.isOtkazana()) {
                if (prijaveZatvorene(trkaRepository.nadji(p.getIdTrke()))) {
                    throw new MaratonException("Prijava vise ne moze da se menja (" + SATI_PRE_STARTA + "h pre starta).");
                }
                return p;
            }
        }
        throw new MaratonException("Nemate aktivnu prijavu sa tim startnim brojem.");
    }

    public synchronized Prijava izmeni(int startniBroj, String jmbg, int idTrke, String majica)
            throws MaratonException, IOException {
        Prijava p = nadjiZaIzmenu(startniBroj, jmbg);
        boolean novaTrka = p.getIdTrke() != idTrke;
        p.setIdTrke(idTrke);
        p.setMajica(majica);
        if (novaTrka) {
            proveriPravila(p);
        }
        prijavaRepository.izmeni(p);
        return p;
    }

    public synchronized void otkazi(int startniBroj, String jmbg) throws MaratonException, IOException {
        Prijava p = nadjiZaIzmenu(startniBroj, jmbg);
        p.setOtkazana(true);
        prijavaRepository.izmeni(p);
    }

    public String status(Prijava p, Trka trka) {
        if (p.isOtkazana()) {
            return "otkazana";
        }
        if (LocalDateTime.now().isAfter(trka.getPocetak())) {
            return "zavrsena";
        }
        if (prijaveZatvorene(trka)) {
            return "zakljucana";
        }
        return "u obradi";
    }

    public boolean prijaveZatvorene(Trka trka) {
        return LocalDateTime.now().isAfter(trka.getPocetak().minusHours(SATI_PRE_STARTA));
    }

    public boolean placaStartninu(String jmbg, Trka trka) {
        LocalDate danTrke = trka.getPocetak().toLocalDate();
        int godine = Period.between(Validacija.datumRodjenja(jmbg), danTrke).getYears();
        return godine >= 18 && godine <= 70;
    }

    private boolean istiDan(Trka a, Trka b) {
        return a.getPocetak().toLocalDate().equals(b.getPocetak().toLocalDate());
    }
}
