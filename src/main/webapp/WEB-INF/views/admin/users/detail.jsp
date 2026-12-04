<%--
  User detail (M1, Member A).  GET /admin/users/{id}   - ADMIN only
  Controller: user/controller/AdminUserController.detail(...)
  Model: user (User). Lock/Unlock are small POST forms (a change must never be a plain link).
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${user.fullName}"/>
<c:set var="activeMenu" value="users"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/admin/users">Users</a> / <c:out value="${user.fullName}"/></nav>
  <div class="pn-page-header">
    <div>
      <h1><c:out value="${user.fullName}"/></h1>
      <p class="pn-muted"><c:out value="${user.role.label}"/> &middot; <pn:status value="${user.status}"/></p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-outline-secondary" href="${ctx}/admin/users/${user.id}/edit"><i class="bi bi-pencil me-1"></i>Edit</a>
      <c:choose>
        <c:when test="${user.status == 'LOCKED'}">
          <form method="post" action="${ctx}/admin/users/${user.id}/unlock">
            <button type="submit" class="btn btn-secondary"><i class="bi bi-unlock me-1"></i>Unlock</button>
          </form>
        </c:when>
        <%-- No lock button on your own account (the controller also refuses it) --%>
        <c:when test="${user.id != sessionScope.currentUser.id}">
          <form method="post" action="${ctx}/admin/users/${user.id}/lock">
            <button type="submit" class="btn btn-outline-danger"><i class="bi bi-lock me-1"></i>Lock account</button>
          </form>
        </c:when>
      </c:choose>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row">
    <div class="col-lg-7">
      <div class="card">
        <div class="card-body pn-review">
          <dl>
            <dt>User ID</dt>      <dd>${user.id}</dd>
            <dt>Email</dt>        <dd><c:out value="${user.email}"/></dd>
            <dt>Mobile</dt>       <dd><c:out value="${user.phone}"/></dd>
            <dt>NRIC</dt>         <dd><c:out value="${user.maskedNric}"/></dd>
            <dt>Role</dt>         <dd><c:out value="${user.role.label}"/></dd>
            <dt>Status</dt>       <dd><pn:status value="${user.status}"/></dd>
            <dt>Joined</dt>       <dd><pn:date value="${user.createdAt}"/></dd>
            <dt>Last login</dt>
            <dd>
              <c:choose>
                <c:when test="${not empty user.lastLoginAt}"><pn:date value="${user.lastLoginAt}"/></c:when>
                <c:otherwise><span class="pn-muted">Never</span></c:otherwise>
              </c:choose>
            </dd>
          </dl>
        </div>
      </div>
      <c:if test="${user.status == 'LOCKED'}">
        <p class="pn-muted mt-3"><i class="bi bi-info-circle me-1"></i>A locked user cannot log in until an admin unlocks the account.</p>
      </c:if>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
