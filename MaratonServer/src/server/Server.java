package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import servis.KorisnikServis;
import servis.PrijavaServis;

public class Server {

    public static final int PORT = 9000;

    public static void main(String[] args) {
        PrijavaServis prijavaServis = new PrijavaServis();
        KorisnikServis korisnikServis = new KorisnikServis();
        try {
            prijavaServis.proveriPodatke();
            korisnikServis.proveriPodatke();
        } catch (IOException ex) {
            System.out.println("Podaci nisu ucitani: " + ex.getMessage());
            return;
        }

        try {
            ServerSocket serverSoket = new ServerSocket(PORT);
            System.out.println("Server je pokrenut na portu " + PORT);
            while (true) {
                Socket soket = serverSoket.accept();
                KlijentNit nit = new KlijentNit(soket, prijavaServis, korisnikServis);
                nit.start();
            }
        } catch (IOException ex) {
            System.out.println("Greska na serveru: " + ex.getMessage());
        }
    }
}
