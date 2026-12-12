<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<c:set var="pageTitle" value="Withdraw to bank"/>
<c:set var="activeMenu" value="withdraw"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">
    <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / Withdraw</nav>
    <div class="pn-page-header">
        <div>
            <h1>Withdraw to bank</h1>
            <p class="pn-muted">Move money from your PayNest wallet to one of your saved bank accounts.</p>
        </div>
        <div class="pn-page-actions">
            <a href="${ctx}/withdrawals" class="btn btn-outline-secondary">Withdrawal history</a>
        </div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <c:choose>
        <c:when test="${wallet.status == 'FROZEN'}">
            <div class="alert alert-danger" role="alert">Your wallet is frozen, so you cannot withdraw right now. Please contact Etiqa support.</div>
        </c:when>
        <c:when test="${not wallet.active}">
            <div class="alert alert-warning" role="alert">Activate your wallet before you can withdraw.</div>
            <div class="pn-page-actions d-flex justify-content-end">
                <a href="${ctx}/wallet/activate" class="btn btn-primary">Activate wallet</a>
            </div>
        </c:when>
        <c:when test="${empty accounts}">
            <div class="alert alert-warning" role="alert">Add a bank account first, then you can withdraw to it.</div>
            <div class="pn-page-actions d-flex justify-content-end">
                <a href="${ctx}/bank-accounts/new" class="btn btn-primary">Add bank account</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row">
                <div class="col-lg-8">
                    <div class="card">
                        <div class="card-body">
                            <p>Available: <strong><pn:money value="${wallet.balance}"/></strong></p>
                            <form:form method="post" action="${ctx}/withdrawals/review" modelAttribute="withdrawalForm" novalidate="novalidate">
                                <div class="mb-3">
                                    <form:label path="amount" cssClass="form-label">Amount</form:label>
                                    <div class="input-group">
                                        <span class="input-group-text">RM</span>
                                        <form:input path="amount" cssClass="form-control" inputmode="decimal" required="required"/>
                                    </div>
                                    <form:errors path="amount" cssClass="pn-field-error"/>
                                </div>
                                <div class="mb-3">
                                    <form:label path="bankAccountId" cssClass="form-label">Bank account</form:label>
                                    <form:select path="bankAccountId" cssClass="form-select" required="required">
                                        <c:forEach var="account" items="${accounts}">
                                            <form:option value="${account.id}"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/><c:if test="${account.defaultAccount}"> (default)</c:if></form:option>
                                        </c:forEach>
                                    </form:select>
                                    <form:errors path="bankAccountId" cssClass="pn-field-error"/>
                                    <small class="form-text"><a href="${ctx}/bank-accounts">Manage bank accounts</a></small>
                                </div>
                                <div class="pn-form-actions d-flex justify-content-between align-items-center">
                                    <a href="${ctx}/wallet" class="btn btn-outline-secondary">Cancel</a>
                                    <button type="submit" class="btn btn-primary">Review withdrawal</button>
                                </div>
                            </form:form>
                        </div>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
