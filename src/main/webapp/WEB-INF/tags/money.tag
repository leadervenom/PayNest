<%@ tag body-content="empty" import="com.paynest.paynest.common.util.Money" %>
<%@ attribute name="value" required="true" type="java.math.BigDecimal" %>
<%@ attribute name="cssClass" required="false" %>
<%-- Usage: <pn:money value="${payout.amount}"/>  prints  RM 1,234.50  (BR-05) --%>
<span class="pn-money ${cssClass}"><%= Money.format((java.math.BigDecimal) jspContext.getAttribute("value")) %></span>
