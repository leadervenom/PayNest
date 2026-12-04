<%--
  Notification inbox (M7, Member A).  GET /notifications?filter=all|unread   - every role
  Controller: notification/controller/NotificationController.inbox(...)
  Model: notifications (List<Notification>), filter ("all" or "unread"),
         navUnreadCount (from NotificationBellAdvice, also used by the bell)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Notifications"/>
<c:set var="activeMenu" value="notifications"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1>Notifications</h1>
      <p class="pn-muted">Updates about your payouts, wallet and PayNest announcements.</p>
    </div>
    <div class="pn-page-actions">
      <%-- Preferences are for customers only (AuthFilter blocks the page for staff) --%>
      <c:if test="${sessionScope.currentUser.role == 'CUSTOMER'}">
        <a class="btn btn-outline-secondary" href="${ctx}/notifications/preferences"><i class="bi bi-sliders me-1"></i>Preferences</a>
      </c:if>
      <c:if test="${navUnreadCount > 0}">
        <form method="post" action="${ctx}/notifications/read-all">
          <button type="submit" class="btn btn-secondary"><i class="bi bi-check2-all me-1"></i>Mark all as read</button>
        </form>
      </c:if>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <%-- Tabs are plain links: ?filter=unread shows only unread --%>
  <ul class="nav nav-pills mb-3">
    <li class="nav-item"><a class="nav-link ${filter == 'all' ? 'active' : ''}" href="${ctx}/notifications">All</a></li>
    <li class="nav-item">
      <a class="nav-link ${filter == 'unread' ? 'active' : ''}" href="${ctx}/notifications?filter=unread">
        Unread <c:if test="${navUnreadCount > 0}"><span class="badge text-bg-light ms-1">${navUnreadCount}</span></c:if>
      </a>
    </li>
  </ul>

  <div class="card">
    <c:choose>
      <c:when test="${empty notifications}">
        <div class="pn-empty">
          <i class="bi bi-bell-slash"></i>
          ${filter == 'unread' ? 'You have read everything.' : 'No notifications yet.'}
        </div>
      </c:when>
      <c:otherwise>
        <div class="pn-notif-list">
          <c:forEach var="n" items="${notifications}">
            <%-- Unread rows get the pn-unread class (yellow tint + bold title) --%>
            <a class="pn-notif ${n.read ? '' : 'pn-unread'}" href="${ctx}/notifications/${n.id}">
              <span class="pn-notif-icon"><i class="bi ${n.icon}"></i></span>
              <span class="pn-notif-body">
                <span class="pn-notif-title"><c:out value="${n.title}"/></span>
                <span class="pn-notif-text"><c:out value="${n.message}"/></span>
              </span>
              <span class="pn-notif-date"><pn:date value="${n.createdAt}"/></span>
            </a>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
