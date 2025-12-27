package com.zaurdadasov.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaurdadasov.model.Person;
import com.zaurdadasov.service.DocumentService;

import dto.JobSearchResponse;

@RestController
@RequestMapping("/rest/api")
public class DocumentController {

	@Autowired
	private DocumentService service;

	@PostMapping("/document")
	public ResponseEntity<String> generateDocument(@RequestBody Person request) throws IOException {

		String file = service.generateDocument(request);

		return ResponseEntity.ok(file);
	}

	@GetMapping("/{id}")
	public JobSearchResponse jobSearch(@PathVariable Long id) {
		JobSearchResponse jobSearch = service.jobSearch(id);

		return jobSearch;
	}

}
