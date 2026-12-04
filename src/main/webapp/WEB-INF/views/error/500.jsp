<%@ page contentType="text/html;charset=UTF-8" isErrorPage="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Something went wrong"/>
<c:set var="bodyClass" value="pn-public"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<main class="pn-public-main">
  <div class="card pn-public-card shadow-sm">
    <div class="card-body p-4 p-md-5 text-center">
      <div class="display-4 fw-bold pn-error-code">500</div>
      <i class="bi bi-exclamation-octagon pn-error-icon"></i>
      <h1 class="h4 fw-bold">Something went wrong</h1>
      <p class="pn-muted">We could not finish that request. Please try again; no money was moved.</p>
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
