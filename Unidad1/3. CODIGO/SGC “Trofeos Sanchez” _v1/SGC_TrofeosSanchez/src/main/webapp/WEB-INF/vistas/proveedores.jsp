<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Proveedores"/>
<%@ include file="plantilla/encabezado.jspf" %>

<c:if test="${u.rol.puedeEditar}">
<div class="card">
  <div class="card-h"><h2>${modoEdicion ? 'Modificar proveedor' : 'Registrar proveedor'}</h2><span class="badge">${modoEdicion ? 'RF-PROV-02' : 'RF-PROV-01'}</span></div>
  <div class="card-desc">${modoEdicion ? 'El RUC no se puede modificar. La categoría se elige entre las activas.' : 'El RUC se valida con el algoritmo de dígito verificador del SRI y no puede repetirse.'}</div>
  <form method="post" action="${ctx}/app/proveedores" autocomplete="off">
    <input type="hidden" name="accion" value="${modoEdicion ? 'modificar' : 'registrar'}">
    <input type="hidden" name="id" value="${modoEdicion ? form.id : 0}">
    <div class="form-row">
      <div class="fg"><label>RUC *</label>
        <c:choose>
          <c:when test="${modoEdicion}">
            <input class="blocked" readonly value="<c:out value='${form.ruc}'/>">
            <div class="hint"><i data-lucide="lock"></i>No editable</div>
          </c:when>
          <c:otherwise>
            <input name="ruc" required maxlength="13" pattern="[0-9]{13}" value="<c:out value='${form.ruc}'/>">
        <div class="hint"><i data-lucide="info"></i>13 dígitos</div>
          </c:otherwise>
        </c:choose></div>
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
    <div class="btn-row"><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> ${modoEdicion ? 'Guardar cambios' : 'Registrar proveedor'}</button>
      <c:if test="${modoEdicion}"><a class="btn btn-out" href="${ctx}/app/proveedores">Cancelar</a></c:if></div>
  </form>
</div>
</c:if>

<div class="card">
  <div class="card-h"><h2>Buscar proveedores</h2><span class="badge">RF-PROV-03</span></div>
  <div class="card-desc">Filtro por razón social (coincidencia parcial), categoría y estado, combinables entre sí.</div>
  <form method="get" action="${ctx}/app/proveedores" class="filtro-vivo" data-destino="resultados">
    <div class="form-row">
      <div class="fg"><label>Razón social</label><input name="texto" placeholder="Buscar..." value="<c:out value='${filtro.texto}'/>"></div>
      <div class="fg"><label>Categoría</label>
        <select name="categoria"><option value="">Todas</option>
          <c:forEach var="cat" items="${categoriasFiltro}">
            <option value="${cat.id}" ${filtro.idCategoria eq cat.id ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
          </c:forEach>
        </select></div>
      <div class="fg"><label>Estado</label>
        <select name="estado"><option value="">Todos</option>
          <option value="activo" ${filtro.estado eq 'activo' ? 'selected' : ''}>Activo</option>
          <option value="inactivo" ${filtro.estado eq 'inactivo' ? 'selected' : ''}>Inactivo</option>
        </select></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><button class="btn btn-dark" type="submit"><i data-lucide="filter"></i> Filtrar</button></div>
      <div class="fg" style="flex:0"><label>&nbsp;</label><a class="btn btn-out" href="${ctx}/app/proveedores">Limpiar</a></div>
    </div>
  </form>
</div>

<div id="resultados">
  <%-- RF-PROV-04: panel de control de proveedores --%>
  <div class="kpi-row">
    <div class="kpi gr"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="check-circle"></i></div></div>
      <div class="kpi-l">Proveedores activos</div><div class="kpi-v">${resumen.activos}</div></div>
    <div class="kpi g"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="ban"></i></div></div>
      <div class="kpi-l">Proveedores inactivos</div><div class="kpi-v">${resumen.inactivos}</div></div>
    <div class="kpi b"><div class="kpi-top"><div class="kpi-ic"><i data-lucide="file-text"></i></div></div>
      <div class="kpi-l">Facturas asociadas</div><div class="kpi-v">${resumen.facturas}</div></div>
  </div>
  <div class="card">
    <div class="card-h"><h2>Facturas por proveedor</h2><span class="badge">RF-PROV-04</span></div>
    <c:forEach var="b" items="${resumen.facturasPorProveedor}">
      <div class="bar-r"><div class="bar-l" style="width:230px"><c:out value="${b.etiqueta}"/></div>
        <div class="bar-t"><div class="bar-f" style="width:${b.porcentaje}%"></div></div><div class="bar-v">${b.cantidad}</div></div>
    </c:forEach>
    <c:if test="${empty resumen.facturasPorProveedor}"><div class="empty">No existen proveedores para los filtros aplicados.</div></c:if>
  </div>

  <div class="card">
    <div class="card-h"><h2>Listado de proveedores</h2><span class="badge">${proveedores.size()} registro(s)</span></div>
    <div class="table-wrap"><table>
      <thead><tr><th>RUC</th><th>Razón social</th><th>Categoría</th><th>Ciudad</th><th>Teléfono</th><th>Estado</th><th>Historial</th><c:if test="${u.rol.puedeEditar}"><th>Acciones</th></c:if></tr></thead>
      <tbody>
      <c:forEach var="p" items="${proveedores.recorrido}">
        <tr><td><c:out value="${p.ruc}"/></td><td><c:out value="${p.razonSocial}"/></td><td><c:out value="${p.categoria}"/></td>
          <td><c:out value="${p.ciudad}"/></td><td><c:out value="${p.telefono}"/></td>
          <td><span class="st ${p.activo ? 'st-g' : 'st-x'}">${p.activo ? 'Activo' : 'Inactivo'}</span></td>
          <td><a class="act" href="${ctx}/app/facturas?proveedor=${p.id}"><i data-lucide="file-text"></i>Facturas</a>
            <a class="act" href="${ctx}/app/pagos?proveedor=${p.id}"><i data-lucide="credit-card"></i>Pagos</a></td>
          <c:if test="${u.rol.puedeEditar}"><td>
          <a class="act" href="${ctx}/app/proveedores?editar=${p.id}"><i data-lucide="pencil"></i>Editar</a>
          <c:if test="${p.activo}">
          <form class="inline-form" method="post" action="${ctx}/app/proveedores" data-confirmar="¿Inactivar al proveedor <c:out value='${p.razonSocial}'/>? Sus facturas y pagos se conservan.">
            <input type="hidden" name="accion" value="inactivar"><input type="hidden" name="id" value="${p.id}">
            <button type="submit" class="act" style="color:var(--danger)"><i data-lucide="ban"></i>Inactivar</button>
          </form>
          </c:if>
          </td></c:if></tr>
      </c:forEach>
      <c:if test="${proveedores.vacia}"><tr><td colspan="8" class="empty">No existen proveedores para los filtros aplicados.</td></tr></c:if>
      </tbody>
    </table></div>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
