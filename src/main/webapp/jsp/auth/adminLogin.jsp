<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@include file="../taglib.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin sign in</title>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style/main.css" type="text/css" />
</head>
<body class="player-pages admin-auth">
<main class="main-other admin-login-main">
    <h1>Admin sign in</h1>
    <c:if test="${not empty loginError}">
        <p role="alert"><c:out value="${loginError}"/></p>
    </c:if>
    <form class="admin-login-form" method="post" action="<c:url value='/auth/login-admin'/>" autocomplete="on">
        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>" />
        <label for="email">Email</label>
        <input id="email" name="email" type="email" autocomplete="username" required maxlength="320" />
        <br><br>
        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required maxlength="4096" />
        <br><br>
        <button type="submit">Sign in</button>
    </form>
</main>
</body>
</html>
