package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class PermissionCheckerTest {

    private final PermissionChecker checker = new PermissionChecker();

    @DisplayName("Allows or denies an action according to the caller's role")
    @Description("""
        Assumption: the three roles and three actions are the complete sets, so every
        role/action pair is covered. Rows with a value set group pairs that share an outcome.
        """)
    @TableTest("""
        Scenario                  | Role  | Action                | Allowed?
        Administrator, any action | ADMIN | {READ, WRITE, DELETE} | true
        User, non-destructive     | USER  | {READ, WRITE}         | true
        User, destructive         | USER  | DELETE                | false
        Guest, viewing            | GUEST | READ                  | true
        Guest, modifying          | GUEST | {WRITE, DELETE}       | false
        """)
    void allowsOrDeniesActionByRole(Role role, Action action, boolean allowed) {
        assertEquals(allowed, checker.canPerform(role, action));
    }
}
