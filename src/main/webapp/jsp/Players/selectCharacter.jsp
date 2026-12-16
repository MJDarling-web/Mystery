<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="../taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <title>Choose your character</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css"/>
</head>
<body class="player-pages">
<%@include file="/jsp/header.jsp" %>
<main class="player-main main-other">
    <section class="player-section">
        <h1 class="player-hero">Choose your character</h1>
        <p class="section-intro">
            Your selection identifies your player profile and saves your notes for this game.
            If you rejoin on another device, select the same character.
        </p>
        <p class="muted">Anyone with the game code who selects your character can access its notes. Choose a character that only you will use.</p>

        <c:if test="${not empty error}">
            <p class="error" role="alert"><c:out value="${error}"/></p>
        </c:if>

        <c:choose>
            <c:when test="${not empty characters}">
                <form action="<c:url value='/Players/selectCharacter'/>" method="post" class="player-form">
                    <label for="characterId">Your character</label>
                    <select id="characterId" name="characterId" required>
                        <option value="">Select a character</option>
                        <c:forEach var="character" items="${characters}">
                            <option value="<c:out value='${character.id}'/>"><c:out value="${character.name}"/> — <c:out value="${character.role}"/></option>
                        </c:forEach>
                    </select>
                    <button class="btn btn-success" type="submit">Continue to game</button>
                </form>
            </c:when>
            <c:otherwise>
                <a class="btn" href="<c:url value='/Players/storyLookup'/>">Back to game lookup</a>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<%@include file="/jsp/playerFooter.jsp" %>
</body>
</html>
