package com.example.langchain.services.integration;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UasOperationRepository extends JpaRepository<UasOperation, Long> {
    Optional<UasOperation> findByNameContainsIgnoreCase(String name);
}
