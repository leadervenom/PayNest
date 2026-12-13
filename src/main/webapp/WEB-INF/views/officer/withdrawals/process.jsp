<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Process withdrawal"/>
<c:set var="activeMenu" value="withdrawals"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>

<main class="pn-content">
    <nav class="pn-breadcrumb"><a href="${ctx}/officer/withdrawals">Withdrawals queue</a> / <c:out value="${withdrawal.withdrawalNo}"/></nav>
    <div class="pn-page-header">
        <div><h1>Process withdrawal</h1></div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row">
        <div class="col-lg-8">
            <div class="card mb-4">
                <div class="card-body">
                    <dl class="row">
                        <dt class="col-sm-5">Reference</dt><dd class="col-sm-7"><c:out value="${withdrawal.withdrawalNo}"/></dd>
                        <dt class="col-sm-5">Customer</dt><dd class="col-sm-7"><c:out value="${customerName}"/></dd>
                        <dt class="col-sm-5">Requested on</dt><dd class="col-sm-7"><pn:date value="${withdrawal.requestedAt}"/></dd>
                        <dt class="col-sm-5">Bank account</dt><dd class="col-sm-7"><c:choose><c:when test="${not empty account}"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/></c:when><c:otherwise>Bank account no longer saved</c:otherwise></c:choose></dd>
                        <c:if test="${not empty account}"><dt class="col-sm-5">Account holder</dt><dd class="col-sm-7"><c:out value="${account.holderName}"/></dd></c:if>
                        <dt class="col-sm-5">Amount</dt><dd class="col-sm-7"><pn:money value="${withdrawal.amount}"/></dd>
                        <dt class="col-sm-5">Status</dt><dd class="col-sm-7"><pn:status value="${withdrawal.status}"/></dd>
                        <c:if test="${not empty withdrawal.gatewayRef}"><dt class="col-sm-5">Bank reference</dt><dd class="col-sm-7"><c:out value="${withdrawal.gatewayRef}"/></dd></c:if>
                        <c:if test="${not empty withdrawal.processedAt}"><dt class="col-sm-5">Processed on</dt><dd class="col-sm-7"><pn:date value="${withdrawal.processedAt}"/></dd></c:if>
                        <c:if test="${not empty processedByName}"><dt class="col-sm-5">Processed by</dt><dd class="col-sm-7"><c:out value="${processedByName}"/></dd></c:if>
                        <c:if test="${not empty withdrawal.failureReason}"><dt class="col-sm-5">Failure reason</dt><dd class="col-sm-7"><c:out value="${withdrawal.failureReason}"/></dd></c:if>
                    </dl>
                </div>
            </div>

            <c:choose>
                <c:when test="${withdrawal.status == 'PENDING'}">
                    <div class="card mb-4">
                        <div class="card-body">
                            <p>Start processing when you begin the bank transfer.</p>
                            <form method="post" action="${ctx}/officer/withdrawals/${withdrawal.withdrawalNo}">
                                <input type="hidden" name="action" value="start"/>
                                <div class="pn-form-actions d-flex justify-content-end">
                                    <button type="submit" class="btn btn-primary">Start processing</button>
                                </div>
                            </form>
                        </div>
                    </div>
                </c:when>
                <c:when test="${withdrawal.status == 'PROCESSING'}">
                    <div class="card mb-3">
                        <div class="card-body">
                            <form method="post" action="${ctx}/officer/withdrawals/${withdrawal.withdrawalNo}">
                                <input type="hidden" name="action" value="fail"/>
                                <div class="mb-3">
                                    <label for="reason" class="form-label">Failure reason</label>
                                    <textarea id="reason" name="reason" class="form-control" rows="3" maxlength="200" required="required"></textarea>
                                </div>
                                <p class="text-muted">Marking it as failed returns <pn:money value="${withdrawal.amount}"/> to the customer's PayNest wallet automatically. This cannot be undone.</p>
                                <div class="pn-form-actions d-flex justify-content-end">
                                    <button type="submit" class="btn btn-outline-danger">Mark as failed</button>
                                </div>
                            </form>
                        </div>
                    </div>
                    <div class="card mb-4">
                        <div class="card-body">
                            <p>Confirm only after the bank transfer has gone through.</p>
                            <form method="post" action="${ctx}/officer/withdrawals/${withdrawal.withdrawalNo}">
                                <input type="hidden" name="action" value="complete"/>
                                <div class="pn-form-actions d-flex justify-content-end">
                                    <button type="submit" class="btn btn-primary">Mark completed</button>
                                </div>
                            </form>
                        </div>
                    </div>
                </c:when>
                <c:when test="${withdrawal.status == 'COMPLETED'}">
                    <div class="card mb-4"><div class="card-body">This withdrawal is completed. No further action is needed.</div></div>
                </c:when>
                <c:otherwise>
                    <div class="card mb-4"><div class="card-body"><pn:money value="${withdrawal.amount}"/> was returned to the customer's wallet automatically. No further action is needed.</div></div>
                </c:otherwise>
            </c:choose>

            <div class="d-flex justify-content-end">
                <a href="${ctx}/officer/withdrawals" class="btn btn-outline-secondary">Back to queue</a>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
