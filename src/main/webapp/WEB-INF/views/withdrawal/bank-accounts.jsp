<%-- Bank accounts list (M4, Member B). GET /bank-accounts CUSTOMER only Controller:
    withdrawal/controller/BankAccountController.list(...) Model: accounts (List of BankAccount, default account first)
    The delete confirmation is a Bootstrap modal, one per account, shown by the Delete button. --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Bank accounts" />
            <c:set var="activeMenu" value="bank-accounts" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb"><a href="${ctx}/wallet">Wallet</a> / Bank accounts</nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Bank accounts</h1>
                                    <p class="pn-muted">The accounts you can withdraw to. Only the last 4 digits are
                                        shown.</p>
                                </div>
                                <div class="pn-page-actions">
                                    <a class="btn btn-primary" href="${ctx}/bank-accounts/new"><i
                                            class="bi bi-plus-lg me-1"></i>Add bank account</a>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="card">
                                    <c:choose>
                                        <c:when test="${empty accounts}">
                                            <div class="pn-empty"><i class="bi bi-bank"></i>No bank accounts yet. Add
                                                your first bank account so you can withdraw to it.</div>
                                        </c:when>
                                        <c:otherwise>
                                            <table class="table pn-table mb-0">
                                                <thead>
                                                    <tr>
                                                        <th>Bank</th>
                                                        <th>Account holder</th>
                                                        <th>Account number</th>
                                                        <th>Default</th>
                                                        <th class="text-end">Actions</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="a" items="${accounts}">
                                                        <tr>
                                                            <td>
                                                                <c:out value="${a.bankName}" />
                                                            </td>
                                                            <td>
                                                                <c:out value="${a.holderName}" />
                                                            </td>
                                                            <td>
                                                                <c:out value="${a.maskedAccountNo}" />
                                                            </td>
                                                            <td>
                                                                <c:if test="${a.defaultAccount}">
                                                                    <span class="pn-badge pn-badge-blue"><i
                                                                            class="bi bi-star-fill me-1"></i>Default</span>
                                                                </c:if>
                                                            </td>
                                                            <td>
                                                                <div class="d-flex justify-content-end gap-2">
                                                                    <c:if test="${not a.defaultAccount}">
                                                                        <form method="post"
                                                                            action="${ctx}/bank-accounts/${a.id}/default">
                                                                            <button type="submit"
                                                                                class="btn btn-sm btn-outline-secondary">Set
                                                                                as default</button>
                                                                        </form>
                                                                    </c:if>
                                                                    <a class="btn btn-sm btn-outline-secondary"
                                                                        href="${ctx}/bank-accounts/${a.id}/edit">Edit</a>
                                                                    <button type="button"
                                                                        class="btn btn-sm btn-outline-danger"
                                                                        data-bs-toggle="modal"
                                                                        data-bs-target="#deleteModal${a.id}">Delete</button>
                                                                </div>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <%-- One delete confirmation per account. Nothing is deleted until the form inside is
                                    submitted. --%>
                                    <c:forEach var="a" items="${accounts}">
                                        <div class="modal fade" id="deleteModal${a.id}" tabindex="-1"
                                            aria-labelledby="deleteTitle${a.id}" aria-hidden="true">
                                            <div class="modal-dialog modal-dialog-centered">
                                                <form class="modal-content" method="post"
                                                    action="${ctx}/bank-accounts/${a.id}/delete">
                                                    <div class="modal-header">
                                                        <h2 class="modal-title fs-5" id="deleteTitle${a.id}">Delete this
                                                            bank account?</h2>
                                                        <button type="button" class="btn-close" data-bs-dismiss="modal"
                                                            aria-label="Close"></button>
                                                    </div>
                                                    <div class="modal-body">
                                                        <p class="mb-2">
                                                            <c:out value="${a.bankName}" />
                                                            <c:out value="${a.maskedAccountNo}" /> (
                                                            <c:out value="${a.holderName}" />) will be removed from your
                                                            saved accounts.
                                                        </p>
                                                        <c:if test="${a.defaultAccount and accounts.size() gt 1}">
                                                            <p class="pn-muted mb-0">This is your default account. Your
                                                                oldest remaining account will become the default.</p>
                                                        </c:if>
                                                    </div>
                                                    <div class="modal-footer">
                                                        <button type="button" class="btn btn-outline-secondary"
                                                            data-bs-dismiss="modal">Cancel</button>
                                                        <button type="submit" class="btn btn-outline-danger">Delete
                                                            account</button>
                                                    </div>
                                                </form>
                                            </div>
                                        </div>
                                    </c:forEach>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>