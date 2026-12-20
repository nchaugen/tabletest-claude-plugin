package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class InsuranceEvaluatorTest {

    private final InsuranceEvaluator evaluator = new InsuranceEvaluator();

    @DisplayName("Auto-approves a renewal with no claims at no premium")
    @Description("""
        The risk score is not observable, so the decision and the premium are verified together.
        Age is ignored by the auto-approval, so it varies across the rows it claims not to read.
        """)
    @TableTest("""
        Scenario                     | Applicant Type | Age          | Claim Count | Decision?     | Premium?
        Renewal without claims       | RENEWAL        | {18, 40, 80} | 0           | AUTO_APPROVED | 0
        New applicant without claims | NEW            | 40           | 0           | APPROVED      | 108
        Renewal with a claim         | RENEWAL        | 40           | 1           | APPROVED      | 138
        """)
    void autoApprovesRenewalWithoutClaims(String applicantType, int age, int claimCount,
                                          String decision, double premium) {
        assertResult(decision, premium, evaluator.evaluateApplication(applicantType, age, claimCount));
    }

    @DisplayName("Rejects an application whose risk score passes the threshold")
    @Description("""
        The risk score is not observable, so its boundary is reached through age and claim count
        (one claim adds 15 points, ten years of age add 1). Applicant type is ignored by the
        rejection, so both types appear in every row.
        """)
    @TableTest("""
        Scenario                    | Applicant Type | Age | Claim Count | Max Risk Score (Policy) | Decision? | Premium?
        Last score at the threshold | {NEW, RENEWAL} | 9   | 5           | 75                      | APPROVED  | 250
        First score past it         | {NEW, RENEWAL} | 10  | 5           | 75                      | REJECTED  | 0
        Senior past the threshold   | {NEW, RENEWAL} | 70  | 5           | 75                      | REJECTED  | 0
        """)
    void rejectsApplicationPastRiskThreshold(String applicantType, int age, int claimCount,
                                             int maxRiskScore, String decision, double premium) {
        assertResult(decision, premium, evaluator.evaluateApplication(applicantType, age, claimCount));
    }

    @DisplayName("Prices an approved application from its age band and claim history")
    @Description("""
        The risk score is not observable, so premium is verified against age and claim count.
        Applicant type is ignored by pricing; renewals with no claims are auto-approved, so the
        no-claims rows use a new applicant.
        """)
    @TableTest("""
        Scenario             | Applicant Type | Age | Claim Count | Senior Age (Policy) | Premium?
        Standard, no claims  | NEW            | 40  | 0           | 65                  | 108
        Standard, one claim  | {NEW, RENEWAL} | 40  | 1           | 65                  | 138
        Standard, two claims | {NEW, RENEWAL} | 40  | 2           | 65                  | 168
        Last standard age    | {NEW, RENEWAL} | 64  | 1           | 65                  | 142
        First senior age     | {NEW, RENEWAL} | 65  | 1           | 65                  | 273.5
        Senior, no claims    | NEW            | 70  | 0           | 65                  | 224.5
        Senior, one claim    | {NEW, RENEWAL} | 70  | 1           | 65                  | 277
        Senior, two claims   | {NEW, RENEWAL} | 70  | 2           | 65                  | 329.5
        """)
    void pricesApprovedApplicationByAgeBand(String applicantType, int age, int claimCount,
                                            int seniorAge, double premium) {
        // Senior Age is a policy constant the evaluator hardcodes; the boundary rows pin it.
        assertEquals(premium, evaluator.evaluateApplication(applicantType, age, claimCount).premium(), 0.001);
    }

    private static void assertResult(String decision, double premium, EvaluationResult result) {
        assertEquals(decision, result.decision());
        assertEquals(premium, result.premium(), 0.001);
    }
}
