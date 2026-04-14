package ru.toporkov.NauJava.ui;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.repository.UserRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginLogoutSeleniumTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private WebDriver driver;

    @BeforeAll
    static void setupDriverBinary() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUp() {
        userRepository.findByUsername("selenium_user").ifPresent(userRepository::delete);

        User user = new User();
        user.setUsername("selenium_user");
        user.setPassword(passwordEncoder.encode("secret"));
        user.setRole("ROLE_USER");
        user.setEmail("selenium@test.local");
        user.setRegistrationDate(LocalDateTime.now());
        userRepository.save(user);

        String chromeBinary = resolveChromeBinary();
        Assumptions.assumeTrue(
            chromeBinary != null,
            "install chromium to run this test"
        );

        ChromeOptions options = new ChromeOptions();
        options.setBinary(chromeBinary);
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        userRepository.findByUsername("selenium_user").ifPresent(userRepository::delete);
    }

    @Test
    void loginAndLogoutFlow_shouldWorkSuccessfully() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("http://localhost:" + port + "/login");

        driver.findElement(By.name("username")).sendKeys("selenium_user");
        driver.findElement(By.name("password")).sendKeys("secret");
        driver.findElement(By.cssSelector("input[type='submit'][value='Sign In']")).click();

        wait.until(ExpectedConditions.urlToBe("http://localhost:" + port + "/"));
        WebElement welcomeHeader = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.tagName("h2"))
        );
        Assertions.assertTrue(welcomeHeader.getText().contains("Welcome to NauJava"));

        driver.findElement(By.cssSelector("input[type='submit'][value='Logout']")).click();
        wait.until(ExpectedConditions.urlContains("/login?logout"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login?logout"));
    }

    private String resolveChromeBinary() {
        String envChromeBin = System.getenv("CHROME_BIN");
        if (isExecutable(envChromeBin)) {
            return envChromeBin;
        }

        List<String> candidates = List.of(
                "/usr/bin/google-chrome",
                "/usr/bin/google-chrome-stable",
                "/usr/bin/chromium-browser",
                "/usr/bin/chromium"
        );

        for (String candidate : candidates) {
            if (isExecutable(candidate)) {
                return candidate;
            }
        }

        return null;
    }

    private boolean isExecutable(String path) {
        return path != null && !path.isBlank() && Files.isExecutable(Path.of(path));
    }
}
