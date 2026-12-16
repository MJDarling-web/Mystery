<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/jsp/taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <title>Something went wrong</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>"/>
</head>
<body class="player-pages">
<main class="main-other">
    <h1>Something went wrong</h1>
    <p>We couldn't complete that request. Please try again.</p>
    <p>If the problem continues, share this reference with the site administrator:
        <code><c:out value="${requestScope.requestId}"/></code>
    </p>
    <a class="btn" href="<c:url value='/'/>">Return home</a>
</main>
<%@ include file="/jsp/playerFooter.jsp" %>
</body>
</html>
