<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Error · SGC Trofeos Sánchez</title>
<link rel="stylesheet" href="${ctx}/css/sgc.css">
</head>
<body style="overflow:auto">
<div class="card forbidden">
  <c:choose>
    <c:when test="${pageContext.errorData.statusCode eq 404}">
      <h2 style="margin-bottom:8px">Página no encontrada</h2>
      <p class="card-desc">La dirección solicitada no existe.</p>
    </c:when>
    <c:otherwise>
      <h2 style="margin-bottom:8px">Ocurrió un error inesperado</h2>
      <p class="card-desc">No se pudo completar la operación. Verifique la conexión con la base de datos e intente nuevamente.</p>
    </c:otherwise>
  </c:choose>
  <a class="btn btn-gold" href="${ctx}/login">Volver al sistema</a>
</div>
</body>
</html>
