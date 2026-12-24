package server;

import java.io.IOException;

public class PrekidVezeException extends IOException {

    public PrekidVezeException(String poruka) {
        super(poruka);
    }
}
