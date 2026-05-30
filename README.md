# Student Study Planner

Student Study Planner is a JavaFX desktop application for managing simple study tasks. It allows students to create a profile, open a dashboard, add study tasks, mark tasks as completed, delete tasks, and store data locally between sessions.

## Current Stage

This project currently implements the basic version of a student study planner. The main focus of this version is student profile creation, dashboard display, task creation, task completion tracking, and local data persistence.

Deadline reminders and more advanced planning features are planned as future improvements.

## Features

- Create a simple student profile
- Open a dashboard for the selected student
- Add study tasks with title, description, subject, deadline, and priority
- View all study tasks in the dashboard
- Display deadline information for tasks
- Mark tasks as completed
- Delete tasks
- Delete a student profile
- Show a clear message when no tasks are available
- Store data locally so that profiles and tasks remain available after restarting the application

## Technologies Used

- Java
- JavaFX
- Gradle
- SQLite

## Requirements

Before running the project, make sure the following are installed:

- JDK 26
- IntelliJ IDEA or another Java IDE
- Git, if you want to clone or push the project using GitLab

The project includes a Gradle wrapper, so Gradle does not need to be installed separately.

This project is configured to use Java 26. Any computer that builds or runs the project from source should have JDK 26 installed and configured.

## Java Environment Setup

If the application is run from the terminal, the `JAVA_HOME` environment variable should point to the JDK 26 installation.

On Windows, the `Path` variable should also include:

    %JAVA_HOME%\bin

To check whether Java is configured correctly, run:

    java -version
    javac -version

Both commands should show Java 26.

## How to Run

Run the application from the project root folder using the Gradle wrapper.

On Windows:

    .\gradlew.bat run

On macOS or Linux:

    ./gradlew run

The project can also be run through IntelliJ IDEA:

    Gradle Tool Window → Tasks → application → run

## Project Structure

The main Java source files are located in:

    src/main/java/de/buw/se

The main resource files are located in:

    src/main/resources

## Main Files

### AppGUI.java

Starts the JavaFX application. It initializes the database and opens the first application screen.

### ProfileView.java

Handles the student profile screen. This is where the student can create or select a profile before opening the dashboard.

### DashboardView.java

Displays the main dashboard of the application. It shows the student's study tasks and allows the student to add, complete, and delete tasks.

### Student.java

Represents a student profile. It stores student-related information used by the application.

### Task.java

Represents a study task. It stores task details such as title, description, subject, deadline, priority, and completion status.

### Database.java

Creates the database connection and initializes the required database tables. This file is responsible for preparing local data storage.

### StudentRepository.java

Handles database operations related to students. It is used to save, load, and delete student profile data.

### TaskRepository.java

Handles database operations related to study tasks. It is used to save, load, update, and delete task data.

## Basic App Flow

1. Start the application.
2. Create or select a student profile.
3. Open the dashboard.
4. Add a study task.
5. View the task in the dashboard.
6. Mark the task as completed when finished.
7. Delete tasks if needed.
8. Delete the student profile if required.

## Data Storage

The application stores data locally using a database file. This allows student profiles and tasks to remain available after the application is closed and reopened.

The local database is initialized when the application starts.

## Current Limitations

- Real reminder notifications are not implemented yet.
- The app uses a simple profile system, not a full login system.
- Task editing is not implemented yet.
- The current version focuses on basic task management.
- Some internal student fields are still kept for possible future extension.

## Future Improvements

Possible future improvements include:

- Add real reminder notifications
- Add task editing
- Add filters for pending and completed tasks
- Improve deadline validation
- Improve the dashboard layout
- Add better error handling
- Improve testing
- Expand documentation
- Add a more advanced login or profile system

## Troubleshooting Overview

If the project does not run, first check that JDK 26 is installed and selected as the project SDK. Also make sure that IntelliJ IDEA uses JDK 26 as the Gradle JVM.

If the application runs in IntelliJ IDEA but not from the terminal, the terminal may be using a different Java version. In that case, check the `JAVA_HOME` and `Path` environment variables.

After changing Java or Gradle settings, reload the Gradle project and restart the terminal or IntelliJ IDEA if needed.

## Authors

This project was developed as part of a software engineering course project.

## License

This project is intended for educational use.