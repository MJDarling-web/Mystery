<%--
  Created by IntelliJ IDEA.
  User: micahdarling
  Date: 8/12/25
  Time: 5:10 PM
  To change this template use File | Settings | File Templates.
--%>
<header class="host-header">
  <div class="left">
    <form method="get" action="<c:url value='/'/>">
      <button type="submit" class="btn">Home</button>
    </form>
    <form method="get" action="<c:url value='/Host/adminDashboard'/>">
      <button type="submit" class="btn">Admin Dashboard</button>
    </form>
    <form method="post" action="<c:url value='/auth/logout'/>">
      <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>" />
      <button type="submit" class="btn">Sign Out</button>
    </form>
  </div>

</header>
