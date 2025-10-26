<%@ page contentType="text/html;charset=UTF-8" language="java" import="models.Workout" %>
<!doctype html>
<html>
<head>
  <title>Edit Workout - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
  <h2>Edit Workout</h2>
  <%
    Workout w = (Workout) request.getAttribute("workout");
    if (w == null) { response.sendRedirect(request.getContextPath()+"/dashboard"); return; }
  %>
  <form method="post" action="editWorkout" class="mt-4">
    <input type="hidden" name="id" value="<%= w.getId() %>" />
    <div class="mb-3">
      <label class="form-label">Duration (mins)</label>
      <input class="form-control" type="number" name="duration" min="1" required value="<%= w.getDuration() %>" />
    </div>
    <div class="mb-3">
      <label class="form-label">Distance (km)</label>
      <input class="form-control" type="number" step="0.1" name="distance" min="0" required value="<%= w.getDistance() %>" />
    </div>
    <div class="mb-3">
      <label class="form-label">Calories</label>
      <input class="form-control" type="number" name="calories" min="0" required value="<%= w.getCalories() %>" />
    </div>
    <div class="mb-3">
      <label class="form-label">Notes</label>
      <input class="form-control" type="text" name="notes" value="<%= w.getNotes() == null ? "" : w.getNotes() %>" />
    </div>
    <button class="btn btn-primary">Save</button>
    <a class="btn btn-secondary" href="dashboard">Cancel</a>
  </form>
</body>
</html>
