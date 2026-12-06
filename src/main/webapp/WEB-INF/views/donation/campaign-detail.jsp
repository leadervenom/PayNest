<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Campaign Details"/>
<c:set var="activeMenu" value="donate"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/donate">Donate</a> /
        Campaign Details
    </div>

    <div class="pn-page-header">

        <div>
            <h1><c:out value="${charity.name}"/></h1>
            <p class="pn-muted">
                Support this campaign using your PayNest wallet.
            </p>
        </div>

        <div class="pn-page-actions">
            <a href="${ctx}/donate"
               class="btn btn-outline-secondary">
                Back to Campaigns
            </a>
        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-4">

        <div class="col-lg-7">

            <div class="card shadow-sm mb-4">

                <div class="card-body p-4">

                    <div class="d-flex justify-content-between align-items-center mb-3">

                        <i class="bi bi-heart-fill fs-1 text-warning"></i>

                        <span class="badge bg-success">
                            Active Campaign
                        </span>

                    </div>

                    <span class="badge bg-light text-dark mb-3">
                        <c:out value="${charity.category}"/>
                    </span>

                    <h3>
                        <c:out value="${charity.name}"/>
                    </h3>

                    <p class="text-muted">
                        <c:out value="${charity.description}"/>
                    </p>

                    <hr>

                    <h5 class="mb-3">Fundraising Progress</h5>

                    <div class="d-flex justify-content-between mb-2">

                        <span class="text-muted">Amount Raised</span>

                        <strong class="fs-5">
                            <pn:money value="${raisedAmount}"/>
                        </strong>

                    </div>

                    <progress class="w-100"
                              value="${progress}"
                              max="100">
                        ${progress}%
                    </progress>

                    <div class="d-flex justify-content-between mt-2">

                        <span class="text-muted">
                            Target:
                            <pn:money value="${charity.targetAmount}"/>
                        </span>

                        <strong>${progress}% funded</strong>

                    </div>

                </div>

            </div>

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h5>
                        <i class="bi bi-info-circle me-2"></i>
                        Donation Information
                    </h5>

                    <p class="text-muted">
                        Your contribution supports the objectives
                        of this charity campaign.
                    </p>

                    <ul class="mb-0">
                        <li>Donate directly using your PayNest wallet.</li>
                        <li>Choose a preset or custom donation amount.</li>
                        <li>Choose whether to donate anonymously.</li>
                        <li>Review your details before confirming.</li>
                    </ul>

                </div>

            </div>

        </div>

        <div class="col-lg-5">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h4 class="mb-4">Make a Donation</h4>

                    <div class="alert alert-light border">

                        <div class="text-muted">
                            <i class="bi bi-wallet2 me-2"></i>
                            Available Wallet Balance
                        </div>

                        <div class="fs-4 fw-bold mt-1">
                            <pn:money value="${balance}"/>
                        </div>

                    </div>

                    <form method="post"
                          action="${ctx}/donate/review">

                        <input type="hidden"
                               name="charityId"
                               value="${charity.id}">

                        <label class="form-label fw-semibold">
                            Select Donation Amount
                        </label>

                        <div class="row g-2 mb-3">

                            <div class="col-4">

                                <input type="radio"
                                       class="btn-check"
                                       name="quickAmount"
                                       id="amount10"
                                       value="10">

                                <label class="btn btn-outline-primary w-100"
                                       for="amount10">
                                    RM 10
                                </label>

                            </div>

                            <div class="col-4">

                                <input type="radio"
                                       class="btn-check"
                                       name="quickAmount"
                                       id="amount20"
                                       value="20"
                                       checked>

                                <label class="btn btn-outline-primary w-100"
                                       for="amount20">
                                    RM 20
                                </label>

                            </div>

                            <div class="col-4">

                                <input type="radio"
                                       class="btn-check"
                                       name="quickAmount"
                                       id="amount50"
                                       value="50">

                                <label class="btn btn-outline-primary w-100"
                                       for="amount50">
                                    RM 50
                                </label>

                            </div>

                        </div>

                        <div class="mb-3">

                            <label for="customAmount"
                                   class="form-label fw-semibold">
                                Custom Amount (Optional)
                            </label>

                            <div class="input-group">

                                <span class="input-group-text">RM</span>

                                <input type="number"
                                       class="form-control"
                                       id="customAmount"
                                       name="customAmount"
                                       min="0.01"
                                       max="${balance}"
                                       step="0.01"
                                       placeholder="Enter amount">

                            </div>

                            <div class="form-text">
                                A custom amount overrides the selected
                                quick donation amount.
                            </div>

                        </div>

                        <div class="form-check mb-4">

                            <input class="form-check-input"
                                   type="checkbox"
                                   name="anonymous"
                                   id="anonymous"
                                   value="true">

                            <label class="form-check-label"
                                   for="anonymous">
                                Donate anonymously
                            </label>

                        </div>

                        <hr>

                        <div class="d-flex justify-content-between mb-3">

                            <span class="text-muted">
                                Payment Method
                            </span>

                            <strong>PayNest Wallet</strong>

                        </div>

                        <div class="alert alert-info">

                            <small>
                                Donation review and confirmation
                                will be enabled in PAYN-42.
                            </small>

                        </div>

                        <button type="submit"
                                class="btn btn-primary w-100 mb-2"
                                disabled>

                            Continue to Review
                            <i class="bi bi-arrow-right ms-1"></i>

                        </button>

                        <a href="${ctx}/donate"
                           class="btn btn-outline-secondary w-100">
                            Cancel
                        </a>

                    </form>

                </div>

            </div>

        </div>

    </div>

    <div class="alert alert-light border mt-4">

        <small class="text-muted">
            Phase 1 demonstration: No actual donation or wallet
            deduction will occur.
        </small>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
