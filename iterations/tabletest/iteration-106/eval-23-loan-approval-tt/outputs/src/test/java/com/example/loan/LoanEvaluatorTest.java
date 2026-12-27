package com.example.loan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class LoanEvaluatorTest {

    private final LoanEvaluator evaluator = new LoanEvaluator();

    @DisplayName("Decides a loan from credit score, age and income stability")
    @Description("""
        Assumptions: both thresholds are exclusive (a score must be above the threshold), unstable
        income above the threshold is rejected, and a score at or below the threshold is rejected
        even when income is unknown. Open: should a senior at exactly 600 be approved?
        Score Threshold (Policy) is fixed in the evaluator; it is a column to show where the rows
        straddle it and is not passed to the evaluator.
        """)
    @TableTest("""
        Scenario                               | Age          | Credit Score | Score Threshold (Policy) | Stable Income | Decision?
        Under 65, just above threshold         | {18, 40, 64} | 651          | 650                      | true          | APPROVED
        Under 65, at threshold                 | {18, 40, 64} | 650          | 650                      | {true, false} | REJECTED
        Under 65, at threshold, income unknown | 40           | 650          | 650                      |               | REJECTED
        Under 65, unstable income              | 40           | 651          | 650                      | false         | REJECTED
        Under 65, income unknown               | 40           | 651          | 650                      |               | PENDING_REVIEW
        Senior, just above threshold           | {65, 80}     | 601          | 600                      | true          | APPROVED
        Senior, at threshold                   | {65, 80}     | 600          | 600                      | {true, false} | REJECTED
        Senior, at threshold, income unknown   | 65           | 600          | 600                      |               | REJECTED
        Senior, unstable income                | 65           | 601          | 600                      | false         | REJECTED
        Senior, income unknown                 | 65           | 601          | 600                      |               | PENDING_REVIEW
        Last year before senior age            | 64           | 620          | 650                      | true          | REJECTED
        First senior age                       | 65           | 620          | 600                      | true          | APPROVED
        """)
    void decidesLoanFromScoreAgeAndIncome(
            int age, int creditScore, int scoreThreshold, Boolean stableIncome, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, stableIncome));
    }
}
