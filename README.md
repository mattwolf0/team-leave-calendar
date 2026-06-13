# Team Leave Calendar

This is my solution for the Team Leave Calendar hiring task.

I used Spring Boot MVC and Thymeleaf. I chose this because the app is small, and I did not want to add a separate frontend project for it.

## Features

- fixed team members: Alice, Bob, Charlie, Diana
- create and list leave requests
- status can be `PENDING`, `APPROVED` or `REJECTED`
- overlapping leave is blocked for the same team member
- simple weekly on-call rotation
- on-call conflicts are highlighted when the person has approved leave
- leave requests can be filtered by team member and status
- when there is an on-call conflict, the app shows a possible replacement

The team member names are in `application.properties`. They are added to the H2 database when the app starts.

## Tech stack

- Java 21
- Spring Boot MVC
- Thymeleaf
- Spring Data JPA
- H2
- Maven
- Bean Validation
- Bootstrap / Bootswatch from CDN

## How to run

Java 21 is required.

The project has a Maven wrapper, so Maven does not have to be installed separately. The first run needs internet access unless Maven and the project dependencies are already cached on the machine.

After downloading the ZIP, unzip it and open a terminal in the project folder.

For example:

```text
team-leave-calendar/
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

Then open:

```text
http://localhost:8080
```

The app uses an in-memory H2 database. Data is cleared when the app is restarted.

## Tests

On Windows:

```powershell
.\mvnw.cmd test
```

On Linux or macOS:

```bash
./mvnw test
```

I added tests for the parts where mistakes are easy to make: date ranges, overlap checks, filters and on-call conflicts.

## Assumptions

- Team members are fixed and seeded when the app starts.
- Leave is handled as full-day `LocalDate` ranges.
- Past dates are allowed. This also makes testing easier.
- One-day leave is valid.
- Only `APPROVED` leave creates an on-call conflict.
- Replacement suggestions also only use `APPROVED` leave.
- On-call weeks run from Monday to Sunday.
- The rotation starts on `2026-01-05` and repeats Alice, Bob, Charlie, Diana.
- There is no login or user registration, because the task did not require it.

One simple rule I kept: overlapping leave is blocked for the same person for every status. So a rejected request still blocks the same date range. In a real app I would probably handle this differently, but here I wanted to keep the rule easy to understand.

The replacement is only shown as a suggestion. The app does not change the on-call schedule automatically.

## Not included

I did not add every optional idea from the task, because I wanted to stay close to the time limit.

- calendar month view
- comments on leave requests
- Docker setup
- REST API documentation
- a separate approval workflow
- automatic on-call reassignment

## Optional improvements added

I added leave filtering, a display-only replacement suggestion and a few automated tests.
