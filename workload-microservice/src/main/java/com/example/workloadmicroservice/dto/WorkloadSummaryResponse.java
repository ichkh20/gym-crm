package com.example.workloadmicroservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Month;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadSummaryResponse {
    private String userName;
    private String firstName;
    private String lastName;
    private Boolean active;
    private List<YearSummary> years;

    @Getter
    @AllArgsConstructor
    public static class YearSummary {
        private int year;
        private List<MonthSummary> months;
    }

    @Getter
    @AllArgsConstructor
    public static class MonthSummary {
        private Month month;
        private long summaryDuration;
    }
}
