package servis;

import domen.Gradjanin;
import domen.Korisnik;
import java.io.IOException;
import repository.GradjaninRepository;
import repository.KorisnikRepository;
import util.Hes;

public class KorisnikServis {

    private GradjaninRepository gradjaninRepository = new GradjaninRepository();
    private KorisnikRepository korisnikRepository = new KorisnikRepository();

    public synchronized void proveriPodatke() throws IOException {
        korisnikRepository.vratiSve();
    }

    public synchronized void registruj(String username, String sifra, String ime, String prezime,
            String jmbg, String email) throws MaratonException, IOException {
        Gradjanin g = gradjaninRepository.nadji(jmbg, ime, prezime);
        if (g == null) {
            throw new MaratonException("Ime i prezime ne odgovaraju unetom JMBG-u.");
        }
        for (Korisnik k : korisnikRepository.vratiSve()) {
            if (k.getUsername().equalsIgnoreCase(username)) {
                throw new MaratonException("Korisnicko ime je zauzeto.");
            }
            if (k.getJmbg().equals(jmbg)) {
                throw new MaratonException("Vec postoji korisnik sa tim JMBG-om.");
            }
        }
        korisnikRepository.dodaj(new Korisnik(username, Hes.izracunaj(username, sifra),
                g.getIme(), g.getPrezime(), jmbg, email));
    }

    public synchronized Korisnik login(String username, String sifra) throws MaratonException, IOException {
        for (Korisnik k : korisnikRepository.vratiSve()) {
            if (k.getUsername().equalsIgnoreCase(username)
                    && k.getSifra().equals(Hes.izracunaj(username, sifra))) {
                return k;
            }
        }
        throw new MaratonException("Pogresno korisnicko ime ili sifra.");
    }
}
