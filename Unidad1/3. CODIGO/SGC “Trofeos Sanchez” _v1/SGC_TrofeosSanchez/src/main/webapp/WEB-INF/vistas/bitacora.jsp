<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Bitácora de auditoría"/>
<%@ include file="plantilla/encabezado.jspf" %>

<div class="card">
  <div class="card-h"><h2>Bitácora de auditoría</h2><span class="badge">RNF-07 · RNF-08</span></div>
  <div class="card-desc">Últimos 300 eventos: inicios de sesión (exitosos y fallidos), creación, modificación,
    inactivación, accesos denegados y exportaciones. Los registros se conservan 1 año.</div>
  <div class="table-wrap"><table>
    <thead><tr><th>Fecha y hora</th><th>Usuario</th><th>Acción</th><th>Detalle</th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${registros}">
      <tr><td style="white-space:nowrap">${r.fechaTexto}</td><td><c:out value="${empty r.usuario ? '—' : r.usuario}"/></td>
        <td><span class="badge"><c:out value="${r.accion}"/></span></td><td><c:out value="${r.detalle}"/></td></tr>
    </c:forEach>
    <c:if test="${empty registros}"><tr><td colspan="4" class="empty">Sin registros.</td></tr></c:if>
    </tbody>
  </table></div>
</div>

<%@ include file="plantilla/pie.jspf" %>
