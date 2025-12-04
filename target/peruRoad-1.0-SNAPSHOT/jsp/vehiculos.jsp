<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Gestión de Vehículos | Perú Road Logistics</title>

        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">

        <!-- Estilos globales -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
        
        <style>
            .requiere-revision {
                background-color: #fff3cd !important;
            }
            .alerta-kilometraje {
                animation: pulse 2s infinite;
            }
            @keyframes pulse {
                0%, 100% { opacity: 1; }
                50% { opacity: 0.6; }
            }
        </style>
    </head>

    <body>

        <div class="main-container">

            <%-- SIDEBAR --%>
            <%@ include file="/jsp/include/sidebar.jspf" %>
                   
                   
            <!-- CONTENIDO PRINCIPAL -->
            <div class="main-content p-4">
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <h3>Gestión de Vehículos</h3>
                    <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#modalCrearVehiculo">
                        <i class="bi bi-plus-circle"></i> Nuevo Vehículo
                    </button>
                </div>

                <!-- Alerta de vehículos que requieren revisión -->
                <c:set var="vehiculosConRevision" value="0"/>
                <c:forEach var="vehiculo" items="${vehiculos}">
                    <c:if test="${vehiculo.Requiere_Revision == 1}">
                        <c:set var="vehiculosConRevision" value="${vehiculosConRevision + 1}"/>
                    </c:if>
                </c:forEach>
                
                <c:if test="${vehiculosConRevision > 0}">
                    <div class="alert alert-warning alert-dismissible fade show" role="alert">
                        <i class="bi bi-exclamation-triangle-fill"></i>
                        <strong>¡Atención!</strong> Hay ${vehiculosConRevision} vehículo(s) que han superado su kilometraje de mantenimiento programado.
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <c:if test="${empty vehiculos}">
                    <div class="alert alert-info">No hay vehículos registrados.</div>
                </c:if>

                <c:if test="${not empty vehiculos}">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle shadow-sm rounded">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Placa</th>
                                    <th>Marca/Modelo</th>
                                    <th>Año</th>
                                    <th>Kilometraje Actual</th>
                                    <th>Próx. Mantenimiento</th>
                                    <th>Fecha Próx. Mant.</th>
                                    <th>Estado</th>
                                    <th>Sede</th>
                                    <th>Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="vehiculo" items="${vehiculos}">
                                    <tr class="${vehiculo.Requiere_Revision == 1 ? 'requiere-revision' : ''}">
                                        <td>${vehiculo.ID_Vehiculo}</td>
                                        <td><strong>${vehiculo.Placa}</strong></td>
                                        <td>${vehiculo.Marca} ${vehiculo.Modelo}</td>
                                        <td>${vehiculo.Año}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${vehiculo.Requiere_Revision == 1}">
                                                    <span class="text-danger fw-bold alerta-kilometraje">
                                                        <i class="bi bi-exclamation-circle-fill"></i>
                                                        ${vehiculo.Kilometraje_Actual} km
                                                    </span>
                                                </c:when>
                                                <c:otherwise>
                                                    ${vehiculo.Kilometraje_Actual} km
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>${vehiculo.Kilometraje_Proximo_Mantenimiento} km</td>
                                        <td>${vehiculo.Fecha_Proxima_Mantenimiento}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${vehiculo.Estado == 'Operativo'}">
                                                    <span class="badge bg-success">${vehiculo.Estado}</span>
                                                </c:when>
                                                <c:when test="${vehiculo.Estado == 'En Mantenimiento'}">
                                                    <span class="badge bg-warning text-dark">${vehiculo.Estado}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger">${vehiculo.Estado}</span>
                                                </c:otherwise>
                                            </c:choose>
                                            <c:if test="${vehiculo.Requiere_Revision == 1}">
                                                <br><small class="text-danger"><i class="bi bi-tools"></i> Requiere revisión</small>
                                            </c:if>
                                        </td>
                                        <td>${vehiculo.Nombre_Sede}</td>
                                        <td>
                                            <div class="btn-group btn-group-sm" role="group">
                                                <!-- Editar -->
                                                <a href="${pageContext.request.contextPath}/vehiculos/editar?id=${vehiculo.ID_Vehiculo}"
                                                   class="btn btn-outline-primary" title="Editar">
                                                    <i class="bi bi-pencil"></i>
                                                </a>

                                                <!-- Eliminar -->
                                                <form action="${pageContext.request.contextPath}/vehiculos/eliminar" method="post" class="d-inline"
                                                      onsubmit="return confirm('¿Está seguro de eliminar este vehículo?');">
                                                    <input type="hidden" name="id" value="${vehiculo.ID_Vehiculo}">
                                                    <button type="submit" class="btn btn-outline-danger" title="Eliminar">
                                                        <i class="bi bi-trash"></i>
                                                    </button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Modal Crear Vehículo -->
        <div class="modal fade" id="modalCrearVehiculo" tabindex="-1" aria-labelledby="modalCrearVehiculoLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="modalCrearVehiculoLabel">Nuevo Vehículo</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <form action="${pageContext.request.contextPath}/vehiculos" method="post" id="formCrearVehiculo">
                        <input type="hidden" name="action" value="crear">
                        <div class="modal-body">
                            <div class="alert alert-info">
                                <i class="bi bi-info-circle"></i>
                                <strong>Nota:</strong> Si el kilometraje actual supera o iguala el próximo mantenimiento, 
                                el estado se cambiará automáticamente a "En Mantenimiento".
                            </div>
                            
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="placa" class="form-label">Placa *</label>
                                    <input type="text" class="form-control" id="placa" name="placa" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="marca" class="form-label">Marca *</label>
                                    <input type="text" class="form-control" id="marca" name="marca" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="modelo" class="form-label">Modelo *</label>
                                    <input type="text" class="form-control" id="modelo" name="modelo" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="anio" class="form-label">Año *</label>
                                    <input type="number" class="form-control" id="anio" name="anio" min="1990" max="2030" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="kilometrajeActual" class="form-label">Kilometraje Actual *</label>
                                    <input type="number" class="form-control" id="kilometrajeActual" name="kilometrajeActual" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="kilometrajeProximo" class="form-label">Km Próximo Mant. *</label>
                                    <input type="number" class="form-control" id="kilometrajeProximo" name="kilometrajeProximo" required>
                                </div>
                            </div>
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="fechaProxima" class="form-label">Fecha Próximo Mant. *</label>
                                    <input type="date" class="form-control" id="fechaProxima" name="fechaProxima" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="estado" class="form-label">Estado *</label>
                                    <select class="form-select" id="estado" name="estado" required>
                                        <option value="Operativo">Operativo</option>
                                        <option value="En Mantenimiento">En Mantenimiento</option>
                                        <option value="Fuera de Servicio">Fuera de Servicio</option>
                                    </select>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label for="idSede" class="form-label">Sede *</label>
                                <select class="form-select" id="idSede" name="idSede" required>
                                    <option value="">Seleccione una sede...</option>
                                    <c:forEach var="sede" items="${sedes}">
                                        <option value="${sede.ID_Sede}">${sede.Nombre_Sede}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            
                            <!-- Alerta de validación -->
                            <div id="alertaKilometraje" class="alert alert-warning d-none">
                                <i class="bi bi-exclamation-triangle-fill"></i>
                                El kilometraje actual supera el próximo mantenimiento. El estado se cambiará a "En Mantenimiento".
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                            <button type="submit" class="btn btn-primary">Guardar Vehículo</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Scripts -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Validación en tiempo real del kilometraje
            document.getElementById('kilometrajeActual').addEventListener('input', validarKilometraje);
            document.getElementById('kilometrajeProximo').addEventListener('input', validarKilometraje);
            
            function validarKilometraje() {
                const kmActual = parseInt(document.getElementById('kilometrajeActual').value) || 0;
                const kmProximo = parseInt(document.getElementById('kilometrajeProximo').value) || 0;
                const alerta = document.getElementById('alertaKilometraje');
                
                if (kmActual >= kmProximo && kmProximo > 0) {
                    alerta.classList.remove('d-none');
                } else {
                    alerta.classList.add('d-none');
                }
            }
        </script>
    </body>
</html>