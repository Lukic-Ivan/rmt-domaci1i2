package util;

import java.time.DateTimeException;
import java.time.LocalDate;

public class Validacija {

    public static boolean ispravanJmbg(String jmbg) {
        if (!jmbg.matches("[0-9]{13}")) {
            return false;
        }
        try {
            if (datumRodjenja(jmbg).isAfter(LocalDate.now())) {
                return false;
            }
        } catch (DateTimeException ex) {
            return false;
        }
        return kontrolnaCifra(jmbg) == cifra(jmbg, 12);
    }

    public static LocalDate datumRodjenja(String jmbg) {
        int dan = Integer.parseInt(jmbg.substring(0, 2));
        int mesec = Integer.parseInt(jmbg.substring(2, 4));
        int godina = Integer.parseInt(jmbg.substring(4, 7));
        if (godina >= 900) {
            godina = godina + 1000;
        } else {
            godina = godina + 2000;
        }
        return LocalDate.of(godina, mesec, dan);
    }

    private static int kontrolnaCifra(String jmbg) {
        int[] tezine = {7, 6, 5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
        int zbir = 0;
        for (int i = 0; i < 12; i++) {
            zbir = zbir + tezine[i] * cifra(jmbg, i);
        }
        int k = 11 - zbir % 11;
        if (k > 9) {
            k = 0;
        }
        return k;
    }

    private static int cifra(String s, int i) {
        return s.charAt(i) - '0';
    }

    public static boolean ispravanEmail(String email) {
        return email.matches("[A-Za-z0-9_+-]+(\\.[A-Za-z0-9_+-]+)*@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}");
    }
}
