<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Acceso denegado"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card forbidden">
  <div class="modal-ic i-danger"><i data-lucide="shield-x"></i></div>
  <h2 style="margin-bottom:8px"><c:out value="${mensaje}"/></h2>
  <p class="card-desc">Su rol (<b><c:out value="${u.rol.nombre}"/></b>) no tiene habilitado este módulo. El intento quedó registrado en la bitácora.</p>
  <a class="btn btn-gold" href="${ctx}${u.rol.paginaInicio}"><i data-lucide="home"></i> Volver al inicio</a>
  <div style="margin-top:12px"><span class="badge">RF-SIS-06 · RNF-01</span></div>
</div>

<%@ include file="plantilla/pie.jspf" %>
