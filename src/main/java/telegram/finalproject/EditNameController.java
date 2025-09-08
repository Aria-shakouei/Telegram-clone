package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import telegram.finalproject.DB.UserDao;
import java.sql.SQLException;

public class EditNameController {

    @FXML private TextField FirstnameTextField;
    @FXML private TextField LastnameTextField;

    private EditProfileController editProfileController;
    private User currentUser;


    public void init(EditProfileController editProfileController, User user) {
        this.editProfileController = editProfileController;
        this.currentUser = user;

        FirstnameTextField.setText(user.getFirstName());
        LastnameTextField.setText(user.getLastName() != null ? user.getLastName() : "");
    }

    @FXML
    void handleSaveButton(ActionEvent event) {
        String newFirstName = FirstnameTextField.getText().trim();
        String newLastName = LastnameTextField.getText().trim();

        if (newFirstName.isEmpty()) {
            System.err.println("First name cannot be empty.");
            return;
        }

        try {
            UserDao.updateName(currentUser.getUserId(), newFirstName, newLastName);

            currentUser.setFirstName(newFirstName);
            currentUser.setLastName(newLastName);

            editProfileController.closeEditNamePaneAndUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleCancelButton(ActionEvent event) {
        editProfileController.closeEditNamePane();
    }
}