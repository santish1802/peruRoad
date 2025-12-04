package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());
    private static final Gson gson = new Gson();
    
    // Métodos auxiliares JDBC (sin cambios)
    private Long queryForLong(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return ((Number) rs.getObject(1)).longValue();
            }
            return 0L;
        }
    }
    
    private List<Map<String, Object>> queryForList(Connection conn, String sql) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnLabel(i), rs.getObject(i));
                }
                results.add(row);
            }
        }
        return results;
    }
    
    private Map<String, Object> queryForMap(Connection conn, String sql) throws SQLException {
        Map<String, Object> result = new HashMap<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                for (int i = 1; i <= columnCount; i++) {
                    result.put(metaData.getColumnLabel(i), rs.getObject(i));
                }
            }
        }
        return result; 
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String fechaSeleccionadaStr = request.getParameter("fecha");
        LocalDate hoy = LocalDate.now();
        LocalDate fechaFiltro = fechaSeleccionadaStr != null ? LocalDate.parse(fechaSeleccionadaStr) : hoy;

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // MÉTRICAS PRINCIPALES
            Long totalVehiculos = queryForLong(conn, "SELECT COUNT(*) FROM vehiculo");
            Long ordenesAbiertas = queryForLong(conn, """
                SELECT COUNT(*) FROM orden_trabajo 
                WHERE Estado IN ('Pendiente', 'Programada', 'Asignada', 'En Proceso')
            """);
            Long vehiculosEnTaller = queryForLong(conn,
                "SELECT COUNT(*) FROM orden_trabajo WHERE Estado = 'En Proceso' OR Estado = 'En Pausa'");
            Long tecnicosActivos = queryForLong(conn,
                "SELECT COUNT(*) FROM tecnico WHERE Estado = 'Activo'");

            // STOCK DE PRODUCTOS
            Long productosCriticos = queryForLong(conn, """
                SELECT COUNT(DISTINCT sa.ID_Producto)
                FROM stock_almacen sa
                JOIN producto p ON sa.ID_Producto = p.ID_Producto
                WHERE sa.Stock_Actual < p.Stock_Minimo_Global
            """);
            if (productosCriticos == null) productosCriticos = 0L;

            // TIPOS DE ÓRDENES
            Long preventivoCount = queryForLong(conn,
                "SELECT COUNT(*) FROM orden_trabajo WHERE Tipo_Orden = 'Preventivo'");
            Long correctivoCount = queryForLong(conn,
                "SELECT COUNT(*) FROM orden_trabajo WHERE Tipo_Orden = 'Correctivo'");

            Long totalOrdenes = preventivoCount + correctivoCount;
            int porcentajePreventivo = totalOrdenes > 0
                    ? (int) ((preventivoCount * 100) / totalOrdenes)
                    : 0;
            int porcentajeCorrectivo = 100 - porcentajePreventivo;
            
            // ========================================
            // ÓRDENES POR SEDE - CORRECCIÓN AQUÍ
            // ========================================
            List<Map<String, Object>> ordenesPorSede = queryForList(conn, """
                SELECT s.Nombre_Sede AS sede,
                    COUNT(CASE WHEN o.Estado = 'Programada' THEN 1 END) AS programados,
                    COUNT(CASE WHEN o.Estado = 'Completada' THEN 1 END) AS completados,
                    COUNT(CASE WHEN o.Estado = 'Asignada' THEN 1 END) AS asignados,
                    COUNT(CASE WHEN o.Estado = 'En Proceso' THEN 1 END) AS enProceso
                FROM sede s
                LEFT JOIN orden_trabajo o ON s.ID_Sede = o.ID_Sede
                GROUP BY s.ID_Sede, s.Nombre_Sede
                ORDER BY s.Nombre_Sede;
            """);

            // Preparar arrays para JavaScript usando Gson
            List<String> sedes = new ArrayList<>();
            List<Integer> completados = new ArrayList<>();
            List<Integer> asignados = new ArrayList<>();
            List<Integer> programados = new ArrayList<>();
            List<Integer> enProceso = new ArrayList<>();

            for (Map<String, Object> fila : ordenesPorSede) {
                sedes.add((String) fila.get("sede"));
                completados.add(((Number) fila.get("completados")).intValue());
                asignados.add(((Number) fila.get("asignados")).intValue());
                programados.add(((Number) fila.get("programados")).intValue());
                enProceso.add(((Number) fila.get("enProceso")).intValue());
            }

            // Convertir a JSON usando Gson
            request.setAttribute("sedesJson", gson.toJson(sedes));
            request.setAttribute("completadosJson", gson.toJson(completados));
            request.setAttribute("asignadosJson", gson.toJson(asignados));
            request.setAttribute("programadosJson", gson.toJson(programados));
            request.setAttribute("enProcesoJson", gson.toJson(enProceso));

            // CALENDARIO SEMANAL
            LocalDate inicioSemana = hoy.with(DayOfWeek.MONDAY);
            List<Map<String, Object>> semana = new ArrayList<>();

            for (int i = 0; i < 7; i++) {
                LocalDate dia = inicioSemana.plusDays(i);
                Map<String, Object> diaData = new HashMap<>();
                diaData.put("fecha", dia);
                diaData.put("nombre", dia.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es-ES")));
                diaData.put("numero", dia.getDayOfMonth());
                diaData.put("esHoy", dia.equals(hoy));
                diaData.put("esSeleccionado", dia.equals(fechaFiltro));
                semana.add(diaData);
            }
            request.setAttribute("semana", semana);
            
            // ÓRDENES DEL DÍA
            List<Map<String, Object>> ordenesDelDia = new ArrayList<>();
            
            String sqlOrdenes = """
                SELECT 
                    o.ID_Orden AS id,
                    v.Placa AS placa,
                    v.Marca AS marca,
                    v.Modelo AS modelo,
                    o.Tipo_Orden AS tipo,
                    o.Estado AS estado,
                    o.Motivo_Descripcion AS descripcion,
                    COALESCE(CONCAT(t.Nombres, ' ', t.Apellidos), 'No asignado') AS tecnico,
                    s.Nombre_Sede AS sede
                FROM orden_trabajo o
                JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo
                JOIN sede s ON o.ID_Sede = s.ID_Sede
                LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico
                WHERE o.Fecha_Programada = ?
                ORDER BY 
                    CASE o.Estado
                        WHEN 'En Proceso' THEN 1
                        WHEN 'Asignada' THEN 2
                        WHEN 'Programada' THEN 3
                        WHEN 'Pendiente' THEN 4
                        WHEN 'Completada' THEN 5
                        ELSE 6
                    END
            """;
            
            try (PreparedStatement pstmt = conn.prepareStatement(sqlOrdenes)) {
                pstmt.setDate(1, java.sql.Date.valueOf(fechaFiltro)); 
                
                try (ResultSet rs = pstmt.executeQuery()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            row.put(metaData.getColumnLabel(i), rs.getObject(i));
                        }
                        ordenesDelDia.add(row);
                    }
                }
            }
            
            request.setAttribute("ordenesDelDia", ordenesDelDia);
            request.setAttribute("fechaSeleccionada", java.sql.Date.valueOf(fechaFiltro)); 
            request.setAttribute("hoy", hoy);

            // ESTADÍSTICAS ADICIONALES
            Map<String, Long> ordenesPorEstado = new HashMap<>();
            List<Map<String, Object>> estadosData = queryForList(conn, """
                SELECT Estado, COUNT(*) as total
                FROM orden_trabajo
                GROUP BY Estado
            """);
            
            for (Map<String, Object> row : estadosData) {
                ordenesPorEstado.put((String) row.get("Estado"), ((Number) row.get("total")).longValue());
            }
            
            Map<String, Object> costosDelMes = queryForMap(conn, """
                SELECT 
                    COALESCE(SUM(Costo_Repuestos), 0) AS totalRepuestos,
                    COALESCE(SUM(Costo_Mano_Obra), 0) AS totalManoObra,
                    COALESCE(SUM(Costo_Total), 0) AS costoTotal,
                    COUNT(*) AS ordenesCompletadas
                FROM orden_trabajo
                WHERE Estado = 'Completada'
                  AND MONTH(Fecha_Fin_Real) = MONTH(CURDATE())
                  AND YEAR(Fecha_Fin_Real) = YEAR(CURDATE())
            """);
            
            List<Map<String, Object>> proximosMantenimientos = queryForList(conn, """
                SELECT 
                    v.Placa,
                    v.Marca,
                    v.Modelo,
                    v.Kilometraje_Actual,
                    v.Kilometraje_Proximo_Mantenimiento,
                    v.Fecha_Proxima_Mantenimiento,
                    s.Nombre_Sede AS sede
                FROM vehiculo v
                JOIN sede s ON v.ID_Sede = s.ID_Sede
                WHERE v.Fecha_Proxima_Mantenimiento BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)
                   OR v.Kilometraje_Actual >= (v.Kilometraje_Proximo_Mantenimiento - 1000)
                ORDER BY v.Fecha_Proxima_Mantenimiento
                LIMIT 5
            """);

            // AGREGAR ATRIBUTOS
            request.setAttribute("totalVehiculos", totalVehiculos);
            request.setAttribute("ordenesAbiertas", ordenesAbiertas);
            request.setAttribute("vehiculosEnTaller", vehiculosEnTaller);
            request.setAttribute("tecnicosActivos", tecnicosActivos);
            request.setAttribute("productosCriticos", productosCriticos);
            request.setAttribute("preventivoCount", preventivoCount);
            request.setAttribute("correctivoCount", correctivoCount);
            request.setAttribute("porcentajePreventivo", porcentajePreventivo);
            request.setAttribute("porcentajeCorrectivo", porcentajeCorrectivo);
            request.setAttribute("ordenesPorEstado", ordenesPorEstado);
            request.setAttribute("costosDelMes", costosDelMes);
            request.setAttribute("proximosMantenimientos", proximosMantenimientos);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos en DashboardServlet", e);
            request.setAttribute("errorMessage", "Error interno al cargar el dashboard: " + e.getMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error en el DashboardServlet", e);
            request.setAttribute("errorMessage", "Error inesperado: " + e.getMessage());
        }
        
        request.getRequestDispatcher("/jsp/dashboard.jsp").forward(request, response);
    }
}