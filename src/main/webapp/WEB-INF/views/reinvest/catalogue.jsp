
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Reinvest"/>
<c:set var="activeMenu" value="reinvest"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <nav class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> / Reinvest
    </nav>

    <div class="pn-page-header">
        <div>
            <h1>Reinvest</h1>
            <p class="pn-muted">
                Use your PayNest wallet balance to purchase
                Etiqa insurance and takaful products.
            </p>
        </div>

        <div class="pn-page-actions">
            <a class="btn btn-outline-secondary"
               href="${ctx}/wallet">
                Back to Wallet
            </a>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="alert alert-light border mb-4">
        <i class="bi bi-info-circle me-2"></i>
        Choose a product below and pay directly using
        your available wallet balance.
    </div>

    <h2 class="h5 mb-3">Available Products</h2>

    <c:if test="${empty products}">
        <div class="card">
            <div class="card-body pn-empty">
                No products are currently available.
            </div>
        </div>
    </c:if>

    <div class="row g-3">

        <c:forEach var="p" items="${products}">

            <div class="col-12 col-md-6">

                <div class="card h-100">

                    <div class="card-body d-flex flex-column">

                        <div class="d-flex justify-content-between
                                    align-items-center mb-3">

                            <span class="badge bg-light text-dark border">
                                <c:out value="${p.category}"/>
                            </span>

                            <span class="small pn-muted">
                                <i class="bi bi-wallet2 me-1"></i>
                                Pay with Wallet
                            </span>

                        </div>

                        <h3 class="h5">
                            <c:out value="${p.name}"/>
                        </h3>

                        <p class="small pn-muted">
                            <c:out value="${p.code}"/>
                        </p>

                        <p>
                            <c:out value="${p.description}"/>
                        </p>

                        <div class="mt-auto">

                            <p class="pn-muted small mb-1">
                                Annual Premium
                            </p>

                            <h4 class="mb-3">
                                <pn:money value="${p.annualPremium}"/>
                            </h4>

                            <div class="d-flex justify-content-end">
                                <a class="btn btn-outline-secondary"
                                   href="${ctx}/reinvest/products/${p.code}">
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

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
