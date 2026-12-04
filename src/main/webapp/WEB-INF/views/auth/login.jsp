<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Login page (M1, Member A). Public layout: one centred card. --%>
<c:set var="pageTitle" value="Log in"/>
<c:set var="bodyClass" value="pn-public"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<main class="pn-public-main">
  <div class="pn-public-card">
    <div class="text-center mb-4">
      <span class="pn-logo pn-logo-lg fs-3"><img class="pn-logo-img" src="${ctx}/img/logo.png" alt="">PayNest</span>
      <p class="pn-muted mt-2 mb-0">Where your Etiqa payouts land.</p>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h1 class="h4 fw-bold mb-3">Log in</h1>
        <form method="post" action="${ctx}/login" novalidate>
          <div class="mb-3">
            <label for="email" class="form-label pn-required">Email</label>
            <input type="email" class="form-control form-control-lg" id="email" name="email"
                   value="<c:out value='${email}'/>" required autocomplete="username" autofocus>
          </div>
          <div class="mb-3">
            <label for="password" class="form-label pn-required">Password</label>
            <input type="password" class="form-control form-control-lg" id="password" name="password"
                   required autocomplete="current-password">
            <div class="form-text">After 5 wrong attempts your account is locked for your safety.</div>
          </div>
          <div class="d-flex justify-content-between align-items-center mb-3">
            <a href="${ctx}/forgot-password" class="small">Forgot password?</a>
          </div>
          <button type="submit" class="btn btn-primary btn-lg w-100">Log in</button>
        </form>
        <hr class="my-4">
        <p class="text-center mb-0">Got a payout notice from Etiqa?
          <a href="${ctx}/register">Register with your NRIC and policy number</a></p>
      </div>
    </div>

    <div class="card mt-3 border-warning">
      <div class="card-body p-3">
        <div class="small fw-semibold mb-2"><i class="bi bi-info-circle"></i> Demo accounts (Phase 1)</div>
        <form method="post" action="${ctx}/demo-login" class="d-grid gap-2">
          <c:forEach var="u" items="${demoUsers}">
            <button type="submit" name="email" value="${u.email}"
                    class="btn btn-outline-secondary btn-sm d-flex justify-content-between align-items-center">
              <span><c:out value="${u.fullName}"/></span>
              <span class="pn-role-badge">${u.role.label}</span>
            </button>
          </c:forEach>
        </form>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
