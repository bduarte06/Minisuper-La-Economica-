package hn.uth.poo.inventaplus.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ProductoPerecedero extends Producto {

    public static final double TASA_ISV = 0.15;
    public static final double DESCUENTO_PRONTO_VENCIMIENTO = 0.20;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private LocalDate fechaVencimiento;

    public ProductoPerecedero(int id, String codigoBarra, String nombre, String marca,
            double precio, int existencia, Categoria categoria, Proveedor proveedor,
            LocalDate fechaVencimiento) {
        super(id, codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
        setFechaVencimiento(fechaVencimiento);
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria para un producto perecedero.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    @Override
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    @Override
    public Long getDiasParaVencer() {
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    @Override
    public boolean estaVencido() {
        return fechaVencimiento.isBefore(LocalDate.now());
    }

    @Override
    public TipoProducto getTipo() {
        return TipoProducto.PERECEDERO;
    }

    @Override
    public double calcularDescuento() {
        Long dias = getDiasParaVencer();

        if (dias != null && dias >= 0 && dias <= 3) {
            return Dinero.redondear(getPrecio() * DESCUENTO_PRONTO_VENCIMIENTO);
        }
        return 0.0;
    }

    @Override
    public double calcularImpuesto() {
        double baseConDescuento = getPrecio() - calcularDescuento();
        return Dinero.redondear(baseConDescuento * TASA_ISV);
    }

    @Override
    public double calcularPrecioFinal() {
        return Dinero.redondear(getPrecio() - calcularDescuento() + calcularImpuesto());
    }

    @Override
    public String getEstadoVencimiento() {
        if (estaVencido()) {
            return "VENCIDO";
        }
        Long dias = getDiasParaVencer();
        if (dias != null && dias == 0) {
            return "Vence hoy";
        }
        if (dias != null && dias <= 3) {
            return "Vence en " + dias + " dias";
        }
        return "Vence " + fechaVencimiento.format(FORMATO_FECHA);
    }

    @Override
    public String toString() {
        return super.toString() + " - Perecedero - vence " + fechaVencimiento.format(FORMATO_FECHA);
    }
}

