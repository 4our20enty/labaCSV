package lab;

import entity.Human;
import service.CsvDataReader;
import java.util.List;

/**
 * Главный класс приложения для обработки данных сотрудников из CSV файла.
 * Содержит точку входа в программу и демонстрирует работу системы.
 */
public class Main {
    
    /**
     * Точка входа в приложение.
     * 
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════");
        System.out.println("     СИСТЕМА ОБРАБОТКИ ДАННЫХ СОТРУДНИКОВ");
        System.out.println("═══════════════════════════════════════════════\n");
        
        // Создание обработчика CSV данных
        CsvDataReader dataProcessor = new CsvDataReader();
        
        // Настройки для чтения файла
        String sourceFile = "foreign_names.csv";  // Имя файла с данными
        char columnSeparator = ';';               // Символ разделения колонок
        boolean ignoreFirstLine = true;           // Пропустить строку заголовков
        
        System.out.println("📁 Файл данных: " + sourceFile);
        System.out.println("🔧 Символ-разделитель: '" + columnSeparator + "'");
        System.out.println("📝 Пропуск строки заголовков: " + 
                         (ignoreFirstLine ? "ДА" : "НЕТ"));
        System.out.println("─".repeat(50) + "\n");
        
        System.out.println("⏳ Начинаю загрузку данных из файла...\n");
        
        // Чтение данных из CSV файла
        List<Human> employeeList = dataProcessor.extractFromCsv(
            sourceFile, columnSeparator, ignoreFirstLine);
        
        // Проверка успешности загрузки
        if (employeeList.isEmpty()) {
            System.out.println("❌ ОШИБКА: Не удалось загрузить данные!");
            System.out.println("\nВозможные причины проблемы:");
            System.out.println("1. Файл '" + sourceFile + "' отсутствует в папке resources/");
            System.out.println("2. Неверный формат данных (ожидается 6 колонок, разделенных ';')");
            System.out.println("3. Проблемы с кодировкой файла");
            System.out.println("4. Файл пуст или содержит только заголовки");
            return;
        }
        
        System.out.println("✅ Данные успешно загружены!\n");
        
        // Вывод статистической информации
        dataProcessor.displaySummary(employeeList);
        
        // Показываем первые несколько записей для проверки
        System.out.println("\n📋 ПРОСМОТР ПЕРВЫХ ЗАПИСЕЙ:");
        System.out.println("═".repeat(60));
        int recordsToShow = Math.min(5, employeeList.size());
        for (int index = 0; index < recordsToShow; index++) {
            Human currentEmployee = employeeList.get(index);
            System.out.printf("Запись №%d:\n", index + 1);
            System.out.println("  • Табельный номер: " + currentEmployee.getPersonnelNumber());
            System.out.println("  • ФИО: " + currentEmployee.getFullName());
            System.out.println("  • Пол: " + currentEmployee.getSex());
            System.out.println("  • Подразделение: " + currentEmployee.getWorkDivision().getDivisionTitle());
            System.out.println("  • Оклад: " + currentEmployee.getMonthlyIncome() + " у.е.");
            System.out.println("  • Дата рождения: " + currentEmployee.getDateOfBirth());
            System.out.println("─".repeat(40));
        }
        
        // Вывод общего количества загруженных записей
        System.out.println("\n📊 ОБЩАЯ СТАТИСТИКА:");
        System.out.println("══════════════════════════════════════");
        System.out.println("Всего загружено записей: " + employeeList.size());
        
        // Анализ уникальных подразделений
        System.out.println("\n🏢 СПИСОК ВСЕХ ПОДРАЗДЕЛЕНИЙ:");
        System.out.println("─".repeat(35));
        employeeList.stream()
            .map(employee -> employee.getWorkDivision())
            .distinct()
            .sorted((div1, div2) -> div1.getDivisionTitle()
                    .compareToIgnoreCase(div2.getDivisionTitle()))
            .forEach(division -> 
                System.out.println("• " + division.getDivisionTitle() + 
                                 " (код: " + division.getDivisionCode() + ")"));
        
        System.out.println("\n" + "═".repeat(50));
        System.out.println("ОБРАБОТКА ДАННЫХ УСПЕШНО ЗАВЕРШЕНА!");
        System.out.println("═".repeat(50));
    }
}