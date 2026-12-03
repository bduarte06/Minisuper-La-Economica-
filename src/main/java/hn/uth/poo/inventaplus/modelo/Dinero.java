package hn.uth.poo.inventaplus.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class Dinero {

    private Dinero() {
    }

    public static double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static String formatear(double valor) {
        DecimalFormatSymbols simbolos = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formato = new DecimalFormat("#,##0.00", simbolos);
        return "L " + formato.format(redondear(valor));
    }

    public static String sinMoneda(double valor) {
        DecimalFormatSymbols simbolos = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formato = new DecimalFormat("#,##0.00", simbolos);
        return formato.format(redondear(valor));
    }
}

