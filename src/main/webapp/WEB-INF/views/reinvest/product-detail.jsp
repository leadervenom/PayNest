
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Product Details"/>
<c:set var="activeMenu" value="reinvest"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <nav class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/reinvest">Reinvest</a> /
        Product Details
    </nav>

    <div class="pn-page-header">
        <div>
            <h1><c:out value="${product.name}"/></h1>
            <p class="pn-muted">
                Review the product information before proceeding.
            </p>
        </div>

        <div class="pn-page-actions">
            <a class="btn btn-outline-secondary"
               href="${ctx}/reinvest">
                <i class="bi bi-arrow-left me-1"></i>
                Back to Products
            </a>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-3">

        <div class="col-12 col-lg-8">

            <div class="card mb-3">

                <div class="card-header">
                    <strong>Product Information</strong>
                </div>

                <div class="card-body">

                    <span class="badge bg-light text-dark border mb-3">
                        <c:out value="${product.category}"/>
                    </span>

                    <h2 class="h5">
                        <c:out value="${product.name}"/>
                    </h2>

                    <p class="pn-muted small">
                        Product Code:
                        <c:out value="${product.code}"/>
                    </p>

                    <hr>

                    <h3 class="h6">Description</h3>

                    <p>
                        <c:out value="${product.description}"/>
                    </p>

                    <h3 class="h6 mt-4">Product Benefits</h3>

                    <ul class="mb-0">
                        <li>
                            <c:out value="${product.description}"/>
                        </li>
                        <li>Convenient payment using PayNest wallet.</li>
                        <li>View your purchased policy in My Policies.</li>
                    </ul>

                </div>

            </div>

        </div>

        <div class="col-12 col-lg-4">

            <div class="card">

                <div class="card-header">
                    <strong>Payment Summary</strong>
                </div>

                <div class="card-body">

                    <p class="pn-muted mb-1">
                        Annual Premium
                    </p>

                    <h2 class="mb-4">
                        <pn:money value="${product.annualPremium}"/>
                    </h2>

                    <hr>

                    <p class="pn-muted small mb-1">
                        Payment Method
                    </p>

                    <p>
                        <i class="bi bi-wallet2 me-2"></i>
                        PayNest Wallet
                    </p>

                    <div class="alert alert-light border small">
                        <i class="bi bi-info-circle me-1"></i>
                        Your wallet balance will be checked
                        during checkout.
                    </div>

                    <div class="d-grid gap-2">

                        <a class="btn btn-primary"
                           href="${ctx}/reinvest/checkout?product=${product.code}">
                            Proceed to Checkout
                            <i class="bi bi-arrow-right ms-1"></i>
                        </a>

                        <a class="btn btn-outline-secondary"
                           href="${ctx}/reinvest">
                            Cancel
                        </a>

                    </div>

                </div>

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
