<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head><title>Harborview Claims</title></head>
<body>
  <h1>Claims</h1>

  <form method="get" action="claims">
    <input type="text" name="q" value="<%= request.getParameter("q") %>" />
    <button type="submit">Search</button>
  </form>

  <%-- The search text and the claim description are written to the page as they came in. --%>
  <p>Results for: <%= request.getParameter("q") %></p>
  <div id="results">${claimsJson}</div>
  <div id="claim">${claimJson}</div>

  <form method="post" action="claims/${param.id}/photos" enctype="multipart/form-data">
    <input type="file" name="photo" />
    <button type="submit">Upload photo</button>
  </form>

  <form method="post" action="claims/${param.id}/approve">
    <input type="text" name="amount" />
    <button type="submit">Approve payout</button>
  </form>
</body>
</html>
