<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Withdrawals queue"/>
<c:set var="activeMenu" value="withdrawals"/>

<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-officer.jspf" %>

<main class="pn-content">
    <div class="pn-page-header">
        <div>
            <h1>Withdrawals queue</h1>
            <p class="pn-muted">Process customer withdrawals to their bank accounts.</p>
        </div>
    </div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <ul class="nav nav-pills mb-3">
        <li class="nav-item">
            <a class="nav-link ${tab == 'pending' ? 'active' : ''}" href="${ctx}/officer/withdrawals">Pending (<c:out value="${pendingCount}"/>)</a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${tab == 'failed' ? 'active' : ''}" href="${ctx}/officer/withdrawals?tab=failed">Failed (<c:out value="${failedCount}"/>)</a>
        </li>
    </ul>

    <div class="card">
        <c:choose>
            <c:when test="${empty withdrawals}">
                <div class="pn-empty"><c:choose><c:when test="${tab == 'failed'}">No failed withdrawals.</c:when><c:otherwise>No withdrawals are waiting. New customer requests appear here.</c:otherwise></c:choose></div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table pn-table mb-0">
                        <thead>
                            <tr>
                                <th>Requested on</th>
                                <th>Reference</th>
                                <th>Customer</th>
                                <th>Bank account</th>
                                <th class="text-end">Amount</th>
                                <th>Status</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="withdrawal" items="${withdrawals}">
                                <c:set var="account" value="${accounts[withdrawal.withdrawalNo]}"/>
                                <tr>
                                    <td><pn:date value="${withdrawal.requestedAt}"/></td>
                                    <td><c:out value="${withdrawal.withdrawalNo}"/></td>
                                    <td><c:out value="${customerNames[withdrawal.withdrawalNo]}"/></td>
                                    <td><c:choose><c:when test="${not empty account}"><c:out value="${account.bankName}"/> <c:out value="${account.maskedAccountNo}"/></c:when><c:otherwise>Bank account no longer saved</c:otherwise></c:choose></td>
                                    <td class="text-end"><pn:money value="${withdrawal.amount}"/></td>
                                    <td><pn:status value="${withdrawal.status}"/></td>
                                    <td class="text-end">
                                        <a href="${ctx}/officer/withdrawals/${withdrawal.withdrawalNo}"><c:choose><c:when test="${withdrawal.status == 'PENDING' || withdrawal.status == 'PROCESSING'}">Process</c:when><c:otherwise>View</c:otherwise></c:choose></a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
