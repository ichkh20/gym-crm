package com.example.cucumber;

import com.example.entity.Trainer;
import com.example.workload.ActionType;
import com.example.workload.WorkloadMessageSender;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

public class GymCrmSteps {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private WorkloadMessageSender workloadMessageSender;
    @Value("${local.server.port}")
    private int port;

    private int status;
    private String body;
    private String username;
    private String password;
    private String token;
    private String trainerUsername;

    private void post(String path, String json, String bearer) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (bearer != null) {
            request.header("Authorization", "Bearer " + bearer);
        }
        HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
        status = response.statusCode();
        body = response.body();
    }

    private void get(String path, String bearer) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path)).GET();
        if (bearer != null) {
            request.header("Authorization", "Bearer " + bearer);
        }
        HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
        status = response.statusCode();
        body = response.body();
    }

    @When("a trainee {string} {string} registers")
    public void aTraineeRegisters(String firstName, String lastName) throws Exception {
        post("/api/trainees", "{\"firstName\":\"" + firstName + "\",\"lastName\":\"" + lastName + "\"}", null);
        if (status == 201) {
            username = JsonPath.read(body, "$.username");
            password = JsonPath.read(body, "$.password");
        }
    }

    @When("a trainee registers with a blank first name")
    public void aTraineeRegistersWithBlankFirstName() throws Exception {
        post("/api/trainees", "{\"firstName\":\"\",\"lastName\":\"Doe\"}", null);
    }

    @Given("a registered trainee {string} {string}")
    public void aRegisteredTrainee(String firstName, String lastName) throws Exception {
        aTraineeRegisters(firstName, lastName);
    }

    @When("logging in with the generated credentials")
    public void loggingInWithGeneratedCredentials() throws Exception {
        post("/api/login", "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}", null);
        if (status == 200) {
            token = JsonPath.read(body, "$.token");
        }
    }

    @When("logging in with a wrong password")
    public void loggingInWithWrongPassword() throws Exception {
        post("/api/login", "{\"username\":\"" + username + "\",\"password\":\"WRONG\"}", null);
    }

    @When("requesting the trainee profile with the token")
    public void requestingProfileWithToken() throws Exception {
        get("/api/trainees/" + username, token);
    }

    @When("requesting the trainee profile without a token")
    public void requestingProfileWithoutToken() throws Exception {
        get("/api/trainees/" + username, null);
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expected) {
        assertEquals(expected, status);
    }

    @Then("registration returns a username and password")
    public void registrationReturnsCredentials() {
        assertNotNull(username);
        assertFalse(username.isBlank());
        assertNotNull(password);
        assertFalse(password.isBlank());
    }

    @Then("a token is issued")
    public void aTokenIsIssued() {
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Given("a training type {string} exists")
    public void aTrainingTypeExists(String typeName) {
        jdbcTemplate.update("INSERT INTO training_types (id, typeName) VALUES (1, ?)", typeName);
    }

    @Given("a registered trainer {string} {string} specializing in training type {int}")
    public void aRegisteredTrainer(String firstName, String lastName, int specialization) throws Exception {
        post("/api/trainers", "{\"firstName\":\"" + firstName + "\",\"lastName\":\"" + lastName
                + "\",\"specialization\":" + specialization + "}", null);
        trainerUsername = JsonPath.read(body, "$.username");
    }

    @When("a training {string} on {string} for {int} minutes is added")
    public void aTrainingIsAdded(String name, String date, int duration) throws Exception {
        post("/api/trainings", "{\"traineeUsername\":\"" + username + "\",\"trainerUsername\":\"" + trainerUsername
                + "\",\"trainingName\":\"" + name + "\",\"trainingDate\":\"" + date
                + "\",\"duration\":" + duration + "}", token);
    }

    @Then("a workload ADD event is published for the trainer")
    public void aWorkloadAddEventIsPublished() {
        verify(workloadMessageSender).send(any(Trainer.class), any(), anyLong(), eq(ActionType.ADD));
    }
}
