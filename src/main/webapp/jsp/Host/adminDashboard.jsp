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
    <div class="container">

    <h1 class="game_welcome">Host Dashboard Welcome, <c:out value="${sessionScope.authenticatedUsername}"/>!</h1>
    <p>Review your stories, manage live games, or create a new mystery.</p>
        <c:if test="${not empty stories}">
        <div class="admin-table-wrap">
        <table class="left-aligned-table">
            <thead>
            <tr>
                <th>Story ID</th>
                <th>Title</th>
                <th>Description</th>
                <th>Setting</th>
                <th>Actions</th>
                <th>Live games</th>
            </tr>
            </thead>

            <tbody>
            <c:forEach var ="item" items="${stories}">
                <tr>
                    <td data-label="Story ID">${item.id}</td>
                    <td data-label="Title">${item.title}</td>
                    <td data-label="Description">${item.description}</td>
                    <td data-label="Setting">${item.setting}</td>
                    <td data-label="Actions">
                        <a href="${pageContext.request.contextPath}/Host/startEdit?storyId=${item.id}">
                            Edit
                        </a>
                        |
                        <a href="${pageContext.request.contextPath}/Host/deleteStory?storyId=${item.id}"
                           onclick="return confirm('Are you sure you want to delete this story?');">
                            Delete
                        </a>
                    </td>
                    <td data-label="Live games">
                        <form action="<c:url value='/Host/game'/>" method="post">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                            <input type="hidden" name="action" value="start"/>
                            <input type="hidden" name="storyId" value="${item.id}"/>
                            <button type="submit">Start new game</button>
                        </form>
                        <c:forEach var="game" items="${gamesByStory[item.id]}">
                            <section class="live-game">
                                <p><strong>Game code:</strong> <c:out value="${game.joinCode}"/></p>
                                <p><strong>Current scene:</strong>
                                    <c:choose>
                                        <c:when test="${not empty game.activeScene}">
                                            <c:out value="${game.activeScene.title}"/>
                                        </c:when>
                                        <c:otherwise>Not selected</c:otherwise>
                                    </c:choose>
                                </p>
                                <form action="<c:url value='/Host/game'/>" method="post">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                    <input type="hidden" name="action" value="selectScene"/>
                                    <input type="hidden" name="gameId" value="${game.id}"/>
                                    <label for="scene-${game.id}">Active scene</label>
                                    <select id="scene-${game.id}" name="sceneId">
                                        <option value="">No scene selected</option>
                                        <c:forEach var="scene" items="${item.scenes}">
                                            <c:choose>
                                                <c:when test="${not empty game.activeScene and game.activeScene.id == scene.id}">
                                                    <option value="${scene.id}" selected="selected">
                                                        <c:out value="${scene.displayOrder}"/>. <c:out value="${scene.title}"/>
                                                    </option>
                                                </c:when>
                                                <c:otherwise>
                                                    <option value="${scene.id}">
                                                        <c:out value="${scene.displayOrder}"/>. <c:out value="${scene.title}"/>
                                                    </option>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:forEach>
                                    </select>
                                    <button type="submit">Update scene</button>
                                </form>
                                <form action="<c:url value='/Host/game'/>" method="post"
                                      onsubmit="return confirm('Reset this game? This clears its revealed clues and current scene but keeps its game code.');">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                    <input type="hidden" name="action" value="reset"/>
                                    <input type="hidden" name="gameId" value="${game.id}"/>
                                    <button type="submit">Reset game</button>
                                </form>
                                <form action="<c:url value='/Host/game'/>" method="post"
                                      onsubmit="return confirm('Delete this game? Its game code will stop working. The story template will remain.');">
                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}"/>
                                    <input type="hidden" name="action" value="delete"/>
                                    <input type="hidden" name="gameId" value="${game.id}"/>
                                    <button type="submit">Delete game</button>
                                </form>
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
                            </section>
                        </c:forEach>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        <!-- edit/delete button to forward to that stories "final/review" page-->
    </table>
        </div>
</c:if>

<!-- include id, title, description, setting, creator id -->
<!-- include edit and delete buttons that then take you to the story details page?-->

        <h3><a href="<c:url value='/Host/hostCreateNewStory'/>">Create a new story</a></h3>

    </div>
    </main>
<%@include file="/jsp/footer.jsp" %>
</body>
</html>
