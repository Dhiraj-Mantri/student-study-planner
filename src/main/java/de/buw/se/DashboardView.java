package de.buw.se;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DashboardView {

    private final Student student;
    private final TaskRepository taskRepository = new TaskRepository();

    private VBox taskList;
    private Label missionCountLabel;

    // Filters for status, priority and subject
    private ComboBox<String> statusFilter;
    private ComboBox<String> priorityFilter;
    private TextField subjectFilter;

    public DashboardView(Student student) {
        this.student = student;
    }

    public void show(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("creative-dashboard-root");

        HBox header = createHeader(stage);
        VBox leftPanel = createStudentPanel(stage);
        VBox centerPanel = createMissionBoard();

        root.setTop(header);
        root.setLeft(leftPanel);
        root.setCenter(centerPanel);

        Scene scene = new Scene(root, 1150, 700);

        URL cssFile = getClass().getResource("/style.css");
        if (cssFile != null) {
            scene.getStylesheets().add(cssFile.toExternalForm());
        }

        stage.setTitle("Student Study Planner - Dashboard");
        stage.setScene(scene);
        stage.show();

        AlertTask alertTask = new AlertTask(student.getId());
        alertTask.startMonitoring();
        stage.setOnCloseRequest(e -> alertTask.stopMonitoring());

        refreshDashboard();
    }

    private HBox createHeader(Stage stage) {
        Label greeting = new Label("Hi, " + student.getFullName() + " 👋");
        greeting.getStyleClass().add("creative-dashboard-greeting");

        Label subtitle = new Label("Ready to stay focused and achieve more?");
        subtitle.getStyleClass().add("creative-dashboard-subtitle");

        VBox titleBox = new VBox(4, greeting, subtitle);

        Button addTaskButton = new Button("+ Add study task");
        addTaskButton.getStyleClass().add("creative-primary-button");
        addTaskButton.setOnAction(e -> showAddTaskDialog());

        Button profileButton = new Button("Switch Profile");
        profileButton.getStyleClass().add("creative-soft-button");
        profileButton.setOnAction(e -> new ProfileView().show(stage));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(18, titleBox, spacer, addTaskButton, profileButton);
        header.setPadding(new Insets(24, 30, 18, 30));
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("creative-dashboard-header");

        return header;
    }

    private VBox createStudentPanel(Stage stage) {
        Label avatar = new Label("🎓");
        avatar.getStyleClass().add("creative-avatar");

        Label name = new Label(student.getFullName());
        name.getStyleClass().add("creative-profile-name");
        name.setWrapText(true);

        Label role = new Label("Student Profile");
        role.getStyleClass().add("creative-profile-role");

        VBox profileTop = new VBox(8, avatar, name, role);
        profileTop.setAlignment(Pos.CENTER);

        Button deleteButton = new Button("Delete Profile");
        deleteButton.getStyleClass().add("creative-danger-button");

        deleteButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Profile");
            alert.setHeaderText("Delete " + student.getFullName() + "?");
            alert.setContentText("This will delete this profile and all related tasks.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    new StudentRepository().deleteStudent(student.getId());
                    new ProfileView().show(stage);
                }
            });
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox deleteButtonRow = new HBox(deleteButton);
        deleteButtonRow.setAlignment(Pos.CENTER);

        VBox panel = new VBox(
                18,
                profileTop,
                spacer,
                deleteButtonRow);

        panel.setPadding(new Insets(24));
        panel.setPrefWidth(290);
        panel.getStyleClass().add("creative-left-panel");

        return panel;
    }

    private VBox createMissionBoard() {
        Label boardTitle = new Label("My Study Tasks 📝");
        boardTitle.getStyleClass().add("creative-section-title");

        Label boardSubtitle = new Label("Add, complete, and delete your personal study tasks.");
        boardSubtitle.getStyleClass().add("creative-section-subtitle");
        boardSubtitle.setWrapText(true);

        missionCountLabel = new Label("0 tasks");
        missionCountLabel.getStyleClass().add("creative-mission-count");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox titleRow = new HBox(12, boardTitle, spacer, missionCountLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        taskList = new VBox(16);
        taskList.setPadding(new Insets(5));

        ScrollPane scrollPane = new ScrollPane(taskList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("creative-task-scroll");

        // Filters for status, priority and subject
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All", "Pending", "Completed");
        statusFilter.setValue("All");

        priorityFilter = new ComboBox<>();
        priorityFilter.getItems().addAll("All", "Low", "Medium", "High");
        priorityFilter.setValue("All");

        subjectFilter = new TextField();
        subjectFilter.setPromptText("Filter by subject");

        HBox filterRow = new HBox(12, statusFilter, priorityFilter, subjectFilter);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.getStyleClass().add("creative-filter-row");

        VBox center = new VBox(14, titleRow, filterRow, boardSubtitle, scrollPane);
        center.setPadding(new Insets(24, 28, 28, 28));
        center.getStyleClass().add("creative-center-panel");

        return center;
    }

    private void refreshDashboard() {
        List<Task> tasks = taskRepository.getTasksByStudent(student.getId());

        // Clear the current task list and apply filters
        taskList.getChildren().clear();
        String status = statusFilter.getValue();
        String priority = priorityFilter.getValue();
        String subjectText = subjectFilter.getText().trim().toLowerCase();

        // Remove tasks that don't match the filters
        tasks.removeIf(task -> (!"All".equals(status) && !task.getStatus().equalsIgnoreCase(status))
                || (!"All".equals(priority) && !task.getPriority().equalsIgnoreCase(priority))
                || (!subjectText.isBlank() && !task.getSubject().toLowerCase().contains(subjectText)));

        taskList.getChildren().clear();

        if (tasks.isEmpty()) {
            taskList.getChildren().add(createEmptyState());
        } else {
            for (Task task : tasks) {
                taskList.getChildren().add(createTaskCard(task));
            }
        }

        statusFilter.setOnAction(e -> refreshDashboard());
        priorityFilter.setOnAction(e -> refreshDashboard());
        subjectFilter.textProperty().addListener((obs, oldVal, newVal) -> refreshDashboard());

        missionCountLabel.setText(tasks.size() == 1 ? "1 task" : tasks.size() + " tasks");
    }

    private VBox createEmptyState() {
        Label icon = new Label("⏳");
        icon.getStyleClass().add("creative-empty-icon");

        Label title = new Label("No tasks yet");
        title.getStyleClass().add("creative-empty-title");

        Label text = new Label("Create your first study task to start planning your semester.");
        text.getStyleClass().add("creative-empty-text");
        text.setWrapText(true);

        Button addButton = new Button("+ Create First Task");
        addButton.getStyleClass().add("creative-primary-button");
        addButton.setOnAction(e -> showAddTaskDialog());

        VBox box = new VBox(16, icon, title, text, addButton);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(70));
        box.getStyleClass().add("creative-empty-state");

        return box;
    }

    private VBox createTaskCard(Task task) {
        Label subject = new Label("📘 " + task.getSubject());
        subject.getStyleClass().add("creative-subject-chip");

        Label priority = new Label(task.getPriority());
        priority.getStyleClass().add(getPriorityStyle(task.getPriority()));

        Label status = new Label(task.getStatus().equalsIgnoreCase("Completed") ? "Completed" : "Pending");
        status.getStyleClass().add(
                task.getStatus().equalsIgnoreCase("Completed")
                        ? "creative-status-completed"
                        : "creative-status-pending");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox chips = new HBox(8, subject, priority, spacer, status);
        chips.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(task.getTitle());
        title.getStyleClass().add("creative-task-title");
        title.setWrapText(true);

        Label description = new Label(
                task.getDescription() == null || task.getDescription().isBlank()
                        ? "No description added."
                        : task.getDescription());
        description.getStyleClass().add("creative-task-description");
        description.setWrapText(true);

        long daysLeft = getDaysLeft(task.getDeadline());

        Label deadline = new Label(createDeadlineText(task.getDeadline(), daysLeft));
        deadline.getStyleClass().add(daysLeft < 0 ? "creative-deadline-overdue" : "creative-deadline-normal");

        // Inside createTaskCard(Task task) method

        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("creative-edit-button");
        editButton.setOnAction(e -> showEditTaskDialog(task));

        Button completeButton = new Button("Complete");
        completeButton.getStyleClass().add("creative-success-button");
        completeButton.setDisable(task.getStatus().equalsIgnoreCase("Completed"));
        completeButton.setOnAction(e -> {
            taskRepository.markCompleted(task.getId(), student.getId());
            refreshDashboard();
        });

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("creative-small-danger-button");
        deleteButton.setOnAction(e -> showDeleteTaskConfirmation(task));

        HBox buttons = new HBox(8, editButton, completeButton, deleteButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(12, chips, title, description, deadline, buttons);
        card.setPadding(new Insets(18));
        card.getStyleClass().add("creative-task-card");
        if (daysLeft <= 1) {
            card.getStyleClass().add("creative-task-card-overdue");
        } else if (daysLeft > 1 && daysLeft <= 3) {
            card.getStyleClass().add("creative-task-card-soon");
        } else {
            card.getStyleClass().add("creative-task-card-normal");
        }

        return card;

    }

    private String createDeadlineText(String deadline, long daysLeft) {
        if (daysLeft < 0) {
            return "⚠ Overdue • " + deadline;
        } else if (daysLeft == 0) {
            return "🔥 Due today • " + deadline;
        } else if (daysLeft == 1) {
            return "⏰ Due tomorrow • " + deadline;
        } else {
            return "📅 Due in " + daysLeft + " days • " + deadline;
        }
    }

    private void showAddTaskDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Study Task");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("mission-dialog-pane");

        URL cssFile = getClass().getResource("/style.css");
        if (cssFile != null) {
            dialogPane.getStylesheets().add(cssFile.toExternalForm());
        }

        Label icon = new Label("⏰");
        icon.getStyleClass().add("mission-dialog-icon");

        Label heading = new Label("Create a Study Task");
        heading.getStyleClass().add("mission-dialog-heading");

        Label subtitle = new Label("Beat Procrastination");
        subtitle.getStyleClass().add("mission-dialog-subtitle");

        TextField titleField = new TextField();
        titleField.setPromptText("Task title");
        titleField.getStyleClass().add("mission-dialog-field");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Short description");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.getStyleClass().add("mission-dialog-area");

        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");
        subjectField.getStyleClass().add("mission-dialog-field");

        DatePicker deadlinePicker = new DatePicker(LocalDate.now().plusDays(1));
        deadlinePicker.getStyleClass().add("mission-dialog-field");

        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Low", "Medium", "High");
        priorityBox.setValue("Medium");
        priorityBox.getStyleClass().add("mission-dialog-field");

        VBox titleBox = createDialogInputBox("Task Title", titleField);
        VBox descriptionBox = createDialogInputBox("Description", descriptionArea);
        VBox subjectBox = createDialogInputBox("Subject", subjectField);
        VBox deadlineBox = createDialogInputBox("Deadline", deadlinePicker);
        VBox priorityBoxWrapper = createDialogInputBox("Priority", priorityBox);

        HBox datePriorityRow = new HBox(14, deadlineBox, priorityBoxWrapper);
        datePriorityRow.setAlignment(Pos.CENTER);

        VBox form = new VBox(
                16,
                icon,
                heading,
                subtitle,
                titleBox,
                descriptionBox,
                subjectBox,
                datePriorityRow);

        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(28));
        form.getStyleClass().add("mission-dialog-content");

        dialogPane.setContent(form);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Create Study Task");
        okButton.getStyleClass().add("mission-create-button");

        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setText("Cancel");
        cancelButton.getStyleClass().add("mission-cancel-button");

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String title = titleField.getText().trim();
                String description = descriptionArea.getText().trim();
                String subject = subjectField.getText().trim();

                if (title.isBlank()) {
                    showWarning("Task title is required.");
                    return;
                }

                if (subject.isBlank()) {
                    subject = "General";
                }

                Task newTask = new Task(
                        0,
                        student.getId(),
                        title,
                        description,
                        subject,
                        deadlinePicker.getValue().toString(),
                        priorityBox.getValue(),
                        "Pending",
                        false);

                if (taskRepository.taskExists(student.getId(), title, subject, deadlinePicker.getValue().toString())) {
                    showWarning("A task with the same title, subject, and deadline already exists.");
                    return;
                }
                taskRepository.addTask(newTask);
                refreshDashboard();
            }
        });
    }

    private void showEditTaskDialog(Task task) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Study Task");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("mission-dialog-pane");

        URL cssFile = getClass().getResource("/style.css");
        if (cssFile != null) {
            dialogPane.getStylesheets().add(cssFile.toExternalForm());
        }

        Label icon = new Label("✏️");
        icon.getStyleClass().add("mission-dialog-icon");

        Label heading = new Label("Edit Study Task");
        heading.getStyleClass().add("mission-dialog-heading");

        TextField titleField = new TextField(task.getTitle());
        titleField.getStyleClass().add("mission-dialog-field");

        TextArea descriptionArea = new TextArea(task.getDescription());
        descriptionArea.setPrefRowCount(4);
        descriptionArea.getStyleClass().add("mission-dialog-area");

        TextField subjectField = new TextField(task.getSubject());
        subjectField.getStyleClass().add("mission-dialog-field");

        DatePicker deadlinePicker = new DatePicker(LocalDate.parse(task.getDeadline()));
        deadlinePicker.getStyleClass().add("mission-dialog-field");

        ComboBox<String> priorityBox = new ComboBox<>();
        priorityBox.getItems().addAll("Low", "Medium", "High");
        priorityBox.setValue(task.getPriority());
        priorityBox.getStyleClass().add("mission-dialog-field");

        VBox titleBox = createDialogInputBox("Task Title", titleField);
        VBox descriptionBox = createDialogInputBox("Description", descriptionArea);
        VBox subjectBox = createDialogInputBox("Subject", subjectField);
        VBox deadlineBox = createDialogInputBox("Deadline", deadlinePicker);
        VBox priorityBoxWrapper = createDialogInputBox("Priority", priorityBox);

        HBox datePriorityRow = new HBox(14, deadlineBox, priorityBoxWrapper);
        datePriorityRow.setAlignment(Pos.CENTER);

        VBox form = new VBox(
                16,
                icon,
                heading,
                titleBox,
                descriptionBox,
                subjectBox,
                datePriorityRow);

        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(28));
        form.getStyleClass().add("mission-dialog-content");

        dialogPane.setContent(form);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Save Changes");
        okButton.getStyleClass().add("mission-create-button");

        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setText("Cancel");
        cancelButton.getStyleClass().add("mission-cancel-button");

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String title = titleField.getText().trim();
                String description = descriptionArea.getText().trim();
                String subject = subjectField.getText().trim();

                if (title.isBlank()) {
                    showWarning("Task title is required.");
                    return;
                }

                if (subject.isBlank())
                    subject = "General";

                // Update the task object
                task.setTitle(title); // You need to add setters in Task.java
                task.setDescription(description);
                task.setSubject(subject);
                task.setDeadline(deadlinePicker.getValue().toString());
                task.setPriority(priorityBox.getValue());

                taskRepository.updateTask(task);
                refreshDashboard();
            }
        });
    }

    private VBox createDialogInputBox(String labelText, Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("mission-dialog-label");

        VBox box = new VBox(7, label, input);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxWidth(420);

        return box;
    }

    private long getDaysLeft(String deadline) {
        try {
            LocalDate date = LocalDate.parse(deadline);
            return ChronoUnit.DAYS.between(LocalDate.now(), date);
        } catch (Exception e) {
            return 999;
        }
    }

    private String getPriorityStyle(String priority) {
        if (priority.equalsIgnoreCase("High")) {
            return "creative-priority-high";
        } else if (priority.equalsIgnoreCase("Medium")) {
            return "creative-priority-medium";
        } else {
            return "creative-priority-low";
        }
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Required");
        alert.setContentText(message);
        alert.showAndWait();
    }
    private void showDeleteTaskConfirmation(Task task) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Task");
        alert.setHeaderText("Delete this task?");
        alert.setContentText("Task: " + task.getTitle());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                taskRepository.deleteTask(task.getId(), student.getId());
                refreshDashboard();
            }
        });
    }
}
