package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class InsuranceEvaluatorTest {

    private final InsuranceEvaluator evaluator = new InsuranceEvaluator();

    @DisplayName("Auto-approves a renewal with no claims at no premium")
    @Description("""
        Assumption: any applicant type other than RENEWAL is treated as a new applicant (NEW is used here).
        The risk score is not observable, so decision and premium are verified together.
        """)
    @TableTest("""
        Scenario                       | Applicant Type | Age      | Claim Count | Decision?     | Premium?
        Renewal without claims         | RENEWAL        | {25, 70} | 0           | AUTO_APPROVED | 0
        New applicant without claims   | NEW            | 40       | 0           | APPROVED      | 108
        Renewal with a claim on record | RENEWAL        | 40       | 1           | APPROVED      | 138
        """)
    void autoApprovesRenewalWithoutClaims(
            String applicantType, int age, int claimCount, String decision, double premium) {
        EvaluationResult result = evaluator.evaluateApplication(applicantType, age, claimCount);
        assertEquals(decision, result.decision());
        assertEquals(premium, result.premium());
    }

    @DisplayName("Rejects an application whose risk score passes the maximum")
    @Description("""
        The risk score is not observable, so the rejection is verified through age and claim count together.
        Applicant type does not change the outcome once the applicant has claims.
        """)
    @TableTest("""
        Scenario                | Applicant Type | Age | Claim Count | Max Risk Score (Policy) | Decision? | Premium?
        Last score at the limit | {NEW, RENEWAL} | 9   | 5           | 75                      | APPROVED  | 250
        First score past it     | {NEW, RENEWAL} | 10  | 5           | 75                      | REJECTED  | 0
        """)
    void rejectsApplicationPastMaximumRiskScore(
            String applicantType, int age, int claimCount, int maxRiskScore,
            String decision, double premium) {
        EvaluationResult result = evaluator.evaluateApplication(applicantType, age, claimCount);
        assertEquals(decision, result.decision());
        assertEquals(premium, result.premium());
    }

    @DisplayName("Charges the senior premium from the senior age")
    @Description("""
        Applicant type does not change the premium; it is NEW where there are no claims, because a
        renewal without claims is auto-approved at no premium (see the first table).
        """)
    @TableTest("""
        Scenario               | Applicant Type | Age | Claim Count | Senior Age (Policy) | Premium?
        Standard, no claims    | NEW            | 40  | 0           | 65                  | 108
        Standard, one claim    | {NEW, RENEWAL} | 40  | 1           | 65                  | 138
        Standard, two claims   | {NEW, RENEWAL} | 40  | 2           | 65                  | 168
        Last age before senior | {NEW, RENEWAL} | 64  | 1           | 65                  | 142
        Senior, no claims      | NEW            | 65  | 0           | 65                  | 221
        Senior, one claim      | {NEW, RENEWAL} | 65  | 1           | 65                  | 273.5
        Senior, two claims     | {NEW, RENEWAL} | 65  | 2           | 65                  | 326
        """)
    void chargesSeniorPremiumFromSeniorAge(
            String applicantType, int age, int claimCount, int seniorAge, double premium) {
        assertEquals(premium, evaluator.evaluateApplication(applicantType, age, claimCount).premium());
    }
}
