package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

import java.util.Map;

public class BonusCalculatorTest {

    private final BonusCalculator calculator = new BonusCalculator();

    @DisplayName("Awards a bonus percentage from the employee's level and department")
    @Description("""
        Percentages are whole-number percent (15.0 means 15%), an assumption the spec leaves open.
        Contractors receive nothing in either department, so both are listed for that row.
        """)
    @TableTest("""
        Scenario                     | Employee                                                                               | Bonus Percentage?
        Senior in sales              | [level: SENIOR, department: SALES]                                                     | 15.0
        Senior in engineering        | [level: SENIOR, department: ENGINEERING]                                               | 12.0
        Junior in sales              | [level: JUNIOR, department: SALES]                                                     | 8.0
        Junior in engineering        | [level: JUNIOR, department: ENGINEERING]                                               | 5.0
        Contractor in any department | {[level: CONTRACTOR, department: SALES], [level: CONTRACTOR, department: ENGINEERING]} | 0.0
        """)
    void awardsBonusPercentageByLevelAndDepartment(Employee employee, double bonusPercentage) {
        assertEquals(bonusPercentage, calculator.calculateBonusPercentage(employee));
    }

    @TypeConverter
    public static Employee parseEmployee(Map<String, String> fields) {
        return new Employee(
            Level.valueOf(fields.get("level")),
            Department.valueOf(fields.get("department")));
    }
}
