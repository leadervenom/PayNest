<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Donation Receipt"/>
<c:set var="activeMenu" value="donate"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb d-print-none">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/donate">Donate</a> /
        Donation Receipt
    </div>

    <div class="pn-page-header">

        <div>
            <h1>Donation Receipt</h1>
            <p class="pn-muted">
                Thank you for supporting this charity campaign.
            </p>
        </div>

        <div class="pn-page-actions d-print-none">

            <button type="button"
                    class="btn btn-outline-primary"
                    onclick="window.print()">

                <i class="bi bi-printer me-1"></i>
                Print Receipt

            </button>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row justify-content-center">

        <div class="col-lg-8">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <div class="text-center mb-4">

                        <i class="bi bi-check-circle-fill text-success display-4"></i>

                        <h3 class="mt-3">
                            Thank You for Your Donation!
                        </h3>

                        <span class="badge bg-success mb-3">
                            Demo Completed
                        </span>

                        <p class="text-muted">
                            Donation Amount
                        </p>

                        <h1>
                            <pn:money value="${donation.amount}"/>
                        </h1>

                        <p class="text-muted">
                            Reference:
                            <strong>
                                <c:out value="${donation.refNo}"/>
                            </strong>
                        </p>

                    </div>

                    <hr>

                    <h5 class="mb-4">Transaction Details</h5>

                    <div class="d-flex justify-content-between mb-3">

                        <span class="text-muted">
                            Reference Number
                        </span>

                        <strong>
                            <c:out value="${donation.refNo}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span class="text-muted">
                            Charity Campaign
                        </span>

                        <strong>
                            <c:out value="${charity.name}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span class="text-muted">Category</span>

                        <strong>
                            <c:out value="${charity.category}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span class="text-muted">
                            Transaction Date
                        </span>

                        <strong>
                            <pn:date value="${donation.createdAt}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span class="text-muted">Donation Type</span>

                        <c:choose>
                            <c:when test="${donation.anonymous}">
                                <strong>Anonymous</strong>
                            </c:when>

                            <c:otherwise>
                                <strong>Named Donation</strong>
                            </c:otherwise>
                        </c:choose>

                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Payment Method</span>
                        <strong>PayNest Wallet</strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Status</span>

                        <span class="badge bg-success">
                            Demo Completed
                        </span>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between align-items-center mb-4">

                        <strong>Total Donation</strong>

                        <strong class="fs-4">
                            <pn:money value="${donation.amount}"/>
                        </strong>

                    </div>

                    <div class="alert alert-info">

                        <i class="bi bi-info-circle me-2"></i>

                        This is a Phase 1 demonstration receipt.
                        No actual funds were transferred or
                        deducted from your wallet.

                    </div>

                    <div class="d-flex flex-wrap gap-2 d-print-none">
                        <a href="${ctx}/donations"
                           class="btn btn-outline-primary">

                            <i class="bi bi-clock-history me-1"></i>
                            View Donation History

                        </a>


                        <a href="${ctx}/donate"
                           class="btn btn-primary">

                            <i class="bi bi-heart me-1"></i>
                            Donate Again

                        </a>

                        <a href="${ctx}/wallet"
                           class="btn btn-outline-secondary">
                            Back to Wallet
                        </a>

                    </div>

                </div>

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>