package com.example.workloadmicroservice.cucumber;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class CucumberWorld {
    private String token;
    private int status;
    private String body;
}
