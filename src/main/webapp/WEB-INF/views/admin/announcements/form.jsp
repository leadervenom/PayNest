<%--
  New / Edit announcement (M7, Member A).  ADMIN only
    GET/POST /admin/announcements/new           (announcementForm.id is empty)
    GET/POST /admin/announcements/{id}/edit     (drafts only)
  Controller: notification/controller/AnnouncementController
  Two submit buttons share name="action": "draft" saves, "publish" saves and sends it now.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isNew" value="${announcementForm['new']}"/>
<c:set var="pageTitle" value="${isNew ? 'New announcement' : 'Edit announcement'}"/>
<c:set var="activeMenu" value="announcements"/>
<c:set var="formAction" value="${isNew ? '/admin/announcements/new' : '/admin/announcements/' += announcementForm.id += '/edit'}"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/admin/announcements">Announcements</a> / ${pageTitle}</nav>
  <div class="pn-page-header">
    <div>
      <h1>${pageTitle}</h1>
      <p class="pn-muted">Save it as a draft to check later, or publish it now. Published announcements can't be changed.</p>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row">
    <div class="col-lg-8">
      <div class="card">
        <div class="card-body">
          <form:form method="post" action="${ctx}${formAction}" modelAttribute="announcementForm" novalidate="novalidate">
            <div class="mb-3">
              <form:label path="title" cssClass="form-label pn-required">Title</form:label>
              <form:input path="title" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="120" required="required"/>
              <form:errors path="title" cssClass="pn-field-error" element="div"/>
            </div>

            <div class="mb-3">
              <form:label path="audience" cssClass="form-label pn-required">Send to</form:label>
              <form:select path="audience" cssClass="form-select" cssErrorClass="form-select is-invalid">
                <form:option value="ALL">Everyone</form:option>
                <form:option value="CUSTOMERS">Customers</form:option>
                <form:option value="STAFF">Staff (officers and admins)</form:option>
              </form:select>
              <div class="form-text">Locked accounts and customers who turned announcements off don't receive it.</div>
              <form:errors path="audience" cssClass="pn-field-error" element="div"/>
            </div>

            <div class="mb-3">
              <form:label path="message" cssClass="form-label pn-required">Message</form:label>
              <form:textarea path="message" rows="6" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="1000" required="required"/>
              <form:errors path="message" cssClass="pn-field-error" element="div"/>
            </div>

            <div class="pn-form-actions">
              <a class="btn btn-outline-secondary" href="${ctx}/admin/announcements">Cancel</a>
              <button type="submit" name="action" value="draft" class="btn btn-secondary">Save draft</button>
              <button type="submit" name="action" value="publish" class="btn btn-primary"><i class="bi bi-send me-1"></i>Publish now</button>
            </div>
          </form:form>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
