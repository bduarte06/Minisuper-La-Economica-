package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.DetalleVenta;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import hn.uth.poo.inventaplus.modelo.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void guardar(Venta venta) {
        String insertarVenta = "INSERT INTO venta (fecha, subtotal, descuento, impuesto, total) "
                + "VALUES (?, ?, ?, ?, ?)";
        String insertarDetalle = "INSERT INTO detalle_venta "
                + "(venta_id, producto_id, cantidad, precio_unitario, subtotal, descuento, impuesto, total) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String descontar = "UPDATE producto SET existencia = existencia - ? "
                + "WHERE id = ? AND existencia >= ?";

        try (Connection conexion = ConexionSQLite.conectar()) {
            conexion.setAutoCommit(false);
            try {
                int numeroVenta;
                try (PreparedStatement sentencia = conexion.prepareStatement(insertarVenta, Statement.RETURN_GENERATED_KEYS)) {
                    sentencia.setString(1, venta.getFecha().format(FORMATO_FECHA));
                    sentencia.setDouble(2, venta.getSubtotal());
                    sentencia.setDouble(3, venta.getDescuento());
                    sentencia.setDouble(4, venta.getImpuesto());
                    sentencia.setDouble(5, venta.getTotal());
                    sentencia.executeUpdate();
                    try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                        if (llaves.next()) {
                            numeroVenta = llaves.getInt(1);
                        } else {
                            throw new SQLException("No se obtuvo el numero de venta.");
                        }
                    }
                }

                try (PreparedStatement detalleStmt = conexion.prepareStatement(insertarDetalle);
                        PreparedStatement descontarStmt = conexion.prepareStatement(descontar)) {
                    for (DetalleVenta detalle : venta.getDetalles()) {
                        detalleStmt.setInt(1, numeroVenta);
                        detalleStmt.setInt(2, detalle.getProducto().getId());
                        detalleStmt.setInt(3, detalle.getCantidad());
                        detalleStmt.setDouble(4, detalle.getPrecioUnitario());
                        detalleStmt.setDouble(5, detalle.getSubtotal());
                        detalleStmt.setDouble(6, detalle.getDescuento());
                        detalleStmt.setDouble(7, detalle.getImpuesto());
                        detalleStmt.setDouble(8, detalle.getTotal());
                        detalleStmt.executeUpdate();

                        descontarStmt.setInt(1, detalle.getCantidad());
                        descontarStmt.setInt(2, detalle.getProducto().getId());
                        descontarStmt.setInt(3, detalle.getCantidad());
                        if (descontarStmt.executeUpdate() == 0) {
                            throw new SQLException("SIN_EXISTENCIA:" + detalle.getProducto().getNombre());
                        }
                    }
                }

                conexion.commit();
                venta.setNumero(numeroVenta);
            } catch (SQLException e) {
                conexion.rollback();
                String mensaje = "No se pudo guardar la venta. No se desconto ninguna existencia.";
                if (e.getMessage() != null && e.getMessage().startsWith("SIN_EXISTENCIA:")) {
                    String producto = e.getMessage().substring("SIN_EXISTENCIA:".length());
                    mensaje = "La existencia de " + producto + " cambio. No se guardo la venta.";
                }
                throw new PersistenciaException(mensaje, e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la venta.", e);
        }
    }

    public List<Venta> listarDelDia(LocalDate fecha) {
        String sql = "SELECT v.id, v.fecha, v.subtotal, v.descuento, v.impuesto, v.total, "
                + "COALESCE((SELECT SUM(d.cantidad) FROM detalle_venta d WHERE d.venta_id = v.id), 0) AS unidades "
                + "FROM venta v WHERE date(v.fecha) = date(?) ORDER BY v.fecha DESC, v.id DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, fecha.toString());
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Venta(
                            rs.getInt("id"),
                            leerFecha(rs.getString("fecha")),
                            rs.getInt("unidades"),
                            rs.getDouble("subtotal"),
                            rs.getDouble("descuento"),
                            rs.getDouble("impuesto"),
                            rs.getDouble("total")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron leer las ventas del dia.", e);
        }
    }

    public ResumenDia resumenDelDia(LocalDate fecha) {
        String sqlTotales = "SELECT COUNT(*) AS ventas, "
                + "COALESCE(SUM(subtotal), 0) AS subtotal, "
                + "COALESCE(SUM(descuento), 0) AS descuento, "
                + "COALESCE(SUM(impuesto), 0) AS impuesto, "
                + "COALESCE(SUM(total), 0) AS total "
                + "FROM venta WHERE date(fecha) = date(?)";
        String sqlUnidades = "SELECT COALESCE(SUM(d.cantidad), 0) AS unidades "
                + "FROM detalle_venta d JOIN venta v ON v.id = d.venta_id "
                + "WHERE date(v.fecha) = date(?)";
        try (Connection conexion = ConexionSQLite.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sqlTotales);
                PreparedStatement sentenciaUnidades = conexion.prepareStatement(sqlUnidades)) {
            sentencia.setString(1, fecha.toString());
            sentenciaUnidades.setString(1, fecha.toString());

            int ventas = 0;
            double subtotal = 0;
            double descuento = 0;
            double impuesto = 0;
            double total = 0;
            try (ResultSet rs = sentencia.executeQuery()) {
                if (rs.next()) {
                    ventas = rs.getInt("ventas");
                    subtotal = rs.getDouble("subtotal");
                    descuento = rs.getDouble("descuento");
                    impuesto = rs.getDouble("impuesto");
                    total = rs.getDouble("total");
                }
            }
            int unidades = 0;
            try (ResultSet rs = sentenciaUnidades.executeQuery()) {
                if (rs.next()) {
                    unidades = rs.getInt("unidades");
                }
            }
            return new ResumenDia(fecha, ventas, unidades, subtotal, descuento, impuesto, total);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo calcular el resumen del dia.", e);
        }
    }

    private LocalDateTime leerFecha(String texto) {
        if (texto == null) {
            return LocalDateTime.now();
        }
        return LocalDateTime.parse(texto.replace(' ', 'T'));
    }
}

