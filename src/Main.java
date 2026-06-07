import model.User;
import service.AuthService;

public class Main {

    public static void main(String[] args) {

        AuthService auth =
                new AuthService();

        User user =
                new User(
                        "John Doe",
                        "john123",
                        "john@gmail.com",
                        "9876543210",
                        "Password@123"
                );

        boolean registered =
                auth.register(user);

        if (registered) {
            System.out.println(
                    "Registration successful"
            );
        }

        boolean loggedIn =
                auth.login(
                        "john123",
                        "Password@123"
                );

        if (loggedIn) {
            System.out.println(
                    "Login successful"
            );
        } else {
            System.out.println(
                    "Invalid credentials"
            );
        }
    }
}