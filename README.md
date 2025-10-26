# SmartFitnessTracker

Java EE web application (Servlets + JSP) with WEKA ML integration.

## Quick setup

1. Import project as Maven project in your IDE (IntelliJ/Eclipse).
2. Create MySQL database `fitness_db` and run the following SQL to create tables:

```sql
CREATE DATABASE fitness_db;
USE fitness_db;

CREATE TABLE users(
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(100)
);

CREATE TABLE workouts(
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    type VARCHAR(30),
    duration INT,
    distance DOUBLE,
    calories INT,
    notes VARCHAR(255),
    date DATE,
    FOREIGN KEY(user_id) REFERENCES users(id)
);
```

3. Update DB credentials in `utils/DBUtils.java` if needed.
4. Build with Maven: `mvn clean package`
5. Deploy the generated `SmartFitnessTracker.war` to Tomcat (or run via your IDE).

## Notes
- MySQL credentials placed in DBUtils: root / somrup7
- dataset.arff is included in `WEB-INF/`
- Weka library is added as Maven dependency (weka-stable 3.8.6).
