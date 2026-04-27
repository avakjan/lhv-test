package com.example.demo.account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountControllerIntegrationTest {

    @Autowired
    private AccountRepository accountRepository;

    @LocalServerPort
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
    }

    @Test
    void createShouldReturnCreatedAccount() throws Exception {
        String requestBody = """
                {
                  "name": "Alice",
                  "phoneNr": "+3725551234"
                }
                """;
        HttpRequest httpRequest = HttpRequest.newBuilder(buildUri("/accounts"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).contains("\"name\":\"Alice\"");
        assertThat(response.body()).contains("\"phoneNr\":\"+3725551234\"");
    }

    @Test
    void createShouldFailWhenNameBlank() throws Exception {
        String requestBody = """
                {
                  "name": " ",
                  "phoneNr": "+3725551234"
                }
                """;
        HttpRequest httpRequest = HttpRequest.newBuilder(buildUri("/accounts"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("name");
    }

    @Test
    void getShouldReturnExistingAccount() throws Exception {
        Account account = new Account();
        account.setName("Bob");
        account.setPhoneNr("+3725000000");
        account.setCreatedDtime(LocalDateTime.now());
        account.setModifiedDtime(LocalDateTime.now());
        Account saved = accountRepository.save(account);

        HttpRequest httpRequest = HttpRequest.newBuilder(buildUri("/accounts/" + saved.getId()))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"name\":\"Bob\"");
    }

    @Test
    void updateShouldModifyExistingAccount() throws Exception {
        Account account = new Account();
        account.setName("Carol");
        account.setPhoneNr("+3725111111");
        account.setCreatedDtime(LocalDateTime.now());
        account.setModifiedDtime(LocalDateTime.now());
        Account saved = accountRepository.save(account);

        String requestBody = """
                {
                  "name": "Caroline",
                  "phoneNr": "+3725222222"
                }
                """;

        HttpRequest httpRequest = HttpRequest.newBuilder(buildUri("/accounts/" + saved.getId()))
                .header("Content-Type", "application/json")
                .method("PUT", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"name\":\"Caroline\"");
        assertThat(response.body()).contains("\"phoneNr\":\"+3725222222\"");
    }

    @Test
    void deleteShouldRemoveExistingAccount() throws Exception {
        Account account = new Account();
        account.setName("Dan");
        account.setPhoneNr("+3725333333");
        account.setCreatedDtime(LocalDateTime.now());
        account.setModifiedDtime(LocalDateTime.now());
        Account saved = accountRepository.save(account);

        HttpRequest deleteRequest = HttpRequest.newBuilder(buildUri("/accounts/" + saved.getId()))
                .DELETE()
                .build();
        HttpResponse<String> deleteResponse = httpClient.send(deleteRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(deleteResponse.statusCode()).isEqualTo(204);

        HttpRequest getRequest = HttpRequest.newBuilder(buildUri("/accounts/" + saved.getId()))
                .GET()
                .build();
        HttpResponse<String> getResponse = httpClient.send(getRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(getResponse.statusCode()).isEqualTo(404);
    }

    private URI buildUri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
