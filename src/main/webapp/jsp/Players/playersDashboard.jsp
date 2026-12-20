<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 8/31/25
  Time: 4:53 PM
  To change this template use File | Settings | File Templates.
--%>
<%@page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@include file="../taglib.jsp" %>
<c:set var="pageTitle" value="Player Dashboard"/>

<html>
<!--TODO header should update with game name in it, not just on page-->
<%@include file="/jsp/head.jsp" %>
<body class="player-pages">
<%@include file="/jsp/header.jsp" %>

<main class="player-main main-other"><!-- keep your class, add player-main for layout -->

    <!-- Hero title like the mock -->
    <h1 class="player-hero">Welcome to <span><c:out value="${story.title}"/></span></h1>
    <h1>A Live Roll-Playing Murder Mystery Game</h1>

    <!-- STORY DETAILS -->
    <section class="player-section">
        <p class="section-intro">
            Welcome to your main page— Here you'll view game details include the scenes as well as share found clues, and finally submit your final guess.
        </p>

        <div class="story-details">
            <p><strong>Game:</strong> <c:out value="${story.title}"/></p>
            <p><strong>Game code:</strong> <c:out value="${gameCode}"/></p>
            <p><strong>Your character:</strong> <c:out value="${playerCharacter.name}"/></p>
            <p><strong>Details:</strong> <c:out value="${story.description}"/></p>
            <p><strong>Setting:</strong> <c:out value="${story.setting}"/></p>
        </div>
        <p class="center mt-3">
            <a class="btn btn-success" href="<c:url value='/Players/myCharacter'/>">My character &amp; personal notes</a>
            <a class="btn" href="<c:url value='/Players/selectCharacter'/>">Change character</a>
        </p>
    </section>

    <section class="player-section">
        <h2 class="section-title">Opening atmosphere</h2>
        <c:choose>
            <c:when test="${not empty weatherDialogue}">
                <p><c:out value="${weatherDialogue}"/></p>
            </c:when>
            <c:otherwise>
                <p class="muted">No weather introduction is available for this game.</p>
            </c:otherwise>
        </c:choose>
        <p class="muted">Current weather data provided by Open-Meteo.</p>
    </section>

    <section class="player-section" aria-live="polite">
        <h2 class="section-title">Current scene</h2>
        <div class="story-details" id="active-scene">
            <c:choose>
                <c:when test="${not empty activeScene}">
                    <h3 id="active-scene-title"><c:out value="${activeScene.title}"/></h3>
                    <p id="active-scene-description"><c:out value="${activeScene.description}"/></p>
                </c:when>
                <c:otherwise>
                    <h3 id="active-scene-title">The host has not selected a scene yet.</h3>
                    <p id="active-scene-description"></p>
                </c:otherwise>
            </c:choose>
        </div>
        <p id="scene-update-status" class="muted" role="status" aria-live="polite"></p>
    </section>




    <!-- CLUES -->
    <section class="player-section">
        <h2 class="section-title">CLUES</h2>
        <p>Submit a found clue below</p>
        <div id="revealed-clues">
            <c:choose>
                <c:when test="${not empty foundClues}">
                    <ul class="cards-list">
                    <c:forEach var="clue" items="${foundClues}" varStatus="cstat">
                        <li class="card">
                            <h3 class="card-title"> CLUE ${cstat.index + 1}: <c:out value="${clue.title}"/></h3>
                            <c:choose>
                                <c:when test="${not empty clue.imageUrl}">
                                    <img class="player-clue-image"
                                         src="<c:out value='${clue.imageUrl}'/>"
                                         alt="Image for clue: <c:out value='${clue.title}'/>"
                                         loading="lazy"
                                         onerror="this.hidden=true; this.nextElementSibling.hidden=false"/>
                                    <p class="muted clue-image-unavailable" hidden>Clue image unavailable.</p>
                                </c:when>
                                <c:otherwise>
                                    <p class="muted">No image added for this clue.</p>
                                </c:otherwise>
                            </c:choose>
                            <p class="muted"><strong>Location:</strong> <c:out value="${clue.locationFound}"/></p>
                            <p class="muted"><strong>Description:</strong> <c:out value="${clue.description}"/></p>
                        </li>
                    </c:forEach>
                    </ul>
                </c:when>
                <c:otherwise>
                    <p class="muted">No clues yet.</p>
                </c:otherwise>
            </c:choose>
        </div>
        <p>Clues left to find: <span id="remaining-clues"><c:out value="${remainingClues}"/></span></p>
        <div class="center mt-3">
            <a class="btn btn-success" href="<c:url value='/Players/playersSubmitFoundClue'/>">Add Clue</a>
        </div>
    </section>

    <!-- CHARACTERS -->
    <!--TODO each player object needs to be clickable to a player page?-->
    <!--TODO profile for each picture-->
    <section class="player-section">
        <h2 class="section-title">CHARACTERS</h2>

        <c:choose>
            <c:when test="${not empty characters}">
                <div class="grid grid-2">
                    <c:forEach var="ch" items="${characters}">
                        <article class="character-card">
                            <!-- Avatar: prefer provided initials; otherwise show a placeholder -->
                            <!-- needs characters initials in the bubble or picture, needs pronouns -->
                            <div class="char-body">
                                <p><strong>NAME: </strong> <a href="<c:url value='/Players/characters'><c:param name='id' value='${ch.id}'/></c:url>"><c:out value="${ch.name}"/></a></p>
                                <!--Profile Picture-->
                                <div class="char-avatar">
                                    <c:choose>
                                        <c:when test="${not empty ch.pictureUrl}">
                                            <img src="<c:out value='${ch.pictureUrl}'/>"
                                                 alt="Portrait of <c:out value='${ch.name}'/>"
                                                 onerror="this.hidden=true; this.nextElementSibling.hidden=false">
                                            <span class="character-choice-placeholder" hidden>No photo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="character-choice-placeholder">No photo</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <p><strong>Bio: </strong> <c:out value="${ch.bio}"/></p>
                                <p><strong>Role: </strong> <c:out value="${ch.role}"/></p>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <p class="muted">No characters yet.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- SUBMIT GUESS -->
    <!-- TODO can show up once all clues have been found-->
    <!--TODO -->
    <section class="player-section">
        <h2 class="section-title">Who-done-it</h2>
        <p>submit your guess, but careful you only get one chance.</p>
        <br>
        <div class="center mt-3">
            <a class="btn btn-danger" href="<c:url value='/Players/PlayersSubmitFinalGuess'/>">Accuse!!!</a>
        </div>
    </section>

