
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Reinvestment Checkout"/>
<c:set var="activeMenu" value="reinvest"/>
<c:set var="isRenewal" value="${type eq 'RENEWAL'}"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">Wallet</a>
        /
        <a href="${ctx}/reinvest">Reinvestment</a>
        /
        Checkout
    </div>

    <div class="pn-page-header">
        <div>
            <h1>
                <c:choose>
                    <c:when test="${isRenewal}">
                        Policy Renewal Checkout
                    </c:when>
                    <c:otherwise>
                        Reinvestment Checkout
                    </c:otherwise>
                </c:choose>
            </h1>

            <p class="pn-muted">
                Review your selected product and payment details.
            </p>
        </div>

        <div class="pn-page-actions">
            <c:choose>
                <c:when test="${isRenewal}">
                    <a href="${ctx}/reinvest"
                       class="btn btn-outline-secondary">
                        Back to Catalogue
                    </a>
                </c:when>

                <c:otherwise>
                    <a href="${ctx}/reinvest/products/${product.code}"
                       class="btn btn-outline-secondary">
                        Back to Product
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-4">

        <div class="col-lg-8">

            <!-- Selected product -->

            <div class="card mb-4">
                <div class="card-body">

                    <h5 class="card-title mb-3">
                        Selected Product
                    </h5>

                    <span class="badge bg-secondary mb-2">
                        <c:out value="${product.category}"/>
                    </span>

                    <h4>
                        <c:out value="${product.name}"/>
                    </h4>

                    <p class="text-muted">
                        Product Code:
                        <c:out value="${product.code}"/>
                    </p>

                    <p>
                        <c:out value="${product.description}"/>
                    </p>

                    <hr>

                    <div class="d-flex justify-content-between">
                        <span>Transaction Type</span>

                        <strong>
                            <c:choose>
                                <c:when test="${isRenewal}">
                                    Policy Renewal
                                </c:when>
                                <c:otherwise>
                                    New Purchase
                                </c:otherwise>
                            </c:choose>
                        </strong>
                    </div>

                </div>
            </div>

            <!-- Existing policy details -->

            <c:if test="${isRenewal}">

                <div class="card mb-4">
                    <div class="card-body">

                        <h5 class="card-title mb-3">
                            Existing Policy Details
                        </h5>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Policy Number</span>
                            <strong>
                                <c:out value="${policy.policyNo}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Policy Status</span>
                            <strong>
                                <c:out value="${policy.status}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Start Date</span>
                            <strong>
                                <c:out value="${policy.startDate}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Expiry Date</span>
                            <strong>
                                <c:out value="${policy.endDate}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between">
                            <span>Renewal Premium</span>
                            <strong>
                                <pn:money value="${amount}"/>
                            </strong>
                        </div>

                    </div>
                </div>

            </c:if>

            <!-- Payment method -->

            <div class="card">
                <div class="card-body">

                    <h5 class="card-title mb-3">
                        Payment Method
                    </h5>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Payment Method</span>
                        <strong>PayNest Wallet</strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Available Wallet Balance</span>
                        <strong>
                            <pn:money value="${balance}"/>
                        </strong>
                    </div>

                    <c:choose>

                        <c:when test="${sufficientBalance}">
                            <div class="alert alert-success mb-0">
                                Your wallet has sufficient balance
                                for this transaction.
                            </div>
                        </c:when>

                        <c:otherwise>
                            <div class="alert alert-danger mb-0">
                                Insufficient wallet balance.
                                You cannot continue with this transaction.
                            </div>
                        </c:otherwise>

                    </c:choose>

                </div>
            </div>

        </div>

        <!-- Order summary -->

        <div class="col-lg-4">

            <div class="card">
                <div class="card-body">

                    <h5 class="card-title mb-4">
                        Order Summary
                    </h5>

                    <div class="d-flex justify-content-between mb-3">

                        <span>
                            <c:choose>
                                <c:when test="${isRenewal}">
                                    Renewal Premium
                                </c:when>
                                <c:otherwise>
                                    Annual Premium
                                </c:otherwise>
                            </c:choose>
                        </span>

                        <strong>
                            <pn:money value="${amount}"/>
                        </strong>

                    </div>

                    <hr>

                    <div class="d-flex justify-content-between mb-3">
                        <strong>Total Amount</strong>
                        <strong>
                            <pn:money value="${amount}"/>
                        </strong>
                    </div>

                    <c:if test="${sufficientBalance}">
                        <div class="d-flex justify-content-between mb-4">
                            <span>Remaining Balance</span>
                            <strong>
                                <pn:money value="${remainingBalance}"/>
                            </strong>
                        </div>
                    </c:if>

                    <div class="alert alert-info small">
                        Phase 1 demonstration only.
                        No actual payment will be processed.
                    </div>

                    <form action="${ctx}/reinvest/review"
                          method="post">

                        <c:choose>

                            <c:when test="${isRenewal}">
                                <input type="hidden"
                                       name="policy"
                                       value="${policy.id}">
                            </c:when>

                            <c:otherwise>
                                <input type="hidden"
                                       name="product"
                                       value="${product.code}">
                            </c:otherwise>

                        </c:choose>

                        <c:choose>

                            <c:when test="${sufficientBalance}">
                                <button type="submit"
                                        class="btn btn-primary w-100 mb-2">
                                    Continue to Review
                                </button>
                            </c:when>

                            <c:otherwise>
                                <button type="button"
                                        class="btn btn-primary w-100 mb-2"
                                        disabled>
                                    Insufficient Balance
                                </button>
                            </c:otherwise>

                        </c:choose>

                        <a href="${ctx}/reinvest"
                           class="btn btn-outline-secondary w-100">
                            Cancel
                        </a>

                    </form>

                </div>
            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
