package service;

import entity.Human;
import entity.Division;
import util.DateUtil;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReaderBuilder;
import java.util.Arrays;
import java.io.BufferedReader;

/**
 * Сервис для извлечения и обработки данных сотрудников из CSV файлов.
 * Обеспечивает чтение, парсинг и базовый анализ данных.
 */
public class CsvDataReader {
    
    /**
     * Извлекает данные сотрудников из CSV файла.
     * 
     * @param sourceFilePath путь к CSV файлу в ресурсах
     * @param columnDelimiter символ, разделяющий колонки в файле
     * @param excludeHeader флаг для пропуска первой строки
     * @return список объектов Human с данными сотрудников
     */
	public List<Human> extractFromCsv(String sourceFilePath, char columnDelimiter, boolean excludeHeader) {
	    List<Human> employees = new ArrayList<>();
	    
	    try (InputStream fileStream = getClass().getClassLoader().getResourceAsStream(sourceFilePath)) {
	        // Проверка доступности файла
	        if (fileStream == null) {
	            throw new FileNotFoundException("Не удалось найти файл: " + sourceFilePath);
	        }
	        
	        // Используем BufferedReader с явной кодировкой
	        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(fileStream, "UTF-8"));
	        
	        // Создаем CSVReader с настройками
	        CSVReader csvParser = new CSVReaderBuilder(bufferedReader)
	                .withCSVParser(new CSVParserBuilder()
	                    .withSeparator(columnDelimiter)
	                    .withQuoteChar('"')  // Указываем кавычки
	                    .withEscapeChar('\\') // Символ экранирования
	                    .build())
	                .build();
	        
	        List<String[]> fileRows = csvParser.readAll();
	        
	        csvParser.close();
	        
	        // Диагностика: вывод формата первой строки
	        if (!fileRows.isEmpty()) {
	            System.out.println("Диагностика формата файла:");
	            System.out.println("Найдено колонок в заголовке: " + fileRows.get(0).length);
	            for (int colIndex = 0; colIndex < fileRows.get(0).length; colIndex++) {
	                System.out.println("  Колонка " + (colIndex + 1) + ": [" + 
	                                 fileRows.get(0)[colIndex] + "]");
	            }
	            System.out.println("─".repeat(40));
	            
	            // Также покажем вторую строку для проверки
	            if (fileRows.size() > 1) {
	                System.out.println("Пример данных (строка 2):");
	                String[] secondRow = fileRows.get(1);
	                System.out.println("Колонок: " + secondRow.length);
	                for (int i = 0; i < secondRow.length; i++) {
	                    System.out.println("  [" + i + "]: '" + secondRow[i] + "'");
	                }
	                System.out.println("─".repeat(40));
	            }
	        }
	        
	        // Определение начальной строки данных
	        int startIndex = excludeHeader ? 1 : 0;
	        
	        // Обработка каждой строки данных
	        for (int rowIndex = startIndex; rowIndex < fileRows.size(); rowIndex++) {
	            String[] dataRow = fileRows.get(rowIndex);

	            if (dataRow.length == 0 || 
	               (dataRow.length == 1 && dataRow[0].trim().isEmpty())) {
	                continue;
	            }
	            
	            // Дополнительная проверка: если массив из 1 элемента, но содержит разделитель
	            if (dataRow.length == 1 && dataRow[0].contains(String.valueOf(columnDelimiter))) {
	                dataRow = dataRow[0].split(String.valueOf(columnDelimiter), -1);
	            }
	            
	            if (dataRow.length < 6) {
	                System.err.println(" В строке " + (rowIndex + 1) + " недостаточно полей: " + 
	                                 dataRow.length + " (ожидается 6)");
	                System.err.println("   Содержимое: " + Arrays.toString(dataRow));
	                
	                // Пробуем исправить - ищем кавычки и другие проблемы
	                if (dataRow.length > 0) {
	                    String fullLine = String.join(String.valueOf(columnDelimiter), dataRow);
	                    System.err.println("   Полная строка: " + fullLine);
	                }
	                continue;
	            }
	            
	            try {
	                // Преобразование строки в объект сотрудника
	                Human employeeRecord = convertRowToEmployee(dataRow, rowIndex + 1);
	                employees.add(employeeRecord);
	                
	                // Логируем прогресс для больших файлов
	                if (rowIndex % 1000 == 0 && rowIndex > 0) {
	                    System.out.println("Обработано " + rowIndex + " строк...");
	                }
	                
	            } catch (Exception processingError) {
	                System.err.println(" Ошибка обработки строки " + (rowIndex + 1) + ":");
	                System.err.println("   Содержимое: " + Arrays.toString(dataRow));
	                System.err.println("   Причина: " + processingError.getMessage());
	                
	                // Выводим детали для отладки
	                for (int i = 0; i < dataRow.length; i++) {
	                    System.err.println("   Поле " + i + ": [" + dataRow[i] + "]");
	                }
	            }
	        }
	        
	        System.out.println(" Успешно обработано " + employees.size() + " записей сотрудников из " + 
	                         (fileRows.size() - startIndex) + " строк");
	        
	    } catch (IOException | CsvException error) {
	        System.err.println(" Критическая ошибка при чтении файла CSV:");
	        System.err.println("   " + error.getMessage());
	        error.printStackTrace();
	    }
	    
