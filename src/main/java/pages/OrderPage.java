package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Page Object для страницы оформления заказа самоката
 * Содержит локаторы и методы для работы с двумя экранами формы:
 * 1. "Для кого самокат"
 * 2. "Про аренду"
 * 3. Модальными окнами подтверждения
 */
public class OrderPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // ==================== ЛОКАТОРЫ ПЕРВОГО ЭКРАНА "ДЛЯ КОГО САМОКАТ" ====================

    // Поле ввода имени
    private final By nameInput = By.xpath(".//input[@placeholder='* Имя']");

    // Поле ввода фамилии
    private final By surnameInput = By.xpath(".//input[@placeholder='* Фамилия']");

    // Поле ввода адреса
    private final By addressInput = By.xpath(".//input[@placeholder='* Адрес: куда привезти заказ']");

    // Поле выбора станции метро
    private final By metroInput = By.xpath(".//input[@placeholder='* Станция метро']");

    // Контейнер со списком станций метро
    private final By metroDropdown = By.className("select-search__select");

    // Поле ввода телефона
    private final By phoneInput = By.xpath(".//input[@placeholder='* Телефон: на него позвонит курьер']");

    // Кнопка "Далее" для перехода ко второму экрану
    private final By nextButton = By.xpath(".//button[text()='Далее']");

    // Сообщение об ошибке
    private final By errorMessage = By.xpath(".//div[contains(@class, 'Input_ErrorMessage')]");

    // ==================== ЛОКАТОРЫ ВТОРОГО ЭКРАНА "ПРО АРЕНДУ" ====================

    // Поле ввода даты доставки
    private final By deliveryDateInput = By.xpath(".//input[@placeholder='* Когда привезти самокат']");

    // Поле выбора срока аренды
    private final By rentalPeriodDropdown = By.className("Dropdown-control");

    // Опции срока аренды
    private final By rentalPeriodOptions = By.xpath(".//div[@class='Dropdown-option']");

    // Чекбокс "чёрный жемчуг"
    private final By blackScooterCheckbox = By.id("black");

    // Чекбокс "серая безысходность"
    private final By greyScooterCheckbox = By.id("grey");

    // Поле для комментария
    private final By commentInput = By.xpath(".//input[@placeholder='Комментарий для курьера']");

    // Кнопка "Заказать" на втором экране
    private final By orderButton = By.xpath(".//button[text()='Заказать' and @class='Button_Button__ra12g Button_Middle__1CSJM']");

    // ==================== ЛОКАТОРЫ МОДАЛЬНЫХ ОКОН ====================

    // Модальное окно подтверждения заказа
    private final By confirmModal = By.xpath(".//div[contains(@class, 'Order_Modal')]");

    // Текст "Хотите оформить заказ?"
    private final By confirmModalText = By.xpath(".//div[contains(@class, 'Order_ModalHeader') and contains(text(), 'Хотите оформить заказ?')]");

    // Кнопка "Да" в модальном окне
    private final By confirmYesButton = By.xpath(".//button[text()='Да']");

    // Модальное окно успешного оформления
    private final By successModal = By.xpath(".//div[contains(@class, 'Order_ModalHeader') and contains(text(), 'Заказ оформлен')]");

    // Текст с номером заказа
    private final By orderNumberText = By.xpath(".//div[contains(@class, 'Order_Text')]");

    // Кнопка "Посмотреть статус"
    private final By viewStatusButton = By.xpath(".//button[text()='Посмотреть статус']");

    // Кнопка принятия куки
    private final By cookieButton = By.id("rcc-confirm-button");

    public OrderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ==================== ОСНОВНЫЕ МЕТОДЫ ====================

    /**
     * Принимает куки на странице заказа
     */
    public void acceptCookiesOnOrderPage() {
        try {
            WebElement cookieBtn = driver.findElement(cookieButton);
            if (cookieBtn.isDisplayed()) {
                cookieBtn.click();
            }
        } catch (Exception e) {
            // Окно с куки не найдено
        }
    }

    /**
     * Заполняет первый экран формы заказа
     */
    public void fillFirstStep(String name, String surname, String address, String metroStation, String phone) {
        // Заполняем имя
        WebElement nameField = driver.findElement(nameInput);
        nameField.clear();
        nameField.sendKeys(name);

        // Заполняем фамилию
        WebElement surnameField = driver.findElement(surnameInput);
        surnameField.clear();
        surnameField.sendKeys(surname);

        // Заполняем адрес
        WebElement addressField = driver.findElement(addressInput);
        addressField.clear();
        addressField.sendKeys(address);

        // Выбираем станцию метро
        selectMetroStation(metroStation);

        // Заполняем телефон
        fillPhoneNumber(phone);

        // Нажимаем "Далее"
        driver.findElement(nextButton).click();

        // Ждем появления второго экрана
        wait.until(ExpectedConditions.visibilityOfElementLocated(deliveryDateInput));
    }

    /**
     * Выбирает станцию метро из выпадающего списка
     */
    private void selectMetroStation(String stationName) {
        driver.findElement(metroInput).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(metroDropdown));

        String stationXpath = String.format(".//div[@class='select-search__select']//*[text()='%s']", stationName);
        WebElement stationElement = driver.findElement(By.xpath(stationXpath));

        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", stationElement);
        stationElement.click();
    }

    /**
     * Заполняет поле телефона с проверкой формата
     */
    private void fillPhoneNumber(String phoneNumber) {
        WebElement phoneField = driver.findElement(phoneInput);
        phoneField.clear();
        phoneField.sendKeys(phoneNumber);
    }

    /**
     * Заполняет второй экран формы заказа
     */
    public void fillSecondStep(String deliveryDate, String rentalPeriod, String color, String comment) {
        // Заполняем дату доставки
        fillDeliveryDate(deliveryDate);

        // Выбираем срок аренды
        selectRentalPeriod(rentalPeriod);

        // Выбираем цвет
        selectScooterColor(color);

        // Заполняем комментарий (если есть)
        if (comment != null && !comment.trim().isEmpty()) {
            WebElement commentField = driver.findElement(commentInput);
            commentField.clear();
            commentField.sendKeys(comment);
        }

        // Нажимаем "Заказать"
        driver.findElement(orderButton).click();
    }

    /**
     * Заполняет дату доставки
     */
    private void fillDeliveryDate(String date) {
        WebElement dateField = driver.findElement(deliveryDateInput);
        dateField.click();
        dateField.sendKeys(Keys.CONTROL + "a");
        dateField.sendKeys(Keys.DELETE);
        dateField.sendKeys(date);
        dateField.sendKeys(Keys.ENTER);
    }

    /**
     * Выбирает срок аренды из выпадающего списка
     */
    private void selectRentalPeriod(String period) {
        driver.findElement(rentalPeriodDropdown).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(rentalPeriodOptions));

        List<WebElement> periodOptions = driver.findElements(rentalPeriodOptions);
        for (WebElement option : periodOptions) {
            if (option.getText().equalsIgnoreCase(period)) {
                option.click();
                return;
            }
        }

        // Если не нашли, выбираем первый вариант
        if (!periodOptions.isEmpty()) {
            periodOptions.get(0).click();
        }
    }

    /**
     * Выбирает цвет самоката
     */
    private void selectScooterColor(String color) {
        if ("чёрный жемчуг".equalsIgnoreCase(color) || "черный жемчуг".equalsIgnoreCase(color)) {
            driver.findElement(blackScooterCheckbox).click();
        } else if ("серая безысходность".equalsIgnoreCase(color)) {
            driver.findElement(greyScooterCheckbox).click();
        }
    }

    // ==================== МЕТОДЫ ДЛЯ МОДАЛЬНЫХ ОКОН ====================

    /**
     * Проверяет, отображается ли окно подтверждения
     */
    public boolean isConfirmModalDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(confirmModal));
            return driver.findElement(confirmModalText).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Подтверждает заказ в модальном окне
     */
    public void confirmOrderInModal() {
        wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
        driver.findElement(confirmYesButton).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmModal));
    }

    /**
     * Проверяет, отображается ли окно успешного оформления
     */
    public boolean isSuccessModalDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(successModal));
            return driver.findElement(successModal).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Получает текст номера заказа
     */
    public String getOrderNumberText() {
        try {
            return driver.findElement(orderNumberText).getText();
        } catch (Exception e) {
            return "Номер заказа не найден";
        }
    }

    /**
     * Извлекает номер заказа (только цифры) из текста
     */
    public String extractOrderNumber() {
        String fullText = getOrderNumberText();
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(fullText);

        if (matcher.find()) {
            return matcher.group();
        }
        return "";
    }

    /**
     * Выполняет полный флоу подтверждения заказа
     */
    public boolean completeOrderConfirmation() {
        // Проверяем окно подтверждения
        if (!isConfirmModalDisplayed()) {
            return false;
        }

        // Подтверждаем заказ
        confirmOrderInModal();

        // Проверяем окно успеха
        return isSuccessModalDisplayed();
    }
}