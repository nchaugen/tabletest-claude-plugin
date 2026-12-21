package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class InsuranceEvaluatorTest {

    private final InsuranceEvaluator evaluator = new InsuranceEvaluator();

    @DisplayName("Auto-approves a renewal without claims at no premium")
    @Description("""
        The risk score is not observable, so the decision and the premium are verified together.
        Assumes "NEW" as the applicant type of a first-time applicant; any type other than
        "RENEWAL" is treated alike by the code.
        """)
    @TableTest("""
        Scenario                    | Applicant Type | Age              | Claim Count | Decision?     | Premium?
        Renewal with a clean record | RENEWAL        | {18, 40, 65, 90} | 0           | AUTO_APPROVED | 0
        Renewal with a claim        | RENEWAL        | 40               | 1           | APPROVED      | 138
        New applicant, clean record | NEW            | 40               | 0           | APPROVED      | 108
        """)
    void autoApprovesRenewalWithoutClaims(
            String applicantType, int age, int claimCount, String decision, double premium) {
        assertEvaluation(applicantType, age, claimCount, decision, premium);
    }

    @DisplayName("Rejects an applicant whose risk score passes the limit")
    @Description("""
        The risk score (age in decades plus 15 per claim) is not observable, and the limit of 75 is
        a constant inside the evaluator, so the rows reach it through age and claims: with 5 claims
        the score is 75 only for ages under 10. Age 9 is not a realistic applicant; it is the only
        way to place a row exactly on the limit.
        """)
    @TableTest("""
        Scenario                   | Applicant Type | Age          | Claim Count | Decision? | Premium?
        Four claims, adult         | NEW            | 64           | 4           | APPROVED  | 232
        Score exactly on the limit | NEW            | 9            | 5           | APPROVED  | 250
        Score one decade past      | {NEW, RENEWAL} | {10, 30, 70} | 5           | REJECTED  | 0
        """)
    void rejectsApplicantAboveRiskLimit(
            String applicantType, int age, int claimCount, String decision, double premium) {
        assertEvaluation(applicantType, age, claimCount, decision, premium);
    }

    @DisplayName("Prices the premium by age band and claim count")
    @Description("""
        The risk score is not observable, so the age band and the premium are verified together.
        Applicant type is held at NEW so that the renewal auto-approval does not apply.
        """)
    @TableTest("""
        Scenario                        | Age | Claim Count | Senior Age (Policy) | Premium?
        No claims                       | 30  | 0           | 65                  | 106
        One claim                       | 30  | 1           | 65                  | 136
        Two claims                      | 30  | 2           | 65                  | 166
        Last age in the sixth decade    | 59  | 0           | 65                  | 110
        First age in the seventh decade | 60  | 0           | 65                  | 112
        Last age before the senior band | 64  | 1           | 65                  | 142
        First age of the senior band    | 65  | 1           | 65                  | 273.5
        Senior with no claims           | 90  | 0           | 65                  | 231.5
        Senior with two claims          | 80  | 2           | 65                  | 333
        """)
    void pricesPremiumByAgeBand(int age, int claimCount, int seniorAge, double premium) {
        // The senior age is fixed inside the evaluator; the column states the boundary the rows straddle.
        assertEvaluation("NEW", age, claimCount, "APPROVED", premium);
    }

    private void assertEvaluation(
            String applicantType, int age, int claimCount, String decision, double premium) {
        EvaluationResult result = evaluator.evaluateApplication(applicantType, age, claimCount);
        assertEquals(decision, result.decision());
        assertEquals(premium, result.premium(), 0.001);
    }
}
