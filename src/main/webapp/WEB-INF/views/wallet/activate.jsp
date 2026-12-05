<%-- Activate wallet (M2, Member B). GET /wallet/activate, POST /wallet/activate - CUSTOMER only Controller:
    wallet/controller/WalletController.activatePage / activate Model: wallet (Wallet) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="Activate wallet" />
            <c:set var="activeMenu" value="wallet" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb"><a href="${ctx}/wallet">My Wallet</a> / Activate</nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>Activate your wallet</h1>
                                    <p class="pn-muted">Please read how your PayNest wallet works before you start using
                                        it.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <c:if test="${wallet.heldBalance.signum() gt 0}">
                                    <div class="alert alert-info">
                                        <pn:money value="${wallet.heldBalance}" /> is waiting for you. It is added to
                                        your balance as soon as you activate.
                                    </div>
                                </c:if>

                                <div class="card">
                                    <div class="card-body">
                                        <h2 class="h5 fw-bold">What you should know</h2>
                                        <ul>
                                            <li>Your wallet holds money that Etiqa pays you: claims, surrenders, surplus
                                                and cashback.</li>
                                            <li>Money only comes in from approved Etiqa payouts. There is no top-up and
                                                no transfer from other people.</li>
                                            <li>You can withdraw to your own bank account at any time, buy or renew
                                                Etiqa plans, or donate to listed campaigns.</li>
                                            <li>You always confirm before money moves, and you get a receipt with a
                                                reference number.</li>
                                        </ul>
                                        <p><a href="${ctx}/wallet/disclosure">Read the full eMoney terms</a></p>

                                        <form method="post" action="${ctx}/wallet/activate">
                                            <div class="form-check mb-3">
                                                <input class="form-check-input" type="checkbox" id="accepted"
                                                    name="accepted" value="true" required>
                                                <label class="form-check-label pn-required" for="accepted">I have read
                                                    and accept the eMoney terms.</label>
                                            </div>
                                            <div class="pn-form-actions">
                                                <a class="btn btn-outline-secondary" href="${ctx}/wallet">Back</a>
                                                <button type="submit" class="btn btn-primary">Activate wallet</button>
                                            </div>
                                        </form>
                                    </div>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>