	    return employees;
	}
    
    /**
     * Преобразует строку CSV в объект сотрудника.
     */
    private Human convertRowToEmployee(String[] dataRow, int lineNumber) {
        if (dataRow.length < 6) {
            throw new IllegalArgumentException("Неверное количество полей. Ожидается 6, получено: " + dataRow.length);
        }
        
        // 1. Извлечение и обработка табельного номера
        String idRaw = sanitizeField(dataRow[0]);
        long employeeId = Long.parseLong(idRaw);
        
        // 2. Извлечение и обработка полного имени
        String employeeName = sanitizeField(dataRow[1]);
        
        // 3. Извлечение и обработка пола
        String employeeGender = sanitizeField(dataRow[2]);
        
        // 4. Извлечение и обработка даты рождения
        String birthDateRaw = sanitizeField(dataRow[3]);
        LocalDate birthDate = null;
        if (!birthDateRaw.isEmpty()) {
            birthDate = DateUtil.parseDateString(birthDateRaw);
        }
        
        // 5. Извлечение и обработка кода подразделения
        String divisionCodeRaw = sanitizeField(dataRow[4]);
        Division employeeDivision = mapCodeToDivision(divisionCodeRaw);
        
        // 6. Извлечение и обработка оклада
        String salaryRaw = sanitizeField(dataRow[5]);
        BigDecimal monthlySalary = salaryRaw.isEmpty() ? 
                                  BigDecimal.ZERO : 
                                  new BigDecimal(salaryRaw);
        
        // Создание объекта сотрудника
        return new Human(employeeId, employeeName, employeeGender, 
                        employeeDivision, monthlySalary, birthDate);
    }
    
    /**
     * Очищает и нормализует строковое поле.
     */
    private String sanitizeField(String rawValue) {
        if (rawValue == null) {
            return "";
        }
        // Удаление лишних пробелов и обрамляющих кавычек
        return rawValue.trim().replaceAll("^\"|\"$", "");
    }
    
    /**
     * Сопоставляет буквенный код подразделения с объектом Division.
     * Генерирует уникальный числовой идентификатор на основе кода.
     */
    private Division mapCodeToDivision(String code) {
        String divisionName;
        switch (code.toUpperCase()) {
            case "A":
                divisionName = "Отдел разработки";
                break;
            case "B":
                divisionName = "Отдел тестирования";
                break;
            case "C":
                divisionName = "Отдел аналитики";
                break;
            case "D":
                divisionName = "Отдел маркетинга";
                break;
            case "E":
                divisionName = "Отдел продаж";
                break;
            case "F":
                divisionName = "Отдел кадров";
                break;
            case "G":
                divisionName = "Бухгалтерия";
                break;
            case "H":
                divisionName = "IT-отдел";
                break;
            default:
                divisionName = "Неизвестный отдел (" + code + ")";
                break;
        }
        
        // Генерация уникального ID на основе хэш-кода строки
        long divisionId = Math.abs((long) code.hashCode());
        return new Division(divisionId, divisionName);
    }
    
    /**
     * Отображает сводную статистику по списку сотрудников.
     */
    public void displaySummary(List<Human> employeeList) {
        if (employeeList == null || employeeList.isEmpty()) {
            System.out.println("⚠️  Отсутствуют данные для статистического анализа");
            return;
        }
        
        System.out.println("\n📊 СВОДНЫЙ АНАЛИЗ ДАННЫХ:");
        System.out.println("═".repeat(50));
        
        // Общее количество сотрудников
        int totalEmployees = employeeList.size();
        System.out.println("Общее количество сотрудников: " + totalEmployees);
        
        // Распределение по подразделениям
        System.out.println("\nРАСПРЕДЕЛЕНИЕ ПО ПОДРАЗДЕЛЕНИЯМ:");
        employeeList.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                employee -> employee.getWorkDivision().getDivisionTitle(),
                java.util.stream.Collectors.counting()
            ))
            .entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .forEach(entry -> 
                System.out.printf("  %-30s: %3d чел. (%.1f%%)\n",
                    entry.getKey(),
                    entry.getValue(),
                    (entry.getValue() * 100.0 / totalEmployees)
                )
            );
        
        // Финансовая статистика
        System.out.println("\nФИНАНСОВЫЕ ПОКАЗАТЕЛИ:");
        double averageSalary = employeeList.stream()
            .mapToDouble(emp -> emp.getMonthlyIncome().doubleValue())
            .average()
            .orElse(0.0);
        
        double minSalary = employeeList.stream()
            .mapToDouble(emp -> emp.getMonthlyIncome().doubleValue())
            .min()
            .orElse(0.0);
        
        double maxSalary = employeeList.stream()
            .mapToDouble(emp -> emp.getMonthlyIncome().doubleValue())
            .max()
            .orElse(0.0);
        
        System.out.printf("  Средний оклад: %.2f у.е.\n", averageSalary);
        System.out.printf("  Минимальный оклад: %.2f у.е.\n", minSalary);
        System.out.printf("  Максимальный оклад: %.2f у.е.\n", maxSalary);
        
        // Гендерная статистика
        System.out.println("\nГЕНДЕРНЫЙ СОСТАВ:");
        long maleCount = employeeList.stream()
            .filter(emp -> "Male".equalsIgnoreCase(emp.getSex()))
            .count();
        
        long femaleCount = employeeList.stream()
            .filter(emp -> "Female".equalsIgnoreCase(emp.getSex()))
            .count();
        
        System.out.printf("  Мужчины: %d чел. (%.1f%%)\n", 
                         maleCount, (maleCount * 100.0 / totalEmployees));
        System.out.printf("  Женщины: %d чел. (%.1f%%)\n", 
                         femaleCount, (femaleCount * 100.0 / totalEmployees));
        
        System.out.println("═".repeat(50));
    }
}