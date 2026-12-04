<%--
  Change password (M1, Member A).  GET/POST /profile/password   - all roles
  Controller: user/controller/ProfileController.changePassword(...)
  Model: passwordForm (ChangePasswordForm). form:password never re-fills a box after an error.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Change password"/>
<c:set var="activeMenu" value="profile"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/profile">My profile</a> / Change password</nav>
  <div class="pn-page-header">
    <div>
      <h1>Change password</h1>
      <p class="pn-muted">Enter your current password, then choose a new one.</p>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row">
    <div class="col-lg-6">
      <div class="card">
        <div class="card-body">
          <form:form method="post" action="${ctx}/profile/password" modelAttribute="passwordForm" novalidate="novalidate">
            <div class="mb-3">
              <form:label path="currentPassword" cssClass="form-label pn-required">Current password</form:label>
              <form:password path="currentPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"
                             autocomplete="current-password" required="required"/>
              <form:errors path="currentPassword" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="mb-3">
              <form:label path="newPassword" cssClass="form-label pn-required">New password</form:label>
              <form:password path="newPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"
                             autocomplete="new-password" required="required"/>
              <div class="form-text">At least 8 characters, different from your current password.</div>
              <form:errors path="newPassword" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="mb-3">
              <form:label path="confirmPassword" cssClass="form-label pn-required">Confirm new password</form:label>
              <form:password path="confirmPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"
                             autocomplete="new-password" required="required"/>
              <form:errors path="confirmPassword" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="pn-form-actions">
              <a class="btn btn-outline-secondary" href="${ctx}/profile">Cancel</a>
              <button type="submit" class="btn btn-primary">Change password</button>
            </div>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
