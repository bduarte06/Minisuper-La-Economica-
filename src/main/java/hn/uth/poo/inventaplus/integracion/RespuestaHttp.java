package hn.uth.poo.inventaplus.integracion;

public class RespuestaHttp {

    private final String metodo;
    private final String url;
    private final int codigo;
    private final String cuerpo;

    public RespuestaHttp(String metodo, String url, int codigo, String cuerpo) {
        this.metodo = metodo;
        this.url = url;
        this.codigo = codigo;
        this.cuerpo = cuerpo == null ? "" : cuerpo;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getUrl() {
        return url;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public boolean esExito() {
        return codigo >= 200 && codigo < 300;
    }
}

