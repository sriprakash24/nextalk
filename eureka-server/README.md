# Eureka Server — NexTalk Service Registry

Module 1 of 8. This must be running before any other NexTalk service starts.

## Run locally (no Docker)
```
mvn spring-boot:run
```
Then open http://localhost:8761 — you should see the Eureka dashboard with an empty "Instances currently registered" table.

## Run with Docker
```
docker build -t nextalk-eureka .
docker run -p 8761:8761 nextalk-eureka
```

## What's inside
- `EurekaServerApplication.java` — `@EnableEurekaServer` turns this plain Spring Boot app into a service registry.
- `application.yml` — runs on port 8761, does not register itself (`register-with-eureka: false`), and disables self-preservation mode so dead services drop off the dashboard quickly during a demo instead of lingering for the default ~90 min.

## Next
Module 2 — API Gateway — will register itself here on startup.
