import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GetTextTest {
    @Test
    @DisplayName("Ex4: GET-запрос")
    public void testGetText(){
        Response response = RestAssured
                .get("https://playground.learnqa.ru/api/get_text")
                .andReturn();
        response.print();
    }

    @Test
    @DisplayName("Ex5: Парсинг JSON")
    public void getSecondMessage(){
        JsonPath response = RestAssured
                .given()
                .get("https://playground.learnqa.ru/api/get_json_homework")
                .jsonPath();

        String message = response.get("messages[1].message");
        System.out.println(message);
    }

    @Test
    @DisplayName("Ex6: Редирект")
    public void getResponseCode(){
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
}