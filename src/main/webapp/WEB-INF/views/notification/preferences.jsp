<%--
  Notification preferences (M7, Member A).  GET/POST /notifications/preferences   - CUSTOMER only
  Controller: notification/controller/NotificationController.savePreferences(...)
  Model: prefs (NotificationPreferences). Each form:checkbox binds to one boolean field.
  In-app alerts for money movements are always on (shown ticked and disabled).
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Notification preferences"/>
<c:set var="activeMenu" value="notifications"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar-customer.jspf" %>
<main class="pn-content">
  <nav class="pn-breadcrumb"><a href="${ctx}/notifications">Notifications</a> / Preferences</nav>
  <div class="pn-page-header">
    <div>
      <h1>Notification preferences</h1>
      <p class="pn-muted">Choose how we tell you about your money. You always get in-app alerts when money moves.</p>
    </div>
  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>

  <div class="row">
    <div class="col-xl-9">
      <div class="card">
        <form:form method="post" action="${ctx}/notifications/preferences" modelAttribute="prefs">
          <div class="table-responsive">
            <table class="table pn-table mb-0">
              <thead>
                <tr><th>Notify me about</th><th class="text-center">In-app</th><th class="text-center">Email</th><th class="text-center">SMS</th></tr>
              </thead>
              <tbody>
                <tr>
                  <td><div class="fw-semibold">Payouts</div><div class="pn-muted small">Claims, surrenders, cashback and refunds credited to your wallet</div></td>
                  <td class="text-center"><input class="form-check-input" type="checkbox" checked disabled aria-label="In-app, always on"></td>
                  <td class="text-center"><form:checkbox path="payoutEmail" cssClass="form-check-input" aria-label="Payouts by email"/></td>
                  <td class="text-center"><form:checkbox path="payoutSms" cssClass="form-check-input" aria-label="Payouts by SMS"/></td>
                </tr>
                <tr>
                  <td><div class="fw-semibold">Withdrawals</div><div class="pn-muted small">Money sent from your wallet to your bank account</div></td>
                  <td class="text-center"><input class="form-check-input" type="checkbox" checked disabled aria-label="In-app, always on"></td>
                  <td class="text-center"><form:checkbox path="withdrawalEmail" cssClass="form-check-input" aria-label="Withdrawals by email"/></td>
                  <td class="text-center"><form:checkbox path="withdrawalSms" cssClass="form-check-input" aria-label="Withdrawals by SMS"/></td>
                </tr>
                <tr>
                  <td><div class="fw-semibold">Reinvestments and donations</div><div class="pn-muted small">Policy top-ups and donations you make</div></td>
                  <td class="text-center"><input class="form-check-input" type="checkbox" checked disabled aria-label="In-app, always on"></td>
                  <td class="text-center"><form:checkbox path="activityEmail" cssClass="form-check-input" aria-label="Reinvestments and donations by email"/></td>
                  <td class="text-center pn-muted">&ndash;</td>
                </tr>
                <tr>
                  <td><div class="fw-semibold">Announcements</div><div class="pn-muted small">News and service updates from PayNest</div></td>
                  <td class="text-center"><form:checkbox path="announcementsInApp" cssClass="form-check-input" aria-label="Announcements in-app"/></td>
                  <td class="text-center"><form:checkbox path="announcementsEmail" cssClass="form-check-input" aria-label="Announcements by email"/></td>
                  <td class="text-center pn-muted">&ndash;</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="card-footer d-flex justify-content-between align-items-center">
            <span class="pn-muted small"><i class="bi bi-info-circle me-1"></i>Email and SMS are simulated in this version.</span>
            <div class="d-flex gap-2">
              <a class="btn btn-outline-secondary" href="${ctx}/notifications">Cancel</a>
              <button type="submit" class="btn btn-primary">Save preferences</button>
            </div>
          </div>
        </form:form>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
