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
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/taller/en-proceso"})
public class GestionEnProcesoServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(GestionEnProcesoServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> ordenes = new ArrayList<>();

        String sql = """
            SELECT 
                o.ID_Orden,
                o.Tipo_Orden,
                o.Motivo_Descripcion,
                o.Estado,
                o.Fecha_Inicio_Real,
                o.Fecha_Programada,
                v.Placa,
                v.Marca,
                v.Modelo,
                s.Nombre_Sede,
                CONCAT(t.Nombres, ' ', t.Apellidos) AS Tecnico_Asignado
            FROM orden_trabajo o
            JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
            JOIN sede s ON o.ID_Sede = s.ID_Sede
            LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico
            WHERE o.Estado IN ('En Proceso', 'En Pausa')
            ORDER BY o.Fecha_Inicio_Real DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    fila.put(metaData.getColumnLabel(i), rs.getObject(i));
                }
                ordenes.add(fila);
            }

            request.setAttribute("ordenes", ordenes);
            request.getRequestDispatcher("/jsp/gestion-en-proceso.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar las órdenes en proceso o en pausa", e);
            request.setAttribute("errorMessage", "Error al cargar las órdenes en proceso: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idOrden = request.getParameter("idOrden");
        String accion = request.getParameter("accion"); // "pausar" o "reanudar"

        if (idOrden != null && accion != null) {
            String nuevoEstado = accion.equals("reanudar") ? "En Proceso" : "En Pausa";
            String sql = "UPDATE orden_trabajo SET Estado = ? WHERE ID_Orden = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, nuevoEstado);
                pstmt.setInt(2, Integer.parseInt(idOrden));
                pstmt.executeUpdate();

            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error al cambiar estado de la orden", e);
            }
        }

        response.sendRedirect(request.getContextPath() + "/taller/en-proceso");
    }
}
