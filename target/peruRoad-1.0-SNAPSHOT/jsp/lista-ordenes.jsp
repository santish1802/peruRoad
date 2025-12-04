<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Órdenes de Trabajo | Perú Road Logistics</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
    </head>
    <body>

        <div class="main-container">

        <%-- @c-red SIDEBAR --%>
        <%@ include file="/jsp/include/sidebar.jspf" %>

            <!-- CONTENIDO PRINCIPAL -->
            <div class="main-content p-4">
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h3 class="mb-0">Órdenes de Trabajo</h3>
                    <div class="d-flex gap-2">
                        <a href="${pageContext.request.contextPath}/taller/en-proceso" class="btn btn-secondary">
                            <i class="bi bi-gear-fill"></i> En Proceso
                        </a>
                        <a href="${pageContext.request.contextPath}/taller/nuevo" class="btn btn-primary">
                            <i class="bi bi-plus-circle"></i> Nueva Orden
                        </a>
                    </div>
                </div>

                <!-- PESTAÑAS -->
                <ul class="nav nav-tabs" id="ordenTabs">
                    <li class="nav-item">
                        <button class="nav-link active" data-bs-toggle="tab" data-bs-target="#por-hacer">Por Hacer</button>
                    </li>
                    <li class="nav-item">
                        <button class="nav-link" data-bs-toggle="tab" data-bs-target="#completadas">Completadas</button>
                    </li>
                </ul>

                <div class="tab-content mt-3">
                    <!-- POR HACER -->
                    <div class="tab-pane fade show active" id="por-hacer">
                        <c:if test="${empty ordenesPorHacer}">
                            <div class="alert alert-info">No hay órdenes por hacer.</div>
                        </c:if>
                        <c:if test="${not empty ordenesPorHacer}">
                            <table class="table table-hover align-middle shadow-sm rounded">
                                <thead class="table-light">
                                    <tr>
                                        <th>#</th>
                                        <th>Vehículo</th>
                                        <th>Tipo</th>
                                        <th>Motivo</th>
                                        <th>Estado</th>
                                        <th>Programada</th>
                                        <th>Técnico</th>
                                        <th>Acciones</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="o" items="${ordenesPorHacer}" varStatus="status">
                                        <c:set var="reversedIndex" value="${fn:length(ordenesPorHacer) - status.index - 1}" />
                                        <c:set var="orden" value="${ordenesPorHacer[reversedIndex]}" />
                                        <tr>
                                            <td>${orden.ID_Orden}</td>
                                            <td>${orden.Placa} (${orden.Marca} ${orden.Modelo})</td>
                                            <td>${orden.Tipo_Orden}</td>
                                            <td>${orden.Motivo_Descripcion}</td>
                                            <td>${orden.Estado}</td>
                                            <td>${orden.Fecha_Programada}</td>
                                            <td>${orden.Tecnico_Asignado}</td>
                                            <td>
                                                <div class="btn-group btn-group-sm">
                                                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/taller/detalle/${orden.ID_Orden}" title="Ver"><i class="bi bi-eye"></i></a>
                                                    <a class="btn btn-outline-warning" href="${pageContext.request.contextPath}/taller/editar/${orden.ID_Orden}" title="Editar"><i class="bi bi-pencil"></i></a>
                                                    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/taller/lista?action=iniciar&id=${orden.ID_Orden}" title="Iniciar trabajo"><i class="bi bi-play-circle"></i></a>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:if>
                    </div>

                    <!-- COMPLETADAS -->
                    <div class="tab-pane fade" id="completadas">
                        <c:if test="${empty ordenesCompletadas}">
                            <div class="alert alert-info">No hay órdenes completadas.</div>
                        </c:if>
                        <c:if test="${not empty ordenesCompletadas}">
                            <table class="table table-hover align-middle shadow-sm rounded">
                                <thead class="table-light">
                                    <tr>
                                        <th>#</th>
                                        <th>Vehículo</th>
                                        <th>Tipo</th>
                                        <th>Motivo</th>
                                        <th>Horas</th>
                                        <th>Costo Total</th>
                                        <th>Técnico</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="o" items="${ordenesCompletadas}" varStatus="status">
                                        <c:set var="reversedIndex" value="${fn:length(ordenesCompletadas) - status.index - 1}" />
                                        <c:set var="orden" value="${ordenesCompletadas[reversedIndex]}" />
                                        <tr>
                                            <td>${orden.ID_Orden}</td>
                                            <td>${orden.Placa} (${orden.Marca} ${orden.Modelo})</td>
                                            <td>${orden.Tipo_Orden}</td>
                                            <td>${orden.Motivo_Descripcion}</td>
                                            <td>${orden.Horas_Trabajadas}</td>
                                            <td>S/. ${orden.Costo_Total}</td>
                                            <td>${orden.Tecnico_Asignado}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>