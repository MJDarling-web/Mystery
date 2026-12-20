<%@ page contentType="text/html;charset=UTF-8" %>
<%@include file="../taglib.jsp" %>
<html>
<head>
    <title>Create Characters: Part 4/4</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" />
</head>
<body class="host">
<%@include file="/jsp/hostHeader.jsp" %>
<main class="page-main">
    <div class="container">
        <h1>Create Characters: Part 4/4</h1>

        <form class="story-form-card" method="post" enctype="multipart/form-data"
              action="<c:url value='/Host/hostCreateCharacters'/>">
            <input type="hidden" name="action" value="add"/>
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
            <c:if test="${not empty uploadError}">
                <p class="error" role="alert"><c:out value="${uploadError}"/></p>
            </c:if>

            <label for="name">Name</label>
            <input id="name" name="name" type="text" required value="<c:out value='${param.name}'/>"
                   placeholder="Ex: Mr. Schmuskers"/>

            <label for="bio">Bio/Background</label>
            <textarea id="bio" name="bio" rows="3"
                      placeholder="Ex: Heir to the Schmuskers Candy Co. ..."><c:out value="${param.bio}"/></textarea>

            <label for="role">Role</label>
            <input id="role" name="role" type="text" value="<c:out value='${param.role}'/>"
                   placeholder="Ex: friend, nephew, brother, evil twin"/>

            <div class="inline">
                <span>Guilt?</span>
                <label><input type="radio" name="guilty" value="true"> YES</label>
                <label><input type="radio" name="guilty" value="false" checked> No</label>
            </div>

            <div class="inline">
                <span>Murdered?</span>
                <label><input type="radio" name="murdered" value="true"> YES</label>
                <label><input type="radio" name="murdered" value="false" checked> No</label>
            </div>

            <label for="imageUrl">Profile picture URL (optional)</label>
            <input id="imageUrl" name="imageUrl" type="url" value="<c:out value='${param.imageUrl}'/>"
                   placeholder="https://example.com/photo.jpg"/>

            <p class="image-upload-help">Or choose a photo, or take one with your device camera. Use one image source only. Images must be JPEG, PNG, GIF, or WebP and 5 MB or smaller.</p>
            <label for="imageFile">Choose an existing photo</label>
            <input id="imageFile" name="imageFile" type="file" accept="image/jpeg,image/png,image/gif,image/webp"/>
            <label for="cameraImageFile">Take a photo</label>
            <input id="cameraImageFile" name="cameraImageFile" type="file"
                   accept="image/jpeg,image/png,image/gif,image/webp" capture="environment"/>

            <button class="btn-primary" type="submit">Add Character</button>
        </form>

        <h2>Current Characters</h2>
        <c:choose>
            <c:when test="${empty draft.characters}">
                <p>No characters added yet.</p>
            </c:when>
            <c:otherwise>
                <div class="admin-table-wrap"><table class="table">
                    <thead><tr><th>#</th><th>Photo</th><th>Name</th><th>Role</th><th>Guilty</th><th>Murdered</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="ch" items="${draft.characters}" varStatus="st">
                        <tr>
                            <td data-label="#">${st.index + 1}</td>
                            <td data-label="Photo">
                                <c:if test="${not empty ch.imageUrl}">
                                    <img class="draft-image-preview" src="<c:out value='${ch.imageUrl}'/>"
                                         alt="Profile photo for <c:out value='${ch.name}'/>" loading="lazy"/>
                                </c:if>
                                <c:if test="${empty ch.imageUrl}">-</c:if>
                            </td>
                            <td data-label="Name"><c:out value="${ch.name}"/></td>
                            <td data-label="Role"><c:out value="${ch.role}"/></td>
                            <td data-label="Guilty"><c:out value='${ch.guilty ? "Yes" : "No"}'/></td>
                            <td data-label="Murdered"><c:out value='${ch.murdered ? "Yes" : "No"}'/></td>
                            <td data-label="">
                                <form method="post" action="<c:url value='/Host/hostCreateCharacters'/>" style="display:inline;">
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
            <a class="btn" href="<c:url value='/Host/hostCreateClues'/>">← Back</a>
            <form method="post" action="<c:url value='/Host/hostCreateCharacters'/>" style="display:inline;">
                <input type="hidden" name="action" value="next"/>
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                <button class="btn primary" type="submit">Next: Review →</button>
            </form>
        </nav>
    </div>
</main>
<%@include file="/jsp/footer.jsp" %>
</body>
</html>
