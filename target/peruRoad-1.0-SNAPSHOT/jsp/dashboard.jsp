<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<fmt:setLocale value="es_ES" scope="session"/>
<!DOCTYPE html>
<html lang="es">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Dashboard | Perú Road Logistics</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet"
              crossorigin="anonymous">

        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/global.css">
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

        <style>
            :root {
                --rk-dark: #352163;
                --rk-light: #F0F2F5;
                --rk-white: #ffffff;
                --rk-accent-red: #ff4757;
                --rk-accent-orange: #ffa502;
                --rk-accent-green: #4cd137;
                --rk-purple: #667eea;
                --rk-gray-light: #e9ecef;
            }

            canvas#mantenimientosChart {
                max-height: 300px;
            }
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }
            body {
                background-color: var(--rk-light);
                font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
                overflow: hidden;
            }
            .main-container {
                background-color: var(--rk-white);
                width: 100vw;
                height: 100vh;
                display: flex;
                overflow: hidden;
            }

            .main-content {
                flex-grow: 1;
                padding: 30px;
                display: flex;
                gap: 30px;
                overflow-y: auto;
            }

            .left-panel {
                flex: 2;
            }
            .right-panel {
                flex: 1;
                min-width: 300px;
            }
            .kpi-card, .data-card {
                border: none;
                border-radius: 1rem;
                box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
                background-color: var(--rk-white);
            }
            .welcome-header {
                background: linear-gradient(135deg, #ff8c00, #ff4757);
                border-radius: 1rem;
                color: var(--rk-white);
                padding: 20px 30px;
                margin-bottom: 30px;
            }
            .welcome-header h2 {
                font-weight: 700;
            }
            .function-btn {
                border-radius: 10px;
                padding: 15px;
                text-align: left;
                border: none;
                color: var(--rk-dark);
                background-color: var(--rk-light);
                box-shadow: none;
                transition: all 0.2s;
                cursor: pointer;
            }
            .function-btn:hover {
                background-color: #e3e7ec;
                transform: translateY(-2px);
            }
            .icon-accent-red {
                color: var(--rk-accent-red);
            }
            .icon-accent-orange {
                color: var(--rk-accent-orange);
            }
            .icon-accent-green {
                color: var(--rk-accent-green);
            }
            .calendar-day {
                text-align: center;
                padding: 10px 5px;
                border-radius: 8px;
                cursor: pointer;
                transition: all 0.3s;
                text-decoration: none;
                color: #6c757d;
                display: inline-block;
                min-width: 50px;
            }
            .calendar-day:hover {
                background-color: var(--rk-gray-light);
            }
            .calendar-day.selected {
                background: var(--rk-purple);
                color: var(--rk-white);
                font-weight: 600;
            }
            .calendar-day.active {
                background-color: var(--rk-gray-light);
                color: var(--rk-dark);
                font-weight: bold;
            }
            .calendar-day small {
                display: block;
                font-size: 0.75rem;
            }
            .progress-circle {
                position: relative;
                width: 80px;
                height: 80px;
            }
            .badge-estado {
                padding: 4px 10px;
                border-radius: 6px;
                font-size: 0.75rem;
                font-weight: 600;
            }
            .badge-pendiente {
                background-color: #fff3cd;
                color: #856404;
            }
            .badge-programada {
                background-color: #e3f2fd;
                color: #1976d2;
            }
            .badge-asignada {
                background-color: #cfe2ff;
                color: #084299;
            }
            .badge-proceso {
                background-color: #fff3e0;
                color: #f57c00;
            }
            .badge-completada {
                background-color: #e8f5e9;
                color: #388e3c;
            }
            .maintenance-item {
                padding: 12px;
                border-radius: 8px;
                margin-bottom: 8px;
                background-color: var(--rk-light);
                transition: all 0.2s;
            }
            .maintenance-item:hover {
                background-color: #e0e4e8;
            }
            .empty-state {
                text-align: center;
                padding: 30px 20px;
                color: #6c757d;
            }
            .empty-state i {
                font-size: 3rem;
                opacity: 0.3;
                margin-bottom: 10px;
            }
            .main-content {
                margin-left: 80px;
                padding: 2rem;
                background-color: var(--rk-light);
            }

            .main-content::-webkit-scrollbar {
                width: 8px;
            }
            .main-content::-webkit-scrollbar-track {
                background: #f1f1f1;
            }
            .main-content::-webkit-scrollbar-thumb {
                background: var(--rk-dark);
                border-radius: 10px;
            }
            .maintenance-list {
                max-height: 300px;
                overflow-y: auto;
            }
            .maintenance-list::-webkit-scrollbar {
                width: 6px;
            }
            .maintenance-list::-webkit-scrollbar-thumb {
                background: #ccc;
                border-radius: 3px;
            }
        </style>
    </head>

    <body>

        <div class="main-container">

        <%-- @c-red SIDEBAR --%>
        <%@ include file="/jsp/include/sidebar.jspf" %>


            <div class="main-content">

                <div class="left-panel">

                    <div class="welcome-header d-flex justify-content-between align-items-center">
                        <div>
                            <h2 class="mb-1">¡Bienvenido, Supervisor!</h2>
                            <p class="mb-0">Dashboard de Flota y Taller</p>
                        </div>
                        <i class="bi bi-truck fs-1 text-white opacity-75"></i>
                    </div>

                    <div class="mb-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="d-flex align-items-center fw-bold">
                                <span class="text-capitalize">
                                    <fmt:formatDate value="${fechaSeleccionada}" pattern="MMMM, yyyy" />
                                </span>
                                <i class="bi bi-chevron-right ms-2"></i>
                            </div>
                            <div class="text-muted">
                                <i class="bi bi-calendar me-1"></i>Agenda
                            </div>
                        </div>

                        <div class="d-flex justify-content-between text-muted small">
                            <c:forEach var="d" items="${semana}">
                                <c:set var="clases" value="calendar-day" />
                                <c:if test="${d.esHoy}">
                                    <c:set var="clases" value="${clases} active" />
                                </c:if>
                                <c:if test="${d.esSeleccionado && !d.esHoy}">
                                    <c:set var="clases" value="${clases} selected" />
                                </c:if>

                                <a href="${pageContext.request.contextPath}/dashboard?fecha=${d.fecha}"
                                   class="${clases}">
                                    <small>${d.nombre}</small>
                                    <div>${d.numero}</div>
                                </a>
                            </c:forEach>
                        </div>
                    </div>

                    <h5 class="fw-bold mb-3">Reporte de Flota</h5>
                    <div class="row g-3 mb-5">

                        <div class="col-3">
                            <div class="kpi-card text-center p-3">
                                <div class="bg-primary-subtle text-primary d-inline-block p-2 rounded-3 mb-2">
                                    <i class="bi bi-truck-front fs-4"></i>
                                </div>
                                <p class="small text-muted mb-1">Vehículos Flota</p>
                                <h5 class="fw-bold mb-0">${totalVehiculos}</h5>
                            </div>
                        </div>

                        <div class="col-3">
                            <div class="kpi-card text-center p-3">
                                <div class="bg-info-subtle text-info d-inline-block p-2 rounded-3 mb-2">
                                    <i class="bi bi-clipboard-check fs-4"></i>
                                </div>
                                <p class="small text-muted mb-1">Órdenes Abiertas</p>
                                <h5 class="fw-bold mb-0">${ordenesAbiertas}</h5>
                            </div>
                        </div>

                        <div class="col-3">
                            <div class="kpi-card text-center p-3">
                                <div class="bg-warning-subtle text-warning d-inline-block p-2 rounded-3 mb-2">
                                    <i class="bi bi-wrench-adjustable fs-4"></i>
                                </div>
                                <p class="small text-muted mb-1">En Taller</p>
                                <h5 class="fw-bold mb-0">${vehiculosEnTaller}</h5>
                            </div>
                        </div>

                        <div class="col-3">
                            <div class="kpi-card text-center p-3">
                                <div class="bg-success-subtle text-success d-inline-block p-2 rounded-3 mb-2">
                                    <i class="bi bi-people fs-4"></i>
                                </div>
                                <p class="small text-muted mb-1">Técnicos Activos</p>
                                <h5 class="fw-bold mb-0">${tecnicosActivos}</h5>
                            </div>
                        </div>

                    </div>

                    <h5 class="fw-bold mb-3">Stock y Órdenes de Trabajo</h5>
                    <div class="row g-3">

                        <div class="col-6">
                            <div class="data-card p-4 d-flex align-items-center">
                                <div class="progress-circle me-3">
                                    <canvas id="criticalStock" width="80" height="80"></canvas>
                                </div>

                                <div>
                                    <p class="small text-muted mb-1">Stock bajo mínimo</p>
                                    <h6 class="fw-bold mb-0">
                                        <span>${productosCriticos}</span> Productos Críticos
                                    </h6>
                                </div>
                            </div>
                        </div>

                        <div class="col-6">
                            <div class="data-card p-4 text-white" style="background-color: var(--rk-dark);">
                                <div class="d-flex align-items-center">
                                    <div class="progress-circle me-3">
                                        <canvas id="preventivoChart" width="80" height="80"></canvas>
                                    </div>

                                    <div>
                                        <p class="small text-white-50 mb-1">Mantenimiento Preventivo</p>
                                        <h6 class="fw-bold mb-0">
                                            <span>${preventivoCount}</span> Órdenes Programadas
                                        </h6>
                                    </div>
                                </div>
                            </div>
                        </div>

                    </div>

                </div>

                <div class="right-panel">

                    <div class="d-flex justify-content-end align-items-center mb-4">
                        <i class="bi bi-gear-fill me-3 fs-5 text-muted" title="Configuración"></i>
                        <div class="d-flex align-items-center" title="Usuario: admin">
                            <span class="me-2 fw-semibold small">Administrador</span>
                            <img src="data:image/svg+xml;charset=UTF-8,%3Csvg%20width%3D%2240%22%20height%3D%2240%22%20viewBox%3D%220%200%2040%2040%22%20xmlns%3D%22http%3A%2F%2Fwww.w3.org%2F2000%2Fsvg%22%3E%3Ccircle%20cx%3D%2220%22%20cy%3D%2220%22%20r%3D%2220%22%20fill%3D%22%232c3e50%22%2F%3E%3Ccircle%20cx%3D%2220%22%20cy%3D%2216%22%20r%3D%226%22%20fill%3D%22%23ecf0f1%22%2F%3E%3Cpath%20d%3D%22M%207%2032%20C%207%2024%2C%2015%2022%2C%2020%2022%20S%2033%2024%2C%2033%2032%20L%207%2032%20Z%22%20fill%3D%22%23ecf0f1%22%2F%3E%3C%2Fsvg%3E" 
                                 alt="Perfil" class="rounded-circle" style="width: 40px; height: 40px;">
                        </div>
                    </div>

                    <h5 class="fw-bold mb-3">Acciones Rápidas</h5>
                    <div class="row g-3 mb-4">

                        <div class="col-6">
                            <a href="./taller/nuevo" class="btn function-btn w-100">
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-calendar-plus icon-accent-red fs-5 me-2"></i>
                                    <span class="fw-bold">Programar Mant.</span>
                                </div>
                            </a>
                        </div>

                        <div class="col-6">
                            <a href="${pageContext.request.contextPath}/taller/lista" class="btn function-btn w-100">
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-list-columns icon-accent-orange fs-5 me-2"></i>
                                    <span class="fw-bold">Órdenes Trabajo</span>
                                </div>
                            </a>
                        </div>

                        <div class="col-6">
                            <a href="${pageContext.request.contextPath}/stock" class="btn function-btn w-100">
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-archive icon-accent-green fs-5 me-2"></i>
                                    <span class="fw-bold">Revisar Stock</span>
                                </div>
                            </a>
                        </div>

                        <div class="col-6">
                            <a href="${pageContext.request.contextPath}/taller/en-proceso" class="btn function-btn w-100">
                                <div class="d-flex align-items-center">
                                    <i class="bi bi-gear-wide-connected text-muted fs-5 me-2"></i>
                                    <span class="fw-bold">En Proceso</span>
                                </div>
                            </a>

                        </div>
                    </div>

                    <h5 class="fw-bold mb-3">
                        <i class="bi bi-calendar-check me-2"></i>
                        Órdenes del día
                    </h5>
                    <div class="data-card p-3 mb-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <p class="small text-muted mb-0">
                                <fmt:formatDate value="${fechaSeleccionada}" pattern="dd/MM/yyyy" />
                            </p>
                            <span class="badge bg-primary">${fn:length(ordenesDelDia)} órdenes</span>
                        </div>

                        <c:if test="${not empty ordenesDelDia}">
                            <div class="maintenance-list">
                                <c:forEach var="orden" items="${ordenesDelDia}">
                                    <c:set var="estadoLower" value="${fn:toLowerCase(orden.estado)}" />
                                    <c:set var="badgeClass" value="${fn:replace(estadoLower, ' ', '')}" />

                                    <div class="maintenance-item">
                                        <div class="d-flex justify-content-between align-items-start mb-2">
                                            <div class="d-flex align-items-center">
                                                <i class="bi bi-truck me-2 text-primary"></i>
                                                <strong>${orden.placa}</strong>
                                                <small class="text-muted ms-2">${orden.marca} ${orden.modelo}</small>
                                            </div>
                                            <span class="badge-estado badge-${badgeClass}">
                                                ${orden.estado}
                                            </span>
                                        </div>
                                        <div class="small text-muted mb-1">
                                            <i class="bi bi-wrench me-1"></i>
                                            <span>${orden.tipo}</span>
                                        </div>
                                        <c:if test="${orden.descripcion}">
                                            <div class="small text-muted mb-1">
                                                <i class="bi bi-card-text me-1"></i>
                                                <span>${fn:length(orden.descripcion) > 40 ? fn:substring(orden.descripcion, 0, 40).concat('...') : orden.descripcion}</span>
                                            </div>
                                        </c:if>
                                        <div class="small text-muted">
                                            <i class="bi bi-person me-1"></i>
                                            <span>${orden.tecnico}</span>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:if>

                        <c:if test="${empty ordenesDelDia}">
                            <div class="empty-state">
                                <i class="bi bi-calendar-x d-block"></i>
                                <p class="small mb-0">No hay órdenes programadas para este día</p>
                            </div>
                        </c:if>
                    </div>

                    <h5 class="fw-bold mb-3">Órdenes por Sede</h5>
                    <div class="data-card p-4">
                        <p class="small text-muted mb-1">PROGRAMADAS VS COMPLETADAS</p>
                        <canvas id="mantenimientosChart" height="200"></canvas>
                    </div>

                </div>
            </div>
        </div>
    </div>

    <script>
        // Inyección de variables del servidor a JavaScript (CORREGIDO CON GSON)
        const sedes = ${sedesJson};
        const completados = ${completadosJson};
        const asignados = ${asignadosJson};
        const programados = ${programadosJson};
        const enProceso = ${enProcesoJson};
        const productosCriticos = ${productosCriticos};
        const porcentajePreventivo = ${porcentajePreventivo};

        // Gráfico principal
        const ctx = document.getElementById('mantenimientosChart').getContext('2d');
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: sedes,
                datasets: [
                    {
                        label: 'Completadas',
                        data: completados,
                        backgroundColor: '#4cd137',
                        borderRadius: 6,
                        barThickness: 15
                    },
                    {
                        label: 'Asignadas',
                        data: asignados,
                        backgroundColor: '#9b59b6',
                        borderRadius: 6,
                        barThickness: 15
                    },
                    {
                        label: 'Programadas',
                        data: programados,
                        backgroundColor: '#007bff',
                        borderRadius: 6,
                        barThickness: 15
                    },
                    {
                        label: 'En Proceso',
                        data: enProceso,
                        backgroundColor: '#ffa502',
                        borderRadius: 6,
                        barThickness: 15
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: {
                            usePointStyle: true,
                            padding: 15,
                            font: {size: 11}
                        }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {stepSize: 1, font: {size: 10}},
                        grid: {color: 'rgba(0,0,0,0.05)'}
                    },
                    x: {
                        grid: {display: false},
                        ticks: {font: {size: 10}}
                    }
                }
            }
        });

        // Stock crítico
        const criticalCtx = document.getElementById('criticalStock').getContext('2d');
        new Chart(criticalCtx, {
            type: 'doughnut',
            data: {
                datasets: [{
                        data: [productosCriticos, Math.max(10 - productosCriticos, 0)],
                        backgroundColor: ['#ff4757', '#f0f0f0'],
                        borderWidth: 0
                    }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                cutout: '70%',
                plugins: {
                    legend: {display: false},
                    tooltip: {enabled: false}
                }
            },
            plugins: [{
                    afterDraw: function (chart) {
                        const ctx = chart.ctx;
                        const width = chart.width;
                        const height = chart.height;
                        ctx.restore();
                        ctx.font = 'bold 16px sans-serif';
                        ctx.fillStyle = '#ff4757';
                        ctx.textBaseline = 'middle';
                        const text = productosCriticos;
                        const textX = Math.round((width - ctx.measureText(text).width) / 2);
                        const textY = height / 2;
                        ctx.fillText(text, textX, textY);
                        ctx.save();
                    }
                }]
        });

        // Preventivo
        const preventivoCtx = document.getElementById('preventivoChart').getContext('2d');
        new Chart(preventivoCtx, {
            type: 'doughnut',
            data: {
                datasets: [{
                        data: [porcentajePreventivo, 100 - porcentajePreventivo],
                        backgroundColor: ['#ffffff', 'rgba(255,255,255,0.2)'],
                        borderWidth: 0
                    }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                cutout: '70%',
                plugins: {
                    legend: {display: false},
                    tooltip: {enabled: false}
                }
            },
            plugins: [{
                    afterDraw: function (chart) {
                        const ctx = chart.ctx;
                        const width = chart.width;
                        const height = chart.height;
                        ctx.restore();
                        ctx.font = 'bold 16px sans-serif';
                        ctx.fillStyle = '#ffffff';
                        ctx.textBaseline = 'middle';
                        const text = porcentajePreventivo + '%';
                        const textX = Math.round((width - ctx.measureText(text).width) / 2);
                        const textY = height / 2;
                        ctx.fillText(text, textX, textY);
                        ctx.save();
                    }
                }]
        });
    </script>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" 
            crossorigin="anonymous">
    </script>

</body>
</html>