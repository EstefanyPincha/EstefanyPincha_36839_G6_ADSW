<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Categorías"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card">
  <div class="card-h"><h2>${modoEdicion ? 'Modificar categoría' : 'Registrar categoría'}</h2><span class="badge">${modoEdicion ? 'RF-CAT-02' : 'RF-CAT-01'}</span></div>
  <div class="card-desc">El código se genera automáticamente y no es editable. El nombre debe tener entre 3 y 30 caracteres y no repetirse.</div>
  <form method="post" action="${ctx}/app/categorias" autocomplete="off">
    <input type="hidden" name="accion" value="${modoEdicion ? 'modificar' : 'registrar'}">
    <input type="hidden" name="id" value="${modoEdicion ? form.id : 0}">
    <div class="form-row">
      <div class="fg"><label>Código</label><input class="blocked" readonly value="${modoEdicion ? form.codigo : 'Automático (CAT-NNN)'}"></div>
      <div class="fg" style="flex:2"><label>Nombre de la categoría *</label>
        <input name="nombre" required minlength="3" maxlength="30" value="<c:out value='${nombreIngresado}'/>" ${modoEdicion ? 'autofocus' : ''}></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> ${modoEdicion ? 'Guardar' : 'Registrar'}</button></div>
      <c:if test="${modoEdicion}"><div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/categorias">Cancelar</a></div></c:if>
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

<div id="resultados">
  <%-- RF-CAT-04: panel de control de categorías --%>
  <div class="kpi-row">
    <div class="kpi gr"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="check-circle"></i></div></div>
      <div class="kpi-l">Categorías activas</div><div class="kpi-v">${resumen.activas}</div></div>
    <div class="kpi g"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="ban"></i></div></div>
      <div class="kpi-l">Categorías inactivas</div><div class="kpi-v">${resumen.inactivas}</div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="clipboard-list"></i></div></div>
      <div class="kpi-l">Proveedores asociados</div><div class="kpi-v">${resumen.proveedores}</div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="package"></i></div></div>
      <div class="kpi-l">Productos asociados</div><div class="kpi-v">${resumen.productos}</div></div>
  </div>

  <div class="card">
    <div class="card-h"><h2>Listado de categorías</h2><span class="badge">RF-CAT-04 · ${categorias.size()} registro(s)</span></div>
    <div class="card-desc">Proveedores y productos asociados a cada categoría, activos e inactivos.</div>
    <div class="table-wrap"><table>
      <thead><tr><th>Código</th><th>Categoría</th><th>Proveedores</th><th>Productos</th><th>Estado</th><th>Acciones</th></tr></thead>
      <tbody>
      <c:forEach var="cat" items="${categorias.recorrido}">
        <tr><td><c:out value="${cat.codigo}"/></td><td><c:out value="${cat.nombre}"/></td>
          <td>${cat.numProveedores}</td><td>${cat.numProductos}</td>
          <td><span class="st ${cat.activo ? 'st-g' : 'st-x'}">${cat.activo ? 'Activa' : 'Inactiva'}</span></td>
          <td>
          <a class="act" href="${ctx}/app/categorias?editar=${cat.id}"><i data-lucide="pencil"></i>Editar</a>
          <c:if test="${cat.activo}">
          <form class="inline-form" method="post" action="${ctx}/app/categorias" data-confirmar="¿Inactivar la categoría <c:out value='${cat.nombre}'/>? Ya no se podrá elegir en proveedores ni productos.">
            <input type="hidden" name="accion" value="inactivar"><input type="hidden" name="id" value="${cat.id}">
            <button type="submit" class="act" style="color:var(--danger)"><i data-lucide="ban"></i>Inactivar</button>
          </form>
          </c:if>
          <form class="inline-form" method="post" action="${ctx}/app/categorias" data-confirmar="¿Eliminar DEFINITIVAMENTE la categoría <c:out value='${cat.nombre}'/>? Esta acción es permanente y no se puede deshacer.">
            <input type="hidden" name="accion" value="eliminar"><input type="hidden" name="id" value="${cat.id}"><input type="hidden" name="confirmado" value="0">
            <button type="submit" class="act" style="color:var(--danger)"><i data-lucide="trash-2"></i>Eliminar</button>
          </form>
          </td></tr>
      </c:forEach>
      <c:if test="${categorias.vacia}"><tr><td colspan="6" class="empty">No existen categorías para los filtros aplicados.</td></tr></c:if>
      </tbody>
    </table></div>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
