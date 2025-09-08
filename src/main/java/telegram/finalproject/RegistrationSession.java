package telegram.finalproject;


public class RegistrationSession {

    private static String country;
    private static String countryCode;
    private static String phoneNumber;
    private static String firstName;
    private static String lastName;
    private static String profileImagePath;

    public static void setPhoneInfo(String country, String countryCode, String phoneNumber) {
        RegistrationSession.country = country;
        RegistrationSession.countryCode = countryCode;
        RegistrationSession.phoneNumber = phoneNumber;
    }

    public static void setProfileInfo(String firstName, String lastName, String profileImagePath) {
        RegistrationSession.firstName = firstName;
        RegistrationSession.lastName = lastName;
        RegistrationSession.profileImagePath = profileImagePath;
    }

    public static User buildUser(String username, String hashedPassword) {
        if (firstName == null || phoneNumber == null) {
            return null;
        }
        User user = new User(username, hashedPassword, firstName, lastName , country , countryCode);
        user.setCountry(country);
        user.setCountryPhoneCode(countryCode);
        user.setPhoneNumber(phoneNumber);
        user.setProfilePicturePath(profileImagePath);
        return user;
    }

    public static void clear() {
        country = null;
        countryCode = null;
        phoneNumber = null;
        firstName = null;
        lastName = null;
        profileImagePath = null;
    }
}

