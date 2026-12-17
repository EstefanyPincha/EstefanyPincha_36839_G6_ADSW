<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es" data-theme="light">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Nueva contraseña · SGC Trofeos Sánchez</title>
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
    <form class="login-box" method="post" action="${ctx}/restablecer" autocomplete="off">
      <input type="hidden" name="token" value="<c:out value='${token}'/>">
      <div class="logo"><i data-lucide="key-round"></i></div>
      <h1>Nueva contraseña</h1>
      <div class="sub">Defina la nueva contraseña de su cuenta.</div>

      <c:if test="${not empty error}">
        <div class="alert alert-error"><i data-lucide="x-circle"></i><div><c:out value="${error}"/></div></div>
      </c:if>
      <c:if test="${not empty info}">
        <div class="alert alert-info"><i data-lucide="info"></i><div><c:out value="${info}"/></div></div>
      </c:if>

      <div class="fg"><label for="clave">Nueva contraseña</label>
        <input id="clave" name="clave" type="password" required minlength="8" maxlength="20" autocomplete="new-password" autofocus>
        <div class="hint"><i data-lucide="info"></i>8 a 20 caracteres, una mayúscula, una minúscula y un número</div></div>
      <div class="fg"><label for="clave2">Repita la contraseña</label>
        <input id="clave2" name="clave2" type="password" required minlength="8" maxlength="20" autocomplete="new-password"></div>

      <button type="submit" class="btn btn-gold btn-full" style="padding:12px;font-size:14px;margin-top:8px">
        <i data-lucide="save"></i> Guardar contraseña</button>
      <div style="margin-top:16px;text-align:center"><span class="badge">RF-SIS-03</span></div>
    </form>
  </div>
</div>
</body>
</html>
