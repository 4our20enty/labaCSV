package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Утилитарный класс для преобразования строковых представлений дат
 * в объекты LocalDate. Поддерживает несколько форматов дат.
 */
public class DateUtil {
    
    // Поддерживаемые форматы дат в порядке приоритета
    private static final DateTimeFormatter[] SUPPORTED_FORMATS = {
        DateTimeFormatter.ofPattern("dd.MM.yyyy"),    // 15.03.1990
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),    // 15/03/1990
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),    // 1990-03-15
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),    // 03/15/1990
        DateTimeFormatter.ofPattern("dd-MMM-yyyy"),   // 15-Mar-1990
        DateTimeFormatter.ofPattern("dd.M.yyyy"),     // 15.3.1990 (без ведущего нуля)
        DateTimeFormatter.ofPattern("d.MM.yyyy")      // 15.03.1990 (день без нуля)
    };
    
    /**
     * Преобразует строковое представление даты в объект LocalDate.
     * Пытается использовать все поддерживаемые форматы по порядку.
     */
    public static LocalDate parseDateString(String dateString) {
        // Проверка на null или пустую строку
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        String cleanedDate = dateString.trim();
        
        // Логирование попыток парсинга для отладки
        System.out.println("Попытка парсинга даты: '" + cleanedDate + "'");
        
        // Попытка парсинга каждым из поддерживаемых форматов
        for (int i = 0; i < SUPPORTED_FORMATS.length; i++) {
            try {
                LocalDate parsedDate = LocalDate.parse(cleanedDate, SUPPORTED_FORMATS[i]);
                System.out.println(" Дата распознана (формат " + (i+1) + "): " + parsedDate);
                return parsedDate;
            } catch (DateTimeParseException parseError) {
                // Продолжаем пробовать другие форматы
                System.out.println(" Формат " + (i+1) + " не подошел");
            }
        }
        
        // Если ни один формат не подошел
        String errorMessage = String.format(
            "Не удалось распознать дату: '%s'. Поддерживаемые форматы:\n" +
            "1. ДД.ММ.ГГГГ (например: 15.03.1990)\n" +
            "2. ДД/ММ/ГГГГ (например: 15/03/1990)\n" +
            "3. ГГГГ-ММ-ДД (например: 1990-03-15)\n" +
            "4. ММ/ДД/ГГГГ (например: 03/15/1990)\n" +
            "5. ДД-МММ-ГГГГ (например: 15-Mar-1990)",
            cleanedDate
        );
        
        throw new IllegalArgumentException(errorMessage);
    }
    
    /**
     * Проверяет, является ли строка корректной датой.
     */
    public static boolean isValidDateString(String dateString) {
        try {
            parseDateString(dateString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Преобразует объект LocalDate в строку в стандартном формате (ДД.ММ.ГГГГ).
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
    
    /**
     * Преобразует объект LocalDate в строку в указанном формате.
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null || pattern == null) {
            return "";
        }
        try {
            return date.format(DateTimeFormatter.ofPattern(pattern));
        } catch (IllegalArgumentException e) {
            return formatDate(date); // Возвращаем в стандартном формате при ошибке
        }
    }
    
    /**
     * Проверяет, представляет ли строка дату в формате ДД.ММ.ГГГГ.
     */
    public static boolean isInEuropeanFormat(String dateString) {
        if (dateString == null) {
            return false;
        }
        // Регулярное выражение для формата ДД.ММ.ГГГГ
        return dateString.matches("^\\d{1,2}\\.\\d{1,2}\\.\\d{4}$");
    }
    
    /**
     * Пытается исправить распространенные ошибки в формате даты.
     * Например, заменяет точки на дефисы или наоборот.
     */
    public static String tryFixDateFormat(String dateString) {
        if (dateString == null) {
            return null;
        }
        
        String cleaned = dateString.trim();
        
        // Замена дефисов на точки (1990-03-15 -> 1990.03.15)
        if (cleaned.matches("^\\d{4}-\\d{1,2}-\\d{1,2}$")) {
            return cleaned.replace('-', '.');
        }
        
        // Замена слешей на точки (15/03/1990 -> 15.03.1990)
        if (cleaned.matches("^\\d{1,2}/\\d{1,2}/\\d{4}$")) {
            return cleaned.replace('/', '.');
        }
        
        // Если дата в формате ММ/ДД/ГГГГ, меняем местами день и месяц
        if (cleaned.matches("^\\d{1,2}/\\d{1,2}/\\d{4}$")) {
            String[] parts = cleaned.split("/");
            if (parts.length == 3) {
                // Проверяем, действительно ли это американский формат
                int month = Integer.parseInt(parts[0]);
                int day = Integer.parseInt(parts[1]);
                if (month > 12 && day <= 12) {
                    // Месяц больше 12, значит это европейский формат
                    return cleaned.replace('/', '.');
                } else if (month <= 12 && day > 12) {
                    // День больше 12, значит это американский формат, меняем местами
                    return parts[1] + "." + parts[0] + "." + parts[2];
                }
            }
        }
        
        return cleaned; // Возвращаем исходную строку, если не можем исправить
    }
}