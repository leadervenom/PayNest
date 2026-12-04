<%@ page contentType="text/html;charset=UTF-8" isErrorPage="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page not found"/>
<c:set var="bodyClass" value="pn-public"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<main class="pn-public-main">
  <div class="card pn-public-card shadow-sm">
    <div class="card-body p-4 p-md-5 text-center">
      <div class="display-4 fw-bold pn-error-code">404</div>
      <i class="bi bi-signpost-split pn-error-icon"></i>
      <h1 class="h4 fw-bold">Page not found</h1>
      <p class="pn-muted">The page or record you asked for does not exist.</p>
      <c:choose>
        <c:when test="${not empty sessionScope.currentUser}">
          <a class="btn btn-primary" href="${ctx}${sessionScope.currentUser.role.homePath}">
            <i class="bi bi-house"></i> Back to my dashboard</a>
        </c:when>
        <c:otherwise>
          <a class="btn btn-primary" href="${ctx}/login"><i class="bi bi-box-arrow-in-right"></i> Go to login</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
