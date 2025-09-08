package telegram.finalproject;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import telegram.finalproject.DB.ConversationDao;
import telegram.finalproject.DB.UserDao;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


public class MainChatController {

    // --- FXML Components ---
    @FXML private AnchorPane rootPane;
    @FXML private AnchorPane SlideBar;
    @FXML private AnchorPane MessageArea;
    @FXML private Pane overlayPane;
    @FXML private Circle Profile1Circle;
    @FXML private Label NameLabel;
    @FXML private Label PhoneLabel;
    @FXML private TextField SearchboxTextField;
    @FXML private ListView<User> searchResultsListView;
    @FXML private Label chatListPlaceholderLabel;
    @FXML private Hyperlink newContactLink;

    // --- State & Dynamic Components ---
    private boolean isMenuOpen = false;
    private final Duration animationDuration = Duration.millis(250);
    private Pane settingsPane;
    private Pane myProfilePane;
    private Pane editProfilePane;
    private MyProfileController myProfileControllerInstance;
    @FXML private AnchorPane chatListContainer;
    @FXML private ListView<Conversation> chatListView;


    @FXML
    public void initialize() {
        Platform.runLater(() -> SlideBar.setTranslateX(-SlideBar.getPrefWidth()));
        updateSlideBarInfo();
        loadUserChats();
    }

