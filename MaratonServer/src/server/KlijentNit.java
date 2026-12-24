package server;

import domen.Korisnik;
import domen.Prijava;
import domen.Trka;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import servis.KorisnikServis;
import servis.MaratonException;
import servis.PrijavaServis;
import util.Validacija;

public class KlijentNit extends Thread {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    private final Socket soket;
    private PrijavaServis prijavaServis;
    private KorisnikServis korisnikServis;
    private BufferedReader ulaz;
    private PrintWriter izlaz;
    private Korisnik korisnik = null;
    private boolean kraj = false;

    public KlijentNit(Socket soket, PrijavaServis prijavaServis, KorisnikServis korisnikServis) {
        this.soket = soket;
        this.prijavaServis = prijavaServis;
        this.korisnikServis = korisnikServis;
    }

    @Override
    public void run() {
        System.out.println("Klijent povezan: " + soket.getRemoteSocketAddress());
        try (soket) {
            ulaz = new BufferedReader(new InputStreamReader(soket.getInputStream(), StandardCharsets.UTF_8));
            izlaz = new PrintWriter(new OutputStreamWriter(soket.getOutputStream(), StandardCharsets.UTF_8), true);
            izlaz.println("Uspesno ste povezani na server.");
            while (!kraj) {
                obradiIzbor();
            }
        } catch (IOException ex) {
            System.out.println("Veza prekinuta: " + ex.getMessage());
        }
        System.out.println("Klijent otisao: " + soket.getRemoteSocketAddress());
    }

