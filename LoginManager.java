import java.util.Scanner;

public class LoginManager {
    private Admin admin;

    public LoginManager(DatabaseManager dbManager) {
        this.admin = new Admin(dbManager);
    }

    // Method to start the login process
    public boolean startLogin(Scanner scanner) {
        return admin.login(scanner);
    }
}
