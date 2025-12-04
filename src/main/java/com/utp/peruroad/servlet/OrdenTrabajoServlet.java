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

@WebServlet(urlPatterns = {"/taller/nuevo", "/taller/editar/*", "/taller/crear", "/taller/actualizar/*", "/taller/detalle/*"})
public class OrdenTrabajoServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(OrdenTrabajoServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        String servletPath = request.getServletPath();

        try (Connection conn = DatabaseConnection.getConnection()) {

            if ("/taller/nuevo".equals(servletPath)) {
                // NUEVA ORDEN
                mostrarFormularioNuevo(request, response, conn);

            } else if ("/taller/editar".equals(servletPath) && pathInfo != null) {
                // EDITAR ORDEN
                String idStr = pathInfo.substring(1); // Quitar el "/"
                int idOrden = Integer.parseInt(idStr);
                mostrarFormularioEditar(request, response, conn, idOrden);
            } else if ("/taller/detalle".equals(servletPath) && pathInfo != null) {
                int idOrden = Integer.parseInt(pathInfo.substring(1));
                mostrarDetalleOrden(request, response, conn, idOrden);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error en GET OrdenTrabajoServlet", e);
            request.setAttribute("errorMessage", "Error al cargar el formulario: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/taller/lista");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String servletPath = request.getServletPath();
        String pathInfo = request.getPathInfo();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                if ("/taller/crear".equals(servletPath)) {
                    // CREAR NUEVA ORDEN
                    int idOrden = crearOrden(request, conn);
                    conn.commit();
                    response.sendRedirect(request.getContextPath() + "/taller/detalle/" + idOrden);

                } else if ("/taller/actualizar".equals(servletPath) && pathInfo != null) {
                    // ACTUALIZAR ORDEN EXISTENTE
                    String idStr = pathInfo.substring(1);
                    int idOrden = Integer.parseInt(idStr);
                    actualizarOrden(request, conn, idOrden);
                    conn.commit();
                    response.sendRedirect(request.getContextPath() + "/taller/detalle/" + idOrden);
                }

            } catch (IOException | NumberFormatException | SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error en POST OrdenTrabajoServlet", e);
            request.setAttribute("errorMessage", "Error al guardar la orden: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/taller/lista");
        }
    }

    // ===============================================
    // MOSTRAR FORMULARIO PARA NUEVA ORDEN
    // ===============================================
    private void mostrarFormularioNuevo(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException, SQLException {

        cargarDatosComunes(request, conn);

        Map<String, Object> orden = new HashMap<>();
        orden.put("esNuevo", true);
        orden.put("Tipo_Orden", "Preventivo");

        request.setAttribute("orden", orden);
        request.setAttribute("tituloFormulario", "Nueva Orden de Trabajo");

        request.getRequestDispatcher("/jsp/formulario_orden.jsp").forward(request, response);
    }

    // ===============================================
    // MOSTRAR FORMULARIO PARA EDITAR ORDEN
    // ===============================================
    private void mostrarFormularioEditar(HttpServletRequest request, HttpServletResponse response,
            Connection conn, int idOrden)
            throws ServletException, IOException, SQLException {

        cargarDatosComunes(request, conn);

        String sql = """
            SELECT o.ID_Orden, o.ID_Vehiculo, o.ID_Sede, o.Tipo_Orden, 
                   o.Motivo_Descripcion, o.Estado, o.ID_Tecnico_Asignado, 
                   o.Fecha_Programada,
                   v.Kilometraje_Actual,
                   v.Kilometraje_Proximo_Mantenimiento,
                   v.Placa, v.Marca, v.Modelo
            FROM orden_trabajo o
            JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
            WHERE o.ID_Orden = ?
        """;

        Map<String, Object> orden = new HashMap<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idOrden);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    for (int i = 1; i <= columnCount; i++) {
                        orden.put(metaData.getColumnLabel(i), rs.getObject(i));
                    }
                    orden.put("esNuevo", false);
                }
            }
        }

        request.setAttribute("orden", orden);
        request.setAttribute("tituloFormulario", "Editar Orden de Trabajo #" + idOrden);

        request.getRequestDispatcher("/jsp/formulario_orden.jsp").forward(request, response);
    }

    // ===============================================
    // CARGAR DATOS COMUNES (Vehículos, Técnicos, Sedes)
    // ===============================================
    private void cargarDatosComunes(HttpServletRequest request, Connection conn) throws SQLException {

        // Vehículos
        List<Map<String, Object>> vehiculos = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("""
                 SELECT ID_Vehiculo, Placa, Marca, Modelo, Kilometraje_Actual, 
                        Kilometraje_Proximo_Mantenimiento, ID_Sede AS ID_Sede_Vehiculo 
                 FROM vehiculo
             """)) {

            while (rs.next()) {
                Map<String, Object> v = new HashMap<>();
                v.put("ID_Vehiculo", rs.getInt("ID_Vehiculo"));
                v.put("Placa", rs.getString("Placa"));
                v.put("Marca", rs.getString("Marca"));
                v.put("Modelo", rs.getString("Modelo"));
                v.put("Kilometraje_Actual", rs.getInt("Kilometraje_Actual"));
                v.put("Kilometraje_Proximo_Mantenimiento", rs.getObject("Kilometraje_Proximo_Mantenimiento"));
                v.put("ID_Sede_Vehiculo", rs.getInt("ID_Sede_Vehiculo"));
                vehiculos.add(v);
            }
        }

        // Técnicos
        List<Map<String, Object>> tecnicos = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("""
                 SELECT ID_Tecnico, CONCAT(Nombres, ' ', Apellidos) AS NombreCompleto, 
                        Especialidad, ID_Sede 
                 FROM tecnico 
                 WHERE Estado = 'Activo'
             """)) {

            while (rs.next()) {
                Map<String, Object> t = new HashMap<>();
                t.put("ID_Tecnico", rs.getInt("ID_Tecnico"));
                t.put("NombreCompleto", rs.getString("NombreCompleto"));
                t.put("Especialidad", rs.getString("Especialidad"));
                t.put("ID_Sede", rs.getInt("ID_Sede"));
                tecnicos.add(t);
            }
        }

        // Sedes
        List<Map<String, Object>> sedes = new ArrayList<>();
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("""
                 SELECT ID_Sede, Nombre_Sede, Ciudad 
                 FROM sede
             """)) {

            while (rs.next()) {
                Map<String, Object> s = new HashMap<>();
                s.put("ID_Sede", rs.getInt("ID_Sede"));
                s.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                s.put("Ciudad", rs.getString("Ciudad"));
                sedes.add(s);
            }
        }

        request.setAttribute("vehiculos", vehiculos);
        request.setAttribute("tecnicos", tecnicos);
        request.setAttribute("sedes", sedes);
    }

    // ===============================================
    // CREAR NUEVA ORDEN
    // ===============================================
    private int crearOrden(HttpServletRequest request, Connection conn) throws SQLException {

        String tipoOrden = request.getParameter("tipoOrden");
        int idVehiculo = Integer.parseInt(request.getParameter("idVehiculo"));
        int idSede = Integer.parseInt(request.getParameter("idSede"));
        String motivoDescripcion = request.getParameter("motivoDescripcion");
        String fechaProgramada = request.getParameter("fechaProgramada");
        String kmProximoStr = request.getParameter("kilometrajeProximoMantenimiento");
        String idTecnicoStr = request.getParameter("idTecnico");

        Integer kilometrajeProximoMantenimiento = (kmProximoStr != null && !kmProximoStr.isEmpty())
                ? Integer.parseInt(kmProximoStr) : null;
        Integer idTecnico = (idTecnicoStr != null && !idTecnicoStr.isEmpty())
                ? Integer.parseInt(idTecnicoStr) : null;

        String estadoInicial;
        String descripcionFinal;

        if ("Correctivo".equalsIgnoreCase(tipoOrden)) {
            // Validación
            if (motivoDescripcion == null || motivoDescripcion.trim().isEmpty()) {
                throw new IllegalArgumentException("La descripción de la falla es requerida para una Orden Correctiva.");
            }

            descripcionFinal = motivoDescripcion.trim();
            estadoInicial = (idTecnico != null) ? "Asignada" : "Pendiente";

            // Si se asigna técnico, cambiar estado del vehículo
            if (idTecnico != null) {
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "UPDATE vehiculo SET Estado = 'En Mantenimiento' WHERE ID_Vehiculo = ?")) {
                    pstmt.setInt(1, idVehiculo);
                    pstmt.executeUpdate();
                }
            }

            // Insertar orden correctiva
            String sql = """
                INSERT INTO orden_trabajo 
                (ID_Vehiculo, ID_Sede, Tipo_Orden, Motivo_Descripcion, Estado, 
                 ID_Tecnico_Asignado, Fecha_Programada, Costo_Repuestos, Costo_Mano_Obra)
                VALUES (?, ?, ?, ?, ?, ?, CURDATE(), 0.00, 0.00)
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, idVehiculo);
                pstmt.setInt(2, idSede);
                pstmt.setString(3, tipoOrden);
                pstmt.setString(4, descripcionFinal);
                pstmt.setString(5, estadoInicial);
                if (idTecnico != null) {
                    pstmt.setInt(6, idTecnico);
                } else {
                    pstmt.setNull(6, Types.INTEGER);
                }
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } else if ("Preventivo".equalsIgnoreCase(tipoOrden)) {
            // Validación
            if (fechaProgramada == null || fechaProgramada.trim().isEmpty()) {
                throw new IllegalArgumentException("Fecha programada es requerida para una Orden Preventiva.");
            }

            descripcionFinal = (motivoDescripcion != null && !motivoDescripcion.trim().isEmpty())
                    ? motivoDescripcion.trim()
                    : "Mantenimiento Preventivo Programado";
            estadoInicial = "Programada";

            // Actualizar kilometraje próximo en vehículo
            if (kilometrajeProximoMantenimiento != null && kilometrajeProximoMantenimiento > 0) {
                try (PreparedStatement pstmt = conn.prepareStatement("""
                        UPDATE vehiculo 
                        SET Kilometraje_Proximo_Mantenimiento = ?, 
                            Fecha_Proxima_Mantenimiento = ? 
                        WHERE ID_Vehiculo = ?
                    """)) {
                    pstmt.setInt(1, kilometrajeProximoMantenimiento);
                    pstmt.setDate(2, Date.valueOf(fechaProgramada));
                    pstmt.setInt(3, idVehiculo);
                    pstmt.executeUpdate();
                }
            }

            // Insertar orden preventiva
            String sql = """
                INSERT INTO orden_trabajo 
                (ID_Vehiculo, ID_Sede, Tipo_Orden, Motivo_Descripcion, Estado, 
                 ID_Tecnico_Asignado, Fecha_Programada, Costo_Repuestos, Costo_Mano_Obra)
                VALUES (?, ?, ?, ?, ?, ?, ?, 0.00, 0.00)
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, idVehiculo);
                pstmt.setInt(2, idSede);
                pstmt.setString(3, tipoOrden);
                pstmt.setString(4, descripcionFinal);
                pstmt.setString(5, estadoInicial);
                if (idTecnico != null) {
                    pstmt.setInt(6, idTecnico);
                } else {
                    pstmt.setNull(6, Types.INTEGER);
                }
                pstmt.setDate(7, Date.valueOf(fechaProgramada));
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } else {
            throw new IllegalArgumentException("Tipo de orden de trabajo no válido.");
        }

        throw new SQLException("No se pudo obtener el ID de la orden creada");
    }

    // ===============================================
