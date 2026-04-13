package scenes;

import components.PetCard;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Pet;

import java.io.File;
import java.util.List;
import models.PetRepository;

public class DashboardView {

    public static Scene getScene(Stage stage) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(600);
        layout.getStyleClass().add("glass-pane");

        Label greeting = new Label("Hello, SnoutLover99\nIt's great to see you!");
        greeting.getStyleClass().add("page-title");
        greeting.setAlignment(Pos.CENTER);
        greeting.setStyle("-fx-text-alignment: center; -fx-font-size: 28px;");

        VBox petsFlow = new VBox(15);
        petsFlow.setAlignment(Pos.CENTER);

        List<Pet> myPets = PetRepository.getInstance().getPets();

        for (Pet pet : myPets) {
            PetCard card = new PetCard(pet);
            card.setOnMouseClicked(e -> {
                stage.setScene(PetProfileView.getScene(stage, pet));
            });
            petsFlow.getChildren().add(card);
        }

        Button addPetBtn = new Button("+ Add another pet");
        addPetBtn.getStyleClass().add("secondary-button");
        addPetBtn.setMaxWidth(Double.MAX_VALUE);
        addPetBtn.setOnAction(e -> stage.setScene(PetFormView.getScene(stage, null)));

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("secondary-button");
        logoutBtn.setStyle("-fx-border-color: transparent; -fx-text-fill: #b3b3b3; -fx-font-weight: normal;");
        logoutBtn.setOnAction(e -> stage.setScene(LoginView.getScene(stage)));

        layout.getChildren().addAll(greeting, petsFlow, addPetBtn, logoutBtn);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 800, 600);
        File f = new File("src/styles.css");
        scene.getStylesheets().add(f.toURI().toString());
        return scene;
    }
}
