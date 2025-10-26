<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html>
<head>
  <title>ML Evaluation - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h2>Machine Learning Evaluation</h2>
    <div>
      <a class="btn btn-secondary" href="dashboard">Back to Dashboard</a>
    </div>
  </div>

  <c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
  </c:if>

  <c:if test="${empty error}">
    <div class="mb-3">
      <h5>Accuracy</h5>
      <p><strong>${accuracy}%</strong></p>
    </div>
    <div class="mb-3">
      <h5>Summary</h5>
      <pre>${summary}</pre>
    </div>
    <div class="mb-3">
      <h5>Class Details</h5>
      <pre>${classDetails}</pre>
    </div>
    <div class="mb-3">
      <h5>Confusion Matrix</h5>
      <pre>${matrix}</pre>
    </div>
  </c:if>
</body>
</html>
