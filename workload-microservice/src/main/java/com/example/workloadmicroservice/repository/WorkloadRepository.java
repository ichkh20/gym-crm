package com.example.workloadmicroservice.repository;

import com.example.workloadmicroservice.document.WorkloadDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkloadRepository extends MongoRepository<WorkloadDocument, String> {
    List<WorkloadDocument> findByFirstNameAndLastName(String firstName, String lastName);
}
