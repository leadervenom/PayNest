<%--
  Notification detail (M7, Member A).  GET /notifications/{id}   - every role, own notifications only
  Controller: notification/controller/NotificationController.detail(...)  (opening it marks it read)
  Model: notification (Notification)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${notification.title}"/>
<c:set var="activeMenu" value="notifications"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/notifications">Notifications</a> / <c:out value="${notification.title}"/></nav>

  <div class="row">
    <div class="col-lg-8">
      <div class="card">
        <div class="card-body p-4">
          <div class="d-flex gap-3 align-items-start mb-3">
            <span class="pn-notif-icon"><i class="bi ${notification.icon}"></i></span>
            <div>
              <h1 class="h4 fw-bold mb-1"><c:out value="${notification.title}"/></h1>
              <div class="pn-muted small"><pn:date value="${notification.createdAt}"/> &middot; <c:out value="${notification.typeLabel}"/></div>
            </div>
          </div>

          <p class="mb-4"><c:out value="${notification.message}"/></p>

          <div class="pn-muted small mb-4"><i class="bi bi-send me-1"></i>Sent via <c:out value="${notification.channels}"/></div>

          <div class="d-flex gap-2">
            <a class="btn btn-outline-secondary" href="${ctx}/notifications">Back to notifications</a>
            <%-- Only when the notification points somewhere (e.g. the payout it is about) --%>
            <c:if test="${not empty notification.linkUrl}">
              <a class="btn btn-primary" href="${ctx}${notification.linkUrl}">View details <i class="bi bi-arrow-right ms-1"></i></a>
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
