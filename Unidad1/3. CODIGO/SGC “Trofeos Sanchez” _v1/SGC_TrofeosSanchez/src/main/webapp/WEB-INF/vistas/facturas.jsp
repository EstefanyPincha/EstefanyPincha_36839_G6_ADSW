<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Facturas"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card">
  <div class="card-h"><h2>Buscar facturas</h2><span class="badge">RF-FAC-03</span>
    <c:if test="${u.rol.puedeEditar}">
      <a class="btn btn-gold" style="margin-left:auto" href="${ctx}/app/facturas?nuevo=1"><i data-lucide="plus"></i> Registrar factura</a>
    </c:if>
  </div>
  <div class="card-desc">Los filtros de rango de fechas, proveedor y estado se combinan y el panel se actualiza al cambiarlos.</div>
  <form method="get" action="${ctx}/app/facturas" class="filtro-vivo" data-destino="resultados">
    <div class="form-row">
      <div class="fg"><label>Desde</label><input type="date" name="desde" value="${filtro.desdeIso}"></div>
      <div class="fg"><label>Hasta</label><input type="date" name="hasta" value="${filtro.hastaIso}"></div>
      <div class="fg"><label>Proveedor</label>
        <select name="proveedor"><option value="">Todos</option>
          <c:forEach var="p" items="${proveedores}">
            <option value="${p.id}" ${filtro.idProveedor eq p.id ? 'selected' : ''}><c:out value="${p.razonSocial}"/></option>
          </c:forEach>
        </select></div>
      <div class="fg"><label>Estado</label>
        <select name="estado"><option value="">Todos</option>
          <c:forEach var="e" items="${estados}">
            <option value="${e}" ${filtro.estado eq e ? 'selected' : ''}>${e}</option>
          </c:forEach>
        </select></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button class="btn btn-dark" type="submit"><i data-lucide="filter"></i> Filtrar</button></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/facturas">Limpiar</a></div>
    </div>
  </form>
</div>

<div id="resultados">
  <%-- RF-FAC-04: métricas calculadas recorriendo las facturas filtradas con un iterador --%>
  <div class="kpi-row">
    <div class="kpi g"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="file-text"></i></div></div>
      <div class="kpi-l">Número de facturas</div><div class="kpi-v">${resumen.cantidad}</div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="dollar-sign"></i></div></div>
      <div class="kpi-l">Suma del monto total</div><div class="kpi-v"><c:out value="${resumen.sumaTotalTexto}"/></div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="wallet"></i></div></div>
      <div class="kpi-l">Suma de saldos pendientes</div><div class="kpi-v"><c:out value="${resumen.sumaSaldoTexto}"/></div></div>
  </div>

  <div class="card">
    <div class="card-h"><h2>Listado de facturas</h2><span class="badge">${facturas.size()} registro(s)</span></div>
    <div class="table-wrap"><table>
      <thead><tr><th>N.° Factura</th><th>Proveedor</th><th>Fecha emisión</th><th>Vencimiento</th><th>Monto total</th><th>Saldo</th><th>Estado</th><th>Acciones</th></tr></thead>
      <tbody>
      <c:forEach var="f" items="${facturas.recorrido}">
        <tr><td><c:out value="${f.numero}"/></td><td><c:out value="${f.proveedor}"/></td>
          <td>${f.fechaEmisionTexto}</td><td>${f.fechaVencimientoTexto}</td>
          <td>${f.totalTexto}</td><td>${f.saldoTexto}</td>
          <td><span class="st ${f.estadoCss}"><c:out value="${f.estado}"/></span></td>
          <td>
            <c:if test="${u.rol.puedeEditar}">
              <a class="act" href="${ctx}/app/facturas?editar=${f.id}"><i data-lucide="pencil"></i>Editar</a>
              <c:if test="${f.saldo gt 0}"><a class="act" href="${ctx}/app/pagos?factura=${f.id}#registro"><i data-lucide="credit-card"></i>Pagar</a></c:if>
            </c:if>
          </td></tr>
      </c:forEach>
      <c:if test="${facturas.vacia}"><tr><td colspan="8" class="empty">No existen facturas para los filtros aplicados.</td></tr></c:if>
      </tbody>
    </table></div>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
