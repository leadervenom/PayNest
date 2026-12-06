
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Review Purchase"/>
<c:set var="activeMenu" value="reinvest"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>

<main class="pn-content">

    <nav class="pn-breadcrumb">
        <a href="${ctx}/wallet">My Wallet</a> /
        <a href="${ctx}/reinvest">Reinvest</a> /
        <a href="${ctx}/reinvest/checkout?product=${product.code}">
            Checkout
        </a> /
        Review
    </nav>

    <div class="pn-page-header">
        <div>
            <h1>Review Purchase</h1>
            <p class="pn-muted">
                Please review your purchase details before confirming.
            </p>
        </div>

        <div class="pn-page-actions">
            <a class="btn btn-outline-secondary"
               href="${ctx}/reinvest/checkout?product=${product.code}">
                Back to Checkout
            </a>
        </div>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-3">

        <div class="col-12 col-lg-8">

            <div class="card mb-3">

                <div class="card-header">
                    <strong>Purchase Details</strong>
                </div>

                <div class="card-body">

                    <dl class="row mb-0">

                        <dt class="col-sm-5">Product Name</dt>
                        <dd class="col-sm-7">
                            <c:out value="${product.name}"/>
                        </dd>

                        <dt class="col-sm-5">Product Code</dt>
                        <dd class="col-sm-7">
                            <c:out value="${product.code}"/>
                        </dd>

                        <dt class="col-sm-5">Category</dt>
                        <dd class="col-sm-7">
                            <c:out value="${product.category}"/>
                        </dd>

                        <dt class="col-sm-5">Transaction Type</dt>
                        <dd class="col-sm-7">New Purchase</dd>

                        <dt class="col-sm-5">Payment Method</dt>
                        <dd class="col-sm-7">PayNest Wallet</dd>

                        <dt class="col-sm-5">Annual Premium</dt>
                        <dd class="col-sm-7">
                            <pn:money value="${amount}"/>
                        </dd>

                    </dl>

                </div>

            </div>

            <div class="card">

                <div class="card-header">
                    <strong>Wallet Summary</strong>
                </div>

                <div class="card-body">

                    <div class="d-flex justify-content-between mb-3">
                        <span>Current Wallet Balance</span>
                        <strong>
                            <pn:money value="${balance}"/>
                        </strong>
                    </div>

                    <div class="d-flex justify-content-between mb-3">
                        <span>Purchase Amount</span>
                        <strong class="text-danger">
                            - <pn:money value="${amount}"/>
                        </strong>
                    </div>

                    <hr>

                    <div class="d-flex justify-content-between">
                        <strong>Remaining Balance</strong>
                        <strong class="text-success">
                            <pn:money value="${remainingBalance}"/>
                        </strong>
                    </div>

                </div>

            </div>

        </div>

        <div class="col-12 col-lg-4">

            <div class="card">

                <div class="card-header">
                    <strong>Confirm Purchase</strong>
                </div>

                <div class="card-body">

                    <p class="pn-muted mb-1">
                        Total Payment
                    </p>

                    <h2 class="mb-4">
                        <pn:money value="${amount}"/>
                    </h2>

                    <div class="alert alert-warning small">
                        Please ensure that all purchase details
                        are correct before confirming.
                    </div>

                    <div class="alert alert-light border small">
                        This is a Phase 1 demonstration.
                        No actual payment will be processed.
                    </div>

                    <form method="post"
                          action="${ctx}/reinvest/confirm">

                        <input type="hidden"
                               name="product"
                               value="${product.code}"/>

                        <div class="form-check mb-3">

                            <input class="form-check-input"
                                   type="checkbox"
                                   id="confirmDetails"
                                   name="confirmed"
                                   value="true"
                                   required/>

                            <label class="form-check-label"
                                   for="confirmDetails">
                                I have reviewed and confirmed
                                the purchase details.
                            </label>

                        </div>

                        <div class="d-grid gap-2">

                            <button type="submit"
                                    class="btn btn-primary">
                                <i class="bi bi-check-circle me-1"></i>
                                Confirm Purchase
                            </button>

                            <a class="btn btn-outline-secondary"
                               href="${ctx}/reinvest/checkout?product=${product.code}">
                                Back to Checkout
                            </a>

                            <a class="btn btn-outline-secondary"
                               href="${ctx}/reinvest">
                                Cancel
                            </a>

                        </div>

                    </form>

                </div>

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
