public interface ITask {
    String getId();

    String getTitle();

    String getDescription();

    Boolean isCompleted();

    void markCompleted();

    Category getCategory();

    String getSummaryInfo();
}