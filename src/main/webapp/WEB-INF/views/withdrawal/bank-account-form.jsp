<%-- Add / Edit bank account (M4, Member B). CUSTOMER only GET/POST /bank-accounts/new (bankAccountForm.id is empty)
    GET/POST /bank-accounts/{id}/edit (bank and holder name only; the number is shown masked) Controller:
    withdrawal/controller/BankAccountController Model: bankAccountForm, banks (drop-down), account (edit only, for the
    masked number) --%>
    <%@ page contentType="text/html;charset=UTF-8" %>
        <%@ taglib prefix="c" uri="jakarta.tags.core" %>
            <c:set var="isNew" value="${bankAccountForm['new']}" />
            <c:set var="pageTitle" value="${isNew ? 'Add bank account' : 'Edit bank account'}" />
            <c:set var="activeMenu" value="bank-accounts" />
            <c:set var="formAction"
                value="${isNew ? '/bank-accounts/new' : '/bank-accounts/' += bankAccountForm.id += '/edit'}" />
            <%@ include file="/WEB-INF/views/common/head.jspf" %>
                <%@ include file="/WEB-INF/views/common/topbar.jspf" %>
                    <%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
                        <main class="pn-content">
                            <nav class="pn-breadcrumb"><a href="${ctx}/bank-accounts">Bank accounts</a> / ${isNew ?
                                'Add' : 'Edit'}</nav>
                            <div class="pn-page-header">
                                <div>
                                    <h1>${pageTitle}</h1>
                                    <p class="pn-muted">The account must be in your own name, so your withdrawals reach
                                        you.</p>
                                </div>
                            </div>
                            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                                <div class="row">
                                    <div class="col-lg-8">
                                        <div class="card">
                                            <div class="card-body">
                                                <form:form method="post" action="${ctx}${formAction}"
                                                    modelAttribute="bankAccountForm" novalidate="novalidate">
                                                    <div class="mb-3">
                                                        <form:label path="bankName" cssClass="form-label pn-required">
                                                            Bank</form:label>
                                                        <form:select path="bankName" cssClass="form-select"
                                                            cssErrorClass="form-select is-invalid" required="required">
                                                            <form:option value="" label="Choose a bank" />
                                                            <form:options items="${banks}" />
                                                        </form:select>
                                                        <form:errors path="bankName" cssClass="pn-field-error"
                                                            element="div" />
                                                    </div>

                                                    <div class="mb-3">
                                                        <c:choose>
                                                            <c:when test="${isNew}">
                                                                <form:label path="accountNo"
                                                                    cssClass="form-label pn-required">Account number
                                                                </form:label>
                                                                <form:input path="accountNo" cssClass="form-control"
                                                                    cssErrorClass="form-control is-invalid"
                                                                    maxlength="16" inputmode="numeric"
                                                                    autocomplete="off" required="required" />
                                                                <div class="form-text">Digits only, 8 to 16 digits. You
                                                                    will only see the last 4 digits afterwards.</div>
                                                                <form:errors path="accountNo" cssClass="pn-field-error"
                                                                    element="div" />
                                                            </c:when>
                                                            <c:otherwise>
                                                                <label class="form-label">Account number</label>
                                                                <input type="text" class="form-control"
                                                                    value="${account.maskedAccountNo}" disabled>
                                                                <div class="form-text">For your security the number
                                                                    cannot be changed. To use a different number, delete
                                                                    this account and add a new one.</div>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>

                                                    <div class="mb-3">
                                                        <form:label path="holderName" cssClass="form-label pn-required">
                                                            Account holder name</form:label>
                                                        <form:input path="holderName" cssClass="form-control"
                                                            cssErrorClass="form-control is-invalid" maxlength="80"
                                                            required="required" />
                                                        <div class="form-text">Exactly as it appears on the bank
                                                            account.</div>
                                                        <form:errors path="holderName" cssClass="pn-field-error"
                                                            element="div" />
                                                    </div>

                                                    <div class="pn-form-actions">
                                                        <a class="btn btn-outline-secondary"
                                                            href="${ctx}/bank-accounts">Cancel</a>
                                                        <button type="submit" class="btn btn-primary">${isNew ? 'Save
                                                            bank account' : 'Save changes'}</button>
                                                    </div>
                                                </form:form>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                        </main>
                        <%@ include file="/WEB-INF/views/common/footer.jspf" %>