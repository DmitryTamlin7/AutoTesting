package api;

import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Feature("Управление спутниковыми группировками")
public class SpaceOperationApiTest {

    private static final String UNIQUE_SUFFIX = String.valueOf(System.currentTimeMillis());
    private static final String CONSTELLATION_NAME = "AT-RASSVET-028_" + UNIQUE_SUFFIX;
    private static final String SATELLITE_IMAGE_NAME = "AT-ZENIT-3B2";
    private static final String SATELLITE_COMM_NAME = "AT-SCAN43-A1";
    private static final String NONEXIST_CONSTELLATION = "NOnExist120";

    @BeforeAll
    public static void setUp(){
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 8080;

        RestAssured.filters(
                new RequestLoggingFilter(),
                new ResponseLoggingFilter(),
                new AllureRestAssured()
        );
    }


    /**
     * УСПЕШНЫЕ СЦЕНАРИИ
     */

    @Test
    @Order(1)
    @DisplayName("POST 200 Создание группировки")
    public void test200CreatedConstellation(){
        given()
                .queryParam("name", CONSTELLATION_NAME)
                .when()
                .post("/api/constellations")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(2)
    @DisplayName("POST 200 Создание Спутника Зондирования")
    public void test200CreateImageSatellite(){
        String requestBody = """
                {
                "constellationName": "%s",
                "satelliteParam": {
                    "type": "IMAGE",
                    "name": "%s",
                    "batteryLevel": 100.0,
                    "resolution": 1440
                    }
                }
                """.formatted(CONSTELLATION_NAME, SATELLITE_IMAGE_NAME);
        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/constellations/satellites")
                .then()
                .statusCode(200);
    }


    @Test
    @Order(3)
    @DisplayName("POST 200 Создание Спутника Связи")
    public void test200CreateCommSatellite(){
        String requestBody = """
                {
                "constellationName": "%s",
                "satelliteParam": {
                    "type": "COMMUNICATION",
                    "name": "%s",
                    "batteryLevel": 100.0,
                    "bandWith": 2000.0
                    }
                }
                """.formatted(CONSTELLATION_NAME, SATELLITE_COMM_NAME);
        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/constellations/satellites")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(4)
    @DisplayName("POST 200 Запуск Миссии Группировки")
    public void test200ExecuteMissions(){
        String requestBody = """
                {
                "constellationName": "%s"
                }
                """.formatted(CONSTELLATION_NAME);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/constellations/missions")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(5)
    @DisplayName("GET 200 Обзор Статусов Группировки")
    public void test200GetSystemOverview(){
        given()
                .pathParam("name", CONSTELLATION_NAME)
                .when()
                .get("api/constellations/{name}")
                .then()
                .statusCode(200);

    }

    @Test
    @Order(6)
    @DisplayName("DELETE 200 Удаление спутника из Группировки")
    public void test200DeleteSatellite() throws InterruptedException{
        Thread.sleep(500);

        given()
                .pathParam("constellationName", CONSTELLATION_NAME)
                .pathParam("satelliteName", SATELLITE_COMM_NAME)
                .when()
                .delete("/api/constellations/{constellationName}/satellites/{satelliteName}")
                .then()
                .statusCode(200);
    }

    /**
     * НЕГАТИВНЫЕ СЦЕНАРИИ
     */


    @Test
    @Order(7)
    @Story("Ошибки")
    @DisplayName("GET 500 Получение данных несуществующей группировки")
    public void test500GetNonExistConstellation(){
        given()
                .pathParam("name", NONEXIST_CONSTELLATION)
                .when()
                .get("/api/constellations/{name}")
                .then().statusCode(500);
    }

    @Test
    @Order(8)
    @Story("Ошибки")
    @DisplayName("POST 400 Создание группировки без параметров")
    public void test400CreateConstellationWithoutName(){
        given()
                // Не передаем параметры
                .when()
                .post("/api/constellations")
                .then().statusCode(400);
    }


}
