<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Productos"/>
<%@ include file="plantilla/encabezado.jspf" %>

<c:if test="${u.rol.puedeEditar}">
<div class="card">
  <div class="card-h"><h2>Registrar producto</h2><span class="badge">RF-PROD-01</span></div>
  <div class="card-desc">Este catálogo se usa en el detalle de las facturas. El código no puede repetirse.</div>
  <form method="post" action="${ctx}/app/productos" autocomplete="off">
    <div class="form-row">
      <div class="fg"><label>Código *</label>
        <input name="codigo" required maxlength="9" pattern="[A-Za-z]{3}-[0-9]{5}" placeholder="TRF-00125"
               style="text-transform:uppercase" value="<c:out value='${form.codigo}'/>">
        <div class="hint"><i data-lucide="info"></i>AAA-NNNNN</div></div>
      <div class="fg" style="flex:2"><label>Nombre del producto *</label>
        <input name="nombre" required maxlength="120" value="<c:out value='${form.nombre}'/>"></div>
      <div class="fg"><label>Categoría *</label>
        <select name="categoria" required><option value="">Seleccione...</option>
          <c:forEach var="cat" items="${categorias}">
            <option value="${cat.id}" ${form.idCategoria eq cat.id ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
          </c:forEach>
        </select></div>
      <div class="fg"><label>Precio unitario *</label>
        <input name="precio" type="number" min="0.01" step="0.01" required value="<c:out value='${precioIngresado}'/>">
        <div class="hint"><i data-lucide="info"></i>Mayor a 0, hasta 2 decimales</div></div>
    </div>
    <div class="btn-row"><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> Registrar producto</button></div>
  </form>
</div>
</c:if>

<div class="card">
  <div class="card-h"><h2>Catálogo de productos</h2><span class="badge">${productos.size()} registro(s)</span></div>
  <div class="table-wrap"><table>
    <thead><tr><th>Código</th><th>Producto</th><th>Categoría</th><th>Precio unitario</th><th>Estado</th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${productos}">
      <tr><td><c:out value="${p.codigo}"/></td><td><c:out value="${p.nombre}"/></td><td><c:out value="${p.categoria}"/></td>
        <td>${p.precioTexto}</td>
        <td><span class="st ${p.activo ? 'st-g' : 'st-x'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td></tr>
    </c:forEach>
    <c:if test="${empty productos}"><tr><td colspan="5" class="empty">No hay productos registrados.</td></tr></c:if>
    </tbody>
  </table></div>
</div>

<%@ include file="plantilla/pie.jspf" %>
