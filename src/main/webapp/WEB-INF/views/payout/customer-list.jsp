<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Payouts"/>
<c:set var="activeMenu" value="payouts"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
<main class="pn-content">
  <c:set var="officerView" value="false"/>
  <c:set var="listPath" value="/payouts"/>
  <div class="pn-page-header">
    <div><h1>My Payouts</h1></div>

  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <%@ include file="/WEB-INF/views/payout/filters.jspf" %>
  <%@ include file="/WEB-INF/views/payout/payout-table.jspf" %>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
