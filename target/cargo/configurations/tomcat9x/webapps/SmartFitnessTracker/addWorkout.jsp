<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html>
<head>
  <title>Add Workout - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-5">
  <h2>Add Workout</h2>
  <form method="post" action="addWorkout" class="mt-4">
    <div class="mb-3">
      <label class="form-label">Duration (mins)</label>
      <input class="form-control" type="number" name="duration" min="1" required />
    </div>
    <div class="mb-3">
      <label class="form-label">Distance (km)</label>
      <input class="form-control" type="number" step="0.1" name="distance" min="0" required />
    </div>
    <div class="mb-3">
      <label class="form-label">Calories</label>
      <input class="form-control" type="number" name="calories" min="0" required />
    </div>
    <div class="mb-3">
      <label class="form-label">Activity Type (optional override)</label>
      <select class="form-select" name="typeOverride">
        <option value="">Auto (Use ML prediction)</option>
        <option>Walking</option>
        <option>Running</option>
        <option>Cycling</option>
        <option>Gym</option>
      </select>
    </div>
    <div class="mb-3">
      <label class="form-label">Notes</label>
      <input class="form-control" type="text" name="notes" />
    </div>
    <button class="btn btn-primary">Save Workout (will use ML to predict type)</button>
    <a class="btn btn-secondary" href="dashboard">Cancel</a>
  </form>
</body>
</html>
