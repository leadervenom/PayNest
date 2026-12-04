<%--
  ============================================================================
  PAGE TEMPLATE: copy this file to start every logged-in page. Never mapped to a URL.
  1. Save as WEB-INF/views/<module>/<page-name>.jsp  (lower-case, hyphenated)
  2. Set pageTitle and activeMenu (the key from your role's sidebar file)
  3. Pick ONE sidebar include: customer / officer / admin (or sidebar.jspf for all-role pages)
  4. Build the content with cards, tables and forms; no <style> blocks (use paynest.css)
  Helpers:
    <pn:money value="${x.amount}"/>      RM 1,234.50
    <pn:date value="${x.createdAt}"/>    26 Oct 2026, 11:34 PM
    <pn:status value="${x.status}"/>     coloured status badge
  Links: always href="${ctx}/your/route"; never href="#"
  ============================================================================
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Create payout"/>
<c:set var="activeMenu" value="payouts"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/officer/payouts">Payouts</a> / New</nav>
  <div class="pn-page-header">
    <div>
      <h1>Create payout</h1>
      <p class="pn-muted">Record a claim, surrender, surplus, cashback or refund for approval.</p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-outline-secondary" href="${ctx}/officer/payouts">Back</a>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="card">
    <div class="card-body">
      <!-- page content: cards, forms, tables -->
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
