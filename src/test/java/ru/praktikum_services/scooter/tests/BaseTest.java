package ru.praktikum_services.scooter.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Базовый класс для всех тестов
 * Настраивает WebDriver перед каждым тестом и закрывает его после
 */
public class BaseTest {
    protected WebDriver driver;

    /**
     * Создает драйвер для Chrome с настройками
     */
    private WebDriver getChromeDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        options.setExperimentalOption("prefs", prefs);

        return new ChromeDriver(options);
    }

    /**
     * Создает драйвер для Firefox с настройками
     */
    private WebDriver getFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference("dom.webnotifications.enabled", false);
        return new FirefoxDriver(options);
    }

    /**
     * Возвращает драйвер для указанного браузера
     */
    protected WebDriver getDriver(String browserName) {
        switch (browserName.toLowerCase()) {
            case "firefox":
                return getFirefoxDriver();
            case "chrome":
            default:
                return getChromeDriver();
        }
    }

    /**
     * Выполняется перед каждым тестом
     * Настраивает драйвер с системной переменной или Chrome по умолчанию
     */
    @BeforeEach
    public void setUp() {
        String browser = System.getProperty("browser", "chrome");
        driver = getDriver(browser);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    /**
     * Выполняется после каждого теста
     * Закрывает браузер
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}