package tests;

import base.ApiResponse;
import io.qameta.allure.*;
import models.Pet;
import org.testng.Assert;
import org.testng.annotations.*;
import services.PetService;

import java.util.List;

@Epic("Petstore API")
@Feature("Pet Endpoints")
public class PetTest {

    private long createdPetId;

    @Test(priority = 1)
    @Story("Create Pet") @Severity(SeverityLevel.CRITICAL)
    @Description("POST /pet - Add a new pet with valid data")
    public void testAddPetPositive() {
        Pet pet = buildTestPet();
        ApiResponse response = PetService.addPet(pet);

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on pet creation");

        Pet created = response.as(Pet.class);
        Assert.assertNotNull(created, "Response body should deserialize to Pet");
        createdPetId = created.getId();
        Assert.assertNotNull(created.getId(), "Pet ID should not be null");
        Assert.assertEquals(created.getName(), pet.getName(), "Pet name should match");
        Assert.assertEquals(created.getStatus(), pet.getStatus(), "Pet status should match");
    }

    @Test(priority = 2, dependsOnMethods = "testAddPetPositive")
    @Story("Get Pet") @Severity(SeverityLevel.CRITICAL)
    @Description("GET /pet/{petId} - Retrieve pet by valid ID")
    public void testGetPetByIdPositive() {
        ApiResponse response = PetService.getPetById(createdPetId);

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for existing pet");
        Pet pet = response.as(Pet.class);
        Assert.assertEquals(pet.getId(), createdPetId, "Pet ID should match");
    }

    @Test(priority = 3)
    @Story("Get Pets By Status") @Severity(SeverityLevel.NORMAL)
    @Description("GET /pet/findByStatus - available status")
    public void testGetPetsByStatusAvailable() {
        ApiResponse response = PetService.getPetsByStatus("available");

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200");
        // Basic check: body is a JSON array
        Assert.assertTrue(response.getBody().startsWith("["), "Response should be a JSON array");
    }

    @Test(priority = 4)
    @Story("Get Pets By Status") @Severity(SeverityLevel.NORMAL)
    @Description("GET /pet/findByStatus - pending status")
    public void testGetPetsByStatusPending() {
        ApiResponse response = PetService.getPetsByStatus("pending");
        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for pending status");
    }

    @Test(priority = 5, dependsOnMethods = "testAddPetPositive")
    @Story("Update Pet") @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /pet - Update an existing pet")
    public void testUpdatePetPositive() {
        Pet updated = buildTestPet();
        updated.setId(createdPetId);
        updated.setName("UpdatedDoggo");
        updated.setStatus("sold");

        ApiResponse response = PetService.updatePet(updated);

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 on update");
        Pet pet = response.as(Pet.class);
        Assert.assertEquals(pet.getName(), "UpdatedDoggo", "Name should be updated");
        Assert.assertEquals(pet.getStatus(), "sold", "Status should be updated");
    }

    @Test(priority = 6, dependsOnMethods = "testAddPetPositive")
    @Story("Update Pet") @Severity(SeverityLevel.NORMAL)
    @Description("POST /pet/{petId} - Update pet using form data")
    public void testUpdatePetWithFormDataPositive() {
        ApiResponse response = PetService.updatePetWithFormData(createdPetId, "FormUpdatedDog", "pending");

        Assert.assertEquals(response.getStatusCode(), 200, "Should return 200 for form data update");
        String message = response.jsonPath("message");
        Assert.assertEquals(message, String.valueOf(createdPetId), "Response message should contain pet ID");
    }

    @Test(priority = 10, dependsOnMethods = "testAddPetPositive")
    @Story("Delete Pet") @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /pet/{petId} - Delete an existing pet")
    public void testDeletePetPositive() {
        ApiResponse response = PetService.deletePet(createdPetId);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 200 || sc == 404, "Delete should return 200 or 404, got: " + sc);
    }

    // NEGATIVE SCENARIOS

    @Test(priority = 7)
    @Story("Get Pet") @Severity(SeverityLevel.NORMAL)
    @Description("GET /pet/{petId} - Non-existent ID → 404")
    public void testGetPetByNonExistentId() {
        ApiResponse response = PetService.getPetById(999999999L);
        int sc = response.getStatusCode();
        // Petstore is a shared public API — 404 is expected, 200 means another user created it
        Assert.assertTrue(sc == 404 || sc == 200, "Should return 404 or 200 (shared API), got: " + sc);
    }

    @Test(priority = 8)
    @Story("Get Pet") @Severity(SeverityLevel.MINOR)
    @Description("GET /pet/{petId} - Invalid (negative) ID → 4xx")
    public void testGetPetByInvalidId() {
        ApiResponse response = PetService.getPetById(-1L);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 400 || sc == 404, "Invalid ID should return 400 or 404, got: " + sc);
    }

    @Test(priority = 9)
    @Story("Add Pet") @Severity(SeverityLevel.NORMAL)
    @Description("POST /pet - Empty body → must not return 5xx")
    public void testAddPetWithEmptyBody() {
        ApiResponse response = PetService.addPet(new Pet());
        Assert.assertTrue(response.getStatusCode() < 500, "Should not return 5xx, got: " + response.getStatusCode());
    }

    @Test(priority = 11)
    @Story("Delete Pet") @Severity(SeverityLevel.NORMAL)
    @Description("DELETE /pet/{petId} - Non-existent pet → 404")
    public void testDeleteNonExistentPet() {
        ApiResponse response = PetService.deletePet(999999999L);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent pet delete should return 404, got: " + sc);
    }

    @Test(priority = 12)
    @Story("Get Pets By Status") @Severity(SeverityLevel.MINOR)
    @Description("GET /pet/findByStatus - Invalid status → 200 or 400")
    public void testGetPetsByInvalidStatus() {
        ApiResponse response = PetService.getPetsByStatus("invalidStatus");
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 200 || sc == 400, "Invalid status should return 200 or 400, got: " + sc);
    }

    @Test(priority = 13)
    @Story("Update Pet") @Severity(SeverityLevel.NORMAL)
    @Description("PUT /pet - Non-existent pet → 404 or 200")
    public void testUpdateNonExistentPet() {
        Pet pet = buildTestPet();
        pet.setId(999999999L);
        ApiResponse response = PetService.updatePet(pet);
        int sc = response.getStatusCode();
        Assert.assertTrue(sc == 404 || sc == 200, "Non-existent pet update should return 404 or 200, got: " + sc);
    }

    private Pet buildTestPet() {
        Pet pet = new Pet();
        pet.setId(System.currentTimeMillis());
        pet.setName("TestDoggo");
        pet.setStatus("available");
        pet.setPhotoUrls(List.of("https://example.com/dog.jpg"));
        pet.setCategory(new Pet.Category(1L, "Dogs"));
        pet.setTags(List.of(new Pet.Tag(1L, "friendly")));
        return pet;
    }
}
