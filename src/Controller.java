import javafx.application.Platform; // [PENTING] Import baru untuk fix masalah klik
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Callback;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Controller {

    @FXML
    private TextField searchBox;
    @FXML
    private Button addButton;
    @FXML
    private ComboBox<String> filterCombo;
    @FXML
    private ComboBox<Category> categoryFilterCombo;
    @FXML
    private Button manageCategoryButton;
    @FXML
    private ListView<Task> deadlineListView;
    @FXML
    private ListView<Task> simpleListView;

    private TaskManager taskManager;
    private ObservableList<Task> deadlineListObs = FXCollections.observableArrayList();
    private ObservableList<Task> simpleListObs = FXCollections.observableArrayList();
    private Category allCategoriesOption;

    @FXML
    public void initialize() {
        taskManager = new TaskManager();

        filterCombo.setItems(FXCollections.observableArrayList("All", "Completed", "Incomplete"));
        filterCombo.setValue("All");

        allCategoriesOption = new Category("All Categories");
        updateCategoryFilterList();

        // --- CELL FACTORY ---
        Callback<ListView<Task>, ListCell<Task>> cellFactory = param -> new ListCell<Task>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-border-width: 0;");
                } else {
                    HBox container = new HBox(12);
                    container.setAlignment(Pos.CENTER_LEFT);
                    container.getStyleClass().add("task-card-container");

                    boolean isDeadline = item instanceof DeadlineTask;
                    String titleColor, subTextColor, checkBorderColor;

                    if (isDeadline) {
                        container.getStyleClass().add("task-deadline");
                        titleColor = "#2F3C4F";
                        subTextColor = "#2F3C4F";
                        checkBorderColor = "#DE703C";
                    } else {
                        container.getStyleClass().add("task-simple");
                        titleColor = "#FFFFFF";
                        subTextColor = "#E0E0E0";
                        checkBorderColor = "#2F3C4F";
                    }

                    // Checkbox Icon
                    Label statusIcon = new Label(item.isCompleted() ? "✔" : "");
                    statusIcon.setMinWidth(26);
                    statusIcon.setMinHeight(26);
                    statusIcon.setAlignment(Pos.CENTER);

                    String statusStyle = item.isCompleted()
                            ? "-fx-background-color: #76B041; -fx-text-fill: white;"
                            : "-fx-background-color: transparent; -fx-border-color: " + checkBorderColor
                                    + "; -fx-border-width: 2;";
                    statusIcon.setStyle(statusStyle + "-fx-background-radius: 50; -fx-border-radius: 50;");
                    statusIcon.setCursor(javafx.scene.Cursor.HAND);
                    statusIcon.setOnMouseClicked(event -> {
                        item.setCompleted(!item.isCompleted());
                        refreshLists();
                        event.consume();
                    });

                    // Texts
                    VBox textContainer = new VBox(4);
                    textContainer.setAlignment(Pos.CENTER_LEFT);

                    Label titleLabel = new Label(item.getTitle());
                    String titleFontStyle = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + titleColor
                            + ";";
                    titleLabel
                            .setStyle(item.isCompleted() ? titleFontStyle + "-fx-strikethrough: true; -fx-opacity: 0.6;"
                                    : titleFontStyle);

                    HBox infoRow = new HBox(8);
                    infoRow.setAlignment(Pos.CENTER_LEFT);

                    if (item.getCategory() != null) {
                        Label catBadge = new Label(item.getCategory().getName());
                        catBadge.setStyle("-fx-background-color: " + item.getCategory().getColor()
                                + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 2 8; -fx-background-radius: 8; -fx-font-size: 10px; -fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.2), 2, 0, 0, 1);");
                        infoRow.getChildren().add(catBadge);
                    }

                    Label subLabel = new Label(item.getSummaryInfo());
                    subLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + subTextColor + ";");
                    infoRow.getChildren().add(subLabel);

                    textContainer.getChildren().addAll(titleLabel, infoRow);
                    container.getChildren().addAll(statusIcon, textContainer);

                    setGraphic(container);
                    setText(null);
                    setStyle("-fx-background-color: transparent; -fx-padding: 3 0; -fx-border-width: 0;");
                }
            }
        };

        deadlineListView.setCellFactory(cellFactory);
        simpleListView.setCellFactory(cellFactory);

        deadlineListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2)
                showTaskDetail(deadlineListView.getSelectionModel().getSelectedItem());
        });
        simpleListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2)
                showTaskDetail(simpleListView.getSelectionModel().getSelectedItem());
        });

        searchBox.textProperty().addListener((obs, oldVal, newVal) -> refreshLists());
        loadDummyData();
        refreshLists();
    }

    private void updateCategoryFilterList() {
        Category selectedBefore = categoryFilterCombo.getValue();
        ObservableList<Category> cats = FXCollections.observableArrayList();
        cats.add(allCategoriesOption);
        cats.addAll(taskManager.getCategories());
        categoryFilterCombo.setItems(cats);
        categoryFilterCombo.setValue(selectedBefore != null ? selectedBefore : allCategoriesOption);
    }

    private void styleDialog(Dialog<?> dialog) {
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("setodo.css").toExternalForm());
    }

    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X", (int) (color.getRed() * 255), (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    private int getPriorityValue(String p) {
        if (p == null)
            return 4;
        if ("High".equalsIgnoreCase(p))
            return 1;
        if ("Normal".equalsIgnoreCase(p))
            return 2;
        if ("Low".equalsIgnoreCase(p))
            return 3;
        return 4;
    }

    @FXML
    private void handleFilter() {
        refreshLists();
    }

    private void refreshLists() {
        String keyword = searchBox.getText().toLowerCase();
        String statusFilter = filterCombo.getValue() == null ? "All" : filterCombo.getValue();
        Category catFilter = categoryFilterCombo.getValue();
        boolean isAllCats = (catFilter == null || catFilter == allCategoriesOption);

        List<Task> allTasks = taskManager.getAllTasks();
        List<Task> filtered = allTasks.stream()
                .filter(t -> keyword.isEmpty() || t.getTitle().toLowerCase().contains(keyword))
                .filter(t -> {
                    if ("Completed".equals(statusFilter))
                        return t.isCompleted();
                    if ("Incomplete".equals(statusFilter))
                        return !t.isCompleted();
                    return true;
                })
                .filter(t -> isAllCats
                        || (t.getCategory() != null && t.getCategory().getId().equals(catFilter.getId())))
                .collect(Collectors.toList());

        List<Task> deadlineTasks = filtered.stream()
                .filter(t -> t instanceof DeadlineTask)
                .map(t -> (DeadlineTask) t)
                .sorted(Comparator.comparing(DeadlineTask::getDeadline))
                .collect(Collectors.toList());

        List<Task> simpleTasks = filtered.stream()
                .filter(t -> t instanceof SimpleTask)
                .map(t -> (SimpleTask) t)
                .sorted(Comparator.comparingInt(t -> getPriorityValue(t.getPriority())))
                .collect(Collectors.toList());

        deadlineListObs.setAll(deadlineTasks);
        simpleListObs.setAll(simpleTasks);

        deadlineListView.setItems(deadlineListObs);
        simpleListView.setItems(simpleListObs);
    }

    // --- MANAGE CATEGORY ---
    @FXML
    private void handleManageCategory() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Manage Categories");
        dialog.setHeaderText("Add, Remove, or Color your Categories");
        styleDialog(dialog);

        ButtonType closeBtn = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeBtn);

        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setPrefWidth(350);

        ListView<Category> catListView = new ListView<>();
        catListView.setPrefHeight(200);
        catListView.setItems(FXCollections.observableArrayList(taskManager.getCategories()));
        catListView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: #2F3242;");

        catListView.setCellFactory(param -> new ListCell<Category>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    Circle colorDot = new Circle(8);
                    colorDot.setStyle("-fx-fill: " + item.getColor() + "; -fx-stroke: gray; -fx-stroke-width: 1;");
                    Label nameLbl = new Label(item.getName());
                    nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #F4F6F8;");

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    Button delBtn = new Button("X");
                    delBtn.getStyleClass().add("small-delete-btn");
                    delBtn.setOnAction(e -> {
                        taskManager.deleteCategory(item.getId());
                        catListView.setItems(FXCollections.observableArrayList(taskManager.getCategories()));
                        updateCategoryFilterList();
                        refreshLists();
                    });

                    row.getChildren().addAll(colorDot, nameLbl, spacer, delBtn);
                    setGraphic(row);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                }
            }
        });

        VBox addForm = new VBox(10);
        addForm.setStyle("-fx-background-color: #374151; -fx-padding: 10; -fx-background-radius: 10;");

        Label addHeader = new Label("Add New Category");
        addHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #E09F3E;");

        HBox inputRow = new HBox(10);
        TextField newCatName = new TextField();
        newCatName.setPromptText("Name");
        newCatName.setPrefWidth(150);

        ColorPicker colorPicker = new ColorPicker(Color.web("#889E73"));
        colorPicker.setStyle("-fx-color-label-visible: false; -fx-pref-width: 50;");

        Button addBtn = new Button("Add");
        addBtn.setStyle("-fx-background-color: #E09F3E; -fx-text-fill: #23252F; -fx-font-weight: bold;");

        addBtn.setOnAction(e -> {
            String name = newCatName.getText();
            if (name != null && !name.trim().isEmpty()) {
                boolean exists = taskManager.getCategories().stream().anyMatch(c -> c.getName().equalsIgnoreCase(name));
                if (!exists) {
                    Category newCat = new Category(name, toHexString(colorPicker.getValue()));
                    taskManager.addCategory(newCat);
                    catListView.setItems(FXCollections.observableArrayList(taskManager.getCategories()));
                    updateCategoryFilterList();
                    newCatName.clear();
                } else {
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Category name already exists!");
                    styleDialog(alert);
                    alert.show();
                }
            }
        });

        inputRow.getChildren().addAll(newCatName, colorPicker, addBtn);
        addForm.getChildren().addAll(addHeader, inputRow);
        mainLayout.getChildren().addAll(catListView, addForm);
        dialog.getDialogPane().setContent(mainLayout);
        dialog.showAndWait();
    }

    // --- ADD TASK ---
    @FXML
    private void handleAddTask() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("New Task");
        dialog.setHeaderText("Create a new task");
        styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Task Title");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Notes...");
        descArea.setPrefHeight(60);
        ComboBox<Category> categorySelect = new ComboBox<>();
        categorySelect.setItems(FXCollections.observableArrayList(taskManager.getCategories()));
        categorySelect.setPromptText("Select Category");

        RadioButton rbSimple = new RadioButton("Simple");
        RadioButton rbDeadline = new RadioButton("Deadline");
        rbSimple.setStyle("-fx-text-fill: #F4F6F8;");
        rbDeadline.setStyle("-fx-text-fill: #F4F6F8;");
        ToggleGroup group = new ToggleGroup();
        rbSimple.setToggleGroup(group);
        rbDeadline.setToggleGroup(group);
        rbSimple.setSelected(true);

        DatePicker datePicker = new DatePicker(LocalDate.now());
        Label dateLabel = new Label("Date");
        dateLabel.setStyle("-fx-text-fill: #F4F6F8;");
        datePicker.setVisible(false);
        dateLabel.setVisible(false);

        ComboBox<String> priorityCombo = new ComboBox<>();
        priorityCombo.setItems(FXCollections.observableArrayList("Low", "Normal", "High"));
        priorityCombo.setValue("Normal");
        Label priorityLabel = new Label("Priority");
        priorityLabel.setStyle("-fx-text-fill: #F4F6F8;");

        group.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean isDeadline = rbDeadline.isSelected();
            datePicker.setVisible(isDeadline);
            dateLabel.setVisible(isDeadline);
            priorityCombo.setVisible(!isDeadline);
            priorityLabel.setVisible(!isDeadline);
        });

        Label[] labels = { new Label("Type"), new Label("Title"), new Label("Category"), new Label("Notes") };
        for (Label l : labels)
            l.setStyle("-fx-text-fill: #F4F6F8;");
        grid.add(labels[0], 0, 0);
        grid.add(new HBox(15, rbSimple, rbDeadline), 1, 0);
        grid.add(labels[1], 0, 1);
        grid.add(titleField, 1, 1);
        grid.add(labels[2], 0, 2);
        grid.add(categorySelect, 1, 2);
        grid.add(labels[3], 0, 3);
        grid.add(descArea, 1, 3);
        grid.add(new StackPane(dateLabel, priorityLabel), 0, 4);
        grid.add(new StackPane(datePicker, priorityCombo), 1, 4);
        StackPane.setAlignment(dateLabel, Pos.CENTER_LEFT);
        StackPane.setAlignment(priorityLabel, Pos.CENTER_LEFT);
        StackPane.setAlignment(datePicker, Pos.CENTER_LEFT);
        StackPane.setAlignment(priorityCombo, Pos.CENTER_LEFT);

        dialog.getDialogPane().setContent(grid);

        Button saveBtnControl = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveBtnControl.addEventFilter(ActionEvent.ACTION, event -> {
            if (rbDeadline.isSelected()) {
                try {
                    LocalDateTime dt = datePicker.getValue() != null ? datePicker.getValue().atTime(LocalTime.MAX)
                            : null;
                    new DeadlineTask("ValidationCheck", dt);
                } catch (IllegalArgumentException e) {
                    event.consume();
                    Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
                    styleDialog(alert);
                    alert.show();
                }
            }
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType && !titleField.getText().isEmpty()) {
                Task newTask;
                if (rbDeadline.isSelected()) {
                    newTask = new DeadlineTask(titleField.getText(), descArea.getText(),
                            datePicker.getValue().atTime(LocalTime.MAX));
                } else {
                    newTask = new SimpleTask(titleField.getText(), descArea.getText(), priorityCombo.getValue());
                }
                if (categorySelect.getValue() != null)
                    newTask.setCategory(categorySelect.getValue());
                return newTask;
            }
            return null;
        });

        Optional<Task> result = dialog.showAndWait();
        result.ifPresent(task -> {
            taskManager.addTask(task);
            refreshLists();
        });
    }

    // --- DETAIL TASK ---
    private void showTaskDetail(Task task) {
        if (task == null)
            return;
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Detail");
        dialog.setHeaderText(null);
        styleDialog(dialog);

        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().lookupButton(ButtonType.CLOSE).setVisible(false);
        dialog.getDialogPane().lookupButton(ButtonType.CLOSE).setManaged(false);

        VBox content = new VBox(15);
        content.setPadding(new Insets(10));
        content.setPrefWidth(320);

        Label titleLabel = new Label(task.getTitle());
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
        titleLabel.setWrapText(true);

        HBox catContainer = new HBox(8);
        catContainer.setAlignment(Pos.CENTER_LEFT);
        Label catLabelPrefix = new Label("Category:");
        catLabelPrefix.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 12px;");
        if (task.getCategory() != null) {
            Label catBadge = new Label(task.getCategory().getName());
            catBadge.setStyle("-fx-background-color: " + task.getCategory().getColor()
                    + "; -fx-text-fill: white; -fx-padding: 3 8; -fx-background-radius: 6; -fx-font-weight: bold;");
            catContainer.getChildren().addAll(catLabelPrefix, catBadge);
        } else {
            Label noCat = new Label("Uncategorized");
            noCat.setStyle("-fx-font-style: italic; -fx-text-fill: #6B7280;");
            catContainer.getChildren().addAll(catLabelPrefix, noCat);
        }

        VBox noteBox = new VBox(5);
        Label noteTitle = new Label("Notes");
        noteTitle.setStyle("-fx-text-fill: #E09F3E; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label descLabel = new Label(task.getDescription().isEmpty() ? "-" : task.getDescription());
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #EEEEEE; -fx-font-size: 13px; -fx-line-spacing: 4;");
        noteBox.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-padding: 10; -fx-background-radius: 10;");
        noteBox.getChildren().addAll(noteTitle, descLabel);

        HBox infoBox = new HBox(8);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        Label infoIcon = new Label("ℹ");
        infoIcon.setStyle("-fx-text-fill: #9CA3AF;");
        Label extraInfo = new Label(task.getSummaryInfo());
        extraInfo.setStyle(
                task instanceof DeadlineTask ? "-fx-font-weight: bold; -fx-text-fill: #FF8A65; -fx-font-size: 13px;"
                        : "-fx-font-weight: bold; -fx-text-fill: #81C784; -fx-font-size: 13px;");
        infoBox.getChildren().addAll(infoIcon, extraInfo);

        HBox actions = new HBox();
        actions.setPadding(new Insets(15, 0, 0, 0));
        actions.setAlignment(Pos.CENTER_LEFT);

        Button btnDelete = new Button("Delete");
        btnDelete.setStyle(
                "-fx-background-color: #EF4444; -fx-text-fill: white; -fx-background-radius: 10; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");
        btnDelete.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete this task?",
                    ButtonType.YES, ButtonType.NO);
            styleDialog(confirm);
            confirm.setHeaderText(null);
            Optional<ButtonType> res = confirm.showAndWait();
            if (res.isPresent() && res.get() == ButtonType.YES) {
                taskManager.deleteTask(task.getId());
                refreshLists();
                dialog.close();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnEdit = new Button("Edit");
        btnEdit.setStyle(
                "-fx-background-color: #E09F3E; -fx-text-fill: #23252F; -fx-background-radius: 10; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20;");

        btnEdit.setOnAction(e -> {
            dialog.close();
            Platform.runLater(() -> showEditDialog(task));
        });

        actions.getChildren().addAll(btnDelete, spacer, btnEdit);
        content.getChildren().addAll(titleLabel, catContainer, infoBox, noteBox, actions);
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    // --- EDIT TASK ---
    private void showEditDialog(Task task) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Edit Task");
        dialog.setHeaderText("Editing: " + task.getTitle());
        styleDialog(dialog);
        ButtonType saveBtn = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField titleField = new TextField(task.getTitle());
        TextArea descArea = new TextArea(task.getDescription());
        descArea.setPrefHeight(60);
        ComboBox<Category> categorySelect = new ComboBox<>();
        categorySelect.setItems(FXCollections.observableArrayList(taskManager.getCategories()));
        if (task.getCategory() != null) {
            for (Category c : categorySelect.getItems())
                if (c.getId().equals(task.getCategory().getId()))
                    categorySelect.setValue(c);
        }

        Label[] labels = { new Label("Title"), new Label("Category"), new Label("Notes") };
        for (Label l : labels)
            l.setStyle("-fx-text-fill: #F4F6F8;");
        grid.add(labels[0], 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(labels[1], 0, 1);
        grid.add(categorySelect, 1, 1);
        grid.add(labels[2], 0, 2);
        grid.add(descArea, 1, 2);

        if (task instanceof DeadlineTask) {
            DeadlineTask dt = (DeadlineTask) task;
            DatePicker datePicker = new DatePicker(dt.getDeadline().toLocalDate());
            Label dlLbl = new Label("Deadline");
            dlLbl.setStyle("-fx-text-fill: #F4F6F8;");
            grid.add(dlLbl, 0, 3);
            grid.add(datePicker, 1, 3);

            Button saveBtnControl = (Button) dialog.getDialogPane().lookupButton(saveBtn);
            saveBtnControl.addEventFilter(ActionEvent.ACTION, event -> {
                try {
                    LocalDateTime newDt = datePicker.getValue() != null ? datePicker.getValue().atTime(LocalTime.MAX)
                            : null;

                    new DeadlineTask("Test", newDt);
                } catch (IllegalArgumentException e) {
                    event.consume();
                    Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage());
                    styleDialog(alert);
                    alert.show();
                }
            });

            dialog.setResultConverter(btn -> {
                if (btn == saveBtn) {
                    taskManager.updateTask(task.getId(), titleField.getText(), descArea.getText(),
                            datePicker.getValue().atTime(LocalTime.MAX));
                    task.setCategory(categorySelect.getValue());
                    return true;
                }
                return null;
            });
        } else if (task instanceof SimpleTask) {
            SimpleTask st = (SimpleTask) task;
            ComboBox<String> priorityCombo = new ComboBox<>();
            priorityCombo.setItems(FXCollections.observableArrayList("Low", "Normal", "High"));
            priorityCombo.setValue(st.getPriority());
            Label prioLbl = new Label("Priority");
            prioLbl.setStyle("-fx-text-fill: #F4F6F8;");
            grid.add(prioLbl, 0, 3);
            grid.add(priorityCombo, 1, 3);
            dialog.setResultConverter(btn -> {
                if (btn == saveBtn) {
                    taskManager.updateTask(task.getId(), titleField.getText(), descArea.getText(),
                            priorityCombo.getValue());
                    task.setCategory(categorySelect.getValue());
                    return true;
                }
                return null;
            });
        }

        dialog.getDialogPane().setContent(grid);
        Optional<Boolean> result = dialog.showAndWait();
        if (result.isPresent() && result.get())
            refreshLists();
    }

    private void loadDummyData() {
        if (taskManager.getAllTasks().isEmpty()) {
            Category work = new Category("Work", "#595260");
            Category personal = new Category("Personal", "#889E73");
            taskManager.addCategory(work);
            taskManager.addCategory(personal);
            updateCategoryFilterList();
            SimpleTask t1 = new SimpleTask("Morning Coffee", "Brew some arabica", "High");
            t1.setCompleted(true);
            t1.setCategory(personal);
            taskManager.addTask(t1);
            DeadlineTask t2 = new DeadlineTask("Submit Project", "Finish the Setodo App",
                    LocalDateTime.now().plusDays(2));
            t2.setCategory(work);
            taskManager.addTask(t2);
        }
    }
}