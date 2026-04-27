package com.boaz.study.documentservice.repositories;

import com.boaz.study.documentservice.entities.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}