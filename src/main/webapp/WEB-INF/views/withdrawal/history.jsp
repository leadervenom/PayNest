<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Withdrawal history"/>
<c:set var="activeMenu" value="withdraw"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">
    <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / Withdrawals</nav>
    <div class="pn-page-header">
        <div>
            <h1>Withdrawal history</h1>
            <p class="pn-muted">Every withdrawal from your PayNest wallet to your bank.</p>
        </div>
        <div class="pn-page-actions">
            <a href="${ctx}/withdrawals/new" class="btn btn-primary">New withdrawal</a>
        </div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="card mb-3">
        <div class="card-body">
            <form method="get" action="${ctx}/withdrawals" class="row g-2 align-items-end">
                <div class="col-md-5">
                    <label for="q" class="form-label">Search reference</label>
                    <input id="q" name="q" type="text" class="form-control" placeholder="e.g. PN-WD-000041" value="<c:out value='${query}'/>" />
                </div>
                <div class="col-md-4">
                    <label for="status" class="form-label">Status</label>
                    <select id="status" name="status" class="form-select">
                        <option value="" <c:if test="${empty selectedStatus}">selected="selected"</c:if>>All statuses</option>
                        <option value="PENDING" <c:if test="${selectedStatus == 'PENDING'}">selected="selected"</c:if>>PENDING</option>
                        <option value="PROCESSING" <c:if test="${selectedStatus == 'PROCESSING'}">selected="selected"</c:if>>PROCESSING</option>
                        <option value="COMPLETED" <c:if test="${selectedStatus == 'COMPLETED'}">selected="selected"</c:if>>COMPLETED</option>
                        <option value="FAILED" <c:if test="${selectedStatus == 'FAILED'}">selected="selected"</c:if>>FAILED</option>
                    </select>
                </div>
                <div class="col-md-3 d-flex justify-content-end gap-2">
                    <a href="${ctx}/withdrawals" class="btn btn-outline-secondary">Clear</a>
                    <button type="submit" class="btn btn-outline-secondary">Apply filters</button>
                </div>
            </form>
        </div>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${not hasWithdrawals}">
                <div class="pn-empty">No withdrawals yet. <a href="${ctx}/withdrawals/new">Make your first withdrawal</a></div>
            </c:when>
            <c:when test="${empty withdrawals}">
                <div class="pn-empty">No withdrawals match your filters.</div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table pn-table mb-0">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Reference</th>
                                <th>Bank account</th>
                                <th class="text-end">Amount</th>
                                <th>Status</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="withdrawal" items="${withdrawals}">
                                <c:set var="account" value="${accountsById[withdrawal.bankAccountId]}"/>
                                <tr>
                                    <td><pn:date value="${withdrawal.requestedAt}"/></td>
                                    <td><c:out value="${withdrawal.withdrawalNo}"/></td>
                                    <td><c:choose><c:when test="${not empty account}"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/></c:when><c:otherwise>Bank account no longer saved</c:otherwise></c:choose></td>
                                    <td class="text-end"><pn:money value="${withdrawal.amount}"/></td>
                                    <td><pn:status value="${withdrawal.status}"/></td>
                                    <td class="text-end"><a href="${ctx}/withdrawals/${withdrawal.withdrawalNo}">View</a></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
