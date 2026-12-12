<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Withdrawal receipt"/>
<c:set var="activeMenu" value="withdraw"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">
    <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / <a href="${ctx}/withdrawals">Withdrawals</a> / <c:out value="${withdrawal.withdrawalNo}"/></nav>
    <div class="pn-page-header">
        <div><h1>Withdrawal receipt</h1></div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="card mb-4">
                <div class="card-body pn-receipt text-center">
                    <c:choose>
                        <c:when test="${withdrawal.status == 'FAILED'}"><i class="bi bi-x-circle-fill text-danger pn-receipt-tick"></i></c:when>
                        <c:otherwise><i class="bi bi-check-circle-fill pn-receipt-tick"></i></c:otherwise>
                    </c:choose>
                    <h2>
                        <c:choose>
                            <c:when test="${withdrawal.status == 'PENDING'}">Withdrawal requested</c:when>
                            <c:when test="${withdrawal.status == 'PROCESSING'}">Withdrawal is being processed</c:when>
                            <c:when test="${withdrawal.status == 'COMPLETED'}">Withdrawal completed</c:when>
                            <c:otherwise>Withdrawal failed</c:otherwise>
                        </c:choose>
                    </h2>
                    <div class="fs-2"><pn:money value="${withdrawal.amount}"/></div>
                    <p class="pn-ref">Reference: <c:out value="${withdrawal.withdrawalNo}"/></p>
                </div>
            </div>

            <div class="card mb-4">
                <div class="card-body pn-review">
                    <dl class="row">
                        <dt class="col-sm-5">Reference</dt><dd class="col-sm-7"><c:out value="${withdrawal.withdrawalNo}"/></dd>
                        <dt class="col-sm-5">Requested on</dt><dd class="col-sm-7"><pn:date value="${withdrawal.requestedAt}"/></dd>
                        <dt class="col-sm-5">Bank account</dt><dd class="col-sm-7"><c:choose><c:when test="${not empty account}"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/></c:when><c:otherwise>Bank account no longer saved</c:otherwise></c:choose></dd>
                        <c:if test="${not empty account}"><dt class="col-sm-5">Account holder</dt><dd class="col-sm-7"><c:out value="${account.holderName}"/></dd></c:if>
                        <dt class="col-sm-5">Status</dt><dd class="col-sm-7"><pn:status value="${withdrawal.status}"/></dd>
                        <c:if test="${not empty withdrawal.gatewayRef}"><dt class="col-sm-5">Bank reference</dt><dd class="col-sm-7"><c:out value="${withdrawal.gatewayRef}"/></dd></c:if>
                        <c:if test="${not empty withdrawal.processedAt}"><dt class="col-sm-5">Processed on</dt><dd class="col-sm-7"><pn:date value="${withdrawal.processedAt}"/></dd></c:if>
                    </dl>
                    <c:if test="${withdrawal.status == 'FAILED'}">
                        <div class="alert alert-danger"><pn:money value="${withdrawal.amount}"/> was returned to your wallet. Reason: <c:out value="${withdrawal.failureReason}"/></div>
                    </c:if>
                </div>
            </div>

            <div class="card mb-4">
                <div class="card-body">
                    <h2>Progress</h2>
                    <ol class="pn-timeline">
                        <li class="done">Pending <span><pn:date value="${withdrawal.requestedAt}"/></span></li>
                        <li class="${withdrawal.status == 'PROCESSING' || withdrawal.status == 'COMPLETED' || withdrawal.status == 'FAILED' ? 'done' : ''}">Processing</li>
                        <c:choose>
                            <c:when test="${withdrawal.status == 'FAILED'}"><li class="failed">Failed <span><pn:date value="${withdrawal.processedAt}"/></span></li></c:when>
                            <c:when test="${withdrawal.status == 'COMPLETED'}"><li class="done">Completed <span><pn:date value="${withdrawal.processedAt}"/></span></li></c:when>
                            <c:otherwise><li>Completed</li></c:otherwise>
                        </c:choose>
                    </ol>
                </div>
            </div>

            <div class="d-flex gap-2 justify-content-end d-print-none">
                <button type="button" class="btn btn-outline-secondary" data-pn-print>Print</button>
                <a href="${ctx}/withdrawals" class="btn btn-outline-secondary">Withdrawal history</a>
                <a href="${ctx}/wallet" class="btn btn-primary">Back to wallet</a>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
