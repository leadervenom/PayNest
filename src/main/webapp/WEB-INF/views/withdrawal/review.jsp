<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Review withdrawal"/>
<c:set var="activeMenu" value="withdraw"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">
    <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / <a href="${ctx}/withdrawals/new">Withdraw</a> / Review</nav>
    <div class="pn-page-header">
        <div>
            <h1>Review withdrawal</h1>
            <p class="pn-muted">Check the details. The amount leaves your wallet when you confirm.</p>
        </div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <div class="row">
        <div class="col-lg-8">
            <div class="card">
                <div class="card-body pn-review">
                    <dl class="row">
                        <dt class="col-sm-5">Amount</dt><dd class="col-sm-7"><pn:money value="${amount}"/></dd>
                        <dt class="col-sm-5">To</dt><dd class="col-sm-7"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/></dd>
                        <dt class="col-sm-5">Account holder</dt><dd class="col-sm-7"><c:out value="${account.holderName}"/></dd>
                        <dt class="col-sm-5">Balance now</dt><dd class="col-sm-7"><pn:money value="${balance}"/></dd>
                        <dt class="col-sm-5">Balance after</dt><dd class="col-sm-7"><pn:money value="${remaining}"/></dd>
                    </dl>
                    <p class="text-muted mb-0">An Etiqa officer sends the money to your bank. If the transfer fails, the full amount returns to your wallet.</p>
                </div>
            </div>
            <form method="post" action="${ctx}/withdrawals/confirm" class="mt-3">
                <input type="hidden" name="token" value="${token}">
                <div class="pn-form-actions d-flex justify-content-between align-items-center">
                    <a href="${ctx}/withdrawals/new" class="btn btn-outline-secondary">Back</a>
                    <button type="submit" class="btn btn-primary">Confirm withdrawal</button>
                </div>
            </form>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
