
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Reinvestment History"/>
<c:set var="activeMenu" value="reinvest"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <!-- Breadcrumb -->

    <div class="pn-breadcrumb">

        <a href="${ctx}/wallet">Wallet</a>
        /
        <a href="${ctx}/reinvest">Reinvest</a>
        /
        History

    </div>

    <!-- Page header -->

    <div class="pn-page-header">

        <div>

            <h1>Reinvestment History</h1>

            <p class="pn-muted">
                View your previous insurance and takaful
                purchases and policy renewals.
            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/policies"
               class="btn btn-outline-secondary">
                My Policies
            </a>

            <a href="${ctx}/reinvest"
               class="btn btn-primary">
                Browse Products
            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <!-- Summary cards -->

    <div class="row g-3 mb-4">

        <div class="col-sm-6 col-lg-3">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Total Reinvested
                    </p>

                    <h3 class="mb-0">
                        <pn:money value="${totalAmount}"/>
                    </h3>

                </div>
            </div>

        </div>

        <div class="col-sm-6 col-lg-3">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Total Transactions
                    </p>

                    <h3 class="mb-0">
                        <c:out value="${totalTransactions}"/>
                    </h3>

                </div>
            </div>

        </div>

        <div class="col-sm-6 col-lg-3">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        New Purchases
                    </p>

                    <h3 class="mb-0">
                        <c:out value="${newPurchases}"/>
                    </h3>

                </div>
            </div>

        </div>

        <div class="col-sm-6 col-lg-3">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Policy Renewals
                    </p>

                    <h3 class="mb-0">
                        <c:out value="${renewals}"/>
                    </h3>

                </div>
            </div>

        </div>

    </div>

    <!-- Transaction history -->

    <div class="card">

        <div class="card-body">

            <h5 class="card-title mb-4">
                Reinvestment Transactions
            </h5>

            <c:choose>

                <c:when test="${empty transactions}">

                    <div class="text-center py-5">

                        <h5>No Reinvestment History</h5>

                        <p class="text-muted">
                            You have not made any reinvestment
                            transactions yet.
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
                                    <th>Reference Number</th>
                                    <th>Date</th>
                                    <th>Product</th>
                                    <th>Transaction Type</th>
                                    <th class="text-end">Amount</th>
                                    <th>Action</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach var="r"
                                           items="${transactions}">

                                    <c:set var="product"
                                           value="${products[r.productId]}"/>

                                    <tr>

                                        <!-- Reference number -->

                                        <td>

                                            <strong>
                                                <c:out value="${r.refNo}"/>
                                            </strong>

                                        </td>

                                        <!-- Transaction date -->

                                        <td>

                                            <pn:date value="${r.createdAt}"/>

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

                                        <!-- Transaction type -->

                                        <td>

                                            <c:choose>

                                                <c:when test="${r.type eq 'NEW'}">

                                                    <span class="badge bg-primary">

                                                        New Purchase

                                                    </span>

                                                </c:when>

                                                <c:when test="${r.type eq 'RENEWAL'}">

                                                    <span class="badge bg-info text-dark">

                                                        Policy Renewal

                                                    </span>

                                                </c:when>

                                                <c:otherwise>

                                                    <span class="badge bg-secondary">

                                                        <c:out value="${r.type}"/>

                                                    </span>

                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <!-- Amount -->

                                        <td class="text-end">

                                            <strong>

                                                <pn:money value="${r.amount}"/>

                                            </strong>

                                        </td>

                                        <!-- Receipt -->

                                        <td>

                                            <a href="${ctx}/reinvest/receipts/${r.refNo}"
                                               class="btn btn-outline-secondary btn-sm">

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

    <!-- Phase 1 information -->

    <div class="alert alert-info mt-4">

        <strong>Reinvestment Information</strong>

        <p class="mb-0 mt-2">
            This history contains sample transactions and
            the latest simulated reinvestment from your
            current session. No actual wallet funds are
            deducted during Phase 1.
        </p>

    </div>

    <!-- Navigation -->

    <div class="d-flex flex-wrap gap-2 mt-4">

        <a href="${ctx}/wallet"
           class="btn btn-outline-secondary">

            Back to Wallet

        </a>

        <a href="${ctx}/reinvest"
           class="btn btn-primary">

            Continue Reinvesting

        </a>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
