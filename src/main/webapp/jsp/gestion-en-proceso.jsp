<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Órdenes en Proceso / Pausadas | Perú Road Logistics</title>

        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">

        <!-- Estilos globales -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
    </head>

    <body>

        <div class="main-container">

            <%-- @c-red SIDEBAR --%>
            <%@ include file="/jsp/include/sidebar.jspf" %>
                   
                   
            <!-- CONTENIDO PRINCIPAL -->
            <div class="main-content p-4">
                <h3 class="mb-4">Gestión de Órdenes en Proceso / Pausadas</h3>

                <c:if test="${empty ordenes}">
                    <div class="alert alert-info">No hay órdenes en proceso ni pausadas.</div>
                </c:if>

                <c:if test="${not empty ordenes}">
                    <table class="table table-hover align-middle shadow-sm rounded">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Vehículo</th>
                                <th>Tipo</th>
                                <th>Descripción</th>
                                <th>Técnico</th>
                                <th>Inicio Real</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="orden" items="${ordenes}">
                                <tr>
                                    <td>${orden.ID_Orden}</td>
                                    <td>${orden.Placa} - ${orden.Marca} ${orden.Modelo}</td>
                                    <td>${orden.Tipo_Orden}</td>
                                    <td>${orden.Motivo_Descripcion}</td>
                                    <td>${orden.Tecnico_Asignado}</td>
                                    <td>${orden.Fecha_Inicio_Real}</td>
                                    <td>
                                        <span class="badge ${orden.Estado == 'En Pausa' ? 'bg-warning text-dark' : 'bg-success'}">
                                            ${orden.Estado}
                                        </span>
                                    </td>
                                    <td>
                                        <div class="btn-group btn-group-sm" role="group">
                                            <!-- Ver Detalle -->
                                            <a href="${pageContext.request.contextPath}/taller/detalle/${orden.ID_Orden}"
                                               class="btn btn-outline-secondary" title="Ver detalle">
                                                <i class="bi bi-eye"></i>
                                            </a>

                                            <!-- Registrar Avance -->
                                            <a href="${pageContext.request.contextPath}/taller/registrar-avance/${orden.ID_Orden}"
                                               class="btn btn-outline-success" title="Registrar avance">
                                                <i class="bi bi-tools"></i>
                                            </a>

                                            <!-- Pausar / Reanudar -->
                                            <form action="${pageContext.request.contextPath}/taller/en-proceso" method="post" class="d-inline">
                                                <input type="hidden" name="idOrden" value="${orden.ID_Orden}">
                                                <c:choose>
                                                    <c:when test="${orden.Estado == 'En Proceso'}">
                                                        <input type="hidden" name="accion" value="pausar">
                                                        <button type="submit" class="btn btn-outline-warning" title="Pausar trabajo">
                                                            <i class="bi bi-pause-circle"></i>
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <input type="hidden" name="accion" value="reanudar">
                                                        <button type="submit" class="btn btn-outline-primary" title="Reanudar trabajo">
                                                            <i class="bi bi-play-circle"></i>
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:if>
            </div>
        </div>

        <!-- Scripts -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
