package de.buw.se;

public class Task {
    private int id;
    private int studentId;
    private String title;
    private String description;
    private String subject;
    private String deadline;
    private String priority;
    private String status;
    private boolean defaultTask;

    public Task(int id, int studentId, String title, String description, String subject,
                String deadline, String priority, String status, boolean defaultTask) {
        this.id = id;
        this.studentId = studentId;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.deadline = deadline;
        this.priority = priority;
        this.status = status;
        this.defaultTask = defaultTask;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getSubject() { return subject; }
    public String getDeadline() { return deadline; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public boolean isDefaultTask() { return defaultTask; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setPriority(String priority) { this.priority = priority; }
 }