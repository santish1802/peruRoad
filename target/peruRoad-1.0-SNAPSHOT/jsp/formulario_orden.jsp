<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>${tituloFormulario}</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet" crossorigin="anonymous">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/assets/css/global.css">
    </head>
    <body>

        <div class="main-container">

            <%-- @c-red SIDEBAR --%>
            <%@ include file="/jsp/include/sidebar.jspf" %>

            <!-- Contenido principal -->
            <div class="main-content">
                <div class="container-fluid">

                    <!-- Encabezado -->
                    <div class="welcome-header d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 class="mb-1">${tituloFormulario}</h2>
                            <p class="mb-0 text-light opacity-75">
                                <c:choose>
                                    <c:when test="${orden.esNuevo}">
                                        Crea una nueva orden de trabajo
                                    </c:when>
                                    <c:otherwise>
                                        Edita la información de la orden existente
                                    </c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                        <i class="bi bi-clipboard-data fs-1 text-white opacity-75"></i>
                    </div>

                    <!-- Tarjeta de formulario -->
                    <div class="card shadow-sm border-0 p-4">

                        <c:choose>
                            <c:when test="${orden.esNuevo}">
                                <div class="alert alert-info">
                                    <i class="bi bi-info-circle"></i> Modo: CREAR NUEVA ORDEN
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-warning">
                                    <strong>Modo: EDITAR ORDEN #${orden.ID_Orden}</strong><br>
                                    Estado actual: <span class="badge bg-secondary">${orden.Estado}</span>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <form method="post" id="formOrdenTrabajo"
                              action="<c:choose>
                                  <c:when test='${orden.esNuevo}'>
                                      ${pageContext.request.contextPath}/taller/crear
                                  </c:when>
                                  <c:otherwise>
                                      ${pageContext.request.contextPath}/taller/actualizar/${orden.ID_Orden}
                                  </c:otherwise>
                              </c:choose>">

                            <!-- Tipo de orden -->
                            <div class="mb-3">
                                <label class="form-label">Tipo de Orden *</label>
                                <select id="tipoOrden" name="tipoOrden" class="form-select" required>
                                    <option value="">-- Seleccione --</option>
                                    <option value="Preventivo" ${orden.Tipo_Orden eq 'Preventivo' ? 'selected' : ''}>Preventivo</option>
                                    <option value="Correctivo" ${orden.Tipo_Orden eq 'Correctivo' ? 'selected' : ''}>Correctivo</option>
                                </select>
                            </div>

                            <!-- Vehículo -->
                            <div class="mb-3">
                                <label class="form-label">Vehículo *</label>
                                <select id="idVehiculo" name="idVehiculo" class="form-select" required>
                                    <option value="">-- Seleccione un vehículo --</option>
                                    <c:forEach var="v" items="${vehiculos}">
                                        <option value="${v.ID_Vehiculo}"
                                                data-km-actual="${v.Kilometraje_Actual}"
                                                data-km-proximo="${v.Kilometraje_Proximo_Mantenimiento}"
                                                ${!orden.esNuevo && orden.ID_Vehiculo eq v.ID_Vehiculo ? 'selected' : ''}>
                                            ${v.Placa} - ${v.Marca} ${v.Modelo} (${v.Kilometraje_Actual} km)
                                        </option>
                                    </c:forEach>
                                </select>
                                <small id="vehiculoInfo" class="form-text text-muted">Seleccione un vehículo</small>
                            </div>

                            <!-- Sede -->
                            <div class="mb-3">
                                <label class="form-label">Sede del Taller *</label>
                                <select id="idSede" name="idSede" class="form-select" required>
                                    <option value="">-- Seleccione una sede --</option>
                                    <c:forEach var="s" items="${sedes}">
                                        <option value="${s.ID_Sede}" ${!orden.esNuevo && orden.ID_Sede eq s.ID_Sede ? 'selected' : ''}>
                                            ${s.Nombre_Sede} - ${s.Ciudad}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Descripción -->
                            <div class="mb-3">
                                <label for="motivoDescripcion" class="form-label">Descripción del Motivo *</label>
                                <textarea id="motivoDescripcion" name="motivoDescripcion" class="form-control" rows="4">${!orden.esNuevo ? orden.Motivo_Descripcion : ''}</textarea>
                            </div>

                            <!-- Campos Preventivo -->
                            <div id="camposPreventivo" style="display:none;">
                                <hr class="my-4">
                                <h5>Datos para mantenimiento preventivo</h5>

                                <div class="mb-3">
                                    <label class="form-label">Fecha Programada *</label>
                                    <input type="date" id="fechaProgramada" name="fechaProgramada" class="form-control"
                                           value="<fmt:formatDate value='${orden.Fecha_Programada}' pattern='yyyy-MM-dd' />">
                                </div>

                                <div class="mb-3">
                                    <label class="form-label">Kilometraje Próximo Mantenimiento</label>
                                    <input type="number" id="kilometrajeProximoMantenimiento" name="kilometrajeProximoMantenimiento"
                                           class="form-control" value="${!orden.esNuevo ? orden.Kilometraje_Proximo_Mantenimiento : ''}">
                                </div>
                            </div>

                            <!-- Técnico -->
                            <div class="mb-3">
                                <label class="form-label">Técnico Asignado (opcional)</label>
                                <select id="idTecnico" name="idTecnico" class="form-select">
                                    <option value="">-- Sin asignar --</option>
                                    <c:forEach var="t" items="${tecnicos}">
                                        <option value="${t.ID_Tecnico}" ${!orden.esNuevo && orden.ID_Tecnico_Asignado eq t.ID_Tecnico ? 'selected' : ''}>
                                            ${t.NombreCompleto} - ${t.Especialidad}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Botones -->
                            <div class="mt-4 d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/taller/lista" class="btn btn-outline-secondary">
                                    <i class="bi bi-x-circle"></i> Cancelar
                                </a>
                                <button type="submit" class="btn btn-primary">
                                    <i class="bi bi-save"></i> ${orden.esNuevo ? 'Crear Orden' : 'Actualizar Orden'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <!-- Scripts -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" crossorigin="anonymous"></script>
        <script>
            const tipoSelect = document.getElementById('tipoOrden');
            const camposPreventivo = document.getElementById('camposPreventivo');
            const fechaInput = document.getElementById('fechaProgramada');

            function actualizarCampos() {
                const tipo = tipoSelect.value;
                if (tipo === 'Preventivo') {
                    camposPreventivo.style.display = 'block';
                    fechaInput.required = true;
                } else {
                    camposPreventivo.style.display = 'none';
                    fechaInput.required = false;
                }
            }

            document.addEventListener('DOMContentLoaded', () => {
                actualizarCampos();
                tipoSelect.addEventListener('change', actualizarCampos);
            });
        </script>
    </body>
</html>
