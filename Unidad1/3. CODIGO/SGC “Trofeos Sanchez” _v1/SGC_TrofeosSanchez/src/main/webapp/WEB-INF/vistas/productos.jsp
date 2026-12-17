<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Productos"/>
<%@ include file="plantilla/encabezado.jspf" %>

<c:if test="${u.rol.puedeEditar}">
<div class="card">
  <div class="card-h"><h2>${modoEdicion ? 'Modificar producto' : 'Registrar producto'}</h2><span class="badge">${modoEdicion ? 'RF-PROD-02' : 'RF-PROD-01'}</span></div>
  <div class="card-desc">${modoEdicion ? 'El código no se puede modificar. Las facturas ya registradas conservan su precio.' : 'Este catálogo se usa en el detalle de las facturas. El código no puede repetirse.'}</div>
  <form method="post" action="${ctx}/app/productos" autocomplete="off">
    <input type="hidden" name="accion" value="${modoEdicion ? 'modificar' : 'registrar'}">
    <input type="hidden" name="id" value="${modoEdicion ? form.id : 0}">
    <div class="form-row">
      <div class="fg"><label>Código *</label>
        <c:choose>
          <c:when test="${modoEdicion}">
            <input class="blocked" readonly value="<c:out value='${form.codigo}'/>">
            <div class="hint"><i data-lucide="lock"></i>No editable</div>
          </c:when>
          <c:otherwise>
            <input name="codigo" required maxlength="9" pattern="[A-Za-z]{3}-[0-9]{5}" placeholder="TRF-00125"
               style="text-transform:uppercase" value="<c:out value='${form.codigo}'/>">
        <div class="hint"><i data-lucide="info"></i>AAA-NNNNN</div>
          </c:otherwise>
        </c:choose></div>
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
    <div class="btn-row"><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> ${modoEdicion ? 'Guardar cambios' : 'Registrar producto'}</button>
      <c:if test="${modoEdicion}"><a class="btn btn-out" href="${ctx}/app/productos">Cancelar</a></c:if></div>
  </form>
</div>
</c:if>

<div class="card">
  <div class="card-h"><h2>Buscar productos</h2><span class="badge">RF-PROD-03</span></div>
  <div class="card-desc">Filtro por nombre (coincidencia parcial) y categoría, combinables entre sí.</div>
  <form method="get" action="${ctx}/app/productos" class="filtro-vivo" data-destino="resultados">
    <div class="form-row">
      <div class="fg"><label>Nombre</label><input name="texto" placeholder="Buscar..." value="<c:out value='${filtro.texto}'/>"></div>
      <div class="fg"><label>Categoría</label>
        <select name="categoria"><option value="">Todas</option>
          <c:forEach var="cat" items="${categoriasFiltro}">
            <option value="${cat.id}" ${filtro.idCategoria eq cat.id ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
          </c:forEach>
        </select></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button class="btn btn-dark" type="submit"><i data-lucide="filter"></i> Filtrar</button></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/productos">Limpiar</a></div>
    </div>
  </form>
</div>

<div id="resultados">
  <%-- RF-PROD-04: panel de control de productos --%>
  <div class="card">
    <div class="card-h"><h2>Productos por categoría</h2><span class="badge">RF-PROD-04 · ${resumen.total} en total</span></div>
    <c:forEach var="b" items="${resumen.porCategoria}">
      <div class="bar-r"><div class="bar-l" style="width:230px"><c:out value="${b.etiqueta}"/></div>
        <div class="bar-t"><div class="bar-f" style="width:${b.porcentaje}%"></div></div><div class="bar-v">${b.cantidad}</div></div>
    </c:forEach>
    <c:if test="${empty resumen.porCategoria}"><div class="empty">No existen productos para los filtros aplicados.</div></c:if>
  </div>

  <div class="card">
    <div class="card-h"><div class="card-h-l"><h2>Catálogo de productos</h2><span class="badge">${productos.size()} registro(s)</span></div>
      <c:if test="${u.rol.puedeExportar}">
        <%-- RF-PROD-03-2: botón exclusivo del Gerente General. La generación del archivo es RF-REP-05/06 (Sprint 9). --%>
        <button type="button" class="btn btn-out" disabled style="opacity:.55;cursor:not-allowed"
                title="La exportación en PDF y Excel se habilita con RF-REP-05 y RF-REP-06 (Sprint 9)"><i data-lucide="download"></i> Exportar</button>
      </c:if></div>
    <div class="table-wrap"><table>
      <thead><tr><th>Código</th><th>Producto</th><th>Categoría</th><th>Precio unitario</th><th>Estado</th><c:if test="${u.rol.puedeEditar}"><th>Acciones</th></c:if></tr></thead>
      <tbody>
      <c:forEach var="p" items="${productos.recorrido}">
        <tr><td><c:out value="${p.codigo}"/></td><td><c:out value="${p.nombre}"/></td><td><c:out value="${p.categoria}"/></td>
          <td>${p.precioTexto}</td>
          <td><span class="st ${p.activo ? 'st-g' : 'st-x'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td>
          <c:if test="${u.rol.puedeEditar}"><td>
          <a class="act" href="${ctx}/app/productos?editar=${p.id}"><i data-lucide="pencil"></i>Editar</a>
          <c:if test="${p.activo}">
          <form class="inline-form" method="post" action="${ctx}/app/productos" data-confirmar="¿Inactivar el producto <c:out value='${p.nombre}'/>? Ya no se podrá usar en facturas nuevas.">
            <input type="hidden" name="accion" value="inactivar"><input type="hidden" name="id" value="${p.id}">
            <button type="submit" class="act" style="color:var(--danger)"><i data-lucide="ban"></i>Inactivar</button>
          </form>
          </c:if>
          </td></c:if></tr>
      </c:forEach>
      <c:if test="${productos.vacia}"><tr><td colspan="6" class="empty">No existen productos para los filtros aplicados.</td></tr></c:if>
      </tbody>
    </table></div>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
