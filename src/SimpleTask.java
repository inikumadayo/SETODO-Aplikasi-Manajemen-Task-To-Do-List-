public class SimpleTask extends Task {

    private String priority;

    // Constructor Overloading
    public SimpleTask(String title, String desc, String priority) {
        super(title, desc);
        this.priority = priority;
    }

    public SimpleTask(String title) {
        this(title, "", "Normal");
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    @Override
    public String getSummaryInfo() {
        return "Priority: " + (priority == null ? "Normal" : priority);
    }
}