package com.example.it211_session15_bai01;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class It211Session15Bai01ApplicationTests {

    @LocalServerPort
    private int port;

    private HttpClient client = HttpClient.newHttpClient();

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(
            HttpRequest.newBuilder().uri(URI.create(url(path))).GET().build(),
            HttpResponse.BodyHandlers.ofString()
        );
    }

    private HttpResponse<String> getWithBasicAuth(String path, String user, String pass) throws Exception {
        String auth = Base64.getEncoder().encodeToString((user + ":" + pass).getBytes());
        return client.send(
            HttpRequest.newBuilder()
                .uri(URI.create(url(path)))
                .header("Authorization", "Basic " + auth)
                .GET().build(),
            HttpResponse.BodyHandlers.ofString()
        );
    }

    @Test
    void homePage_shouldBeAccessibleToAll() throws Exception {
        HttpResponse<String> response = get("/");
        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test
    void publicProducts_shouldBeAccessibleToAll() throws Exception {
        HttpResponse<String> response = get("/public/products");
        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test
    void adminOrders_withoutAuth_shouldReturn401Or302() throws Exception {
        HttpResponse<String> response = get("/admin/orders");
        assertThat(response.statusCode()).isIn(302, 401);
    }

    @Test
    void adminOrders_withUserRole_shouldReturnForbidden() throws Exception {
        HttpResponse<String> response = getWithBasicAuth("/admin/orders", "user", "password");
        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    void adminOrders_withAdminRole_shouldSucceed() throws Exception {
        HttpResponse<String> response = getWithBasicAuth("/admin/orders", "admin", "password");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("List of all orders (ADMIN only)");
    }

    @Test
    void userProfile_withoutAuth_shouldReturn401Or302() throws Exception {
        HttpResponse<String> response = get("/user/profile");
        assertThat(response.statusCode()).isIn(302, 401);
    }

    @Test
    void userProfile_withAuth_shouldSucceed() throws Exception {
        HttpResponse<String> response = getWithBasicAuth("/user/profile", "user", "password");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("User Profile Page");
    }
}
