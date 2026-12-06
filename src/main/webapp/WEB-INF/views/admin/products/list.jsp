
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Manage Products"/>
<c:set var="activeMenu" value="products"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        Administration / Products
    </div>

    <div class="pn-page-header">

        <div>

            <h1>Manage Products</h1>

            <p class="pn-muted">
                Manage insurance and takaful products
                available for customer reinvestment.
            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/admin/products/new"
               class="btn btn-primary">

                <i class="bi bi-plus-lg me-1"></i>
                Add Product

            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <!-- Summary cards -->

    <div class="row g-3 mb-4">

        <div class="col-md-4">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Total Products
                    </p>

                    <h2 class="mb-0">
                        <c:out value="${totalProducts}"/>
                    </h2>

                </div>
            </div>

        </div>

        <div class="col-md-4">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Active Products
                    </p>

                    <h2 class="text-success mb-0">
                        <c:out value="${activeCount}"/>
                    </h2>

                </div>
            </div>

        </div>

        <div class="col-md-4">

            <div class="card h-100">
                <div class="card-body">

                    <p class="text-muted mb-2">
                        Inactive Products
                    </p>

                    <h2 class="text-secondary mb-0">
                        <c:out value="${inactiveCount}"/>
                    </h2>

                </div>
            </div>

        </div>

    </div>

    <!-- Search and filters -->

    <div class="card mb-4">

        <div class="card-body">

            <form method="get"
                  action="${ctx}/admin/products">

                <div class="row g-3 align-items-end">

                    <div class="col-md-4">

                        <label for="search"
                               class="form-label">
                            Search Products
                        </label>

                        <input type="text"
                               id="search"
                               name="search"
                               class="form-control"
                               value="<c:out value='${search}'/>"
                               placeholder="Product name or code">

                    </div>

                    <div class="col-md-3">

                        <label for="category"
                               class="form-label">
                            Category
                        </label>

                        <select id="category"
                                name="category"
                                class="form-select">

                            <option value="">
                                All Categories
                            </option>

                            <c:forEach var="cat"
                                       items="${categories}">

                                <option value="${cat}"
                                    ${category eq cat
                                    ? 'selected' : ''}>

                                    <c:out value="${cat}"/>

                                </option>

                            </c:forEach>

                        </select>

                    </div>

                    <div class="col-md-3">

                        <label for="status"
                               class="form-label">
                            Status
                        </label>

                        <select id="status"
                                name="status"
                                class="form-select">

                            <option value="">
                                All Statuses
                            </option>

                            <option value="ACTIVE"
                                ${status eq 'ACTIVE'
                                ? 'selected' : ''}>

                                Active

                            </option>

                            <option value="INACTIVE"
                                ${status eq 'INACTIVE'
                                ? 'selected' : ''}>

                                Inactive

                            </option>

                        </select>

                    </div>

                    <div class="col-md-2">

                        <div class="d-flex gap-2">

                            <button type="submit"
                                    class="btn btn-primary">

                                Filter

                            </button>

                            <a href="${ctx}/admin/products"
                               class="btn btn-outline-secondary">

                                Reset

                            </a>

                        </div>

                    </div>

                </div>

            </form>

        </div>

    </div>

    <!-- Product table -->

    <div class="card">

        <div class="card-body">

            <h5 class="card-title mb-4">
                Product Catalogue
            </h5>

            <c:choose>

                <c:when test="${empty products}">

                    <div class="text-center py-5">

                        <h5>No Products Found</h5>

                        <p class="text-muted">
                            Try changing your search or filters.
                        </p>

                        <a href="${ctx}/admin/products"
                           class="btn btn-outline-secondary">

                            Clear Filters

                        </a>

                    </div>

                </c:when>

                <c:otherwise>

                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead class="table-light">

                                <tr>
                                    <th>Code</th>
                                    <th>Product Name</th>
                                    <th>Category</th>
                                    <th class="text-end">
                                        Annual Premium
                                    </th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach var="p"
                                           items="${products}">

                                    <tr>

                                        <td>

                                            <strong>
                                                <c:out value="${p.code}"/>
                                            </strong>

                                        </td>

                                        <td>

                                            <div class="fw-semibold">
                                                <c:out value="${p.name}"/>
                                            </div>

                                            <small class="text-muted">
                                                <c:out value="${p.description}"/>
                                            </small>

                                        </td>

                                        <td>

                                            <span class="badge bg-light text-dark border">
                                                <c:out value="${p.category}"/>
                                            </span>

                                        </td>

                                        <td class="text-end">

                                            <strong>
                                                <pn:money value="${p.annualPremium}"/>
                                            </strong>

                                        </td>

                                        <td>

                                            <pn:status value="${p.active
                                                ? 'ACTIVE' : 'INACTIVE'}"/>

                                        </td>

                                        <td>

                                            <div class="d-flex flex-wrap gap-2">

                                                <a href="${ctx}/admin/products/${p.id}/edit"
                                                   class="btn btn-outline-secondary btn-sm">

                                                    Edit

                                                </a>

                                                <form method="post"
                                                      action="${ctx}/admin/products/${p.id}/toggle">

                                                    <c:choose>

                                                        <c:when test="${p.active}">

                                                            <button type="submit"
                                                                    class="btn btn-outline-danger btn-sm">

                                                                Deactivate

                                                            </button>

                                                        </c:when>

                                                        <c:otherwise>

                                                            <button type="submit"
                                                                    class="btn btn-outline-success btn-sm">

                                                                Activate

                                                            </button>

                                                        </c:otherwise>

                                                    </c:choose>

                                                </form>

                                            </div>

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

        <strong>Phase 1 Demonstration</strong>

        <p class="mb-0 mt-2">
            Product creation, editing and status changes
            are simulated. Permanent product management
            will be available in Phase 2.
        </p>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
