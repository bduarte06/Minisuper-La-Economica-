package hn.uth.poo.inventaplus.modelo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoTest {

    private Categoria categoria() {
        return new Categoria(1, "Abarrotes", "");
    }

    private Proveedor proveedor() {
        return new Proveedor(1, "Proveedor", "", "", "");
    }

    @Test
    void gravadoAgregaQuincePorCientoDeIsv() {
        Producto producto = new ProductoGravado(1, "11111111", "Arroz", "Marca",
                100.00, 10, categoria(), proveedor());

        assertEquals(15.00, producto.calcularImpuesto(), 0.001);
        assertEquals(0.00, producto.calcularDescuento(), 0.001);
        assertEquals(115.00, producto.calcularPrecioFinal(), 0.001);
    }

    @Test
    void exentoNoPagaIsv() {
        Producto producto = new ProductoExento(2, "22222222", "Agua", "Marca",
                18.00, 10, categoria(), proveedor());

        assertEquals(0.00, producto.calcularImpuesto(), 0.001);
        assertEquals(18.00, producto.calcularPrecioFinal(), 0.001);
    }

    @Test
    void perecederoConTresDiasDescuentaVeintePorCiento() {
        Producto producto = new ProductoPerecedero(3, "33333333", "Yogurt", "Marca",
                100.00, 10, categoria(), proveedor(), LocalDate.now().plusDays(3));

        assertEquals(20.00, producto.calcularDescuento(), 0.001);
        assertEquals(12.00, producto.calcularImpuesto(), 0.001);
        assertEquals(92.00, producto.calcularPrecioFinal(), 0.001);
        assertFalse(producto.estaVencido());
    }

    @Test
    void perecederoLejanoPagaIsvSinDescuento() {
        Producto producto = new ProductoPerecedero(4, "44444444", "Queso", "Marca",
                100.00, 10, categoria(), proveedor(), LocalDate.now().plusDays(10));

        assertEquals(0.00, producto.calcularDescuento(), 0.001);
        assertEquals(115.00, producto.calcularPrecioFinal(), 0.001);
    }

    @Test
    void perecederoVencidoSeDetecta() {
        Producto producto = new ProductoPerecedero(5, "55555555", "Pan", "Marca",
                30.00, 10, categoria(), proveedor(), LocalDate.now().minusDays(1));

        assertTrue(producto.estaVencido());
        assertTrue(producto.getEstadoVencimiento().contains("VENCIDO"));
    }
}

