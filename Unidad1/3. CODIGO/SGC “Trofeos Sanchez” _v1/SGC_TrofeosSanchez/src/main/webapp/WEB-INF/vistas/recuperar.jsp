<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es" data-theme="light">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Restablecer contraseña · SGC Trofeos Sánchez</title>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
<link rel="stylesheet" href="${ctx}/css/sgc.css">
<script src="${ctx}/js/sgc.js"></script>
<script src="https://unpkg.com/lucide@latest"></script>
</head>
<body style="overflow:auto">
<div class="login-page">
  <div class="login-visual">
    <div class="login-visual-content">
      <div class="lv-icon"><i data-lucide="trophy"></i></div>
      <h2>Gestión de compras, simple y profesional</h2>
      <p>Controla facturas, proveedores, pagos y productos desde un solo lugar, con datos claros y en tiempo real.</p>
    </div>
  </div>
  <div class="login-form-side">
    <form class="login-box" method="post" action="${ctx}/recuperar" autocomplete="off">
      <div class="logo"><i data-lucide="key-round"></i></div>
      <h1>Restablecer contraseña</h1>
      <div class="sub">Escriba el correo electrónico registrado en su cuenta. Le enviaremos un enlace válido por 30 minutos.</div>

      <c:if test="${not empty error}">
        <div class="alert alert-error"><i data-lucide="x-circle"></i><div><c:out value="${error}"/></div></div>
      </c:if>
      <c:if test="${not empty info}">
        <div class="alert alert-info"><i data-lucide="info"></i><div><c:out value="${info}"/></div></div>
      </c:if>

      <div class="fg"><label for="correo">Correo electrónico</label>
        <input id="correo" name="correo" inputmode="email" required maxlength="120" value="<c:out value='${correoIngresado}'/>" autofocus></div>

      <button type="submit" class="btn btn-gold btn-full" style="padding:12px;font-size:14px;margin-top:8px">
        <i data-lucide="send"></i> Enviar enlace</button>
      <div style="margin-top:16px;text-align:center"><a class="act" style="margin:0" href="${ctx}/login">Volver al inicio de sesión</a></div>
      <div style="margin-top:12px;text-align:center"><span class="badge">RF-SIS-03</span></div>
    </form>
  </div>
</div>
</body>
</html>
