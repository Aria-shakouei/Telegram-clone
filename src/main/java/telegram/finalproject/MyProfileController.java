package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class MyProfileController {

    @FXML private AnchorPane rootPane;
    @FXML private Circle ProfilePicture;
    @FXML private Label NameLabel;
    @FXML private Label UserStatus;
    @FXML private Label UserPhoneNumber;
    @FXML private Label UserBio;
    @FXML private Label UsernameLabel;
    @FXML private AnchorPane bioSection;

    private MainChatController mainChatController;

    public void init(MainChatController mainChatController) {
        this.mainChatController = mainChatController;
        updateAllUserInfo();
    }

    public void updateAllUserInfo() {
        User currentUser = AppSession.getCurrentUser();
        if (currentUser == null) return;
        NameLabel.setText((nz(currentUser.getFirstName()) + " " + nz(currentUser.getLastName())).trim());
        UserPhoneNumber.setText(nz(currentUser.getPhoneNumber()));
        UsernameLabel.setText("@" + nz(currentUser.getUsername()));
        UserStatus.setText(currentUser.getStatus() != null ? currentUser.getStatus().name() : "ONLINE");
        String bio = currentUser.getBio();
        if (notBlank(bio)) {
            UserBio.setText(bio);
            bioSection.setVisible(true);
            bioSection.setManaged(true);
        } else {
            bioSection.setVisible(false);
            bioSection.setManaged(false);
        }
        updateProfilePicture();
    }

    public void updateProfilePicture() {
        User currentUser = AppSession.getCurrentUser();
        if (currentUser == null) return;
        String imagePath = currentUser.getProfilePicturePath();
        if (notBlank(imagePath)) {
            File imageFile = new File(imagePath);
            if (imageFile.exists() && !imageFile.isDirectory()) {
                ProfilePicture.setFill(new ImagePattern(new Image(imageFile.toURI().toString())));
            }
        }
    }

    @FXML
    private void handleClosePage(MouseEvent event) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        stage.close();
    }

    private String nz(String s) { return s == null ? "" : s; }
    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
}