package com.example.cucumber;

import com.example.workload.WorkloadMessageSender;
import io.cucumber.java.Before;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class Hooks {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private WorkloadMessageSender workloadMessageSender;

    @Before
    public void resetState() {
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY FALSE");
        for (String table : new String[]{"trainee_trainer", "trainings", "trainees", "trainers", "users", "training_types"}) {
            jdbcTemplate.execute("TRUNCATE TABLE " + table);
        }
        jdbcTemplate.execute("SET REFERENTIAL_INTEGRITY TRUE");
        Mockito.reset(workloadMessageSender);
    }
}
