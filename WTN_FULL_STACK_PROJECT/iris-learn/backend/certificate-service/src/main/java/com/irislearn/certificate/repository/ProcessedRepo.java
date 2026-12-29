package com.irislearn.certificate.repository;

import com.irislearn.certificate.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedRepo extends JpaRepository<ProcessedEvent, String> {}
