<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Compliance reports"/>
<c:set var="activeMenu" value="reports"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>

  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <section class="card"><div class="card-body">
    <h2 class="h5">Monthly BNM-style report</h2>
    <p class="pn-muted">Review simulated payout, wallet, withdrawal and unclaimed-funds totals for a month.</p>
    <form method="get" action="${ctx}/compliance/reports/bnm" class="d-flex gap-2 align-items-end">
      <div><label for="month" class="form-label">Reporting month</label>
        <input type="month" class="form-control" id="month" name="month" value="${demoMonth}" max="${currentMonth}" required>
      </div>
      <button class="btn btn-primary" type="submit">View report</button>
    </form>
  </div></section>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
