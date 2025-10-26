<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html>
<head>
  <title>Login - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
  <h2>Login to FitLife</h2>
  <form method="post" action="login" class="mt-4">
    <div class="mb-3">
      <label class="form-label">Email</label>
      <input class="form-control" type="email" name="email" required />
    </div>
    <div class="mb-3">
      <label class="form-label">Password</label>
      <input class="form-control" type="password" name="password" required />
    </div>
    <button class="btn btn-primary">Login</button>
  </form>
  <p class="mt-3">Don't have an account? <a href="signup.jsp">Sign up</a></p>
  <c:if test="${not empty error}">
    <div class="alert alert-danger mt-3">${error}</div>
  </c:if>
</body>
</html>
