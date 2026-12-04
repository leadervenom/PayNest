<%-- Wallet dashboard (M2, Member B). GET /wallet - CUSTOMER only Controller:
    wallet/controller/WalletController.dashboard(...) Model: wallet (Wallet), recent (newest 5 WalletTransaction),
    latestPayout (WalletTransaction or null) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="My Wallet" />
            <c:set var="activeMenu" value="wallet" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <div class="pn-page-header">
                                <div>
                                    <h1>My Wallet</h1>
                                    <p class="pn-muted">Your Etiqa payouts land here. Withdraw, reinvest or donate
                                        whenever you are ready.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <%-- BR-07: money held until the wallet is activated. This is the only yellow button on
                                    the page then. --%>
                                    <c:if test="${not wallet.active and wallet.heldBalance.signum() gt 0}">
                                        <div
                                            class="alert alert-warning d-flex flex-wrap justify-content-between align-items-center gap-2">
                                            <span>
                                                <pn:money value="${wallet.heldBalance}" /> is waiting for you. Activate
                                                your wallet to use it.
                                            </span>
                                            <a class="btn btn-primary" href="${ctx}/wallet/activate">Activate wallet</a>
                                        </div>
                                    </c:if>
                                    <c:if test="${wallet.status == 'FROZEN'}">
                                        <div class="alert alert-danger">Your wallet is frozen. Please contact Etiqa
                                            support.</div>
                                    </c:if>

                                    <div class="card pn-balance-card mb-3">
                                        <div
                                            class="card-body d-flex flex-wrap justify-content-between align-items-center gap-3">
                                            <div>
                                                <div class="pn-muted">Available balance
                                                    <pn:status value="${wallet.status}" />
                                                </div>
                                                <div class="pn-balance">
                                                    <pn:money value="${wallet.balance}" />
                                                </div>
                                            </div>
                                            <%-- Secondary buttons on the left, the one yellow primary on the right.
                                                Disabled until ACTIVE (BR-07). --%>
                                                <div class="d-flex flex-wrap gap-2">
                                                    <a class="btn btn-outline-secondary btn-lg ${wallet.active ? '' : 'disabled'}"
                                                        href="${ctx}/reinvest"><i
                                                            class="bi bi-graph-up-arrow me-1"></i>Reinvest</a>
                                                    <a class="btn btn-outline-secondary btn-lg ${wallet.active ? '' : 'disabled'}"
                                                        href="${ctx}/donate"><i class="bi bi-heart me-1"></i>Donate</a>
                                                    <a class="btn btn-lg ${wallet.active ? 'btn-primary' : 'btn-outline-secondary disabled'}"
                                                        href="${ctx}/withdrawals/new"><i
                                                            class="bi bi-bank me-1"></i>Withdraw</a>
                                                </div>
                                        </div>
                                    </div>

                                    <div class="row g-3">
                                        <div class="col-lg-8">
                                            <div class="card h-100">
                                                <div
                                                    class="card-header bg-white d-flex justify-content-between align-items-center">
                                                    <strong>Recent transactions</strong>
                                                    <a href="${ctx}/wallet/transactions">View all</a>
                                                </div>
                                                <c:choose>
                                                    <c:when test="${empty recent}">
                                                        <div class="pn-empty"><i class="bi bi-receipt"></i>No
                                                            transactions yet. Your payouts will show up here.</div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <table class="table pn-table mb-0">
                                                            <thead>
                                                                <tr>
                                                                    <th>Date</th>
                                                                    <th>Reference</th>
                                                                    <th>Type</th>
                                                                    <th class="text-end">Amount</th>
                                                                </tr>
                                                            </thead>
                                                            <tbody>
                                                                <c:forEach var="t" items="${recent}">
                                                                    <tr>
                                                                        <td>
                                                                            <pn:date value="${t.createdAt}" />
                                                                        </td>
                                                                        <td><a
                                                                                href="${ctx}/wallet/transactions/${t.txNo}">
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
                                                                    </tr>
                                                                </c:forEach>
                                                            </tbody>
                                                        </table>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>

                                        <div class="col-lg-4">
                                            <div class="card h-100">
                                                <div class="card-header bg-white"><strong>Latest payout</strong></div>
                                                <div class="card-body">
                                                    <c:choose>
                                                        <c:when test="${not empty latestPayout}">
                                                            <div class="pn-ref">
                                                                <c:out value="${latestPayout.referenceId}" />
                                                            </div>
                                                            <div class="my-2">
                                                                <pn:money value="${latestPayout.amount}"
                                                                    cssClass="fw-bold" />
                                                            </div>
                                                            <div class="mb-3">
                                                                <pn:status value="CREDITED" /> <span class="pn-muted">
                                                                    <pn:date value="${latestPayout.createdAt}" />
                                                                </span>
                                                            </div>
                                                            <a class="btn btn-outline-secondary"
                                                                href="${ctx}/payouts/${latestPayout.referenceId}">Track
                                                                payout</a>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <p class="pn-muted mb-0">No payouts yet. When Etiqa approves
                                                                one, you will see it here.</p>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>