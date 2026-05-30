package de.buw.se;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class AlertTask {

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final TaskRepository taskRepository = new TaskRepository();
    private final int studentId;
    public AlertTask(int studentId) {
        this.studentId = studentId;
    }
    public void startMonitoring() {
      
        Runnable findTask = () -> {
            try {
                List<Task> priorityTasks = taskRepository.getTasksDueSoon(studentId);
                for (Task task : priorityTasks) {
                    showScreenAlert(task);
                   
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
       // checks the DB every 24 hours
        scheduler.scheduleAtFixedRate(findTask, 0, 24, TimeUnit.HOURS);
        
    }

    public void stopMonitoring() {
    scheduler.shutdownNow();
}

    private void showScreenAlert(Task task) {

        // Platform.runLater manda la instrucción al hilo principal de JavaFX

        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Reminder of the task");
            alert.setHeaderText("Your task is about to expire!");
            alert.setContentText("The task: \"" + task.getTitle() + "\" expires soon.");
            alert.show();
        });

    }

}

