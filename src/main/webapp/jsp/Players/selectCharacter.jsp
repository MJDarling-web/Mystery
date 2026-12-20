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
                    <fieldset class="character-choice-list">
                        <legend>Your character</legend>
                        <c:forEach var="character" items="${characters}">
                            <label class="character-choice" for="character-${character.id}">
                                <input id="character-${character.id}" type="radio" name="characterId"
                                       value="<c:out value='${character.id}'/>" required/>
                                <span class="character-choice-content">
                                    <c:choose>
                                        <c:when test="${not empty character.pictureUrl}">
                                            <img class="character-choice-image"
                                                 src="<c:out value='${character.pictureUrl}'/>"
                                                 alt="Portrait of <c:out value='${character.name}'/>"
                                                 onerror="this.hidden=true; this.nextElementSibling.hidden=false"/>
                                            <span class="character-choice-placeholder" hidden>No photo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="character-choice-placeholder">No photo</span>
                                        </c:otherwise>
                                    </c:choose>
                                    <span class="character-choice-info">
                                        <strong><c:out value="${character.name}"/></strong>
                                        <c:if test="${not empty character.role}">
                                            <span><c:out value="${character.role}"/></span>
                                        </c:if>
                                    </span>
                                </span>
                            </label>
                        </c:forEach>
                    </fieldset>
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
