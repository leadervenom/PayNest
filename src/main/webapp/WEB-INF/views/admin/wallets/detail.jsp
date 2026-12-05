<%-- Admin wallet detail (M2, Member B). GET /admin/wallets/{id} - ADMIN only Controller:
    wallet/controller/WalletAdminController.detail(...) Model: wallet (Wallet), customerName, recent (latest 10
    WalletTransaction) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Wallet detail" />
            <c:set var="activeMenu" value="wallets" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb">
                                <a href="${ctx}/admin/dashboard">Dashboard</a> /
                                <a href="${ctx}/admin/wallets">Wallets</a> / #
                                <c:out value="${wallet.id}" />
                            </nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Wallet #
                                        <c:out value="${wallet.id}" />
                                        <pn:status value="${wallet.status}" />
                                    </h1>
                                    <p class="pn-muted">Owned by
                                        <c:out value="${customerName}" />.
                                    </p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="row g-3 mb-3">
                                    <div class="col-lg-6">
                                        <div class="card h-100">
                                            <div class="card-header bg-white"><strong>Details</strong></div>
                                            <table class="table pn-table mb-0">
                                                <tbody>
                                                    <tr>
                                                        <th scope="row">Available balance</th>
                                                        <td>
                                                            <pn:money value="${wallet.balance}" />
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <th scope="row">Held balance</th>
                                                        <td>
                                                            <pn:money value="${wallet.heldBalance}" />
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <th scope="row">Activated</th>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${not empty wallet.activatedAt}">
                                                                    <pn:date value="${wallet.activatedAt}" />
                                                                </c:when>
                                                                <c:otherwise>Not activated yet</c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                    </tr>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>

                                    <div class="col-lg-6">
                                        <div class="card h-100">
                                            <div class="card-header bg-white"><strong>Freeze control</strong></div>
                                            <div class="card-body">
                                                <c:choose>
                                                    <c:when test="${wallet.status == 'ACTIVE'}">
                                                        <form method="post"
                                                            action="${ctx}/admin/wallets/${wallet.id}/freeze">
                                                            <label for="reason" class="form-label">Reason *</label>
                                                            <input id="reason" name="reason" type="text"
                                                                class="form-control" required maxlength="200">
                                                            <div class="form-text pn-muted">The reason is written to the
                                                                audit log. The customer cannot withdraw, reinvest or
                                                                donate while frozen.</div>
                                                            <div class="d-flex justify-content-end mt-3">
                                                                <button type="submit"
                                                                    class="btn btn-outline-danger">Freeze
                                                                    wallet</button>
                                                            </div>
                                                        </form>
                                                    </c:when>
                                                    <c:when test="${wallet.status == 'FROZEN'}">
                                                        <form method="post"
                                                            action="${ctx}/admin/wallets/${wallet.id}/unfreeze">
                                                            <label for="reason" class="form-label">Reason</label>
                                                            <input id="reason" name="reason" type="text"
                                                                class="form-control" maxlength="200">
                                                            <div class="form-text pn-muted">Optional note for the audit
                                                                log.</div>
                                                            <div class="d-flex justify-content-end mt-3">
                                                                <button type="submit" class="btn btn-primary">Unfreeze
                                                                    wallet</button>
                                                            </div>
                                                        </form>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <p class="pn-muted mb-0">This wallet has not been activated by
                                                            the customer yet, so it cannot be frozen.</p>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <div class="card">
                                    <div class="card-header bg-white"><strong>Recent transactions</strong></div>
                                    <c:choose>
                                        <c:when test="${empty recent}">
                                            <div class="pn-empty"><i class="bi bi-receipt"></i>No transactions on this
                                                wallet yet.</div>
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
                                                    <c:forEach var="t" items="${recent}">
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
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>