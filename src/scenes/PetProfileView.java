package scenes;

import components.ProfileBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import models.Pet;
import models.PetRepository;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class PetProfileView {

    public static Scene getScene(Stage stage, Pet pet) {
        VBox root = new VBox();
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setMaxWidth(800);
        layout.setPadding(new Insets(30));

        Button backBtn = new Button("<- Back to Dashboard");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setStyle("-fx-border-color: transparent; -fx-padding: 0; -fx-font-weight: normal;");
        backBtn.setOnAction(e -> stage.setScene(DashboardView.getScene(stage)));
        
        HBox topBox = new HBox();
        topBox.setAlignment(Pos.CENTER_LEFT);
        topBox.getChildren().add(backBtn);

        VBox header = new VBox(15);
        header.setAlignment(Pos.CENTER);
        
        ImageView imageView = new ImageView();
        imageView.setFitWidth(140);
        imageView.setFitHeight(140);
        imageView.setPreserveRatio(false);
        Circle clip = new Circle(70, 70, 70);
        imageView.setClip(clip);

        try {
            String url = pet.getImageUrl() != null && !pet.getImageUrl().isEmpty() ? pet.getImageUrl() : "https://place-puppy.com/300x300";
            Image currentImage = new Image(url, 140, 140, false, true);
            imageView.setImage(currentImage);
        } catch (Exception e) {
            System.err.println("Could not load image: " + e.getMessage());
        }
        
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER);
        Button editBtn = new Button("Edit Profile");
        editBtn.getStyleClass().add("secondary-button");
        editBtn.setOnAction(e -> stage.setScene(PetFormView.getScene(stage, pet)));
        
        Button deleteBtn = new Button("Delete Pet");
        deleteBtn.getStyleClass().add("secondary-button");
        deleteBtn.setStyle("-fx-text-fill: #ff4d4d; -fx-border-color: #ff4d4d;");
        deleteBtn.setOnAction(e -> {
            PetRepository.getInstance().removePet(pet);
            stage.setScene(DashboardView.getScene(stage));
        });
        
        actions.getChildren().addAll(editBtn, deleteBtn);

        header.getChildren().addAll(imageView, actions);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);
        
        // BOX 1: Basic Info
        Map<String, String> basicInfoMap = new LinkedHashMap<>();
        basicInfoMap.put("Name", pet.getName());
        basicInfoMap.put("Date of Birth", pet.getDob());
        basicInfoMap.put("Weight", pet.getWeight());
        ProfileBox box1 = new ProfileBox("Basic Info", basicInfoMap);
        box1.setPrefWidth(350);

        // BOX 2: Reminders
        VBox box2 = new VBox(15);
        box2.getStyleClass().add("profile-box");
        box2.setPrefWidth(350);
        Label remindersTitle = new Label("Reminders");
        remindersTitle.getStyleClass().add("profile-box-title");
        box2.getChildren().add(remindersTitle);
        
        if (pet.getReminders() != null && !pet.getReminders().isEmpty()) {
            for(String r : pet.getReminders()) {
                Label rLabel = new Label(r);
                rLabel.getStyleClass().add("reminder-text");
                VBox rItem = new VBox(rLabel);
                rItem.getStyleClass().add("reminder-item");
                box2.getChildren().add(rItem);
            }
        } else {
            Label nullLabel = new Label("No reminders");
            nullLabel.getStyleClass().add("text-secondary");
            box2.getChildren().add(nullLabel);
        }
        Button addReminderBtn = new Button("+ Add Reminder");
        addReminderBtn.getStyleClass().add("secondary-button");
        addReminderBtn.setOnAction(e -> stage.setScene(ReminderFormView.getScene(stage, pet)));
        box2.getChildren().add(addReminderBtn);

        // BOX 3: Details
        Map<String, String> detailsMap = new LinkedHashMap<>();
        detailsMap.put("Species", pet.getSpecies());
        detailsMap.put("Gender", pet.getGender());
        detailsMap.put("Breed", pet.getBreed());
        ProfileBox box3 = new ProfileBox("Details", detailsMap);
        box3.setPrefWidth(350);

        // BOX 4: Health & Care
        Map<String, String> healthMap = new LinkedHashMap<>();
        healthMap.put("Allergies", pet.getAllergies());
        healthMap.put("Medications", pet.getMedications());
        healthMap.put("Vaccinations", pet.getVaccinations());
        healthMap.put("Primary Vet", pet.getPrimaryVetContact());
        healthMap.put("Diet", pet.getDiet());
        healthMap.put("Identification", pet.getIdentification());
        ProfileBox box4 = new ProfileBox("Health & Care", healthMap);
        box4.setPrefWidth(350);

        grid.add(box1, 0, 0);
        grid.add(box2, 1, 0);
        grid.add(box3, 0, 1);
        grid.add(box4, 1, 1);

        layout.getChildren().addAll(topBox, header, grid);
        
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #121212;");
        
        root.getChildren().add(scrollPane);

        Scene scene = new Scene(root, 800, 600);
        File f = new File("src/styles.css");
        scene.getStylesheets().add(f.toURI().toString());
        return scene;
    }
}
