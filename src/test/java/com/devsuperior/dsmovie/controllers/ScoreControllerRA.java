package com.devsuperior.dsmovie.controllers;

import com.devsuperior.dsmovie.tests.TokenUtil;
import io.restassured.http.ContentType;
import org.json.JSONException;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class ScoreControllerRA {

	private Long existingId, nonExistingId;
	private String adminToken, clientToken, invalidToken;
	private String adminUsername, adminPassword, clientUsername, clientPassword;

	Map<String, Object> putScoreInstance;

	@BeforeEach
	public void setUp() throws JSONException {
		baseURI = "http://localhost:8080";

		existingId = 1L;
		nonExistingId = 30L;

		adminUsername = "maria@gmail.com";
		adminPassword = "123456";
		clientUsername = "alex@gmail.com";
		clientPassword = "123456";

		clientToken = TokenUtil.obtainAccessToken(clientUsername, clientPassword);
		adminToken = TokenUtil.obtainAccessToken(adminUsername, adminPassword);
		invalidToken = adminToken + "xpto";

		putScoreInstance = new HashMap<>();
		putScoreInstance.put("movieId", 1L);
		putScoreInstance.put("score", 4);

	}
	
	@Test
	public void saveScoreShouldReturnNotFoundWhenMovieIdDoesNotExist() throws Exception {
		putScoreInstance.put("movieId", 30L);
		JSONObject newScore = new JSONObject(putScoreInstance);
		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.accept(ContentType.JSON)
				.body(newScore)
				.when()
				.put("/scores")
				.then()
				.statusCode(404)
				.body("status", is(404))
				.body("error", equalTo("Recurso não encontrado"));
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenMissingMovieId() throws Exception {
		putScoreInstance.remove("movieId");
		JSONObject newScore = new JSONObject(putScoreInstance);
		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.accept(ContentType.JSON)
				.body(newScore)
				.when()
				.put("/scores")
				.then()
				.statusCode(422)
				.body("status", is(422))
				.body("error", equalTo("Dados inválidos"));
	}
	
	@Test
	public void saveScoreShouldReturnUnprocessableEntityWhenScoreIsLessThanZero() throws Exception {
		putScoreInstance.put("score", -4);
		JSONObject newScore = new JSONObject(putScoreInstance);
		given()
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer " + adminToken)
				.accept(ContentType.JSON)
				.body(newScore)
				.when()
				.put("/scores")
				.then()
				.statusCode(422)
				.body("status", is(422))
				.body("error", equalTo("Dados inválidos"));
	}
}
