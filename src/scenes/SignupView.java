package scenes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;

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

        Label subtitle = new Label("First, let's get you set up.");
        subtitle.getStyleClass().add("text-secondary");
        subtitle.setStyle("-fx-padding: 0 0 15 0;");

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label("Full Name");
        nameLabel.getStyleClass().add("text-secondary");
        TextField nameInput = new TextField();
        nameInput.setPromptText("John Doe");
        nameInput.getStyleClass().add("input-field");
        nameBox.getChildren().addAll(nameLabel, nameInput);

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
        signupBtn.setOnAction(e -> stage.setScene(DashboardView.getScene(stage)));

        layout.getChildren().addAll(topBox, title, subtitle, nameBox, userBox, passBox, signupBtn);
        root.getChildren().add(layout);

        Scene scene = new Scene(root, 800, 600);
        File f = new File("src/styles.css");
        scene.getStylesheets().add(f.toURI().toString());
        return scene;
    }
}
