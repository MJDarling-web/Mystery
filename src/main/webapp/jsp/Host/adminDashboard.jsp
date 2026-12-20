<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 8/17/25
  Time: 3:48 PM
  To change this template use File | Settings | File Templates.
--%>
<!-- AdminDashboard pulls stores through GET related to host ID servlet used is adminDashboardServlet-->
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@include file="../taglib.jsp" %>
<html>
<head>
    <title>Admin Dashboard</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css" />
</head>

<body class="host">
<%@include file="/jsp/hostHeader.jsp" %>

<main class="page-main">
    <div class="container host-dashboard">
        <header class="dashboard-intro">
            <div>
                <h1>Host Dashboard Welcome, <c:out value="${sessionScope.authenticatedUsername}"/>!</h1>
                <p>Review your stories, manage live games, or create a new mystery.</p>
            </div>
            <a class="dashboard-create-button" href="<c:url value='/Host/hostCreateNewStory'/>">Create a new story</a>
        </header>

        <c:choose>
            <c:when test="${empty stories}">
                <section class="dashboard-empty-state">
                    <h2>No stories yet</h2>
                    <p>Create a story to start building scenes, characters, and clues.</p>
                    <a class="dashboard-create-button" href="<c:url value='/Host/hostCreateNewStory'/>">Create your first story</a>
                </section>
            </c:when>
            <c:otherwise>
                <section class="dashboard-story-list" aria-label="Your stories">
                    <c:forEach var="item" items="${stories}">
                        <article class="dashboard-story">
                            <header class="dashboard-story-header">
                                <div class="dashboard-story-heading">
                                    <p class="dashboard-eyebrow">Story #<c:out value="${item.id}"/></p>
                                    <h2><c:out value="${item.title}"/></h2>
                                </div>
                                <nav class="dashboard-story-actions" aria-label="Story actions">
                                    <a href="<c:url value='/Host/startEdit'><c:param name='storyId' value='${item.id}'/></c:url>">Edit story</a>
                                    <a href="<c:url value='/Host/deleteStory'><c:param name='storyId' value='${item.id}'/></c:url>"
                                       onclick="return confirm('Are you sure you want to delete this story?');">Delete story</a>
                                </nav>
                            </header>

                            <dl class="dashboard-story-details">
                                <div>
                                    <dt>Description</dt>
                                    <dd><c:choose><c:when test="${not empty item.description}"><c:out value="${item.description}"/></c:when><c:otherwise><span class="dashboard-muted">No description</span></c:otherwise></c:choose></dd>
                                </div>
                                <div>
                                    <dt>Setting</dt>
                                    <dd><c:choose><c:when test="${not empty item.setting}"><c:out value="${item.setting}"/></c:when><c:otherwise><span class="dashboard-muted">Not specified</span></c:otherwise></c:choose></dd>
                                </div>
                            </dl>

                            <section class="dashboard-live-games" aria-label="Live games for this story">
                                <div class="dashboard-section-heading">
                                    <h3>Live games</h3>
                                    <form action="<c:url value='/Host/game'/>" method="post">
                                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                        <input type="hidden" name="action" value="start"/>
                                        <input type="hidden" name="storyId" value="<c:out value='${item.id}'/>"/>
                                        <button type="submit">Start new game</button>
                                    </form>
                                </div>

                                <c:choose>
                                    <c:when test="${empty gamesByStory[item.id]}">
                                        <p class="dashboard-muted">No live games for this story yet.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="dashboard-game-list">
                                            <c:forEach var="game" items="${gamesByStory[item.id]}">
                                                <article class="live-game">
                                                    <header class="live-game-header">
                                                        <p><span>Game code</span><strong><c:out value="${game.joinCode}"/></strong></p>
                                                        <p><span>Current scene</span><strong>
                                                            <c:choose>
                                                                <c:when test="${not empty game.activeScene}"><c:out value="${game.activeScene.title}"/></c:when>
                                                                <c:otherwise>Not selected</c:otherwise>
                                                            </c:choose>
                                                        </strong></p>
                                                    </header>

                                                    <form class="live-game-scene-form" action="<c:url value='/Host/game'/>" method="post">
                                                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                                        <input type="hidden" name="action" value="selectScene"/>
                                                        <input type="hidden" name="gameId" value="<c:out value='${game.id}'/>"/>
                                                        <label for="scene-${game.id}">Active scene</label>
                                                        <select id="scene-${game.id}" name="sceneId">
                                                            <option value="">No scene selected</option>
                                                            <c:forEach var="scene" items="${item.scenes}">
                                                                <c:choose>
                                                                    <c:when test="${not empty game.activeScene and game.activeScene.id == scene.id}">
                                                                        <option value="${scene.id}" selected="selected"><c:out value="${scene.displayOrder}"/>. <c:out value="${scene.title}"/></option>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        <option value="${scene.id}"><c:out value="${scene.displayOrder}"/>. <c:out value="${scene.title}"/></option>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </c:forEach>
                                                        </select>
                                                        <button type="submit">Update scene</button>
                                                    </form>

                                                    <div class="live-game-actions">
                                                        <form action="<c:url value='/Host/game'/>" method="post"
                                                              onsubmit="return confirm('Reset this game? This clears its revealed clues and current scene but keeps its game code.');">
                                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                                            <input type="hidden" name="action" value="reset"/>
                                                            <input type="hidden" name="gameId" value="<c:out value='${game.id}'/>"/>
                                                            <button type="submit">Reset game</button>
                                                        </form>
                                                        <form action="<c:url value='/Host/game'/>" method="post"
                                                              onsubmit="return confirm('Delete this game? Its game code will stop working. The story template will remain.');">
                                                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                                            <input type="hidden" name="action" value="delete"/>
                                                            <input type="hidden" name="gameId" value="<c:out value='${game.id}'/>"/>
                                                            <button type="submit">Delete game</button>
                                                        </form>
                                                    </div>

                                                    <details class="clue-qr-list">
                                                        <summary>Print clue QR codes</summary>
                                                        <p>Players scan a code and confirm before the clue is shared.</p>
                                                        <c:forEach var="clue" items="${item.clues}">
                                                            <figure class="clue-qr">
                                                                <img loading="lazy"
                                                                     src="<c:url value='/Host/clueQr'><c:param name='game' value='${game.joinCode}'/><c:param name='clue' value='${clue.id}'/></c:url>"
                                                                     alt="QR code for clue: <c:out value='${clue.title}'/>"/>
                                                                <figcaption><c:out value="${clue.title}"/> (ID <c:out value="${clue.id}"/>)</figcaption>
                                                            </figure>
                                                        </c:forEach>
                                                    </details>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </section>
                        </article>
                    </c:forEach>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
</main>
<%@include file="/jsp/footer.jsp" %>
</body>
</html>
