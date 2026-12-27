package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class InsuranceEvaluatorTest {

    private final InsuranceEvaluator evaluator = new InsuranceEvaluator();

    @DisplayName("Decides the application outcome from applicant type, age and claims")
    @Description("""
        The risk score is not observable, so the rejection limit is shown as a policy column and
        reached through age and claim count; an accessor for the score would allow a separate table.
        Assumption: any applicant type other than RENEWAL is treated like NEW.
        Age and applicant type are shown not to matter wherever a value set appears.
        """)
    @TableTest("""
        Scenario                          | Applicant Type | Age      | Claim Count | Max Risk Score (Policy) | Decision?
        Renewal with a clean record       | RENEWAL        | {25, 70} | 0           | 75                      | AUTO_APPROVED
        New applicant with a clean record | NEW            | {25, 70} | 0           | 75                      | APPROVED
        Renewal after a claim             | RENEWAL        | 25       | 1           | 75                      | APPROVED
        Last score inside the limit       | {NEW, RENEWAL} | 9        | 5           | 75                      | APPROVED
        First score past the limit        | {NEW, RENEWAL} | 10       | 5           | 75                      | REJECTED
        """)
    void decidesApplicationOutcome(
            String applicantType, int age, int claimCount, int maxRiskScore, String decision) {
        assertEquals(decision, evaluator.evaluateApplication(applicantType, age, claimCount).decision());
    }

    @DisplayName("Charges a premium from age and claims, with a higher base from age 65")
    @Description("""
        The risk score is not observable, so premium is verified through age and claim count together.
        Renewals with a clean record and rejected applications are charged nothing.
        """)
    @TableTest("""
        Scenario                         | Applicant Type | Age      | Claim Count | Senior Age (Policy) | Premium?
        Age 39, clean record             | NEW            | 39       | 0           | 65                  | 106.0
        Next decade of age               | NEW            | 40       | 0           | 65                  | 108.0
        One claim                        | NEW            | 39       | 1           | 65                  | 136.0
        Two claims                       | NEW            | 39       | 2           | 65                  | 166.0
        Day before the senior age        | NEW            | 64       | 0           | 65                  | 112.0
        At the senior age                | NEW            | 65       | 0           | 65                  | 221.0
        Senior in the next decade of age | NEW            | 70       | 0           | 65                  | 224.5
        Senior with a claim              | NEW            | 70       | 1           | 65                  | 277.0
        Renewal after a claim            | RENEWAL        | 39       | 1           | 65                  | 136.0
        Renewal with a clean record      | RENEWAL        | {25, 70} | 0           | 65                  | 0.0
        Risk past the limit              | NEW            | 10       | 5           | 65                  | 0.0
        """)
    void chargesPremium(
            String applicantType, int age, int claimCount, int seniorAge, double premium) {
        assertEquals(premium, evaluator.evaluateApplication(applicantType, age, claimCount).premium(), 0.001);
    }
}
