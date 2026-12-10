<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Gestionar usuarios"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="grid-2">
  <div class="card">
    <div class="card-h"><h2>Cuentas de usuario</h2><span class="badge">RF-SIS-05</span></div>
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

  <div class="card">
    <c:choose>
      <c:when test="${modoEdicion}">
        <div class="card-h"><h2>Modificar usuario</h2><span class="badge">RF-SIS-05</span></div>
        <div class="card-desc">El usuario (identificador de acceso) y la fecha de creación no son editables.</div>
      </c:when>
      <c:otherwise>
        <div class="card-h"><h2>Nuevo usuario</h2><span class="badge">RF-SIS-05</span></div>
        <div class="card-desc">La fecha de creación se asigna automáticamente. La fecha de finalización es opcional.</div>
      </c:otherwise>
    </c:choose>

    <form method="post" action="${ctx}/app/usuarios" autocomplete="off">
      <input type="hidden" name="accion" value="${modoEdicion ? 'actualizar' : 'crear'}">
      <input type="hidden" name="id" value="${modoEdicion ? form.id : 0}">

      <div class="form-row"><div class="fg"><label>Nombre completo *</label>
        <input name="nombre" required maxlength="100" value="<c:out value='${form.nombre}'/>"></div></div>

      <div class="form-row"><div class="fg"><label>Usuario *</label>
        <c:choose>
          <c:when test="${modoEdicion}">
            <input value="<c:out value='${form.usuario}'/>" class="blocked" readonly>
            <input type="hidden" name="usuario" value="<c:out value='${form.usuario}'/>">
          </c:when>
          <c:otherwise>
            <input name="usuario" required maxlength="30" pattern="[A-Za-z0-9._]{3,30}" value="<c:out value='${form.usuario}'/>">
            <div class="hint"><i data-lucide="info"></i>Único, no modificable después</div>
          </c:otherwise>
        </c:choose>
      </div></div>

      <div class="form-row"><div class="fg"><label>Correo electrónico *</label>
        <input name="correo" type="email" required maxlength="120" value="<c:out value='${form.correo}'/>"></div></div>

      <div class="form-row">
        <div class="fg"><label>Teléfono</label>
          <input name="telefono" maxlength="10" pattern="0[0-9]{9}" value="<c:out value='${form.telefono}'/>">
          <div class="hint"><i data-lucide="info"></i>0XXXXXXXXX</div></div>
        <div class="fg"><label>Rol *</label>
          <select name="rol" required>
            <option value="">Seleccione...</option>
            <c:forEach var="r" items="${roles}">
              <option value="${r.codigo}" ${form.rol eq r ? 'selected' : ''}><c:out value="${r.nombre}"/></option>
            </c:forEach>
          </select></div>
      </div>

      <c:if test="${not modoEdicion}">
        <div class="form-row"><div class="fg"><label>Contraseña temporal *</label>
          <input name="clave" type="password" required minlength="8" maxlength="20">
          <div class="hint"><i data-lucide="info"></i>8 a 20 caracteres, una mayúscula, una minúscula y un número</div></div></div>
      </c:if>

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
