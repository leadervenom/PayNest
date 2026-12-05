<%-- Transaction receipt (M2, Member B). GET /wallet/transactions/{txNo} - CUSTOMER only Controller:
    wallet/controller/WalletController.transactionDetail(...) Model: tx (WalletTransaction) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Receipt" />
            <c:set var="activeMenu" value="transactions" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb">
                                <a href="${ctx}/wallet">Wallet</a> /
                                <a href="${ctx}/wallet/transactions">Transactions</a> /
                                <c:out value="${tx.txNo}" />
                            </nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Receipt</h1>
                                    <p class="pn-muted">Keep this reference number if you ever need to ask Etiqa about
                                        this transaction.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="card col-lg-7">
                                    <div class="card-body text-center">
                                        <i class="bi bi-check-circle-fill text-success display-3"></i>
                                        <h2 class="h4 mt-2">Transaction completed</h2>
                                        <div class="pn-ref">
                                            <c:out value="${tx.txNo}" />
                                        </div>
                                        <div class="fs-2 fw-bold my-2">
                                            <span class="${tx.credit ? 'pn-credit' : 'pn-debit'}">${tx.credit ? '+' :
                                                '-'}
                                                <pn:money value="${tx.amount}" />
                                            </span>
                                        </div>
                                    </div>
                                    <table class="table pn-table mb-0">
                                        <tbody>
                                            <tr>
                                                <th scope="row">Date</th>
                                                <td>
                                                    <pn:date value="${tx.createdAt}" />
                                                </td>
                                            </tr>
                                            <tr>
                                                <th scope="row">Type</th>
                                                <td>
                                                    <c:out value="${tx.category}" />
                                                </td>
                                            </tr>
                                            <tr>
                                                <th scope="row">Direction</th>
                                                <td>${tx.credit ? 'Money in' : 'Money out'}</td>
                                            </tr>
                                            <tr>
                                                <th scope="row">Balance after</th>
                                                <td>
                                                    <pn:money value="${tx.balanceAfter}" />
                                                </td>
                                            </tr>
                                            <tr>
                                                <th scope="row">Related to</th>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${tx.referenceType == 'PAYOUT'}">
                                                            Payout <a href="${ctx}/payouts/${tx.referenceId}">
                                                                <c:out value="${tx.referenceId}" />
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${tx.referenceType == 'WITHDRAWAL'}">
                                                            Withdrawal <a href="${ctx}/withdrawals/${tx.referenceId}">
                                                                <c:out value="${tx.referenceId}" />
                                                            </a>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:out value="${tx.referenceType}" />
                                                            <c:out value="${tx.referenceId}" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </tbody>
                                    </table>
                                    <div class="card-body d-flex flex-wrap justify-content-end gap-2">
                                        <button type="button" class="btn btn-outline-secondary"
                                            onclick="window.print()">Print</button>
                                        <a class="btn btn-outline-secondary" href="${ctx}/wallet/transactions">All
                                            transactions</a>
                                        <a class="btn btn-primary" href="${ctx}/wallet">Back to wallet</a>
                                    </div>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>