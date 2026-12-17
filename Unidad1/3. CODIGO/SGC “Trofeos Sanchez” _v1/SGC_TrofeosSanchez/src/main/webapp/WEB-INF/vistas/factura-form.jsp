<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${modoEdicion ? 'Modificar factura' : 'Registrar factura'}"/>
<%@ include file="plantilla/encabezado.jspf" %>
<c:set var="bloqueado" value="${modoEdicion and form.tienePagos}"/>

<form method="post" action="${ctx}/app/facturas" enctype="multipart/form-data" id="form-factura" autocomplete="off">
  <input type="hidden" name="accion" value="${modoEdicion ? 'modificar' : 'registrar'}">
  <input type="hidden" name="id" value="${form.id}">

  <div class="card">
    <div class="card-h"><h2>Datos de la factura</h2><span class="badge">${modoEdicion ? 'RF-FAC-02' : 'RF-FAC-01'}</span></div>
    <c:choose>
      <c:when test="${bloqueado}">
        <div class="alert alert-info"><i data-lucide="lock"></i><div>Esta factura tiene pagos registrados:
          <c:out value="${msgBloqueo}"/>. Puede cambiar las fechas y los ítems siempre que el total se mantenga.</div></div>
      </c:when>
      <c:otherwise>
        <div class="card-desc">Complete los campos obligatorios (*) y adjunte el PDF de la factura como evidencia.</div>
      </c:otherwise>
    </c:choose>

    <div class="form-row">
      <div class="fg"><label>Número de factura *</label>
        <input name="numero" required maxlength="17" pattern="[0-9]{3}-[0-9]{3}-[0-9]{9}" placeholder="025-020-000388951"
               value="<c:out value='${form.numero}'/>">
        <div class="hint"><i data-lucide="info"></i>Máscara NNN-NNN-NNNNNNNNN</div></div>
      <div class="fg"><label>Fecha de emisión *</label>
        <input type="date" name="fechaEmision" required value="${form.fechaEmisionIso}"
               ${modoEdicion ? '' : 'min='.concat(fechaMin)} max="${fechaMax}">
        <div class="hint"><i data-lucide="info"></i>Hasta 30 días antes de hoy, no futura</div></div>
      <div class="fg"><label>Fecha de vencimiento</label>
        <input type="date" name="fechaVencimiento" value="${form.fechaVencimientoIso}">
        <div class="hint"><i data-lucide="info"></i>Opcional</div></div>
    </div>

    <div class="form-row">
      <div class="fg" style="flex:2"><label>Proveedor *</label>
        <c:choose>
          <c:when test="${bloqueado}">
            <input type="hidden" name="proveedor" value="${form.idProveedor}">
            <input class="blocked" readonly value="<c:out value='${form.proveedor}'/>">
          </c:when>
          <c:otherwise>
            <select name="proveedor" required><option value="">Seleccione...</option>
              <c:forEach var="p" items="${proveedores}">
                <option value="${p.id}" ${form.idProveedor eq p.id ? 'selected' : ''}><c:out value="${p.razonSocial}"/></option>
              </c:forEach>
            </select>
          </c:otherwise>
        </c:choose>
        <div class="hint"><i data-lucide="info"></i>Solo proveedores activos</div></div>
      <div class="fg"><label>Monto total</label>
        <input class="blocked" readonly id="total-factura-campo" value="$ 0,00">
        <div class="hint"><i data-lucide="info"></i>Se calcula con el detalle</div></div>
    </div>

    <label class="dropzone"><i data-lucide="upload-cloud"></i>
      <span>Arrastre el <b>PDF</b> o haga clic para <b>subir la evidencia</b> de la factura</span>
      <span class="dz-nota">Solo se adjunta como respaldo (máx. 5 MB), no se extraen datos automáticamente</span>
      <span class="dz-archivo"></span>
      <input type="file" name="pdf" accept="application/pdf,.pdf">
    </label>
    <c:if test="${not empty form.pdfRuta}">
      <div class="hint" style="margin:-6px 0 12px"><a class="act" href="${ctx}/app/facturas?pdf=${form.id}" target="_blank"><i data-lucide="paperclip"></i>Ver PDF actual</a> (si sube otro, lo reemplaza)</div>
    </c:if>

    <div class="card-h" style="margin-top:8px"><h2 style="font-size:15px">Detalle de productos</h2><span class="badge">Productos del catálogo</span></div>
    <div class="card-desc" style="margin-bottom:8px">Ingrese manualmente el detalle de productos de la factura.</div>
    <div class="table-wrap"><table id="detalle">
      <thead><tr><th style="width:45%">Producto *</th><th>Cantidad *</th><th>Precio unitario *</th><th>Subtotal</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="d" items="${form.detalles}">
        <tr class="item">
          <td><select name="producto" required><option value="">Seleccione...</option>
            <c:forEach var="pr" items="${productos}">
              <option value="${pr.id}" data-precio="${pr.precioUnitario}" ${d.idProducto eq pr.id ? 'selected' : ''}><c:out value="${pr.codigo} · ${pr.nombre}"/></option>
            </c:forEach></select></td>
          <td><input name="cantidad" type="number" min="1" step="1" required value="${d.cantidad gt 0 ? d.cantidad : ''}"></td>
          <td><input name="precio" type="number" min="0.01" step="0.01" required value="${d.precioUnitario}"></td>
          <td class="subtotal">$ 0,00</td>
          <td><button type="button" class="act quitar" style="color:var(--danger)"><i data-lucide="trash-2"></i></button></td>
        </tr>
      </c:forEach>
      </tbody>
    </table></div>
    <template id="fila-item">
      <tr class="item">
        <td><select name="producto" required><option value="">Seleccione...</option>
          <c:forEach var="pr" items="${productos}">
            <option value="${pr.id}" data-precio="${pr.precioUnitario}"><c:out value="${pr.codigo} · ${pr.nombre}"/></option>
          </c:forEach></select></td>
        <td><input name="cantidad" type="number" min="1" step="1" required></td>
        <td><input name="precio" type="number" min="0.01" step="0.01" required></td>
        <td class="subtotal">$ 0,00</td>
        <td><button type="button" class="act quitar" style="color:var(--danger)"><i data-lucide="trash-2"></i></button></td>
      </tr>
    </template>
    <div class="btn-row" style="justify-content:space-between;align-items:center">
      <button type="button" class="btn btn-out" id="agregar-item"><i data-lucide="plus"></i> Agregar ítem</button>
      <div class="total-box">Monto total: <b id="total-factura">$ 0,00</b></div>
    </div>

    <div class="btn-row" style="border-top:1px solid var(--border);padding-top:16px;margin-top:16px">
      <button type="submit" class="btn btn-gold"><i data-lucide="save"></i>${modoEdicion ? 'Guardar cambios' : 'Guardar factura'}</button>
      <a class="btn btn-out" href="${ctx}/app/facturas">Cancelar</a>
    </div>
  </div>
</form>
<script>document.addEventListener('DOMContentLoaded', () => iniciarDetalleFactura());</script>

<%@ include file="plantilla/pie.jspf" %>
