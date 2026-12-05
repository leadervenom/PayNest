<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${empty record ? 'New discrepancy case' : 'Discrepancy case'}"/>
<c:set var="activeMenu" value="cases"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>
    <div class="pn-page-actions"><a class="btn btn-outline-secondary" href="${ctx}/compliance/cases">All cases</a> <a class="btn btn-outline-secondary" href="${ctx}/compliance/reconciliation/${run.id}">Back to run</a></div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <section class="card"><div class="card-body">
    <c:if test="${not empty record}">
      <p>Case #${record.id} &middot; <c:out value="${record.payoutNo}"/> &middot; <pn:status value="${record.status}"/></p>
    </c:if>
    <c:choose>
      <c:when test="${not empty record and record.status eq 'RESOLVED'}">
        <dl class="mb-0"><dt>Description</dt><dd><c:out value="${record.description}"/></dd>
          <dt>Resolution</dt><dd><c:out value="${record.resolution}"/></dd><dt>Resolved</dt><dd><pn:date value="${record.updatedAt}"/></dd></dl>
      </c:when>
      <c:when test="${empty record and empty available}">
        <p class="mb-0">All discrepancies for this run already have cases, or the run has no discrepancies.</p>
      </c:when>
      <c:otherwise>
        <c:set var="casePath" value="new"/>
        <c:if test="${not empty record}"><c:set var="casePath" value="${record.id}/edit"/></c:if>
        <form method="post" action="${ctx}/compliance/cases/${casePath}">
          <c:if test="${empty record}">
            <input type="hidden" name="runId" value="${run.id}">
            <div class="mb-3">
              <label class="form-label" for="payoutNo">Payout discrepancy</label>
              <select class="form-select" id="payoutNo" name="payoutNo" required>
                <option value="">Select a payout</option>
                <c:forEach items="${available}" var="no">
                  <option value="<c:out value="${no}"/>" ${no eq payoutNo ? 'selected' : ''}><c:out value="${no}"/></option>
                </c:forEach>
              </select>
            </div>
          </c:if>
          <div class="mb-3">
            <label class="form-label" for="description">Description</label>
            <textarea class="form-control" id="description" name="description" rows="4" maxlength="500" required><c:out value="${enteredDescription ne null ? enteredDescription : record.description}"/></textarea>
          </div>
          <c:if test="${not empty record}">
            <div class="mb-3">
              <label class="form-label" for="resolution">Resolution notes</label>
              <textarea class="form-control" id="resolution" name="resolution" rows="3" maxlength="500" aria-describedby="resolutionHelp"><c:out value="${enteredResolution}"/></textarea>
              <div class="form-text" id="resolutionHelp">Required when resolving a case.</div>
            </div>
          </c:if>
          <button type="submit" class="btn btn-primary">${empty record ? 'Open case' : 'Save changes'}</button>
          <c:if test="${not empty record}">
            <button type="submit" class="btn btn-outline-secondary" name="resolve" value="true">Resolve case</button>
          </c:if>
        </form>
      </c:otherwise>
    </c:choose>
  </div></section>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
