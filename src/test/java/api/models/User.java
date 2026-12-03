package api.models;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/** A customer as the API expects it on register. Java names are camelCase,
 * JSON names snake_case (firstName becomes first_name) thanks to @JsonNaming
 */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record User(String firstName, String lastNAme, String dob, String phone,
                   String email, String password, Address address) {
}
