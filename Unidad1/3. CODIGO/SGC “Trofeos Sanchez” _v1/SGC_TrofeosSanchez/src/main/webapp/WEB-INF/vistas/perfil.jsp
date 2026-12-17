<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Mi perfil"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card" style="max-width:720px">
  <div class="card-h"><h2>Datos de mi perfil</h2><span class="badge">RF-SIS-04</span></div>
  <div class="card-desc">Puede cambiar su nombre, correo electrónico y teléfono. El usuario y el rol los administra el Administrador.</div>
  <form method="post" action="${ctx}/app/perfil" autocomplete="off">
    <div class="form-row">
      <div class="fg"><label>Usuario</label><input class="blocked" readonly value="<c:out value='${u.usuario}'/>"></div>
      <div class="fg"><label>Rol</label><input class="blocked" readonly value="<c:out value='${u.rol.nombre}'/>"></div>
    </div>
    <div class="form-row"><div class="fg"><label>Nombre *</label>
      <input name="nombre" required maxlength="100" value="<c:out value='${form.nombre}'/>"></div></div>
    <div class="form-row">
      <div class="fg" style="flex:2"><label>Correo electrónico *</label>
        <input name="correo" inputmode="email" required maxlength="120" value="<c:out value='${form.correo}'/>">
        <div class="hint"><i data-lucide="info"></i>usuario@dominio</div></div>
      <div class="fg"><label>Teléfono</label>
        <input name="telefono" inputmode="numeric" maxlength="10" value="<c:out value='${form.telefono}'/>">
        <div class="hint"><i data-lucide="info"></i>Opcional, 0XXXXXXXXX (10 dígitos)</div></div>
    </div>
    <div class="btn-row"><button type="submit" class="btn btn-gold"><i data-lucide="save"></i> Guardar cambios</button></div>
  </form>
</div>

<%@ include file="plantilla/pie.jspf" %>
