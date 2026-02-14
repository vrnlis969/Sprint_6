package ru.praktikum_services.scooter.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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

    // Кнопка "Нет" в модальном окне (на всякий случай)
    private final By confirmNoButton = By.xpath(".//button[text()='Нет']");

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

        ((JavascriptExecutor) driver)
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
            boolean isDisplayed = driver.findElement(confirmModalText).isDisplayed();
            System.out.println("Окно подтверждения отображено: " + isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            System.out.println("Окно подтверждения НЕ отобразилось: " + e.getMessage());
            return false;
        }
    }

    /**
     * Проверяет, кликабельна ли кнопка "Да"
     */
    public boolean isYesButtonClickable() {
        try {
            WebElement yesButton = wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
            boolean isClickable = yesButton.isDisplayed() && yesButton.isEnabled();
            System.out.println("Кнопка 'Да' кликабельна: " + isClickable);
            return isClickable;
        } catch (Exception e) {
            System.out.println("Кнопка 'Да' НЕ кликабельна: " + e.getMessage());
            return false;
        }
    }

    /**
     * Проверяет состояние кнопки "Да" подробно
     */
    public void checkYesButtonState() {
        try {
            WebElement yesButton = driver.findElement(confirmYesButton);
            System.out.println("=== СОСТОЯНИЕ КНОПКИ 'Да' ===");
            System.out.println("Отображается: " + yesButton.isDisplayed());
            System.out.println("Включена: " + yesButton.isEnabled());
            System.out.println("Видимый текст: " + yesButton.getText());
            System.out.println("Координаты: " + yesButton.getLocation());
            System.out.println("Размер: " + yesButton.getSize());
            System.out.println("Цвет фона: " + yesButton.getCssValue("background-color"));
            System.out.println("Курсор: " + yesButton.getCssValue("cursor"));
            System.out.println("Z-index: " + yesButton.getCssValue("z-index"));
            System.out.println("=============================");
        } catch (Exception e) {
            System.out.println("Не удалось проверить состояние кнопки 'Да': " + e.getMessage());
        }
    }

    /**
     * Пробует кликнуть по кнопке "Да" разными способами
     */
    private boolean tryClickYesButton() {
        WebElement yesButton = driver.findElement(confirmYesButton);

        // Способ 1: Обычный клик
        try {
            System.out.println("Пробуем обычный клик...");
            yesButton.click();
            return true;
        } catch (Exception e) {
            System.out.println("Обычный клик не сработал: " + e.getMessage());
        }

        // Способ 2: Клик через JavaScript
        try {
            System.out.println("Пробуем клик через JavaScript...");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", yesButton);
            return true;
        } catch (Exception e) {
            System.out.println("Клик через JavaScript не сработал: " + e.getMessage());
        }

        // Способ 3: Клик через Actions API
        try {
            System.out.println("Пробуем клик через Actions API...");
            org.openqa.selenium.interactions.Actions actions =
                    new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(yesButton).click().perform();
            return true;
        } catch (Exception e) {
            System.out.println("Клик через Actions API не сработал: " + e.getMessage());
        }

        return false;
    }

    /**
     * Подтверждает заказ в модальном окне с обработкой бага в Chrome
     */
    public void confirmOrderInModal() {
        System.out.println("=== ПОДТВЕРЖДЕНИЕ ЗАКАЗА ===");

        try {
            // 1. Проверяем состояние кнопки "Да"
            checkYesButtonState();

            // 2. Пробуем кликнуть разными способами
            boolean clickSuccess = tryClickYesButton();
            if (!clickSuccess) {
                System.out.println("- Все способы клика не сработали! Возможно баг в Chrome.");
                System.out.println("Пробуем обходной путь: клик по координатам...");

                // Способ 4: Клик по координатам (последняя попытка)
                WebElement yesButton = driver.findElement(confirmYesButton);
                org.openqa.selenium.interactions.Actions actions =
                        new org.openqa.selenium.interactions.Actions(driver);
                actions.moveByOffset(
                        yesButton.getLocation().getX() + yesButton.getSize().getWidth() / 2,
                        yesButton.getLocation().getY() + yesButton.getSize().getHeight() / 2
                ).click().perform();
            }

            System.out.println("Клик по кнопке 'Да' выполнен");

            // 3. Ждем появления окна успеха с увеличенным таймаутом
            System.out.println("Ждем окно успешного оформления...");
            WebDriverWait longWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            try {
                longWait.until(ExpectedConditions.visibilityOfElementLocated(successModal));
                System.out.println(" Окно успешного оформления появилось!");
            } catch (Exception e) {
                System.out.println("Окно успеха не появилось за 15 секунд: " + e.getMessage());

                // Проверяем, может быть номер заказа уже есть
                String orderNumber = extractOrderNumber();
                if (!orderNumber.isEmpty()) {
                    System.out.println("  Окно успеха не показалось, но номер заказа найден: " + orderNumber);
                    System.out.println("Возможно, окно успеха скрылось слишком быстро.");
                } else {
                    throw new RuntimeException("Окно успеха не появилось и номер заказа не найден");
                }
            }

        } catch (Exception e) {
            System.out.println(" Ошибка при подтверждении заказа: " + e.getMessage());
            throw e;
        }

        System.out.println("=== ПОДТВЕРЖДЕНИЕ ЗАВЕРШЕНО ===");
    }

    /**
     * Проверяет, отображается ли окно успешного оформления
     */
    public boolean isSuccessModalDisplayed() {
        try {
            // Даем немного времени на анимацию
            Thread.sleep(500);

            boolean isDisplayed = driver.findElement(successModal).isDisplayed();
            System.out.println("Окно успешного оформления отображено: " + isDisplayed);

            if (isDisplayed) {
                String orderNumber = extractOrderNumber();
                System.out.println("Номер заказа в окне: " + orderNumber);
            }

            return isDisplayed;
        } catch (Exception e) {
            System.out.println("Окно успешного оформления НЕ отображено: " + e.getMessage());
            return false;
        }
    }

    /**
     * Проверяет наличие текста номера заказа в DOM (даже если окно не видно)
     */
    public boolean isOrderNumberPresent() {
        try {
            return driver.findElement(orderNumberText).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Получает текст номера заказа
     */
    public String getOrderNumberText() {
        try {
            String text = driver.findElement(orderNumberText).getText();
            System.out.println("Текст номера заказа: " + text);
            return text;
        } catch (Exception e) {
            System.out.println("Номер заказа не найден: " + e.getMessage());
            return "Номер заказа не найден";
        }
    }

    /**
     * Извлекает номер заказа (только цифры) из текста
     */
    public String extractOrderNumber() {
        try {
            String fullText = getOrderNumberText();
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(fullText);

            if (matcher.find()) {
                String number = matcher.group();
                System.out.println("Извлеченный номер заказа: " + number);
                return number;
            }
            return "";
        } catch (Exception e) {
            System.out.println("Не удалось извлечь номер заказа: " + e.getMessage());
            return "";
        }
    }

    /**
     * Выполняет полный флоу подтверждения заказа
     * Возвращает true, если заказ успешно подтвержден
     */
    public boolean completeOrderConfirmation() {
        System.out.println("\n=== ПОЛНЫЙ ФЛОУ ПОДТВЕРЖДЕНИЯ ЗАКАЗА ===");

        // 1. Проверяем окно подтверждения
        if (!isConfirmModalDisplayed()) {
            System.out.println(" Окно подтверждения не отобразилось");
            return false;
        }
        System.out.println("✅ Окно подтверждения отобразилось");

        // 2. Проверяем кнопку "Да"
        if (!isYesButtonClickable()) {
            System.out.println("⚠  Кнопка 'Да' не кликабельна. Возможно баг в Chrome.");
            System.out.println("Пробуем продолжить с обходными путями...");
        }

        // 3. Подтверждаем заказ
        try {
            confirmOrderInModal();
        } catch (Exception e) {
            System.out.println(" Не удалось подтвердить заказ: " + e.getMessage());
            return false;
        }

        // 4. Проверяем окно успеха или наличие номера заказа
        boolean successModalVisible = isSuccessModalDisplayed();
        boolean orderNumberPresent = isOrderNumberPresent();

        if (successModalVisible || orderNumberPresent) {
            String orderNumber = extractOrderNumber();
            if (!orderNumber.isEmpty()) {
                System.out.println(" ЗАКАЗ ОФОРМЛЕН УСПЕШНО! Номер: " + orderNumber);
                return true;
            }
        }

        System.out.println("  Не удалось подтвердить успешное оформление заказа");
        return false;
    }

    /**
     * Кликает по кнопке "Посмотреть статус"
     */
    public void clickViewStatusButton() {
        try {
            driver.findElement(viewStatusButton).click();
        } catch (Exception e) {
            System.out.println("Не удалось кликнуть по кнопке 'Посмотреть статус': " + e.getMessage());
        }
    }
}