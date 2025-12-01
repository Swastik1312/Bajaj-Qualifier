package com.bajaj.task;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class BajajTaskApplication {

	public static void main(String[] args) {
		SpringApplication.run(BajajTaskApplication.class, args);
	}

	@Bean
	public RestTemplate restTemplate(RestTemplateBuilder builder) {
		return builder.build();
	}
}

@Component
class TaskRunner implements CommandLineRunner {

	private final RestTemplate restTemplate;
	private static final String MY_NAME = "Swastik Sharma";
	private static final String MY_REG_NO = "22BCE2117";
	private static final String MY_EMAIL = "swastiksharma.1302@gmail.com";
	private static final String GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
	private static final String SUBMIT_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

	public TaskRunner(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	@Override
	public void run(String... args) {
		try {
			GenerationRequest reqBody = new GenerationRequest(MY_NAME, MY_REG_NO, MY_EMAIL);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			HttpEntity<GenerationRequest> requestEntity = new HttpEntity<>(reqBody, headers);

			ResponseEntity<GenerationResponse> response = restTemplate.postForEntity(GENERATE_URL, requestEntity, GenerationResponse.class);
			GenerationResponse respBody = response.getBody();

			if (respBody != null) {
				String numericPart = MY_REG_NO.replaceAll("[^0-9]", "");
				long regNumber = Long.parseLong(numericPart);
				String solutionQuery;

				if (regNumber % 2 != 0) {
					// ODD CASE (Ends in 7)
					System.out.println(">>> RegNo " + MY_REG_NO + " is ODD. Solving Question 1.");

					// USE THREE QUOTES (""") FOR MULTI-LINE SQL
					solutionQuery = """
                        SELECT 
                            T.DEPARTMENT_NAME, 
                            T.SALARY, 
                            T.EMPLOYEE_NAME, 
                            T.AGE 
                        FROM (
                            SELECT 
                                d.DEPARTMENT_NAME, 
                                SUM(p.AMOUNT) AS SALARY, 
                                CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, 
                                TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, 
                                RANK() OVER (PARTITION BY d.DEPARTMENT_ID ORDER BY SUM(p.AMOUNT) DESC) as rnk
                            FROM EMPLOYEE e
                            JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                            JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID
                            WHERE DAY(p.PAYMENT_TIME) != 1
                            GROUP BY e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, d.DEPARTMENT_ID, d.DEPARTMENT_NAME
                        ) T 
                        WHERE T.rnk = 1;
                        """;

				} else {
					// EVEN CASE
					System.out.println(">>> RegNo " + MY_REG_NO + " is EVEN. Solving Question 2.");
					solutionQuery = "SELECT count(*) FROM patients;";
				}

				HttpHeaders authHeaders = new HttpHeaders();
				authHeaders.setContentType(MediaType.APPLICATION_JSON);
				authHeaders.set("Authorization", respBody.getAccessToken());

				SubmissionRequest subReq = new SubmissionRequest(solutionQuery);
				HttpEntity<SubmissionRequest> subEntity = new HttpEntity<>(subReq, authHeaders);

				ResponseEntity<String> finalResponse = restTemplate.postForEntity(SUBMIT_URL, subEntity, String.class);
				System.out.println(finalResponse.getBody());
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}

class GenerationRequest {
	private String name;
	private String regNo;
	private String email;

	public GenerationRequest(String name, String regNo, String email) {
		this.name = name;
		this.regNo = regNo;
		this.email = email;
	}
	public String getName() { return name; }
	public String getRegNo() { return regNo; }
	public String getEmail() { return email; }
}

class GenerationResponse {
	private String webhookUrl;
	private String accessToken;

	public String getWebhookUrl() { return webhookUrl; }
	public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }
	public String getAccessToken() { return accessToken; }
	public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
}

class SubmissionRequest {
	private String finalQuery;

	public SubmissionRequest(String finalQuery) {
		this.finalQuery = finalQuery;
	}
	public String getFinalQuery() { return finalQuery; }
}