
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Reinvest"/>
<c:set var="activeMenu" value="reinvest"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <!-- Breadcrumb -->

    <div class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a>
        /
        Reinvest
    </div>

    <!-- Page header -->

    <div class="pn-page-header">

        <div>

            <h1>Reinvest</h1>

            <p class="pn-muted">
                Use your PayNest wallet balance to purchase
                Etiqa insurance and takaful products.
            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/wallet"
               class="btn btn-outline-secondary">

                Back to Wallet

            </a>

            <a href="${ctx}/reinvest/history"
               class="btn btn-primary">

                Reinvestment History

            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <!-- Information -->

    <div class="alert alert-light border mb-4">

        <i class="bi bi-info-circle me-2"></i>

        Choose a product below and pay directly using
        your available wallet balance.

    </div>

    <!-- Product catalogue -->

    <h5 class="mb-3">Available Products</h5>

    <c:choose>

        <c:when test="${empty products}">

            <div class="card">

                <div class="card-body text-center py-5">

                    <h5>No Products Available</h5>

                    <p class="text-muted mb-0">
                        There are currently no available products.
                        Please check again later.
                    </p>

                </div>

            </div>

        </c:when>

        <c:otherwise>

            <div class="row g-3">

                <c:forEach var="p" items="${products}">

                    <div class="col-md-6">

                        <div class="card h-100">

                            <div class="card-body d-flex flex-column">

                                <!-- Product category -->

                                <div class="d-flex justify-content-between
                                            align-items-center mb-3">

                                    <span class="badge bg-light
                                                 text-dark border">

                                        <c:out value="${p.category}"/>

                                    </span>

                                    <small class="text-muted">

                                        <i class="bi bi-wallet2 me-1"></i>

                                        Pay with Wallet

                                    </small>

                                </div>

                                <!-- Product name -->

                                <h5 class="card-title mb-1">

                                    <c:out value="${p.name}"/>

                                </h5>

                                <!-- Product code -->

                                <small class="text-muted mb-3">

                                    <c:out value="${p.code}"/>

                                </small>

                                <!-- Product description -->

                                <p class="card-text">

                                    <c:out value="${p.description}"/>

                                </p>

                                <!-- Annual premium -->

                                <div class="mt-auto">

                                    <small class="text-muted">

                                        Annual Premium

                                    </small>

                                    <h4 class="fw-bold mt-1 mb-3">

                                        <pn:money value="${p.annualPremium}"/>

                                    </h4>

                                    <!-- Product details button -->

                                    <div class="d-flex justify-content-end">

                                        <a href="${ctx}/reinvest/products/${p.code}"
                                           class="btn btn-outline-secondary">

                                            View Details

                                            <i class="bi bi-arrow-right ms-1"></i>

                                        </a>

                                    </div>

                                </div>

                            </div>

                        </div>

                    </div>

                </c:forEach>

            </div>

        </c:otherwise>

    </c:choose>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
