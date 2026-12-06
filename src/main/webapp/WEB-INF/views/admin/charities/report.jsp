<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Donation Report"/>
<c:set var="activeMenu" value="charities"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb d-print-none">

        Administration /
        <a href="${ctx}/admin/charities">Charities</a> /
        Donation Report

    </div>

    <div class="pn-page-header">

        <div>

            <h1>Donation Report</h1>

            <p class="pn-muted">
                Review fundraising performance and donor statistics.
            </p>

        </div>

        <div class="pn-page-actions d-print-none">

            <a href="${ctx}/admin/charities"
               class="btn btn-outline-secondary">
                Back to Charities
            </a>

            <button type="button"
                    class="btn btn-primary"
                    onclick="window.print()">

                <i class="bi bi-printer me-1"></i>
                Print Report

            </button>

        </div>

    </div>

    <div class="row g-3 mb-4">

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <small class="text-muted">
                        Total Campaign Funds Raised
                    </small>

                    <h3 class="mt-2 mb-0">

                        <pn:money value="${totalRaised}"/>

                    </h3>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <small class="text-muted">
                        Total Fundraising Target
                    </small>

                    <h3 class="mt-2 mb-0">

                        <pn:money value="${totalTarget}"/>

                    </h3>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <small class="text-muted">
                        Recorded Donations
                    </small>

                    <h3 class="mt-2 mb-0">

                        ${totalDonations}

                    </h3>

                </div>

            </div>

        </div>

        <div class="col-md-6 col-xl-3">

            <div class="card h-100 shadow-sm">

                <div class="card-body">

                    <small class="text-muted">
                        Unique Recorded Donors
                    </small>

                    <h3 class="mt-2 mb-0">

                        ${uniqueDonors}

                    </h3>

                </div>

            </div>

        </div>

    </div>

    <div class="card shadow-sm mb-4">

        <div class="card-header bg-transparent py-3">

            <h5 class="mb-0">

                <i class="bi bi-bar-chart me-2"></i>
                Campaign Performance

            </h5>

        </div>

        <div class="card-body">

            <div class="table-responsive">

                <table class="table table-hover align-middle">

                    <thead>

                        <tr>
                            <th>Campaign</th>
                            <th>Target</th>
                            <th>Raised</th>
                            <th>Progress</th>
                            <th>Recorded Donations</th>
                            <th>Recorded Donors</th>
                            <th>Recorded Amount</th>
                        </tr>

                    </thead>

                    <tbody>

                        <c:forEach var="ch" items="${charities}">

                            <tr>

                                <td>

                                    <strong>
                                        <c:out value="${ch.name}"/>
                                    </strong>

                                    <div class="small text-muted">
                                        <c:out value="${ch.category}"/>
                                    </div>

                                </td>

                                <td>
                                    <pn:money value="${ch.targetAmount}"/>
                                </td>

                                <td>
                                    <pn:money value="${raisedAmounts[ch.id]}"/>
                                </td>

                                <td>

                                    <progress class="w-100"
                                              value="${progress[ch.id]}"
                                              max="100">

                                        ${progress[ch.id]}%

                                    </progress>

                                    <small>
                                        ${progress[ch.id]}%
                                    </small>

                                </td>

                                <td>
                                    ${donationCounts[ch.id]}
                                </td>

                                <td>
                                    ${donorCounts[ch.id]}
                                </td>

                                <td>
                                    <pn:money value="${recordedTotals[ch.id]}"/>
                                </td>

                            </tr>

                        </c:forEach>

                    </tbody>

                    <tfoot>

                        <tr class="fw-bold">

                            <td>Total</td>

                            <td>
                                <pn:money value="${totalTarget}"/>
                            </td>

                            <td>
                                <pn:money value="${totalRaised}"/>
                            </td>

                            <td>-</td>

                            <td>${totalDonations}</td>

                            <td>${uniqueDonors} unique</td>

                            <td>
                                <pn:money value="${recordedTotal}"/>
                            </td>

                        </tr>

                    </tfoot>

                </table>

            </div>

        </div>

    </div>

    <div class="row g-4">

        <div class="col-md-6">

            <div class="card h-100 shadow-sm">

                <div class="card-body p-4">

                    <h5 class="mb-4">Donation Record Summary</h5>

                    <div class="d-flex justify-content-between mb-3">

                        <span>Total Recorded Amount</span>

                        <strong>
                            <pn:money value="${recordedTotal}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span>Named Donations</span>

                        <strong>
                            ${totalDonations - anonymousCount}
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between">

                        <span>Anonymous Donations</span>

                        <strong>
                            ${anonymousCount}
                        </strong>

                    </div>

                </div>

            </div>

        </div>

        <div class="col-md-6">

            <div class="card h-100 shadow-sm">

                <div class="card-body p-4">

                    <h5 class="mb-4">Fundraising Summary</h5>

                    <div class="d-flex justify-content-between mb-3">

                        <span>Combined Target</span>

                        <strong>
                            <pn:money value="${totalTarget}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between mb-3">

                        <span>Campaign Funds Raised</span>

                        <strong>
                            <pn:money value="${totalRaised}"/>
                        </strong>

                    </div>

                    <div class="d-flex justify-content-between">

                        <span>Remaining Target</span>

                        <strong>
                            <pn:money value="${totalTarget - totalRaised}"/>
                        </strong>

                    </div>

                </div>

            </div>

        </div>

    </div>

    <div class="alert alert-info mt-4">

        <i class="bi bi-info-circle me-2"></i>

        Phase 1 demonstration: Campaign fundraising totals
        are simulated aggregate amounts. Recorded donations
        and donor counts are calculated separately from the
        predefined demo transaction records. Session-only
        customer donations are not included in this report.

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>