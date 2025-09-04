package ai.podcastle.api;

import io.restassured.response.Response;

import static ai.podcastle.configuration.Configuration.getBaseUrl;

public class AmplitudeAPIClient extends BaseAPIHelper {
    private static final String baseUrl = getBaseUrl();

    public AmplitudeAPIClient(String apiKey) {
        super(baseUrl, apiKey);
    }

    public Response fetchExport(String startDate, String endDate) {
        String url = String.format(baseUrl + "/export?start=%s&end=%s", startDate, endDate);

        Response response = io.restassured.RestAssured.given()
                .relaxedHTTPSValidation()
                .spec(getRequestSpecification())
                .get(url);

        assertResponseStatus(response, 200);
        return response;
    }
}
