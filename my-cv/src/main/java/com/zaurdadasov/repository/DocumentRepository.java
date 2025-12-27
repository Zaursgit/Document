package com.zaurdadasov.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.zaurdadasov.model.Document;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

}
