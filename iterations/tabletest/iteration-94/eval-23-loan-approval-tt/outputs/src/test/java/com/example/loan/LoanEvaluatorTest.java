package com.example.loan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class LoanEvaluatorTest {

    private final LoanEvaluator evaluator = new LoanEvaluator();

    @DisplayName("Approves a score only above the threshold for the applicant's age group")
    @Description("""
        Assumptions: "above" is strict, so a score equal to the threshold is rejected, for
        seniors as well. Applicants are senior from age 65 inclusive. Income is stable in every
        row, so only age and score decide the outcome.
        The threshold is policy and is not passed to the evaluator; the rows at and just above it
        show where it lies.
        """)
    @TableTest("""
        Scenario                        | Age | Credit Score | Threshold (Policy) | Stable Income | Decision?
        Adult at the threshold          | 64  | 650          | 650                | true          | REJECTED
        Adult just above the threshold  | 64  | 651          | 650                | true          | APPROVED
        Adult with a senior-level score | 64  | 620          | 650                | true          | REJECTED
        Senior with the same score      | 65  | 620          | 600                | true          | APPROVED
        Senior at the lower threshold   | 65  | 600          | 600                | true          | REJECTED
        Senior just above the threshold | 65  | 601          | 600                | true          | APPROVED
        """)
    void appliesTheCreditScoreThresholdForTheAgeGroup(
            int age, int creditScore, int thresholdPolicy, Boolean hasStableIncome, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, hasStableIncome));
    }

    @DisplayName("Decides on income once the score is above the threshold")
    @Description("""
        Assumptions: seniors also need stable income, and unknown income means a human review
        rather than a rejection. Age does not change the outcome here, so both age groups are
        listed in every row; 700 is above both thresholds.
        """)
    @TableTest("""
        Scenario                | Age      | Credit Score | Stable Income | Decision?
        Income confirmed stable | {30, 70} | 700          | true          | APPROVED
        Income confirmed absent | {30, 70} | 700          | false         | REJECTED
        Income not provided     | {30, 70} | 700          |               | PENDING_REVIEW
        """)
    void decidesOnIncomeForScoresAboveTheThreshold(
            int age, int creditScore, Boolean hasStableIncome, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, hasStableIncome));
    }

    @DisplayName("Rejects a score at or below the threshold whatever the income")
    @Description("""
        Assumption: a below-threshold score is rejected even when income is unknown, so it
        never reaches PENDING_REVIEW. Scores sit at the threshold of each age group.
        """)
    @TableTest("""
        Scenario                    | Age | Credit Score | Threshold (Policy) | Stable Income | Decision?
        Adult, income stable        | 30  | 650          | 650                | true          | REJECTED
        Adult, income absent        | 30  | 650          | 650                | false         | REJECTED
        Adult, income not provided  | 30  | 650          | 650                |               | REJECTED
        Senior, income stable       | 70  | 600          | 600                | true          | REJECTED
        Senior, income absent       | 70  | 600          | 600                | false         | REJECTED
        Senior, income not provided | 70  | 600          | 600                |               | REJECTED
        """)
    void rejectsScoresBelowTheThresholdRegardlessOfIncome(
            int age, int creditScore, int thresholdPolicy, Boolean hasStableIncome, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, hasStableIncome));
    }
}
