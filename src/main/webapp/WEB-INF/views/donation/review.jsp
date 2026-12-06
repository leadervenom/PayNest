<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Review Donation"/>
<c:set var="activeMenu" value="donate"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/donate">Donate</a> /
        Review Donation
    </div>

    <div class="pn-page-header">
        <div>
            <h1>Review Donation</h1>
            <p class="pn-muted">
                Please review your donation details before confirming.
            </p>
        </div>

        <div class="pn-page-actions">
            <a href="${ctx}/donate/${charity.id}"
               class="btn btn-outline-secondary">
                Back to Campaign
            </a>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-4">

        <div class="col-lg-7">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h5 class="mb-4">
                        <i class="bi bi-heart-fill text-warning me-2"></i>
                        Donation Summary
                    </h5>

                    <div class="mb-3">
                        <small class="text-muted">
                            Charity Campaign
                        </small>

                        <h4 class="mt-1">
                            <c:out value="${charity.name}"/>
                        </h4>
                    </div>

                    <p class="text-muted">
                        <c:out value="${charity.description}"/>
                    </p>

                    <hr>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Category</span>
                        <strong>
                            <c:out value="${charity.category}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Donation Type</span>

                        <c:choose>
                            <c:when test="${donation.anonymous}">
                                <span class="badge bg-secondary">
                                    Anonymous
                                </span>
                            </c:when>

                            <c:otherwise>
                                <span class="badge bg-success">
                                    Named Donation
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Payment Method</span>
                        <strong>PayNest Wallet</strong>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between align-items-center">
                        <strong>Donation Amount</strong>

                        <strong class="fs-3">
                            <pn:money value="${donation.amount}"/>
                        </strong>
                    </div>

                </div>

            </div>

            <div class="alert alert-info mt-4">
                <i class="bi bi-info-circle me-2"></i>
                Phase 1 demonstration. No actual payment
                will be deducted from your wallet.
            </div>

        </div>

        <div class="col-lg-5">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h5 class="mb-4">Payment Summary</h5>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">
                            Current Wallet Balance
                        </span>

                        <strong>
                            <pn:money value="${balance}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span class="text-muted">Donation Amount</span>

                        <strong class="text-danger">
                            -<pn:money value="${donation.amount}"/>
                        </strong>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between mb-4">
                        <span>Projected Remaining Balance</span>

                        <strong>
                            <pn:money value="${remainingBalance}"/>
                        </strong>
                    </div>

                    <form method="post"
                          action="${ctx}/donate/confirm">

                        <input type="hidden"
                               name="token"
                               value="${donationToken}">

                        <div class="form-check mb-4">

                            <input type="checkbox"
                                   class="form-check-input"
                                   id="confirmed"
                                   name="confirmed"
                                   value="true"
                                   required>

                            <label class="form-check-label"
                                   for="confirmed">

                                I confirm that the donation
                                details are correct.

                            </label>

                        </div>

                        <button type="submit"
                                class="btn btn-primary w-100 mb-2">

                            <i class="bi bi-check-circle me-1"></i>
                            Confirm Donation

                        </button>

                        <a href="${ctx}/donate/${charity.id}"
                           class="btn btn-outline-secondary w-100 mb-2">
                            Back
                        </a>

                        <a href="${ctx}/donate"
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