<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Payout approvals"/>
<c:set var="activeMenu" value="approvals"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1>Payout approvals</h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/officer/payouts">All payouts</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <p class="pn-muted">A different officer must review each payout.</p>
  <c:set var="officerView" value="true"/>
  <c:set var="approvalView" value="true"/>
  <%@ include file="/WEB-INF/views/payout/payout-table.jspf" %>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
