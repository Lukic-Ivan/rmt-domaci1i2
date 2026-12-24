package domen;

import java.time.LocalDateTime;

public class Trka {

    private int id;
    private String naziv;
    private LocalDateTime pocetak;
    private int brojMesta;
    private int brojVipMesta;

    public Trka(int id, String naziv, LocalDateTime pocetak, int brojMesta, int brojVipMesta) {
        this.id = id;
        this.naziv = naziv;
        this.pocetak = pocetak;
        this.brojMesta = brojMesta;
        this.brojVipMesta = brojVipMesta;
    }

    public int getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public LocalDateTime getPocetak() {
        return pocetak;
    }

    public int getBrojMesta() {
        return brojMesta;
    }

    public int getBrojVipMesta() {
        return brojVipMesta;
    }
}
