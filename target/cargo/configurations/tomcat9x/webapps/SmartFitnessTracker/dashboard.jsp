<%@ page contentType="text/html;charset=UTF-8" language="java" import="java.util.*,java.sql.*" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html>
<head>
  <title>Dashboard - FitLife</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="container py-4">
  <div class="d-flex justify-content-between align-items-center">
    <h2>Welcome, ${sessionScope.user}</h2>
    <div>
      <a class="btn btn-outline-info me-2" href="profile">Profile</a>
      <a class="btn btn-outline-warning me-2" href="ml">ML Metrics</a>
      <a class="btn btn-success" href="addWorkout.jsp">Add Workout</a>
      <a class="btn btn-outline-secondary" href="logout.jsp">Logout</a>
    </div>
  </div>

  <c:if test="${not empty requestScope.predictedType}">
    <div class="alert alert-info mt-3">
      Predicted Activity: <strong>${requestScope.predictedType}</strong>
    </div>
  </c:if>

  <h4 class="mt-4">Your Workouts</h4>
  <form method="get" action="dashboard" class="row g-2 mb-3">
    <div class="col-auto">
      <input class="form-control" type="text" name="q" placeholder="Search notes or type" value="${param.q}" />
    </div>
    <div class="col-auto">
      <select name="type" class="form-select">
        <option value="">All types</option>
        <option ${param.type=='Running' ? 'selected' : ''}>Running</option>
        <option ${param.type=='Walking' ? 'selected' : ''}>Walking</option>
        <option ${param.type=='Cycling' ? 'selected' : ''}>Cycling</option>
        <option ${param.type=='Gym' ? 'selected' : ''}>Gym</option>
      </select>
    </div>
    <div class="col-auto">
      <input class="form-control" type="date" name="from" value="${param.from}" placeholder="From" />
    </div>
    <div class="col-auto">
      <input class="form-control" type="date" name="to" value="${param.to}" placeholder="To" />
    </div>
    <div class="col-auto">
      <input class="form-control" type="number" name="durMin" min="0" value="${param.durMin}" placeholder="Min mins" />
    </div>
    <div class="col-auto">
      <input class="form-control" type="number" name="durMax" min="0" value="${param.durMax}" placeholder="Max mins" />
    </div>
    <div class="col-auto">
      <button class="btn btn-outline-primary">Filter</button>
    </div>
  </form>

  <table class="table table-striped">
    <thead><tr><th>Type</th><th>Duration</th><th>Distance</th><th>Calories</th><th>Notes</th><th>Date</th><th>Actions</th></tr></thead>
    <tbody>
      <%
        java.util.List<String[]> rows = (java.util.List<String[]>) request.getAttribute("workouts");
        if (rows != null) {
            for (String[] r : rows) {
      %>
      <tr>
        <td><%= r[0] %></td>
        <td><%= r[1] %></td>
        <td><%= r[2] %></td>
        <td><%= r[3] %></td>
        <td><%= r[4] %></td>
                <td><%= r[5] %></td>
                <td>
                  <a class="btn btn-sm btn-primary" href="editWorkout?id=<%= r[6] != null ? r[6] : "" %>">Edit</a>
                  <form method="post" action="deleteWorkout" style="display:inline-block" onsubmit="return confirm('Delete this workout?');">
                    <input type="hidden" name="id" value="<%= r[6] != null ? r[6] : "" %>" />
                    <button class="btn btn-sm btn-danger">Delete</button>
                  </form>
                </td>
      </tr>
      <%      }
        }
      %>
    </tbody>
  </table>

  <div class="row mt-4">
    <div class="col-md-6">
      <h5>Total Calories by Activity</h5>
      <canvas id="calorieChart"></canvas>
    </div>
    <div class="col-md-6">
      <h5>Weekly Duration (mins)</h5>
      <canvas id="durationChart"></canvas>
    </div>
  </div>

  <%
    Object o;
    int running = 0, walking = 0, cycling = 0, gym = 0;
    o = request.getAttribute("runningCal");
    if (o instanceof Number) running = ((Number) o).intValue(); else if (o != null) { try { running = Integer.parseInt(o.toString()); } catch (Exception e) { } }
    o = request.getAttribute("walkingCal");
    if (o instanceof Number) walking = ((Number) o).intValue(); else if (o != null) { try { walking = Integer.parseInt(o.toString()); } catch (Exception e) { } }
    o = request.getAttribute("cyclingCal");
    if (o instanceof Number) cycling = ((Number) o).intValue(); else if (o != null) { try { cycling = Integer.parseInt(o.toString()); } catch (Exception e) { } }
    o = request.getAttribute("gymCal");
    if (o instanceof Number) gym = ((Number) o).intValue(); else if (o != null) { try { gym = Integer.parseInt(o.toString()); } catch (Exception e) { } }
    int[] weeklyDur = (int[]) request.getAttribute("weeklyDur");
    if (weeklyDur == null) weeklyDur = new int[]{0,0,0,0};
    String caloriesJson = "["+running+","+walking+","+cycling+","+gym+"]";
    String weeklyJson = "["+weeklyDur[0]+","+weeklyDur[1]+","+weeklyDur[2]+","+weeklyDur[3]+"]";
  %>

  <div id="chart-data" data-calories='<%= caloriesJson %>' data-weekly='<%= weeklyJson %>' style="display:none"></div>

  <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
  <script>
    const labels = ["Running","Walking","Cycling","Gym"];
    const dataDiv = document.getElementById('chart-data');
    const caloriesData = JSON.parse(dataDiv.getAttribute('data-calories'));
    const weekly = JSON.parse(dataDiv.getAttribute('data-weekly'));

    const ctx1 = document.getElementById('calorieChart').getContext('2d');
    new Chart(ctx1, {
      type: 'bar',
      data: {
        labels: labels,
        datasets: [{
          label: 'Calories',
          data: caloriesData
        }]
      }
    });

    const dur0 = weekly[0];
    const dur1 = weekly[1];
    const dur2 = weekly[2];
    const dur3 = weekly[3];

    const ctx2 = document.getElementById('durationChart').getContext('2d');
    new Chart(ctx2, {
      type: 'line',
      data: {
        labels: ["Week 1","Week 2","Week 3","Week 4"],
        datasets: [{ label: 'Duration (mins)', data: [dur0,dur1,dur2,dur3] }]
      }
    });
  </script>
</body>
</html>
