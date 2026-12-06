<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Charity Campaigns"/>
<c:set var="activeMenu" value="donate"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> / Donate
    </div>

    <div class="pn-page-header">
        <div>
            <h1>Charity Campaigns</h1>
            <p class="pn-muted">
                Make a difference by supporting meaningful causes
                using your PayNest wallet.
            </p>
        </div>

        <div class="pn-page-actions">
            <a href="${ctx}/donations"
               class="btn btn-primary">

                <i class="bi bi-clock-history me-1"></i>
                Donation History

            </a>

            <a href="${ctx}/wallet"
               class="btn btn-outline-secondary">
                Back to Wallet
            </a>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="alert alert-info">
        <i class="bi bi-heart-fill me-2"></i>
        Choose a charity campaign and contribute directly
        using your PayNest wallet.
    </div>

    <c:choose>

        <c:when test="${empty charities}">
            <div class="card">
                <div class="card-body text-center py-5">
                    <i class="bi bi-heart fs-1 text-muted"></i>
                    <h5 class="mt-3">No active campaigns</h5>
                    <p class="text-muted">
                        Please check again later.
                    </p>
                </div>
            </div>
        </c:when>

        <c:otherwise>

            <div class="row g-4">

                <c:forEach var="c" items="${charities}">

                    <div class="col-md-6 col-xl-4">

                        <div class="card h-100 shadow-sm">

                            <div class="card-body d-flex flex-column">

                                <div class="d-flex justify-content-between align-items-center mb-3">

                                    <i class="bi bi-heart-fill fs-2 text-warning"></i>

                                    <span class="badge bg-success">
                                        Active
                                    </span>

                                </div>

                                <div class="mb-2">
                                    <span class="badge bg-light text-dark">
                                        <c:out value="${c.category}"/>
                                    </span>
                                </div>

                                <h5 class="card-title">
                                    <c:out value="${c.name}"/>
                                </h5>

                                <p class="text-muted">
                                    <c:out value="${c.description}"/>
                                </p>

                                <div class="mt-auto">

                                    <div class="d-flex justify-content-between mb-2">
                                        <span class="text-muted">
                                            Raised
                                        </span>

                                        <strong>
                                            <pn:money value="${raisedAmounts[c.id]}"/>
                                        </strong>
                                    </div>

                                    <progress class="w-100"
                                              value="${progress[c.id]}"
                                              max="100">
                                        ${progress[c.id]}%
                                    </progress>

                                    <div class="d-flex justify-content-between mt-2 mb-3">

                                        <small class="text-muted">
                                            Target:
                                            <pn:money value="${c.targetAmount}"/>
                                        </small>

                                        <small class="fw-bold">
                                            ${progress[c.id]}%
                                        </small>

                                    </div>

                                    <a href="${ctx}/donate/${c.id}"
                                       class="btn btn-primary w-100">

                                        <i class="bi bi-heart me-1"></i>
                                        Donate Now

                                    </a>

                                </div>

                            </div>

                        </div>

                    </div>

                </c:forEach>

            </div>

        </c:otherwise>

    </c:choose>

    <div class="alert alert-light border mt-4">
        <small class="text-muted">
            Phase 1 demonstration: Campaign information and
            fundraising amounts are simulated.
        </small>
    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
