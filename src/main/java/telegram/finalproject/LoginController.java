package telegram.finalproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import telegram.finalproject.DB.UserDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameTextField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private CheckBox showPasswordCheckBox;

    @FXML
    public void initialize() {
        visiblePasswordField.managedProperty().bind(showPasswordCheckBox.selectedProperty());
        visiblePasswordField.visibleProperty().bind(showPasswordCheckBox.selectedProperty());
        passwordField.managedProperty().bind(showPasswordCheckBox.selectedProperty().not());
        passwordField.visibleProperty().bind(showPasswordCheckBox.selectedProperty().not());
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());
    }


    @FXML
    void handleLoginButton(ActionEvent event) {
        String username = usernameTextField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Username and password are required.");
            return;
        }

        try {
            Optional<User> existingUserOpt = UserDao.findByUsername(username);

            if (existingUserOpt.isPresent()) {
                User existingUser = existingUserOpt.get();
                if (PasswordUtil.verifyPassword(password, existingUser.getHashedPassword())) {
                    System.out.println("Login successful for existing user: " + username);

                    AppSession.setCurrentUser(existingUser);

                    switchScene(event, "mainChat.fxml");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
                }

            } else {
                String hashedPassword = PasswordUtil.hashPassword(password);
                User newUser = RegistrationSession.buildUser(username, hashedPassword);

                if (newUser == null) {
                    showAlert(Alert.AlertType.ERROR, "Registration Incomplete", "Please complete the previous registration steps first.");
                    switchScene(event, "SignUp.fxml");
                    return;
                }

                UserDao.insert(newUser);
                System.out.println("User '" + username + "' successfully created and saved.");

                RegistrationSession.clear();
                AppSession.setCurrentUser(newUser);

                showAlert(Alert.AlertType.INFORMATION, "Success!", "Your account has been created successfully.");
                switchScene(event, "mainChat.fxml");
            }

            User currentUser = AppSession.getCurrentUser();
            if (currentUser != null) {
                NetworkService.getInstance().connect(currentUser);
            }

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred. Please try again.");
            e.printStackTrace();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load the next page.");
            e.printStackTrace();
        }
    }

    @FXML
    void handleSignUpLink(ActionEvent event) throws IOException {
        switchScene(event, "SignUp.fxml");
    }

    @FXML
    void handleCancelButton(ActionEvent event) throws IOException {
        switchScene(event, "Profile.fxml");
    }

    // --- Helper Methods ---
    private void switchScene(ActionEvent event, String fxmlFile) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlFile)));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