    private void obradiIzbor() throws PrekidVezeException {
        try {
            if (korisnik == null) {
                meniGosta();
            } else {
                meniKorisnika();
            }
        } catch (PrekidVezeException ex) {
            throw ex;
        } catch (MaratonException ex) {
            izlaz.println("Nije uspelo: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("Greska sa podacima: " + ex.getMessage());
            izlaz.println("Greska na serveru, pokusajte kasnije.");
        }
    }

    private void meniGosta() throws IOException, MaratonException {
        izlaz.println("");
        izlaz.println("1. Broj preostalih mesta");
        izlaz.println("2. Prijava na trku");
        izlaz.println("3. Pregled prijava");
        izlaz.println("4. Registracija");
        izlaz.println("5. Login");
        izlaz.println("0. Izlaz");
        switch (procitaj("Izbor:")) {
            case "1":
                prikaziMesta();
                break;
            case "2":
                prijavaGosta();
                break;
            case "3":
                pregledGosta();
                break;
            case "4":
                registracija();
                break;
            case "5":
                login();
                break;
            case "0":
                zavrsi();
                break;
            default:
                izlaz.println("Nepoznata opcija.");
        }
    }

    private void meniKorisnika() throws IOException, MaratonException {
        izlaz.println("");
        izlaz.println("Korisnik: " + korisnik.getUsername());
        izlaz.println("1. Broj preostalih mesta");
        izlaz.println("2. Prijava na trku");
        izlaz.println("3. Moje prijave");
        izlaz.println("4. Izmena prijave");
        izlaz.println("5. Otkazivanje prijave");
        izlaz.println("6. Odjava");
        izlaz.println("0. Izlaz");
        switch (procitaj("Izbor:")) {
            case "1":
                prikaziMesta();
                break;
            case "2":
                prijavaKorisnika();
                break;
            case "3":
                prikaziPrijave(prijavaServis.vratiPrijave(korisnik.getJmbg()));
                break;
            case "4":
                izmenaPrijave();
                break;
            case "5":
                otkazivanjePrijave();
                break;
            case "6":
                korisnik = null;
                izlaz.println("Odjavljeni ste.");
                break;
            case "0":
                zavrsi();
                break;
            default:
                izlaz.println("Nepoznata opcija.");
        }
    }

    private void zavrsi() {
        izlaz.println("Dovidjenja.");
        izlaz.println("KRAJ");
        kraj = true;
    }

    private void prikaziMesta() throws IOException {
        for (Trka t : prijavaServis.vratiTrke()) {
            String red = t.getId() + ". " + t.getNaziv() + ", " + t.getPocetak().format(FORMAT)
                    + ", preostalo mesta: " + prijavaServis.preostalaMesta(t, Prijava.OBICAN)
                    + ", VIP: " + prijavaServis.preostalaMesta(t, Prijava.VIP);
            if (prijavaServis.prijaveZatvorene(t)) {
                red = red + " (prijave su zatvorene)";
            }
            izlaz.println(red);
        }
    }

    private void prijavaGosta() throws IOException, MaratonException {
        izlaz.println("Prazan unos prekida prijavu.");
        String ime = procitajObavezno("Ime:");
        String prezime = procitajObavezno("Prezime:");
        String jmbg = unesiJmbg();
        String email = unesiEmail();
        int idTrke = unesiTrku();
        String majica = unesiMajicu();
        Prijava p = prijavaServis.prijavi(ime, prezime, jmbg, email, idTrke, majica, Prijava.OBICAN);
        izlaz.println("Prijava je uspesna. Startni broj: " + p.getStartniBroj());
        posaljiPotvrdu(p);
    }

    private void prijavaKorisnika() throws IOException, MaratonException {
        izlaz.println("Prazan unos prekida prijavu.");
        int idTrke = unesiTrku();
        String majica = unesiMajicu();
        String paket = unesiPaket();
        Prijava p = prijavaServis.prijavi(korisnik.getIme(), korisnik.getPrezime(), korisnik.getJmbg(),
                korisnik.getEmail(), idTrke, majica, paket);
        izlaz.println("Prijava je uspesna. Startni broj: " + p.getStartniBroj());
        posaljiPotvrdu(p);
    }

    private void pregledGosta() throws IOException, MaratonException {
        String jmbg = unesiJmbg();
        String email = unesiEmail();
        prikaziPrijave(prijavaServis.vratiPrijave(jmbg, email));
    }

    private void prikaziPrijave(List<Prijava> prijave) throws IOException {
        if (prijave.isEmpty()) {
            izlaz.println("Nema prijava.");
        }
        for (Prijava p : prijave) {
            Trka t = prijavaServis.nadjiTrku(p.getIdTrke());
            izlaz.println("Startni broj: " + p.getStartniBroj() + ", " + t.getNaziv() + ", "
                    + t.getPocetak().format(FORMAT) + ", majica: " + p.getMajica()
                    + ", paket: " + p.getPaket() + ", status: " + prijavaServis.status(p, t));
        }
    }

    private void registracija() throws IOException, MaratonException {
        izlaz.println("Prazan unos prekida registraciju.");
        String username = unesi("Korisnicko ime:", "[A-Za-z0-9_]{3,20}",
                "Dozvoljena su slova, cifre i _, od 3 do 20 znakova.");
        String sifra = unesi("Sifra:", "\\S{4,}", "Sifra mora imati bar 4 znaka, bez razmaka.");
        String ime = procitajObavezno("Ime:");
        String prezime = procitajObavezno("Prezime:");
        String jmbg = unesiJmbg();
        String email = unesiEmail();
        korisnikServis.registruj(username, sifra, ime, prezime, jmbg, email);
        izlaz.println("Registracija je uspesna. Sada se mozete ulogovati.");
    }

    private void login() throws IOException, MaratonException {
        String username = procitajObavezno("Korisnicko ime:");
        String sifra = procitajObavezno("Sifra:");
        korisnik = korisnikServis.login(username, sifra);
        izlaz.println("Uspesan login.");
    }

    private void izmenaPrijave() throws IOException, MaratonException {
        prikaziPrijave(prijavaServis.vratiPrijave(korisnik.getJmbg()));
        izlaz.println("Prazan unos prekida izmenu.");
        int startniBroj = unesiBroj("Startni broj prijave:");
        prijavaServis.nadjiZaIzmenu(startniBroj, korisnik.getJmbg());
        izlaz.println("Unesite nove podatke (mogu biti isti kao stari).");
        int idTrke = unesiTrku();
        String majica = unesiMajicu();
        Prijava p = prijavaServis.izmeni(startniBroj, korisnik.getJmbg(), idTrke, majica);
        izlaz.println("Prijava je izmenjena.");
        posaljiPotvrdu(p);
    }

    private void otkazivanjePrijave() throws IOException, MaratonException {
        prikaziPrijave(prijavaServis.vratiPrijave(korisnik.getJmbg()));
        izlaz.println("Prazan unos prekida otkazivanje.");
        int startniBroj = unesiBroj("Startni broj prijave:");
        prijavaServis.otkazi(startniBroj, korisnik.getJmbg());
        izlaz.println("Prijava je otkazana.");
    }

    private void posaljiPotvrdu(Prijava p) throws IOException {
        Trka trka = prijavaServis.nadjiTrku(p.getIdTrke());
        izlaz.println("FAJL prijava-" + p.getStartniBroj() + ".txt");
        izlaz.println("Beogradski maraton 2027 - potvrda prijave");
        izlaz.println("Startni broj: " + p.getStartniBroj());
        izlaz.println("Ime: " + p.getIme());
        izlaz.println("Prezime: " + p.getPrezime());
        izlaz.println("JMBG: " + p.getJmbg());
        izlaz.println("E-mail: " + p.getEmail());
        izlaz.println("Trka: " + trka.getNaziv());
        izlaz.println("Datum i vreme starta: " + trka.getPocetak().format(FORMAT));
        izlaz.println("Velicina majice: " + p.getMajica());
        izlaz.println("Startni paket: " + p.getPaket());
        izlaz.println("Datum prijave: " + p.getDatumPrijave().format(FORMAT));
        if (prijavaServis.placaStartninu(p.getJmbg(), trka)) {
            izlaz.println("Startnina: placa se");
        } else {
            izlaz.println("Startnina: ne placa se");
        }
        izlaz.println("KRAJ_FAJLA");
    }

    private String procitaj(String poruka) throws PrekidVezeException {
        izlaz.println(poruka);
        izlaz.println("UNOS");
        String linija;
        try {
            linija = ulaz.readLine();
        } catch (IOException ex) {
            throw new PrekidVezeException(ex.getMessage());
        }
        if (linija == null) {
            throw new PrekidVezeException("klijent je zatvorio vezu");
        }
        return linija.trim();
    }

    private String procitajObavezno(String poruka) throws PrekidVezeException, MaratonException {
        String unos = procitaj(poruka);
        if (unos.isEmpty()) {
            throw new MaratonException("Unos je prekinut.");
        }
        return unos;
    }

    private String unesi(String poruka, String izraz, String greska) throws IOException, MaratonException {
        String unos = procitajObavezno(poruka);
        while (!unos.matches(izraz)) {
            izlaz.println(greska);
            unos = procitajObavezno(poruka);
        }
        return unos;
    }

    private String unesiJmbg() throws IOException, MaratonException {
        String jmbg = procitajObavezno("JMBG:");
        while (!Validacija.ispravanJmbg(jmbg)) {
            izlaz.println("JMBG nije ispravan.");
            jmbg = procitajObavezno("JMBG:");
        }
        return jmbg;
    }

    private String unesiEmail() throws IOException, MaratonException {
        String email = procitajObavezno("E-mail:");
        while (!Validacija.ispravanEmail(email)) {
            izlaz.println("E-mail nije ispravan.");
            email = procitajObavezno("E-mail:");
        }
        return email;
    }

    private int unesiTrku() throws IOException, MaratonException {
        prikaziMesta();
        int broj = unesiBroj("Broj trke:");
        while (prijavaServis.nadjiTrku(broj) == null) {
            izlaz.println("Trka sa tim brojem ne postoji.");
            broj = unesiBroj("Broj trke:");
        }
        return broj;
    }

    private String unesiMajicu() throws IOException, MaratonException {
        return unesi("Velicina majice (S, M, L, XL):", "(?i)S|M|L|XL", "Unesite S, M, L ili XL.").toUpperCase();
    }

    private String unesiPaket() throws IOException, MaratonException {
        String broj = unesi("Startni paket (1 - obican, 2 - VIP):", "1|2", "Unesite 1 ili 2.");
        if (broj.equals("2")) {
            return Prijava.VIP;
        }
        return Prijava.OBICAN;
    }

    private int unesiBroj(String poruka) throws IOException, MaratonException {
        return Integer.parseInt(unesi(poruka, "[0-9]{1,6}", "Unesite broj."));
    }
}
