package lab;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import entity.Human;
import entity.Division;
import util.DateUtil;
import util.DepartmentMapper;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Тестовый класс для проверки функциональности приложения.
 * Содержит unit-тесты основных компонентов системы.
 */
public class MainTest {
    
    /**
     * Тестирование функционала парсинга дат.
     */
    @Test
    void testDateParsingFunctionality() {
        System.out.println("Тестирование модуля парсинга дат...");
        
        // Тест корректного парсинга даты в формате ДД.ММ.ГГГГ
        LocalDate parsedDate = DateUtil.parseDateString("25.12.2023");
        assertNotNull(parsedDate, "Дата не должна быть null");
        assertEquals(2023, parsedDate.getYear(), "Год должен быть 2023");
        assertEquals(12, parsedDate.getMonthValue(), "Месяц должен быть 12");
        assertEquals(25, parsedDate.getDayOfMonth(), "День должен быть 25");
        
        // Тест парсинга даты в альтернативном формате
        LocalDate isoDate = DateUtil.parseDateString("2023-12-25");
        assertNotNull(isoDate, "ISO дата должна парситься корректно");
        assertEquals(LocalDate.of(2023, 12, 25), isoDate);
        
        // Тест обработки пустой строки
        LocalDate nullDate = DateUtil.parseDateString("");
        assertNull(nullDate, "Пустая строка должна возвращать null");
        
        // Тест некорректного формата даты
        assertThrows(IllegalArgumentException.class, () -> {
            DateUtil.parseDateString("некорректная_дата");
        }, "Некорректный формат должен вызывать исключение");
        
        System.out.println("Тест парсинга дат пройден успешно");
    }
    
    /**
     * Тестирование маппинга подразделений.
     */
    @Test
    void testDepartmentMappingLogic() {
        System.out.println("\n Тестирование модуля маппинга подразделений...");
        
        // Тест получения подразделения по существующему коду
        Division devDivision = DepartmentMapper.getDivisionByCode("A");
        assertNotNull(devDivision, "Подразделение не должно быть null");
        assertEquals("Департамент разработки ПО", devDivision.getDivisionTitle());
        assertTrue(devDivision.getDivisionCode() > 0, "Код подразделения должен быть положительным");
        
        // Тест получения подразделения по другому коду
        Division qaDivision = DepartmentMapper.getDivisionByCode("B");
        assertNotNull(qaDivision);
        assertEquals("Департамент контроля качества", qaDivision.getDivisionTitle());
        assertNotEquals(devDivision.getDivisionCode(), qaDivision.getDivisionCode(), 
                       "Коды разных подразделений должны отличаться");
        
        // Тест неизвестного кода подразделения
        Division unknownDivision = DepartmentMapper.getDivisionByCode("Z");
        assertNotNull(unknownDivision);
        assertTrue(unknownDivision.getDivisionTitle().contains("Неопределенный отдел"),
                  "Для неизвестного кода должно возвращаться специальное название");
        
        // Тест валидации кодов подразделений
        assertTrue(DepartmentMapper.isValidDepartmentCode("C"), "Код C должен быть валидным");
        assertFalse(DepartmentMapper.isValidDepartmentCode("XYZ"), "Код XYZ должен быть невалидным");
        assertFalse(DepartmentMapper.isValidDepartmentCode(""), "Пустая строка невалидна");
        assertFalse(DepartmentMapper.isValidDepartmentCode(null), "Null невалиден");
        
        System.out.println("Тест маппинга подразделений пройден успешно");
    }
    
    /**
     * Тестирование создания объектов сотрудников.
     */
    @Test
    void testHumanObjectCreation() {
        System.out.println("\n Тестирование создания объектов сотрудников...");
        
        Division testDivision = new Division(1001L, "Тестовый отдел");
        LocalDate birthDate = LocalDate.of(1995, 8, 15);
        BigDecimal salaryAmount = new BigDecimal("75000.50");
        
        // Создание тестового сотрудника
        Human testEmployee = new Human(
            5001L, 
            "Иванов Иван Иванович", 
            "Male", 
            testDivision, 
            salaryAmount, 
            birthDate
        );
        
        // Проверка всех полей сотрудника
        assertEquals(5001L, testEmployee.getPersonnelNumber(), "Табельный номер должен совпадать");
        assertEquals("Иванов Иван Иванович", testEmployee.getFullName(), "ФИО должно совпадать");
        assertEquals("Male", testEmployee.getSex(), "Пол должен совпадать");
        assertEquals(testDivision, testEmployee.getWorkDivision(), "Подразделение должно совпадать");
        assertEquals(salaryAmount, testEmployee.getMonthlyIncome(), "Оклад должен совпадать");
        assertEquals(birthDate, testEmployee.getDateOfBirth(), "Дата рождения должна совпадать");
        
        // Проверка сеттеров
        testEmployee.setFullName("Петров Петр Петрович");
        testEmployee.setMonthlyIncome(new BigDecimal("85000.00"));
        
        assertEquals("Петров Петр Петрович", testEmployee.getFullName(), 
                    "ФИО должно обновиться через сеттер");
        assertEquals(new BigDecimal("85000.00"), testEmployee.getMonthlyIncome(), 
                    "Оклад должен обновиться через сеттер");
        
        System.out.println("Тест создания сотрудников пройден успешно");
    }
    
