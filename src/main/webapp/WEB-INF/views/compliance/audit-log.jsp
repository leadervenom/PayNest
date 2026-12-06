<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Audit log"/>
<c:set var="activeMenu" value="audit-log"/>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<%@ include file="/WEB-INF/views/common/topbar.jspf" %>
<%@ include file="/WEB-INF/views/common/sidebar.jspf" %>
<main class="pn-content">
  <div class="pn-page-header">
    <div><h1><c:out value="${pageTitle}"/></h1></div>

  </div>
  <%@ include file="/WEB-INF/views/common/flash.jspf" %>
  <form method="get" action="${ctx}/compliance/audit-log" class="card mb-3">
    <div class="card-body d-flex flex-wrap gap-3 align-items-end">
      <div>
        <label class="form-label" for="actor">Actor</label>
        <select class="form-select" id="actor" name="actor">
          <option value="">All</option>
          <c:forEach items="${actors}" var="option">
            <option value="<c:out value="${option}"/>" ${not empty param.actor and option eq param.actor ? 'selected' : ''}><c:out value="${empty actorNames[option] ? option : actorNames[option]}"/></option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label class="form-label" for="action">Action</label>
        <select class="form-select" id="action" name="action">
          <option value="">All</option>
          <c:forEach items="${actions}" var="option">
            <option value="<c:out value="${option}"/>" ${option eq param.action ? 'selected' : ''}><c:out value="${option}"/></option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label class="form-label" for="entity">Entity type</label>
        <select class="form-select" id="entity" name="entity">
          <option value="">All</option>
          <c:forEach items="${entities}" var="option">
            <option value="<c:out value="${option}"/>" ${option eq param.entity ? 'selected' : ''}><c:out value="${option}"/></option>
          </c:forEach>
        </select>
      </div>
      <div>
        <label class="form-label" for="from">From</label>
        <input class="form-control" type="date" id="from" name="from" value='<c:out value="${param.from}"/>'>
      </div>
      <div>
        <label class="form-label" for="to">To</label>
        <input class="form-control" type="date" id="to" name="to" value='<c:out value="${param.to}"/>'>
      </div>
      <button type="submit" class="btn btn-outline-secondary">Filter</button>
      <a class="btn btn-outline-secondary" href="${ctx}/compliance/audit-log">Reset</a>
    </div>
  </form>
  <div class="card">
    <div class="table-responsive">
      <table class="table align-middle mb-0">
        <thead><tr><th scope="col">Date</th><th scope="col">Actor</th><th scope="col">Action</th><th scope="col">Entity</th><th scope="col">Reference</th><th scope="col">Details</th></tr></thead>
        <tbody>
          <c:forEach items="${entries}" var="entry">
            <tr><td><pn:date value="${entry.occurredAt}"/></td><td><c:choose><c:when test="${empty entry.actorId}">System</c:when><c:otherwise><c:out value="${empty actorNames[entry.actorId] ? entry.actorId : actorNames[entry.actorId]}"/></c:otherwise></c:choose></td><td><c:out value="${entry.action}"/></td><td><c:out value="${entry.entityType}"/></td><td><c:out value="${entry.entityId}"/></td><td><c:out value="${entry.details}"/></td></tr>
          </c:forEach>
          <c:if test="${empty entries}">
            <tr><td colspan="6" class="pn-muted">No audit entries match these filters.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
