<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="text" required="true" type="java.lang.String" %>
<%@ attribute name="href" required="false" type="java.lang.String" %>
<%@ attribute name="type" required="false" type="java.lang.String" %>
<%@ attribute name="variant" required="false" type="java.lang.String" %>
<%@ attribute name="size" required="false" type="java.lang.String" %>
<%@ attribute name="disabled" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="buttonVariant" value="${empty variant ? 'primary' : variant}" />
<c:set var="buttonSize" value="${empty size ? 'normal' : size}" />
<c:choose>
  <c:when test="${not empty href and disabled ne true}"><a class="button button--${buttonVariant} button--${buttonSize}" href="${href}"><c:out value="${text}" /></a></c:when>
  <c:otherwise><button class="button button--${buttonVariant} button--${buttonSize}" type="${empty type ? 'button' : type}" ${disabled eq true ? 'disabled="disabled"' : ''}><c:out value="${text}" /></button></c:otherwise>
</c:choose>
