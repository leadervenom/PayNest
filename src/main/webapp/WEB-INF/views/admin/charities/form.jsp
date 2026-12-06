<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="pn" tagdir="/WEB-INF/tags" %>

<c:set var="pageTitle"
       value="${editing ? 'Edit Charity' : 'Add Charity'}"/>

<c:set var="activeMenu" value="charities"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>

<c:choose>

    <c:when test="${editing}">
        <c:set var="formAction"
               value="${ctx}/admin/charities/${charity.id}/edit"/>
    </c:when>

    <c:otherwise>
        <c:set var="formAction"
               value="${ctx}/admin/charities/new"/>
    </c:otherwise>

</c:choose>

<main class="pn-content">

    <div class="pn-breadcrumb">

        Administration /
        <a href="${ctx}/admin/charities">Charities</a> /
        ${editing ? 'Edit Charity' : 'Add Charity'}

    </div>

    <div class="pn-page-header">

        <div>

            <h1>
                ${editing ? 'Edit Charity Campaign' : 'Add Charity Campaign'}
            </h1>

            <p class="pn-muted">
                Enter the charity campaign information below.
            </p>

        </div>

        <div class="pn-page-actions">

            <a href="${ctx}/admin/charities"
               class="btn btn-outline-secondary">
                Back to Charities
            </a>

        </div>

    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="row g-4">

        <div class="col-lg-8">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h5 class="mb-4">Campaign Information</h5>

                    <form method="post"
                          action="${formAction}">

                        <div class="mb-3">

                            <label for="name"
                                   class="form-label fw-semibold">
                                Campaign Name
                            </label>

                            <input type="text"
                                   class="form-control"
                                   id="name"
                                   name="name"
                                   value="<c:out value='${charity.name}'/>"
                                   maxlength="150"
                                   placeholder="Enter campaign name"
                                   required>

                        </div>

                        <div class="mb-3">

                            <label for="category"
                                   class="form-label fw-semibold">
                                Category
                            </label>

                            <select class="form-select"
                                    id="category"
                                    name="category"
                                    required>

                                <option value="">
                                    Select a category
                                </option>

                                <c:forEach var="cat"
                                           items="${categories}">

                                    <option value="${cat}"
                                        ${charity.category eq cat ? 'selected' : ''}>
                                        ${cat}
                                    </option>

                                </c:forEach>

                            </select>

                        </div>

                        <div class="mb-3">

                            <label for="description"
                                   class="form-label fw-semibold">
                                Description
                            </label>

                            <textarea class="form-control"
                                      id="description"
                                      name="description"
                                      rows="5"
                                      maxlength="1000"
                                      placeholder="Describe the purpose of this campaign"
                                      required><c:out value="${charity.description}"/></textarea>

                        </div>

                        <div class="mb-4">

                            <label for="targetAmount"
                                   class="form-label fw-semibold">
                                Fundraising Target
                            </label>

                            <div class="input-group">

                                <span class="input-group-text">
                                    RM
                                </span>

                                <input type="number"
                                       class="form-control"
                                       id="targetAmount"
                                       name="targetAmount"
                                       value="${charity.targetAmount}"
                                       min="0.01"
                                       max="999999999.99"
                                       step="0.01"
                                       placeholder="0.00"
                                       required>

                            </div>

                        </div>

                        <div class="form-check form-switch mb-4">

                            <input type="checkbox"
                                   class="form-check-input"
                                   id="active"
                                   name="active"
                                   value="true"
                                   ${charity.active ? 'checked' : ''}>

                            <label class="form-check-label"
                                   for="active">

                                Active Campaign

                            </label>

                        </div>

                        <hr>

                        <div class="d-flex flex-wrap gap-2">

                            <button type="submit"
                                    class="btn btn-primary">

                                <i class="bi bi-check-circle me-1"></i>

                                ${editing ? 'Save Changes' : 'Create Charity'}

                            </button>

                            <a href="${ctx}/admin/charities"
                               class="btn btn-outline-secondary">
                                Cancel
                            </a>

                        </div>

                    </form>

                </div>

            </div>

        </div>

        <div class="col-lg-4">

            <div class="card shadow-sm">

                <div class="card-body p-4">

                    <h5>
                        <i class="bi bi-info-circle me-2"></i>
                        Campaign Guidelines
                    </h5>

                    <ul class="text-muted mt-3">

                        <li class="mb-2">
                            Use a clear and meaningful campaign name.
                        </li>

                        <li class="mb-2">
                            Select the appropriate charity category.
                        </li>

                        <li class="mb-2">
                            Explain how donations will be used.
                        </li>

                        <li class="mb-2">
                            Set a positive fundraising target.
                        </li>

                        <li>
                            Only active campaigns are visible to customers.
                        </li>

                    </ul>

                </div>

            </div>

            <div class="alert alert-info mt-3">

                Phase 1 demonstration. Submitting this form
                simulates a successful operation without
                permanently saving campaign changes.

            </div>

        </div>

    </div>

</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>