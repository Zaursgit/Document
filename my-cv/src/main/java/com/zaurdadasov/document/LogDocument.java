package com.zaurdadasov.document;

import jakarta.persistence.Id;
import lombok.Data;


@Data
public class LogDocument {

	@Id
	private String id;
	
	private String level;
	
	private String logger;
	
	private String message;
	
	private long timeStamp;
	
	
}
