import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GetTextTest {
    @Test
    @DisplayName("Ex4: GET-запрос")
    public void testGetText() {
        Response response = RestAssured
                .get("https://playground.learnqa.ru/api/get_text")
                .andReturn();
        response.print();
    }

    @Test
    @DisplayName("Ex5: Парсинг JSON")
    public void getSecondMessage() {
        JsonPath response = RestAssured
                .given()
                .get("https://playground.learnqa.ru/api/get_json_homework")
                .jsonPath();

        String message = response.get("messages[1].message");
        System.out.println(message);
    }

    @Test
    @DisplayName("Ex6: Редирект")
    public void getResponseCode() {
        Response response = RestAssured
                .given()
                .redirects()
                .follow(false)
                .when()
                .get("https://playground.learnqa.ru/api/long_redirect")
                .andReturn();

        String locationHeader = response.getHeader("Location");
        System.out.println(locationHeader);
    }


    @Test
    @DisplayName("Ex7: Длинный редирект")
    public void getResponseCodeLast() {
        String url = "https://playground.learnqa.ru/api/long_redirect";
        int statusCode = 0;

        while (statusCode != 200) {
            Response response = RestAssured
                    .given()
                    .redirects()
                    .follow(false)
                    .when()
                    .get(url)
                    .andReturn();

            String locationHeader = response.getHeader("Location");
            statusCode = response.getStatusCode();

            System.out.println(statusCode + " " + url);
            if (locationHeader != null) {
                url = locationHeader;
            }
        }
    }

    @Test
    @DisplayName("Ex8: Токены")
    public void getJobStatus() throws InterruptedException {
        JsonPath responseForJob = RestAssured
                .given()
                .get("https://playground.learnqa.ru/ajax/api/longtime_job")
                .jsonPath();

        String token = responseForJob.get("token");
        int seconds = responseForJob.get("seconds");
        //System.out.println(token + " " + seconds);

        Map<String, String> params = new HashMap<>();
        params.put("token", token);

        JsonPath responseBeforeSleep = RestAssured
                .given()
                .queryParams(params)
                .get("https://playground.learnqa.ru/ajax/api/longtime_job")
                .jsonPath();

        String statusBeforeSleep = responseBeforeSleep.get("status");
        assertEquals("Job is NOT ready", statusBeforeSleep, "Статус не соответствует ожидаемому Job is NOT ready");

        Thread.sleep((seconds + 1) * 1000L);

        JsonPath responseAfterSleep = RestAssured
                .given()
                .queryParams(params)
                .get("https://playground.learnqa.ru/ajax/api/longtime_job")
                .jsonPath();

        String statusAfterSleep = responseAfterSleep.get("status");
        String result = responseAfterSleep.get("result");
        assertEquals("Job is ready", statusAfterSleep, "Статус не соответствует ожидаемому Job is ready");
        assertNotNull(result, "Поле result отсутствует");
    }

    @Test
    @DisplayName("Ex 9: Подбор пароля")
    public void checkPassword() {
        List<String> passwords = Arrays.asList(
                "password", "123456", "12345678", "qwerty", "abc123", "monkey", "1234567", "letmein", "trustno1", "dragon",
                "baseball", "111111", "iloveyou", "master", "sunshine", "ashley", "bailey", "passw0rd", "shadow", "123123",
                "654321", "superman", "qazwsx", "michael", "Football", "welcome", "football", "jesus", "ninja", "mustang",
                "password1", "123456789", "adobe123", "admin", "1234567890", "1234", "photoshop", "12345", "princess", "azerty",
                "000000", "access", "696969", "batman", "1qaz2wsx", "starwars", "login", "qwertyuiop", "solo", "121212",
                "flower", "hottie", "loveme", "zaq1zaq1", "hello", "freedom", "whatever", "666666", "charlie", "aa123456",
                "donald", "!@#$%^&*", "qwerty123", "1q2w3e4r", "555555", "lovely", "7777777", "888888", "123qwe"
        );

        for (String password : passwords) {
            Map<String, String> data = new HashMap<>();
            data.put("login", "super_admin");
            data.put("password", password);

            Response responseCookie = RestAssured
                    .given()
                    .params(data)
                    .when()
                    .post("https://playground.learnqa.ru/ajax/api/get_secret_password_homework")
                    .andReturn();

            String authCookie = responseCookie.getCookie("auth_cookie");
            //System.out.println(authCookie);

            Response responseCheck = RestAssured
                    .given()
                    .cookie("auth_cookie", authCookie)
                    .when()
                    .get("https://playground.learnqa.ru/ajax/api/check_auth_cookie")
                    .andReturn();

            String responseText = responseCheck.getBody().asString();
            //System.out.println(responseText);

            if (responseText.contains("You are authorized")) {
                System.out.println("Верный пароль: " + password);
                System.out.println("Ответ: " + responseText);
                break;
            }
        }
    }
}