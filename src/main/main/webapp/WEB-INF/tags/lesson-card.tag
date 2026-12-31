<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ attribute name="level" required="true" type="java.lang.String" %>
<%@ attribute name="topic" required="true" type="java.lang.String" %>
<%@ attribute name="duration" required="true" type="java.lang.String" %>
<%@ attribute name="description" required="true" type="java.lang.String" %>
<%@ attribute name="author" required="false" type="java.lang.String" %>
<%@ attribute name="href" required="false" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose><c:when test="${not empty href}"><a class="lesson-card" href="${href}"></c:when><c:otherwise><article class="lesson-card"></c:otherwise></c:choose>
  <div class="lesson-card__cover lesson-card__cover--${level eq 'A1' or level eq 'A2' ? 'beginner' : (level eq 'B1' or level eq 'B2' ? 'intermediate' : 'advanced')}">
    <span class="lesson-card__cover-label">YOUTUBE LISTENING</span>
    <span class="lesson-card__cover-play" aria-hidden="true">▶</span>
    <span class="lesson-card__cover-topic"><c:out value="${topic}" /></span>
  </div>
  <div class="lesson-card__body">
    <div class="lesson-card__meta"><span class="level-pill"><c:out value="${level}" /></span><span><c:out value="${duration}" /></span></div>
    <h3><c:out value="${title}" /></h3>
    <p><c:out value="${description}" /></p>
    <div class="lesson-card__bottom"><span class="lesson-author"><c:out value="${empty author ? 'Bài nghe cộng đồng' : author}" /></span><span class="card-arrow" aria-hidden="true">→</span></div>
  </div>
<c:choose><c:when test="${not empty href}"></a></c:when><c:otherwise></article></c:otherwise></c:choose>
