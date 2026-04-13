package components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import models.Pet;

public class PetCard extends VBox {

    public PetCard(Pet pet) {
        this.getStyleClass().add("pet-card");
        this.setSpacing(15);
        this.setAlignment(Pos.CENTER);

        ImageView imageView = new ImageView();
        imageView.setFitWidth(80);
        imageView.setFitHeight(80);
        imageView.setPreserveRatio(false);

        // Circular clipping
        Circle clip = new Circle(40, 40, 40);
        imageView.setClip(clip);

        try {
            String url = pet.getImageUrl() != null && !pet.getImageUrl().isEmpty() ? pet.getImageUrl() : "https://place-puppy.com/300x300";
            Image currentImage = new Image(url, 80, 80, false, true);
            imageView.setImage(currentImage);
        } catch (Exception e) {
            System.err.println("Could not load image: " + e.getMessage());
        }

        Label nameLabel = new Label(pet.getName());
        nameLabel.getStyleClass().add("card-title");
        
        Label subLabel = new Label(pet.getBreed() + " \u2022 " + pet.getGender());
        subLabel.getStyleClass().add("card-subtitle");

        this.getChildren().addAll(imageView, nameLabel, subLabel);
    }
}
