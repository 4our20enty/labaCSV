package entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;


public class Human {
    private long personnelNumber;       // Табельный номер сотрудника
    private String fullName;            // Фамилия Имя Отчество
    private String sex;                 // Пол сотрудника
    private Division workDivision;      // Структурное подразделение
    private BigDecimal monthlyIncome;   // Ежемесячный оклад
    private LocalDate dateOfBirth;      // Дата рождения
    
   
    public Human(long personnelNumber, String fullName, String sex,
                 Division workDivision, BigDecimal monthlyIncome, 
                 LocalDate dateOfBirth) {
        this.personnelNumber = personnelNumber;
        this.fullName = fullName;
        this.sex = sex;
        this.workDivision = workDivision;
        this.monthlyIncome = monthlyIncome;
        this.dateOfBirth = dateOfBirth;
    }
    
    /**
     * Получить табельный номер сотрудника.
     */
    public long getPersonnelNumber() {
        return personnelNumber;
    }
    
    /**
     * Получить полное имя сотрудника.
     */
    public String getFullName() {
        return fullName;
    }
    
    /**
     * Получить пол сотрудника.
     */
    public String getSex() {
        return sex;
    }
    
    /**
     * Получить информацию о подразделении сотрудника.
     */
    public Division getWorkDivision() {
        return workDivision;
    }
    
    /**
     * Получить размер ежемесячного оклада.
     */
    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }
    
    /**
     * Получить дату рождения сотрудника.
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    /**
     * Установить новый табельный номер.
     */
    public void setPersonnelNumber(long personnelNumber) {
        this.personnelNumber = personnelNumber;
    }
    
    /**
     * Изменить полное имя сотрудника.
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    /**
     * Изменить пол сотрудника.
     */
    public void setSex(String sex) {
        this.sex = sex;
    }
    
    /**
     * Изменить рабочее подразделение сотрудника.
     */
    public void setWorkDivision(Division workDivision) {
        this.workDivision = workDivision;
    }
    
    /**
     * Установить новый размер оклада.
     */
    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }
    
    /**
     * Изменить дату рождения сотрудника.
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    /**
     * Сравнивает текущего сотрудника с другим объектом.
     * Два сотрудника считаются равными, если совпадают все их поля.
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
        
        // Приведение типа и детальное сравнение всех полей
        Human otherHuman = (Human) obj;
        return personnelNumber == otherHuman.personnelNumber &&
               Objects.equals(fullName, otherHuman.fullName) &&
               Objects.equals(sex, otherHuman.sex) &&
               Objects.equals(workDivision, otherHuman.workDivision) &&
               Objects.equals(monthlyIncome, otherHuman.monthlyIncome) &&
               Objects.equals(dateOfBirth, otherHuman.dateOfBirth);
    }
    
    /**
     * Вычисляет хэш-код сотрудника на основе всех его полей.
     */
    @Override
    public int hashCode() {
        return Objects.hash(personnelNumber, fullName, sex, 
                           workDivision, monthlyIncome, dateOfBirth);
    }
    
    /**
     * Возвращает строковое представление сотрудника.
     * Формат: "Сотрудник[таб.номер=XXX, ФИО='YYY', подразделение=ZZZ, оклад=AAA, дата.рождения=BBB]"
     */
    @Override
    public String toString() {
        return "Сотрудник[" +
               "таб.номер=" + personnelNumber + 
               ", ФИО='" + fullName + '\'' +
               ", пол='" + sex + '\'' +
               ", подразделение=" + workDivision +
               ", оклад=" + monthlyIncome +
               ", дата.рождения=" + dateOfBirth +
               ']';
    }
}