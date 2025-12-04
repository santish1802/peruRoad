<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Orden de Trabajo #${orden.ID_Orden}</title>

        <!-- Bootstrap + Iconos + Global Styles -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" 
              rel="stylesheet" crossorigin="anonymous">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
    </head>
    <body>

        <div class="main-container">

            <%-- @c-red SIDEBAR --%>
            <%@ include file="/jsp/include/sidebar.jspf" %>
            
            <!-- Main Content -->
            <div class="main-content">
                <div class="container-fluid">

                    <div class="welcome-header d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 class="mb-1">Detalle de Orden #${orden.ID_Orden}</h2>
                            <p class="mb-0">Información general, costos y estado</p>
                        </div>
                        <i class="bi bi-clipboard-check fs-1 text-white opacity-75"></i>
                    </div>

                    <div class="card shadow-sm border-0 p-4">

                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div>
                                <span class="badge bg-secondary">${orden.Estado}</span>
                                <span class="badge bg-info">${orden.Tipo_Orden}</span>
                            </div>
                            <a href="${pageContext.request.contextPath}/taller/lista" class="btn btn-sm btn-outline-secondary">
                                <i class="bi bi-arrow-left"></i> Volver
                            </a>
                        </div>

                        <div class="row mb-3">
                            <div class="col-md-6">
                                <p class="mb-1 text-muted small">Sede</p>
                                <h6>${orden.Nombre_Sede}</h6>
                            </div>
                            <div class="col-md-6">
                                <p class="mb-1 text-muted small">Vehículo</p>
                                <h6>${orden.Placa} - ${orden.Marca} ${orden.Modelo}</h6>
                            </div>
                        </div>

                        <div class="row mb-3">
                            <div class="col-md-6">
                                <p class="mb-1 text-muted small">Kilometraje Actual</p>
                                <h6>${orden.Kilometraje_Actual} km</h6>
                            </div>
                            <c:if test="${orden.Tipo_Orden eq 'Preventivo'}">
                                <div class="col-md-6">
                                    <p class="mb-1 text-muted small">Próximo Mantenimiento</p>
                                    <h6>${orden.Kilometraje_Proximo_Mantenimiento} km</h6>
                                </div>
                            </c:if>
                        </div>

                        <c:if test="${orden.Tipo_Orden eq 'Correctivo'}">
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <p class="mb-1 text-muted small">Técnico Asignado</p>
                                    <h6>
                                        <c:choose>
                                            <c:when test="${not empty orden.Nombre_Tecnico}">
                                                ${orden.Nombre_Tecnico}
                                            </c:when>
                                            <c:otherwise>
                                                <em>No asignado</em>
                                            </c:otherwise>
                                        </c:choose>
                                    </h6>
                                </div>
                            </div>
                        </c:if>

                        <hr>

                        <h5 class="fw-bold">Motivo / Descripción</h5>
                        <p class="text-muted">${orden.Motivo_Descripcion}</p>

                        <hr>

                        <h5 class="fw-bold">Costos</h5>
                        <div class="row">
                            <div class="col-md-6">
                                <div class="d-flex justify-content-between">
                                    <span>Repuestos:</span>
                                    <span class="fw-semibold">S/ 
                                        <fmt:formatNumber value="${orden.Costo_Repuestos}" type="number" minFractionDigits="2"/>
                                    </span>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="d-flex justify-content-between">
                                    <span>Mano de Obra:</span>
                                    <span class="fw-semibold">S/ 
                                        <fmt:formatNumber value="${orden.Costo_Mano_Obra}" type="number" minFractionDigits="2"/>
                                    </span>
                                </div>
                            </div>
                        </div>

                        <hr>

                        <div class="d-flex justify-content-end gap-2 mt-4">
                            <a href="${pageContext.request.contextPath}/taller/editar/${orden.ID_Orden}" 
                               class="btn btn-primary">
                                <i class="bi bi-pencil-square"></i> Editar Orden
                            </a>
                        </div>
                    </div>

                </div>
            </div>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" crossorigin="anonymous"></script>
    </body>
</html>
