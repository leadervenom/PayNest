<%-- Monthly statement (M2, Member B). GET /wallet/statement?month=YYYY-MM - CUSTOMER only Controller:
    wallet/controller/WalletController.statement(...) Model: month, transactions, opening, credits, debits, closing --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Statement" />
            <c:set var="activeMenu" value="transactions" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb">
                                <a href="${ctx}/wallet">Wallet</a> /
                                <a href="${ctx}/wallet/transactions">Transactions</a> / Statement
                            </nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Monthly statement</h1>
                                    <p class="pn-muted">Opening balance, money in, money out and closing balance for one
                                        month.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="card mb-3">
                                    <div class="card-body">
                                        <form method="get" action="${ctx}/wallet/statement"
                                            class="row g-2 align-items-end">
                                            <div class="col-md-6">
                                                <label for="month" class="form-label">Month</label>
                                                <input id="month" name="month" type="month" class="form-control"
                                                    required value="<c:out value='${month}'/>">
                                            </div>
                                            <div class="col-md-6 d-flex justify-content-end gap-2">
                                                <button type="button" class="btn btn-outline-secondary"
                                                    onclick="window.print()">Print</button>
                                                <button type="submit" class="btn btn-primary">Show statement</button>
                                            </div>
                                        </form>
                                    </div>
                                </div>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-3">
                                        <div class="card">
                                            <div class="card-body">
                                                <div class="pn-muted">Opening balance</div>
                                                <div class="fs-4 fw-bold">
                                                    <pn:money value="${opening}" />
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <div class="card">
                                            <div class="card-body">
                                                <div class="pn-muted">Total credits</div>
                                                <div class="fs-4 fw-bold pn-credit">
                                                    <pn:money value="${credits}" />
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <div class="card">
                                            <div class="card-body">
                                                <div class="pn-muted">Total debits</div>
                                                <div class="fs-4 fw-bold pn-debit">
                                                    <pn:money value="${debits}" />
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="col-md-3">
                                        <div class="card">
                                            <div class="card-body">
                                                <div class="pn-muted">Closing balance</div>
                                                <div class="fs-4 fw-bold">
                                                    <pn:money value="${closing}" />
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <div class="card">
                                    <c:choose>
                                        <c:when test="${empty transactions}">
                                            <div class="pn-empty"><i class="bi bi-receipt"></i>No transactions in this
                                                month.</div>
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
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="t" items="${transactions}">
                                                        <tr>
                                                            <td>
                                                                <pn:date value="${t.createdAt}" />
                                                            </td>
                                                            <td><a href="${ctx}/wallet/transactions/${t.txNo}">
                                                                    <c:out value="${t.txNo}" />
                                                                </a></td>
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
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>