<%--
  Admin dashboard (M1, Member A).  GET /admin/dashboard   - ADMIN only
  Controller: user/controller/AdminUserController.dashboard(...)
  Model: totalUsers, customerCount, officerCount, adminCount, lockedCount, newestUsers (List<User>)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin dashboard"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1>Admin dashboard</h1>
      <p class="pn-muted">Who has access to PayNest, at a glance.</p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-primary" href="${ctx}/admin/users/new"><i class="bi bi-person-plus me-1"></i>New user</a>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <%-- KPI cards: each one opens the users list already filtered (role=... / status=...) --%>
  <div class="row g-3 mb-4">
    <div class="col-6 col-md-4 col-xl">
      <div class="card pn-kpi h-100"><div class="card-body">
        <a href="${ctx}/admin/users">
          <div class="pn-kpi-label">All users</div>
          <div class="pn-kpi-value">${totalUsers}</div>
        </a>
      </div></div>
    </div>
    <div class="col-6 col-md-4 col-xl">
      <div class="card pn-kpi h-100"><div class="card-body">
        <a href="${ctx}/admin/users?role=CUSTOMER">
          <div class="pn-kpi-label">Customers</div>
          <div class="pn-kpi-value">${customerCount}</div>
        </a>
      </div></div>
    </div>
    <div class="col-6 col-md-4 col-xl">
      <div class="card pn-kpi h-100"><div class="card-body">
        <a href="${ctx}/admin/users?role=OFFICER">
          <div class="pn-kpi-label">Operations officers</div>
          <div class="pn-kpi-value">${officerCount}</div>
        </a>
      </div></div>
    </div>
    <div class="col-6 col-md-4 col-xl">
      <div class="card pn-kpi h-100"><div class="card-body">
        <a href="${ctx}/admin/users?role=ADMIN">
          <div class="pn-kpi-label">Compliance admins</div>
          <div class="pn-kpi-value">${adminCount}</div>
        </a>
      </div></div>
    </div>
    <div class="col-6 col-md-4 col-xl">
      <div class="card pn-kpi h-100"><div class="card-body">
        <a href="${ctx}/admin/users?status=LOCKED">
          <div class="pn-kpi-label">Locked accounts</div>
          <div class="pn-kpi-value">${lockedCount}</div>
        </a>
      </div></div>
    </div>
  </div>

  <div class="card">
    <div class="card-header d-flex justify-content-between align-items-center">
      <span>Newest users</span>
      <a href="${ctx}/admin/users">View all users</a>
    </div>
    <div class="table-responsive">
      <table class="table pn-table">
        <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Joined</th></tr></thead>
        <tbody>
          <%-- c:forEach repeats the row once for every User in the newestUsers list --%>
          <c:forEach var="u" items="${newestUsers}">
            <tr>
              <td><a href="${ctx}/admin/users/${u.id}"><c:out value="${u.fullName}"/></a></td>
              <td><c:out value="${u.email}"/></td>
              <td><c:out value="${u.role.label}"/></td>
              <td><pn:status value="${u.status}"/></td>
              <td><pn:date value="${u.createdAt}"/></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
