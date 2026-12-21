package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class InsuranceEvaluatorTest {

    private final InsuranceEvaluator evaluator = new InsuranceEvaluator();

    @DisplayName("Auto-approves a renewal without claims before any risk check")
    @Description("""
        Age does not decide the outcome for a claim-free renewal, so it varies across the row; age 800
        would exceed the risk limit for any other applicant, which shows the auto-approval is
        checked first. Premiums for the non-auto-approved rows are covered in detail by the
        pricing table.
        """)
    @TableTest("""
        Scenario                     | Applicant Type | Claim Count | Age           | Decision?     | Premium?
        Renewal without claims       | RENEWAL        | 0           | {18, 65, 800} | AUTO_APPROVED | 0.0
        Renewal with a claim         | RENEWAL        | 1           | 40            | APPROVED      | 138.0
        New applicant without claims | NEW            | 0           | 40            | APPROVED      | 108.0
        """)
    void autoApprovesRenewalWithoutClaims(
            String applicantType, int claimCount, int age, String decision, double premium) {
        assertEquals(
                new EvaluationResult(decision, premium),
                evaluator.evaluateApplication(applicantType, age, claimCount));
    }

    @DisplayName("Rejects an applicant whose risk exceeds the limit")
    @Description("""
        The risk score is not observable through evaluateApplication, so the limit is shown as a policy
        column that the method does not receive; the boundary rows only pass while the
        implementation's limit matches it. Age and claims both feed the risk, so the limit is
        straddled once through each. A rejection carries no premium.
        """)
    @TableTest("""
        Scenario                       | Applicant Type | Claim Count | Age | Max Risk Score (Policy) | Decision?
        Claims at the limit            | {NEW, RENEWAL} | 5           | 9   | 75                      | APPROVED
        Age pushes claims past limit   | {NEW, RENEWAL} | 5           | 10  | 75                      | REJECTED
        Age at the limit               | {NEW, RENEWAL} | 4           | 159 | 75                      | APPROVED
        Age past the limit with claims | {NEW, RENEWAL} | 4           | 160 | 75                      | REJECTED
        """)
    void rejectsApplicantAboveRiskLimit(
            String applicantType, int claimCount, int age, int maxRiskScore, String decision) {
        assertEquals(decision, evaluator.evaluateApplication(applicantType, age, claimCount).decision());
    }

    @DisplayName("Prices the premium by age band and claim count")
    @Description("""
        Applies to approved applicants only. Applicant type does not change the price once a claim
        exists, so those rows vary it. The senior age is a policy column that the method does not
        receive; the rows at 64 and 65 pass only while the implementation uses the same age.
        """)
    @TableTest("""
        Scenario               | Applicant Type | Age | Claim Count | Senior Age (Policy) | Premium?
        Day before senior band | NEW            | 64  | 0           | 65                  | 112.0
        Senior band begins     | NEW            | 65  | 0           | 65                  | 221.0
        Standard, no claims    | NEW            | 30  | 0           | 65                  | 106.0
        Standard, one claim    | {NEW, RENEWAL} | 30  | 1           | 65                  | 136.0
        Standard, two claims   | {NEW, RENEWAL} | 30  | 2           | 65                  | 166.0
        Senior, no claims      | NEW            | 70  | 0           | 65                  | 224.5
        Senior, one claim      | {NEW, RENEWAL} | 70  | 1           | 65                  | 277.0
        Senior, two claims     | {NEW, RENEWAL} | 70  | 2           | 65                  | 329.5
        """)
    void pricesPremiumByAgeBandAndClaims(
            String applicantType, int age, int claimCount, int seniorAge, double premium) {
        assertEquals(premium, evaluator.evaluateApplication(applicantType, age, claimCount).premium());
    }
}
