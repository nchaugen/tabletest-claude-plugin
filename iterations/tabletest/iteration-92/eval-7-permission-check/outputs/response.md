I wrote a TableTest for `PermissionChecker.canPerform(...)`. It compiles and runs, and all 9 cases fail with `UnsupportedOperationException` because the stub still throws. That is the red state you wanted before implementing.

The test is in `src/test/java/com/example/PermissionCheckerTest.java` and is a single table over role and action:

| Scenario | Role | Action | Permitted? |
|---|---|---|---|
| Administrator, any action | ADMIN | {READ, WRITE, DELETE} | true |
| Regular user, non-destructive | USER | {READ, WRITE} | true |
| Regular user, destructive action | USER | DELETE | false |
| Guest, viewing | GUEST | READ | true |
| Guest, changing or removing | GUEST | {WRITE, DELETE} | false |

Value sets in the Action column expand the five rows into all 9 role/action pairs. I treated this as one rule varying along one axis, so I used one table.

I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`. I didn't touch `PermissionChecker`, so the stub is unchanged and still throws.

I assumed the three roles and three actions are the complete set, so every pair has a defined answer. The `@Description` records this. The formatter script didn't align the table. It reported the file as unformattable, but the build parsed the table fine.