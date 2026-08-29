package com.example.workloadmicroservice.cucumber;

import com.example.workloadmicroservice.document.WorkloadDocument;
import com.example.workloadmicroservice.repository.WorkloadRepository;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class WorkloadApiSteps {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Autowired
    private CucumberWorld world;
    @Autowired
    private TokenSupport tokenSupport;
    @Autowired
    private WorkloadRepository workloadRepository;
    @Value("${local.server.port}")
    private int port;

    @Given("a recorded workload of {int} minutes for trainer {string} in {int}-{int}")
    public void aRecordedWorkload(int minutes, String username, int year, int month) {
        WorkloadDocument.MonthSummary monthSummary = new WorkloadDocument.MonthSummary(month, minutes);
        WorkloadDocument.YearSummary yearSummary =
                new WorkloadDocument.YearSummary(year, new ArrayList<>(List.of(monthSummary)));
        workloadRepository.save(new WorkloadDocument(
                username, "Anna", "Smith", true, new ArrayList<>(List.of(yearSummary))));
    }

    @Given("a valid token for {string}")
    public void aValidTokenFor(String username) {
        world.setToken(tokenSupport.token(username));
    }

    @Given("no authentication token")
    public void noAuthenticationToken() {
        world.setToken(null);
    }

    @When("the summary for {string} is requested")
    public void theSummaryIsRequested(String username) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/workload/" + username))
                .GET();
        if (world.getToken() != null) {
            request.header("Authorization", "Bearer " + world.getToken());
        }
        HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
        world.setStatus(response.statusCode());
        world.setBody(response.body());
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        assertEquals(status, world.getStatus());
    }

    @Then("the summary reports {int} minutes for {int}-{int}")
    public void theSummaryReports(int minutes, int year, int month) {
        String body = world.getBody();
        assertEquals(year, (int) JsonPath.read(body, "$.years[0].year"));
        assertEquals(month, (int) JsonPath.read(body, "$.years[0].months[0].month"));
        assertEquals(minutes, (int) JsonPath.read(body, "$.years[0].months[0].summaryDuration"));
    }
}
