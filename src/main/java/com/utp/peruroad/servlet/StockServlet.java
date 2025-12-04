package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/stock"})
public class StockServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(StockServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> stockList = new ArrayList<>();

        String sql = """
            SELECT sa.ID_Stock, p.Descripcion AS Producto, p.Categoria, 
                   a.Descripcion AS Almacen, sa.Stock_Actual, sa.Ubicacion_Fisica, 
                   sa.Fecha_Ultima_Actualizacion
            FROM stock_almacen sa
            JOIN producto p ON sa.ID_Producto = p.ID_Producto
            JOIN almacen a ON sa.ID_Almacen = a.ID_Almacen
            ORDER BY a.Descripcion, p.Descripcion
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData md = rs.getMetaData();
            int columnas = md.getColumnCount();

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                for (int i = 1; i <= columnas; i++) {
                    fila.put(md.getColumnLabel(i), rs.getObject(i));
                }
                stockList.add(fila);
            }

            request.setAttribute("stockList", stockList);
            request.getRequestDispatcher("/jsp/stock.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar el stock", e);
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }
}
