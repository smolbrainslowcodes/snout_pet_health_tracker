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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    public static Scene getScene(Stage stage) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(400);
        layout.getStyleClass().add("glass-pane");

        Label title = new Label("Snout");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Your ultimate pet health tracker");
        subtitle.getStyleClass().add("text-secondary");
        subtitle.setStyle("-fx-padding: 0 0 15 0;");

        VBox userBox = new VBox(5);
        Label userLabel = new Label("Username");
        userLabel.getStyleClass().add("text-secondary");
        TextField usernameInput = new TextField();
        usernameInput.setPromptText("Enter your username");
        usernameInput.getStyleClass().add("input-field");
        userBox.getChildren().addAll(userLabel, usernameInput);

        VBox passBox = new VBox(5);
        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("text-secondary");
        PasswordField passwordInput = new PasswordField();
        passwordInput.setPromptText("Enter your password");
        passwordInput.getStyleClass().add("input-field");
        passBox.getChildren().addAll(passLabel, passwordInput);

        Button loginBtn = new Button("Log In");
        loginBtn.getStyleClass().add("primary-button");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setOnAction(e -> {
            String user = usernameInput.getText() != null ? usernameInput.getText().trim() : "";
            String pass = passwordInput.getText() != null ? passwordInput.getText() : "";
            if (user.isEmpty() || pass.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Enter username and password.");
                return;
            }
            loginBtn.setDisable(true);
            PetHealthApiClient.getInstance().login(user, pass).whenComplete((auth, err) -> Platform.runLater(() -> {
                loginBtn.setDisable(false);
                if (err != null) {
                    alert(Alert.AlertType.ERROR, PetHealthApiClient.unwrap(err).getMessage());
                    return;
                }
                AppSession.setUser(auth.getUserId(), auth.getUsername());
                stage.setScene(DashboardView.getScene(stage));
            }));
        });

        Button signupBtn = new Button("Sign Up for Snout");
        signupBtn.getStyleClass().add("secondary-button");
        signupBtn.setMaxWidth(Double.MAX_VALUE);
        signupBtn.setOnAction(e -> stage.setScene(SignupView.getScene(stage)));

        layout.getChildren().addAll(title, subtitle, userBox, passBox, loginBtn, signupBtn);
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