// MOSTRAR DETALLE DE ORDEN
// ===============================================
    private void mostrarDetalleOrden(HttpServletRequest request, HttpServletResponse response,
            Connection conn, int idOrden)
            throws ServletException, IOException, SQLException {

        String sql = """
        SELECT o.*, 
               v.Placa, v.Marca, v.Modelo, v.Kilometraje_Actual, 
               v.Kilometraje_Proximo_Mantenimiento,
               s.Nombre_Sede, s.Ciudad,
               CONCAT(t.Nombres, ' ', t.Apellidos) AS Nombre_Tecnico
        FROM orden_trabajo o
        JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
        JOIN sede s ON o.ID_Sede = s.ID_Sede
        LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico
        WHERE o.ID_Orden = ?
    """;

        Map<String, Object> orden = new HashMap<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idOrden);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int cols = meta.getColumnCount();
                    for (int i = 1; i <= cols; i++) {
                        orden.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                }
            }
        }

        request.setAttribute("orden", orden);
        request.getRequestDispatcher("/jsp/detalle-orden.jsp").forward(request, response);
    }

    // ===============================================
    // ACTUALIZAR ORDEN EXISTENTE
    // ===============================================
    private void actualizarOrden(HttpServletRequest request, Connection conn, int idOrden) throws SQLException {

        String tipoOrden = request.getParameter("tipoOrden");
        int idVehiculo = Integer.parseInt(request.getParameter("idVehiculo"));
        int idSede = Integer.parseInt(request.getParameter("idSede"));
        String motivoDescripcion = request.getParameter("motivoDescripcion");
        String fechaProgramada = request.getParameter("fechaProgramada");
        String kmProximoStr = request.getParameter("kilometrajeProximoMantenimiento");
        String idTecnicoStr = request.getParameter("idTecnico");

        Integer kilometrajeProximoMantenimiento = (kmProximoStr != null && !kmProximoStr.isEmpty())
                ? Integer.parseInt(kmProximoStr) : null;
        Integer idTecnico = (idTecnicoStr != null && !idTecnicoStr.isEmpty())
                ? Integer.parseInt(idTecnicoStr) : null;

        String descripcionFinal;

        if ("Correctivo".equalsIgnoreCase(tipoOrden)) {
            if (motivoDescripcion == null || motivoDescripcion.trim().isEmpty()) {
                throw new IllegalArgumentException("La descripción de la falla es requerida para una Orden Correctiva.");
            }
            descripcionFinal = motivoDescripcion.trim();

            String sql = """
                UPDATE orden_trabajo 
                SET ID_Vehiculo = ?, ID_Sede = ?, Tipo_Orden = ?, 
                    Motivo_Descripcion = ?, ID_Tecnico_Asignado = ?, 
                    Fecha_Programada = CURDATE()
                WHERE ID_Orden = ?
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, idVehiculo);
                pstmt.setInt(2, idSede);
                pstmt.setString(3, tipoOrden);
                pstmt.setString(4, descripcionFinal);
                if (idTecnico != null) {
                    pstmt.setInt(5, idTecnico);
                } else {
                    pstmt.setNull(5, Types.INTEGER);
                }
                pstmt.setInt(6, idOrden);
                pstmt.executeUpdate();
            }

        } else if ("Preventivo".equalsIgnoreCase(tipoOrden)) {
            if (fechaProgramada == null || fechaProgramada.trim().isEmpty()) {
                throw new IllegalArgumentException("Fecha programada es requerida para una Orden Preventiva.");
            }

            descripcionFinal = (motivoDescripcion != null && !motivoDescripcion.trim().isEmpty())
                    ? motivoDescripcion.trim()
                    : "Mantenimiento Preventivo Programado";

            // Actualizar kilometraje próximo
            if (kilometrajeProximoMantenimiento != null && kilometrajeProximoMantenimiento > 0) {
                try (PreparedStatement pstmt = conn.prepareStatement("""
                        UPDATE vehiculo 
                        SET Kilometraje_Proximo_Mantenimiento = ?, 
                            Fecha_Proxima_Mantenimiento = ? 
                        WHERE ID_Vehiculo = ?
                    """)) {
                    pstmt.setInt(1, kilometrajeProximoMantenimiento);
                    pstmt.setDate(2, Date.valueOf(fechaProgramada));
                    pstmt.setInt(3, idVehiculo);
                    pstmt.executeUpdate();
                }
            }

            String sql = """
                UPDATE orden_trabajo 
                SET ID_Vehiculo = ?, ID_Sede = ?, Tipo_Orden = ?, 
                    Motivo_Descripcion = ?, ID_Tecnico_Asignado = ?, 
                    Fecha_Programada = ?
                WHERE ID_Orden = ?
            """;

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, idVehiculo);
                pstmt.setInt(2, idSede);
                pstmt.setString(3, tipoOrden);
                pstmt.setString(4, descripcionFinal);
                if (idTecnico != null) {
                    pstmt.setInt(5, idTecnico);
                } else {
                    pstmt.setNull(5, Types.INTEGER);
                }
                pstmt.setDate(6, Date.valueOf(fechaProgramada));
                pstmt.setInt(7, idOrden);
                pstmt.executeUpdate();
            }

        } else {
            throw new IllegalArgumentException("Tipo de orden de trabajo no válido.");
        }
    }
}
