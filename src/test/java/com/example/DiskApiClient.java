package com.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class DiskApiClient {

    private final String baseUrl = "https://cloud-api.yandex.net/v1/disk";

    private String token;

    public DiskApiClient(String token) {
        this.token = token;
    }

    public Response getDiskInfo() {
        return given()
                .baseUri(baseUrl)
                .header("Authorization", "OAuth " + token)
                .queryParam("path", "/")  // ← добавили корневой путь
                .get("/resources");
    }

    public Response getResources(String path) {
        return given()
                .baseUri(baseUrl)
                .header("Authorization", "OAuth " + token)
                .queryParam("path", path)
                .get("/resources");
    }

    public Response createFolder(String path) {
        return given()
                .baseUri(baseUrl)
                .header("Authorization", "OAuth " + token)
                .queryParam("path", path)
                .put("/resources");
    }

    public Response moveResource(String from, String to) {
        return given()
                .baseUri(baseUrl)
                .header("Authorization", "OAuth " + token)
                .queryParam("from", from)
                .queryParam("path", to)
                .post("/resources/move");
    }

    public Response deleteResource(String path) {
        return given()
                .baseUri(baseUrl)
                .header("Authorization", "OAuth " + token)
                .queryParam("path", path)
                .delete("/resources");
    }

}