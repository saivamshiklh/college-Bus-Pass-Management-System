# College Bus Pass Management System

A console-based standalone Java application developed to manage college bus passes. This project demonstrates the practical implementation of Core Java concepts and Object-Oriented Programming principles.

## Project Overview

The College Bus Pass Management System lets students request monthly bus passes and lets an admin review and approve them through a menu-driven console interface. Records are saved to text files.

## Technologies Used

- **Programming Language:** Java
- **Java Version:** Java 21
- **Application Type:** Console-Based Standalone Application
- **IDE:** Any Java IDE
- **Build Tool:** Not Applicable
- **Data Storage:** Text files

## Concepts Covered

- Object-Oriented Programming
- Abstraction (abstract `User` class)
- Inheritance (`Admin` and `Student` extend `User`)
- Method Overriding (`showProfile()`)
- Encapsulation (private fields)
- Composition (`BusPassService` holds student and pass lists)
- Arrays (month and route options)
- Collections Framework (`ArrayList`, `HashSet`)
- Switch-Arrow Syntax
- File Handling

## Features

1. Register a student.
2. Request a bus pass.
3. View own pass history.
4. Cancel own pending or approved pass.
5. View all students (admin).
6. View pass requests (admin).
7. Approve a pending pass (admin).
8. Generate and save a monthly report (admin).

## Menu Structure

| Menu | Options |
|---|---|
| Main | Register student, Admin menu, Student menu, Exit |
| Admin | View students, View pass requests, Approve pending pass, Monthly report |
| Student | Request pass, View own history, Cancel own pass |

## Business Rules

- The built-in admin ID is `0`. This classroom version uses role selection without passwords.
- Student IDs and pass IDs are the largest saved ID + 1.
- A student can have only one `PENDING` or `APPROVED` pass per month of a year.
- A cancelled pass stays in history, and a replacement gets a new ID.
- Reports count statuses, approved routes and distinct approved students.

## Project Structure

```text
CollegeBusPassManagementSystem/
│
├── src/
│   ├── Main.java
│   ├── User.java
│   ├── Admin.java
│   ├── Student.java
│   └── BusPassService.java
│
├── data/                  (created on first run)
│   ├── students.txt
│   ├── passes.txt
│   └── report.txt         (created when a report is saved)
│
├── README.md
└── .gitignore
```

## Data Formats

| File | Format |
|---|---|
| `students.txt` | `id\|name\|department` |
| `passes.txt` | `id\|studentId\|year\|month\|route\|status` |

## Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 21
- Any Java IDE or a terminal and text editor
- Git (optional, for version control)

## How to Run the Project

### Step 1: Clone the Repository

```bash
git clone https://github.com/your-username/CollegeBusPassManagementSystem.git
```

### Step 2: Navigate to the Project Directory

```bash
cd CollegeBusPassManagementSystem
```

### Step 3: Compile the Java Files

```bash
javac -d out src/*.java
```

### Step 4: Execute the Application

```bash
java -cp out Main
```

## Sample Application Output

The following is illustrative. Actual prompts may differ.

```text
=================================
   COLLEGE BUS PASS SYSTEM
=================================

1. Register Student
2. Admin Menu
3. Student Menu
4. Exit

Enter your choice: 1

Enter Student Name: Rahul
Enter Department: CSE

Student registered successfully! Student ID: 1
```

## Suggested Test

1. Register two students.
2. Request and approve a pass for each.
3. Try a duplicate request for the same student and month. It should be rejected.
4. Request a pass for the next month.
5. Cancel one pass and confirm it remains in history.
6. Save a monthly report, exit, restart and confirm the records remain.

## Learning Outcomes

After studying and implementing this project, learners will be able to:

- Understand how to develop standalone Java applications.
- Apply Object-Oriented Programming concepts.
- Implement menu-driven applications.
- Use arrays and collections to manage records.
- Save and reload data using files.

## Future Enhancements

- Add password-based authentication.
- Integrate MySQL using JDBC.
- Add sorting and filtering functionality.
- Introduce a graphical user interface using Java Swing.

## Author

**Your Name**

- GitHub: https://github.com/your-username

## License

This project is available for educational and learning purposes.
