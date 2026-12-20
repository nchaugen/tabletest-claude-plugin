package com.example.loan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class LoanEvaluatorTest {

    private final LoanEvaluator evaluator = new LoanEvaluator();

    @DisplayName("Approves a credit score above the age-dependent minimum")
    @Description("""
        Seniors are applicants aged 65 and over. Assumption: "above" is strict for both
        minimums, so a score equal to the minimum is rejected. Stable income is held at true.
        The minimum is fixed inside the evaluator, so the column states it without passing it.
        """)
    @TableTest("""
        Scenario                       | Age | Credit Score | Stable Income | Score To Exceed (Policy) | Decision?
        Under 65, at the minimum       | 64  | 650          | true          | 650                      | REJECTED
        Under 65, just above           | 64  | 651          | true          | 650                      | APPROVED
        Senior, at the minimum         | 65  | 600          | true          | 600                      | REJECTED
        Senior, just above             | 65  | 601          | true          | 600                      | APPROVED
        Under 65, between the minimums | 64  | 620          | true          | 650                      | REJECTED
        Senior, between the minimums   | 65  | 620          | true          | 600                      | APPROVED
        """)
    void approvesScoreAboveAgeDependentMinimum(
            int age, int creditScore, Boolean stableIncome, int scoreToExceed, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, stableIncome));
    }

    @DisplayName("Decides on income once the credit score clears the minimum")
    @Description("""
        Credit score 700 is above the minimum for every age. Assumptions: known unstable
        income is rejected, and unknown income is sent to review rather than rejected.
        """)
    @TableTest("""
        Scenario                   | Age      | Credit Score | Stable Income | Decision?
        Stable income              | {40, 70} | 700          | true          | APPROVED
        Income known not stable    | {40, 70} | 700          | false         | REJECTED
        Income information missing | {40, 70} | 700          |               | PENDING_REVIEW
        """)
    void decidesOnIncomeOnceScoreClearsMinimum(
            int age, int creditScore, Boolean stableIncome, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, stableIncome));
    }

    @DisplayName("Rejects a credit score below the minimum whatever the income")
    @Description("""
        Scores are below the minimum for the applicant's age band, so missing income
        information is rejected rather than sent to review.
        """)
    @TableTest("""
        Scenario                             | Age | Credit Score | Stable Income | Score To Exceed (Policy) | Decision?
        Under 65, income known               | 40  | 620          | {true, false} | 650                      | REJECTED
        Under 65, income information missing | 40  | 620          |               | 650                      | REJECTED
        Senior, income known                 | 70  | 550          | {true, false} | 600                      | REJECTED
        Senior, income information missing   | 70  | 550          |               | 600                      | REJECTED
        """)
    void rejectsScoreBelowMinimumWhateverTheIncome(
            int age, int creditScore, Boolean stableIncome, int scoreToExceed, ApprovalResult decision) {
        assertEquals(decision, evaluator.evaluateLoan(age, creditScore, stableIncome));
    }
}
