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

@WebServlet(urlPatterns = {"/taller/lista"})
public class ListaOrdenesServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ListaOrdenesServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        String idOrdenParam = request.getParameter("id");

        // Si se pide iniciar trabajo
        if ("iniciar".equalsIgnoreCase(action) && idOrdenParam != null) {
            int idOrden = Integer.parseInt(idOrdenParam);
            iniciarTrabajo(idOrden);
            response.sendRedirect(request.getContextPath() + "/taller/lista");
            return;
        }

        List<Map<String, Object>> ordenesPorHacer = new ArrayList<>();
        List<Map<String, Object>> ordenesCompletadas = new ArrayList<>();

        String sqlPorHacer = """
            SELECT 
                o.ID_Orden,
                o.Tipo_Orden,
                o.Motivo_Descripcion,
                o.Estado,
                o.Fecha_Programada,
                o.Fecha_Creacion,
                v.Placa,
                v.Marca,
                v.Modelo,
                s.Nombre_Sede,
                CONCAT(t.Nombres, ' ', t.Apellidos) AS Tecnico_Asignado
            FROM orden_trabajo o
            JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
            JOIN sede s ON o.ID_Sede = s.ID_Sede
            LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico
            WHERE o.Estado IN ('Pendiente', 'Asignada', 'Programada')
            ORDER BY o.Fecha_Programada ASC, o.Fecha_Creacion DESC
        """;

        String sqlCompletadas = """
            SELECT 
                o.ID_Orden,
                o.Tipo_Orden,
                o.Motivo_Descripcion,
                o.Fecha_Fin_Real,
                o.Horas_Trabajadas,
                o.Costo_Total,
                v.Placa,
                v.Marca,
                v.Modelo,
                s.Nombre_Sede,
                CONCAT(t.Nombres, ' ', t.Apellidos) AS Tecnico_Asignado
            FROM orden_trabajo o
            JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
            JOIN sede s ON o.ID_Sede = s.ID_Sede
            LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico
            WHERE o.Estado = 'Completada'
            ORDER BY o.Fecha_Fin_Real DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            // POR HACER
            try (PreparedStatement ps = conn.prepareStatement(sqlPorHacer);
                 ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= cols; i++) {
                        fila.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                    ordenesPorHacer.add(fila);
                }
            }

            // COMPLETADAS
            try (PreparedStatement ps = conn.prepareStatement(sqlCompletadas);
                 ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= cols; i++) {
                        fila.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                    ordenesCompletadas.add(fila);
                }
            }

            request.setAttribute("ordenesPorHacer", ordenesPorHacer);
            request.setAttribute("ordenesCompletadas", ordenesCompletadas);
            request.getRequestDispatcher("/jsp/lista-ordenes.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar la lista de órdenes", e);
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }

    private void iniciarTrabajo(int idOrden) {
        String sql = """
            UPDATE orden_trabajo
            SET Estado = 'En Proceso', Fecha_Inicio_Real = NOW()
            WHERE ID_Orden = ?
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al iniciar trabajo", e);
        }
    }
}
