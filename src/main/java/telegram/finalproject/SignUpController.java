package telegram.finalproject;

import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.util.*;

public class SignUpController {

    @FXML
    private AnchorPane rootPane;
    @FXML
    private ComboBox<Country> countryComboBox;
    @FXML
    private Label countryLabel;
    @FXML
    private TextField phoneTextField;
    @FXML
    private Label phoneLabel;

    public record Country(String name, String code) {
        @Override
        public String toString() { return name; }
    }

    private static final Map<String, String> COUNTRY_CODES = new HashMap<>();
    static {
        COUNTRY_CODES.put("Afghanistan", "+93");
        COUNTRY_CODES.put("Albania", "+355");
        COUNTRY_CODES.put("Algeria", "+213");
        COUNTRY_CODES.put("Andorra", "+376");
        COUNTRY_CODES.put("Angola", "+244");
        COUNTRY_CODES.put("Argentina", "+54");
        COUNTRY_CODES.put("Armenia", "+374");
        COUNTRY_CODES.put("Australia", "+61");
        COUNTRY_CODES.put("Austria", "+43");
        COUNTRY_CODES.put("Azerbaijan", "+994");
        COUNTRY_CODES.put("Bahrain", "+973");
        COUNTRY_CODES.put("Bangladesh", "+880");
        COUNTRY_CODES.put("Belarus", "+375");
        COUNTRY_CODES.put("Belgium", "+32");
        COUNTRY_CODES.put("Bolivia", "+591");
        COUNTRY_CODES.put("Bosnia and Herzegovina", "+387");
        COUNTRY_CODES.put("Brazil", "+55");
        COUNTRY_CODES.put("Bulgaria", "+359");
        COUNTRY_CODES.put("Cambodia", "+855");
        COUNTRY_CODES.put("Cameroon", "+237");
        COUNTRY_CODES.put("Canada", "+1");
        COUNTRY_CODES.put("Chile", "+56");
        COUNTRY_CODES.put("China", "+86");
        COUNTRY_CODES.put("Colombia", "+57");
        COUNTRY_CODES.put("Costa Rica", "+506");
        COUNTRY_CODES.put("Croatia", "+385");
        COUNTRY_CODES.put("Cuba", "+53");
        COUNTRY_CODES.put("Cyprus", "+357");
        COUNTRY_CODES.put("Czech Republic", "+420");
        COUNTRY_CODES.put("Denmark", "+45");
        COUNTRY_CODES.put("Dominican Republic", "+1");
        COUNTRY_CODES.put("Ecuador", "+593");
        COUNTRY_CODES.put("Egypt", "+20");
        COUNTRY_CODES.put("El Salvador", "+503");
        COUNTRY_CODES.put("Estonia", "+372");
        COUNTRY_CODES.put("Ethiopia", "+251");
        COUNTRY_CODES.put("Finland", "+358");
        COUNTRY_CODES.put("France", "+33");
        COUNTRY_CODES.put("Georgia", "+995");
        COUNTRY_CODES.put("Germany", "+49");
        COUNTRY_CODES.put("Ghana", "+233");
        COUNTRY_CODES.put("Greece", "+30");
        COUNTRY_CODES.put("Guatemala", "+502");
        COUNTRY_CODES.put("Honduras", "+504");
        COUNTRY_CODES.put("Hong Kong", "+852");
        COUNTRY_CODES.put("Hungary", "+36");
        COUNTRY_CODES.put("Iceland", "+354");
        COUNTRY_CODES.put("India", "+91");
        COUNTRY_CODES.put("Indonesia", "+62");
        COUNTRY_CODES.put("Iran", "+98");
        COUNTRY_CODES.put("Iraq", "+964");
        COUNTRY_CODES.put("Ireland", "+353");
        COUNTRY_CODES.put("Israel", "+972");
        COUNTRY_CODES.put("Italy", "+39");
        COUNTRY_CODES.put("Jamaica", "+1");
        COUNTRY_CODES.put("Japan", "+81");
        COUNTRY_CODES.put("Jordan", "+962");
        COUNTRY_CODES.put("Kazakhstan", "+7");
        COUNTRY_CODES.put("Kenya", "+254");
        COUNTRY_CODES.put("Kuwait", "+965");
        COUNTRY_CODES.put("Kyrgyzstan", "+996");
        COUNTRY_CODES.put("Laos", "+856");
        COUNTRY_CODES.put("Latvia", "+371");
        COUNTRY_CODES.put("Lebanon", "+961");
        COUNTRY_CODES.put("Libya", "+218");
        COUNTRY_CODES.put("Lithuania", "+370");
        COUNTRY_CODES.put("Luxembourg", "+352");
        COUNTRY_CODES.put("Malaysia", "+60");
        COUNTRY_CODES.put("Mexico", "+52");
        COUNTRY_CODES.put("Moldova", "+373");
        COUNTRY_CODES.put("Mongolia", "+976");
        COUNTRY_CODES.put("Montenegro", "+382");
        COUNTRY_CODES.put("Morocco", "+212");
        COUNTRY_CODES.put("Netherlands", "+31");
        COUNTRY_CODES.put("New Zealand", "+64");
        COUNTRY_CODES.put("Nigeria", "+234");
        COUNTRY_CODES.put("North Macedonia", "+389");
        COUNTRY_CODES.put("Norway", "+47");
        COUNTRY_CODES.put("Oman", "+968");
        COUNTRY_CODES.put("Pakistan", "+92");
        COUNTRY_CODES.put("Palestine", "+970");
        COUNTRY_CODES.put("Panama", "+507");
        COUNTRY_CODES.put("Paraguay", "+595");
        COUNTRY_CODES.put("Peru", "+51");
        COUNTRY_CODES.put("Philippines", "+63");
        COUNTRY_CODES.put("Poland", "+48");
        COUNTRY_CODES.put("Portugal", "+351");
        COUNTRY_CODES.put("Qatar", "+974");
        COUNTRY_CODES.put("Romania", "+40");
        COUNTRY_CODES.put("Russia", "+7");
        COUNTRY_CODES.put("Rwanda", "+250");
        COUNTRY_CODES.put("Saudi Arabia", "+966");
        COUNTRY_CODES.put("Serbia", "+381");
        COUNTRY_CODES.put("Singapore", "+65");
        COUNTRY_CODES.put("Slovakia", "+421");
        COUNTRY_CODES.put("Slovenia", "+386");
        COUNTRY_CODES.put("South Africa", "+27");
        COUNTRY_CODES.put("South Korea", "+82");
        COUNTRY_CODES.put("Spain", "+34");
        COUNTRY_CODES.put("Sri Lanka", "+94");
        COUNTRY_CODES.put("Sweden", "+46");
        COUNTRY_CODES.put("Switzerland", "+41");
        COUNTRY_CODES.put("Syria", "+963");
        COUNTRY_CODES.put("Taiwan", "+886");
        COUNTRY_CODES.put("Tajikistan", "+992");
        COUNTRY_CODES.put("Tanzania", "+255");
        COUNTRY_CODES.put("Thailand", "+66");
        COUNTRY_CODES.put("Tunisia", "+216");
        COUNTRY_CODES.put("Turkey", "+90");
        COUNTRY_CODES.put("Turkmenistan", "+993");
        COUNTRY_CODES.put("Ukraine", "+380");
        COUNTRY_CODES.put("United Arab Emirates", "+971");
        COUNTRY_CODES.put("United Kingdom", "+44");
        COUNTRY_CODES.put("United States", "+1");
        COUNTRY_CODES.put("Uzbekistan", "+998");
        COUNTRY_CODES.put("Venezuela", "+58");
        COUNTRY_CODES.put("Vietnam", "+84");
        COUNTRY_CODES.put("Yemen", "+967");
    }

