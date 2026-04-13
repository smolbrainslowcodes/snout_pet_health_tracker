package scenes;

import com.pethealthtracker.app.api.AppSession;
import com.pethealthtracker.app.api.PetHealthApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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
        TextField apiAgeField = createField(grid, "Age (years, for API)", 12);
        TextField ownerField = createField(grid, "Owner username (API)", 13);

        if (isEditMode) {
            nameField.setText(safe(existingPet.getName()));
            dobField.setText(safe(existingPet.getDob()));
            speciesField.setText(safe(existingPet.getSpecies()));
            breedField.setText(safe(existingPet.getBreed()));
            genderField.setText(safe(existingPet.getGender()));
            weightField.setText(safe(existingPet.getWeight()));
            allergiesField.setText(safe(existingPet.getAllergies()));
            medsField.setText(safe(existingPet.getMedications()));
            vaxField.setText(safe(existingPet.getVaccinations()));
            vetField.setText(safe(existingPet.getPrimaryVetContact()));
            dietField.setText(safe(existingPet.getDiet()));
            idField.setText(safe(existingPet.getIdentification()));
            apiAgeField.setText(String.valueOf(existingPet.getApiAge()));
            ownerField.setText(safe(existingPet.getOwnerName()));
        } else {
            String u = AppSession.getUsername();
            if (u != null && !u.isBlank()) {
                ownerField.setText(u);
            }
            apiAgeField.setPromptText("e.g. 3");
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
            String name = nameField.getText() != null ? nameField.getText().trim() : "";
            String species = speciesField.getText() != null ? speciesField.getText().trim() : "";
            String owner = ownerField.getText() != null ? ownerField.getText().trim() : "";
            if (name.isEmpty() || species.isEmpty() || owner.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Name, species, and owner username are required for the API.");
                return;
            }
            int age;
            try {
                age = Integer.parseInt(apiAgeField.getText() != null ? apiAgeField.getText().trim() : "");
                if (age < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                alert(Alert.AlertType.WARNING, "Age (years) must be a whole number zero or greater.");
                return;
            }

            saveBtn.setDisable(true);

            if (isEditMode && existingPet.getId() != null) {
                PetHealthApiClient.getInstance()
                        .updatePet(existingPet.getId(), name, species, age, owner)
                        .whenComplete((updated, err) -> Platform.runLater(() -> {
                            saveBtn.setDisable(false);
                            if (err != null) {
                                alert(Alert.AlertType.ERROR, PetHealthApiClient.unwrap(err).getMessage());
                                return;
                            }
                            Pet merged = Pet.fromPayload(updated);
                            merged.setReminders(existingPet.getReminders() != null
                                    ? new ArrayList<>(existingPet.getReminders())
                                    : new ArrayList<>());
                            applyExtrasFromForm(merged, dobField, breedField, genderField, weightField,
                                    allergiesField, medsField, vaxField, vetField, dietField, idField);
                            PetRepository.getInstance().putFull(merged);
                            stage.setScene(PetProfileView.getScene(stage, merged));
                        }));
            } else if (!isEditMode) {
                PetHealthApiClient.getInstance()
                        .createPet(name, species, age, owner)
                        .whenComplete((created, err) -> Platform.runLater(() -> {
                            saveBtn.setDisable(false);
                            if (err != null) {
                                alert(Alert.AlertType.ERROR, PetHealthApiClient.unwrap(err).getMessage());
                                return;
                            }
                            Pet merged = Pet.fromPayload(created);
                            applyExtrasFromForm(merged, dobField, breedField, genderField, weightField,
                                    allergiesField, medsField, vaxField, vetField, dietField, idField);
                            PetRepository.getInstance().putFull(merged);
                            stage.setScene(DashboardView.getScene(stage));
                        }));
            } else {
                saveBtn.setDisable(false);
                alert(Alert.AlertType.WARNING,
                        "This pet has no server id, so it cannot be updated on the API. Open a pet from your dashboard list, or add a new pet.");
            }
        });

        actions.getChildren().addAll(cancelBtn, saveBtn);
        layout.getChildren().addAll(title, grid, actions);

        ScrollPane scroll = new ScrollPane(layout);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: #121212;");

        root.getChildren().add(scroll);

        Scene scene = new Scene(root, 800, 600);
        SceneStyles.apply(scene);
        return scene;
    }

    private static void applyExtrasFromForm(Pet pet, TextField dobField, TextField breedField, TextField genderField,
                                            TextField weightField, TextField allergiesField, TextField medsField,
                                            TextField vaxField, TextField vetField, TextField dietField, TextField idField) {
        setIfNonBlank(pet, dobField, pet::setDob);
        setIfNonBlank(pet, breedField, pet::setBreed);
        setIfNonBlank(pet, genderField, pet::setGender);
        setIfNonBlank(pet, weightField, pet::setWeight);
        setIfNonBlank(pet, allergiesField, pet::setAllergies);
        setIfNonBlank(pet, medsField, pet::setMedications);
        setIfNonBlank(pet, vaxField, pet::setVaccinations);
        setIfNonBlank(pet, vetField, pet::setPrimaryVetContact);
        setIfNonBlank(pet, dietField, pet::setDiet);
        setIfNonBlank(pet, idField, pet::setIdentification);
    }

    private static void setIfNonBlank(Pet pet, TextField field, java.util.function.Consumer<String> setter) {
        String t = trimOrEmpty(field);
        if (!t.isEmpty()) {
            setter.accept(t);
        }
    }

    private static String trimOrEmpty(TextField f) {
        String t = f.getText();
        return t != null ? t.trim() : "";
    }

    private static String safe(String s) {
        return s != null ? s : "";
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

    private static void alert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
