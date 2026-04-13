package scenes;

import com.pethealthtracker.app.api.AppSession;
import com.pethealthtracker.app.api.PetHealthApiClient;
import components.PetCard;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import models.Pet;
import models.PetRepository;

import java.util.List;
import java.util.stream.Collectors;

public class DashboardView {

    public static Scene getScene(Stage stage) {
        VBox root = new VBox();
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setMaxWidth(880);
        layout.getStyleClass().add("glass-pane");

        String sessionName = AppSession.getUsername();
        Label greeting = new Label(sessionName != null && !sessionName.isBlank()
                ? "Hello, " + sessionName + "\nYour pets"
                : "Your pets");
        greeting.getStyleClass().add("page-title");
        greeting.setStyle("-fx-text-alignment: left; -fx-font-size: 24px;");

        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER_LEFT);
        contentBox.setMaxWidth(Double.MAX_VALUE);
        ProgressIndicator progress = new ProgressIndicator();
        contentBox.getChildren().add(progress);

        PetHealthApiClient.getInstance().listPets().whenComplete((payloads, err) -> Platform.runLater(() -> {
            contentBox.getChildren().clear();
            if (err != null) {
                Label errLabel = new Label("Could not load pets: " + PetHealthApiClient.unwrap(err).getMessage()
                        + "\nIs the API running on http://127.0.0.1:8080 ?");
                errLabel.setWrapText(true);
                errLabel.getStyleClass().add("text-secondary");
                errLabel.setStyle("-fx-text-fill: #cf6679;");
                Button retry = new Button("Retry");
                retry.getStyleClass().add("secondary-button");
                retry.setOnAction(e -> stage.setScene(DashboardView.getScene(stage)));
                contentBox.getChildren().addAll(errLabel, retry);
                return;
            }

            final String owner = AppSession.getUsername();
            List<Pet> myPets = payloads.stream()
                    .filter(p -> owner == null || owner.isBlank()
                            || (p.getOwnerName() != null && p.getOwnerName().equalsIgnoreCase(owner)))
                    .map(Pet::fromPayload)
                    .map(PetRepository.getInstance()::upsertFromApi)
                    .collect(Collectors.toList());

            if (myPets.isEmpty()) {
                Label empty = new Label("No pets yet. Tap \"+ Add another pet\" to create one (server fields: name, species, age, owner).");
                empty.setWrapText(true);
                empty.getStyleClass().add("text-secondary");
                contentBox.getChildren().add(empty);
            } else {
                FlowPane petsFlow = new FlowPane(20, 20);
                petsFlow.setAlignment(Pos.CENTER_LEFT);
                petsFlow.setMaxWidth(Double.MAX_VALUE);
                for (Pet pet : myPets) {
                    PetCard card = new PetCard(pet);
                    card.setOnMouseClicked(e -> stage.setScene(PetProfileView.getScene(stage, pet)));
                    petsFlow.getChildren().add(card);
                }
                contentBox.getChildren().add(petsFlow);
            }
        }));

        Button addPetBtn = new Button("+ Add another pet");
        addPetBtn.getStyleClass().add("secondary-button");
        addPetBtn.setMaxWidth(Double.MAX_VALUE);
        addPetBtn.setOnAction(e -> stage.setScene(PetFormView.getScene(stage, null)));

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("secondary-button");
        logoutBtn.setStyle("-fx-border-color: transparent; -fx-text-fill: #b3b3b3; -fx-font-weight: normal;");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            AppSession.clear();
            PetRepository.getInstance().clearSession();
            stage.setScene(LoginView.getScene(stage));
        });

        layout.getChildren().addAll(greeting, contentBox, addPetBtn, logoutBtn);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 800, 600);
        SceneStyles.apply(scene);
        return scene;
    }
}
