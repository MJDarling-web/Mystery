<%@ page contentType="text/html;charset=UTF-8" %>
<%@include file="../taglib.jsp" %>
<html>
<head>
    <title>Create Scenes: Part 2/4</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" />
</head>
<body class="host">
<%@include file="/jsp/hostHeader.jsp" %>
<main class="page-main">
    <div class="container">
        <h1>New Scenes: Part 2/4</h1>
        <p class="step-guidance" role="note">
            Add every scene for this story here, one at a time, before moving on.
            Select <strong>Add Scene</strong> for each scene, then review the list below.
            Your scenes are saved with the story when you select <strong>Save</strong> on the final review step.
        </p>

        <form class="story-form-card" method="post" action="<c:url value='/Host/hostCreateScenes'/>">
            <input type="hidden" name="action" value="add"/>
            <label for="sceneTitle">Scene Title</label>
            <input id="sceneTitle" name="sceneTitle" type="text" required placeholder="Ex: Cocktail Hour"/>

            <label for="sceneDescription">Tasks / Description</label>
            <textarea id="sceneDescription" name="sceneDescription" rows="3"
                      placeholder="Ex: Meet at least 3 guests and introduce your name"></textarea>

            <label for="displayOrder">Order (optional)</label>
            <input id="displayOrder" name="displayOrder" type="number" min="1"/>

            <button class="btn-primary" type="submit">Add Scene</button>
        </form>

        <h2>Current Scenes</h2>
        <c:choose>
            <c:when test="${empty draft.scenes}">
                <p>No scenes added yet.</p>
            </c:when>
            <c:otherwise>
                <div class="admin-table-wrap"><table class="table">
                    <thead><tr><th>#</th><th>Title</th><th>Description</th><th>Order</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="s" items="${draft.scenes}" varStatus="st">
                        <tr>
                            <td data-label="#">${st.index + 1}</td>
                            <td data-label="Title">${s.title}</td>
                            <td data-label="Description">${s.description}</td>
                            <td data-label="Order">${s.displayOrder}</td>
                            <td data-label="">
                                <form method="post" action="<c:url value='/Host/hostCreateScenes'/>" style="display:inline;">
                                    <input type="hidden" name="action" value="delete"/>
                                    <input type="hidden" name="index" value="${st.index}"/>
                                    <button class="btn danger small" type="submit">Delete</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                </div>
            </c:otherwise>
        </c:choose>

        <nav class="wizard-nav">
            <a class="btn" href="<c:url value='/Host/hostCreateNewStory'/>">← Back</a>
            <form method="post" action="<c:url value='/Host/hostCreateScenes'/>" style="display:inline;">
                <input type="hidden" name="action" value="next"/>
                <button class="btn primary" type="submit">Next: Clues →</button>
            </form>
        </nav>
    </div>
</main>
<%@include file="/jsp/footer.jsp" %>
</body>
</html>
