
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Reinvestment Receipt"/>
<c:set var="activeMenu" value="reinvest"/>
<c:set var="isRenewal"
       value="${reinvestment.type eq 'RENEWAL'}"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">Wallet</a>
        /
        <a href="${ctx}/reinvest">Reinvestment</a>
        /
        Receipt
    </div>

    <div class="pn-page-header">
        <div>
            <h1>Reinvestment Receipt</h1>

            <p class="pn-muted">
                View your completed demo transaction.
            </p>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row justify-content-center">

        <div class="col-lg-8">

            <!-- Confirmation header -->

            <div class="card mb-4">

                <div class="card-body text-center py-5">

                    <div class="display-4 text-success mb-3">
                        &#10003;
                    </div>

                    <h3 class="mb-3">

                        <c:choose>
                            <c:when test="${isRenewal}">
                                Demo Policy Renewal Confirmed
                            </c:when>

                            <c:otherwise>
                                Demo Purchase Confirmed
                            </c:otherwise>
                        </c:choose>

                    </h3>

                    <span class="badge bg-success mb-3">
                        Demo Completed
                    </span>

                    <h2 class="mb-3">
                        <pn:money value="${reinvestment.amount}"/>
                    </h2>

                    <p class="text-muted mb-0">
                        Reference Number
                    </p>

                    <strong>
                        <c:out value="${reinvestment.refNo}"/>
                    </strong>

                </div>

            </div>

            <!-- Transaction details -->

            <div class="card mb-4">

                <div class="card-body">

                    <h5 class="card-title mb-4">
                        Transaction Details
                    </h5>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Reference Number</span>
                        <strong>
                            <c:out value="${reinvestment.refNo}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Product Name</span>
                        <strong>
                            <c:out value="${product.name}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Product Code</span>
                        <strong>
                            <c:out value="${product.code}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Category</span>
                        <strong>
                            <c:out value="${product.category}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">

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

                    <div class="d-flex justify-content-between mb-3">
                        <span>Transaction Date</span>
                        <strong>
                            <pn:date value="${reinvestment.createdAt}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Payment Method</span>
                        <strong>PayNest Wallet</strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Status</span>

                        <span class="badge bg-success">
                            Demo Completed
                        </span>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between">
                        <strong>Total Amount</strong>

                        <strong>
                            <pn:money value="${reinvestment.amount}"/>
                        </strong>
                    </div>

                </div>

            </div>

            <!-- Policy renewal details -->

            <c:if test="${isRenewal and not empty policy}">

                <div class="card mb-4">

                    <div class="card-body">

                        <h5 class="card-title mb-4">
                            Policy Renewal Details
                        </h5>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Policy Number</span>
                            <strong>
                                <c:out value="${policy.policyNo}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Current Policy Status</span>
                            <strong>
                                <c:out value="${policy.status}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Current Start Date</span>
                            <strong>
                                <c:out value="${policy.startDate}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between mb-3">
                            <span>Current Expiry Date</span>
                            <strong>
                                <c:out value="${policy.endDate}"/>
                            </strong>
                        </div>

                        <div class="d-flex justify-content-between">
                            <span>Renewal Premium</span>
                            <strong>
                                <pn:money value="${reinvestment.amount}"/>
                            </strong>
                        </div>

                    </div>

                </div>

            </c:if>

            <!-- Phase 1 disclaimer -->

            <div class="alert alert-info mb-4">

                <strong>Phase 1 Demonstration</strong>

                <p class="mb-0 mt-2">

                    <c:choose>

                        <c:when test="${isRenewal}">
                            This receipt confirms a simulated
                            policy renewal. No actual payment
                            has been processed, and the policy
                            expiry date remains unchanged.
                        </c:when>

                        <c:otherwise>
                            This receipt confirms a simulated
                            product purchase. No actual payment
                            has been processed, and no new
                            policy has been issued.
                        </c:otherwise>

                    </c:choose>

                </p>

            </div>

            <!-- Navigation -->

            <div class="d-flex flex-wrap gap-2">

                <a href="${ctx}/reinvest"
                   class="btn btn-primary">
                    Back to Catalogue
                </a>

                <a href="${ctx}/wallet"
                   class="btn btn-outline-secondary">
                    Back to Wallet
                </a>

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
