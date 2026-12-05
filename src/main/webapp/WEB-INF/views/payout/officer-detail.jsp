<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Payout details"/>
<c:set var="activeMenu" value="payouts"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1>Payout details</h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/officer/payouts">All payouts</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <section class="card mb-3">
    <div class="card-body">
      <div class="d-flex justify-content-between align-items-start mb-3">
        <h2 class="h5 mb-0"><c:out value="${payout.no}"/></h2>
        <pn:status value="${payout.status}"/>
      </div>
      <dl class="row mb-0">
        <dt class="col-sm-4">Policy number</dt><dd class="col-sm-8"><c:out value="${payout.policy.number}"/></dd>
        <dt class="col-sm-4">Customer</dt><dd class="col-sm-8"><c:out value="${payout.policy.customerName}"/> (<c:out value="${payout.policy.maskedNric}"/>)</dd>
        <dt class="col-sm-4">Requested channel</dt><dd class="col-sm-8"><c:out value="${payout.channel}"/></dd>
        <dt class="col-sm-4">Remarks</dt><dd class="col-sm-8"><c:out value="${payout.remarks}" default="None"/></dd>
        <dt class="col-sm-4">Type</dt><dd class="col-sm-8"><c:out value="${payout.type}"/></dd>
        <dt class="col-sm-4">Amount</dt><dd class="col-sm-8"><pn:money value="${payout.amount}"/></dd>
        <c:if test="${not empty payout.reference}">
          <dt class="col-sm-4">Transaction reference</dt><dd class="col-sm-8"><c:out value="${payout.reference}"/></dd>
        </c:if>
        <c:if test="${not empty payout.rejectionReason}">
          <dt class="col-sm-4">Rejection reason</dt><dd class="col-sm-8"><c:out value="${payout.rejectionReason}"/></dd>
        </c:if>
      </dl>
      <c:if test="${payout.status.name() eq 'SENT_TO_BANK'}">
        <p class="mb-0">Bank transfer simulated.<c:if test="${payout.channel.name() eq 'WALLET'}"> The payout would exceed the wallet holding limit.</c:if></p>
      </c:if>
    </div>
  </section>
  <section class="card mb-3">
    <div class="card-body">
      <h2 class="h5 mb-3">Payout timeline</h2>
      <ol class="pn-timeline">
        <li class="done">Submitted<br><pn:date value="${payout.createdAt}"/></li>
        <c:choose>
          <c:when test="${empty payout.decidedAt}"><li>Awaiting approval</li></c:when>
          <c:otherwise>
            <li class="${payout.status.name() eq 'REJECTED' ? 'failed' : 'done'}">
              <pn:status value="${payout.status}"/><br><pn:date value="${payout.decidedAt}"/>
            </li>
          </c:otherwise>
        </c:choose>
      </ol>
    </div>
  </section>
  <c:if test="${canEdit}">
    <a class="btn btn-primary" href="${ctx}/officer/payouts/${payout.no}/edit">Edit payout</a>
    <p class="pn-muted mt-2">A different officer must review this payout.</p>
  </c:if>
  <c:if test="${canReview}">
    <div class="card"><div class="card-body">
      <h2 class="h5">Review payout</h2>
      <form method="post" action="${ctx}/officer/payouts/${payout.no}/approve" class="mb-3">
        <button class="btn btn-primary" type="submit">Approve payout</button>
      </form>
      <form method="post" action="${ctx}/officer/payouts/${payout.no}/reject">
        <label for="reason" class="form-label">Rejection reason</label>
        <textarea class="form-control mb-2" id="reason" name="reason" rows="2" maxlength="500" required></textarea>
        <button class="btn btn-outline-danger" type="submit">Reject payout</button>
      </form>
    </div></div>
  </c:if>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
