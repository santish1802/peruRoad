<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Stock - ${mode == 'editar' ? 'Editar' : 'Crear'}</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet" crossorigin="anonymous">
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/global.css">
</head>

<body>
<div class="main-container">

    <%@ include file="/jsp/include/sidebar.jspf" %>

    <div class="main-content">
        <div class="container-fluid">

            <div class="welcome-header d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h2 class="mb-1">${mode == 'editar' ? 'Editar Stock' : 'Nuevo Stock'}</h2>
                    <p class="mb-0 text-light opacity-75">
                        ${mode == 'editar' ? 'Edita la información del stock y producto' : 'Registra un nuevo stock en almacén'}
                    </p>
                </div>
                <i class="bi bi-boxes fs-1 text-white opacity-75"></i>
            </div>

            <div class="card shadow-sm border-0 p-4">

                <c:if test="${mode == 'editar'}">
                    <div class="alert alert-info">
                        <i class="bi bi-info-circle"></i>
                        <strong>Nota:</strong> Al editar un stock, también puedes modificar la información del producto asociado.
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/stock/form">
                    <input type="hidden" name="mode" value="${mode}" />
                    <c:if test="${mode == 'editar'}">
                        <input type="hidden" name="id_stock" value="${stock.ID_Stock}" />
                    </c:if>

                    <!-- Sección de Stock -->
                    <div class="mb-4">
                        <h5 class="border-bottom pb-2 mb-3">
                            <i class="bi bi-box-seam"></i> Información de Stock
                        </h5>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Producto *</label>
                                <c:choose>
                                    <c:when test="${mode == 'editar'}">
                                        <input type="text" class="form-control" 
                                               value="${stock.Descripcion}" disabled>
                                        <input type="hidden" name="id_producto" value="${stock.ID_Producto}">
                                        <small class="text-muted">El producto no puede cambiarse en modo edición</small>
                                    </c:when>
                                    <c:otherwise>
                                        <select id="id_producto" name="id_producto" class="form-select" required>
                                            <option value="">-- Seleccione un producto --</option>
                                            <c:forEach var="p" items="${productos}">
                                                <option value="${p.ID_Producto}">
                                                    ${p.Descripcion}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="col-md-6 mb-3">
                                <label for="id_almacen" class="form-label">Almacén *</label>
                                <select id="id_almacen" name="id_almacen" class="form-select" required>
                                    <option value="">-- Seleccione un almacén --</option>
                                    <c:forEach var="a" items="${almacenes}">
                                        <option value="${a.ID_Almacen}"
                                            ${mode=='editar' && (a.ID_Almacen == stock.ID_Almacen) ? 'selected' : ''}>
                                            ${a.NombreSede} - ${a.NombreAlmacen}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label for="stock_actual" class="form-label">Stock Actual *</label>
                                <input type="number" id="stock_actual" name="stock_actual" 
                                       class="form-control" min="0"
                                       value="${mode=='editar' ? stock.Stock_Actual : 0}" required>
                            </div>

                            <div class="col-md-6 mb-3">
                                <label for="ubicacion_fisica" class="form-label">Ubicación Física</label>
                                <input type="text" id="ubicacion_fisica" name="ubicacion_fisica"
                                       class="form-control"
                                       value="${mode=='editar' ? stock.Ubicacion_Fisica : ''}"
                                       placeholder="Ej: A-1-1">
                                <small class="text-muted">Código de ubicación en el almacén</small>
                            </div>
                        </div>
                    </div>

                    <!-- Sección de Producto (solo en modo editar) -->
                    <c:if test="${mode == 'editar'}">
                        <div class="mb-4">
                            <h5 class="border-bottom pb-2 mb-3">
                                <i class="bi bi-tag"></i> Información del Producto
                            </h5>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="codigo_producto" class="form-label">Código de Producto *</label>
                                    <input type="text" id="codigo_producto" name="codigo_producto"
                                           class="form-control"
                                           value="${stock.Codigo_Producto}"
                                           placeholder="Ej: FIL-ACE-001" required>
                                </div>

                                <div class="col-md-6 mb-3">
                                    <label for="categoria" class="form-label">Categoría</label>
                                    <input type="text" id="categoria" name="categoria"
                                           class="form-control"
                                           value="${stock.Categoria}"
                                           placeholder="Ej: Filtros, Lubricantes, Neumáticos">
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="descripcion_producto" class="form-label">Descripción del Producto *</label>
                                <input type="text" id="descripcion_producto" name="descripcion_producto"
                                       class="form-control"
                                       value="${stock.Descripcion}"
                                       placeholder="Ej: Filtro de Aceite para Volvo FH16" required>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="precio_unitario" class="form-label">Precio Unitario *</label>
                                    <div class="input-group">
                                        <span class="input-group-text">S/</span>
                                        <input type="number" id="precio_unitario" name="precio_unitario" 
                                               class="form-control" step="0.01" min="0"
                                               value="${stock.Precio_Unitario}" required>
                                    </div>
                                </div>

                                <div class="col-md-6 mb-3">
                                    <label for="stock_minimo_global" class="form-label">Stock Mínimo Global *</label>
                                    <input type="number" id="stock_minimo_global" name="stock_minimo_global"
                                           class="form-control" min="0"
                                           value="${stock.Stock_Minimo_Global}" required>
                                    <small class="text-muted">Cantidad mínima requerida en todos los almacenes</small>
                                </div>
                            </div>
                        </div>
                    </c:if>

                    <div class="mt-4 d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/stock"
                           class="btn btn-outline-secondary">
                            <i class="bi bi-x-circle"></i> Cancelar
                        </a>

                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-save"></i> ${mode == 'editar' ? 'Guardar Cambios' : 'Crear Stock'}
                        </button>
                    </div>

                </form>
            </div>
        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        crossorigin="anonymous"></script>

</body>
</html>