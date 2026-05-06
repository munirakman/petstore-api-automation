package base;

import config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaseService {

    private static final Logger log = LoggerFactory.getLogger(BaseService.class);
    protected static RequestSpecification requestSpec;

    static {
        setUp();
    }

    private static void setUp() {
        log.info("Initializing BaseService with base URL: {}", Config.getBaseUrl());

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(Config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();

        log.info("BaseService initialized.");
    }

    public static RequestSpecification getRequestSpec() {
        return RestAssured.given().spec(requestSpec);
    }

    /**
     * Executes a REST Assured request and returns an ApiResponse.
     * Catches the Groovy-level HttpResponseException thrown on 4xx/5xx
     * and converts it to an ApiResponse with the correct status code.
     */
    public static ApiResponse execute(RestAssuredCall call) {
        try {
            Response response = call.execute();
            return new ApiResponse(response.getStatusCode(), response.getBody().asString());
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            int statusCode = parseStatusCode(msg);
            log.warn("HTTP {}  caught from Groovy layer: {}", statusCode, msg);
            return new ApiResponse(statusCode, msg);
        }
    }

    private static int parseStatusCode(String message) {
        // HttpResponseException message format: "status code: 404, reason phrase: Not Found"
        if (message.contains("status code:")) {
            try {
                String after = message.substring(message.indexOf("status code:") + 12).trim();
                String codeStr = after.split("[,\\s]")[0].trim();
                return Integer.parseInt(codeStr);
            } catch (Exception ignored) {}
        }
        if (message.contains("404")) return 404;
        if (message.contains("400")) return 400;
        if (message.contains("405")) return 405;
        if (message.contains("422")) return 422;
        if (message.contains("500")) return 500;
        return 0;
    }

    @FunctionalInterface
    public interface RestAssuredCall {
        Response execute();
    }
}
