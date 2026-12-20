<%@ page contentType="text/html;charset=UTF-8" %>
<%@include file="../taglib.jsp" %>
<html>
<head>
    <title>Create Clues: Part 3/4</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" />
</head>
<body class="host">
<%@include file="/jsp/hostHeader.jsp" %>
<main class="page-main">
    <div class="container">
        <h1>New Clues: Part 3/4</h1>

        <form class="story-form-card" method="post" enctype="multipart/form-data"
              action="<c:url value='/Host/hostCreateClues'/>">
            <input type="hidden" name="action" value="add"/>
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
            <c:if test="${not empty uploadError}">
                <p class="error" role="alert"><c:out value="${uploadError}"/></p>
            </c:if>

            <label for="clueTitle">Title</label>
            <input id="clueTitle" name="title" type="text" required value="<c:out value='${param.title}'/>"
                   placeholder="Ex: 1942 WWI Mantle Rifle"/>

            <label for="clueDesc">Description</label>
            <textarea id="clueDesc" name="description" rows="3"
                      placeholder="Short description of the clue"><c:out value="${param.description}"/></textarea>

            <label for="clueImg">Image URL (optional)</label>
            <input id="clueImg" name="imageUrl" type="url" value="<c:out value='${param.imageUrl}'/>"
                   placeholder="https://example.com/clue.jpg"/>

            <p class="image-upload-help">Or choose an image, or take one with your device camera. Use one image source only. Images must be JPEG, PNG, GIF, or WebP and 5 MB or smaller.</p>
            <label for="imageFile">Choose an existing image</label>
            <input id="imageFile" name="imageFile" type="file" accept="image/jpeg,image/png,image/gif,image/webp"/>
            <label for="cameraImageFile">Take a photo</label>
            <input id="cameraImageFile" name="cameraImageFile" type="file"
                   accept="image/jpeg,image/png,image/gif,image/webp" capture="environment"/>

            <button class="btn-primary" type="submit">Add Clue</button>
        </form>

        <h2>Current Clues</h2>
        <c:choose>
            <c:when test="${empty draft.clues}">
                <p>No clues added yet.</p>
            </c:when>
            <c:otherwise>
                <div class="admin-table-wrap"><table class="table">
                    <thead><tr><th>#</th><th>Title</th><th>Image</th><th>Description</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${draft.clues}" varStatus="st">
                        <tr>
                            <td data-label="#">${st.index + 1}</td>
                            <td data-label="Title">${c.title}</td>
                            <td data-label="Image">
                                <c:choose>
                                    <c:when test="${not empty c.imageUrl}">
                                        <a href="<c:out value='${c.imageUrl}'/>" target="_blank" rel="noopener">
                                            <img class="draft-image-preview" src="<c:out value='${c.imageUrl}'/>"
                                                 alt="Image for clue: <c:out value='${c.title}'/>" loading="lazy"/>
                                        </a>
                                    </c:when>
                                    <c:otherwise>-</c:otherwise>
                                </c:choose>
                            </td>
                            <td data-label="Description">${c.description}</td>
                            <td data-label="">
                                <form method="post" action="<c:url value='/Host/hostCreateClues'/>" style="display:inline;">
                                    <input type="hidden" name="action" value="remove"/>
                                    <input type="hidden" name="index" value="${st.index}"/>
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                    <button class="btn danger small" type="submit">Remove</button>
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
            <a class="btn" href="<c:url value='/Host/hostCreateScenes'/>">← Back</a>
            <form method="post" action="<c:url value='/Host/hostCreateClues'/>" style="display:inline;">
                <input type="hidden" name="action" value="next"/>
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                <button class="btn primary" type="submit">Next: Characters →</button>
            </form>
        </nav>
    </div>
</main>
<%@include file="/jsp/footer.jsp" %>
</body>
</html>
