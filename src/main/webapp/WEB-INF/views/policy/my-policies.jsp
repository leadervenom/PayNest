
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="My Policies"/>
<c:set var="activeMenu" value="policies"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">Wallet</a>
        /
        My Policies
    </div>

    <div class="pn-page-header">

        <div>
            <h1>My Policies</h1>

            <p class="pn-muted">
                View and manage your existing insurance
                and takaful policies.
            </p>
        </div>

        <div class="pn-page-actions">
            <a href="${ctx}/reinvest"
               class="btn btn-primary">
                Browse Products
            </a>
        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <!-- Policy summary -->

    <div class="row g-3 mb-4">

        <div class="col-sm-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Total Policies
                    </p>

                    <h2 class="mb-0">
                        <c:out value="${totalPolicies}"/>
                    </h2>

                </div>
            </div>
        </div>

        <div class="col-sm-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Active Policies
                    </p>

                    <h2 class="text-success mb-0">
                        <c:out value="${activeCount}"/>
                    </h2>

                </div>
            </div>
        </div>

        <div class="col-sm-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Expiring Soon
                    </p>

                    <h2 class="text-warning mb-0">
                        <c:out value="${expiringCount}"/>
                    </h2>

                </div>
            </div>
        </div>

        <div class="col-sm-6 col-lg-3">
            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Expired Policies
                    </p>

                    <h2 class="text-danger mb-0">
                        <c:out value="${expiredCount}"/>
                    </h2>

                </div>
            </div>
        </div>

    </div>

    <!-- Expiry reminder -->

    <c:if test="${expiringCount gt 0}">

        <div class="alert alert-warning mb-4">

            <strong>Policy Renewal Reminder</strong>

            <p class="mb-0 mt-2">
                You have
                <c:out value="${expiringCount}"/>
                active policy or policies expiring within
                the next 30 days.

                Renew your eligible policies using your
                PayNest Wallet.
            </p>

        </div>

    </c:if>

    <!-- Policy list -->

    <div class="card">

        <div class="card-body">

            <h5 class="card-title mb-4">
                Your Insurance and Takaful Policies
            </h5>

            <c:choose>

                <c:when test="${empty policies}">

                    <div class="text-center py-5">

                        <h5>No Policies Found</h5>

                        <p class="text-muted">
                            You do not have any existing policies.
                            Browse our product catalogue to get started.
                        </p>

                        <a href="${ctx}/reinvest"
                           class="btn btn-primary">
                            Browse Products
                        </a>

                    </div>

                </c:when>

                <c:otherwise>

                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead class="table-light">

                                <tr>
                                    <th>Policy Number</th>
                                    <th>Product</th>
                                    <th>Start Date</th>
                                    <th>Expiry Date</th>
                                    <th>Premium</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach var="p"
                                           items="${policies}">

                                    <c:set var="product"
                                           value="${products[p.productId]}"/>

                                    <c:set var="days"
                                           value="${daysUntilExpiry[p.id]}"/>

                                    <tr>

                                        <!-- Policy number -->

                                        <td>
                                            <strong>
                                                <c:out value="${p.policyNo}"/>
                                            </strong>
                                        </td>

                                        <!-- Product -->

                                        <td>

                                            <c:choose>

                                                <c:when test="${not empty product}">

                                                    <div class="fw-semibold">
                                                        <c:out value="${product.name}"/>
                                                    </div>

                                                    <small class="text-muted">
                                                        <c:out value="${product.category}"/>
                                                    </small>

                                                </c:when>

                                                <c:otherwise>
                                                    Product unavailable
                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <!-- Start date -->

                                        <td>
                                            <c:out value="${p.startDate}"/>
                                        </td>

                                        <!-- Expiry date -->

                                        <td>

                                            <c:out value="${p.endDate}"/>

                                            <c:if test="${p.status eq 'ACTIVE'
                                                    and days ge 0
                                                    and days le 30}">

                                                <div class="mt-1">

                                                    <span class="badge bg-warning text-dark">

                                                        <c:choose>

                                                            <c:when test="${days eq 0}">
                                                                Expires today
                                                            </c:when>

                                                            <c:otherwise>
                                                                <c:out value="${days}"/>
                                                                days left
                                                            </c:otherwise>

                                                        </c:choose>

                                                    </span>

                                                </div>

                                            </c:if>

                                        </td>

                                        <!-- Premium -->

                                        <td>
                                            <strong>
                                                <pn:money value="${p.premium}"/>
                                            </strong>
                                        </td>

                                        <!-- Status -->

                                        <td>

                                            <c:choose>

                                                <c:when test="${p.status eq 'ACTIVE'}">

                                                    <span class="badge bg-success">
                                                        Active
                                                    </span>

                                                </c:when>

                                                <c:when test="${p.status eq 'EXPIRED'}">

                                                    <span class="badge bg-danger">
                                                        Expired
                                                    </span>

                                                </c:when>

                                                <c:when test="${p.status eq 'LAPSED'}">

                                                    <span class="badge bg-warning text-dark">
                                                        Lapsed
                                                    </span>

                                                </c:when>

                                                <c:otherwise>

                                                    <span class="badge bg-secondary">
                                                        <c:out value="${p.status}"/>
                                                    </span>

                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <!-- Renewal action -->

                                        <td>

                                            <c:choose>

                                                <c:when test="${renewablePolicies[p.id]}">

                                                    <a href="${ctx}/reinvest/checkout?policy=${p.id}"
                                                       class="btn btn-primary btn-sm">

                                                        Renew

                                                    </a>

                                                </c:when>

                                                <c:otherwise>

                                                    <button type="button"
                                                            class="btn btn-outline-secondary btn-sm"
                                                            disabled>

                                                        Unavailable

                                                    </button>

                                                </c:otherwise>

                                            </c:choose>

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

    <!-- Information -->

    <div class="alert alert-info mt-4">

        <strong>About Policy Renewals</strong>

        <p class="mb-0 mt-2">
            Eligible policies can be renewed using your
            PayNest Wallet. Phase 1 renewals are simulated
            and do not change your actual wallet balance
            or policy expiry date.
        </p>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
