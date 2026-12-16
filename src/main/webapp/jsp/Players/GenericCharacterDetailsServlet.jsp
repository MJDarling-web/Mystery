<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 9/25/25
  Time: 2:37 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/jsp/taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
  <title>Character Details</title>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css" />
</head>
<body class="player-pages">

<main class="main-other">
<c:if test="${not empty character}">
  <h1><c:out value="${character.name}"/></h1>
  <c:if test="${not empty character.role}"><p>Role: <c:out value="${character.role}"/></p></c:if>
  <c:if test="${not empty character.bio}"><p>Bio: <c:out value="${character.bio}"/></p></c:if>
<c:if test="${isSelectedCharacter}">
  <section class="player-section">
    <h2 class="section-title">Your notes</h2>
  <c:if test="${notesSaved}">
    <p class="success" role="status">Your notes have been saved.</p>
  </c:if>
  <c:choose>
    <c:when test="${not empty playerNotes}">
      <p class="player-notes"><c:out value="${playerNotes}"/></p>
      </c:when>
      <c:otherwise>
        <p class="muted">You haven't added notes for this character yet.</p>
      </c:otherwise>
    </c:choose>
    <p><a class="btn btn-success" href="<c:url value='/Players/myCharacter'/>">Edit your notes</a></p>
  </section>
</c:if>
</c:if>

<c:url var="backUrl" value="/Players/playersDashboard"/>
<p><a href="${backUrl}">Back to Dashboard</a></p>
</main>
<%@include file="/jsp/playerFooter.jsp" %>
</body>
</html>