    /**
     * Тестирование создания и изменения подразделений.
     */
    @Test
    void testDivisionObjectFunctionality() {
        System.out.println("\n Тестирование функциональности подразделений...");
        
        // Создание тестового подразделения
        Division testDivision = new Division(2001L, "Инновационный отдел");
        
        // Проверка геттеров
        assertEquals(2001L, testDivision.getDivisionCode(), "Код подразделения должен совпадать");
        assertEquals("Инновационный отдел", testDivision.getDivisionTitle(), 
                    "Название подразделения должно совпадать");
        
        // Проверка сеттеров
        testDivision.setDivisionCode(2002L);
        testDivision.setDivisionTitle("Отдел исследований и разработок");
        
        assertEquals(2002L, testDivision.getDivisionCode(), 
                    "Код должен обновиться через сеттер");
        assertEquals("Отдел исследований и разработок", testDivision.getDivisionTitle(), 
                    "Название должно обновиться через сеттер");
        
        // Тест equals и hashCode
        Division sameDivision = new Division(2002L, "Отдел исследований и разработок");
        Division differentDivision = new Division(3001L, "Другой отдел");
        
        assertEquals(testDivision, sameDivision, "Объекты с одинаковыми полями должны быть равны");
        assertNotEquals(testDivision, differentDivision, "Разные объекты не должны быть равны");
        assertEquals(testDivision.hashCode(), sameDivision.hashCode(), 
                    "Хэш-коды одинаковых объектов должны совпадать");
        
        System.out.println("Тест функциональности подразделений пройден успешно");
    }
    
    /**
     * Интеграционный тест полного потока данных.
     */
    @Test
    void testCompleteDataFlow() {
        System.out.println("\n Интеграционный тест полного потока данных...");
        
        // Создание подразделения через маппер
        Division division = DepartmentMapper.getDivisionByCode("D");
        assertNotNull(division);
        
        // Создание сотрудника с данными из разных источников
        Human employee = new Human(
            6001L,
            "Сидорова Анна Владимировна",
            "Female",
            division,
            new BigDecimal("95000.75"),
            DateUtil.parseDateString("20.05.1988")
        );
        
        // Проверка целостности данных
        assertEquals(6001L, employee.getPersonnelNumber());
        assertEquals("Сидорова Анна Владимировна", employee.getFullName());
        assertEquals("Female", employee.getSex());
        assertEquals("Маркетинговый департамент", employee.getWorkDivision().getDivisionTitle());
        assertEquals(new BigDecimal("95000.75"), employee.getMonthlyIncome());
        assertEquals(LocalDate.of(1988, 5, 20), employee.getDateOfBirth());
        
        // Проверка строкового представления
        String employeeString = employee.toString();
        assertTrue(employeeString.contains("Сидорова Анна Владимировна"));
        assertTrue(employeeString.contains("Маркетинговый департамент"));
        
        System.out.println("Интеграционный тест пройден успешно");
    }
    
    /**
     * Тест форматирования дат.
     */
    @Test
    void testDateFormattingCapabilities() {
        System.out.println("\n Тестирование форматирования дат...");
        
        LocalDate testDate = LocalDate.of(2024, 3, 15);
        
        // Стандартное форматирование
        String formattedDate = DateUtil.formatDate(testDate);
        assertEquals("15.03.2024", formattedDate, 
                    "Дата должна форматироваться в стандартном формате");
        
        // Кастомное форматирование
        String customFormat = DateUtil.formatDate(testDate, "yyyy-MM-dd");
        assertEquals("2024-03-15", customFormat, 
                    "Дата должна форматироваться в кастомном формате");
        
        // Форматирование null
        String nullDateString = DateUtil.formatDate(null);
        assertEquals("", nullDateString, 
                    "Форматирование null должно возвращать пустую строку");
        
        // Проверка валидации формата
        assertTrue(DateUtil.isInEuropeanFormat("15.03.2024"));
        assertFalse(DateUtil.isInEuropeanFormat("2024-03-15"));
        assertFalse(DateUtil.isInEuropeanFormat("invalid"));
        
        System.out.println("Тест форматирования дат пройден успешно");
    }
    
    /**
     * Тест всех тестов (мета-тест).
     */
    @Test
    void testAllTests() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ЗАПУСК ВСЕХ ТЕСТОВ");
        System.out.println("=".repeat(50));
        
        // Запуск всех тестовых методов
        testDateParsingFunctionality();
        testDepartmentMappingLogic();
        testHumanObjectCreation();
        testDivisionObjectFunctionality();
        testCompleteDataFlow();
        testDateFormattingCapabilities();
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ВСЕ ТЕСТЫ УСПЕШНО ПРОЙДЕНЫ!");
        System.out.println("=".repeat(50));
    }
}