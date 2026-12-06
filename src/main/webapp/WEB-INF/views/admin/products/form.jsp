
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle"
       value="${editing ? 'Edit Product' : 'Add Product'}"/>

<c:set var="activeMenu" value="products"/>

<c:choose>

    <c:when test="${editing}">

        <c:set var="formAction"
               value="${ctx}/admin/products/${product.id}/edit"/>

    </c:when>

    <c:otherwise>

        <c:set var="formAction"
               value="${ctx}/admin/products/new"/>

    </c:otherwise>

</c:choose>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>

<main class="pn-content">

    <!-- Breadcrumb -->

    <div class="pn-breadcrumb">

        Administration
        /
        <a href="${ctx}/admin/products">Products</a>
        /
        <c:out value="${pageTitle}"/>

    </div>

    <!-- Page header -->

    <div class="pn-page-header">

        <div>

            <h1>
                <c:out value="${pageTitle}"/>
            </h1>

            <p class="pn-muted">

                <c:choose>

                    <c:when test="${editing}">

                        Update the information of an
                        existing insurance or takaful product.

                    </c:when>

                    <c:otherwise>

                        Add a new insurance or takaful product
                        to the PayNest catalogue.

                    </c:otherwise>

                </c:choose>

            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/admin/products"
               class="btn btn-outline-secondary">

                Back to Products

            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-4">

        <div class="col-lg-8">

            <div class="card">

                <div class="card-body">

                    <h5 class="card-title mb-4">
                        Product Information
                    </h5>

                    <form method="post"
                          action="${formAction}">

                        <div class="row g-3">

                            <!-- Product code -->

                            <div class="col-md-6">

                                <label for="code"
                                       class="form-label">

                                    Product Code
                                    <span class="text-danger">*</span>

                                </label>

                                <input type="text"
                                       id="code"
                                       name="code"
                                       class="form-control"
                                       value="<c:out value='${product.code}'/>"
                                       placeholder="PRD-007"
                                       maxlength="30"
                                       required>

                                <div class="form-text">
                                    Enter a unique product code.
                                </div>

                            </div>

                            <!-- Category -->

                            <div class="col-md-6">

                                <label for="category"
                                       class="form-label">

                                    Category
                                    <span class="text-danger">*</span>

                                </label>

                                <select id="category"
                                        name="category"
                                        class="form-select"
                                        required>

                                    <option value="">
                                        Select a category
                                    </option>

                                    <c:forEach var="cat"
                                               items="${categories}">

                                        <option value="${cat}"
                                            ${product.category eq cat
                                            ? 'selected' : ''}>

                                            <c:out value="${cat}"/>

                                        </option>

                                    </c:forEach>

                                </select>

                            </div>

                            <!-- Product name -->

                            <div class="col-12">

                                <label for="name"
                                       class="form-label">

                                    Product Name
                                    <span class="text-danger">*</span>

                                </label>

                                <input type="text"
                                       id="name"
                                       name="name"
                                       class="form-control"
                                       value="<c:out value='${product.name}'/>"
                                       placeholder="Enter product name"
                                       maxlength="150"
                                       required>

                            </div>

                            <!-- Annual premium -->

                            <div class="col-md-6">

                                <label for="annualPremium"
                                       class="form-label">

                                    Annual Premium
                                    <span class="text-danger">*</span>

                                </label>

                                <div class="input-group">

                                    <span class="input-group-text">
                                        RM
                                    </span>

                                    <input type="number"
                                           id="annualPremium"
                                           name="annualPremium"
                                           class="form-control"
                                           value="${product.annualPremium}"
                                           min="0.01"
                                           step="0.01"
                                           placeholder="0.00"
                                           required>

                                </div>

                                <div class="form-text">
                                    Enter the annual premium in MYR.
                                </div>

                            </div>

                            <!-- Description -->

                            <div class="col-12">

                                <label for="description"
                                       class="form-label">

                                    Product Description
                                    <span class="text-danger">*</span>

                                </label>

                                <textarea id="description"
                                          name="description"
                                          class="form-control"
                                          rows="5"
                                          maxlength="1000"
                                          placeholder="Describe the product and its benefits"
                                          required><c:out value="${product.description}"/></textarea>

                            </div>

                            <!-- Active status -->

                            <div class="col-12">

                                <div class="form-check form-switch">

                                    <input type="checkbox"
                                           class="form-check-input"
                                           id="active"
                                           name="active"
                                           value="true"
                                           ${product.active
                                           ? 'checked' : ''}>

                                    <label for="active"
                                           class="form-check-label">

                                        Active Product

                                    </label>

                                </div>

                                <div class="form-text">

                                    Active products are available
                                    in the customer catalogue.

                                </div>

                            </div>

                        </div>

                        <hr class="my-4">

                        <!-- Form actions -->

                        <div class="d-flex justify-content-end gap-2">

                            <a href="${ctx}/admin/products"
                               class="btn btn-outline-secondary">

                                Cancel

                            </a>

                            <button type="submit"
                                    class="btn btn-primary">

                                <c:choose>

                                    <c:when test="${editing}">
                                        Save Changes
                                    </c:when>

                                    <c:otherwise>
                                        Create Product
                                    </c:otherwise>

                                </c:choose>

                            </button>

                        </div>

                    </form>

                </div>

            </div>

        </div>

        <!-- Information panel -->

        <div class="col-lg-4">

            <div class="card mb-3">

                <div class="card-body">

                    <h5 class="card-title">
                        Product Categories
                    </h5>

                    <p class="text-muted">
                        Select the category that best
                        matches the product.
                    </p>

                    <dl class="mb-0">

                        <dt>LIFE</dt>
                        <dd class="text-muted">
                            Life insurance products.
                        </dd>

                        <dt>GENERAL</dt>
                        <dd class="text-muted">
                            Motor, travel and general insurance.
                        </dd>

                        <dt>FAMILY_TAKAFUL</dt>
                        <dd class="text-muted">
                            Family takaful protection.
                        </dd>

                        <dt>GENERAL_TAKAFUL</dt>
                        <dd class="text-muted mb-0">
                            General takaful protection.
                        </dd>

                    </dl>

                </div>

            </div>

            <div class="alert alert-info">

                <strong>Phase 1 Demonstration</strong>

                <p class="mb-0 mt-2">

                    Submitting this form simulates
                    a successful operation.

                    Product data will not be permanently
                    changed until Phase 2.

                </p>

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
