package hn.uth.poo.inventaplus.excepciones;

public class InventaPlusException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InventaPlusException(String mensaje) {
        super(mensaje);
    }

    public InventaPlusException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

