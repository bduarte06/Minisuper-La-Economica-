package hn.uth.poo.inventaplus.excepciones;

public class ApiException extends InventaPlusException {

    private static final long serialVersionUID = 1L;

    public enum TipoError {
        SIN_CONEXION,
        TIEMPO_AGOTADO,
        HTTP,
        NO_ENCONTRADO,
        JSON_INVALIDO,
        VALIDACION
    }

    private final TipoError tipo;
    private final int codigoHttp;

    public ApiException(TipoError tipo, String mensaje) {
        this(tipo, -1, mensaje);
    }

    public ApiException(TipoError tipo, int codigoHttp, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
        this.codigoHttp = codigoHttp;
    }

    public TipoError getTipo() {
        return tipo;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }

    public String getMensajeUsuario() {
        switch (tipo) {
            case SIN_CONEXION:
                return "No hay conexion a Internet. Revise la red e intente de nuevo.";
            case TIEMPO_AGOTADO:
                return "El servidor tardo demasiado en responder. Intente otra vez.";
            case HTTP:
                return "El servidor respondio con HTTP " + codigoHttp + ".";
            case NO_ENCONTRADO:
                return "No se encontro informacion para ese codigo. Puede escribir los datos a mano.";
            case JSON_INVALIDO:
                return "La respuesta del servidor no tiene un formato JSON valido.";
            case VALIDACION:
                return getMessage();
            default:
                return getMessage();
        }
    }
}

