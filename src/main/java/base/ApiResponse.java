package base;

/**
 * REST Assured's Groovy HTTPBuilder throws HttpResponseException on 4xx/5xx
 * before returning a Response object. This wrapper carries the status code
 * caught from that exception so tests can assert on it without crashing.
 */
public class ApiResponse {

    private final int statusCode;
    private final String body;

    public ApiResponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body != null ? body : "";
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }

    public <T> T as(Class<T> clazz) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(body, clazz);
        } catch (Exception e) {
            return null;
        }
    }

    public String jsonPath(String path) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(body);
            String[] parts = path.split("\\.");
            com.fasterxml.jackson.databind.JsonNode node = root;
            for (String part : parts) {
                node = node.get(part);
                if (node == null) return null;
            }
            return node.asText();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return "ApiResponse{statusCode=" + statusCode + ", body='" + body + "'}";
    }
}
