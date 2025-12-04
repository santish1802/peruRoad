<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Editar Vehículo</title>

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
                    <h2 class="mb-1">Editar Vehículo</h2>
                    <p class="mb-0 text-light opacity-75">
                        Edita la información del vehículo
                    </p>
                </div>
                <i class="bi bi-truck fs-1 text-white opacity-75"></i>
            </div>

            <div class="card shadow-sm border-0 p-4">

                <div class="alert alert-info">
                    <i class="bi bi-info-circle"></i>
                    <strong>Nota:</strong> Si el kilometraje actual supera o iguala el próximo mantenimiento, 
                    el estado se cambiará automáticamente a "En Mantenimiento".
                </div>

                <form method="post" id="formEditarVehiculo"
                      action="${pageContext.request.contextPath}/vehiculos">

                    <!-- IMPORTANTE: para que el servlet reconozca que es edición -->
                    <input type="hidden" name="action" value="editar">

                    <input type="hidden" name="idVehiculo" 
                           value="${vehiculo['ID_Vehiculo']}">

                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="placa" class="form-label">Placa *</label>
                            <input type="text" class="form-control" id="placa" name="placa"
                                   value="${vehiculo['Placa']}" required>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="marca" class="form-label">Marca *</label>
                            <input type="text" class="form-control" id="marca" name="marca"
                                   value="${vehiculo['Marca']}" required>
                        </div>
                    </div>


                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="modelo" class="form-label">Modelo *</label>
                            <input type="text" class="form-control" id="modelo" name="modelo"
                                   value="${vehiculo['Modelo']}" required>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="anio" class="form-label">Año *</label>
                            <input type="number" class="form-control" id="anio" name="anio"
                                   min="1990" max="2030"
                                   value="${vehiculo['Año']}" required>
                        </div>
                    </div>


                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="kilometrajeActual" class="form-label">Kilometraje Actual *</label>
                            <input type="number" class="form-control" id="kilometrajeActual"
                                   name="kilometrajeActual" 
                                   value="${vehiculo['Kilometraje_Actual']}" required>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="kilometrajeProximo" class="form-label">Próximo Mantenimiento *</label>
                            <input type="number" class="form-control" id="kilometrajeProximo"
                                   name="kilometrajeProximo" 
                                   value="${vehiculo['Kilometraje_Proximo_Mantenimiento']}" required>
                        </div>
                    </div>


                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="fechaProxima" class="form-label">Fecha Próximo Mantenimiento *</label>

                            <input type="date" class="form-control" id="fechaProxima" name="fechaProxima"
                                   value="<fmt:formatDate value='${vehiculo["Fecha_Proxima_Mantenimiento"]}' pattern='yyyy-MM-dd' />"
                                   required>
                        </div>

                        <div class="col-md-6 mb-3">
                            <label for="estado" class="form-label">Estado *</label>

                            <select class="form-select" id="estado" name="estado" required>
                                <option value="Operativo" 
                                    ${vehiculo['Estado'] == 'Operativo' ? 'selected' : ''}>
                                    Operativo
                                </option>

                                <option value="En Mantenimiento" 
                                    ${vehiculo['Estado'] == 'En Mantenimiento' ? 'selected' : ''}>
                                    En Mantenimiento
                                </option>

                                <option value="Fuera de Servicio" 
                                    ${vehiculo['Estado'] == 'Fuera de Servicio' ? 'selected' : ''}>
                                    Fuera de Servicio
                                </option>
                            </select>
                        </div>
                    </div>


                    <div class="mb-3">
                        <label for="idSede" class="form-label">Sede *</label>

                        <select class="form-select" id="idSede" name="idSede" required>
                            <option value="">Seleccione una sede...</option>

                            <c:forEach var="s" items="${sedes}">
                                <option value="${s['ID_Sede']}"
                                    ${vehiculo['ID_Sede'] == s['ID_Sede'] ? 'selected' : ''}>
                                    ${s['Nombre_Sede']}
                                </option>
                            </c:forEach>
                        </select>
                    </div>


                    <div id="alertaKilometraje" class="alert alert-warning d-none">
                        <i class="bi bi-exclamation-triangle-fill"></i>
                        El kilometraje actual supera el próximo mantenimiento. 
                        El estado se cambiará a "En Mantenimiento".
                    </div>

                    <div class="mt-4 d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/vehiculos"
                           class="btn btn-outline-secondary">
                            <i class="bi bi-x-circle"></i> Cancelar
                        </a>

                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-save"></i> Guardar Cambios
                        </button>
                    </div>

                </form>
            </div>
        </div>
    </div>

</div>


<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        crossorigin="anonymous"></script>

<script>
    const kmActual = document.getElementById('kilometrajeActual');
    const kmProximo = document.getElementById('kilometrajeProximo');
    const estadoSelect = document.getElementById('estado');
    const alerta = document.getElementById('alertaKilometraje');

    function validarKilometraje() {
        const actual = parseInt(kmActual.value) || 0;
        const proximo = parseInt(kmProximo.value) || 0;

        if (actual >= proximo && proximo > 0) {
            alerta.classList.remove('d-none');
            estadoSelect.value = 'En Mantenimiento';
        } else {
            alerta.classList.add('d-none');
        }
    }

    kmActual.addEventListener('input', validarKilometraje);
    kmProximo.addEventListener('input', validarKilometraje);

    document.addEventListener('DOMContentLoaded', validarKilometraje);
</script>

</body>
</html>
