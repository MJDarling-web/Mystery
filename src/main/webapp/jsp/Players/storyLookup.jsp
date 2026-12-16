<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 9/13/25
  Time: 11:12 AM
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="../taglib.jsp" %>

<html>
<head>
    <title>Story Look up</title>
    <link rel="stylesheet" href="<c:url value='/style/main.css'/>" type="text/css" />

</head>
<body class="player-pages">
<%@include file="/jsp/header.jsp" %>

  <main class="main-other">
    <h2>Enter your game code to get started</h2>

    <form  action="<c:url value='/Players/storyLookup'/>" method="post">
      <label for="gameCode">Game code</label>
      <input type="text" name="gameCode" id="gameCode" maxlength="8" required autocomplete="off"/>
      <input type="submit" value="Let's Start Playing!"/>
    </form>
    <c:if test="${not empty error}">
      <p class="error"><c:out value="${error}"/></p>
    </c:if>
    
  </main>

  <%@include file="/jsp/playerFooter.jsp" %>
</body>
</html>
