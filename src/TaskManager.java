import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {

    private List<Task> tasks;
    private List<Category> categories;

    public TaskManager() {
        this.tasks = new ArrayList<>();
        this.categories = new ArrayList<>();
    }

    public void addTask(Task task) {
        if (task != null) {
            tasks.add(task);
            sortTasks();
        }
    }

    public void deleteTask(String taskId) {
        tasks.removeIf(t -> t.getId().equals(taskId));
    }

    public void updateTask(String id, String newTitle, String newDesc) {
        Task t = getTaskById(id);
        if (t != null) {
            if (newTitle != null && !newTitle.isEmpty())
                t.setTitle(newTitle);
            if (newDesc != null)
                t.setDescription(newDesc);
        }
    }

    public void updateTask(String id, String newTitle, String newDesc, String priority) {
        updateTask(id, newTitle, newDesc);
        Task t = getTaskById(id);
        if (t instanceof SimpleTask && priority != null) {
            ((SimpleTask) t).setPriority(priority);
        }
    }

    public void updateTask(String id, String newTitle, String newDesc, LocalDateTime deadline) {
        updateTask(id, newTitle, newDesc);
        Task t = getTaskById(id);
        if (t instanceof DeadlineTask && deadline != null) {
            ((DeadlineTask) t).setDeadline(deadline);
        }
    }

    public Task getTaskById(String id) {
        return tasks.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Task> getAllTasks() {
        sortTasks();
        return new ArrayList<>(tasks);
    }

    private void sortTasks() {
        Collections.sort(tasks);
    }

    public void addCategory(Category category) {
        if (category != null)
            categories.add(category);
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public void deleteCategory(String categoryId) {
        for (Task t : tasks) {
            if (t.getCategory() != null && t.getCategory().getId().equals(categoryId)) {
                t.setCategory(null);
            }
        }
        categories.removeIf(c -> c.getId().equals(categoryId));
    }
}