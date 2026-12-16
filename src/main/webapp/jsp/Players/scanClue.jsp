<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/jsp/taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <title>Share Found Clue</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>"/>
</head>
<body class="player-pages">
<main class="main-other">
    <h1>Share this clue with your game?</h1>
    <p>Game <strong><c:out value="${gameCode}"/></strong> · Clue #<c:out value="${clueId}"/></p>
    <p>Confirm to reveal the clue to everyone in this game.</p>
    <form method="post" action="<c:url value='/Players/scanClue'/>">
        <input type="hidden" name="game" value="<c:out value='${gameCode}'/>"/>
        <input type="hidden" name="clue" value="<c:out value='${clueId}'/>"/>
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>"/>
        <button type="submit">Share clue</button>
    </form>
</main>
<%@ include file="/jsp/playerFooter.jsp" %>
</body>
</html>
