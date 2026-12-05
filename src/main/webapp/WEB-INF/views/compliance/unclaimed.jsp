<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Unclaimed funds"/>
<c:set var="activeMenu" value="unclaimed"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>

  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <p class="pn-muted">Outstanding demo funds by age as of <pn:date value="${today}"/>. Funds held for more than 30 days are unclaimed.</p>
  <c:forEach items="${agingGroups}" var="group">
    <h2 class="h5 mt-4"><c:out value="${group.label}"/></h2>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Reference</th><th scope="col">Customer</th><th scope="col">Amount</th><th scope="col">Outstanding since</th><th scope="col">Age</th><th scope="col">Status</th><th scope="col">Last reminder</th><th scope="col">Action</th></tr></thead>
        <tbody>
          <c:set var="hasFunds" value="false"/>
          <c:forEach items="${funds}" var="fund">
            <c:if test="${fund.agingGroup(today) eq group}">
              <c:set var="hasFunds" value="true"/>
              <tr>
                <td><c:out value="${fund.reference}"/></td>
                <td><c:out value="${fund.customerName}"/></td>
                <td><pn:money value="${fund.amount}"/></td>
                <td><pn:date value="${fund.outstandingSince}"/></td>
                <td>${fund.ageOn(today)} days</td>
                <td>
                  <c:choose>
                    <c:when test="${fund.isUnclaimedOn(today)}"><strong>Unclaimed</strong></c:when>
                    <c:otherwise>Held</c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <c:choose>
                    <c:when test="${empty fund.lastReminder}">None</c:when>
                    <c:otherwise><pn:date value="${fund.lastReminder}"/></c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <c:choose>
                    <c:when test="${not fund.isUnclaimedOn(today)}">&mdash;</c:when>
                    <c:when test="${fund.lastReminder eq today}">Sent today</c:when>
                    <c:otherwise>
                      <form method="post" action="${ctx}/compliance/unclaimed/${fund.id}/remind">
                        <button type="submit" class="btn btn-sm btn-outline-secondary">Send reminder</button>
                      </form>
                    </c:otherwise>
                  </c:choose>
                </td>
              </tr>
            </c:if>
          </c:forEach>
          <c:if test="${not hasFunds}"><tr><td colspan="8" class="pn-muted">No funds in this group.</td></tr></c:if>
        </tbody>
      </table>
    </div>
  </div>
  </c:forEach>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
