package services;

import base.ApiResponse;
import base.BaseService;
import models.Pet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PetService extends BaseService {

    private static final Logger log = LoggerFactory.getLogger(PetService.class);
    private static final String PET_ENDPOINT = "/pet";

    public static ApiResponse addPet(Pet pet) {
        log.info("Adding pet: {}", pet);
        return execute(() -> getRequestSpec().body(pet).post(PET_ENDPOINT));
    }

    public static ApiResponse getPetById(long petId) {
        log.info("Getting pet by ID: {}", petId);
        return execute(() -> getRequestSpec().pathParam("petId", petId).get(PET_ENDPOINT + "/{petId}"));
    }

    public static ApiResponse getPetsByStatus(String status) {
        log.info("Getting pets by status: {}", status);
        return execute(() -> getRequestSpec().queryParam("status", status).get(PET_ENDPOINT + "/findByStatus"));
    }

    public static ApiResponse updatePet(Pet pet) {
        log.info("Updating pet: {}", pet);
        return execute(() -> getRequestSpec().body(pet).put(PET_ENDPOINT));
    }

    public static ApiResponse updatePetWithFormData(long petId, String name, String status) {
        log.info("Updating pet with form data. ID: {}, Name: {}, Status: {}", petId, name, status);
        return execute(() -> getRequestSpec()
                .contentType("application/x-www-form-urlencoded")
                .formParam("name", name)
                .formParam("status", status)
                .pathParam("petId", petId)
                .post(PET_ENDPOINT + "/{petId}"));
    }

    public static ApiResponse deletePet(long petId) {
        log.info("Deleting pet with ID: {}", petId);
        return execute(() -> getRequestSpec().pathParam("petId", petId).delete(PET_ENDPOINT + "/{petId}"));
    }
}