    @FXML
    public void initialize() {
        Platform.runLater(() -> rootPane.requestFocus());

        loadCountries();

        setupFloatingLabel(countryComboBox, countryLabel);
        setupFloatingLabel(phoneTextField, phoneLabel);

        countryComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                phoneTextField.setText(newVal.code() + " | ");

                if (phoneLabel.getTranslateY() == 0) {
                    animateLabelUp(phoneLabel);
                }

                phoneTextField.requestFocus();
                phoneTextField.positionCaret(phoneTextField.getText().length());
            }
        });
    }

    private void loadCountries() {
        List<Country> countries = new ArrayList<>();
        for (Map.Entry<String, String> entry : COUNTRY_CODES.entrySet()) {
            countries.add(new Country(entry.getKey(), entry.getValue()));
        }
        countries.sort(Comparator.comparing(Country::name));
        countryComboBox.getItems().addAll(countries);
    }

    private void setupFloatingLabel(Control control, Label label) {
        control.focusedProperty().addListener((obs, oldVal, isFocused) -> {
            if (isFocused) {
                animateLabelUp(label);
            } else {
                boolean isEmpty = (control instanceof TextField) ? ((TextField) control).getText().isEmpty() :
                        ((ComboBox<?>) control).getValue() == null;
                if (isEmpty) {
                    animateLabelDown(label);
                }
            }
        });
    }

    private void animateLabelUp(Label label) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(200), label);
        tt.setToY(-28);
        ScaleTransition st = new ScaleTransition(Duration.millis(200), label);
        st.setToX(0.9);
        st.setToY(0.9);
        tt.play();
        st.play();
    }

    private void animateLabelDown(Label label) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(200), label);
        tt.setToY(0);
        ScaleTransition st = new ScaleTransition(Duration.millis(200), label);
        st.setToX(1.0);
        st.setToY(1.0);
        tt.play();
        st.play();
    }

    @FXML
    void handleSignUpButtonAction(ActionEvent event) throws IOException {
        Country selectedCountry = countryComboBox.getValue();
        String phoneNumber = phoneTextField.getText().trim();

        if (selectedCountry == null || phoneNumber.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please select a country and enter your phone number.");
            return;
        }

        RegistrationSession.setPhoneInfo(selectedCountry.name(), selectedCountry.code(), phoneNumber);

        System.out.println("Navigating to Profile page...");
        switchScene(event, "Profile.fxml");
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void handleLoginLinkAction(ActionEvent event) throws IOException {
        System.out.println("Navigating to Login page...");
        switchScene(event, "Login.fxml");
    }

    private void switchScene(ActionEvent event, String fxmlFile) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxmlFile)));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}