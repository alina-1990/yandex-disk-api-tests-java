package com.example;

import static org.junit.jupiter.api.Assertions.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;

public class DiskApiTests {

    private static final String TOKEN = System.getenv("OAUTH_TOKEN");

    private DiskApiClient client;
    private String testFolder = "/test_api_folder_" + System.currentTimeMillis();
    private String movedFolder = "/moved_api_folder_" + System.currentTimeMillis();

    @BeforeAll
    static void beforeAll() {
        assertNotNull(TOKEN, "Set OAUTH_TOKEN as environment variable or in .env");
    }

    @BeforeEach
    void setUp() {
        client = new DiskApiClient(TOKEN);
    }

    @Test
    @DisplayName("GET /disk — информация о диске")
    void testGetDiskInfo() {
        Response response = client.getDiskInfo();
        response.then().statusCode(200);

        String body = response.getBody().asString();
        assertTrue(body.contains("path") || body.contains("type") || body.contains("name"),
                "Response should contain disk info, got: " + body);
    }

    @Test
    @DisplayName("GET /resources — список ресурсов корня")
    void testGetRootResources() {
        Response response = client.getResources("/");
        response.then().statusCode(200);

        String body = response.getBody().asString();
        assertTrue(body.contains("items"));
    }

    @Test
    @DisplayName("PUT /resources — создание папки")
    void testCreateFolder() {
        Response response = client.createFolder(testFolder);
        response.then().statusCode(201);

        // Проверяем существование папки отдельным запросом
        Response checkResponse = client.getResources(testFolder);
        checkResponse.then().statusCode(200);

        String type = checkResponse.getBody().jsonPath().getString("type");
        String path = checkResponse.getBody().jsonPath().getString("path");

        assertEquals("dir", type, "Unexpected type: " + type);
        assertTrue(path.endsWith(testFolder), "Path should end with " + testFolder + ", got: " + path);
    }

    @Test
    @DisplayName("POST /resources/move — перемещение папки")
    void testMoveFolder() {
        client.createFolder(testFolder);

        Response response = client.moveResource(testFolder, movedFolder);
        response.then().statusCode(201);

        // Проверяем, что папка перемещена
        Response checkResponse = client.getResources(movedFolder);
        checkResponse.then().statusCode(200);

        String path = checkResponse.getBody().jsonPath().getString("path");
        assertTrue(path.endsWith(movedFolder), "Path should end with " + movedFolder + ", got: " + path);

        // Удаляем перемещённую папку
        client.deleteResource(movedFolder);
    }

    @Test
    @DisplayName("DELETE /resources — удаление папки")
    void testDeleteFolder() {
        client.createFolder(testFolder);

        // Проверяем, что папка существует
        Response checkBefore = client.getResources(testFolder);
        checkBefore.then().statusCode(200);
        assertEquals("dir", checkBefore.getBody().jsonPath().getString("type"));

        Response deleteResponse = client.deleteResource(testFolder);
        deleteResponse.then().statusCode(204);

        // Проверяем, что папка удалена (должен вернуть 404)
        Response checkAfter = client.getResources(testFolder);
        checkAfter.then().statusCode(404);
    }

}
