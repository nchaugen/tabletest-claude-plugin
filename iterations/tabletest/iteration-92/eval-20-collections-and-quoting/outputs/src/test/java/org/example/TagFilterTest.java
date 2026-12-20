package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TagFilterTest {

    private final TagFilter tagFilter = new DefaultTagFilter();

    @DisplayName("Keeps only tags carrying the prefix that belongs to the category")
    @Description("""
        Order of the input tags is preserved in the result. Prefix matching is case-sensitive and
        needs the colon, so "technology:x" and a bare "tech" do not match "tech".
        Assumption: a null category returns every non-empty tag (see the empty-tag table).
        """)
    @TableTest("""
        Scenario                       | Category | Tags                                                                              | Kept Tags?
        Tech accepts tech and dev      | tech     | ["biz:sales", "dev:go", "ops:x", "tech:java", "technology:y", "devops:z", "tech"] | ["dev:go", "tech:java"]
        Business accepts biz only      | business | ["biz:sales", "business:x", "biz", "tech:java"]                                   | ["biz:sales"]
        Other category uses own prefix | ops      | ["ops:x", "operations:y", "ops", "tech:java"]                                     | ["ops:x"]
        No category                    |          | ["biz:sales", "tech:java", "ops:x", "plain"]                                      | ["biz:sales", "tech:java", "ops:x", "plain"]
        No tag matches                 | ops      | ["tech:java", "biz:sales"]                                                        | []
        """)
    void filtersTagsByCategoryPrefix(String category, List<String> tags, List<String> keptTags) {
        assertEquals(keptTags, tagFilter.filterTags(tags, category, null));
    }

    @DisplayName("Keeps tags of optional categories in addition to the category's own tags")
    @Description("""
        An optional category matches the tag's own prefix literally: optional "tech" keeps "tech:" tags
        but not "dev:" tags. A tag without a colon has no category prefix and is never kept through optional.
        """)
    @TableTest("""
        Scenario                      | Category | Optional   | Tags                                        | Kept Tags?
        One optional category         | tech     | {biz}      | ["tech:java", "biz:sales", "ops:x"]         | ["tech:java", "biz:sales"]
        Several optional categories   | tech     | {biz, ops} | ["tech:java", "biz:sales", "ops:x", "hr:y"] | ["tech:java", "biz:sales", "ops:x"]
        Optional tech on business     | business | {tech}     | ["biz:sales", "tech:java", "dev:go"]        | ["biz:sales", "tech:java"]
        Optional on other category    | ops      | {biz}      | ["ops:x", "biz:sales", "tech:java"]         | ["ops:x", "biz:sales"]
        Optional already the category | ops      | {ops}      | ["ops:x", "biz:sales"]                      | ["ops:x"]
        Optional name without colon   | ops      | {java}     | ["ops:x", "java", "java:y"]                 | ["ops:x", "java:y"]
        Empty optional set            | tech     | {}         | ["tech:java", "biz:sales"]                  | ["tech:java"]
        No optional                   | tech     |            | ["tech:java", "biz:sales"]                  | ["tech:java"]
        Optional with no category     |          | {tech}     | ["ops:x", "biz:sales"]                      | ["ops:x", "biz:sales"]
        """)
    void keepsTagsOfOptionalCategories(
            String category, Set<String> optional, List<String> tags, List<String> keptTags) {
        assertEquals(keptTags, tagFilter.filterTags(tags, category, optional));
    }

    @DisplayName("Drops empty tags whatever the category")
    @TableTest("""
        Scenario                | Category              | Optional | Tags                       | Kept Tags?
        Only an empty tag       | {tech, business, ops} | {biz}    | ['']                       | []
        Empty tag among matches | tech                  | {}       | ['', "tech:java", '']      | ["tech:java"]
        No category             |                       |          | ['', "tech:java", "plain"] | ["tech:java", "plain"]
        """)
    void dropsEmptyTags(String category, Set<String> optional, List<String> tags, List<String> keptTags) {
        assertEquals(keptTags, tagFilter.filterTags(tags, category, optional));
    }

    @DisplayName("Preserves pipes, brackets and newlines inside kept tags")
    @Description("""
        "\\n" in a cell stands for a newline character; the test converts it before calling the filter.
        A prefix must start the tag, so a prefix appearing after a newline does not match.
        """)
    @TableTest("""
        Scenario                    | Category | Tags                                            | Kept Tags?
        Pipe in tag                 | tech     | ["tech:a|b", "ops:a|b"]                         | ["tech:a|b"]
        Brackets in tag             | business | ["biz:[x]", "biz:y[", "ops:[x]"]                | ["biz:[x]", "biz:y["]
        Newline in tag              | tech     | ["tech:java\\nEnterprise Edition", "ops:a\\nb"] | ["tech:java\\nEnterprise Edition"]
        Prefix only after a newline | tech     | ["biz:a\\ntech:b"]                              | []
        Special tags, no category   |          | ["a|b", "[c]", "d\\ne"]                         | ["a|b", "[c]", "d\\ne"]
        """)
    void preservesSpecialCharactersInTags(String category, List<String> tags, List<String> keptTags) {
        assertEquals(
                unescapeNewlines(keptTags),
                tagFilter.filterTags(unescapeNewlines(tags), category, null));
    }

    @DisplayName("Returns an empty list for an empty tag list")
    @TableTest("""
        Scenario     | Category              | Optional | Kept Tags?
        Any category | {tech, business, ops} | {biz}    | []
        No category  |                       |          | []
        """)
    void returnsEmptyListForEmptyInput(String category, Set<String> optional, List<String> keptTags) {
        assertEquals(keptTags, tagFilter.filterTags(List.of(), category, optional));
    }

    private static List<String> unescapeNewlines(List<String> tags) {
        return tags.stream().map(tag -> tag.replace("\\n", "\n")).toList();
    }
}
