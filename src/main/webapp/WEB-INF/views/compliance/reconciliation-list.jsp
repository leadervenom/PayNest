<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Reconciliation"/>
<c:set var="activeMenu" value="reconciliation"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/compliance/cases">Cases</a> <form method="post" action="${ctx}/compliance/reconciliation/run">
        <button type="submit" class="btn btn-primary">Run Today</button>
      </form></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <p class="pn-muted">Each run compares expected payout credits with the wallet ledger through the run time.</p>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Run</th><th scope="col">Run time</th><th scope="col">Expected payouts</th><th scope="col">Wallet credits</th><th scope="col">Expected total</th><th scope="col">Ledger total</th><th scope="col">Mismatches</th></tr></thead>
        <tbody>
          <c:forEach items="${runs}" var="r">
            <tr><td><a href="${ctx}/compliance/reconciliation/${r.id}">Run #${r.id}</a></td><td><pn:date value="${r.runAt}"/></td><td>${r.expectedCount}</td><td>${r.transactionCount}</td><td><pn:money value="${r.expectedTotal}"/></td><td><pn:money value="${r.ledgerTotal}"/></td><td>${r.mismatches.size()}</td></tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
