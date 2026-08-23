package com.example.workloadmicroservice.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "trainer_workloads")
@CompoundIndex(name = "name_idx", def = "{'firstName':1, 'lastName':1}")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadDocument {
    @Id
    private String userName;
    private String firstName;
    private String lastName;
    private Boolean active;
    private List<YearSummary> years;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class YearSummary {
        int year;
        List<MonthSummary> months;
    }
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthSummary {
        int month;
        long summaryDuration;
    }
}
