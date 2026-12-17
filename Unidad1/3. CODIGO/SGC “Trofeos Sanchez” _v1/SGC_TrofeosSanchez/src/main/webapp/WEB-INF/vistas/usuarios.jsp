<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Gestionar usuarios"/>
<%@ include file="plantilla/encabezado.jspf" %>

<%-- RF-SIS-05: pestañas del Administrador; "Nuevo usuario" se abre sola al editar o si hubo un error --%>
<c:set var="abrirForm" value="${modoEdicion or not empty error or not empty param.nuevo}"/>
<div class="role-tabs">
  <button type="button" class="role-tab ${abrirForm ? '' : 'active'}" data-panel="tab-cuentas" data-hash="cuentas"><i data-lucide="users"></i>Cuentas de usuario</button>
  <button type="button" class="role-tab ${abrirForm ? 'active' : ''}" data-panel="tab-form" data-hash="nuevo" ${abrirForm ? 'data-forzar' : ''}><i data-lucide="${modoEdicion ? 'pencil' : 'user-plus'}"></i>${modoEdicion ? 'Modificar usuario' : 'Nuevo usuario'}</button>
</div>

<div class="tab-panel" id="tab-cuentas" ${abrirForm ? 'hidden' : ''}>
<div class="card">
  <div class="card-h"><h2>Cuentas de usuario</h2><span class="badge">RF-SIS-05</span>
    <button type="button" class="btn btn-gold" style="margin-left:auto" onclick="mostrarPestana(document.querySelector('[data-panel=tab-form]'))"><i data-lucide="user-plus"></i> Nuevo usuario</button>
  </div>
  <div class="card-desc">Las cuentas no se eliminan físicamente: se inactivan (baja lógica) y conservan su historial.
    Las cuentas con fecha de finalización cumplida se inactivan automáticamente.</div>
  <div class="table-wrap"><table>
    <thead><tr><th>Nombre</th><th>Usuario</th><th>Rol</th><th>Creación</th><th>Finalización</th><th>Estado</th><th>Acciones</th></tr></thead>
    <tbody>
    <c:forEach var="x" items="${usuarios}">
      <tr>
        <td><c:out value="${x.nombre}"/><div style="font-size:11px;color:var(--text-soft)"><c:out value="${x.correo}"/></div></td>
        <td><c:out value="${x.usuario}"/></td>
        <td><c:out value="${x.rol.nombre}"/></td>
        <td>${x.fechaCreacionTexto}</td>
        <td>${x.fechaFinalizacionTexto}</td>
        <td><span class="st ${x.activo ? 'st-g' : 'st-x'}">${x.activo ? 'Activo' : 'Inactivo'}</span></td>
        <td>
          <a class="act" href="${ctx}/app/usuarios?editar=${x.id}"><i data-lucide="pencil"></i>Editar</a>
          <c:if test="${x.activo and x.id ne u.id}">
            <form class="inline-form" method="post" action="${ctx}/app/usuarios"
                  onsubmit="return confirm('¿Inactivar la cuenta de ${x.usuario}? No podrá iniciar sesión.');">
              <input type="hidden" name="accion" value="inactivar">
              <input type="hidden" name="id" value="${x.id}">
              <button type="submit" class="act" style="color:var(--danger)"><i data-lucide="ban"></i>Inactivar</button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
    </tbody>
  </table></div>
</div>

</div>

<div class="tab-panel" id="tab-form" ${abrirForm ? '' : 'hidden'}>
  <div class="card">
    <div class="card-h"><h2>${modoEdicion ? 'Modificar usuario' : 'Nuevo usuario'}</h2><span class="badge">RF-SIS-05</span></div>
    <div class="card-desc">${modoEdicion ? 'El usuario (identificador de acceso) y la fecha de creación no son editables.' : 'La fecha de creación se asigna automáticamente. La fecha de finalización es opcional.'}</div>
    <form method="post" action="${ctx}/app/usuarios" autocomplete="off">
      <input type="hidden" name="accion" value="${modoEdicion ? 'actualizar' : 'crear'}">
      <input type="hidden" name="id" value="${modoEdicion ? form.id : 0}">

      <div class="form-row">
        <div class="fg"><label>Nombre completo *</label>
          <input name="nombre" required maxlength="100" placeholder="Ej. Ana Torres" value="<c:out value='${form.nombre}'/>"></div>
        <div class="fg"><label>Usuario *</label>
          <c:choose>
            <c:when test="${modoEdicion}">
              <input value="<c:out value='${form.usuario}'/>" class="blocked" readonly>
              <input type="hidden" name="usuario" value="<c:out value='${form.usuario}'/>">
            </c:when>
            <c:otherwise>
              <input name="usuario" required maxlength="30" pattern="[A-Za-z0-9._]{3,30}" placeholder="Ej. atorres" value="<c:out value='${form.usuario}'/>">
              <div class="hint"><i data-lucide="info"></i>Único, no modificable después</div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <div class="form-row">
        <div class="fg"><label>Correo electrónico *</label>
          <input name="correo" type="email" required maxlength="120" placeholder="nombre@trofeossanchez.com" value="<c:out value='${form.correo}'/>"></div>
        <div class="fg"><label>Teléfono</label>
          <input name="telefono" maxlength="10" pattern="0[0-9]{9}" placeholder="0XXXXXXXXX" value="<c:out value='${form.telefono}'/>">
          <div class="hint"><i data-lucide="info"></i>Opcional, 10 dígitos</div></div>
      </div>

      <div class="form-row">
        <div class="fg"><label>Rol *</label>
          <select name="rol" required>
            <option value="">Seleccione...</option>
            <c:forEach var="r" items="${roles}">
              <option value="${r.codigo}" ${form.rol eq r ? 'selected' : ''}><c:out value="${r.nombre}"/></option>
            </c:forEach>
          </select></div>
        <c:if test="${not modoEdicion}">
          <div class="fg"><label>Contraseña temporal *</label>
            <input name="clave" type="password" required minlength="8" maxlength="20" autocomplete="new-password">
            <div class="hint"><i data-lucide="info"></i>8 a 20 caracteres, mayúscula, minúscula y número</div></div>
        </c:if>
      </div>

      <div class="form-row">
        <div class="fg"><label>Fecha de creación</label>
          <input class="blocked" readonly value="${modoEdicion ? form.fechaCreacionTexto : hoy}"></div>
        <div class="fg"><label>Fecha de finalización</label>
          <input type="date" name="fechaFin" value="${form.fechaFinalizacionIso}" ${modoEdicion ? '' : 'min='.concat(minFin)}>
          <div class="hint"><i data-lucide="info"></i>Opcional</div></div>
      </div>

      <div class="btn-row">
        <button type="submit" class="btn btn-gold"><i data-lucide="save"></i>${modoEdicion ? 'Guardar cambios' : 'Crear usuario'}</button>
        <a class="btn btn-out" href="${ctx}/app/usuarios">Cancelar</a>
      </div>
    </form>
  </div>
</div>

<%@ include file="plantilla/pie.jspf" %>
