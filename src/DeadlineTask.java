import java.time.LocalDateTime;

public class DeadlineTask extends Task {

    private LocalDateTime deadline;

    // Constructor Utama
    public DeadlineTask(String title, String desc, LocalDateTime deadline) {
        super(title, desc);
        setDeadline(deadline);
    }

    // Constructor Helper
    public DeadlineTask(String title, LocalDateTime deadline) {
        this(title, "", deadline);
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDateTime deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Date cannot be empty!");
        }

        if (deadline.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new IllegalArgumentException("Deadline cannot be in the past!");
        }
        this.deadline = deadline;
    }

    @Override
    public String getSummaryInfo() {
        return "Due: " + deadline.format(DATE_FMT);
    }
}