<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reconciliation run ${run.id}"/>
<c:set var="activeMenu" value="reconciliation"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/compliance/reconciliation">History</a> <a class="btn btn-outline-secondary" href="${ctx}/compliance/cases">Cases</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <p class="pn-muted"><pn:date value="${run.runAt}"/></p>
  <div class="card mb-3"><div class="card-body">
    <dl class="row mb-0">
      <dt class="col-sm-4">Expected payout credits</dt><dd class="col-sm-8">${run.expectedCount} &middot; <pn:money value="${run.expectedTotal}"/></dd>
      <dt class="col-sm-4">Wallet ledger credits</dt><dd class="col-sm-8">${run.transactionCount} &middot; <pn:money value="${run.ledgerTotal}"/></dd>
    </dl>
  </div></div>
  <div class="d-flex justify-content-between mb-2">
    <h2 class="h5">Discrepancies (${run.mismatches.size()})</h2>
    <c:if test="${not empty run.mismatches}"><a class="btn btn-outline-secondary" href="${ctx}/compliance/cases/new?runId=${run.id}">Create case</a></c:if>
  </div>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Payout reference</th><th scope="col">Issue</th><th scope="col">Expected</th><th scope="col">Actual</th></tr></thead>
        <tbody>
          <c:forEach items="${run.mismatches}" var="m">
            <tr><td><c:out value="${m.payoutNo}"/></td><td><c:out value="${m.issue}"/></td><td><pn:money value="${m.expected}"/></td><td><pn:money value="${m.actual}"/></td></tr>
          </c:forEach>
          <c:if test="${empty run.mismatches}">
            <tr><td colspan="4" class="pn-muted">No discrepancies found.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
  <c:if test="${not empty relatedCases}">
    <h2 class="h5 mt-4">Related cases</h2>
    <ul><c:forEach items="${relatedCases}" var="item">
      <li><a href="${ctx}/compliance/cases/${item.id}/edit">Case #${item.id}</a> &middot; <c:out value="${item.payoutNo}"/> &middot; <pn:status value="${item.status}"/></li>
    </c:forEach></ul>
  </c:if>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
