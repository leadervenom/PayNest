<%@ tag body-content="empty" import="com.paynest.paynest.common.util.StatusStyle" %>
<%@ attribute name="value" required="true" type="java.lang.Object" %>
<%-- Usage: <pn:status value="${payout.status}"/>  prints a coloured badge; colours come from StatusStyle --%>
<span class="pn-badge <%= StatusStyle.cssClass(jspContext.getAttribute("value")) %>">${value}</span>
