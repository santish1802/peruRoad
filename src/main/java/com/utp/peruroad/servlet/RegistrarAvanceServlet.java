package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = { "/taller/registrar-avance/*" })
public class RegistrarAvanceServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(RegistrarAvanceServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            response.sendRedirect(request.getContextPath() + "/taller/en-proceso");
            return;
        }

        int idOrden = Integer.parseInt(pathInfo.substring(1));

        Map<String, Object> orden = new HashMap<>();
        List<Map<String, Object>> productosConStock = new ArrayList<>();
        List<Map<String, Object>> avances = new ArrayList<>();

        String sqlOrden = """
                    SELECT o.ID_Orden, o.ID_Sede, o.ID_Vehiculo, o.Tipo_Orden, o.Motivo_Descripcion,
                           o.Estado, o.ID_Tecnico_Asignado, v.Placa, v.Marca, v.Modelo, s.Nombre_Sede
                    FROM orden_trabajo o
                    JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
                    JOIN sede s ON o.ID_Sede = s.ID_Sede
                    WHERE o.ID_Orden = ?
                """;

        // 🚨 CAMBIO CLAVE 1: Solo productos con stock en la sede de la orden.
        String sqlProductosConStock = """
                    SELECT DISTINCT p.ID_Producto, p.Descripcion, p.Precio_Unitario
                    FROM producto p
                    JOIN stock_almacen sa ON p.ID_Producto = sa.ID_Producto
                    JOIN almacen a ON sa.ID_Almacen = a.ID_Almacen
                    WHERE a.ID_Sede = (SELECT ID_Sede FROM orden_trabajo WHERE ID_Orden = ?)
                    AND sa.Stock_Actual > 0
                    ORDER BY p.Descripcion ASC
                """;

        String sqlAvances = """
                    SELECT r.ID_Orden_Repuesto, p.Descripcion AS Producto, r.Cantidad_Utilizada,
                           r.Precio_Unitario_Al_Usar, (r.Cantidad_Utilizada * r.Precio_Unitario_Al_Usar) AS Total,
                           a.Descripcion AS Almacen
                    FROM orden_repuestos r
                    JOIN producto p ON r.ID_Producto = p.ID_Producto
                    JOIN almacen a ON r.ID_Almacen_Origen = a.ID_Almacen
                    WHERE r.ID_Orden = ?
                    ORDER BY r.ID_Orden_Repuesto DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement psOrden = conn.prepareStatement(sqlOrden);
                PreparedStatement psProd = conn.prepareStatement(sqlProductosConStock);
                PreparedStatement psAvances = conn.prepareStatement(sqlAvances)) {

            // 🔹 Datos de la orden (para obtener ID_Sede)
            psOrden.setInt(1, idOrden);
            try (ResultSet rs = psOrden.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData md = rs.getMetaData();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        orden.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                }
            }

            // 🔹 Lista de productos CON STOCK en la Sede de la Orden
            psProd.setInt(1, idOrden); // Usa ID_Orden para filtrar por Sede
            try (ResultSet rs = psProd.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("ID_Producto", rs.getInt("ID_Producto"));
                    fila.put("Descripcion", rs.getString("Descripcion"));
                    fila.put("Precio_Unitario", rs.getBigDecimal("Precio_Unitario"));
                    productosConStock.add(fila);
                }
            }

            // 🔹 Avances (repuestos ya registrados)
            psAvances.setInt(1, idOrden);
            try (ResultSet rs = psAvances.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("Producto", rs.getString("Producto"));
                    fila.put("Almacen", rs.getString("Almacen"));
                    fila.put("Cantidad_Utilizada", rs.getInt("Cantidad_Utilizada"));
                    fila.put("Precio_Unitario_Al_Usar", rs.getBigDecimal("Precio_Unitario_Al_Usar"));
                    fila.put("Total", rs.getBigDecimal("Total"));
                    avances.add(fila);
                }
            }

            request.setAttribute("orden", orden);
            request.setAttribute("productos", productosConStock);
            request.setAttribute("avances", avances);
            request.setAttribute("idOrden", idOrden);

            // 🚨 NOTA: Se ha eliminado request.setAttribute("almacenes", ...);
            request.getRequestDispatcher("/jsp/registrar-avance.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error cargando datos de la orden", e);
            response.sendRedirect(request.getContextPath() + "/taller/en-proceso");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int idOrden = Integer.parseInt(request.getParameter("idOrden"));
        String prodParam = request.getParameter("idProducto");
        String cantParam = request.getParameter("cantidad");

        BigDecimal horas = parseBigDecimal(request.getParameter("horas"));
        BigDecimal costoHora = parseBigDecimal(request.getParameter("costoHora"));
        BigDecimal costoManoObra = horas.multiply(costoHora);
        BigDecimal costoRepuestos = BigDecimal.ZERO;

        // 🚨 CAMBIO 1: Declarar 'conn' fuera del try
        Connection conn = null;

        try {
            // 🚨 CAMBIO 2: Asignar 'conn' dentro del try (sin try-with-resources)
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Obtener ID_Sede de la orden
            // (Código para obtener idSede y precioUnitario, buscar idAlmacenOrigen, etc.)
            // ... (El resto del código de doPost permanece igual en su lógica) ...
            int idSede = 0;
            int idAlmacenOrigen = 0;
            BigDecimal precioUnitario = BigDecimal.ZERO;

            try (PreparedStatement ps = conn.prepareStatement("SELECT ID_Sede FROM orden_trabajo WHERE ID_Orden = ?")) {
                ps.setInt(1, idOrden);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idSede = rs.getInt("ID_Sede");
                    }
                }
            }

            // 🔹 Solo registrar repuesto si se seleccionó uno
            if (prodParam != null && !prodParam.isEmpty()) {
                int idProducto = Integer.parseInt(prodParam);
                int cantidad = Integer.parseInt(cantParam);

                // Buscar el ID_Almacen con stock suficiente dentro de la Sede
                String sqlFindStock = """
                            SELECT sa.ID_Almacen, p.Precio_Unitario
                            FROM stock_almacen sa
                            JOIN almacen a ON sa.ID_Almacen = a.ID_Almacen
                            JOIN producto p ON sa.ID_Producto = p.ID_Producto
                            WHERE a.ID_Sede = ? AND sa.ID_Producto = ? AND sa.Stock_Actual >= ?
                            LIMIT 1
                        """;

                try (PreparedStatement psFind = conn.prepareStatement(sqlFindStock)) {
                    psFind.setInt(1, idSede);
                    psFind.setInt(2, idProducto);
                    psFind.setInt(3, cantidad);
                    try (ResultSet rs = psFind.executeQuery()) {
                        if (rs.next()) {
                            idAlmacenOrigen = rs.getInt("ID_Almacen");
                            precioUnitario = rs.getBigDecimal("Precio_Unitario");
                        } else {
                            throw new SQLException(
                                    "Stock insuficiente o producto no disponible en la Sede de la orden.");
                        }
                    }
                }

                costoRepuestos = precioUnitario.multiply(BigDecimal.valueOf(cantidad));

                // Inserta repuesto usado
                String sqlInsert = """
                            INSERT INTO orden_repuestos (ID_Orden, ID_Producto, ID_Almacen_Origen, Cantidad_Utilizada, Precio_Unitario_Al_Usar)
                            VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, idOrden);
                    ps.setInt(2, idProducto);
                    ps.setInt(3, idAlmacenOrigen);
                    ps.setInt(4, cantidad);
                    ps.setBigDecimal(5, precioUnitario);
                    ps.executeUpdate();
                }

                // Actualiza stock
                try (PreparedStatement psStock = conn.prepareStatement(
                        "UPDATE stock_almacen SET Stock_Actual = Stock_Actual - ? WHERE ID_Producto = ? AND ID_Almacen = ?")) {
                    psStock.setInt(1, cantidad);
                    psStock.setInt(2, idProducto);
                    psStock.setInt(3, idAlmacenOrigen);
                    psStock.executeUpdate();
                }
            }

            // 🔹 Actualiza totales (Mano de Obra y Repuestos)
            String sqlUpdate = """
                        UPDATE orden_trabajo
                        SET Horas_Trabajadas = COALESCE(Horas_Trabajadas, 0) + ?,
                            Costo_Mano_Obra = COALESCE(Costo_Mano_Obra, 0) + ?,
                            Costo_Repuestos = COALESCE(Costo_Repuestos, 0) + ?
                        WHERE ID_Orden = ?
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setBigDecimal(1, horas);
                ps.setBigDecimal(2, costoManoObra);
                ps.setBigDecimal(3, costoRepuestos);
                ps.setInt(4, idOrden);
                ps.executeUpdate();
            }

            conn.commit();
            response.sendRedirect(request.getContextPath() + "/taller/registrar-avance/" + idOrden);

        } catch (SQLException e) {
            try {
                // 🚨 CORRECCIÓN FINAL: 'conn' es visible aquí y puede hacer rollback.
                if (conn != null) {
                    conn.rollback();
                }
                LOGGER.log(Level.SEVERE, "Error al registrar avance, rollback ejecutado", e);
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Error al hacer rollback", ex);
            }
            response.sendRedirect(request.getContextPath() + "/error.jsp?msg=" + e.getMessage());
        } finally {
            // 🚨 BUENA PRÁCTICA: Cerrar la conexión manualmente ya que no usamos
            // try-with-resources.
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    LOGGER.log(Level.SEVERE, "Error al cerrar la conexión", e);
                }
            }
        }
    }

    // ✅ Evita NumberFormatException y valores nulos
    private BigDecimal parseBigDecimal(String value) {
        try {
            if (value == null || value.trim().isEmpty())
                return BigDecimal.ZERO;
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}