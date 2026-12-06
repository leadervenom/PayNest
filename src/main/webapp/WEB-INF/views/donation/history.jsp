<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Donation History"/>
<c:set var="activeMenu" value="donate"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/donate">Donate</a> /
        Donation History
    </div>

    <div class="pn-page-header">

        <div>

            <h1>Donation History</h1>

            <p class="pn-muted">
                View your previous charity contributions
                and donation receipts.
            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/wallet"
               class="btn btn-outline-secondary">
                Back to Wallet
            </a>

            <a href="${ctx}/donate"
               class="btn btn-primary">

                <i class="bi bi-heart me-1"></i>
                Donate Again

            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-3 mb-4">

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>

                            <small class="text-muted">
                                Total Donated
                            </small>

                            <h3 class="mt-2 mb-0">

                                <pn:money value="${totalDonated}"/>

                            </h3>

                        </div>

                        <i class="bi bi-wallet2 fs-3 text-warning"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>

                            <small class="text-muted">
                                Total Donations
                            </small>

                            <h3 class="mt-2 mb-0">
                                ${totalDonations}
                            </h3>

                        </div>

                        <i class="bi bi-heart-fill fs-3 text-warning"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>

                            <small class="text-muted">
                                Named Donations
                            </small>

                            <h3 class="mt-2 mb-0">
                                ${namedCount}
                            </h3>

                        </div>

                        <i class="bi bi-person-check fs-3 text-success"></i>

                    </div>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <div class="d-flex justify-content-between">

                        <div>

                            <small class="text-muted">
                                Anonymous Donations
                            </small>

                            <h3 class="mt-2 mb-0">
                                ${anonymousCount}
                            </h3>

                        </div>

                        <i class="bi bi-incognito fs-3 text-secondary"></i>

                    </div>

                </div>

            </div>

        </div>

    </div>

    <div class="card shadow-sm">

        <div class="card-header bg-transparent py-3">

            <h5 class="mb-0">

                <i class="bi bi-clock-history me-2"></i>
                Donation Transactions

            </h5>

        </div>

        <div class="card-body">

            <c:choose>

                <c:when test="${empty donations}">

                    <div class="text-center py-5">

                        <i class="bi bi-heart fs-1 text-muted"></i>

                        <h5 class="mt-3">
                            No donations yet
                        </h5>

                        <p class="text-muted">
                            Your donation transactions
                            will appear here.
                        </p>

                        <a href="${ctx}/donate"
                           class="btn btn-primary">

                            Browse Charity Campaigns

                        </a>

                    </div>

                </c:when>

                <c:otherwise>

                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead>

                                <tr>
                                    <th>Reference No.</th>
                                    <th>Date</th>
                                    <th>Charity Campaign</th>
                                    <th>Donation Type</th>
                                    <th>Amount</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach var="d" items="${donations}">

                                    <tr>

                                        <td>

                                            <strong>
                                                <c:out value="${d.refNo}"/>
                                            </strong>

                                        </td>

                                        <td>

                                            <pn:date value="${d.createdAt}"/>

                                        </td>

                                        <td>

                                            <c:choose>

                                                <c:when test="${not empty charities[d.charityId]}">

                                                    <div class="fw-semibold">

                                                        <c:out value="${charities[d.charityId].name}"/>

                                                    </div>

                                                    <small class="text-muted">

                                                        <c:out value="${charities[d.charityId].category}"/>

                                                    </small>

                                                </c:when>

                                                <c:otherwise>
                                                    Campaign unavailable
                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <td>

                                            <c:choose>

                                                <c:when test="${d.anonymous}">

                                                    <span class="badge bg-secondary">
                                                        Anonymous
                                                    </span>

                                                </c:when>

                                                <c:otherwise>

                                                    <span class="badge bg-success">
                                                        Named
                                                    </span>

                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <td>

                                            <strong>

                                                <pn:money value="${d.amount}"/>

                                            </strong>

                                        </td>

                                        <td>

                                            <span class="badge bg-success">
                                                Demo Completed
                                            </span>

                                        </td>

                                        <td>

                                            <a href="${ctx}/donations/${d.refNo}"
                                               class="btn btn-sm btn-outline-primary">

                                                <i class="bi bi-receipt me-1"></i>
                                                View Receipt

                                            </a>

                                        </td>

                                    </tr>

                                </c:forEach>

                            </tbody>

                        </table>

                    </div>

                </c:otherwise>

            </c:choose>

        </div>

    </div>

    <div class="alert alert-info mt-4">

        <i class="bi bi-info-circle me-2"></i>

        Phase 1 demonstration: Donation history contains
        predefined demo transactions and the latest
        confirmed donation from your current session.
        No actual wallet deductions have occurred.

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>