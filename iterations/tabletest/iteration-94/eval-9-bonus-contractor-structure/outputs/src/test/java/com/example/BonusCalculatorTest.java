package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class BonusCalculatorTest {

    private final BonusCalculator calculator = new BonusCalculator();

    @DisplayName("Sets the bonus percentage from level and department")
    @Description("""
        Employee is built from the Level and Department columns because Department needs a
        value set on the contractor row, and a value set cannot vary one part of a composite cell.
        Assumption: percentages are whole-number percent values (15 means 15%), not fractions.
        """)
    @TableTest("""
        Scenario                     | Level      | Department           | Bonus Percentage?
        Senior in sales              | SENIOR     | SALES                | 15
        Senior in engineering        | SENIOR     | ENGINEERING          | 12
        Junior in sales              | JUNIOR     | SALES                | 8
        Junior in engineering        | JUNIOR     | ENGINEERING          | 5
        Contractor in any department | CONTRACTOR | {SALES, ENGINEERING} | 0
        """)
    void setsBonusPercentageFromLevelAndDepartment(Level level, Department department, double bonusPercentage) {
        assertEquals(bonusPercentage, calculator.calculateBonusPercentage(new Employee(level, department)));
    }
}
