package telegram.finalproject;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import telegram.finalproject.DB.UserDao;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class NewChatController {

    @FXML private TextField searchField;
    @FXML private ListView<User> usersListView;

    private MainChatController mainChatController;
    private ObservableList<User> allUsers = FXCollections.observableArrayList();

    public void init(MainChatController mainChatController) {
        this.mainChatController = mainChatController;
        loadAllUsers();
        setupFiltering();
        setupListViewSelection();
    }

    private void loadAllUsers() {
        try {
            UUID currentUserId = AppSession.getCurrentUser().getUserId();
            List<User> userList = UserDao.findAllUsersExcept(currentUserId);
            allUsers.setAll(userList);
            usersListView.setItems(allUsers);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupFiltering() {
        FilteredList<User> filteredData = new FilteredList<>(allUsers, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(user -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();
                return user.getUsername().toLowerCase().contains(lowerCaseFilter)
                        || (user.getFirstName() + " " + user.getLastName()).toLowerCase().contains(lowerCaseFilter);
            });
        });
        usersListView.setItems(filteredData);
    }

    private void setupListViewSelection() {
        usersListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedUser) -> {
            if (selectedUser != null) {
                mainChatController.openChatWithUser(selectedUser);
                ((Stage) usersListView.getScene().getWindow()).close();
            }
        });
    }
}