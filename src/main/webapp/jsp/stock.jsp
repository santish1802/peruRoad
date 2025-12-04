<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Stock | PeruRoad</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
</head>
<body>

<div class="main-container d-flex">

    <%-- @c-red SIDEBAR --%>
    <%@ include file="/jsp/include/sidebar.jspf" %>

    <!-- CONTENIDO PRINCIPAL -->
    <div class="main-content flex-fill p-4">
        <h3 class="mb-4">📦 Gestión de Stock de Almacenes</h3>

        <div class="table-responsive shadow-sm">
            <table class="table table-bordered table-striped align-middle">
                <thead class="table-secondary">
                    <tr>
                        <th>ID</th>
                        <th>Producto</th>
                        <th>Categoría</th>
                        <th>Almacén</th>
                        <th>Stock Actual</th>
                        <th>Ubicación</th>
                        <th>Última Actualización</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${stockList}">
                        <tr>
                            <td>${s.ID_Stock}</td>
                            <td>${s.Producto}</td>
                            <td>${s.Categoria}</td>
                            <td>${s.Almacen}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${s.Stock_Actual <= 5}">
                                        <span class="text-danger fw-bold">${s.Stock_Actual}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-success fw-semibold">${s.Stock_Actual}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${s.Ubicacion_Fisica}</td>
                            <td>${s.Fecha_Ultima_Actualizacion}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/stock/form?id=${s.ID_Stock}" class="btn btn-sm btn-outline-warning">
                                    Editar
                                </a>
                            </td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty stockList}">
                        <tr>
                            <td colspan="8" class="text-center text-muted py-3">No hay registros de stock disponibles.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
