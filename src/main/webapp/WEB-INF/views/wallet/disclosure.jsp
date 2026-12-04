<%-- eMoney disclosure (M2, Member B). GET /wallet/disclosure - public, linked from the footer Controller:
    wallet/controller/WalletController (none yet; see note in the PR) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="pageTitle" value="eMoney disclosure" />
            <c:set var="bodyClass" value="pn-public" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <main class="pn-public-main">
                    <div class="pn-public-card pn-wide">
                        <div class="text-center mb-4">
                            <span class="pn-logo pn-logo-lg fs-3"><img class="pn-logo-img" src="${ctx}/img/logo.png"
                                    alt="">PayNest</span>
                        </div>
                        <div class="card shadow-sm">
                            <div class="card-body p-4">
                                <h1 class="h4 fw-bold mb-3">eMoney disclosure</h1>

                                <h2 class="h6 fw-bold">What your PayNest wallet is</h2>
                                <p>A PayNest wallet holds money that Etiqa pays you, such as claims, surrender values,
                                    surplus and cashback. It is electronic money (eMoney) for use inside Etiqa's own
                                    services.</p>

                                <h2 class="h6 fw-bold">How money gets in</h2>
                                <p>Only from payouts approved by Etiqa. You cannot top up from a bank card, and you
                                    cannot receive transfers from other customers.</p>

                                <h2 class="h6 fw-bold">What you can do with it</h2>
                                <ul>
                                    <li>Withdraw to your own bank account at any time.</li>
                                    <li>Buy a new plan or renew an existing policy with Etiqa.</li>
                                    <li>Donate to the charity campaigns listed in PayNest.</li>
                                </ul>

                                <h2 class="h6 fw-bold">Limits and held funds</h2>
                                <p>A holding limit applies to the wallet. A payout that would go over it is sent to your
                                    bank account instead. Payouts that arrive before you activate your wallet are held,
                                    and are added to your balance when you activate.</p>

                                <h2 class="h6 fw-bold">Your protection</h2>
                                <p>You can see your balance and every transaction, each with a reference number. You
                                    review and confirm before any money moves, and you receive a receipt afterwards.</p>

                                <p class="pn-muted small">This is a student project simulation. A live service would
                                    follow Bank Negara Malaysia's Policy Document on Electronic Money.</p>

                                <div class="pn-form-actions">
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.currentUser}">
                                            <a class="btn btn-primary"
                                                href="${ctx}${sessionScope.currentUser.role.homePath}">Back to my
                                                dashboard</a>
                                        </c:when>
                                        <c:otherwise>
                                            <a class="btn btn-primary" href="${ctx}/login">Go to login</a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>
                    </div>
                </main>
                <%@ include file="/WEB-INF/views/common/footer.jspf" %>