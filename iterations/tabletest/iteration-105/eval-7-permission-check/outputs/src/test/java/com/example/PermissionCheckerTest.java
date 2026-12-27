package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class PermissionCheckerTest {

    private final PermissionChecker checker = new PermissionChecker();

    @DisplayName("Grants an action according to the role's permissions")
    @Description("""
        Assumes an action is either allowed or not; the checker has no failure mode for
        unknown roles or actions, as both are closed enums.
        """)
    @TableTest("""
        Scenario                       | Role  | Action                | Allowed?
        Administrator, every action    | ADMIN | {READ, WRITE, DELETE} | true
        Regular user, non-destructive  | USER  | {READ, WRITE}         | true
        Regular user, destructive      | USER  | DELETE                | false
        Guest, viewing                 | GUEST | READ                  | true
        Guest, changing or destroying  | GUEST | {WRITE, DELETE}       | false
        """)
    void grantsActionsPerRole(Role role, Action action, boolean allowed) {
        assertEquals(allowed, checker.canPerform(role, action));
    }
}
