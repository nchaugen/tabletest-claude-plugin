I've written the TableTests for `TagFilter`. They compile and run, but all 28 cases fail, because the stub throws `UnsupportedOperationException("Not implemented yet")`. That is the only failure message in the results. So the tables parse and convert correctly, and the filtering logic is still unimplemented.

**Files**
- `build.gradle`: added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'`.
- `src/main/java/org/example/DefaultTagFilter.java`: a stub implementing `TagFilter`. `TagFilter` itself is an interface, so the tests need a concrete class.
- `src/test/java/org/example/TagFilterTest.java`: five tables, one per rule:
  1. **Category prefix** with no optional set: `tech` keeps `tech:` and `dev:` tags, and `business` keeps `biz:`. Any other category keeps its own `prefix:` tags, and a null category keeps everything. It also checks that near-misses like `technology:x`, `devops:z` and a bare `tech` are dropped, and that input order is preserved.
  2. **Optional categories**: one or several optional categories, optional on `tech`, `business` and other categories, an empty set, a null set, and a null category with an optional set.
  3. **Empty tags**: always dropped, for every category kind including null.
  4. **Special characters**: pipes, brackets and newlines such as `tech:java\nEnterprise Edition` are kept as-is. A prefix that only appears after a newline doesn't match.
  5. **Empty input list**: returns an empty list.

**Assumptions** (also recorded in the `@Description` annotations)
- Prefix matching is case-sensitive and needs the colon.
- An optional category matches the tag's own prefix literally. Optional `tech` keeps `tech:` tags but not `dev:` tags.
- A tag with no colon is never kept through an optional category.
- A null category drops empty tags too, since "never kept, whatever the category" wins over "unfiltered".
- Input order is preserved.
- In the newline table, `\\n` in a cell stands for a real newline. The test converts it before calling the filter and before comparing the results.