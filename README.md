# College Bus Pass Management System

Java console application based on the supplied project specification.

## Requirements
- JDK 21 (switch-arrow syntax is used)
- Terminal or Java IDE

## Run
From the project folder:
```bash
javac -d out src/*.java
java -cp out Main
```
The application creates `data/students.txt` and `data/passes.txt` on first run.
Monthly reports are saved to `data/report.txt`.

## Menus
Main: register student, admin menu, student menu, exit.
Admin: view students, view pass requests, approve pending pass, monthly report.
Student: request pass, view own history, cancel own pending/approved pass.

## Rules
- Built-in admin ID is 0; this classroom version uses role selection without passwords.
- Student IDs and pass IDs are generated from the largest saved ID + 1.
- One PENDING or APPROVED pass per student, year and month.
- A cancelled pass remains in history; a replacement gets a new ID.
- Reports count statuses, approved routes and distinct approved students.

## Data formats
- students.txt: `id|name|department`
- passes.txt: `id|studentId|year|month|route|status`

## OOP and collections
`User` is abstract; `Admin` and `Student` inherit it and override `showProfile()`.
Private fields demonstrate encapsulation. `BusPassService` composes student/pass lists.
Arrays store month and route options; `ArrayList` stores records; `HashSet` counts distinct approved student IDs.

## Suggested test
1. Register two students.
2. Request and approve a pass for each.
3. Try a duplicate request for the same student-month; it should be rejected.
4. Request a pass for the next month.
5. Cancel one pass and confirm the cancelled row remains in history.
6. Save a monthly report, exit, restart and confirm records remain.
