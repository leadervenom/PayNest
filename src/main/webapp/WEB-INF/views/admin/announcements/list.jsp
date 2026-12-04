<%--
  Announcements list (M7, Member A).  GET /admin/announcements   - ADMIN only
  Controller: notification/controller/AnnouncementController.list(...)
  Model: announcements (List<Announcement>, newest first)
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Announcements"/>
<c:set var="activeMenu" value="announcements"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-admin.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div>
      <h1>Announcements</h1>
      <p class="pn-muted">Messages sent to many users at once. They appear in each user's notifications.</p>
    </div>
    <div class="pn-page-actions">
      <a class="btn btn-primary" href="${ctx}/admin/announcements/new"><i class="bi bi-megaphone me-1"></i>New announcement</a>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="card">
    <c:choose>
      <c:when test="${empty announcements}">
        <div class="pn-empty"><i class="bi bi-megaphone"></i>No announcements yet.</div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive">
          <table class="table pn-table">
            <thead><tr><th>Title</th><th>Audience</th><th>Status</th><th>Created</th><th>Sent</th><th></th></tr></thead>
            <tbody>
              <c:forEach var="a" items="${announcements}">
                <tr>
                  <td>
                    <div class="fw-semibold"><c:out value="${a.title}"/></div>
                    <div class="pn-muted small">by <c:out value="${a.createdBy}"/></div>
                  </td>
                  <td><c:out value="${a.audienceLabel}"/></td>
                  <td><pn:status value="${a.status}"/></td>
                  <td><pn:date value="${a.createdAt}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${a.draft}"><span class="pn-muted">Not sent</span></c:when>
                      <c:otherwise><pn:date value="${a.publishedAt}"/><div class="pn-muted small">${a.recipientCount} user(s)</div></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-end">
                    <%-- Drafts can be edited or sent; published ones are final --%>
                    <c:if test="${a.draft}">
                      <div class="d-inline-flex gap-2">
                        <a class="btn btn-sm btn-outline-secondary" href="${ctx}/admin/announcements/${a.id}/edit">Edit</a>
                        <form method="post" action="${ctx}/admin/announcements/${a.id}/publish">
                          <button type="submit" class="btn btn-sm btn-primary">Publish</button>
                        </form>
                      </div>
                    </c:if>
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
