<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Temporary page used by PlaceholderController until the real page exists. --%>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1><c:out value="${pageTitle}"/></h1>
      <p class="pn-muted">Placeholder until the real page is built.</p>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <div class="card">
    <div class="card-body pn-empty">
      <i class="bi bi-cone-striped"></i>
      <p class="mb-1"><strong><c:out value="${module}"/></strong> &middot; <c:out value="${owner}"/></p>
      <p class="mb-0">Build <code>WEB-INF/views/<c:out value="${jsp}"/></code> and remove this placeholder's mapping.</p>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
