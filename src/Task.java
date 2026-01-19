import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public abstract class Task implements ITask, Comparable<Task> {

    protected String id;
    protected String title;
    protected String description;
    protected boolean isCompleted;
    protected LocalDateTime createdDate;
    protected Category category;

    protected static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public Task(String title, String description) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.isCompleted = false;
        this.createdDate = LocalDateTime.now();
    }

    public Task(String title) {
        this(title, "");
    }

    @Override
    public int compareTo(Task other) {
        if (this.isCompleted == other.isCompleted) {
            return other.createdDate.compareTo(this.createdDate);
        }
        return Boolean.compare(this.isCompleted, other.isCompleted);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Boolean isCompleted() {
        return isCompleted;
    }

    @Override
    public Category getCategory() {
        return category;
    }

    @Override
    public void markCompleted() {
        this.isCompleted = true;
    }

    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String desc) {
        this.description = desc;
    }

    public void setCategory(Category cat) {
        this.category = cat;
    }

    public abstract String getSummaryInfo();
}