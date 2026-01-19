import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Category {

    private String id;
    private String color;
    private String nama;
    private List<Task> tasks;

    public Category(String name) {
        this(name, "#000000");
    }

    public Category(String name, String color) {
        this.id = UUID.randomUUID().toString();
        this.nama = name;
        this.color = color;
        this.tasks = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return nama;
    }

    public String getColor() {
        return color;
    }

    public void setName(String name) {
        this.nama = name;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void addTask(Task task) {
        if (task != null && !tasks.contains(task)) {
            tasks.add(task);
            task.setCategory(this);
        }
    }

    public void removeTask(String taskId) {
        tasks.removeIf(task -> task.getId().equals(taskId));
    }

    public void clearAllTasks() {
        for (Task task : tasks) {
            task.setCategory(null);
        }
        tasks.clear();
    }

    public List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasks(boolean completed) {
        return tasks.stream()
                .filter(task -> task.isCompleted() == completed)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return nama;
    }
}