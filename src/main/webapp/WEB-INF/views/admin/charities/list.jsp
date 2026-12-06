<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle" value="Manage Charities"/>
<c:set var="activeMenu" value="charities"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>

<main class="pn-content">

    <div class="pn-breadcrumb">
        Administration / Charities
    </div>

    <div class="pn-page-header">

        <div>
            <h1>Manage Charities</h1>
            <p class="pn-muted">
                Manage charity campaigns and fundraising targets.
            </p>
        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/admin/charities/report"
               class="btn btn-outline-primary">

                <i class="bi bi-bar-chart me-1"></i>
                Donation Report

            </a>

            <a href="${ctx}/admin/charities/new"
               class="btn btn-primary">

                <i class="bi bi-plus-lg me-1"></i>
                Add Charity

            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-3 mb-4">

        <div class="col-md-6 col-xl-3">
            <div class="card h-100 shadow-sm">
                <div class="card-body">
                    <small class="text-muted">
                        Total Campaigns
                    </small>
                    <h3 class="mt-2 mb-0">
                        ${totalCharities}
                    </h3>
                </div>
            </div>
        </div>

        <div class="col-md-6 col-xl-3">
            <div class="card h-100 shadow-sm">
                <div class="card-body">
                    <small class="text-muted">
                        Active Campaigns
                    </small>
                    <h3 class="mt-2 mb-0 text-success">
                        ${activeCount}
                    </h3>
                </div>
            </div>
        </div>

        <div class="col-md-6 col-xl-3">
            <div class="card h-100 shadow-sm">
                <div class="card-body">
                    <small class="text-muted">
                        Inactive Campaigns
                    </small>
                    <h3 class="mt-2 mb-0">
                        ${inactiveCount}
                    </h3>
                </div>
            </div>
        </div>

        <div class="col-md-6 col-xl-3">
            <div class="card h-100 shadow-sm">
                <div class="card-body">
                    <small class="text-muted">
                        Total Raised
                    </small>
                    <h3 class="mt-2 mb-0">
                        <pn:money value="${totalRaised}"/>
                    </h3>
                </div>
            </div>
        </div>

    </div>

    <div class="card shadow-sm mb-4">

        <div class="card-body">

            <form method="get"
                  action="${ctx}/admin/charities"
                  class="row g-3 align-items-end">

                <div class="col-md-4">

                    <label for="search" class="form-label">
                        Search Campaign
                    </label>

                    <input type="text"
                           id="search"
                           name="search"
                           class="form-control"
                           value="<c:out value='${search}'/>"
                           placeholder="Search by name">

                </div>

                <div class="col-md-3">

                    <label for="category" class="form-label">
                        Category
                    </label>

                    <select id="category"
                            name="category"
                            class="form-select">

                        <option value="">All Categories</option>

                        <c:forEach var="cat" items="${categories}">

                            <option value="${cat}"
                                ${category eq cat ? 'selected' : ''}>
                                ${cat}
                            </option>

                        </c:forEach>

                    </select>

                </div>

                <div class="col-md-3">

                    <label for="status" class="form-label">
                        Status
                    </label>

                    <select id="status"
                            name="status"
                            class="form-select">

                        <option value="">All Statuses</option>

                        <option value="ACTIVE"
                            ${status eq 'ACTIVE' ? 'selected' : ''}>
                            Active
                        </option>

                        <option value="INACTIVE"
                            ${status eq 'INACTIVE' ? 'selected' : ''}>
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

                        <a href="${ctx}/admin/charities"
                           class="btn btn-outline-secondary">
                            Reset
                        </a>

                    </div>

                </div>

            </form>

        </div>

    </div>

    <div class="card shadow-sm">

        <div class="card-header bg-transparent py-3">

            <h5 class="mb-0">
                Charity Campaigns
            </h5>

        </div>

        <div class="card-body">

            <c:choose>

                <c:when test="${empty charities}">

                    <div class="text-center py-5">
                        <i class="bi bi-heart fs-1 text-muted"></i>
                        <h5 class="mt-3">No campaigns found</h5>
                        <p class="text-muted">
                            Try changing your search or filters.
                        </p>
                    </div>

                </c:when>

                <c:otherwise>

                    <div class="table-responsive">

                        <table class="table table-hover align-middle">

                            <thead>
                                <tr>
                                    <th>Campaign</th>
                                    <th>Category</th>
                                    <th>Raised / Target</th>
                                    <th>Progress</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>

                                <c:forEach var="ch" items="${charities}">

                                    <tr>

                                        <td>
                                            <strong>
                                                <c:out value="${ch.name}"/>
                                            </strong>
                                        </td>

                                        <td>
                                            <c:out value="${ch.category}"/>
                                        </td>

                                        <td>

                                            <strong>
                                                <pn:money value="${raisedAmounts[ch.id]}"/>
                                            </strong>

                                            <div class="small text-muted">
                                                Target:
                                                <pn:money value="${ch.targetAmount}"/>
                                            </div>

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

                                            <c:choose>

                                                <c:when test="${ch.active}">
                                                    <span class="badge bg-success">
                                                        Active
                                                    </span>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="badge bg-secondary">
                                                        Inactive
                                                    </span>
                                                </c:otherwise>

                                            </c:choose>

                                        </td>

                                        <td>

                                            <div class="d-flex flex-wrap gap-2">

                                                <a href="${ctx}/admin/charities/${ch.id}/edit"
                                                   class="btn btn-sm btn-outline-primary">

                                                    <i class="bi bi-pencil me-1"></i>
                                                    Edit

                                                </a>

                                                <form method="post"
                                                      action="${ctx}/admin/charities/${ch.id}/toggle">

                                                    <button type="submit"
                                                            class="btn btn-sm ${ch.active ? 'btn-outline-danger' : 'btn-outline-success'}">

                                                        ${ch.active ? 'Deactivate' : 'Activate'}

                                                    </button>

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

    <div class="alert alert-info mt-4">

        <i class="bi bi-info-circle me-2"></i>

        Phase 1 demonstration: Creating, editing and changing
        campaign status are simulated. No permanent changes
        are made to campaign records.

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>