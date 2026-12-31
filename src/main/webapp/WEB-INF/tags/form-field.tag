<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="id" required="true" type="java.lang.String" %>
<%@ attribute name="name" required="true" type="java.lang.String" %>
<%@ attribute name="label" required="true" type="java.lang.String" %>
<%@ attribute name="inputType" required="false" type="java.lang.String" %>
<%@ attribute name="placeholder" required="false" type="java.lang.String" %>
<%@ attribute name="value" required="false" type="java.lang.String" %>
<%@ attribute name="help" required="false" type="java.lang.String" %>
<%@ attribute name="error" required="false" type="java.lang.String" %>
<%@ attribute name="required" required="false" type="java.lang.Boolean" %>
<%@ attribute name="disabled" required="false" type="java.lang.Boolean" %>
<%@ attribute name="readonly" required="false" type="java.lang.Boolean" %>
<%@ attribute name="rows" required="false" type="java.lang.Integer" %>
<%@ attribute name="maxlength" required="false" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="descriptionId" value="" />
<c:choose>
  <c:when test="${not empty error}"><c:set var="descriptionId" value="${id}-error" /></c:when>
  <c:when test="${not empty help}"><c:set var="descriptionId" value="${id}-help" /></c:when>
</c:choose>
<div class="form-field ${not empty error ? 'form-field--error' : ''}">
  <label class="form-label" for="${id}">
    <c:out value="${label}" />
    <c:if test="${required eq true}"><span class="required-mark" aria-hidden="true">*</span></c:if>
  </label>
  <c:choose>
    <c:when test="${inputType eq 'textarea'}">
      <textarea class="form-control" id="${id}" name="${name}"
                rows="${empty rows ? 4 : rows}"
                placeholder="${fn:escapeXml(placeholder)}"
                aria-invalid="${not empty error}"
                aria-describedby="${descriptionId}"
                ${required eq true ? 'required="required"' : ''}
                ${disabled eq true ? 'disabled="disabled"' : ''}
                ${readonly eq true ? 'readonly="readonly"' : ''}><c:out value="${value}" /></textarea>
    </c:when>
    <c:otherwise>
      <input class="form-control" id="${id}" name="${name}"
             type="${empty inputType ? 'text' : inputType}"
             value="${fn:escapeXml(value)}"
             placeholder="${fn:escapeXml(placeholder)}"
             ${not empty maxlength ? 'maxlength="'.concat(maxlength).concat('"') : ''}
             aria-invalid="${not empty error}"
             aria-describedby="${descriptionId}"
             ${required eq true ? 'required="required"' : ''}
             ${disabled eq true ? 'disabled="disabled"' : ''}
             ${readonly eq true ? 'readonly="readonly"' : ''}>
    </c:otherwise>
  </c:choose>
  <c:if test="${not empty error}"><p class="form-error" id="${id}-error" role="alert"><c:out value="${error}" /></p></c:if>
  <c:if test="${empty error and not empty help}"><p class="form-help" id="${id}-help"><c:out value="${help}" /></p></c:if>
</div>
