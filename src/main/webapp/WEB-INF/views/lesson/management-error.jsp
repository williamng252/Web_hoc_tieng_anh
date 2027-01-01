<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:url var="mineUrl" value="/lessons/mine" />
<t:layout pageTitle="${pageTitle}" activePage="my-lessons">
  <section class="section"><div class="container narrow-container"><t:alert type="error" title="Không thể thực hiện thao tác" message="${formError}" /><t:button href="${mineUrl}" text="Về Bài của tôi" variant="secondary" /></div></section>
</t:layout>
