<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Panel principal"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="kpi-row">
  <div class="kpi g"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="file-text"></i></div></div>
    <div class="kpi-l">Facturas registradas</div><div class="kpi-v">${resumen.cantidad}</div></div>
  <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="dollar-sign"></i></div></div>
    <div class="kpi-l">Monto total facturado</div><div class="kpi-v"><c:out value="${resumen.sumaTotalTexto}"/></div></div>
  <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="wallet"></i></div></div>
    <div class="kpi-l">Saldo por pagar</div><div class="kpi-v"><c:out value="${resumen.sumaSaldoTexto}"/></div></div>
  <div class="kpi gr"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="users"></i></div></div>
    <div class="kpi-l">Proveedores activos</div><div class="kpi-v">${proveedoresActivos}</div></div>
  <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="package"></i></div></div>
    <div class="kpi-l">Productos activos</div><div class="kpi-v">${productosActivos}</div></div>
</div>

<div class="card">
  <div class="card-h"><h2>Últimas facturas</h2><span class="badge">RF-FAC-03</span></div>
  <div class="card-desc">Las 5 facturas más recientes (<b>${resumen.pendientes}</b> pendientes,
    <b>${resumen.parciales}</b> parciales y <b>${resumen.pagadas}</b> pagadas en total).</div>
  <div class="table-wrap"><table>
    <thead><tr><th>N.° Factura</th><th>Proveedor</th><th>Fecha</th><th>Monto</th><th>Saldo</th><th>Estado</th></tr></thead>
    <tbody>
    <c:forEach var="f" items="${ultimas.recorrido}">
      <tr><td><c:out value="${f.numero}"/></td><td><c:out value="${f.proveedor}"/></td>
        <td>${f.fechaEmisionTexto}</td><td>${f.totalTexto}</td><td>${f.saldoTexto}</td>
        <td><span class="st ${f.estadoCss}"><c:out value="${f.estado}"/></span></td></tr>
    </c:forEach>
    <c:if test="${ultimas.vacia}"><tr><td colspan="6" class="empty">No hay facturas registradas.</td></tr></c:if>
    </tbody>
  </table></div>
</div>

<div class="card">
  <div class="card-h"><h2>Módulos habilitados según su rol</h2><span class="badge">RF-SIS-06</span></div>
  <div class="card-desc">El sistema validó su rol (<b><c:out value="${u.rol.nombre}"/></b>) y habilitó solo los módulos permitidos.</div>
  <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:14px">
    <c:forEach var="m" items="${u.rol.modulosMenu}">
      <c:if test="${m ne 'INICIO'}">
        <a href="${ctx}${m.ruta}" style="border:1px solid var(--border);border-radius:12px;padding:18px;text-decoration:none;color:inherit">
          <div style="width:36px;height:36px;background:var(--primary-soft);color:var(--primary);border-radius:10px;margin-bottom:10px;display:flex;align-items:center;justify-content:center"><i data-lucide="${m.icono}" style="width:18px;height:18px"></i></div>
          <div style="font-weight:700;font-size:13px;margin-bottom:3px"><c:out value="${m.etiqueta}"/></div>
          <div style="font-size:11.5px;color:var(--text-soft)">${u.rol.puedeEditar ? 'Registro y consulta' : 'Consulta'}</div>
        </a>
      </c:if>
    </c:forEach>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
