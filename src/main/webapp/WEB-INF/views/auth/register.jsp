<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%--
  Register (M1, Member A).  GET /register shows it; POST /register submits it.
  Controller: user/controller/AuthController.register(...)
  Form object: user/model/RegisterForm (the validation rules live there)
--%>
<c:set var="pageTitle" value="Register"/>
<c:set var="bodyClass" value="pn-public"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<main class="pn-public-main">
  <div class="pn-public-card pn-wide">
    <div class="text-center mb-4">
      <span class="pn-logo pn-logo-lg fs-3"><img class="pn-logo-img" src="${ctx}/img/logo.png" alt="">PayNest</span>
      <p class="pn-muted mt-2 mb-0">Register once to receive your Etiqa payouts instantly.</p>
    </div>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h1 class="h4 fw-bold mb-1">Create your PayNest account</h1>
        <p class="pn-muted mb-4">Use the NRIC and a policy number that Etiqa already has for you.</p>

        <%-- modelAttribute connects this form to the RegisterForm object the controller put in the Model --%>
        <form:form method="post" action="${ctx}/register" modelAttribute="registerForm" novalidate="novalidate">

          <div class="mb-3">
            <form:label path="fullName" cssClass="form-label pn-required">Full name</form:label>
            <form:input path="fullName" cssClass="form-control" cssErrorClass="form-control is-invalid"
                        autocomplete="name" required="required"/>
            <form:errors path="fullName" cssClass="pn-field-error" element="div"/>
          </div>

          <div class="row g-3 mb-3">
            <div class="col-md-6">
              <form:label path="nric" cssClass="form-label pn-required">NRIC number</form:label>
              <form:input path="nric" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          placeholder="720415-10-5566" required="required"/>
              <div class="form-text">As printed on your MyKad, with dashes.</div>
              <form:errors path="nric" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="col-md-6">
              <form:label path="policyNo" cssClass="form-label pn-required">Etiqa policy number</form:label>
              <form:input path="policyNo" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          placeholder="MT-20240123" required="required"/>
              <div class="form-text">Any policy you hold with Etiqa.</div>
              <form:errors path="policyNo" cssClass="pn-field-error" element="div"/>
            </div>
          </div>

          <div class="row g-3 mb-3">
            <div class="col-md-6">
              <form:label path="email" cssClass="form-label pn-required">Email</form:label>
              <form:input path="email" type="email" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          autocomplete="email" required="required"/>
              <form:errors path="email" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="col-md-6">
              <form:label path="phone" cssClass="form-label pn-required">Mobile number</form:label>
              <form:input path="phone" type="tel" cssClass="form-control" cssErrorClass="form-control is-invalid"
                          placeholder="012-345 6789" autocomplete="tel" required="required"/>
              <form:errors path="phone" cssClass="pn-field-error" element="div"/>
            </div>
          </div>

          <div class="row g-3 mb-3">
            <div class="col-md-6">
              <form:label path="password" cssClass="form-label pn-required">Password</form:label>
              <%-- form:password never re-fills the password after an error, on purpose --%>
              <form:password path="password" cssClass="form-control" cssErrorClass="form-control is-invalid"
                             autocomplete="new-password" required="required"/>
              <div class="form-text">At least 8 characters.</div>
              <form:errors path="password" cssClass="pn-field-error" element="div"/>
            </div>
            <div class="col-md-6">
              <form:label path="confirmPassword" cssClass="form-label pn-required">Confirm password</form:label>
              <form:password path="confirmPassword" cssClass="form-control" cssErrorClass="form-control is-invalid"
                             autocomplete="new-password" required="required"/>
              <form:errors path="confirmPassword" cssClass="pn-field-error" element="div"/>
            </div>
          </div>

          <div class="pn-form-actions">
            <a class="btn btn-outline-secondary" href="${ctx}/login">Back to login</a>
            <button type="submit" class="btn btn-primary">Create account</button>
          </div>
        </form:form>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
