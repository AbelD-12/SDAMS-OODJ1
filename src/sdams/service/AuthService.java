package sdams.service;

import sdams.model.User;
import sdams.util.InvalidInputException;
import sdams.util.PasswordUtil;

public class AuthService {

    private final UserService userService;

    public AuthService() {
        this.userService = new UserService();
    }

    public User login(String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Username cannot be empty."
            );
        }

        if (password == null || password.isEmpty()) {
            throw new InvalidInputException(
                    "Password cannot be empty."
            );
        }

        User user =
                userService.findByUsername(username);

        if (user == null) {
            throw new InvalidInputException(
                    "Invalid username or password."
            );
        }

        String storedPassword =
                user.getPassword();

        boolean validPassword;

        /*
         * New users have hashed passwords.
         */
        if (PasswordUtil.isHashed(storedPassword)) {

            validPassword =
                    PasswordUtil.verifyPassword(
                            password,
                            storedPassword
                    );

        } else {

            /*
             * Existing users may still have
             * plaintext passwords.
             *
             * If the old password is correct,
             * automatically upgrade it to a
             * secure PBKDF2 hash.
             */
            validPassword =
                    storedPassword.equals(password);

            if (validPassword) {

                user.setPassword(
                        PasswordUtil.hashPassword(password)
                );

                userService.update(user);
            }
        }

        if (!validPassword) {

            throw new InvalidInputException(
                    "Invalid username or password."
            );
        }

        return user;
    }
}
