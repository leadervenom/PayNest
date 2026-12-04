<%--
  Users list (M1, Member A).  GET /admin/users?q=&role=&status=   - ADMIN only
  Controller: user/controller/AdminUserController.list(...)
  Model: users (filtered List<User>), q / role / status (the current filters), roles (Role[] for the dropdown)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Users"/>
<c:set var="activeMenu" value="users"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1>Users</h1>
      <p class="pn-muted">Customers, operations officers and compliance admins.</p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-primary" href="${ctx}/admin/users/new"><i class="bi bi-person-plus me-1"></i>New user</a>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <%-- method="get": the filters go into the URL (?q=...&role=...), so a filtered list can be bookmarked --%>
  <form class="pn-table-tools" method="get" action="${ctx}/admin/users">
    <input type="search" class="form-control w-auto" name="q" value="<c:out value='${q}'/>"
           placeholder="Name, email or last 4 NRIC digits" aria-label="Search users">
    <select class="form-select w-auto" name="role" aria-label="Role">
      <option value="">All roles</option>
      <c:forEach var="r" items="${roles}">
        <%-- 'selected' keeps the dropdown on the role that is being filtered --%>
        <option value="${r}" ${r == role ? 'selected' : ''}><c:out value="${r.label}"/></option>
      </c:forEach>
    </select>
    <select class="form-select w-auto" name="status" aria-label="Status">
      <option value="">All statuses</option>
      <option value="ACTIVE" ${status == 'ACTIVE' ? 'selected' : ''}>Active</option>
      <option value="LOCKED" ${status == 'LOCKED' ? 'selected' : ''}>Locked</option>
    </select>
    <button type="submit" class="btn btn-secondary"><i class="bi bi-search me-1"></i>Filter</button>
    <c:if test="${not empty q or not empty role or not empty status}">
      <a class="btn btn-outline-secondary" href="${ctx}/admin/users">Clear</a>
    </c:if>
  </form>

  <div class="card">
    <c:choose>
      <c:when test="${empty users}">
        <div class="pn-empty">
          <i class="bi bi-people"></i>
          No users match these filters.
        </div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table pn-table">
            <thead>
              <tr><th>Name</th><th>Email</th><th>NRIC</th><th>Role</th><th>Status</th><th>Last login</th><th></th></tr>
            </thead>
            <tbody>
              <c:forEach var="u" items="${users}">
                <tr>
                  <td><a href="${ctx}/admin/users/${u.id}"><c:out value="${u.fullName}"/></a></td>
                  <td><c:out value="${u.email}"/></td>
                  <td><c:out value="${u.maskedNric}"/></td>
                  <td><c:out value="${u.role.label}"/></td>
                  <td><pn:status value="${u.status}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${not empty u.lastLoginAt}"><pn:date value="${u.lastLoginAt}"/></c:when>
                      <c:otherwise><span class="pn-muted">Never</span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-end"><a href="${ctx}/admin/users/${u.id}/edit">Edit</a></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
        <div class="card-footer pn-muted">${users.size()} user(s)</div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
