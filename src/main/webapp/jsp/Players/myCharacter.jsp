<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="../taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <title>My character</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css"/>
</head>
<body class="player-pages">
<%@include file="/jsp/header.jsp" %>
<main class="player-main main-other">
    <section class="player-section">
        <h1 class="player-hero">My character: <c:out value="${player.character.name}"/></h1>
        <div class="story-details">
            <p><strong>Role:</strong> <c:out value="${player.character.role}"/></p>
            <p><strong>Bio:</strong> <c:out value="${player.character.bio}"/></p>
        </div>

        <c:if test="${saved}">
            <p class="success" role="status">Your notes have been saved.</p>
        </c:if>
        <c:if test="${not empty error}">
            <p class="error" role="alert"><c:out value="${error}"/></p>
        </c:if>

        <form action="<c:url value='/Players/myCharacter'/>" method="post" class="player-form">
            <label for="notes">Personal notes for this character</label>
            <textarea id="notes" name="notes" rows="10" maxlength="5000"><c:out value="${player.notes}"/></textarea>
            <p class="muted">Notes are saved for this character in this game and are not shown on the shared dashboard.</p>
            <button class="btn btn-success" type="submit">Save notes</button>
        </form>
        <p><a href="<c:url value='/Players/playersDashboard'/>">Back to game</a></p>
    </section>
</main>
<%@include file="/jsp/playerFooter.jsp" %>
</body>
</html>
