package cs151.project3.app;
// Kevin Tran

/*
This class is ued for the Login screen, where users login to their game account.
 */
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

// Import for AuthServce.java
import cs151.project3.manager.service.AuthService;

public class LoginView {

    private VBox root;

    public LoginView(SceneRouter router) {

        Label title = new Label("Login");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");


        Button loginBtn = new Button("Log In");
        Button createBtn = new Button("Create Account");

        loginBtn.setDefaultButton(true);
        usernameField.setOnAction(e -> loginBtn.fire());
        passwordField.setOnAction(e -> loginBtn.fire());

        loginBtn.setOnAction(e -> {
            boolean ok = AuthService.login(
                    usernameField.getText(),
                    passwordField.getText()
            );

            if (ok) router.onLoginSuccess(usernameField.getText()); // get username text
        });

        createBtn.setOnAction(e -> {
            AuthService.createAccount(
                    usernameField.getText(),
                    passwordField.getText()
            );
        });

        root = new VBox(10, title, usernameField, passwordField, loginBtn, createBtn);
        root.setAlignment(Pos.CENTER);
    }

    public VBox getRoot() {
        return root;
    }
}



