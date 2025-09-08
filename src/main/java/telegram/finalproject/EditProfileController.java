package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import telegram.finalproject.DB.UserDao;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Objects;

public class EditProfileController {

    private final int MAX_BIO_LENGTH = 70;

    @FXML private AnchorPane rootPane;
    @FXML private Circle ProfilePicture;
    @FXML private Label NameLabel;
    @FXML private Label StatusLabel;
    @FXML private TextField BioTextField;
    @FXML private Label characterCountLabel;
    @FXML private Label FirstnameAndLastnameLabel;
    @FXML private Label PhoneNumberLabel;
    @FXML private Label UsernameLabel;
    @FXML private DatePicker dateOfBirthPicker;

    private MainChatController mainChatController;
    private User currentUser;
    private AnchorPane editNamePane;
    private AnchorPane editUsernamePane;

    public void init(MainChatController mainChatController) {
        this.mainChatController = mainChatController;
        this.currentUser = AppSession.getCurrentUser();
        loadUserData();
        setupBioCharacterCounter();
    }

    private void loadUserData() {
        if (currentUser == null) return;
        NameLabel.setText((nz(currentUser.getFirstName()) + " " + nz(currentUser.getLastName())).trim());
        FirstnameAndLastnameLabel.setText(NameLabel.getText());
        PhoneNumberLabel.setText(nz(currentUser.getPhoneNumber()));
        UsernameLabel.setText("@" + nz(currentUser.getUsername()));
        StatusLabel.setText(currentUser.getStatus() != null ? currentUser.getStatus().name() : "ONLINE");
        BioTextField.setText(nz(currentUser.getBio()));
        if (currentUser.getDateOfBirth() != null) {
            dateOfBirthPicker.setValue(currentUser.getDateOfBirth());
        }
        updateProfilePicture();
    }

    private void updateUserInfoDisplay() {
        if (currentUser == null) return;
        String fullName = (nz(currentUser.getFirstName()) + " " + nz(currentUser.getLastName())).trim();
        NameLabel.setText(fullName);
        FirstnameAndLastnameLabel.setText(fullName);
        PhoneNumberLabel.setText(nz(currentUser.getPhoneNumber()));
        UsernameLabel.setText("@" + nz(currentUser.getUsername()));
    }

    private void setupBioCharacterCounter() {
        characterCountLabel.setText(String.valueOf(MAX_BIO_LENGTH - BioTextField.getText().length()));
        BioTextField.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > MAX_BIO_LENGTH) {
                BioTextField.setText(oldText);
            }
            int remaining = MAX_BIO_LENGTH - BioTextField.getText().length();
            characterCountLabel.setText(String.valueOf(remaining));
        });
    }

    @FXML
    private void handleChoosePicture(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose New Profile Picture");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File selectedFile = fileChooser.showOpenDialog(rootPane.getScene().getWindow());
        if (selectedFile != null) {
            String newImagePath = selectedFile.getAbsolutePath();
            try {
                UserDao.updateProfilePicture(currentUser.getUserId(), newImagePath);
                currentUser.setProfilePicturePath(newImagePath);
                updateProfilePicture();
                mainChatController.updateAllUserInfoViews();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleBackButton(MouseEvent event) {
        saveChanges();
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/Settings.fxml")));
            Parent settingsRoot = loader.load();

            SettingsController settingsController = loader.getController();
            settingsController.init(mainChatController);

            rootPane.getScene().setRoot(settingsRoot);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCloseButton(MouseEvent event) {
        saveChanges();

        Stage stage = (Stage) rootPane.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    private void saveChanges() {
        String newBio = BioTextField.getText().trim();
        LocalDate newDob = dateOfBirthPicker.getValue();
        try {
            UserDao.updateBioAndDOB(currentUser.getUserId(), newBio, newDob);
            currentUser.setBio(newBio);
            currentUser.setDateOfBirth(newDob);
            mainChatController.updateAllUserInfoViews();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML void handleShowProfilePicture(MouseEvent event) { /* ... */ }

    @FXML
    void handleEditName(MouseEvent event) {
        if (editNamePane != null) return;

        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/editname.fxml")));
            editNamePane = loader.load();

            EditNameController controller = loader.getController();
            controller.init(this, currentUser);

            rootPane.getChildren().add(editNamePane);

            editNamePane.setLayoutX((rootPane.getWidth() - editNamePane.getPrefWidth()) / 2);
            editNamePane.setLayoutY((rootPane.getHeight() - editNamePane.getPrefHeight()) / 2);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void closeEditNamePane() {
        if (editNamePane != null) {
            rootPane.getChildren().remove(editNamePane);
            editNamePane = null;
        }
    }

    public void closeEditNamePaneAndUpdate() {
        closeEditNamePane();
        updateUserInfoDisplay();
        mainChatController.updateAllUserInfoViews();
    }

    @FXML void handlePhoneNumberClick(MouseEvent event) { /* ... */ }

    @FXML
    void handleEditUsername(MouseEvent event) {
        if (editUsernamePane != null) return;

        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/UsernameEdit.fxml")));
            editUsernamePane = loader.load();

            UsernameEditController controller = loader.getController();
            controller.init(this, currentUser);

            rootPane.getChildren().add(editUsernamePane);
            editUsernamePane.setLayoutX((rootPane.getWidth() - editUsernamePane.getPrefWidth()) / 2);
            editUsernamePane.setLayoutY((rootPane.getHeight() - editUsernamePane.getPrefHeight()) / 2);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void closeEditUsernamePane() {
        if (editUsernamePane != null) {
            rootPane.getChildren().remove(editUsernamePane);
            editUsernamePane = null;
        }
    }

    public void closeEditUsernamePaneAndUpdate() {
        closeEditUsernamePane();
        updateUserInfoDisplay();
        mainChatController.updateAllUserInfoViews();
    }

    private void updateProfilePicture() {
        String imagePath = currentUser.getProfilePicturePath();
        if (notBlank(imagePath)) {
            File imageFile = new File(imagePath);
            if (imageFile.exists() && !imageFile.isDirectory()) {
                ProfilePicture.setFill(new ImagePattern(new Image(imageFile.toURI().toString())));
            }
        }
    }

    private String nz(String s) { return s == null ? "" : s; }
    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
}