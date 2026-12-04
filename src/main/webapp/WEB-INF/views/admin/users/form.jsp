<%--
  New user / Edit user (M1, Member A).  ADMIN only
    GET/POST /admin/users/new          (userForm.id is empty)
    GET/POST /admin/users/{id}/edit    (userForm.id is set)
  Controller: user/controller/AdminUserController.create(...) / update(...)
  Model: userForm (UserForm), roles (Role[] for the dropdown)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- userForm['new'] calls UserForm.isNew(): true when there is no id yet --%>
<c:set var="isNew" value="${userForm['new']}"/>
<c:set var="pageTitle" value="${isNew ? 'New user' : 'Edit user'}"/>
<c:set var="activeMenu" value="users"/>
<%-- In EL, += joins text: '/admin/users/' += 3 += '/edit' gives /admin/users/3/edit --%>
<c:set var="formAction" value="${isNew ? '/admin/users/new' : '/admin/users/' += userForm.id += '/edit'}"/>
<c:set var="backUrl" value="${isNew ? '/admin/users' : '/admin/users/' += userForm.id}"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/admin/users">Users</a> / ${pageTitle}</nav>
  <div class="pn-page-header">
    <div>
      <h1>${pageTitle}</h1>
      <p class="pn-muted">
        <c:choose>
          <c:when test="${isNew}">Create an account for staff. Customers normally register themselves.</c:when>
          <c:otherwise>Change this user's details or role. Use Lock on the user page to block access.</c:otherwise>
        </c:choose>
      </p>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row">
    <div class="col-lg-8">
      <div class="card">
        <div class="card-body">
          <form:form method="post" action="${ctx}${formAction}" modelAttribute="userForm" novalidate="novalidate">

            <div class="mb-3">
              <form:label path="role" cssClass="form-label pn-required">Role</form:label>
              <%-- form:options writes one <option> per Role; value = CUSTOMER/OFFICER/ADMIN, text = getLabel() --%>
              <form:select path="role" cssClass="form-select" cssErrorClass="form-select is-invalid">
                <form:options items="${roles}" itemLabel="label"/>
              </form:select>
              <form:errors path="role" cssClass="pn-field-error" element="div"/>
            </div>

            <div class="mb-3">
              <form:label path="fullName" cssClass="form-label pn-required">Full name</form:label>
              <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control is-invalid" required="required"/>
              <form:errors path="fullName" cssClass="pn-field-error" element="div"/>
            </div>

            <div class="row g-3 mb-3">
              <div class="col-md-6">
                <form:label path="email" cssClass="form-label pn-required">Email</form:label>
                <form:input path="email" type="email" cssClass="form-control" cssErrorClass="form-control is-invalid" required="required"/>
                <form:errors path="email" cssClass="pn-field-error" element="div"/>
              </div>
              <div class="col-md-6">
                <form:label path="phone" cssClass="form-label pn-required">Mobile number</form:label>
                <form:input path="phone" type="tel" cssClass="form-control" cssErrorClass="form-control is-invalid"
                            placeholder="012-345 6789" required="required"/>
                <form:errors path="phone" cssClass="pn-field-error" element="div"/>
              </div>
            </div>

            <div class="mb-3">
              <form:label path="nric" cssClass="form-label pn-required">NRIC number</form:label>
              <form:input path="nric" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          placeholder="720415-10-5566" required="required"/>
              <form:errors path="nric" cssClass="pn-field-error" element="div"/>
            </div>

            <%-- Only new users get a starting password; existing users change their own on the Profile page --%>
            <c:if test="${isNew}">
              <div class="mb-3">
                <form:label path="password" cssClass="form-label pn-required">Starting password</form:label>
                <form:password path="password" cssClass="form-control" cssErrorClass="form-control is-invalid"
                               autocomplete="new-password" required="required"/>
                <div class="form-text">At least 8 characters. Give it to the user privately; they can change it on their profile.</div>
                <form:errors path="password" cssClass="pn-field-error" element="div"/>
              </div>
            </c:if>

            <div class="pn-form-actions">
              <a class="btn btn-outline-secondary" href="${ctx}${backUrl}">Cancel</a>
              <button type="submit" class="btn btn-primary">${isNew ? 'Create user' : 'Save changes'}</button>
            </div>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
