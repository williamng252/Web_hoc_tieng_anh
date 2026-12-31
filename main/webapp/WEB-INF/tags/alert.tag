<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="type" required="false" type="java.lang.String" %>
<%@ attribute name="title" required="false" type="java.lang.String" %>
<%@ attribute name="message" required="true" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="alertType" value="${empty type ? 'info' : type}" />
<div class="alert alert--${alertType}" role="${alertType eq 'error' ? 'alert' : 'status'}">
  <span class="alert-icon" aria-hidden="true"><c:choose><c:when test="${alertType eq 'error' or alertType eq 'warning'}">!</c:when><c:when test="${alertType eq 'success'}">✓</c:when><c:otherwise>i</c:otherwise></c:choose></span>
  <div><c:if test="${not empty title}"><strong><c:out value="${title}" /></strong></c:if><p><c:out value="${message}" /></p></div>
</div>
