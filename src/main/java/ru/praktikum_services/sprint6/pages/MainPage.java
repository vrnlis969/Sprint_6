package ru.praktikum_services.sprint6.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object для главной страницы Яндекс.Самокат
 * Содержит локаторы и методы для работы с:
 * 1. Аккордеоном "Вопросы о важном"
 * 2. Кнопками "Заказать"
 * 3. Куки и другими элементами
 */
public class MainPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==================== ЛОКАТОРЫ АККОРДЕОНА "ВОПРОСЫ О ВАЖНОМ" ====================

    // Контейнер аккордеона
    private final By accordionContainer = By.xpath("//div[@data-accordion-component='Accordion']");

    // Все кнопки вопросов
    private final By questionButtons = By.xpath("//div[@data-accordion-component='AccordionItemButton']");

    // Все панели ответов
    private final By answerPanels = By.xpath("//div[@data-accordion-component='AccordionItemPanel']");

    // Заголовок раздела "Вопросы о важном"
    private final By faqHeader = By.xpath("//div[text()='Вопросы о важном']");

    // ==================== ЛОКАТОРЫ КНОПОК И ДРУГИХ ЭЛЕМЕНТОВ ====================

    // Кнопка принятия куки
    private final By cookieButton = By.id("rcc-confirm-button");

    // Кнопка "Заказать" вверху страницы
    private final By orderButtonTop = By.xpath("//button[text()='Заказать' and @class='Button_Button__ra12g']");

    // Кнопка "Заказать" внизу страницы
    private final By orderButtonBottom = By.xpath("//div[contains(@class, 'Home_FinishButton')]//button[text()='Заказать']");

    // Логотип для ожидания загрузки страницы
    private final By logo = By.className("Header_LogoScooter__3lsAR");

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ==================== ОСНОВНЫЕ МЕТОДЫ СТРАНИЦЫ ====================

    /**
     * Открывает главную страницу Яндекс.Самокат
     */
    public void open() {
        driver.get("https://qa-scooter.praktikum-services.ru/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(logo));
    }

    /**
     * Принимает куки, если появляется всплывающее окно
     */
    public void acceptCookies() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(cookieButton));
            driver.findElement(cookieButton).click();
        } catch (Exception e) {
            System.out.println("Окно с куки не найдено или уже принято");
        }
    }

    // ==================== МЕТОДЫ ДЛЯ РАБОТЫ С АККОРДЕОНОМ ====================

    /**
     * Прокручивает страницу к разделу "Вопросы о важном"
     */
    public void scrollToFaqSection() {
        WebElement faqSection = driver.findElement(faqHeader);
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", faqSection);
        wait.until(ExpectedConditions.visibilityOf(faqSection));
    }

    /**
     * Получает локатор вопроса по индексу (начиная с 0)
     */
    public By getQuestionByIndex(int index) {
        return By.xpath(String.format("(//div[@data-accordion-component='AccordionItemButton'])[%d]", index + 1));
    }

    /**
     * Получает локатор ответа по индексу (начиная с 0)
     */
    public By getAnswerByIndex(int index) {
        return By.xpath(String.format("(//div[@data-accordion-component='AccordionItemPanel'])[%d]", index + 1));
    }

    /**
     * Возвращает количество вопросов в аккордеоне
     */
    public int getQuestionsCount() {
        List<WebElement> questions = driver.findElements(questionButtons);
        return questions.size();
    }

    /**
     * Получает текст вопроса по индексу
     */
    public String getQuestionText(int index) {
        if (index < 0 || index >= getQuestionsCount()) {
            throw new IllegalArgumentException("Индекс вопроса вне диапазона: " + index);
        }
        WebElement question = driver.findElement(getQuestionByIndex(index));
        return question.getText();
    }

    /**
     * Кликает на вопрос по индексу
     */
    public void clickQuestion(int index) {
        if (index < 0 || index >= getQuestionsCount()) {
            throw new IllegalArgumentException("Индекс вопроса вне диапазона: " + index);
        }
        WebElement question = driver.findElement(getQuestionByIndex(index));
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", question);
        wait.until(ExpectedConditions.elementToBeClickable(question));
        question.click();
        waitForAnswerToBeVisible(index);
    }

    /**
     * Ожидает, пока ответ станет видимым
     */
    private void waitForAnswerToBeVisible(int index) {
        By answerLocator = getAnswerByIndex(index);
        wait.until(ExpectedConditions.visibilityOfElementLocated(answerLocator));
    }

    /**
     * Проверяет, виден ли ответ по индексу
     */
    public boolean isAnswerVisible(int index) {
        if (index < 0 || index >= getQuestionsCount()) {
            throw new IllegalArgumentException("Индекс ответа вне диапазона: " + index);
        }
        try {
            WebElement answer = driver.findElement(getAnswerByIndex(index));
            return answer.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Получает текст ответа по индексу
     */
    public String getAnswerText(int index) {
        if (index < 0 || index >= getQuestionsCount()) {
            throw new IllegalArgumentException("Индекс ответа вне диапазона: " + index);
        }
        if (!isAnswerVisible(index)) {
            clickQuestion(index);
        }
        WebElement answer = driver.findElement(getAnswerByIndex(index));
        return answer.getText();
    }

    /**
     * Проверяет, что только один ответ виден одновременно
     */
    public boolean isOnlyOneAnswerVisible(int visibleIndex) {
        int totalQuestions = getQuestionsCount();
        for (int i = 0; i < totalQuestions; i++) {
            boolean isVisible = isAnswerVisible(i);
            if (i == visibleIndex && !isVisible) {
                return false;
            }
            if (i != visibleIndex && isVisible) {
                return false;
            }
        }
        return true;
    }

    /**
     * Проверяет, что все ответы скрыты
     */
    public boolean areAllAnswersHidden() {
        int totalQuestions = getQuestionsCount();
        for (int i = 0; i < totalQuestions; i++) {
            if (isAnswerVisible(i)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Получает тексты всех вопросов
     */
    public List<String> getAllQuestionTexts() {
        List<WebElement> questions = driver.findElements(questionButtons);
        return questions.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    // ==================== МЕТОДЫ ДЛЯ КНОПОК ЗАКАЗА ====================

    /**
     * Кликает на верхнюю кнопку "Заказать"
     */
    public void clickOrderButtonTop() {
        driver.findElement(orderButtonTop).click();
    }

    /**
     * Кликает на нижнюю кнопку "Заказать"
     * Прокручивает страницу вниз перед кликом
     */
    public void clickOrderButtonBottom() {
        WebElement button = driver.findElement(orderButtonBottom);
        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", button);
        wait.until(ExpectedConditions.elementToBeClickable(button));
        button.click();
    }
}