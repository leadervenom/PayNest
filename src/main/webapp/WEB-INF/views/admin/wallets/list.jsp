<%-- Admin wallet list (M2, Member B). GET /admin/wallets - ADMIN only Controller:
    wallet/controller/WalletAdminController.list(...) Model: wallets (List of Wallet), names (userId to full name),
    selectedStatus --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Wallets" />
            <c:set var="activeMenu" value="wallets" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb"><a href="${ctx}/admin/dashboard">Dashboard</a> / Wallets</nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Wallets</h1>
                                    <p class="pn-muted">Every customer wallet, with its balance and status.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="card mb-3">
                                    <div class="card-body">
                                        <form method="get" action="${ctx}/admin/wallets"
                                            class="row g-2 align-items-end">
                                            <div class="col-md-6">
                                                <label for="status" class="form-label">Status</label>
                                                <select id="status" name="status" class="form-select">
                                                    <option value="">All statuses</option>
                                                    <c:forTokens var="opt" items="PENDING_ACTIVATION,ACTIVE,FROZEN"
                                                        delims=",">
                                                        <option value="${opt}" ${selectedStatus==opt ? 'selected' : ''
                                                            }>${opt}</option>
                                                    </c:forTokens>
                                                </select>
                                            </div>
                                            <div class="col-md-6 d-flex justify-content-end gap-2">
                                                <a class="btn btn-outline-secondary"
                                                    href="${ctx}/admin/wallets">Clear</a>
                                                <button type="submit" class="btn btn-primary">Apply filter</button>
                                            </div>
                                        </form>
                                    </div>
                                </div>

                                <div class="card">
                                    <c:choose>
                                        <c:when test="${empty wallets}">
                                            <div class="pn-empty"><i class="bi bi-wallet2"></i>No wallets match this
                                                filter.</div>
                                        </c:when>
                                        <c:otherwise>
                                            <table class="table pn-table mb-0">
                                                <thead>
                                                    <tr>
                                                        <th>Wallet</th>
                                                        <th>Customer</th>
                                                        <th>Status</th>
                                                        <th class="text-end">Balance</th>
                                                        <th class="text-end">Held</th>
                                                        <th></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="w" items="${wallets}">
                                                        <tr>
                                                            <td>#
                                                                <c:out value="${w.id}" />
                                                            </td>
                                                            <td>
                                                                <c:out value="${names[w.userId]}" />
                                                            </td>
                                                            <td>
                                                                <pn:status value="${w.status}" />
                                                            </td>
                                                            <td class="text-end">
                                                                <pn:money value="${w.balance}" />
                                                            </td>
                                                            <td class="text-end">
                                                                <pn:money value="${w.heldBalance}" />
                                                            </td>
                                                            <td class="text-end"><a
                                                                    href="${ctx}/admin/wallets/${w.id}">View</a></td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>