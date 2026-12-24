package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Hes {

    public static String izracunaj(String username, String sifra) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String tekst = username.toLowerCase() + ":" + sifra;
            return HexFormat.of().formatHex(md.digest(tekst.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException(ex);
        }
    }
}
