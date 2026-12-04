<%--
  My profile (M1, Member A).  GET/POST /profile   - all roles
  Controller: user/controller/ProfileController
  Model:  user        = the saved User (read-only details on the left)
          profileForm = the editable boxes (name, phone)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My profile"/>
<c:set var="activeMenu" value="profile"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1>My profile</h1>
      <p class="pn-muted">Your account details. Contact Etiqa if your email or NRIC is wrong.</p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-outline-secondary" href="${ctx}/profile/password"><i class="bi bi-key me-1"></i>Change password</a>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row g-4">
    <%-- Left: details that cannot be edited here --%>
    <div class="col-lg-5">
      <div class="card h-100">
        <div class="card-body pn-review">
          <h2 class="h6 fw-bold mb-3">Account</h2>
          <dl>
            <dt>Email</dt>        <dd><c:out value="${user.email}"/></dd>
            <%-- maskedNric calls User.getMaskedNric(): only the last 4 digits are shown (BR-13) --%>
            <dt>NRIC</dt>         <dd><c:out value="${user.maskedNric}"/></dd>
            <dt>Role</dt>         <dd><c:out value="${user.role.label}"/></dd>
            <dt>Status</dt>       <dd><pn:status value="${user.status}"/></dd>
            <dt>Member since</dt> <dd><pn:date value="${user.createdAt}"/></dd>
            <dt>Last login</dt>
            <dd>
              <c:choose>
                <c:when test="${not empty user.lastLoginAt}"><pn:date value="${user.lastLoginAt}"/></c:when>
                <c:otherwise><span class="pn-muted">-</span></c:otherwise>
              </c:choose>
            </dd>
          </dl>
        </div>
      </div>
    </div>

    <%-- Right: the editable form --%>
    <div class="col-lg-7">
      <div class="card h-100">
        <div class="card-body">
          <h2 class="h6 fw-bold mb-3">Personal details</h2>
          <form:form method="post" action="${ctx}/profile" modelAttribute="profileForm" novalidate="novalidate">
            <div class="mb-3">
              <form:label path="fullName" cssClass="form-label pn-required">Full name</form:label>
              <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          autocomplete="name" required="required"/>
              <form:errors path="fullName" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="mb-3">
              <form:label path="phone" cssClass="form-label pn-required">Mobile number</form:label>
              <form:input path="phone" type="tel" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          placeholder="012-345 6789" autocomplete="tel" required="required"/>
              <form:errors path="phone" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="pn-form-actions">
              <a class="btn btn-outline-secondary" href="${ctx}/profile">Cancel</a>
              <button type="submit" class="btn btn-primary">Save changes</button>
            </div>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
