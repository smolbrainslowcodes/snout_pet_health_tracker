import javafx.application.Application;
import javafx.stage.Stage;
import scenes.LoginView;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Pet Health Tracker");
        
        // Load Initial Scene
        primaryStage.setScene(LoginView.getScene(primaryStage));
        
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
