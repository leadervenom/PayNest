<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Monthly BNM-style report"/>
<c:set var="activeMenu" value="reports"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>
    <div class="pn-page-actions"><div class="d-print-none d-flex gap-2 flex-wrap">
      <a class="btn btn-outline-secondary" href="${ctx}/compliance/reports">Reports</a>
      <button type="button" class="btn btn-outline-secondary" onclick="window.print()">Print</button>
      <a class="btn btn-primary" href="${ctx}/compliance/reports/bnm/export?month=${report.month}">Export CSV</a>
    </div></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <p><c:out value="${report.month}"/> &middot; Simulated Phase 1 figures</p>
  <h2 class="h5">Payouts by type</h2>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Type</th><th scope="col">Amount</th></tr></thead>
        <tbody>
          <c:forEach items="${report.payoutsByType}" var="line">
            <tr><td><c:out value="${line.key}"/></td><td><pn:money value="${line.value}"/></td></tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
  <h2 class="h5 mt-4">Wallet and funds summary</h2>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Metric</th><th scope="col">Amount</th></tr></thead>
        <tbody>
            <tr><td>Wallet float (available and held)</td><td><pn:money value="${report.walletFloat}"/></td></tr>
            <tr><td>Gross withdrawals</td><td><pn:money value="${report.withdrawals}"/></td></tr>
            <tr><td>Withdrawal reversals</td><td><pn:money value="${report.reversals}"/></td></tr>
            <tr><td>Outstanding unclaimed funds</td><td><pn:money value="${report.unclaimed}"/></td></tr>
        </tbody>
      </table>
    </div>
  </div>
  <p class="pn-muted mt-3">Payouts and withdrawals cover activity in the selected month. Wallet float and outstanding funds are calculated through the end of that month, or through today for the current month.</p>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
