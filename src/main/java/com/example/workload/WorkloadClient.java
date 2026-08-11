package com.example.workload;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "workload-microservice", path = "/api/workload")
public interface WorkloadClient {

    @PostMapping
    void updateWorkload(@RequestBody WorkloadRequest request,
                        @RequestHeader("Authorization") String authorization,
                        @RequestHeader("X-Transaction-Id") String transactionId);
}
