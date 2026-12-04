<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Forgot password (M1, Member A).  GET/POST /forgot-password
  Controller: user/controller/AuthController.forgotPassword(...)
  Phase 1: no real email is sent; the login page shows a "simulated" message.
--%>
<c:set var="pageTitle" value="Forgot password"/>
<c:set var="bodyClass" value="pn-public"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<main class="pn-public-main">
  <div class="pn-public-card">
    <div class="text-center mb-4">
      <span class="pn-logo pn-logo-lg fs-3"><img class="pn-logo-img" src="${ctx}/img/logo.png" alt="">PayNest</span>
    </div>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h1 class="h4 fw-bold mb-1">Forgot your password?</h1>
        <p class="pn-muted mb-4">Enter the email you registered with and we'll send you a link to reset it.</p>

        <form method="post" action="${ctx}/forgot-password">
          <div class="mb-3">
            <label for="email" class="form-label pn-required">Email</label>
            <input type="email" class="form-control form-control-lg" id="email" name="email"
                   required autocomplete="email" autofocus>
          </div>
          <div class="pn-form-actions">
            <a class="btn btn-outline-secondary" href="${ctx}/login">Back to login</a>
            <button type="submit" class="btn btn-primary">Send reset link</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
