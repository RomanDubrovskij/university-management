# University Management System (CMS)

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.9-green?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Hibernate](https://img.shields.io/badge/-Hibernate-59666C?logo=Hibernate&logoColor=FFF)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-CC0000?logo=flyway&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?logo=thymeleaf&logoColor=white)

A web application for university management with CRUD operations for: students, teachers, schedules, courses, disciplines, groups, majors with role-based access control

## Tech Stack

* **Core:** Java 17, Spring Boot 3 (Web, Data JPA, Security)
* **Database:** PostgreSQL, Hibernate, Flyway
* **View:** Thymeleaf, Air Datepicker (JS)
* **Testing:** JUnit, Mockito, Testcontainers

---

## Getting Started

### Configuration ### 
These settings can be configured in the `application.properties` file:

| Variable                     | Description | Default Value   |
|:-----------------------------|:------------|:----------------|
| `your_db_name`               | DB name     | `your_db_name`  |
| `spring.datasource.username` | DB username | `postgres`      |
| `spring.datasource.password` | DB password | `YOUR_PASSWORD` |