</main>

<script>
    (function () {
        const title = document.getElementById("active-scene-title");
        const description = document.getElementById("active-scene-description");
        const status = document.getElementById("scene-update-status");
        const revealedClues = document.getElementById("revealed-clues");
        const remainingClues = document.getElementById("remaining-clues");
        const sceneCards = document.querySelectorAll(".scene-card");
        let refreshing = false;

        function textElement(tagName, text, className) {
            const element = document.createElement(tagName);
            element.textContent = text || "";
            if (className) element.className = className;
            return element;
        }

        function renderClues(clues) {
            revealedClues.replaceChildren();
            if (clues.length === 0) {
                revealedClues.appendChild(textElement("p", "No clues yet.", "muted"));
                return;
            }

            const list = textElement("ul", "", "cards-list");
            clues.forEach(function (clue, index) {
                const card = textElement("li", "", "card");
                card.appendChild(textElement("h3", "CLUE " + (index + 1) + ": " + clue.title, "card-title"));
                if (clue.imageUrl) {
                    const image = document.createElement("img");
                    image.className = "player-clue-image";
                    image.src = clue.imageUrl;
                    image.alt = "Image for clue: " + clue.title;
                    image.loading = "lazy";
                    image.addEventListener("error", function () {
                        image.hidden = true;
                        image.nextElementSibling.hidden = false;
                    }, {once: true});
                    const unavailable = textElement("p", "Clue image unavailable.", "muted clue-image-unavailable");
                    unavailable.hidden = true;
                    card.appendChild(image);
                    card.appendChild(unavailable);
                } else {
                    card.appendChild(textElement("p", "No image added for this clue.", "muted"));
                }
                card.appendChild(textElement("p", "Location: " + (clue.locationFound || ""), "muted"));
                card.appendChild(textElement("p", "Description: " + (clue.description || ""), "muted"));
                list.appendChild(card);
            });
            revealedClues.appendChild(list);
        }

        async function refreshActiveScene() {
            if (refreshing) return;
            refreshing = true;
            try {
                const response = await fetch("<c:url value='/Players/currentGameState'/>", {
                    cache: "no-store",
                    credentials: "same-origin"
                });
                if (!response.ok) {
                    if (response.status === 404) {
                        window.location.assign("<c:url value='/Players/storyLookup'/>");
                        return;
                    }
                    status.textContent = "Live scene update failed (HTTP " + response.status
                        + "). Refresh this page or rejoin with the game code.";
                    return;
                }
                const gameState = await response.json();
                const activeScene = gameState.activeScene;
                title.textContent = activeScene ? activeScene.title : "The host has not selected a scene yet.";
                description.textContent = activeScene ? activeScene.description : "";
                sceneCards.forEach(function (card) {
                    card.classList.toggle("active-scene",
                        activeScene !== null && Number(card.dataset.sceneId) === activeScene.id);
                });
                renderClues(gameState.foundClues);
                remainingClues.textContent = gameState.remainingClues;
                status.textContent = "Live scene updates are connected.";
            } catch (error) {
                console.error("Unable to refresh the current scene", error);
                status.textContent = "Unable to check for scene updates. Check your connection.";
            } finally {
                refreshing = false;
            }
        }

        refreshActiveScene();
        window.setInterval(refreshActiveScene, 5000);
    }());
</script>

<%@include file="/jsp/playerFooter.jsp" %>
</body>
</html>
