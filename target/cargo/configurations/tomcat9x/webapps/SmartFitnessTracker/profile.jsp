<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html>
<head>
  <title>Profile - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Profile</h2>
    <div>
      <a class="btn btn-secondary" href="dashboard">Back to Dashboard</a>
      <a class="btn btn-outline-secondary" href="logout.jsp">Logout</a>
    </div>
  </div>

  <c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
  </c:if>
  <c:if test="${not empty success}">
    <div class="alert alert-success">${success}</div>
  </c:if>

  <form method="post" action="profile" class="row g-3">
    <div class="col-md-6">
      <label class="form-label">Name</label>
      <input class="form-control" type="text" name="name" value="${requestScope.name}" required />
    </div>
    <div class="col-md-6">
      <label class="form-label">Email</label>
      <input class="form-control" type="email" name="email" value="${requestScope.email}" required />
    </div>

    <div class="col-12 mt-4">
      <h5>Change Password (optional)</h5>
    </div>
    <div class="col-md-4">
      <label class="form-label">Current Password</label>
      <input class="form-control" type="password" name="currentPassword" />
    </div>
    <div class="col-md-4">
      <label class="form-label">New Password</label>
      <input class="form-control" type="password" name="newPassword" />
    </div>
    <div class="col-md-4">
      <label class="form-label">Confirm New Password</label>
      <input class="form-control" type="password" name="confirmPassword" />
    </div>

    <div class="col-12 mt-3">
      <button class="btn btn-primary">Save Changes</button>
    </div>
  </form>
</body>
</html>
