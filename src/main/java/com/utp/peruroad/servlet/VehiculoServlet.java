package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = {"/vehiculos", "/vehiculos/editar", "/vehiculos/eliminar"})
public class VehiculoServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(VehiculoServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.equals("/vehiculos/editar")) {
            mostrarFormularioEditar(request, response);
        } else {
            listarVehiculos(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        String action = request.getParameter("action");

        if (path.equals("/vehiculos/eliminar") || "eliminar".equals(action)) {
            eliminarVehiculo(request, response);
        } else if ("editar".equals(action)) {
            actualizarVehiculo(request, response);
        } else if ("crear".equals(action)) {
            crearVehiculo(request, response);
        } else {
            listarVehiculos(request, response);
        }
    }

    private void listarVehiculos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, Object>> vehiculos = new ArrayList<>();
        List<Map<String, Object>> sedes = new ArrayList<>();

        // Cargar vehículos
        String sqlVehiculos = """
            SELECT 
                v.ID_Vehiculo,
                v.Placa,
                v.Marca,
                v.Modelo,
                v.Año,
                v.Kilometraje_Actual,
                v.Kilometraje_Proximo_Mantenimiento,
                v.Fecha_Proxima_Mantenimiento,
                v.Estado,
                s.Nombre_Sede,
                s.ID_Sede,
                CASE 
                    WHEN v.Kilometraje_Actual >= v.Kilometraje_Proximo_Mantenimiento 
                    THEN 1 
                    ELSE 0 
                END as Requiere_Revision
            FROM vehiculo v
            LEFT JOIN sede s ON v.ID_Sede = s.ID_Sede
            ORDER BY v.Placa
        """;

        // Cargar sedes para el formulario
        String sqlSedes = "SELECT ID_Sede, Nombre_Sede FROM sede ORDER BY Nombre_Sede";

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Obtener vehículos
            try (PreparedStatement pstmt = conn.prepareStatement(sqlVehiculos);
                 ResultSet rs = pstmt.executeQuery()) {

                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        fila.put(metaData.getColumnLabel(i), rs.getObject(i));
                    }
                    vehiculos.add(fila);
                }
            }

            // Obtener sedes
            try (PreparedStatement pstmt = conn.prepareStatement(sqlSedes);
                 ResultSet rs = pstmt.executeQuery()) {

                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        fila.put(metaData.getColumnLabel(i), rs.getObject(i));
                    }
                    sedes.add(fila);
                }
            }

            request.setAttribute("vehiculos", vehiculos);
            request.setAttribute("sedes", sedes);
            request.getRequestDispatcher("/jsp/vehiculos.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar los vehículos", e);
            request.setAttribute("errorMessage", "Error al cargar los vehículos: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }

    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idVehiculo = request.getParameter("id");
        
        if (idVehiculo == null || idVehiculo.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/vehiculos");
            return;
        }

        Map<String, Object> vehiculo = new HashMap<>();
        List<Map<String, Object>> sedes = new ArrayList<>();

        String sqlVehiculo = """
            SELECT 
                ID_Vehiculo, Placa, Marca, Modelo, Año, 
                Kilometraje_Actual, Kilometraje_Proximo_Mantenimiento,
                Fecha_Proxima_Mantenimiento, Estado, ID_Sede
            FROM vehiculo 
            WHERE ID_Vehiculo = ?
        """;

        String sqlSedes = "SELECT ID_Sede, Nombre_Sede FROM sede ORDER BY Nombre_Sede";

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Obtener vehículo
            try (PreparedStatement pstmt = conn.prepareStatement(sqlVehiculo)) {
                pstmt.setInt(1, Integer.parseInt(idVehiculo));
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        ResultSetMetaData metaData = rs.getMetaData();
                        int columnCount = metaData.getColumnCount();
                        
                        for (int i = 1; i <= columnCount; i++) {
                            vehiculo.put(metaData.getColumnLabel(i), rs.getObject(i));
                        }
                    } else {
                        response.sendRedirect(request.getContextPath() + "/vehiculos");
                        return;
                    }
                }
            }

            // Obtener sedes
            try (PreparedStatement pstmt = conn.prepareStatement(sqlSedes);
                 ResultSet rs = pstmt.executeQuery()) {

                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        fila.put(metaData.getColumnLabel(i), rs.getObject(i));
                    }
                    sedes.add(fila);
                }
            }

            request.setAttribute("vehiculo", vehiculo);
            request.setAttribute("sedes", sedes);
            request.getRequestDispatcher("/jsp/vehiculo-editar.jsp").forward(request, response);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar el vehículo para editar", e);
            response.sendRedirect(request.getContextPath() + "/vehiculos");
        }
    }

    /**
     * Determina el estado del vehículo según su kilometraje
     */
    private String determinarEstadoVehiculo(int kilometrajeActual, int kilometrajeProximo, String estadoActual) {
        // Si el kilometraje actual supera o iguala el próximo mantenimiento
        if (kilometrajeActual >= kilometrajeProximo) {
            // Solo cambiamos a "En Mantenimiento" si actualmente está "Operativo"
            if ("Operativo".equals(estadoActual)) {
                LOGGER.info("Vehículo requiere mantenimiento: " + kilometrajeActual + " >= " + kilometrajeProximo);
                return "En Mantenimiento";
            }
        }
        // En cualquier otro caso, mantenemos el estado que el usuario eligió
        return estadoActual;
    }

    private void crearVehiculo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String placa = request.getParameter("placa");
        String marca = request.getParameter("marca");
        String modelo = request.getParameter("modelo");
        String anio = request.getParameter("anio");
        String kilometrajeActual = request.getParameter("kilometrajeActual");
        String kilometrajeProximo = request.getParameter("kilometrajeProximo");
        String fechaProxima = request.getParameter("fechaProxima");
        String estadoOriginal = request.getParameter("estado");
        String idSede = request.getParameter("idSede");

        // Determinar el estado real según el kilometraje
        int kmActual = Integer.parseInt(kilometrajeActual);
        int kmProximo = Integer.parseInt(kilometrajeProximo);
        String estadoFinal = determinarEstadoVehiculo(kmActual, kmProximo, estadoOriginal);

        String sql = """
            INSERT INTO vehiculo 
            (Placa, Marca, Modelo, Año, Kilometraje_Actual, 
             Kilometraje_Proximo_Mantenimiento, Fecha_Proxima_Mantenimiento, 
             Estado, ID_Sede)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, placa);
            pstmt.setString(2, marca);
            pstmt.setString(3, modelo);
            pstmt.setInt(4, Integer.parseInt(anio));
            pstmt.setInt(5, kmActual);
            pstmt.setInt(6, kmProximo);
            pstmt.setDate(7, Date.valueOf(fechaProxima));
            pstmt.setString(8, estadoFinal);
            pstmt.setInt(9, Integer.parseInt(idSede));

            pstmt.executeUpdate();
            
            if (!estadoOriginal.equals(estadoFinal)) {
                LOGGER.info("Vehículo " + placa + " creado con estado cambiado a '" + estadoFinal + 
                           "' debido a que el kilometraje actual (" + kmActual + 
                           ") supera el próximo mantenimiento (" + kmProximo + ")");
            } else {
                LOGGER.info("Vehículo creado exitosamente: " + placa);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al crear el vehículo", e);
        }

        response.sendRedirect(request.getContextPath() + "/vehiculos");
    }

    private void actualizarVehiculo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String idVehiculo = request.getParameter("idVehiculo");
        String placa = request.getParameter("placa");
        String marca = request.getParameter("marca");
        String modelo = request.getParameter("modelo");
        String anio = request.getParameter("anio");
        String kilometrajeActual = request.getParameter("kilometrajeActual");
        String kilometrajeProximo = request.getParameter("kilometrajeProximo");
        String fechaProxima = request.getParameter("fechaProxima");
        String estadoOriginal = request.getParameter("estado");
        String idSede = request.getParameter("idSede");

        // Determinar el estado real según el kilometraje
        int kmActual = Integer.parseInt(kilometrajeActual);
        int kmProximo = Integer.parseInt(kilometrajeProximo);
        String estadoFinal = determinarEstadoVehiculo(kmActual, kmProximo, estadoOriginal);

        String sql = """
            UPDATE vehiculo 
            SET Placa = ?, Marca = ?, Modelo = ?, Año = ?, 
                Kilometraje_Actual = ?, Kilometraje_Proximo_Mantenimiento = ?,
                Fecha_Proxima_Mantenimiento = ?, Estado = ?, ID_Sede = ?
            WHERE ID_Vehiculo = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, placa);
            pstmt.setString(2, marca);
            pstmt.setString(3, modelo);
            pstmt.setInt(4, Integer.parseInt(anio));
            pstmt.setInt(5, kmActual);
            pstmt.setInt(6, kmProximo);
            pstmt.setDate(7, Date.valueOf(fechaProxima));
            pstmt.setString(8, estadoFinal);
            pstmt.setInt(9, Integer.parseInt(idSede));
            pstmt.setInt(10, Integer.parseInt(idVehiculo));

            pstmt.executeUpdate();
            
            if (!estadoOriginal.equals(estadoFinal)) {
                LOGGER.info("Vehículo " + idVehiculo + " actualizado con estado cambiado a '" + estadoFinal + 
                           "' debido a que el kilometraje actual (" + kmActual + 
                           ") supera el próximo mantenimiento (" + kmProximo + ")");
            } else {
                LOGGER.info("Vehículo actualizado exitosamente: " + idVehiculo);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar el vehículo", e);
        }

        response.sendRedirect(request.getContextPath() + "/vehiculos");
    }

    private void eliminarVehiculo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String idVehiculo = request.getParameter("id");

        if (idVehiculo != null && !idVehiculo.isEmpty()) {
            String sql = "DELETE FROM vehiculo WHERE ID_Vehiculo = ?";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, Integer.parseInt(idVehiculo));
                pstmt.executeUpdate();
                LOGGER.info("Vehículo eliminado: " + idVehiculo);

            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error al eliminar el vehículo", e);
            }
        }

        response.sendRedirect(request.getContextPath() + "/vehiculos");
    }
}