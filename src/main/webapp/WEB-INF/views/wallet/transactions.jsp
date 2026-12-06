<%-- Wallet transaction history (M2, Member B). GET /wallet/transactions - CUSTOMER only Controller:
    wallet/controller/WalletController.transactions(...) Model: transactions (List of WalletTransaction), selectedType,
    selectedMonth --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Transactions" />
            <c:set var="activeMenu" value="transactions" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / Transactions</nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Transactions</h1>
                                    <p class="pn-muted">Every ringgit that enters or leaves your wallet is listed here.
                                    </p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="card mb-3">
                                    <div class="card-body">
                                        <form method="get" action="${ctx}/wallet/transactions"
                                            class="row g-2 align-items-end">
                                            <div class="col-md-4">
                                                <label for="type" class="form-label">Type</label>
                                                <select id="type" name="type" class="form-select">
                                                    <option value="">All types</option>
                                                    <c:forTokens var="opt"
                                                        items="PAYOUT,WITHDRAWAL,REINVEST,DONATION,REVERSAL" delims=",">
                                                        <option value="${opt}" ${selectedType==opt ? 'selected' : '' }>
                                                            ${opt}</option>
                                                    </c:forTokens>
                                                </select>
                                            </div>
                                            <div class="col-md-4">
                                                <label for="month" class="form-label">Month</label>
                                                <input id="month" name="month" type="month" class="form-control"
                                                    value="<c:out value='${selectedMonth}'/>">
                                            </div>
                                            <div class="col-md-4 d-flex flex-wrap justify-content-end gap-2">
                                                <a class="btn btn-outline-secondary"
                                                    href="${ctx}/wallet/statement">Monthly statement</a>
                                                <a class="btn btn-outline-secondary"
                                                    href="${ctx}/wallet/transactions">Clear</a>
                                                <button type="submit" class="btn btn-primary">Apply filters</button>
                                            </div>
                                        </form>
                                    </div>
                                </div>

                                <div class="card">
                                    <c:choose>
                                        <c:when test="${empty transactions}">
                                            <div class="pn-empty"><i class="bi bi-receipt"></i>No transactions found.
                                                Try clearing the filters.</div>
                                        </c:when>
                                        <c:otherwise>
                                            <table class="table pn-table mb-0">
                                                <thead>
                                                    <tr>
                                                        <th>Date</th>
                                                        <th>Reference</th>
                                                        <th>Type</th>
                                                        <th class="text-end">Amount</th>
                                                        <th class="text-end">Balance after</th>
                                                        <th></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="t" items="${transactions}">
                                                        <tr>
                                                            <td>
                                                                <pn:date value="${t.createdAt}" />
                                                            </td>
                                                            <td>
                                                                <c:out value="${t.txNo}" />
                                                            </td>
                                                            <td>
                                                                <c:out value="${t.category}" />
                                                            </td>
                                                            <td class="text-end">
                                                                <span
                                                                    class="${t.credit ? 'pn-credit' : 'pn-debit'}">${t.credit
                                                                    ? '+' : '-'}
                                                                    <pn:money value="${t.amount}" />
                                                                </span>
                                                            </td>
                                                            <td class="text-end">
                                                                <pn:money value="${t.balanceAfter}" />
                                                            </td>
                                                            <td class="text-end">
                                                                <a href="${ctx}/wallet/transactions/${t.txNo}">View</a>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>