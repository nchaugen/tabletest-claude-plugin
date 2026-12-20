package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class PermissionCheckerTest {

    private final PermissionChecker checker = new PermissionChecker();

    @DisplayName("Permits or denies an action according to the caller's role")
    @Description("""
        Assumption: the roles are exhaustive (ADMIN, USER, GUEST) and every role/action pair
        has a defined answer, so each pair is covered by exactly one row.
        """)
    @TableTest("""
        Scenario                         | Role  | Action                | Permitted?
        Administrator, any action        | ADMIN | {READ, WRITE, DELETE} | true
        Regular user, non-destructive    | USER  | {READ, WRITE}         | true
        Regular user, destructive action | USER  | DELETE                | false
        Guest, viewing                   | GUEST | READ                  | true
        Guest, changing or removing      | GUEST | {WRITE, DELETE}       | false
        """)
    void permitsActionByRole(Role role, Action action, boolean permitted) {
        assertEquals(permitted, checker.canPerform(role, action));
    }
}
