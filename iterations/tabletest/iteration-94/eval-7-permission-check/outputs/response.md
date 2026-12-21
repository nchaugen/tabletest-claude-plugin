I wrote the TableTest in `src/test/java/com/example/PermissionCheckerTest.java`. It compiles and runs, and all 9 generated cases fail with `UnsupportedOperationException` because the stub throws. That's the intended red state.

The table is one rule, "allowed by role and action", in five rows:

| Scenario | Role | Action | Allowed? |
|---|---|---|---|
| Administrator, any action | ADMIN | {READ, WRITE, DELETE} | true |
| User, non-destructive | USER | {READ, WRITE} | true |
| User, destructive | USER | DELETE | false |
| Guest, viewing | GUEST | READ | true |
| Guest, modifying | GUEST | {WRITE, DELETE} | false |

Rows with a value set group role/action pairs that share an outcome. The five rows expand to 9 cases, which cover every role/action pair.

I also made two other changes:
- **`build.gradle`:** I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'`. Nothing else in the build file changed.
- **`PermissionChecker`:** I left it as the original throwing stub, so the permission logic is not implemented.

**Assumption:** `Role` and `Action` are the complete sets, and an unlisted pair such as GUEST/WRITE is denied. The `@Description` records this. I didn't add null-input or unknown-role tests, since the enums are closed and the rules don't mention them.