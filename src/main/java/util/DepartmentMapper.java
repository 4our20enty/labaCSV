package util;

import entity.Division;

/**
 * Утилитарный класс для сопоставления кодов подразделений с объектами Division.
 * Обеспечивает централизованное управление структурой организации.
 */
public class DepartmentMapper {
    
    /**
     * Сопоставляет буквенный код подразделения с соответствующим объектом Division.
     * Генерирует уникальный идентификатор на основе хэш-кода названия.
     */
    public static Division getDivisionByCode(String departmentCode) {
        if (departmentCode == null || departmentCode.trim().isEmpty()) {
            return createDefaultDivision();
        }
        
        String normalizedCode = departmentCode.trim().toUpperCase();
        String divisionName;
        long divisionId;
        
        // Маппинг кодов на названия подразделений
        switch (normalizedCode) {
            case "A":
                divisionName = "Департамент разработки ПО";
                break;
            case "B":
                divisionName = "Департамент контроля качества";
                break;
            case "C":
                divisionName = "Аналитический департамент";
                break;
            case "D":
                divisionName = "Маркетинговый департамент";
                break;
            case "E":
                divisionName = "Коммерческий департамент";
                break;
            case "F":
                divisionName = "Кадровый департамент";
                break;
            case "G":
                divisionName = "Финансовый департамент";
                break;
            case "H":
                divisionName = "Технический департамент";
                break;
            case "I":
                divisionName = "Отдел логистики";
                break;
            case "J":
                divisionName = "Юридический отдел";
                break;
            case "K":
                divisionName = "Отдел исследований и разработок";
                break;
            case "L":
                divisionName = "Отдел клиентского обслуживания";
                break;
            default:
                divisionName = "Неопределенный отдел (код: " + normalizedCode + ")";
                break;
        }
        
        // Генерация стабильного ID на основе названия подразделения
        divisionId = generateDivisionId(divisionName);
        
        return new Division(divisionId, divisionName);
    }
    
    /**
     * Получает полный список всех доступных подразделений в системе.
     */
    public static java.util.List<Division> getAllAvailableDivisions() {
        java.util.List<Division> divisions = new java.util.ArrayList<>();
        String[] codes = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"};
        
        for (String code : codes) {
            divisions.add(getDivisionByCode(code));
        }
        
        return divisions;
    }
    
    /**
     * Проверяет, существует ли подразделение с указанным кодом.
     */
    public static boolean isValidDepartmentCode(String departmentCode) {
        if (departmentCode == null || departmentCode.trim().isEmpty()) {
            return false;
        }
        
        String normalizedCode = departmentCode.trim().toUpperCase();
        String[] validCodes = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"};
        
        for (String validCode : validCodes) {
            if (validCode.equals(normalizedCode)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Возвращает дефолтное подразделение для случаев, когда код не указан или некорректен.
     */
    private static Division createDefaultDivision() {
        return new Division(999999L, "Не указано");
    }
    
    /**
     * Генерирует уникальный идентификатор подразделения на основе его названия.
     * Использует хэш-код строки для обеспечения стабильности.
     */
    private static long generateDivisionId(String divisionName) {
        // Используем абсолютное значение хэш-кода для генерации ID
        long hashId = Math.abs((long) divisionName.hashCode());
        
        // Добавляем префикс для отличия от случайных чисел
        long prefix = 1000000L; // 7-значное число как основа
        return prefix + (hashId % 900000L); // Ограничиваем диапазоном 1,000,000-1,899,999
    }
    
    /**
     * Получает буквенный код по названию подразделения.
     * Обратная операция к getDivisionByCode().
     */
    public static String getCodeByDivisionName(String divisionName) {
        if (divisionName == null) {
            return "?";
        }
        
        java.util.Map<String, String> mapping = new java.util.HashMap<>();
        mapping.put("Департамент разработки ПО", "A");
        mapping.put("Департамент контроля качества", "B");
        mapping.put("Аналитический департамент", "C");
        mapping.put("Маркетинговый департамент", "D");
        mapping.put("Коммерческий департамент", "E");
        mapping.put("Кадровый департамент", "F");
        mapping.put("Финансовый департамент", "G");
        mapping.put("Технический департамент", "H");
        mapping.put("Отдел логистики", "I");
        mapping.put("Юридический отдел", "J");
        mapping.put("Отдел исследований и разработок", "K");
        mapping.put("Отдел клиентского обслуживания", "L");
        
        return mapping.getOrDefault(divisionName, "?");
    }
}