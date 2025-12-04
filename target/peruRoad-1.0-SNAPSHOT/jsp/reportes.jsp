<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Se añade el taglib de funciones si se usara, aunque en el archivo de reportes no se usa directamente --%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Reportes | Perú Road Logistics</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
        <style>
            /* Estilos originales del archivo de reportes, adaptados o mantenidos */
            .report-card {
                border-left: 4px solid #0d6efd;
                transition: all 0.3s;
            }
            .report-card:hover {
                box-shadow: 0 4px 8px rgba(0,0,0,0.1);
                transform: translateY(-2px);
            }
            .filter-section {
                background-color: #f8f9fa;
                border-radius: 8px;
                padding: 20px;
                margin-bottom: 20px;
            }
            .table-wrapper {
                overflow-x: auto;
                margin-top: 20px;
            }
            .export-buttons {
                display: flex;
                gap: 10px;
                margin-bottom: 15px;
            }
            .stat-badge {
                font-size: 0.9em;
                padding: 5px 10px;
            }
        </style>
    </head>
    <body>

        <div class="main-container">

            <%-- SIDEBAR (Incluido para mantener la estructura de lista-ordenes.jsp) --%>
            <%@ include file="/jsp/include/sidebar.jspf" %>

            <div class="main-content p-4">

                <%-- ENCABEZADO DE PÁGINA adaptado a lista-ordenes.jsp --%>
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h3 class="mb-0"><i class="bi bi-file-earmark-bar-graph"></i> Sistema de Reportes</h3>
                    <%-- No hay botones de acción principal en la esquina superior derecha para Reportes --%>
                </div>

                <p class="text-muted">Genera y exporta reportes del sistema de mantenimiento</p>

                <div class="filter-section">
                    <form action="${pageContext.request.contextPath}/reportes" method="get">
                        <div class="row g-3">
                            <div class="col-md-3">
                                <label for="tipo" class="form-label"><i class="bi bi-filter"></i> Tipo de Reporte</label>
                                <select class="form-select" id="tipo" name="tipo" required>
                                    <option value="ordenes" ${tipoReporte eq 'ordenes' ? 'selected' : ''}>Órdenes de Trabajo</option>
                                    <option value="stock" ${tipoReporte eq 'stock' ? 'selected' : ''}>Stock Bajo</option>
                                    <option value="costos" ${tipoReporte eq 'costos' ? 'selected' : ''}>Costos por Sede</option>
                                    <option value="vehiculos" ${tipoReporte eq 'vehiculos' ? 'selected' : ''}>Estado de Vehículos</option>
                                    <option value="tecnicos" ${tipoReporte eq 'tecnicos' ? 'selected' : ''}>Productividad Técnicos</option>
                                </select>
                            </div>

                            <div class="col-md-3">
                                <label for="id_sede" class="form-label"><i class="bi bi-building"></i> Sede</label>
                                <select class="form-select" id="id_sede" name="id_sede">
                                    <option value="">Todas las sedes</option>
                                    <c:forEach var="sede" items="${sedes}">
                                        <option value="${sede.ID_Sede}" ${idSede eq sede.ID_Sede ? 'selected' : ''}>
                                            ${sede.Nombre_Sede}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <div class="col-md-2" id="fechaInicioDiv">
                                <label for="fecha_inicio" class="form-label"><i class="bi bi-calendar"></i> Desde</label>
                                <input type="date" class="form-control" id="fecha_inicio" name="fecha_inicio" 
                                       value="${fechaInicio}">
                            </div>

                            <div class="col-md-2" id="fechaFinDiv">
                                <label for="fecha_fin" class="form-label"><i class="bi bi-calendar-check"></i> Hasta</label>
                                <input type="date" class="form-control" id="fecha_fin" name="fecha_fin" 
                                       value="${fechaFin}">
                            </div>

                            <div class="col-md-2 d-flex align-items-end">
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-search"></i> Generar
                                </button>
                            </div>
                        </div>
                    </form>
                </div>

                <c:if test="${not empty datos}">
                    <div class="export-buttons">
                        <form action="${pageContext.request.contextPath}/reportes/export" method="get" class="d-inline">
                            <input type="hidden" name="tipo" value="${tipoReporte}">
                            <input type="hidden" name="formato" value="excel">
                            <input type="hidden" name="id_sede" value="${idSede}">
                            <input type="hidden" name="fecha_inicio" value="${fechaInicio}">
                            <input type="hidden" name="fecha_fin" value="${fechaFin}">
                            <button type="submit" class="btn btn-success">
                                <i class="bi bi-file-earmark-excel"></i> Exportar a Excel
                            </button>
                        </form>

                        <form action="${pageContext.request.contextPath}/reportes/export" method="get" class="d-inline">
                            <input type="hidden" name="tipo" value="${tipoReporte}">
                            <input type="hidden" name="formato" value="pdf">
                            <input type="hidden" name="id_sede" value="${idSede}">
                            <input type="hidden" name="fecha_inicio" value="${fechaInicio}">
                            <input type="hidden" name="fecha_fin" value="${fechaFin}">
                            <button type="submit" class="btn btn-danger">
                                <i class="bi bi-file-earmark-pdf"></i> Exportar a PDF
                            </button>
                        </form>
                    </div>
                </c:if>

                <div class="table-wrapper">
                    <c:choose>
                        <c:when test="${empty datos}">
                            <div class="alert alert-info text-center">
                                <i class="bi bi-info-circle"></i> No hay datos para mostrar. Selecciona los filtros y haz clic en "Generar".
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:if test="${tipoReporte eq 'ordenes'}">
                                <div class="card shadow-sm rounded">
                                    <div class="card-header bg-primary text-white">
                                        <h5 class="mb-0"><i class="bi bi-file-text"></i> Reporte de Órdenes de Trabajo</h5>
                                    </div>
                                    <div class="card-body">
                                        <div class="alert alert-light">
                                            <strong>Total de órdenes:</strong> <span class="badge bg-primary">${datos.size()}</span>
                                        </div>
                                        <table class="table table-striped table-hover align-middle">
                                            <thead class="table-dark">
                                                <tr>
                                                    <th>ID</th>
                                                    <th>Placa</th>
                                                    <th>Sede</th>
                                                    <th>Tipo</th>
                                                    <th>Estado</th>
                                                    <th>Fecha Creación</th>
                                                    <th>Fecha Fin</th>
                                                    <th>Horas</th>
                                                    <th>Técnico</th>
                                                    <th>Costo Repuestos</th>
                                                    <th>Costo M.O.</th>
                                                    <th>Costo Total</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="row" items="${datos}">
                                                    <tr>
                                                        <td>${row.ID_Orden}</td>
                                                        <td><strong>${row.Placa}</strong></td>
                                                        <td>${row.Nombre_Sede}</td>
                                                        <td><span class="badge bg-info">${row.Tipo_Orden}</span></td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${row.Estado eq 'Completada'}">
                                                                    <span class="badge bg-success">${row.Estado}</span>
                                                                </c:when>
                                                                <c:when test="${row.Estado eq 'En Proceso'}">
                                                                    <span class="badge bg-warning">${row.Estado}</span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="badge bg-secondary">${row.Estado}</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                        <td><fmt:formatDate value="${row.Fecha_Creacion}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                        <td><fmt:formatDate value="${row.Fecha_Fin_Real}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                        <td>${row.Horas_Trabajadas}</td>
                                                        <td>${row.Tecnico}</td>
                                                        <td>S/ <fmt:formatNumber value="${row.Costo_Repuestos}" minFractionDigits="2"/></td>
                                                        <td>S/ <fmt:formatNumber value="${row.Costo_Mano_Obra}" minFractionDigits="2"/></td>
                                                        <td><strong>S/ <fmt:formatNumber value="${row.Costo_Total}" minFractionDigits="2"/></strong></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${tipoReporte eq 'stock'}">
                                <div class="card shadow-sm rounded">
                                    <div class="card-header bg-warning text-dark">
                                        <h5 class="mb-0"><i class="bi bi-exclamation-triangle"></i> Reporte de Stock Bajo</h5>
                                    </div>
                                    <div class="card-body">
                                        <div class="alert alert-warning">
                                            <strong>Productos con stock bajo:</strong> <span class="badge bg-warning text-dark">${datos.size()}</span>
                                        </div>
                                        <table class="table table-striped table-hover align-middle">
                                            <thead class="table-warning">
                                                <tr>
                                                    <th>Código</th>
                                                    <th>Descripción</th>
                                                    <th>Categoría</th>
                                                    <th>Sede</th>
                                                    <th>Almacén</th>
                                                    <th>Stock Actual</th>
                                                    <th>Stock Mínimo</th>
                                                    <th>Faltante</th>
                                                    <th>Ubicación</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="row" items="${datos}">
                                                    <tr>
                                                        <td><strong>${row.Codigo_Producto}</strong></td>
                                                        <td>${row.Descripcion}</td>
                                                        <td><span class="badge bg-secondary">${row.Categoria}</span></td>
                                                        <td>${row.Nombre_Sede}</td>
                                                        <td>${row.Almacen}</td>
                                                        <td><span class="badge bg-danger">${row.Stock_Actual}</span></td>
                                                        <td>${row.Stock_Minimo_Global}</td>
                                                        <td><strong class="text-danger">${row.Faltante}</strong></td>
                                                        <td>${row.Ubicacion_Fisica}</td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${tipoReporte eq 'costos'}">
                                <div class="card shadow-sm rounded">
                                    <div class="card-header bg-success text-white">
                                        <h5 class="mb-0"><i class="bi bi-cash-stack"></i> Reporte de Costos por Sede</h5>
                                    </div>
                                    <div class="card-body">
                                        <table class="table table-striped table-hover align-middle">
                                            <thead class="table-success">
                                                <tr>
                                                    <th>Sede</th>
                                                    <th>Total Órdenes</th>
                                                    <th>Total Repuestos</th>
                                                    <th>Total Mano de Obra</th>
                                                    <th>Costo Total</th>
                                                    <th>Promedio por Orden</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="row" items="${datos}">
                                                    <tr>
                                                        <td><strong>${row.Nombre_Sede}</strong></td>
                                                        <td><span class="badge bg-info">${row.Total_Ordenes}</span></td>
                                                        <td>S/ <fmt:formatNumber value="${row.Total_Repuestos}" minFractionDigits="2"/></td>
                                                        <td>S/ <fmt:formatNumber value="${row.Total_Mano_Obra}" minFractionDigits="2"/></td>
                                                        <td><strong>S/ <fmt:formatNumber value="${row.Costo_Total_General}" minFractionDigits="2"/></strong></td>
                                                        <td>S/ <fmt:formatNumber value="${row.Promedio_Por_Orden}" minFractionDigits="2"/></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${tipoReporte eq 'vehiculos'}">
                                <div class="card shadow-sm rounded">
                                    <div class="card-header bg-info text-white">
                                        <h5 class="mb-0"><i class="bi bi-truck"></i> Reporte de Estado de Vehículos</h5>
                                    </div>
                                    <div class="card-body">
                                        <div class="alert alert-light">
                                            <strong>Total de vehículos:</strong> <span class="badge bg-info">${datos.size()}</span>
                                        </div>
                                        <table class="table table-striped table-hover align-middle">
                                            <thead class="table-info">
                                                <tr>
                                                    <th>Placa</th>
                                                    <th>Marca</th>
                                                    <th>Modelo</th>
                                                    <th>Año</th>
                                                    <th>Sede</th>
                                                    <th>Kilometraje</th>
                                                    <th>Estado</th>
                                                    <th>Próximo Mtto.</th>
                                                    <th>KM Hasta Mtto.</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="row" items="${datos}">
                                                    <tr>
                                                        <td><strong>${row.Placa}</strong></td>
                                                        <td>${row.Marca}</td>
                                                        <td>${row.Modelo}</td>
                                                        <td>${row.Año}</td>
                                                        <td>${row.Nombre_Sede}</td>
                                                        <td><fmt:formatNumber value="${row.Kilometraje_Actual}"/> km</td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${row.Estado eq 'Activo'}">
                                                                    <span class="badge bg-success">${row.Estado}</span>
                                                                </c:when>
                                                                <c:when test="${row.Estado eq 'En Mantenimiento'}">
                                                                    <span class="badge bg-warning">${row.Estado}</span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="badge bg-secondary">${row.Estado}</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                        <td><fmt:formatDate value="${row.Fecha_Proxima_Mantenimiento}" pattern="dd/MM/yyyy"/></td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${row.KM_Hasta_Mantenimiento < 1000}">
                                                                    <span class="badge bg-danger"><fmt:formatNumber value="${row.KM_Hasta_Mantenimiento}"/> km</span>
                                                                </c:when>
                                                                <c:when test="${row.KM_Hasta_Mantenimiento < 3000}">
                                                                    <span class="badge bg-warning"><fmt:formatNumber value="${row.KM_Hasta_Mantenimiento}"/> km</span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="badge bg-success"><fmt:formatNumber value="${row.KM_Hasta_Mantenimiento}"/> km</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${tipoReporte eq 'tecnicos'}">
                                <div class="card shadow-sm rounded">
                                    <div class="card-header bg-dark text-white">
                                        <h5 class="mb-0"><i class="bi bi-person-gear"></i> Reporte de Productividad de Técnicos</h5>
                                    </div>
                                    <div class="card-body">
                                        <div class="alert alert-light">
                                            <strong>Total de técnicos:</strong> <span class="badge bg-dark">${datos.size()}</span>
                                        </div>
                                        <table class="table table-striped table-hover align-middle">
                                            <thead class="table-dark">
                                                <tr>
                                                    <th>Técnico</th>
                                                    <th>Especialidad</th>
                                                    <th>Sede</th>
                                                    <th>Total Órdenes</th>
                                                    <th>Total Horas</th>
                                                    <th>Promedio Horas/Orden</th>
                                                    <th>Costo Total Generado</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="row" items="${datos}">
                                                    <tr>
                                                        <td><strong>${row.Tecnico}</strong></td>
                                                        <td><span class="badge bg-primary">${row.Especialidad}</span></td>
                                                        <td>${row.Nombre_Sede}</td>
                                                        <td><span class="badge bg-info">${row.Total_Ordenes}</span></td>
                                                        <td><fmt:formatNumber value="${row.Total_Horas}" maxFractionDigits="2"/></td>
                                                        <td><fmt:formatNumber value="${row.Promedio_Horas_Por_Orden}" maxFractionDigits="2"/></td>
                                                        <td><strong>S/ <fmt:formatNumber value="${row.Costo_Total_Generado}" minFractionDigits="2"/></strong></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Mostrar/ocultar campos de fecha según el tipo de reporte
            document.getElementById('tipo').addEventListener('change', function() {
                const tipo = this.value;
                const fechaInicioDiv = document.getElementById('fechaInicioDiv');
                const fechaFinDiv = document.getElementById('fechaFinDiv');
                
                // Los reportes que necesitan fechas
                const reportesConFecha = ['ordenes', 'costos', 'tecnicos'];
                
                if (reportesConFecha.includes(tipo)) {
                    fechaInicioDiv.style.display = 'block';
                    fechaFinDiv.style.display = 'block';
                } else {
                    fechaInicioDiv.style.display = 'none';
                    fechaFinDiv.style.display = 'none';
                }
            });

            // Ejecutar al cargar la página
            document.addEventListener('DOMContentLoaded', function() {
                document.getElementById('tipo').dispatchEvent(new Event('change'));
            });
        </script>
    </body>
</html>