    private void loadUserChats() {
        try {
            List<Conversation> conversations = ConversationDao.getUserConversations(AppSession.getCurrentUser().getUserId());
            if (conversations.isEmpty()) {
                chatListView.setVisible(false);
                chatListPlaceholderLabel.setVisible(true);
                newContactLink.setVisible(true);
            } else {
                chatListPlaceholderLabel.setVisible(false);
                newContactLink.setVisible(false);
                ObservableList<Conversation> conversationList = FXCollections.observableArrayList(conversations);
                chatListView.setItems(conversationList);
                chatListView.setCellFactory(param -> new ListCell<Conversation>() {
                    private final Circle profilePic = new Circle(25);
                    private final Text username = new Text();
                    private final HBox hbox = new HBox(12, profilePic, username);

                    @Override
                    protected void updateItem(Conversation conversation, boolean empty) {
                        super.updateItem(conversation, empty);
                        if (empty || conversation == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            User chatPartner = conversation.getChatPartner();
                            username.setText(chatPartner.getUsername());

                            String imagePath = chatPartner.getProfilePicturePath();
                            if (imagePath != null && !imagePath.isBlank()) {
                                File f = new File(imagePath);
                                if (f.exists()) {
                                    try {
                                        profilePic.setFill(new ImagePattern(new Image(f.toURI().toString())));
                                    } catch (Exception e) {
                                        profilePic.setFill(javafx.scene.paint.Color.GRAY);
                                    }
                                }
                            } else {
                                profilePic.setFill(javafx.scene.paint.Color.LIGHTGRAY);
                            }

                            setGraphic(hbox);
                        }
                    }
                });
                chatListView.setVisible(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        chatListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedConversation) -> {
            if (selectedConversation != null) {
                openChatWithUser(selectedConversation.getChatPartner());
            }
        });
    }

    private void setupSearch() {
        SearchboxTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue.trim();

            if (query.isEmpty()) {
                searchResultsListView.setVisible(false);
                chatListPlaceholderLabel.setVisible(true);
                newContactLink.setVisible(true);
            } else {
                chatListPlaceholderLabel.setVisible(false);
                newContactLink.setVisible(false);

                try {
                    UUID currentUserId = AppSession.getCurrentUser().getUserId();
                    List<User> foundUsers = UserDao.searchUsersByUsername(query, currentUserId);

                    ObservableList<User> usersObservableList = FXCollections.observableArrayList(foundUsers);
                    searchResultsListView.setItems(usersObservableList);
                    searchResultsListView.setVisible(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });


        searchResultsListView.setCellFactory(param -> new ListCell<User>() {
            private final Circle profilePic = new Circle(20);
            private final Text username = new Text();
            private final HBox hbox = new HBox(10, profilePic, username);

            @Override
            protected void updateItem(User user, boolean empty) {
                super.updateItem(user, empty);
                if (empty || user == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    username.setText(user.getUsername());
                    String imagePath = user.getProfilePicturePath();
                    if (imagePath != null && !imagePath.isEmpty()) {
                        File f = new File(imagePath);
                        if (f.exists()) {
                            profilePic.setFill(new ImagePattern(new Image(f.toURI().toString())));
                        }
                    }
                    setGraphic(hbox);
                }
            }
        });

        searchResultsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                openChatWithUser(newVal);
                searchResultsListView.getSelectionModel().clearSelection();
                searchResultsListView.setVisible(false);
                SearchboxTextField.clear();
            }
        });
    }

    @FXML
    private void handleSearchAction(ActionEvent event) {
        String query = SearchboxTextField.getText().trim();

        if (query.isEmpty()) {
            chatListContainer.setVisible(true);
            searchResultsListView.setVisible(false);
            return;
        }

        try {
            UUID currentUserId = AppSession.getCurrentUser().getUserId();
            List<User> foundUsers = UserDao.searchUsersByUsername(query, currentUserId);

            System.out.println( "number of users: " + foundUsers.size());

            chatListContainer.setVisible(false);

            ObservableList<User> usersObservableList = FXCollections.observableArrayList(foundUsers);
            searchResultsListView.setItems(usersObservableList);
            setupSearchResultsCellFactory();
            searchResultsListView.setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupSearchResultsCellFactory() {
        searchResultsListView.setCellFactory(param -> new ListCell<User>() {
        });

        searchResultsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                openChatWithUser(newVal);
                searchResultsListView.getSelectionModel().clearSelection();
                searchResultsListView.setVisible(false);
                SearchboxTextField.clear();
                chatListContainer.setVisible(true);
            }
        });
    }

    @FXML
    private void handleNewChatButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telegram/finalproject/NewChat.fxml"));
            VBox root = loader.load();

            NewChatController controller = loader.getController();
            controller.init(this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("New Message");
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void openChatWithUser(User user) {
        if (user == null || user.getUserId() == null) {
            System.err.println("error: invalid user");
            return;
        }
        System.out.println("Opening a chat with the user: " + user.getUsername());

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/telegram/finalproject/ChatView.fxml"));
            AnchorPane chatView = loader.load();

            ChatViewController controller = loader.getController();
            controller.init(user);

            MessageArea.getChildren().clear();
            MessageArea.getChildren().add(chatView);

            AnchorPane.setTopAnchor(chatView, 0.0);
            AnchorPane.setBottomAnchor(chatView, 0.0);
            AnchorPane.setLeftAnchor(chatView, 0.0);
            AnchorPane.setRightAnchor(chatView, 0.0);


            loadUserChats();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void initWithUser(User user) {
        if (user == null) return;
        NameLabel.setText((nz(user.getFirstName()) + " " + nz(user.getLastName())).trim());
        PhoneLabel.setText(nz(user.getPhoneNumber()));
        String imagePath = user.getProfilePicturePath();
        if (notBlank(imagePath)) {
            File imageFile = new File(imagePath);
            if (imageFile.exists() && !imageFile.isDirectory()) {
                try {
                    Image profileImage = new Image(imageFile.toURI().toString());
                    Profile1Circle.setFill(new ImagePattern(profileImage));
                } catch (Exception e) {
                    System.err.println("Could not load profile image: " + e.getMessage());
                }
            }
        }
    }


    @FXML
    private void toggleMenu(MouseEvent event) {
        if (settingsPane != null) return;
        if (isMenuOpen) {
            closeSlideBar();
        } else {
            openSlideBar();
        }
        event.consume();
    }

    private void openSlideBar() {
        SlideBar.setVisible(true);
        overlayPane.setVisible(true);
        SlideBar.toFront();

        TranslateTransition slideTransition = new TranslateTransition(animationDuration, SlideBar);
        slideTransition.setToX(0);

        FadeTransition fadeTransition = new FadeTransition(animationDuration, overlayPane);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(0.5);

        ParallelTransition pt = new ParallelTransition(slideTransition, fadeTransition);
        pt.setOnFinished(e -> isMenuOpen = true);
        pt.play();
    }


    @FXML
    private void closeSlideBar() {
        if (settingsPane != null) return;

        TranslateTransition slideTransition = new TranslateTransition(animationDuration, SlideBar);
        slideTransition.setToX(-SlideBar.getPrefWidth());

        FadeTransition fadeTransition = new FadeTransition(animationDuration, overlayPane);
        fadeTransition.setFromValue(overlayPane.getOpacity());
        fadeTransition.setToValue(0);

        ParallelTransition pt = new ParallelTransition(slideTransition, fadeTransition);
        pt.setOnFinished(e -> {
            isMenuOpen = false;
            overlayPane.setVisible(false);
            SlideBar.setVisible(false);
        });
        pt.play();
    }


    @FXML
    private void consumeClick(MouseEvent event) {
        event.consume();
    }

    public void updateSlideBarInfo() {
        User currentUser = AppSession.getCurrentUser();
        if (currentUser != null) {
            NameLabel.setText((nz(currentUser.getFirstName()) + " " + nz(currentUser.getLastName())).trim());
            PhoneLabel.setText(nz(currentUser.getPhoneNumber()));
            String imagePath = currentUser.getProfilePicturePath();
            if (notBlank(imagePath)) {
                File imageFile = new File(imagePath);
                if (imageFile.exists() && !imageFile.isDirectory()) {
                    try {
                        Image profileImage = new Image(imageFile.toURI().toString());
                        Profile1Circle.setFill(new ImagePattern(profileImage));
                    } catch (Exception e) {
                        System.err.println("Could not load slide bar image: " + e.getMessage());
                    }
                }
            }
        }
    }


    @FXML
    void handleSettingsButton(ActionEvent event) {
        if (settingsPane != null) return;

        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/Settings.fxml")));
            Parent root = loader.load();

            SettingsController controller = loader.getController();
            controller.init(this);

            openModalWindow(root, "Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showOverlayPane(Pane paneToShow) {
        if (paneToShow == null) return;
        closeAllOverlayPanes();
        rootPane.getChildren().add(paneToShow);
        paneToShow.setLayoutX((rootPane.getWidth() - paneToShow.getPrefWidth()) / 2);
        paneToShow.setLayoutY((rootPane.getHeight() - paneToShow.getPrefHeight()) / 2);
        overlayPane.setVisible(true);
        overlayPane.toFront();
        paneToShow.toFront();
    }

    public void closeMyProfilePane() {
        if (myProfilePane != null) {
            rootPane.getChildren().remove(myProfilePane);
            myProfilePane = null;
            if (!isMenuOpen) overlayPane.setVisible(false);
        }
    }


    public void closeSettingsPane() {
        if (settingsPane != null) {
            rootPane.getChildren().remove(settingsPane);
            settingsPane = null;
            if (!isMenuOpen) {
                overlayPane.setVisible(false);
            } else {

                overlayPane.setVisible(true);

                SlideBar.toFront();
            }
        }
    }

    public void closeEditProfilePane() {
        if (editProfilePane != null) {
            rootPane.getChildren().remove(editProfilePane);
        }
    }

    public void closeAllOverlayPanes() {
        if (rootPane != null) {
            rootPane.getChildren().removeAll(settingsPane, myProfilePane, editProfilePane);
        }
        settingsPane = null;
        myProfilePane = null;
        editProfilePane = null;
        myProfileControllerInstance = null;
        if (!isMenuOpen) {
            overlayPane.setVisible(false);
        }
    }

    // --- Event Handlers for Menu Buttons (Placeholders) ---
    @FXML
    void handleMyProfileButton(ActionEvent event) {
        if (myProfilePane != null) return;
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/MyProfile.fxml")));


            myProfilePane = (Pane) loader.load();

            MyProfileController controller = loader.getController();

            myProfilePane.getProperties().put("controller", controller);
            controller.init(this);

            openModalWindow(myProfilePane, "My Profile");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openModalWindow(Parent root, String title) {
        Stage modalStage = new Stage();
        modalStage.initStyle(StageStyle.UNDECORATED);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.initOwner((Stage) rootPane.getScene().getWindow());
        Scene scene = new Scene(root);
        modalStage.setScene(scene);
        modalStage.setTitle(title);
        modalStage.setOnHidden(e -> updateSlideBarInfo());
        modalStage.showAndWait();
    }

    public void openEditProfilePane() {
        if (editProfilePane != null) return;
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/EditProfile.fxml")));
            editProfilePane = loader.load();
            EditProfileController controller = loader.getController();
            controller.init(this);
            replaceOverlayPane(settingsPane, editProfilePane);
            settingsPane = null;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void goBackToSettings() {
        if (settingsPane != null) return;
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/telegram/finalproject/Settings.fxml")));
            settingsPane = loader.load();
            SettingsController controller = loader.getController();
            controller.init(this);
            replaceOverlayPane(editProfilePane, settingsPane);
            editProfilePane = null;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void replaceOverlayPane(Pane oldPane, Pane newPane) {
        if (oldPane != null) {
            rootPane.getChildren().remove(oldPane);
        }
        showOverlayPane(newPane);
    }

    public void updateAllUserInfoViews() {
        updateSlideBarInfo();

        if (myProfilePane != null) {
            MyProfileController controller = (MyProfileController) myProfilePane.getProperties().get("controller");
            if (controller != null) {
                controller.updateAllUserInfo();
            }
        }
    }

    @FXML void handleNewGroupButton(ActionEvent e) { System.out.println("New Group Clicked"); }
    @FXML void handleNewChannelButton(ActionEvent e) { System.out.println("New Channel Clicked"); }
    @FXML void handleContactsButton(ActionEvent e) { System.out.println("Contacts Clicked"); }
    @FXML void handleCallsButton(ActionEvent e) { System.out.println("Calls Clicked"); }
    @FXML void handleSavedMessageButton(ActionEvent e) { System.out.println("Saved Messages Clicked"); }

    // --- Helper Methods ---
    private String nz(String s) { return s == null ? "" : s; }
    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
}

