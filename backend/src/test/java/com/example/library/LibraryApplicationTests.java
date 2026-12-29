package com.example.library;

import com.example.library.application.dto.view.BookView;
import com.example.library.application.dto.view.BorrowRecordView;
import com.example.library.application.dto.view.CategoryView;
import com.example.library.application.dto.view.DashboardStatsView;
import com.example.library.application.dto.view.NotificationView;
import com.example.library.application.dto.view.PageView;
import com.example.library.application.dto.view.ReaderView;
import com.example.library.interfaces.rest.dto.BookRequest;
import com.example.library.interfaces.rest.dto.BorrowRequest;
import com.example.library.interfaces.rest.dto.CategoryRequest;
import com.example.library.interfaces.rest.dto.LoginRequest;
import com.example.library.interfaces.rest.dto.ReaderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers
class LibraryApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine")
            .withDatabaseName("library")
            .withUsername("library")
            .withPassword("library");

    @Container
    @ServiceConnection
    static RabbitMQContainer rabbitmq = new RabbitMQContainer("rabbitmq:4-management-alpine")
            .withAdminUser("library")
            .withAdminPassword("library");

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String username, String password) {
        JsonNode body = restTestClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest(username, password))
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        assertThat(body).isNotNull();
        return body.path("data").path("token").asText();
    }

    private JsonNode getJson(String token, String uri) {
        return restTestClient.get()
                .uri(uri)
                .header("Authorization", "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
    }

    private <T> T convert(JsonNode body, Class<T> type) {
        assertThat(body).isNotNull();
        assertThat(body.path("code").asInt()).isEqualTo(200);
        return objectMapper.treeToValue(body.path("data"), type);
    }

    @Test
    void loginSucceedsAndReturnsJwt() {
        JsonNode body = restTestClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest("admin", "admin123"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        assertThat(body.path("data").path("token").asText()).isNotBlank();
        assertThat(body.path("data").path("user").path("role").asText()).isEqualTo("ADMIN");
    }

    @Test
    void loginFailsWithWrongPassword() {
        JsonNode body = restTestClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new LoginRequest("admin", "wrong"))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        assertThat(body.path("message").asText()).contains("用户名或密码错误");
    }

    @Test
    void unauthenticatedRequestIsRejected() {
        restTestClient.get()
                .uri("/api/books")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void fullLibraryWorkflow() {
        String admin = login("admin", "admin123");

        // 分类列表（种子数据 5 个）
        JsonNode categoriesBody = getJson(admin, "/api/categories");
        List<CategoryView> categories = objectMapper.convertValue(categoriesBody.path("data"),
                objectMapper.getTypeFactory().constructCollectionType(List.class, CategoryView.class));
        assertThat(categories).hasSize(5);

        // 创建分类
        JsonNode createCategoryBody = restTestClient.post()
                .uri("/api/categories")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CategoryRequest("测试分类", "单元测试使用"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        CategoryView category = convert(createCategoryBody, CategoryView.class);
        assertThat(category.getName()).isEqualTo("测试分类");

        // 创建图书
        BookRequest bookRequest = new BookRequest("9780000000001", "集成测试专用图书", "测试作者", "测试出版社",
                LocalDate.of(2026, 1, 1), category.getId(), new BigDecimal("88.50"), 2, "测试描述", "#123456");
        JsonNode createBookBody = restTestClient.post()
                .uri("/api/books")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(bookRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        BookView book = convert(createBookBody, BookView.class);
        assertThat(book.getTitle()).isEqualTo("集成测试专用图书");
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        assertThat(book.getCategoryName()).isEqualTo("测试分类");

        // 分页搜索
        JsonNode searchBody = getJson(admin, "/api/books?keyword=集成测试专用图书&page=1&size=5");
        PageView<BookView> page = objectMapper.treeToValue(searchBody.path("data"),
                objectMapper.getTypeFactory().constructParametricType(PageView.class, BookView.class));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().getFirst().getIsbn()).isEqualTo("9780000000001");

        // 创建读者
        ReaderRequest readerRequest = new ReaderRequest("R20269999", "测试读者", "13900000000", "test@example.com", true);
        JsonNode createReaderBody = restTestClient.post()
                .uri("/api/readers")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(readerRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        ReaderView reader = convert(createReaderBody, ReaderView.class);
        assertThat(reader.getCardNo()).isEqualTo("R20269999");

        // 借书
        BorrowRequest borrowRequest = new BorrowRequest(book.getId(), reader.getId(), 14, "集成测试借阅");
        JsonNode borrowBody = restTestClient.post()
                .uri("/api/borrows")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(borrowRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        BorrowRecordView record = convert(borrowBody, BorrowRecordView.class);
        assertThat(record.getStatus()).isEqualTo("BORROWED");
        assertThat(record.getBookTitle()).isEqualTo("集成测试专用图书");
        assertThat(record.getReaderName()).isEqualTo("测试读者");

        // 库存减少
        BookView bookAfterBorrow = convert(getJson(admin, "/api/books/" + book.getId()), BookView.class);
        assertThat(bookAfterBorrow.getAvailableCopies()).isEqualTo(1);

        // 同一读者不能重复借同一本书
        restTestClient.post()
                .uri("/api/borrows")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(borrowRequest)
                .exchange()
                .expectStatus().isBadRequest();

        // 还书
        JsonNode returnBody = restTestClient.post()
                .uri("/api/borrows/" + record.getId() + "/return")
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        BorrowRecordView returned = convert(returnBody, BorrowRecordView.class);
        assertThat(returned.getStatus()).isEqualTo("RETURNED");
        assertThat(returned.getReturnDate()).isNotNull();

        // 库存恢复
        BookView bookAfterReturn = convert(getJson(admin, "/api/books/" + book.getId()), BookView.class);
        assertThat(bookAfterReturn.getAvailableCopies()).isEqualTo(2);

        // 重复归还报错
        restTestClient.post()
                .uri("/api/borrows/" + record.getId() + "/return")
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isBadRequest();

        // 统计接口
        DashboardStatsView stats = convert(getJson(admin, "/api/dashboard/stats"), DashboardStatsView.class);
        assertThat(stats.getTotalTitles()).isGreaterThanOrEqualTo(16);
        assertThat(stats.getCategoryDistribution()).isNotEmpty();
        assertThat(stats.getRecentRecords()).isNotEmpty();

        // 有历史借阅记录的读者不可删除
        restTestClient.delete()
                .uri("/api/readers/" + reader.getId())
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void readerRoleCannotModifyBooks() {
        String reader = login("reader", "reader123");
        BookRequest bookRequest = new BookRequest("9780000000002", "无权限图书", "某作者", null, null,
                1L, new BigDecimal("10.00"), 1, null, null);
        restTestClient.post()
                .uri("/api/books")
                .header("Authorization", "Bearer " + reader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(bookRequest)
                .exchange()
                .expectStatus().isForbidden();

        restTestClient.get()
                .uri("/api/borrows")
                .header("Authorization", "Bearer " + reader)
                .exchange()
                .expectStatus().isForbidden();

        restTestClient.get()
                .uri("/api/books")
                .header("Authorization", "Bearer " + reader)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void validationErrorsReturnBadRequest() {
        String admin = login("admin", "admin123");
        BookRequest invalid = new BookRequest("", "", "", null, null, null, null, null, null, null);
        JsonNode body = restTestClient.post()
                .uri("/api/books")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(invalid)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        assertThat(body.path("code").asInt()).isEqualTo(400);
    }

    private PageView<NotificationView> notifications(String token, boolean onlyUnread) {
        JsonNode body = getJson(token, "/api/notifications?onlyUnread=" + onlyUnread + "&page=1&size=50");
        return objectMapper.treeToValue(body.path("data"),
                objectMapper.getTypeFactory().constructParametricType(PageView.class, NotificationView.class));
    }

    private boolean awaitNotification(String token, String titlePrefix, String contentPart, String type) {
        for (int i = 0; i < 40; i++) {
            boolean found = notifications(token, false).getContent().stream().anyMatch(n ->
                    n.getType().equals(type)
                            && n.getTitle().startsWith(titlePrefix)
                            && n.getContent().contains(contentPart));
            if (found) {
                return true;
            }
            try {
                Thread.sleep(250);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    @Test
    void rabbitMqPublishesNotificationEventsOnBorrowAndReturn() {
        String admin = login("admin", "admin123");
        BookRequest bookRequest = new BookRequest("9780000000098", "MQ 测试图书", "MQ 作者", "MQ 出版社",
                LocalDate.of(2026, 2, 1), 1L, new BigDecimal("66.00"), 1, "RabbitMQ 事件测试", "#0ea5e9");
        JsonNode createBook = restTestClient.post()
                .uri("/api/books")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(bookRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        BookView book = convert(createBook, BookView.class);

        ReaderRequest readerRequest = new ReaderRequest("R20269998", "MQ 读者", "13900000001", "mq@example.com", true);
        JsonNode createReader = restTestClient.post()
                .uri("/api/readers")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(readerRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        ReaderView reader = convert(createReader, ReaderView.class);

        BorrowRequest borrowRequest = new BorrowRequest(book.getId(), reader.getId(), 10, "MQ 集成测试");
        JsonNode borrowBody = restTestClient.post()
                .uri("/api/borrows")
                .header("Authorization", "Bearer " + admin)
                .contentType(MediaType.APPLICATION_JSON)
                .body(borrowRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult().getResponseBody();
        BorrowRecordView record = convert(borrowBody, BorrowRecordView.class);

        assertThat(awaitNotification(admin, "图书借出通知", "MQ 测试图书", "BORROW")).isTrue();

        restTestClient.post()
                .uri("/api/borrows/" + record.getId() + "/return")
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isOk();

        assertThat(awaitNotification(admin, "图书归还通知", "已归还《MQ 测试图书》", "RETURN")).isTrue();

        JsonNode unreadBody = getJson(admin, "/api/notifications/unread-count");
        assertThat(unreadBody.path("data").path("count").asLong()).isGreaterThanOrEqualTo(2);

        NotificationView borrowNotification = notifications(admin, false).getContent().stream()
                .filter(n -> n.getType().equals("BORROW") && n.getContent().contains("MQ 测试图书"))
                .findFirst().orElseThrow();
        restTestClient.post()
                .uri("/api/notifications/" + borrowNotification.getId() + "/read")
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isOk();
        assertThat(notifications(admin, false).getContent().stream()
                .filter(n -> n.getId().equals(borrowNotification.getId()))
                .findFirst().orElseThrow().isRead()).isTrue();

        restTestClient.post()
                .uri("/api/notifications/read-all")
                .header("Authorization", "Bearer " + admin)
                .exchange()
                .expectStatus().isOk();
        assertThat(notifications(admin, true).getTotalElements()).isZero();

        String readerToken = login("reader", "reader123");
        restTestClient.get()
                .uri("/api/notifications")
                .header("Authorization", "Bearer " + readerToken)
                .exchange()
                .expectStatus().isForbidden();
    }
}
