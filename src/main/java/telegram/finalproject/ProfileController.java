package telegram.finalproject;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class ProfileController {

    @FXML private Circle Profile;
    @FXML private TextField FirstnameTextField;
    @FXML private TextField LastnameTextField;
    @FXML private Button ButtonContinue;
    @FXML private Button ButtonCancel;

    private File selectedProfileImageFile;

    @FXML
    private void initialize() {
        Profile.setOnMouseClicked(event -> handleProfileImageSelection());

        ButtonContinue.setDisable(true);

        FirstnameTextField.textProperty().addListener((obs, oldVal, newVal) -> updateContinueButtonState());
        LastnameTextField.textProperty().addListener((obs, oldVal, newVal) -> updateContinueButtonState());
    }


    @FXML
    void handleContinueButton(ActionEvent event) throws IOException {
        String firstName = FirstnameTextField.getText().trim();
        String lastName = LastnameTextField.getText().trim();
        String imagePath = (selectedProfileImageFile != null) ? selectedProfileImageFile.getAbsolutePath() : null;

        RegistrationSession.setProfileInfo(firstName, lastName, imagePath);

        switchScene(event, "Login.fxml");
    }


    @FXML
    void handleCancelButton(ActionEvent event) throws IOException {
        switchScene(event, "SignUp.fxml");
    }


    private void handleProfileImageSelection() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Photo");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(getStage());

        if (file != null) {
            selectedProfileImageFile = file;
            Image image = new Image(file.toURI().toString());
            Profile.setFill(new ImagePattern(image));
        }
    }

    private void updateContinueButtonState() {
        boolean fieldsAreFilled = !FirstnameTextField.getText().trim().isEmpty() && !LastnameTextField.getText().trim().isEmpty();
        ButtonContinue.setDisable(!fieldsAreFilled);
    }


    private void switchScene(ActionEvent event, String fxmlFile) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlFile)));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }


    private Stage getStage() {
        return (Stage) Profile.getScene().getWindow();
    }
}