<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Payouts"/>
<c:set var="activeMenu" value="payouts"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <c:set var="officerView" value="true"/>
  <c:set var="listPath" value="/officer/payouts"/>
  <div class="pn-page-header">
    <div><h1>Payouts</h1></div>
    <div class="pn-page-actions"><a class="btn btn-primary" href="${ctx}/officer/payouts/new">Create payout</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <%@ include file="/WEB-INF/views/payout/filters.jspf" %>
  <%@ include file="/WEB-INF/views/payout/payout-table.jspf" %>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
