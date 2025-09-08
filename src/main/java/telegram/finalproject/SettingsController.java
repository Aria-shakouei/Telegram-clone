package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class SettingsController {

    @FXML private AnchorPane rootPane;
    @FXML private Circle ProfileImage;
    @FXML private Label UsernameLabel;
    @FXML private Label PhoneNumberLabel;
    @FXML private Label StatusLabel;
    @FXML private CheckBox nightModeCheckBox;

    private MainChatController mainChatController;
    private double xOffset = 0;
    private double yOffset = 0;

    public void init(MainChatController mainChatController) {
        this.mainChatController = mainChatController;
        loadUserData();
    }

    private void loadUserData() {
        User currentUser = AppSession.getCurrentUser();
        if (currentUser == null) {
            System.err.println("No user found in session for Settings page.");
            return;
        }

        UsernameLabel.setText(currentUser.getUsername());
        PhoneNumberLabel.setText(currentUser.getPhoneNumber());
        StatusLabel.setText(currentUser.getStatus() != null ? currentUser.getStatus().name() : "Online");

        String imagePath = currentUser.getProfilePicturePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            File imageFile = new File(imagePath);
            if (imageFile.exists() && !imageFile.isDirectory()) {
                Image image = new Image(imageFile.toURI().toString());
                ProfileImage.setFill(new ImagePattern(image));
            }
        }
    }

    @FXML
    private void handleCloseCross(MouseEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        stage.close();
    }


    @FXML
    private void handleToggleNightMode(ActionEvent event) {
        boolean isNightMode = nightModeCheckBox.isSelected();
        System.out.println("Night Mode Toggled: " + isNightMode);
    }

    @FXML
    private void handleMyAccountClick(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/EditProfile.fxml")));

            Parent editProfileRoot = loader.load();

            EditProfileController editProfileController = loader.getController();

            editProfileController.init(mainChatController);

            Scene currentScene = rootPane.getScene();
            currentScene.setRoot(editProfileRoot);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupDraggableWindow() {
        rootPane.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        rootPane.setOnMouseDragged(event -> {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });
    }
}

