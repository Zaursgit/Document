package com.zaurdadasov.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.zaurdadasov.document.LogDocument;
import com.zaurdadasov.model.Document;
import com.zaurdadasov.model.Person;
import com.zaurdadasov.repository.DocumentRepository;
import com.zaurdadasov.repository.PersonRepository;

import dto.JobSearchResponse;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class DocumentService {

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private DocumentRepository documentRepository;

	@Autowired
	private PersonRepository personRepository;

	public String generateDocument(Person request) {

		Person person = new Person();
		person.setName(request.getName());
		person.setSurname(request.getSurname());
		person.setPhoneNumber(request.getPhoneNumber());
		Document dbDocument = new Document();
		dbDocument.setPerson(person);
		dbDocument.setSkilss(request.getDocument().get(0).getSkilss());

		List<Document> documents = new ArrayList<>();
		documents.add(dbDocument);

		person.setDocument(documents);

		documentRepository.save(dbDocument);

		personRepository.save(person);

		try {
			writeLog("Info", "DocumentService", "Generating document for " + request.getName());

			InputStream template = getClass().getClassLoader().getResourceAsStream("template/cv.docx");

			XWPFDocument document = new XWPFDocument(template);

			for (XWPFParagraph p : document.getParagraphs()) {
				String text = p.getText().replace("${name}", person.getName())
						.replace("${surname}", person.getSurname()).replace("${phone}", person.getPhoneNumber());

				replaceParagraphText(p, text);
			}

			List<XWPFParagraph> paragraphs = document.getParagraphs();

			for (int i = 0; i < paragraphs.size(); i++) {
				XWPFParagraph p = paragraphs.get(i);

				if (p.getText().contains("SKILLS")) {
					int insertPosition = i + 1; // SKILLS paragraph-dan sonra

					for (String skill : request.getDocument().get(0).getSkilss()) {
						XWPFParagraph skillParagraph = document
								.insertNewParagraph(paragraphs.get(insertPosition).getCTP().newCursor());
						XWPFRun run = skillParagraph.createRun();
						run.setText(". " + skill);
						insertPosition++; // növbəti skill üçün paragraph sonrası
					}
					break; // bütün skills əlavə olundu, dövrü dayandır
				}
			}

			ByteArrayOutputStream out = new ByteArrayOutputStream();

			document.write(out);
			Files.write(Paths.get("mycv.docx"), out.toByteArray(), StandardOpenOption.CREATE);

			writeLog("INFO", "DocumentService", "Document generated successfully for " + request.getName());

			InputStream newTemplate = Files.newInputStream(Paths.get("mycv.docx"));
			XWPFDocument newDocument = new XWPFDocument(newTemplate);
			StringBuilder sb = new StringBuilder();
			for (XWPFParagraph p : newDocument.getParagraphs()) {
				sb.append(p.getText()).append("\n");

			}

			return sb.toString();

		}

		catch (

		Exception e) {
			writeLog("Error", "DocumentService", "Error generating document " + e.getMessage());
			throw new RuntimeException(e);
		}

	}

	private void replaceParagraphText(XWPFParagraph paragraph, String newText) {
		for (int i = paragraph.getRuns().size() - 1; i >= 0; i--) {
			paragraph.removeRun(i);

		}
		paragraph.createRun().setText(newText);

	}

	private void writeLog(String level, String logger, String message) {
		LogDocument logDocument = new LogDocument();
		logDocument.setLevel(level);
		logDocument.setLogger(logger);
		logDocument.setMessage(message);
		logDocument.setTimeStamp(System.currentTimeMillis());

		mongoTemplate.save(logDocument, "application_log");

	}

	public JobSearchResponse jobSearch(Long id) {
		Optional<Document> optDoc = documentRepository.findById(id);
		if (optDoc.isEmpty()) {
			return null;
		}
		Document document = optDoc.get();

		List<String> jobLinks = new ArrayList<>();

		for (String skill : document.getSkilss()) {
			String url1 = "https://boss.az/vacancies?search=" + URLEncoder.encode(skill, StandardCharsets.UTF_8);
			jobLinks.add(url1);

			String url2 = "https://jobsearch.az/jobs?query=" + URLEncoder.encode(skill, StandardCharsets.UTF_8);
			jobLinks.add(url2);
		}

		JobSearchResponse jobSearchResponse = new JobSearchResponse(document.getPerson(),jobLinks);
	
		

		return jobSearchResponse;
	}

}
