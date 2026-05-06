package services;

import base.ApiResponse;
import base.BaseService;
import models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserService extends BaseService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final String USER_ENDPOINT = "/user";

    public static ApiResponse createUser(User user) {
        log.info("Creating user: {}", user);
        return execute(() -> getRequestSpec().body(user).post(USER_ENDPOINT));
    }

    public static ApiResponse getUserByUsername(String username) {
        log.info("Getting user by username: {}", username);
        return execute(() -> getRequestSpec().pathParam("username", username).get(USER_ENDPOINT + "/{username}"));
    }

    public static ApiResponse loginUser(String username, String password) {
        log.info("Logging in user: {}", username);
        return execute(() -> getRequestSpec()
                .queryParam("username", username)
                .queryParam("password", password)
                .get(USER_ENDPOINT + "/login"));
    }

    public static ApiResponse logoutUser() {
        log.info("Logging out user");
        return execute(() -> getRequestSpec().get(USER_ENDPOINT + "/logout"));
    }

    public static ApiResponse updateUser(String username, User user) {
        log.info("Updating user: {}", username);
        return execute(() -> getRequestSpec().pathParam("username", username).body(user).put(USER_ENDPOINT + "/{username}"));
    }

    public static ApiResponse deleteUser(String username) {
        log.info("Deleting user: {}", username);
        return execute(() -> getRequestSpec().pathParam("username", username).delete(USER_ENDPOINT + "/{username}"));
    }
}
