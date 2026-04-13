package scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Pet;
import models.PetRepository;

import java.io.File;
import java.util.ArrayList;

public class PetFormView {

    public static Scene getScene(Stage stage, Pet existingPet) {
        boolean isEditMode = (existingPet != null);

        VBox root = new VBox();
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setMaxWidth(600);
        layout.setPadding(new Insets(30));
        layout.getStyleClass().add("glass-pane");

        Label title = new Label(isEditMode ? "Edit Pet Profile" : "Add a New Pet");
        title.getStyleClass().add("page-title");
        title.setStyle("-fx-font-size: 24px;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        // Form Fields
        TextField nameField = createField(grid, "Name", 0);
        TextField dobField = createField(grid, "Date of Birth", 1);
        TextField speciesField = createField(grid, "Species", 2);
        TextField breedField = createField(grid, "Breed", 3);
        TextField genderField = createField(grid, "Gender", 4);
        TextField weightField = createField(grid, "Weight", 5);
        TextField allergiesField = createField(grid, "Allergies", 6);
        TextField medsField = createField(grid, "Medications", 7);
        TextField vaxField = createField(grid, "Vaccinations", 8);
        TextField vetField = createField(grid, "Primary Vet", 9);
        TextField dietField = createField(grid, "Diet", 10);
        TextField idField = createField(grid, "Identification (Tag/Microchip)", 11);

        if (isEditMode) {
            nameField.setText(existingPet.getName());
            dobField.setText(existingPet.getDob());
            speciesField.setText(existingPet.getSpecies());
            breedField.setText(existingPet.getBreed());
            genderField.setText(existingPet.getGender());
            weightField.setText(existingPet.getWeight());
            allergiesField.setText(existingPet.getAllergies());
            medsField.setText(existingPet.getMedications());
            vaxField.setText(existingPet.getVaccinations());
            vetField.setText(existingPet.getPrimaryVetContact());
            dietField.setText(existingPet.getDiet());
            idField.setText(existingPet.getIdentification());
        }

        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(20, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-button");
        cancelBtn.setOnAction(e -> {
            if (isEditMode) {
                stage.setScene(PetProfileView.getScene(stage, existingPet));
            } else {
                stage.setScene(DashboardView.getScene(stage));
            }
        });

        Button saveBtn = new Button("Save Pet");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setOnAction(e -> {
            Pet updatedPet = new Pet(
                nameField.getText(), dobField.getText(), weightField.getText(),
                speciesField.getText(), genderField.getText(), breedField.getText(),
                allergiesField.getText(), medsField.getText(), vaxField.getText(),
                vetField.getText(), dietField.getText(), idField.getText(), 
                isEditMode ? existingPet.getImageUrl() : "",
                isEditMode ? existingPet.getReminders() : new ArrayList<>()
            );

            if (isEditMode) {
                PetRepository.getInstance().updatePet(existingPet, updatedPet);
                stage.setScene(PetProfileView.getScene(stage, updatedPet));
            } else {
                PetRepository.getInstance().addPet(updatedPet);
                stage.setScene(DashboardView.getScene(stage));
            }
        });

        actions.getChildren().addAll(cancelBtn, saveBtn);
        layout.getChildren().addAll(title, grid, actions);

        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: #121212;");
        
        root.getChildren().add(scroll);

        Scene scene = new Scene(root, 800, 600);
        File f = new File("src/styles.css");
        scene.getStylesheets().add(f.toURI().toString());
        return scene;
    }

    private static TextField createField(GridPane grid, String labelText, int row) {
        Label label = new Label(labelText);
        label.getStyleClass().add("text-secondary");
        TextField field = new TextField();
        field.getStyleClass().add("input-field");
        grid.add(label, 0, row);
        grid.add(field, 1, row);
        return field;
    }
}
