package api;

import core.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Common base for all API clients, like BasePage for pages. Every request gets the base URL
 *  JSON headers and the Allure filter. Clients return for the raw Response; assertions stay in the steps
 */

public abstract class ApiClient {

    /** A new request with the settings every call needs. Built per call, so threads never share one */
    protected RequestSpecification request() {
        return RestAssured.given()
                .baseUri(ConfigReader.get("api.base.url"))
                .contentType(ContentType.JSON)
                // without this header the API answers validation errors with a 302 redirect instead of 422 JSON
                .accept(ContentType.JSON)
                .filter(new AllureRestAssured());
    }

    protected RequestSpecification authorizedRequest(String token) {
        return request().auth().oauth2(token);
    }

}
