package ai.podcastle.api;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static org.hamcrest.Matchers.is;

public abstract class BaseAPIHelper {

    private final String serviceApiUrl;
    private final String authorizationHeaderValue;

    protected BaseAPIHelper(String serviceApiUrl, String authorizationHeaderValue) {
        this.serviceApiUrl = serviceApiUrl;
        this.authorizationHeaderValue = authorizationHeaderValue;
    }

    protected RequestSpecification getRequestSpecification() {
        return new RequestSpecBuilder()
                .setBaseUri(serviceApiUrl)
                .addHeader("Authorization", authorizationHeaderValue)
                .build();
    }

    protected static void assertResponseStatus(Response response, int expectedStatus) {
        response.then().assertThat().statusCode(is(expectedStatus));
    }
}

