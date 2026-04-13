package scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Pet;
import models.PetRepository;

import java.util.ArrayList;
import java.util.List;

public class ReminderFormView {

    public static Scene getScene(Stage stage, Pet pet) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(400);
        layout.setPadding(new Insets(30));
        layout.getStyleClass().add("glass-pane");

        Label title = new Label("Add a Reminder for " + pet.getName());
        title.getStyleClass().add("page-title");
        title.setStyle("-fx-font-size: 20px;");

        VBox inputContainer = new VBox(10);
        inputContainer.setAlignment(Pos.CENTER_LEFT);
        Label inputLabel = new Label("Reminder Detail");
        inputLabel.getStyleClass().add("text-secondary");
        TextField reminderInput = new TextField();
        reminderInput.setPromptText("e.g. Give Heartworm pill today");
        reminderInput.getStyleClass().add("input-field");
        inputContainer.getChildren().addAll(inputLabel, reminderInput);

        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(20, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> stage.setScene(PetProfileView.getScene(stage, pet)));

        Button saveBtn = new Button("Save Reminder");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            String newReminder = reminderInput.getText();
            if (newReminder != null && !newReminder.trim().isEmpty()) {
                List<String> currentReminders = pet.getReminders();
                if (currentReminders == null) {
                    currentReminders = new ArrayList<>();
                }
                currentReminders.add(newReminder.trim());
                pet.setReminders(currentReminders);
                if (pet.getId() != null) {
                    PetRepository.getInstance().putFull(pet);
                }
            }
            stage.setScene(PetProfileView.getScene(stage, pet));
        });

        actions.getChildren().addAll(cancelBtn, saveBtn);
        layout.getChildren().addAll(title, inputContainer, actions);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 800, 600);
        SceneStyles.apply(scene);
        return scene;
    }
}
