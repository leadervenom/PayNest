<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty no ? 'Create payout' : 'Edit payout'}"/>
<c:set var="activeMenu" value="payouts"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1>${pageTitle}</h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/officer/payouts">All payouts</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <c:choose>
    <c:when test="${empty no}"><c:set var="formPath" value="/officer/payouts/new"/></c:when>
    <c:otherwise><c:set var="formPath" value="/officer/payouts/${no}/edit"/></c:otherwise>
  </c:choose>
  <div class="card"><div class="card-body">
    <form method="get" action="${ctx}${formPath}" class="mb-3">
      <label class="form-label" for="policyLookup">Policy number</label>
      <div class="input-group">
        <input class="form-control" id="policyLookup" name="policyNumber" value='<c:out value="${policyNumber}"/>' maxlength="40" required aria-describedby="policyHint">
        <button type="submit" class="btn btn-outline-secondary">Look up policy</button>
      </div>
      <div class="form-text" id="policyHint">Demo policies: PN-POL-000001 and PN-POL-000002.</div>
    </form>
    <c:choose>
      <c:when test="${not empty policy}">
        <dl class="row mb-3">
          <dt class="col-sm-4">Customer</dt><dd class="col-sm-8"><c:out value="${policy.customerName}"/></dd>
          <dt class="col-sm-4">NRIC</dt><dd class="col-sm-8"><c:out value="${policy.maskedNric}"/></dd>
        </dl>
        <form method="post" action="${ctx}${formPath}">
          <input type="hidden" name="policyNumber" value="${policy.number}">
          <div class="row g-3 mb-3">
            <div class="col-md-4">
              <label class="form-label" for="type">Payout type</label>
      <select class="form-select" id="type" name="type" required>
        <option value="">Select</option>
        <c:forEach var="option" items="${types}">
          <option value="${option}" ${option.name() eq fields.type ? 'selected' : ''}><c:out value="${option}"/></option>
        </c:forEach>
      </select>
            </div>
            <div class="col-md-4">
              <label class="form-label" for="amount">Amount (RM)</label>
              <input class="form-control" type="number" id="amount" name="amount" min="0.01" max="9999999999.99" step="0.01" value='<c:out value="${fields.amount}"/>' required>
            </div>
            <div class="col-md-4">
              <label class="form-label" for="channel">Channel</label>
      <select class="form-select" id="channel" name="channel" required>
        <option value="">Select</option>
        <c:forEach var="option" items="${channels}">
          <option value="${option}" ${option.name() eq fields.channel ? 'selected' : ''}><c:out value="${option}"/></option>
        </c:forEach>
      </select>
            </div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="remarks">Remarks</label>
            <textarea class="form-control" id="remarks" name="remarks" rows="3" maxlength="500"><c:out value="${fields.remarks}"/></textarea>
          </div>
          <button class="btn btn-primary" type="submit">${empty no ? 'Submit for approval' : 'Save changes'}</button>
        </form>
      </c:when>
      <c:when test="${not empty policyNumber}">
        <p class="text-danger mb-0" role="alert">No customer found for that policy number.</p>
      </c:when>
    </c:choose>
  </div></div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
