package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import telegram.finalproject.DB.UserDao;
import java.sql.SQLException;

public class UsernameEditController {

    @FXML private TextField UsernameEdit;
    @FXML private Label ErrorLabel;

    private EditProfileController editProfileController;
    private User currentUser;

    public void init(EditProfileController editProfileController, User user) {
        this.editProfileController = editProfileController;
        this.currentUser = user;
        UsernameEdit.setText(user.getUsername());
    }

    @FXML
    void handleSaveButton(ActionEvent event) {
        String newUsername = UsernameEdit.getText().trim();


        if (newUsername.equals(currentUser.getUsername())) {
            editProfileController.closeEditUsernamePane();
            return;
        }

        if (newUsername.length() < 5) {
            showError("Username must be at least 5 characters long.");
            return;
        }
        if (!newUsername.matches("^[a-z0-9_]+$")) {
            showError("Only a-z, 0-9, and _ are allowed.");
            return;
        }

        try {
            if (UserDao.isUsernameTaken(newUsername)) {
                showError("This username is already taken.");
                return;
            }

            UserDao.updateUsername(currentUser.getUserId(), newUsername);
            currentUser.setUsername(newUsername);
            editProfileController.closeEditUsernamePaneAndUpdate();

        } catch (SQLException e) {
            showError("Database error. Please try again.");
            e.printStackTrace();
        }
    }

    @FXML
    void handleCancelButton(ActionEvent event) {
        editProfileController.closeEditUsernamePane();
    }

    private void showError(String message) {
        ErrorLabel.setText(message);
        ErrorLabel.setTextFill(Color.RED);
    }
}