<%@ tag body-content="empty" import="com.paynest.paynest.common.util.Dates" %>
<%@ attribute name="value" required="true" type="java.lang.Object" %>
<%-- Usage: <pn:date value="${payout.createdAt}"/>  prints  26 Oct 2026, 11:34 PM  (LocalDate prints 26 Oct 2026) --%>
<%= Dates.format(jspContext.getAttribute("value")) %>
