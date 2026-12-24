package domen;

public class Korisnik {

    private String username;
    private String sifra;
    private String ime;
    private String prezime;
    private String jmbg;
    private String email;

    public Korisnik(String username, String sifra, String ime, String prezime, String jmbg, String email) {
        this.username = username;
        this.sifra = sifra;
        this.ime = ime;
        this.prezime = prezime;
        this.jmbg = jmbg;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public String getSifra() {
        return sifra;
    }

    public String getIme() {
        return ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public String getJmbg() {
        return jmbg;
    }

    public String getEmail() {
        return email;
    }
}
