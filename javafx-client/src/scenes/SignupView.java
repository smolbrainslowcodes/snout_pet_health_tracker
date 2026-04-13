package scenes;

import com.pethealthtracker.app.api.PetHealthApiClient;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SignupView {

    public static Scene getScene(Stage stage) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(400);
        layout.getStyleClass().add("glass-pane");

        Button backBtn = new Button("<- Back");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setStyle("-fx-border-color: transparent; -fx-padding: 0 0 10 0; -fx-font-weight: normal;");
        backBtn.setOnAction(e -> stage.setScene(LoginView.getScene(stage)));

        VBox topBox = new VBox();
        topBox.setAlignment(Pos.TOP_LEFT);
        topBox.getChildren().add(backBtn);

        Label title = new Label("Create Your Account");
        title.getStyleClass().add("page-title");
        title.setStyle("-fx-font-size: 24px;");

        Label subtitle = new Label("Register to sync with the Snout API.");
        subtitle.getStyleClass().add("text-secondary");
        subtitle.setStyle("-fx-padding: 0 0 15 0;");

        VBox emailBox = new VBox(5);
        Label emailLabel = new Label("Email");
        emailLabel.getStyleClass().add("text-secondary");
        TextField emailInput = new TextField();
        emailInput.setPromptText("you@example.com");
        emailInput.getStyleClass().add("input-field");
        emailBox.getChildren().addAll(emailLabel, emailInput);

        VBox userBox = new VBox(5);
        Label userLabel = new Label("Username");
        userLabel.getStyleClass().add("text-secondary");
        TextField usernameInput = new TextField();
        usernameInput.setPromptText("johndoe123");
        usernameInput.getStyleClass().add("input-field");
        userBox.getChildren().addAll(userLabel, usernameInput);

        VBox passBox = new VBox(5);
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("text-secondary");
        PasswordField passwordInput = new PasswordField();
        passwordInput.setPromptText("Create a strong password");
        passwordInput.getStyleClass().add("input-field");
        passBox.getChildren().addAll(passLabel, passwordInput);

        Button signupBtn = new Button("Complete Registration");
        signupBtn.getStyleClass().add("primary-button");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setStyle("-fx-margin-top: 10px;");
        signupBtn.setOnAction(e -> {
            String email = emailInput.getText() != null ? emailInput.getText().trim() : "";
            String user = usernameInput.getText() != null ? usernameInput.getText().trim() : "";
            String pass = passwordInput.getText() != null ? passwordInput.getText() : "";
            if (email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Fill in email, username, and password.");
                return;
            }
            signupBtn.setDisable(true);
            PetHealthApiClient.getInstance().register(user, pass, email).whenComplete((auth, err) -> Platform.runLater(() -> {
                signupBtn.setDisable(false);
                if (err != null) {
                    alert(Alert.AlertType.ERROR, PetHealthApiClient.unwrap(err).getMessage());
                    return;
                }
                alert(Alert.AlertType.INFORMATION,
                        auth.getMessage() != null && !auth.getMessage().isBlank() ? auth.getMessage() : "Account created. Please log in.");
                stage.setScene(LoginView.getScene(stage));
            }));
        });

        layout.getChildren().addAll(topBox, title, subtitle, emailBox, userBox, passBox, signupBtn);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 800, 600);
        SceneStyles.apply(scene);
        return scene;
    }

    private static void alert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
