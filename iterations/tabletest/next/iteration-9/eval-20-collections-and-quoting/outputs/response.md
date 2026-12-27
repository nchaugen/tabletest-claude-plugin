I wrote the tests in `src/test/java/org/example/TagFilterTest.java`. They compile, and all 38 generated cases fail with `UnsupportedOperationException`, because the filter is still a stub. That is the expected state before implementing.

I also made two supporting changes:
- **Stub class:** `TagFilter` is an interface, so I added `PrefixTagFilter`, a stub that throws `UnsupportedOperationException`. The tests instantiate it.
- **Dependency:** I added `org.tabletest:tabletest-junit:1.3.0` to `build.gradle`.

**Tables**
- **Category matching:**
  - Covers tech (`tech:` and `dev:`), business (`biz:`) and other categories.
  - Lookalike prefixes such as `technology:`, `tech` with no colon and `Tech:` are not kept.
  - A prefix that isn't at the start of the tag is not kept.
  - Order is preserved.
- **Optional categories:**
  - Null and empty optional sets behave the same as no optional.
  - Covers one and several optional categories, an optional entry that matches no tag, and one that repeats the category (no duplicates).
  - An optional entry whose name only resembles a prefix, such as `operations:x` for `ops`, adds nothing.
- **Null category:** all tags are kept, with null, empty or populated optional.
- **Empty tags:** dropped for every category, including null.
- **Special characters:** pipes, brackets and newlines such as `tech:java\nEnterprise Edition` are preserved. The table writes the newline as `\\n`, and the test converts it to a real newline before calling the filter.
- **Empty list:** returns an empty list, with and without a category and optional set.

**Assumptions** (also recorded in the `@Description` of the affected tables)
1. An empty tag is dropped even when the category is null. "Never kept, whatever the category" and "null returns all" conflict, so I let the first rule win.
2. An optional entry names exactly one prefix. `{tech}` adds `tech:` tags only, not `dev:` tags.
3. Matching is case-sensitive and uses the full prefix including the colon.
4. Output keeps the input order, with no regrouping by category and no duplicates.
5. An empty-string category is not tested, because the spec doesn't say what it means.

Not run: the formatter's parse check. The formatter realigned the file, and Gradle then ran all 38 cases, so the tables do parse.