package com.smartsort;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
// @EnableScheduling
@EnableAsync
public class TidyFilesAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TidyFilesAiApplication.class, args);
	}

}