<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Officer dashboard"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1>Officer dashboard</h1></div>
    <div class="pn-page-actions"><a class="btn btn-primary" href="${ctx}/officer/payouts/new">Create payout</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <div class="row g-3 mb-4">
    <div class="col-6 col-xl-3">
      <div class="card h-100"><div class="card-body">
        <div class="pn-kpi-label"><a href="${ctx}/officer/approvals">Awaiting approval</a></div>
        <div class="fs-3 fw-semibold">${awaitingApproval}</div>
      </div></div>
    </div>
    <div class="col-6 col-xl-3">
      <div class="card h-100"><div class="card-body">
        <div class="pn-kpi-label"><a href="${ctx}/officer/payouts?mine=true">Created by me</a></div>
        <div class="fs-3 fw-semibold">${createdByMe}</div>
      </div></div>
    </div>
    <div class="col-6 col-xl-3">
      <div class="card h-100"><div class="card-body">
        <div class="pn-kpi-label">Credited today</div>
        <div class="fs-3 fw-semibold">${creditedToday}</div>
      </div></div>
    </div>
    <div class="col-6 col-xl-3">
      <div class="card h-100"><div class="card-body">
        <div class="pn-kpi-label">Failed withdrawals</div>
        <div class="fs-3 fw-semibold">${failedWithdrawals}</div>
      </div></div>
    </div>
  </div>
  <div class="d-flex align-items-center justify-content-between mb-2">
    <h2 class="h5 mb-0">Recent payouts</h2>
    <a href="${ctx}/officer/payouts">View all payouts</a>
  </div>
  <c:set var="officerView" value="true"/>
  <%@ include file="/WEB-INF/views/payout/payout-table.jspf" %>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
