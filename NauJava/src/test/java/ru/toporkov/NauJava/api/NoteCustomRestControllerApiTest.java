package ru.toporkov.NauJava.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.repository.CategoryRepository;
import ru.toporkov.NauJava.repository.NoteRepository;
import ru.toporkov.NauJava.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NoteCustomRestControllerApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final List<Long> userIds = new ArrayList<>();
    private final List<Long> categoryIds = new ArrayList<>();
    private final List<Long> noteIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;

        User user = new User();
        user.setUsername("api_admin");
        user.setPassword(passwordEncoder.encode("secret"));
        user.setRole("ROLE_ADMIN");
        user.setEmail("api_admin@test.local");
        user.setRegistrationDate(LocalDateTime.now());
        user = userRepository.save(user);
        userIds.add(user.getId());

        Category category = new Category();
        category.setName("API_CAT");
        category.setDescription("API category");
        category.setPriority(1);
        category = categoryRepository.save(category);
        categoryIds.add(category.getId());

        Note note = new Note();
        note.setTitle("API title");
        note.setContent("API content body");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(category);
        note = noteRepository.save(note);
        noteIds.add(note.getId());
    }

    @AfterEach
    void tearDown() {
        noteIds.forEach(id -> noteRepository.findById(id).ifPresent(noteRepository::delete));
        categoryIds.forEach(id -> categoryRepository.findById(id).ifPresent(categoryRepository::delete));
        userIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));

        noteIds.clear();
        categoryIds.clear();
        userIds.clear();
    }

    @Test
    void findByCategoryName_shouldReturn200AndNotes_whenCategoryExists() {
        String sessionId = loginAndGetSessionId("api_admin", "secret");

        given()
                .cookie("JSESSIONID", sessionId)
                .queryParam("categoryName", "API_CAT")
        .when()
                .get("/custom/notes/findByCategoryName")
        .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0));
    }

    @Test
    void findByCategoryName_shouldReturn404_whenCategoryDoesNotExist() {
        String sessionId = loginAndGetSessionId("api_admin", "secret");

        given()
                .cookie("JSESSIONID", sessionId)
                .queryParam("categoryName", "UNKNOWN_CAT")
        .when()
                .get("/custom/notes/findByCategoryName")
        .then()
                .statusCode(404)
                .body("message", containsString("Notes not found for category"));
    }

    @Test
    void findByCategoryName_shouldReturn400_whenRequiredParamMissing() {
        String sessionId = loginAndGetSessionId("api_admin", "secret");

        given()
                .cookie("JSESSIONID", sessionId)
        .when()
                .get("/custom/notes/findByCategoryName")
        .then()
                .statusCode(400);
    }

    private String loginAndGetSessionId(String username, String password) {
        Response loginPageResponse = given()
                .when()
                .get("/login")
                .then()
                .statusCode(200)
                .extract()
                .response();

        String sessionId = loginPageResponse.getCookie("JSESSIONID");
        String csrfToken = extractCsrfToken(loginPageResponse.asString());

        return given()
                .cookie("JSESSIONID", sessionId)
                .contentType("application/x-www-form-urlencoded")
                .formParam("username", username)
                .formParam("password", password)
                .formParam("_csrf", csrfToken)
        .when()
                .post("/login")
        .then()
                .statusCode(302)
                .extract()
                .cookie("JSESSIONID");
    }

    private String extractCsrfToken(String html) {
        Pattern pattern = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(html);
        if (!matcher.find()) {
            throw new IllegalStateException("CSRF token not found on login page");
        }
        return matcher.group(1);
    }
}
