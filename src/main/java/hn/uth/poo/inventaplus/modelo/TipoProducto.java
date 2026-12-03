package hn.uth.poo.inventaplus.modelo;

public enum TipoProducto {

    GRAVADO("Gravado"),
    EXENTO("Exento"),
    PERECEDERO("Perecedero");

    private final String etiqueta;

    TipoProducto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public static TipoProducto desdeTexto(String texto) {
        if (texto == null) {
            return GRAVADO;
        }
        for (TipoProducto tipo : values()) {
            if (tipo.name().equalsIgnoreCase(texto) || tipo.etiqueta.equalsIgnoreCase(texto)) {
                return tipo;
            }
        }
        return GRAVADO;
    }
}

