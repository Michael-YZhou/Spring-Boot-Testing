package com.appsdeveloperblog.tutorials.junit.ui.controllers;

import java.util.List;

import com.appsdeveloperblog.tutorials.junit.ui.response.UserRest;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@TestPropertySource(locations = "classpath:application-test.properties",
//        properties = {"server.port=8081"})
public class UsersControllerIntegrationTest {

    // prints the port number loaded from properties file
    @Value("${server.port}")
    private int serverPort;

    // prints the actual port number used by the application
    @LocalServerPort
    private int localServerPort;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    public void loadContext() {
        System.out.println("Server Port: " + serverPort);
        System.out.println("Random Server Port: " + localServerPort);
    }

    @Test
    @DisplayName("User can be created")
    public void testCreateUser_whenUserDetailIsProvided_thenReturnCreatedUserDetail() throws JSONException {
        // Arrange
        JSONObject requestParams = new JSONObject();
        requestParams.put("firstName", "John");
        requestParams.put("lastName", "Doe");
        requestParams.put("email", "test@test.com");
        requestParams.put("password", "test1234");
        requestParams.put("repeatPassword", "test1234");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        HttpEntity<String> requestEntity = new HttpEntity<>(requestParams.toString(), headers);

        // Act
        ResponseEntity<UserRest> createUserResponseEntity = testRestTemplate.postForEntity("/users",
                requestEntity,
                UserRest.class);
        UserRest createUserResponseBody = createUserResponseEntity.getBody();

        // Assert
        assertEquals(HttpStatus.OK, createUserResponseEntity.getStatusCode());
        assertNotNull(createUserResponseBody);
        assertEquals(requestParams.getString("firstName"),
                createUserResponseBody.getFirstName(),
                "Returned user name seems to be incorrect");
        assertEquals(requestParams.getString("lastName"),
                createUserResponseBody.getLastName(),
                "Returned user name seems to be incorrect");
        assertEquals(requestParams.getString("email"),
                createUserResponseBody.getEmail(),
                "Returned user name seems to be incorrect");
        assertFalse(createUserResponseBody.getUserId().isEmpty(),
                "User ID should not be empty");
    }

    @Test
    @DisplayName("Missing authentication returns 403")
    public void testGetUsers_whenMisingJWT_returns403() {
        // Arrange
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");

        HttpEntity requestEntity = new HttpEntity(null,  headers);

        // Act
        ResponseEntity<List<UserRest>> responseEntity = testRestTemplate.exchange("/users",
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<List<UserRest>>() {});

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, responseEntity.getStatusCode());
    }

}
