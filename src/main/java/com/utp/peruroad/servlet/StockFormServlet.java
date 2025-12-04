package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet(urlPatterns = {"/stock/form", "/stock/form/submit"})
public class StockFormServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("id");
        // cargar datos comunes: lista de productos y almacenes
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Productos
            List<Map<String,Object>> productos = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement("SELECT ID_Producto, Descripcion FROM producto ORDER BY Descripcion");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> p = new HashMap<>();
                    p.put("ID_Producto", rs.getInt("ID_Producto"));
                    p.put("Descripcion", rs.getString("Descripcion"));
                    productos.add(p);
                }
            }

            // Almacenes
            List<Map<String,Object>> almacenes = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT a.ID_Almacen, a.Descripcion AS NombreAlmacen, s.Nombre_Sede AS NombreSede " +
                    "FROM almacen a LEFT JOIN sede s ON a.ID_Sede = s.ID_Sede " +
                    "ORDER BY s.Nombre_Sede, a.Descripcion"
                );
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> a = new HashMap<>();
                    a.put("ID_Almacen", rs.getInt("ID_Almacen"));
                    a.put("NombreAlmacen", rs.getString("NombreAlmacen"));
                    a.put("NombreSede", rs.getString("NombreSede"));
                    almacenes.add(a);
                }
            }

            request.setAttribute("productos", productos);
            request.setAttribute("almacenes", almacenes);

            if (id != null && !id.isEmpty()) {
                // editar: cargar stock existente con información del producto
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT s.*, p.Codigo_Producto, p.Descripcion, p.Categoria, p.Precio_Unitario, p.Stock_Minimo_Global " +
                        "FROM stock_almacen s " +
                        "JOIN producto p ON s.ID_Producto = p.ID_Producto " +
                        "WHERE s.ID_Stock = ?"
                    )) {
                    ps.setInt(1, Integer.parseInt(id));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Map<String,Object> stock = new HashMap<>();
                            stock.put("ID_Stock", rs.getInt("ID_Stock"));
                            stock.put("ID_Producto", rs.getInt("ID_Producto"));
                            stock.put("ID_Almacen", rs.getInt("ID_Almacen"));
                            stock.put("Stock_Actual", rs.getInt("Stock_Actual"));
                            stock.put("Ubicacion_Fisica", rs.getString("Ubicacion_Fisica"));
                            
                            // Datos del producto
                            stock.put("Codigo_Producto", rs.getString("Codigo_Producto"));
                            stock.put("Descripcion", rs.getString("Descripcion"));
                            stock.put("Categoria", rs.getString("Categoria"));
                            stock.put("Precio_Unitario", rs.getBigDecimal("Precio_Unitario"));
                            stock.put("Stock_Minimo_Global", rs.getInt("Stock_Minimo_Global"));
                            
                            request.setAttribute("stock", stock);
                        }
                    }
                }
                request.setAttribute("mode", "editar");
            } else {
                request.setAttribute("mode", "crear");
            }

            request.getRequestDispatcher("/jsp/stock-form.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String mode = request.getParameter("mode");

        int idProducto = Integer.parseInt(request.getParameter("id_producto"));
        int idAlmacen = Integer.parseInt(request.getParameter("id_almacen"));
        int stockActual = Integer.parseInt(request.getParameter("stock_actual"));
        String ubicacion = request.getParameter("ubicacion_fisica");
        
        // Datos del producto para actualizar
        String codigoProducto = request.getParameter("codigo_producto");
        String descripcionProducto = request.getParameter("descripcion_producto");
        String categoria = request.getParameter("categoria");
        double precioUnitario = Double.parseDouble(request.getParameter("precio_unitario"));
        int stockMinimoGlobal = Integer.parseInt(request.getParameter("stock_minimo_global"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Iniciar transacción
            
            try {
                // Actualizar datos del producto
                String sqlProducto = "UPDATE producto SET Codigo_Producto = ?, Descripcion = ?, Categoria = ?, Precio_Unitario = ?, Stock_Minimo_Global = ? WHERE ID_Producto = ?";
                try (PreparedStatement psProducto = conn.prepareStatement(sqlProducto)) {
                    psProducto.setString(1, codigoProducto);
                    psProducto.setString(2, descripcionProducto);
                    psProducto.setString(3, categoria);
                    psProducto.setDouble(4, precioUnitario);
                    psProducto.setInt(5, stockMinimoGlobal);
                    psProducto.setInt(6, idProducto);
                    psProducto.executeUpdate();
                }
                
                // Actualizar o crear stock
                if ("crear".equals(mode)) {
                    String sql = "INSERT INTO stock_almacen (ID_Producto, ID_Almacen, Stock_Actual, Ubicacion_Fisica) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, idProducto);
                        ps.setInt(2, idAlmacen);
                        ps.setInt(3, stockActual);
                        ps.setString(4, ubicacion);
                        ps.executeUpdate();
                    }
                } else if ("editar".equals(mode)) {
                    int idStock = Integer.parseInt(request.getParameter("id_stock"));
                    String sql = "UPDATE stock_almacen SET ID_Producto = ?, ID_Almacen = ?, Stock_Actual = ?, Ubicacion_Fisica = ? WHERE ID_Stock = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, idProducto);
                        ps.setInt(2, idAlmacen);
                        ps.setInt(3, stockActual);
                        ps.setString(4, ubicacion);
                        ps.setInt(5, idStock);
                        ps.executeUpdate();
                    }
                }
                
                conn.commit(); // Confirmar transacción
            } catch (SQLException e) {
                conn.rollback(); // Revertir en caso de error
                throw e;
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        response.sendRedirect(request.getContextPath() + "/stock");
    }
}