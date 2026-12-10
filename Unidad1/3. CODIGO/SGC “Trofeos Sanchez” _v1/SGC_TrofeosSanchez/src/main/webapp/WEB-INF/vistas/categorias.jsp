<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Categorías"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card">
  <div class="card-h"><h2>Registrar categoría</h2><span class="badge">RF-CAT-01</span></div>
  <div class="card-desc">El código se genera automáticamente y no es editable. El nombre debe tener entre 3 y 30 caracteres y no repetirse.</div>
  <form method="post" action="${ctx}/app/categorias" autocomplete="off">
    <div class="form-row">
      <div class="fg"><label>Código</label><input class="blocked" readonly value="Automático (CAT-NNN)"></div>
      <div class="fg" style="flex:2"><label>Nombre de la categoría *</label>
        <input name="nombre" required minlength="3" maxlength="30" value="<c:out value='${nombreIngresado}'/>"></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> Registrar</button></div>
    </div>
  </form>
</div>

<div class="card">
  <div class="card-h"><h2>Buscar categorías</h2><span class="badge">RF-CAT-03</span></div>
  <div class="card-desc">Filtro por nombre (coincidencia parcial) y estado. Módulo exclusivo del Analista de Compras.</div>
  <form method="get" action="${ctx}/app/categorias" class="filtro-vivo" data-destino="resultados">
    <div class="form-row">
      <div class="fg"><label>Nombre</label><input name="texto" placeholder="Buscar..." value="<c:out value='${filtro.texto}'/>"></div>
      <div class="fg"><label>Estado</label>
        <select name="estado"><option value="">Todas</option>
          <option value="activo" ${filtro.estado eq 'activo' ? 'selected' : ''}>Activa</option>
          <option value="inactivo" ${filtro.estado eq 'inactivo' ? 'selected' : ''}>Inactiva</option>
        </select></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button class="btn btn-dark" type="submit"><i data-lucide="filter"></i> Filtrar</button></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/categorias">Limpiar</a></div>
    </div>
  </form>
</div>

<div class="card" id="resultados">
  <div class="card-h"><h2>Listado de categorías</h2><span class="badge">${categorias.size()} registro(s)</span></div>
  <div class="table-wrap"><table>
    <thead><tr><th>Código</th><th>Categoría</th><th>Productos</th><th>Proveedores</th><th>Estado</th></tr></thead>
    <tbody>
    <c:forEach var="cat" items="${categorias}">
      <tr><td><c:out value="${cat.codigo}"/></td><td><c:out value="${cat.nombre}"/></td>
        <td>${cat.numProductos}</td><td>${cat.numProveedores}</td>
        <td><span class="st ${cat.activo ? 'st-g' : 'st-x'}">${cat.activo ? 'Activa' : 'Inactiva'}</span></td></tr>
    </c:forEach>
    <c:if test="${empty categorias}"><tr><td colspan="5" class="empty">No existen categorías para los filtros aplicados.</td></tr></c:if>
    </tbody>
  </table></div>
</div>

<%@ include file="plantilla/pie.jspf" %>
