package com.utp.peruroad.servlet;

import com.utp.peruroad.util.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Apache POI imports para Excel
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// iText imports para PDF
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

// Java standard library
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/reportes", "/reportes/export"})
public class ReportesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String pathInfo = request.getRequestURI();
        
        if (pathInfo.endsWith("/export")) {
            exportarReporte(request, response);
        } else {
            mostrarReportes(request, response);
        }
    }

    private void mostrarReportes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String tipoReporte = request.getParameter("tipo");
        if (tipoReporte == null) tipoReporte = "ordenes";
        
        String fechaInicio = request.getParameter("fecha_inicio");
        String fechaFin = request.getParameter("fecha_fin");
        String idSede = request.getParameter("id_sede");

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Cargar lista de sedes para el filtro
            List<Map<String, Object>> sedes = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement("SELECT ID_Sede, Nombre_Sede FROM sede ORDER BY Nombre_Sede");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> sede = new HashMap<>();
                    sede.put("ID_Sede", rs.getInt("ID_Sede"));
                    sede.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    sedes.add(sede);
                }
            }
            request.setAttribute("sedes", sedes);

            // Generar el reporte según el tipo
            List<Map<String, Object>> datos = null;
            
            switch (tipoReporte) {
                case "ordenes":
                    datos = reporteOrdenesTrabajo(conn, fechaInicio, fechaFin, idSede);
                    break;
                case "stock":
                    datos = reporteStockBajo(conn, idSede);
                    break;
                case "costos":
                    datos = reporteCostos(conn, fechaInicio, fechaFin, idSede);
                    break;
                case "vehiculos":
                    datos = reporteVehiculos(conn, idSede);
                    break;
                case "tecnicos":
                    datos = reporteTecnicosProductividad(conn, fechaInicio, fechaFin, idSede);
                    break;
                default:
                    datos = new ArrayList<>();
            }

            request.setAttribute("datos", datos);
            request.setAttribute("tipoReporte", tipoReporte);
            request.setAttribute("fechaInicio", fechaInicio);
            request.setAttribute("fechaFin", fechaFin);
            request.setAttribute("idSede", idSede);

            request.getRequestDispatcher("/jsp/reportes.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private List<Map<String, Object>> reporteOrdenesTrabajo(Connection conn, String fechaInicio, String fechaFin, String idSede) 
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT o.ID_Orden, v.Placa, s.Nombre_Sede, o.Tipo_Orden, o.Estado, " +
            "o.Fecha_Creacion, o.Fecha_Fin_Real, o.Horas_Trabajadas, " +
            "CONCAT(t.Nombres, ' ', t.Apellidos) AS Tecnico, " +
            "o.Costo_Repuestos, o.Costo_Mano_Obra, o.Costo_Total " +
            "FROM orden_trabajo o " +
            "JOIN vehiculo v ON o.ID_Vehiculo = v.ID_Vehiculo " +
            "JOIN sede s ON o.ID_Sede = s.ID_Sede " +
            "LEFT JOIN tecnico t ON o.ID_Tecnico_Asignado = t.ID_Tecnico " +
            "WHERE 1=1 "
        );

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND o.Fecha_Creacion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND o.Fecha_Creacion <= ? ");
        }
        if (idSede != null && !idSede.isEmpty()) {
            sql.append("AND o.ID_Sede = ? ");
        }
        
        sql.append("ORDER BY o.Fecha_Creacion DESC");

        List<Map<String, Object>> resultado = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                ps.setString(paramIndex++, fechaInicio);
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                ps.setString(paramIndex++, fechaFin + " 23:59:59");
            }
            if (idSede != null && !idSede.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(idSede));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("ID_Orden", rs.getInt("ID_Orden"));
                    row.put("Placa", rs.getString("Placa"));
                    row.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    row.put("Tipo_Orden", rs.getString("Tipo_Orden"));
                    row.put("Estado", rs.getString("Estado"));
                    row.put("Fecha_Creacion", rs.getTimestamp("Fecha_Creacion"));
                    row.put("Fecha_Fin_Real", rs.getTimestamp("Fecha_Fin_Real"));
                    row.put("Horas_Trabajadas", rs.getBigDecimal("Horas_Trabajadas"));
                    row.put("Tecnico", rs.getString("Tecnico"));
                    row.put("Costo_Repuestos", rs.getBigDecimal("Costo_Repuestos"));
                    row.put("Costo_Mano_Obra", rs.getBigDecimal("Costo_Mano_Obra"));
                    row.put("Costo_Total", rs.getBigDecimal("Costo_Total"));
                    resultado.add(row);
                }
            }
        }
        return resultado;
    }

    private List<Map<String, Object>> reporteStockBajo(Connection conn, String idSede) 
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT p.Codigo_Producto, p.Descripcion, p.Categoria, " +
            "s.Nombre_Sede, a.Descripcion AS Almacen, " +
            "sa.Stock_Actual, p.Stock_Minimo_Global, sa.Ubicacion_Fisica, " +
            "(p.Stock_Minimo_Global - sa.Stock_Actual) AS Faltante " +
            "FROM stock_almacen sa " +
            "JOIN producto p ON sa.ID_Producto = p.ID_Producto " +
            "JOIN almacen a ON sa.ID_Almacen = a.ID_Almacen " +
            "JOIN sede s ON a.ID_Sede = s.ID_Sede " +
            "WHERE sa.Stock_Actual < p.Stock_Minimo_Global "
        );

        if (idSede != null && !idSede.isEmpty()) {
            sql.append("AND a.ID_Sede = ? ");
        }
        
        sql.append("ORDER BY (p.Stock_Minimo_Global - sa.Stock_Actual) DESC");

        List<Map<String, Object>> resultado = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (idSede != null && !idSede.isEmpty()) {
                ps.setInt(1, Integer.parseInt(idSede));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("Codigo_Producto", rs.getString("Codigo_Producto"));
                    row.put("Descripcion", rs.getString("Descripcion"));
                    row.put("Categoria", rs.getString("Categoria"));
                    row.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    row.put("Almacen", rs.getString("Almacen"));
                    row.put("Stock_Actual", rs.getInt("Stock_Actual"));
                    row.put("Stock_Minimo_Global", rs.getInt("Stock_Minimo_Global"));
                    row.put("Ubicacion_Fisica", rs.getString("Ubicacion_Fisica"));
                    row.put("Faltante", rs.getInt("Faltante"));
                    resultado.add(row);
                }
            }
        }
        return resultado;
    }

    private List<Map<String, Object>> reporteCostos(Connection conn, String fechaInicio, String fechaFin, String idSede) 
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT s.Nombre_Sede, " +
            "COUNT(o.ID_Orden) AS Total_Ordenes, " +
            "SUM(o.Costo_Repuestos) AS Total_Repuestos, " +
            "SUM(o.Costo_Mano_Obra) AS Total_Mano_Obra, " +
            "SUM(o.Costo_Total) AS Costo_Total_General, " +
            "AVG(o.Costo_Total) AS Promedio_Por_Orden " +
            "FROM orden_trabajo o " +
            "JOIN sede s ON o.ID_Sede = s.ID_Sede " +
            "WHERE 1=1 "
        );

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND o.Fecha_Creacion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND o.Fecha_Creacion <= ? ");
        }
        if (idSede != null && !idSede.isEmpty()) {
            sql.append("AND o.ID_Sede = ? ");
        }
        
        sql.append("GROUP BY s.ID_Sede, s.Nombre_Sede ORDER BY Costo_Total_General DESC");

        List<Map<String, Object>> resultado = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                ps.setString(paramIndex++, fechaInicio);
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                ps.setString(paramIndex++, fechaFin + " 23:59:59");
            }
            if (idSede != null && !idSede.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(idSede));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    row.put("Total_Ordenes", rs.getInt("Total_Ordenes"));
                    row.put("Total_Repuestos", rs.getBigDecimal("Total_Repuestos"));
                    row.put("Total_Mano_Obra", rs.getBigDecimal("Total_Mano_Obra"));
                    row.put("Costo_Total_General", rs.getBigDecimal("Costo_Total_General"));
                    row.put("Promedio_Por_Orden", rs.getBigDecimal("Promedio_Por_Orden"));
                    resultado.add(row);
                }
            }
        }
        return resultado;
    }

    private List<Map<String, Object>> reporteVehiculos(Connection conn, String idSede) 
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT v.Placa, v.Marca, v.Modelo, v.Año, s.Nombre_Sede, " +
            "v.Kilometraje_Actual, v.Estado, v.Fecha_Proxima_Mantenimiento, " +
            "(v.Kilometraje_Proximo_Mantenimiento - v.Kilometraje_Actual) AS KM_Hasta_Mantenimiento " +
            "FROM vehiculo v " +
            "JOIN sede s ON v.ID_Sede = s.ID_Sede " +
            "WHERE 1=1 "
        );

        if (idSede != null && !idSede.isEmpty()) {
            sql.append("AND v.ID_Sede = ? ");
        }
        
        sql.append("ORDER BY KM_Hasta_Mantenimiento ASC");

        List<Map<String, Object>> resultado = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (idSede != null && !idSede.isEmpty()) {
                ps.setInt(1, Integer.parseInt(idSede));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("Placa", rs.getString("Placa"));
                    row.put("Marca", rs.getString("Marca"));
                    row.put("Modelo", rs.getString("Modelo"));
                    row.put("Año", rs.getInt("Año"));
                    row.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    row.put("Kilometraje_Actual", rs.getInt("Kilometraje_Actual"));
                    row.put("Estado", rs.getString("Estado"));
                    row.put("Fecha_Proxima_Mantenimiento", rs.getDate("Fecha_Proxima_Mantenimiento"));
                    row.put("KM_Hasta_Mantenimiento", rs.getInt("KM_Hasta_Mantenimiento"));
                    resultado.add(row);
                }
            }
        }
        return resultado;
    }

    private List<Map<String, Object>> reporteTecnicosProductividad(Connection conn, String fechaInicio, String fechaFin, String idSede) 
            throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT CONCAT(t.Nombres, ' ', t.Apellidos) AS Tecnico, " +
            "t.Especialidad, s.Nombre_Sede, " +
            "COUNT(o.ID_Orden) AS Total_Ordenes, " +
            "SUM(o.Horas_Trabajadas) AS Total_Horas, " +
            "AVG(o.Horas_Trabajadas) AS Promedio_Horas_Por_Orden, " +
            "SUM(o.Costo_Total) AS Costo_Total_Generado " +
            "FROM tecnico t " +
            "JOIN sede s ON t.ID_Sede = s.ID_Sede " +
            "LEFT JOIN orden_trabajo o ON t.ID_Tecnico = o.ID_Tecnico_Asignado " +
            "WHERE 1=1 "
        );

        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            sql.append("AND o.Fecha_Creacion >= ? ");
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            sql.append("AND o.Fecha_Creacion <= ? ");
        }
        if (idSede != null && !idSede.isEmpty()) {
            sql.append("AND t.ID_Sede = ? ");
        }
        
        sql.append("GROUP BY t.ID_Tecnico, t.Nombres, t.Apellidos, t.Especialidad, s.Nombre_Sede ");
        sql.append("ORDER BY Total_Ordenes DESC");

        List<Map<String, Object>> resultado = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                ps.setString(paramIndex++, fechaInicio);
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                ps.setString(paramIndex++, fechaFin + " 23:59:59");
            }
            if (idSede != null && !idSede.isEmpty()) {
                ps.setInt(paramIndex++, Integer.parseInt(idSede));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("Tecnico", rs.getString("Tecnico"));
                    row.put("Especialidad", rs.getString("Especialidad"));
                    row.put("Nombre_Sede", rs.getString("Nombre_Sede"));
                    row.put("Total_Ordenes", rs.getInt("Total_Ordenes"));
                    row.put("Total_Horas", rs.getBigDecimal("Total_Horas"));
                    row.put("Promedio_Horas_Por_Orden", rs.getBigDecimal("Promedio_Horas_Por_Orden"));
                    row.put("Costo_Total_Generado", rs.getBigDecimal("Costo_Total_Generado"));
                    resultado.add(row);
                }
            }
        }
        return resultado;
    }

    private void exportarReporte(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String formato = request.getParameter("formato");
        String tipoReporte = request.getParameter("tipo");
        String fechaInicio = request.getParameter("fecha_inicio");
        String fechaFin = request.getParameter("fecha_fin");
        String idSede = request.getParameter("id_sede");

        try (Connection conn = DatabaseConnection.getConnection()) {
            List<Map<String, Object>> datos = null;
            
            switch (tipoReporte) {
                case "ordenes":
                    datos = reporteOrdenesTrabajo(conn, fechaInicio, fechaFin, idSede);
                    break;
                case "stock":
                    datos = reporteStockBajo(conn, idSede);
                    break;
                case "costos":
                    datos = reporteCostos(conn, fechaInicio, fechaFin, idSede);
                    break;
                case "vehiculos":
                    datos = reporteVehiculos(conn, idSede);
                    break;
                case "tecnicos":
                    datos = reporteTecnicosProductividad(conn, fechaInicio, fechaFin, idSede);
                    break;
            }

            if ("excel".equals(formato)) {
                exportarExcel(response, datos, tipoReporte);
            } else if ("pdf".equals(formato)) {
                exportarPDF(response, datos, tipoReporte);
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void exportarExcel(HttpServletResponse response, List<Map<String, Object>> datos, String tipoReporte) 
            throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_" + tipoReporte + ".xlsx");

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Reporte " + tipoReporte);

        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        if (datos != null && !datos.isEmpty()) {
            Row headerRow = sheet.createRow(0);
            Map<String, Object> firstRow = datos.get(0);
            int colNum = 0;
            for (String key : firstRow.keySet()) {
                Cell cell = headerRow.createCell(colNum++);
                cell.setCellValue(key);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (Map<String, Object> row : datos) {
                Row dataRow = sheet.createRow(rowNum++);
                colNum = 0;
                for (Object value : row.values()) {
                    Cell cell = dataRow.createCell(colNum++);
                    if (value != null) {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            for (int i = 0; i < firstRow.size(); i++) {
                sheet.autoSizeColumn(i);
            }
        }

        try (OutputStream out = response.getOutputStream()) {
            workbook.write(out);
        }
        workbook.close();
    }

    private void exportarPDF(HttpServletResponse response, List<Map<String, Object>> datos, String tipoReporte) 
            throws DocumentException, IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_" + tipoReporte + ".pdf");

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph title = new Paragraph("Reporte: " + tipoReporte.toUpperCase(), titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        if (datos != null && !datos.isEmpty()) {
            Map<String, Object> firstRow = datos.get(0);
            PdfPTable table = new PdfPTable(firstRow.size());
            table.setWidthPercentage(100);

            com.itextpdf.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            for (String key : firstRow.keySet()) {
                PdfPCell cell = new PdfPCell(new Phrase(key, headerFont));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            com.itextpdf.text.Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
            for (Map<String, Object> row : datos) {
                for (Object value : row.values()) {
                    PdfPCell cell = new PdfPCell(new Phrase(value != null ? value.toString() : "", dataFont));
                    table.addCell(cell);
                }
            }

            document.add(table);
        }

        document.close();
    }
}