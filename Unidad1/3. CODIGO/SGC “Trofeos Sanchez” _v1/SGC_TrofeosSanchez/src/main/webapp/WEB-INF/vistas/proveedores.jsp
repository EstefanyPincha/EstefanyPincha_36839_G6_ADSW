<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Proveedores"/>
<%@ include file="plantilla/encabezado.jspf" %>

<c:if test="${u.rol.puedeEditar}">
<div class="card">
  <div class="card-h"><h2>Registrar proveedor</h2><span class="badge">RF-PROV-01</span></div>
  <div class="card-desc">El RUC se valida con el algoritmo de dígito verificador del SRI y no puede repetirse.</div>
  <form method="post" action="${ctx}/app/proveedores" autocomplete="off">
    <div class="form-row">
      <div class="fg"><label>RUC *</label>
        <input name="ruc" required maxlength="13" pattern="[0-9]{13}" value="<c:out value='${form.ruc}'/>">
        <div class="hint"><i data-lucide="info"></i>13 dígitos</div></div>
      <div class="fg" style="flex:2"><label>Razón social *</label>
        <input name="razonSocial" required maxlength="150" value="<c:out value='${form.razonSocial}'/>"></div>
      <div class="fg"><label>Categoría *</label>
        <select name="categoria" required><option value="">Seleccione...</option>
          <c:forEach var="cat" items="${categorias}">
            <option value="${cat.id}" ${form.idCategoria eq cat.id ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
          </c:forEach>
        </select></div>
    </div>
    <div class="form-row">
      <div class="fg" style="flex:2"><label>Dirección *</label>
        <input name="direccion" required maxlength="200" value="<c:out value='${form.direccion}'/>"></div>
      <div class="fg"><label>Ciudad *</label>
        <select name="ciudad" required><option value="">Seleccione...</option>
          <c:forEach var="ci" items="${ciudades}">
            <option value="${ci}" ${form.ciudad eq ci ? 'selected' : ''}>${ci}</option>
          </c:forEach>
        </select></div>
      <div class="fg"><label>Teléfono *</label>
        <input name="telefono" required maxlength="10" pattern="0[0-9]{9}" value="<c:out value='${form.telefono}'/>">
        <div class="hint"><i data-lucide="info"></i>0XXXXXXXXX</div></div>
    </div>
    <div class="btn-row"><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> Registrar proveedor</button></div>
  </form>
</div>
</c:if>

<div class="card">
  <div class="card-h"><h2>Listado de proveedores</h2><span class="badge">${proveedores.size()} registro(s)</span></div>
  <div class="table-wrap"><table>
    <thead><tr><th>RUC</th><th>Razón social</th><th>Categoría</th><th>Ciudad</th><th>Teléfono</th><th>N.° facturas</th><th>Estado</th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${proveedores}">
      <tr><td><c:out value="${p.ruc}"/></td><td><c:out value="${p.razonSocial}"/></td><td><c:out value="${p.categoria}"/></td>
        <td><c:out value="${p.ciudad}"/></td><td><c:out value="${p.telefono}"/></td><td>${p.numFacturas}</td>
        <td><span class="st ${p.activo ? 'st-g' : 'st-x'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td></tr>
    </c:forEach>
    <c:if test="${empty proveedores}"><tr><td colspan="7" class="empty">No hay proveedores registrados.</td></tr></c:if>
    </tbody>
  </table></div>
</div>

<%@ include file="plantilla/pie.jspf" %>
