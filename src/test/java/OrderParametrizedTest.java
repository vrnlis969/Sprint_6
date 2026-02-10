package ru.praktikum_services.sprint6.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.praktikum_services.sprint6.pages.MainPage;
import ru.praktikum_services.sprint6.pages.OrderPage;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Параметризованные тесты для оформления заказа самоката
 * Проверяет полный флоу позитивного сценария с двумя наборами данных
 * и двумя точками входа (верхняя и нижняя кнопки)
 */
@DisplayName("Тесты флоу оформления заказа самоката")
public class OrderParametrizedTest extends ru.praktikum_services.sprint6.tests.BaseTest {

    /**
     * Предоставляет тестовые данные для параметризации
     * Каждый набор содержит:
     * 1. Точка входа ("Верхняя кнопка" или "Нижняя кнопка")
     * 2. Данные для заполнения формы
     */
    private static Stream<Arguments> provideOrderTestData() {
        return Stream.of(
                // НАБОР 1: Верхняя кнопка + первый набор данных
                Arguments.of(
                        "Верхняя кнопка",  // Точка входа
                        "Алексей",         // Имя
                        "Самокатов",       // Фамилия
                        "г Москва",        // Адрес
                        "Войковская",      // Станция метро
                        "79087778816",     // Телефон (11 цифр, начинается с 7)
                        "08.02.2026",      // Дата доставки
                        "сутки",           // Срок аренды
                        "чёрный жемчуг",   // Цвет
                        "комент"           // Комментарий
                ),

                // НАБОР 2: Нижняя кнопка + второй набор данных
                Arguments.of(
                        "Нижняя кнопка",   // Точка входа
                        "Мария",           // Имя
                        "Иванова",         // Фамилия
                        "ул. Тверская, д. 10, кв. 5", // Адрес
                        "Автозаводская",   // Станция метро
                        "79991234567",     // Телефон (11 цифр, начинается с 7)
                        "15.02.2026",      // Дата доставки
                        "двое суток",      // Срок аренды
                        "серая безысходность", // Цвет
                        "Позвонить за час до доставки" // Комментарий
                )
        );
    }

    /**
     * Параметризованный тест оформления заказа
     * Проверяет полный флоу позитивного сценария
     */
    @ParameterizedTest(name = "{0} - {1} {2}")
    @MethodSource("provideOrderTestData")
    @DisplayName("Позитивный сценарий заказа самоката")
    public void testSuccessfulOrder(
            String entryPoint, String name, String surname, String address,
            String metroStation, String phone, String deliveryDate,
            String rentalPeriod, String color, String comment) {

        // ========== ПРЕДУСЛОВИЯ: Проверяем валидность данных ==========
        System.out.println("\n=== НАЧАЛО ТЕСТА ===");
        System.out.println("Точка входа: " + entryPoint);
        System.out.println("Телефон: " + phone + " (длина: " + phone.length() + ")");

        // Проверяем телефон (должен быть 11 цифр и начинаться с 7 или 8)
        assertEquals(11, phone.length(),
                "Телефон должен содержать 11 цифр");
        assertTrue(phone.startsWith("7") || phone.startsWith("8"),
                "Телефон должен начинаться с 7 или 8");

        // ========== ШАГ 1: Открываем главную страницу ==========
        MainPage mainPage = new MainPage(driver);
        mainPage.open();
        mainPage.acceptCookies();

        // ========== ШАГ 2: Нажимаем кнопку "Заказать" ==========
        if ("Верхняя кнопка".equals(entryPoint)) {
            mainPage.clickOrderButtonTop();
        } else {
            mainPage.clickOrderButtonBottom();
        }

        // ========== ШАГ 3: Заполняем форму заказа ==========
        OrderPage orderPage = new OrderPage(driver);
        orderPage.acceptCookiesOnOrderPage();

        // Первый экран: Для кого самокат
        orderPage.fillFirstStep(name, surname, address, metroStation, phone);

        // Второй экран: Про аренду
        orderPage.fillSecondStep(deliveryDate, rentalPeriod, color, comment);

        // ========== ШАГ 4: Проверяем окно подтверждения ==========
        assertTrue(orderPage.isConfirmModalDisplayed(),
                "После заполнения формы должно появиться окно 'Хотите оформить заказ?'");

        // ========== ШАГ 5: Подтверждаем заказ ==========
        orderPage.confirmOrderInModal();

        // ========== ШАГ 6: Проверяем успешное оформление ==========
        assertTrue(orderPage.isSuccessModalDisplayed(),
                "После подтверждения должно появиться окно с номером заказа");

        // ========== ДОПОЛНИТЕЛЬНАЯ ПРОВЕРКА: Номер заказа ==========
        String orderNumber = orderPage.extractOrderNumber();
        assertNotNull(orderNumber, "Номер заказа не должен быть null");
        assertFalse(orderNumber.isEmpty(), "Номер заказа не должен быть пустым");
        assertTrue(orderNumber.matches("\\d+"), "Номер заказа должен состоять из цифр");

        System.out.println("✅ Заказ оформлен успешно! Номер: " + orderNumber);
        System.out.println("=== ТЕСТ ЗАВЕРШЕН УСПЕШНО ===");
    }
}