<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <title>Registrar Avance - Orden #${idOrden}</title>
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
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h3>Registrar Avance - Orden #${idOrden}</h3>
                    <a href="${pageContext.request.contextPath}/taller/en-proceso" class="btn btn-secondary btn-sm">Volver</a>
                </div>

                <!-- Info de la Orden -->
                <div class="card mb-3">
                    <div class="card-body">
                        <strong>Vehículo:</strong> ${orden.Marca} ${orden.Modelo} (${orden.Placa}) <br>
                        <strong>Sede:</strong> ${orden.Nombre_Sede} <br>
                        <strong>Estado:</strong> ${orden.Estado} <br>
                        <strong>Horas trabajadas:</strong> ${orden.Horas_Trabajadas} h<br>
                        <strong>Costo Mano de Obra:</strong> S/. ${orden.Costo_Mano_Obra}<br>
                        <strong>Costo Repuestos:</strong> S/. ${orden.Costo_Repuestos}<br>
                        <strong>Total:</strong> <span class="text-success fw-bold">S/. ${orden.Costo_Total}</span>
                    </div>
                </div>

                <!-- Avances previos -->
                <c:if test="${not empty avances}">
                    <div class="card mb-4">
                        <div class="table-responsive">
                            <table class="table table-sm mb-0">
                                <thead>
                                    <tr>
                                        <th>Producto</th>
                                        <th>Almacén</th>
                                        <th>Cantidad</th>
                                        <th>Precio Unitario</th>
                                        <th>Total</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="a" items="${avances}">
                                        <tr>
                                            <td>${a.Producto}</td>
                                            <td>${a.Almacen}</td>
                                            <td>${a.Cantidad_Utilizada}</td>
                                            <td>S/. ${a.Precio_Unitario_Al_Usar}</td>
                                            <td>S/. ${a.Total}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>

                <!-- Formulario nuevo avance -->
                <div class="card p-4 shadow-sm">
                    <form action="${pageContext.request.contextPath}/taller/registrar-avance" method="post">
                        <input type="hidden" name="idOrden" value="${idOrden}">

                        <div class="row">
                            <div class="col-md-6 mb-3">
                                <label class="form-label">Repuesto</label>
                                <select name="idProducto" id="producto" class="form-select">
                                    <option value="">-- Sin repuesto --</option>
                                    <c:forEach var="p" items="${productos}">
                                        <option value="${p.ID_Producto}" data-precio="${p.Precio_Unitario}">
                                            ${p.Descripcion} — S/. ${p.Precio_Unitario}
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="form-text" id="precio">Precio unitario: -</div>
                            </div>
                            <div class="col-md-3 mb-3">
                                <label class="form-label">Cantidad</label>
                                <input type="number" name="cantidad" class="form-control" min="1" placeholder="Solo si usa repuesto">
                            </div>
                        </div>

                        <hr>

                        <div class="row">
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Horas adicionales</label>
                                <input type="number" step="0.5" name="horas" id="horas" class="form-control">
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Costo por hora (S/)</label>
                                <input type="number" step="0.1" name="costoHora" id="costoHora" class="form-control">
                            </div>
                            <div class="col-md-4 mb-3">
                                <label class="form-label">Total mano de obra</label>
                                <input type="text" id="totalManoObra" class="form-control" readonly>
                            </div>
                        </div>

                        <div class="d-flex justify-content-between mt-3">
                            <button type="submit" class="btn btn-primary">Registrar avance</button>
                            <c:if test="${orden.Estado ne 'Finalizada'}">
                                <a href="${pageContext.request.contextPath}/taller/finalizar/${idOrden}" class="btn btn-success">Finalizar trabajo</a>
                            </c:if>
                        </div>
                    </form>
                </div>
            </div>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Actualiza precio unitario al cambiar repuesto
            document.getElementById('producto').addEventListener('change', function () {
                const precio = this.selectedOptions[0].dataset.precio || '-';
                document.getElementById('precio').textContent = 'Precio unitario: S/. ' + precio;
            });

            // Calcula total mano de obra
            const horas = document.getElementById('horas');
            const costoHora = document.getElementById('costoHora');
            const total = document.getElementById('totalManoObra');
            function calc() {
                const h = parseFloat(horas.value) || 0;
                const c = parseFloat(costoHora.value) || 0;
                total.value = 'S/. ' + (h * c).toFixed(2);
            }
            horas.addEventListener('input', calc);
            costoHora.addEventListener('input', calc);
        </script>
    </body>
</html>
