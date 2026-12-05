<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Discrepancy cases"/>
<c:set var="activeMenu" value="cases"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/compliance/reconciliation">Reconciliation</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <form method="get" action="${ctx}/compliance/cases" class="d-flex gap-2 align-items-end mb-3">
    <div>
      <label for="status" class="form-label">Status</label>
      <select id="status" name="status" class="form-select">
        <option value="">All</option>
        <option value="OPEN" ${status eq 'OPEN' ? 'selected' : ''}>Open</option>
        <option value="RESOLVED" ${status eq 'RESOLVED' ? 'selected' : ''}>Resolved</option>
      </select>
    </div>
    <button class="btn btn-outline-secondary" type="submit">Filter</button>
    <a class="btn btn-outline-secondary" href="${ctx}/compliance/cases">Reset</a>
  </form>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Case</th><th scope="col">Run</th><th scope="col">Payout</th><th scope="col">Description</th><th scope="col">Status</th><th scope="col">Updated</th></tr></thead>
        <tbody>
          <c:forEach items="${cases}" var="item">
            <tr><td><a href="${ctx}/compliance/cases/${item.id}/edit">Case #${item.id}</a></td><td><a href="${ctx}/compliance/reconciliation/${item.runId}">Run #${item.runId}</a></td><td><c:out value="${item.payoutNo}"/></td><td><c:out value="${item.description}"/></td><td><pn:status value="${item.status}"/></td><td><pn:date value="${item.updatedAt}"/></td></tr>
          </c:forEach>
          <c:if test="${empty cases}">
            <tr><td colspan="6" class="pn-muted">No cases found. Open a reconciliation run to create a case.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
