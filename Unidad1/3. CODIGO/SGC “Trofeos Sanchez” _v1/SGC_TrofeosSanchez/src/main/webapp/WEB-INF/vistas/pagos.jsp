<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Pagos"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card">
  <div class="card-h"><h2>Buscar pagos</h2><span class="badge">RF-PAG-02</span></div>
  <div class="card-desc">Filtro por rango de fechas, proveedor y estado. El estado corresponde a la factura asociada.</div>
  <form method="get" action="${ctx}/app/pagos" class="filtro-vivo" data-destino="resultados">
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
      <div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/pagos">Limpiar</a></div>
    </div>
  </form>
</div>

<div id="resultados">
  <%-- RF-PAG-03: panel de control de pagos --%>
  <div class="kpi-row">
    <div class="kpi g"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="check-circle"></i></div></div>
      <div class="kpi-l">Total pagado (${resumen.numPagos} pago/s)</div><div class="kpi-v"><c:out value="${resumen.totalPagadoTexto}"/></div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="wallet"></i></div></div>
      <div class="kpi-l">Total pendiente</div><div class="kpi-v"><c:out value="${resumen.totalPendienteTexto}"/></div></div>
    <div class="kpi gr"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="triangle-alert"></i></div></div>
      <div class="kpi-l">Pagos vencidos</div><div class="kpi-v">${resumen.facturasVencidas}</div>
      <div class="kpi-d">Saldo vencido <c:out value="${resumen.saldoVencidoTexto}"/></div></div>
  </div>

  <div class="card">
    <div class="card-h"><h2>Listado de pagos</h2><span class="badge">${pagos.size()} registro(s)</span></div>
    <div class="table-wrap"><table>
      <thead><tr><th>Factura</th><th>Proveedor</th><th>Fecha pago</th><th>Monto pagado</th><th>Forma</th><th>Saldo</th><th>Estado factura</th><th>Evidencia</th></tr></thead>
      <tbody>
      <c:forEach var="p" items="${pagos}">
        <tr><td><c:out value="${p.numeroFactura}"/></td><td><c:out value="${p.proveedor}"/></td>
          <td>${p.fechaPagoTexto}</td><td>${p.montoTexto}</td><td><c:out value="${p.formaPagoTexto}"/></td>
          <td>${p.saldoTexto}</td>
          <td><span class="st ${p.estadoCss}"><c:out value="${p.estadoFactura}"/></span></td>
          <td><c:if test="${not empty p.evidenciaRuta}"><a class="act" target="_blank" href="${ctx}/app/pagos?evidencia=${p.idPago}"><i data-lucide="paperclip"></i>Ver</a></c:if></td></tr>
      </c:forEach>
      <c:if test="${empty pagos}"><tr><td colspan="8" class="empty">No existen pagos para los filtros aplicados.</td></tr></c:if>
      </tbody>
    </table></div>
  </div>
</div>

<c:if test="${u.rol.puedeEditar}">
<div class="card" id="registro">
  <div class="card-h"><h2>Registrar pago</h2><span class="badge">RF-PAG-01</span></div>
  <div class="card-desc">El monto no puede superar el saldo pendiente de la factura y la fecha no puede ser futura.</div>
  <form method="post" action="${ctx}/app/pagos" enctype="multipart/form-data" autocomplete="off" id="form-pago">
    <div class="form-row">
      <div class="fg" style="flex:2"><label>Factura *</label>
        <select name="factura" required id="pago-factura"><option value="">Seleccione...</option>
          <c:forEach var="f" items="${facturasPorPagar.recorrido}">
            <option value="${f.id}" data-saldo="${f.saldo}" ${form.idFactura eq f.id ? 'selected' : ''}><c:out value="${f.numero} · ${f.proveedor} · saldo ${f.saldoTexto}"/></option>
          </c:forEach>
        </select></div>
      <div class="fg"><label>Monto a pagar *</label>
        <input name="monto" id="pago-monto" type="number" min="0.01" step="0.01" required value="<c:out value='${montoIngresado}'/>">
        <div class="hint" id="pago-saldo"><i data-lucide="info"></i>Menor o igual al saldo</div></div>
      <div class="fg"><label>Fecha de pago *</label>
        <input type="date" name="fechaPago" required max="${hoyIso}" value="${form.fechaPagoIso}"></div>
    </div>
    <div class="form-row">
      <div class="fg"><label>Forma de pago *</label>
        <select name="formaPago" id="pago-forma" required><option value="">Seleccione...</option>
          <c:forEach var="fp" items="${formasPago}">
            <option value="${fp}" ${form.formaPago eq fp ? 'selected' : ''}>${fp}</option>
          </c:forEach>
        </select></div>
      <div class="fg campo-forma" data-forma="Transferencia"><label>N.° de transferencia</label>
        <input name="numTransferencia" maxlength="30" value="<c:out value='${form.numTransferencia}'/>">
        <div class="hint"><i data-lucide="info"></i>Opcional</div></div>
      <div class="fg campo-forma" data-forma="Cheque"><label>N.° de documento</label>
        <input name="numDocumento" maxlength="30" value="<c:out value='${form.numDocumento}'/>">
        <div class="hint"><i data-lucide="info"></i>Opcional</div></div>
      <div class="fg campo-forma" data-forma="Cheque"><label>N.° de cheque</label>
        <input name="numCheque" maxlength="30" value="<c:out value='${form.numCheque}'/>">
        <div class="hint"><i data-lucide="info"></i>Opcional</div></div>
      <div class="fg"><label>Comprobante / imagen del cheque</label>
        <input type="file" name="evidencia" accept=".pdf,.png,.jpg,.jpeg,application/pdf,image/png,image/jpeg">
        <div class="hint"><i data-lucide="info"></i>Opcional (PDF, PNG o JPG, máx. 5 MB)</div></div>
    </div>
    <div class="btn-row">
      <button type="submit" class="btn btn-gold"><i data-lucide="save"></i> Registrar pago</button>
    </div>
  </form>
</div>
<script>document.addEventListener('DOMContentLoaded', () => iniciarFormularioPago());</script>
</c:if>

<%@ include file="plantilla/pie.jspf" %>
