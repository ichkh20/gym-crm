package com.example.workloadmicroservice.cucumber;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.data.mongodb.uri=mongodb://localhost:27017/workload_cucumber",
        "spring.data.mongodb.auto-index-creation=true",
        "spring.activemq.broker-url=vm://workload-cucumber?broker.persistent=false&broker.useJmx=false",
        "spring.jms.listener.auto-startup=true",
        "spring.jms.template.receive-timeout=1500",
        "eureka.client.enabled=false"
})
public class CucumberSpringConfiguration {
}
