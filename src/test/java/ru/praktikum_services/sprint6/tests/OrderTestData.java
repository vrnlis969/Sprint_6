package ru.praktikum_services.sprint6.tests;

/**
 * Тестовые данные для оформления заказа самоката
 * Содержит два набора данных для позитивных тестов
 */
public class OrderTestData {

    /**
     * ПЕРВЫЙ НАБОР ДАННЫХ
     * Используется для теста с верхней кнопкой "Заказать"
     */
    public static class FirstOrder {
        // Данные для первого экрана "Для кого самокат"
        public static final String NAME = "Алексей";
        public static final String SURNAME = "Самокатов";
        public static final String ADDRESS = "г Москва";
        public static final String METRO_STATION = "Войковская";
        public static final String PHONE = "79087778816"; // 11 цифр, начинается с 7

        // Данные для второго экрана "Про аренду"
        public static final String DELIVERY_DATE = "08.02.2026";
        public static final String RENTAL_PERIOD = "сутки";
        public static final String COLOR = "чёрный жемчуг";
        public static final String COMMENT = "комент";
    }

    /**
     * ВТОРОЙ НАБОР ДАННЫХ
     * Используется для теста с нижней кнопкой "Заказать"
     */
    public static class SecondOrder {
        // Данные для первого экрана "Для кого самокат"
        public static final String NAME = "Мария";
        public static final String SURNAME = "Иванова";
        public static final String ADDRESS = "ул. Тверская, д. 10, кв. 5";
        public static final String METRO_STATION = "Автозаводская";
        public static final String PHONE = "79991234567"; // 11 цифр, начинается с 7

        // Данные для второго экрана "Про аренду"
        public static final String DELIVERY_DATE = "15.02.2026";
        public static final String RENTAL_PERIOD = "двое суток";
        public static final String COLOR = "серая безысходность";
        public static final String COMMENT = "Позвонить за час до доставки";
    }

    /**
     * Дополнительные данные для проверки валидных телефонов
     */
    public static class PhoneTestData {
        // Валидные номера телефонов (11 цифр, начинаются с 7 или 8)
        public static final String[] VALID_PHONES = {
                "79087778816",  // как в первом наборе
                "79991234567",  // как во втором наборе
                "79161234567",  // еще один валидный
                "89161234567"   // начинается с 8 (альтернативный формат)
        };
    }

    /**
     * Список доступных станций метро
     */
    public static final String[] AVAILABLE_METRO_STATIONS = {
            "Автозаводская",
            "Технопарк",
            "Коломенская",
            "Каширская",
            "Кантемировская",
            "Царицыно",
            "Орехово",
            "Домодедовская",
            "Красногвардейская",
            "Алма-Атинская",
            "Войковская"
    };

    /**
     * Список доступных сроков аренды
     */
    public static final String[] AVAILABLE_RENTAL_PERIODS = {
            "сутки",
            "двое суток",
            "трое суток",
            "четверо суток",
            "пятеро суток",
            "шестеро суток",
            "семеро суток"
    };
}