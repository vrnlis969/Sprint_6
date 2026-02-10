package ru.praktikum_services.sprint6.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.praktikum_services.sprint6.pages.MainPage;
import ru.praktikum_services.sprint6.tests.FaqTestData;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Параметризованные тесты для раздела "Вопросы о важном"
 * Проверяет, что при клике на вопрос открывается соответствующий ответ
 */
@DisplayName("Параметризованные тесты для аккордеона")
public class FaqParametrizedTest extends ru.praktikum_services.sprint6.tests.BaseTest {

    private MainPage mainPage;

    /**
     * Подготовка перед каждым тестом
     */
    @BeforeEach
    public void setUpTest() {
        mainPage = new MainPage(driver);
        mainPage.open();
        mainPage.acceptCookies();
        mainPage.scrollToFaqSection();
    }

    /**
     * Предоставляет данные для параметризации (индексы вопросов 0-7)
     */
    private static Stream<Arguments> provideQuestionIndices() {
        return Stream.of(
                Arguments.of(0),
                Arguments.of(1),
                Arguments.of(2),
                Arguments.of(3),
                Arguments.of(4),
                Arguments.of(5),
                Arguments.of(6),
                Arguments.of(7)
        );
    }

    /**
     * Параметризованный тест для каждого вопроса
     * Проверяет:
     * 1. Ответ скрыт по умолчанию
     * 2. Текст вопроса соответствует ожидаемому
     * 3. При клике открывается ответ
     * 4. Текст ответа соответствует ожидаемому
     * 5. Только один ответ виден одновременно
     */
    @ParameterizedTest(name = "Тест вопроса #{0}")
    @MethodSource("provideQuestionIndices")
    @DisplayName("Проверка открытия и текста ответа для каждого вопроса")
    public void testEachQuestionAndAnswer(int questionIndex) {
        // Проверяем, что ответ скрыт по умолчанию
        assertFalse(mainPage.isAnswerVisible(questionIndex),
                "Ответ на вопрос " + (questionIndex + 1) + " должен быть скрыт по умолчанию");

        // Получаем текст вопроса
        String questionText = mainPage.getQuestionText(questionIndex);
        assertNotNull(questionText, "Текст вопроса не должен быть null");
        assertFalse(questionText.isEmpty(), "Текст вопроса не должен быть пустым");

        // Сравниваем с ожидаемым текстом
        String expectedQuestion = FaqTestData.getQuestion(questionIndex);
        assertEquals(expectedQuestion, questionText,
                "Текст вопроса не совпадает с ожидаемым");

        // Кликаем на вопрос
        mainPage.clickQuestion(questionIndex);

        // Проверяем, что ответ стал видимым
        assertTrue(mainPage.isAnswerVisible(questionIndex),
                "Ответ на вопрос '" + questionText + "' не стал видимым");

        // Получаем текст ответа
        String answerText = mainPage.getAnswerText(questionIndex);
        assertNotNull(answerText, "Текст ответа не должен быть null");
        assertFalse(answerText.isEmpty(), "Текст ответа не должен быть пустым");

        // Сравниваем с ожидаемым ответом
        String expectedAnswer = FaqTestData.getAnswer(questionIndex);
        assertEquals(expectedAnswer, answerText,
                "Текст ответа не совпадает с ожидаемым для вопроса: " + questionText);

        // Проверяем, что только один ответ виден
        assertTrue(mainPage.isOnlyOneAnswerVisible(questionIndex),
                "После открытия вопроса " + (questionIndex + 1) + " видно более одного ответа");

        // Выводим информацию для отладки
        System.out.println("✓ Вопрос " + (questionIndex + 1) + ": " + questionText);
        System.out.println("  Ответ: " + answerText.substring(0, Math.min(60, answerText.length())) + "...");
    }
}