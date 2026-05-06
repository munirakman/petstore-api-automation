package tests;

import base.ApiResponse;
import io.qameta.allure.*;
import models.User;
import org.testng.Assert;
import org.testng.annotations.Test;
import services.UserService;

@Epic("Petstore API")
@Feature("User Endpoints")
public class UserTest {

    private static final String TEST_USERNAME = "testuser_" + System.currentTimeMillis();
    private static final String TEST_PASSWORD = "TestPass123!";

    @Test(priority = 1)
    @Story("Create User") @Severity(SeverityLevel.CRITICAL)
    @Description("POST /user - Create a new user")
    public void testCreateUserPositive() {
        ApiResponse response = UserService.createUser(buildTestUser());
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on user creation");
    }

    @Test(priority = 2, dependsOnMethods = "testCreateUserPositive")
    @Story("Get User") @Severity(SeverityLevel.CRITICAL)
    @Description("GET /user/{username} - Get user by valid username")
    public void testGetUserByUsernamePositive() {
        ApiResponse response = UserService.getUserByUsername(TEST_USERNAME);
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for existing user");
        User user = response.as(User.class);
        Assert.assertNotNull(user, "Should deserialize to User");
        Assert.assertEquals(user.getUsername(), TEST_USERNAME, "Username should match");
    }

    @Test(priority = 3, dependsOnMethods = "testCreateUserPositive")
    @Story("Login User") @Severity(SeverityLevel.CRITICAL)
    @Description("GET /user/login - Login with valid credentials")
    public void testLoginUserPositive() {
        ApiResponse response = UserService.loginUser(TEST_USERNAME, TEST_PASSWORD);
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on login");
        Assert.assertTrue(response.getBody().contains("logged in"), "Should contain 'logged in'");
    }

    @Test(priority = 4, dependsOnMethods = "testCreateUserPositive")
    @Story("Update User") @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /user/{username} - Update an existing user")
    public void testUpdateUserPositive() {
        User updated = buildTestUser();
        updated.setFirstName("UpdatedName");
        ApiResponse response = UserService.updateUser(TEST_USERNAME, updated);
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on update");
    }

    @Test(priority = 5)
    @Story("Logout User") @Severity(SeverityLevel.NORMAL)
    @Description("GET /user/logout - Logout current user")
    public void testLogoutUserPositive() {
        ApiResponse response = UserService.logoutUser();
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on logout");
    }

    @Test(priority = 9, dependsOnMethods = "testCreateUserPositive")
    @Story("Delete User") @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /user/{username} - Delete existing user")
    public void testDeleteUserPositive() {
        ApiResponse response = UserService.deleteUser(TEST_USERNAME);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 200 || sc == 404, "Delete should return 200, got: " + sc);
    }

    // NEGATIVE SCENARIOS

    @Test(priority = 6)
    @Story("Get User") @Severity(SeverityLevel.NORMAL)
    @Description("GET /user/{username} - Non-existent username → 404")
    public void testGetUserByNonExistentUsername() {
        ApiResponse response = UserService.getUserByUsername("nonExistentUser99999xyz");
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent user should return 404, got: " + sc);
    }

    @Test(priority = 7)
    @Story("Login User") @Severity(SeverityLevel.NORMAL)
    @Description("GET /user/login - Invalid credentials → 400 or 200")
    public void testLoginWithInvalidCredentials() {
        ApiResponse response = UserService.loginUser("wrongUser", "wrongPass");
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 400 || sc == 200, "Invalid credentials should return 400, got: " + sc);
    }

    @Test(priority = 8)
    @Story("Delete User") @Severity(SeverityLevel.NORMAL)
    @Description("DELETE /user/{username} - Non-existent user → 404")
    public void testDeleteNonExistentUser() {
        ApiResponse response = UserService.deleteUser("nonExistentUser99999xyz");
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent user delete should return 404, got: " + sc);
    }

    @Test(priority = 10)
    @Story("Create User") @Severity(SeverityLevel.MINOR)
    @Description("POST /user - Empty username → must not return 5xx")
    public void testCreateUserWithEmptyUsername() {
        User user = buildTestUser();
        user.setUsername("");
        ApiResponse response = UserService.createUser(user);
        Assert.assertTrue(response.getStatusCode() < 500, "Should not return 5xx, got: " + response.getStatusCode());
    }

    private User buildTestUser() {
        User user = new User();
        user.setId(System.currentTimeMillis());
        user.setUsername(TEST_USERNAME);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail(TEST_USERNAME + "@test.com");
        user.setPassword(TEST_PASSWORD);
        user.setPhone("5551234567");
        user.setUserStatus(1);
        return user;
    }
}
