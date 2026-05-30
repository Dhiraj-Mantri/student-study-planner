package de.buw.se;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javafx.scene.text.TextAlignment;

public class ProfileView {

    private final StudentRepository studentRepository = new StudentRepository();

    private static final Path ACTIVE_PROFILE_FILE =
            Path.of(System.getProperty("user.home"), ".study-planner-active-profile.txt");

    private String fullName = "";

    private Label messageLabel;

    public void show(Stage stage) {
    Optional<Student> activeStudent = getActiveStudent();

    if (activeStudent.isPresent()) {
        showWelcomeBackPage(stage, activeStudent.get());
    } else if (!studentRepository.getAllStudents().isEmpty()) {
        showProfileListPage(stage);
    } else {
        showStartPage(stage);
    }
    }

public void showProfileList(Stage stage) {
    showProfileListPage(stage);
}

    private void showStartPage(Stage stage) {
        Label smallTitle = new Label("STUDENT STUDY PLANNER");
        smallTitle.getStyleClass().add("setup-small-title");

        Label title = new Label("Welcome to your Study Planner");
        title.getStyleClass().add("setup-main-title");
        title.setWrapText(true);

        Label subtitle = new Label("Let’s create a study space that feels personal, simple, and made just for you.");
        subtitle.getStyleClass().add("setup-subtitle");
        subtitle.setWrapText(true);

        Label decoration = new Label("🧑‍🏫");
        decoration.getStyleClass().add("setup-decoration");

        Button startButton = new Button("Start My Setup");
        startButton.getStyleClass().add("setup-primary-button");

        VBox card = new VBox(18, smallTitle, decoration, title, subtitle, startButton);
        card.getStyleClass().add("setup-welcome-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(48));

        card.setMinWidth(500);
        card.setPrefWidth(500);
        card.setMaxWidth(500);

        card.setMinHeight(520);
        card.setPrefHeight(520);
        card.setMaxHeight(520);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("setup-root");

        startButton.setOnAction(e -> showQuestionPage(stage));

        Scene scene = new Scene(root, 950, 650);
        addCss(scene);

        stage.setTitle("Welcome - Study Planner");
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }

    private void showQuestionPage(Stage stage) {
        Label progressLabel = new Label("Step 1 of 1");
        progressLabel.getStyleClass().add("setup-progress");

        Label iconLabel = new Label("👋");
        iconLabel.getStyleClass().add("setup-question-icon");

        Label questionLabel = new Label("Hey, how do I call you?");
        questionLabel.getStyleClass().add("setup-question-title");
        questionLabel.setWrapText(true);

        Label hintLabel = new Label("Your planner will use this name to welcome you.");
        hintLabel.getStyleClass().add("setup-question-hint");
        hintLabel.setMaxWidth(440);
        hintLabel.setAlignment(Pos.CENTER);
        hintLabel.setTextAlignment(TextAlignment.CENTER);
        hintLabel.setWrapText(true);

        TextField inputField = new TextField();
        inputField.setPromptText("Enter your name");
        inputField.setText(fullName);
        inputField.getStyleClass().add("setup-input");
        inputField.setMaxWidth(360);

        Button backButton = new Button("Back to Welcome");
        backButton.getStyleClass().add("setup-secondary-button");

        Button nextButton = new Button("Next");
        nextButton.getStyleClass().add("setup-primary-button");

        HBox buttonRow = new HBox(14, backButton, nextButton);
        buttonRow.setAlignment(Pos.CENTER);

        messageLabel = new Label();
        messageLabel.getStyleClass().add("setup-message");

        VBox card = new VBox(
                18,
                progressLabel,
                iconLabel,
                questionLabel,
                hintLabel,
                inputField,
                buttonRow,
                messageLabel
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(42, 42, 42, 42));
        card.getStyleClass().add("setup-question-card");
        card.setMaxWidth(500);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("setup-root");

        backButton.setOnAction(e -> showStartPage(stage));

        nextButton.setOnAction(e -> {
            String value = inputField.getText().trim();

            if (value.isBlank()) {
                showMessage("Please enter your name.");
                return;
            }

            fullName = value;
            createProfileAndOpenDashboard(stage);
        });

        Scene scene = new Scene(root, 950, 650);
        addCss(scene);

        stage.setTitle("Create Profile - Study Planner");
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();

        inputField.requestFocus();
    }

    private void createProfileAndOpenDashboard(Stage stage) {
        if (fullName.isBlank()) {
            showMessage("Please enter your name.");
            return;
        }

        Student newStudent = new Student(0, fullName);
        int studentId = studentRepository.createStudent(newStudent);

        if (studentId == -1) {
            showMessage("Could not create your profile. Please try again.");
            return;
        }

        saveActiveProfileId(studentId);

        Student savedStudent = new Student(studentId, fullName);

        DashboardView dashboardView = new DashboardView(savedStudent);
        dashboardView.show(stage);
    }

    private void showWelcomeBackPage(Stage stage, Student student) {
        Label smallTitle = new Label("WELCOME BACK!");
        smallTitle.getStyleClass().add("setup-small-title");

        Label iconLabel = new Label("🧑‍🎓");
        iconLabel.getStyleClass().add("setup-question-icon");

        Label title = new Label("Hi, " + student.getFullName());
        title.getStyleClass().add("setup-main-title");
        title.setWrapText(true);

        Label subtitle = new Label("  Let's keep the momentum going");
        subtitle.setAlignment(Pos.CENTER);
        subtitle.setMaxWidth(Double.MAX_VALUE);
        subtitle.getStyleClass().add("setup-subtitle");
        subtitle.setWrapText(true);

        Button openButton = new Button("Open My Dashboard");
        openButton.getStyleClass().add("setup-primary-button");

        Button resetButton = new Button("Switch Profile");
        resetButton.getStyleClass().add("setup-secondary-button");

        messageLabel = new Label();
        messageLabel.getStyleClass().add("setup-message");

        VBox card = new VBox(
                20,
                smallTitle,
                iconLabel,
                title,
                subtitle,
                openButton,
                resetButton,
                messageLabel
        );

        card.getStyleClass().add("setup-welcome-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(48, 48, 48, 48));
        card.setMaxWidth(500);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("setup-root");

        openButton.setOnAction(e -> {
            DashboardView dashboardView = new DashboardView(student);
            dashboardView.show(stage);
        });

        resetButton.setOnAction(e -> showProfileListPage(stage));

        Scene scene = new Scene(root, 950, 650);
        addCss(scene);

        stage.setTitle("Welcome Back - Study Planner");
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }

    private Optional<Student> getActiveStudent() {
        try {
            if (!Files.exists(ACTIVE_PROFILE_FILE)) {
                return Optional.empty();
            }

            String idText = Files.readString(ACTIVE_PROFILE_FILE).trim();
            int activeId = Integer.parseInt(idText);

            List<Student> students = studentRepository.getAllStudents();

            return students.stream()
                    .filter(student -> student.getId() == activeId)
                    .findFirst();

        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private void saveActiveProfileId(int studentId) {
        try {
            Files.writeString(ACTIVE_PROFILE_FILE, String.valueOf(studentId));
        } catch (Exception e) {
            showMessage("Profile created, but the app could not remember it.");
        }
    }

    private void deleteAllExistingProfiles() {
        List<Student> students = studentRepository.getAllStudents();

        for (Student student : students) {
            studentRepository.deleteStudent(student.getId());
        }

        try {
            Files.deleteIfExists(ACTIVE_PROFILE_FILE);
        } catch (Exception ignored) {
        }
    }

    private void clearProfileData() {
        fullName = "";
    }

    private void showReplaceProfileDialog(Stage stage) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create New Profile");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStyleClass().add("replace-dialog-pane");

        URL cssFile = getClass().getResource("/style.css");
        if (cssFile != null) {
            dialogPane.getStylesheets().add(cssFile.toExternalForm());
        }

        Label title = new Label("Replace your profile?");
        title.getStyleClass().add("replace-dialog-title");

        Label message = new Label("Your current profile will be deleted. You can then create a new study profile.");
        message.getStyleClass().add("replace-dialog-message");
        message.setWrapText(true);
        message.setMaxWidth(360);

        VBox content = new VBox(22, title, message);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(34, 38, 20, 38));

        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setText("Yes, Create New");
        okButton.getStyleClass().add("replace-confirm-button");

        Button cancelButton = (Button) dialogPane.lookupButton(ButtonType.CANCEL);
        cancelButton.setText("Keep Profile");
        cancelButton.getStyleClass().add("replace-cancel-button");

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteAllExistingProfiles();
                clearProfileData();
                showStartPage(stage);
            }
        });
    }

    private void addCss(Scene scene) {
        URL cssFile = getClass().getResource("/style.css");
        if (cssFile != null) {
            scene.getStylesheets().add(cssFile.toExternalForm());
        }
    }

    private void showMessage(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    private void showProfileListPage(Stage stage) {
        List<Student> students = studentRepository.getAllStudents();
        VBox layout = new VBox(12);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        Label title = new Label("Select a Profile");
        title.getStyleClass().add("setup-main-title");
        layout.getChildren().add(title);
        for (Student s : students) {
            Button btn = new Button("🎓 " + s.getFullName());
            btn.getStyleClass().add("setup-primary-button");
            btn.setMaxWidth(320);
            btn.setOnAction(e -> {
                saveActiveProfileId(s.getId());
                new DashboardView(s).show(stage);
            });
            layout.getChildren().add(btn);
        }
        Button createNew = new Button("+ Create New Profile");
        createNew.getStyleClass().add("setup-secondary-button");
        createNew.setMaxWidth(320);
        createNew.setOnAction(e -> showStartPage(stage));
        layout.getChildren().add(createNew);
        StackPane root = new StackPane(layout);
        root.getStyleClass().add("setup-root");
        Scene scene = new Scene(root, 950, 650);
        addCss(scene);
        stage.setTitle("Select Profile - Study Planner");
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }
}
