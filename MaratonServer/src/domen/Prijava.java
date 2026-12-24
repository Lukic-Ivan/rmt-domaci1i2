package domen;

import java.time.LocalDateTime;

public class Prijava {

    public static final String OBICAN = "OBICAN";
    public static final String VIP = "VIP";

    private int startniBroj;
    private String ime;
    private String prezime;
    private String jmbg;
    private String email;
    private int idTrke;
    private String majica;
    private LocalDateTime datumPrijave;
    private String paket;
    private boolean otkazana;

    public Prijava(int startniBroj, String ime, String prezime, String jmbg, String email,
            int idTrke, String majica, LocalDateTime datumPrijave, String paket, boolean otkazana) {
        this.startniBroj = startniBroj;
        this.ime = ime;
        this.prezime = prezime;
        this.jmbg = jmbg;
        this.email = email;
        this.idTrke = idTrke;
        this.majica = majica;
        this.datumPrijave = datumPrijave;
        this.paket = paket;
        this.otkazana = otkazana;
    }

    public int getStartniBroj() {
        return startniBroj;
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

    public int getIdTrke() {
        return idTrke;
    }

    public void setIdTrke(int idTrke) {
        this.idTrke = idTrke;
    }

    public String getMajica() {
        return majica;
    }

    public void setMajica(String majica) {
        this.majica = majica;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public String getPaket() {
        return paket;
    }

    public boolean isOtkazana() {
        return otkazana;
    }

    public void setOtkazana(boolean otkazana) {
        this.otkazana = otkazana;
    }
}
