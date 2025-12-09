package entity;

import java.util.Objects;

/**
 * Класс, представляющий структурное подразделение организации.
 * Содержит информацию об идентификаторе и названии подразделения.
 */
public class Division {
    private long divisionCode;  // Уникальный код подразделения
    private String divisionTitle;  // Наименование подразделения
    
    /**
     * Конструктор для создания нового подразделения.
     * 
     * @param divisionCode уникальный числовой идентификатор подразделения
     * @param divisionTitle официальное название подразделения
     */
    public Division(long divisionCode, String divisionTitle) {
        this.divisionCode = divisionCode;
        this.divisionTitle = divisionTitle;
    }
    
    /**
     * Получить уникальный код подразделения.
     * 
     * @return числовой идентификатор подразделения
     */
    public long getDivisionCode() {
        return divisionCode;
    }
    
    /**
     * Получить название подразделения.
     * 
     * @return строковое наименование подразделения
     */
    public String getDivisionTitle() {
        return divisionTitle;
    }
    
    /**
     * Установить новый код подразделения.
     * 
     * @param divisionCode новый уникальный идентификатор
     */
    public void setDivisionCode(long divisionCode) {
        this.divisionCode = divisionCode;
    }
    
    /**
     * Изменить название подразделения.
     * 
     * @param divisionTitle новое наименование подразделения
     */
    public void setDivisionTitle(String divisionTitle) {
        this.divisionTitle = divisionTitle;
    }
    
    /**
     * Сравнивает текущее подразделение с другим объектом.
     * Два подразделения считаются равными, если совпадают их коды и названия.
     * 
     * @param obj объект для сравнения
     * @return true если подразделения равны, иначе false
     */
    @Override
    public boolean equals(Object obj) {
        // Проверка ссылочного равенства
        if (this == obj) {
            return true;
        }
        
        // Проверка на null и совпадение классов
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        
        // Приведение типа и сравнение полей
        Division otherDivision = (Division) obj;
        return divisionCode == otherDivision.divisionCode &&
               Objects.equals(divisionTitle, otherDivision.divisionTitle);
    }
    
    /**
     * Вычисляет хэш-код подразделения на основе его кода и названия.
     * 
     * @return хэш-код объекта
     */
    @Override
    public int hashCode() {
        return Objects.hash(divisionCode, divisionTitle);
    }
    
    /**
     * Возвращает строковое представление подразделения.
     * Формат: "Подразделение[код=XXX, название='YYY']"
     * 
     * @return строковое описание подразделения
     */
    @Override
    public String toString() {
        return "Подразделение[код=" + divisionCode + 
               ", название='" + divisionTitle + "']";
    }
}
