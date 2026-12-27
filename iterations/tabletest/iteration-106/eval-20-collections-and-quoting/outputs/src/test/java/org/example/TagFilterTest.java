package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TagFilterTest {

    private final TagFilter tagFilter = new PrefixTagFilter();

    @DisplayName("Keeps tags whose prefix belongs to the category")
    @Description("""
        Matching is case-sensitive and on the whole prefix including the colon.
        Kept tags stay in their input order. No optional categories are given.
        """)
    @TableTest("""
        Scenario                    | Category | Tags                                                | Kept?
        Tech category               | tech     | ["ops:deploy", "tech:java", "biz:sales", "dev:go"]  | ["tech:java", "dev:go"]
        Business category           | business | ["tech:java", "biz:sales", "dev:go"]                | ["biz:sales"]
        Other category              | ops      | ["tech:java", "ops:deploy", "biz:sales"]            | ["ops:deploy"]
        Category that is a dev tag  | dev      | ["tech:java", "dev:go"]                             | ["dev:go"]
        Longer words sharing prefix | tech     | ["technology:java", "tech", "devops:x", "tech-x:y"] | []
        Business-spelled prefix     | business | ["business:sales", "bizarre:x", "biz"]              | []
        Different letter case       | tech     | ["Tech:java", "DEV:go"]                             | []
        Prefix not at the start     | ops      | ["x:ops:deploy", " ops:deploy"]                     | []
        No tag in the category      | tech     | ["biz:sales", "ops:deploy"]                         | []
        """)
    void keepsTagsMatchingTheCategory(String category, List<String> tags, List<String> kept) {
        assertEquals(kept, tagFilter.filterTags(tags, category, null));
    }

    @DisplayName("Adds tags whose prefix is an optional category")
    @Description("""
        Assumption: an optional entry names a single prefix, so "tech" adds "tech:" tags only, not "dev:" tags.
        Kept tags stay in their input order, and a tag matching both category and optional appears once.
        """)
    @TableTest("""
        Scenario                      | Category | Optional   | Tags                                            | Kept?
        Optional is null              | tech     |            | ["tech:java", "ops:deploy", "dev:go"]           | ["tech:java", "dev:go"]
        Optional is empty             | tech     | {}         | ["tech:java", "ops:deploy", "dev:go"]           | ["tech:java", "dev:go"]
        One optional category         | tech     | {ops}      | ["ops:deploy", "tech:java", "biz:sales"]        | ["ops:deploy", "tech:java"]
        Several optional categories   | tech     | {ops, biz} | ["biz:sales", "tech:java", "ops:deploy", "x:y"] | ["biz:sales", "tech:java", "ops:deploy"]
        Optional for business         | business | {tech}     | ["biz:sales", "tech:java", "dev:go"]            | ["biz:sales", "tech:java"]
        Optional for other category   | ops      | {biz}      | ["ops:deploy", "biz:sales", "tech:java"]        | ["ops:deploy", "biz:sales"]
        Optional matches no tag       | tech     | {legal}    | ["tech:java", "ops:deploy"]                     | ["tech:java"]
        Optional repeats the category | tech     | {tech}     | ["tech:java", "dev:go"]                         | ["tech:java", "dev:go"]
        Optional lookalike prefix     | tech     | {ops}      | ["operations:x", "ops", "tech:java"]            | ["tech:java"]
        """)
    void addsTagsMatchingOptionalCategories(
            String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, tagFilter.filterTags(tags, category, optional));
    }

    @DisplayName("Returns every tag when the category is null")
    @Description("""
        The optional set does not matter without a category. Empty tags are the exception,
        see the table on empty tags.
        """)
    @TableTest("""
        Scenario                | Optional   | Tags                                                 | Kept?
        Optional is null        |            | ["tech:java", "biz:sales", "untagged", "ops:deploy"] | ["tech:java", "biz:sales", "untagged", "ops:deploy"]
        Optional is empty       | {}         | ["tech:java", "biz:sales", "untagged"]               | ["tech:java", "biz:sales", "untagged"]
        Optional has categories | {ops, biz} | ["tech:java", "biz:sales", "untagged", "ops:deploy"] | ["tech:java", "biz:sales", "untagged", "ops:deploy"]
        """)
    void keepsAllTagsWithoutCategory(Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, tagFilter.filterTags(tags, null, optional));
    }

    @DisplayName("Drops empty tags whatever the category")
    @Description("""
        Assumption: an empty tag is dropped also when the category is null,
        so the rule "null category keeps everything" has this one exception.
        """)
    @TableTest("""
        Scenario                  | Category              | Tags                          | Kept?
        Only empty tags           | {tech, business, ops} | ['', '']                      | []
        Empty tag among tech tags | tech                  | ["tech:java", '', "dev:go"]   | ["tech:java", "dev:go"]
        Empty tag among biz tags  | business              | ['', "biz:sales"]             | ["biz:sales"]
        Empty tag among others    | ops                   | ["ops:deploy", '']            | ["ops:deploy"]
        Null category             |                       | ['', "tech:java", "untagged"] | ["tech:java", "untagged"]
        """)
    void dropsEmptyTags(String category, List<String> tags, List<String> kept) {
        assertEquals(kept, tagFilter.filterTags(tags, category, null));
    }

    @DisplayName("Preserves pipes, brackets and newlines in kept tags")
    @Description("""
        "\\n" in the table stands for a newline character and is converted before the call.
        """)
    @TableTest("""
        Scenario                | Category | Tags                                            | Kept?
        Pipe in tag             | tech     | ["tech:a|b", "biz:x|y"]                         | ["tech:a|b"]
        Brackets in tag         | tech     | ["tech:list[0]", "dev:[draft]", "biz:[x]"]      | ["tech:list[0]", "dev:[draft]"]
        Newline in tag          | tech     | ["tech:java\\nEnterprise Edition", "biz:a\\nb"] | ["tech:java\\nEnterprise Edition"]
        Newline in business tag | business | ["biz:sales\\nEMEA", "tech:java"]               | ["biz:sales\\nEMEA"]
        All special characters  | ops      | ["ops:a|b[1]\\nc", "tech:a|b"]                  | ["ops:a|b[1]\\nc"]
        """)
    void preservesSpecialCharacters(String category, List<String> tags, List<String> kept) {
        assertEquals(unescape(kept), tagFilter.filterTags(unescape(tags), category, null));
    }

    @DisplayName("Returns an empty list for an empty tag list")
    @TableTest("""
        Scenario              | Category              | Optional | Tags | Kept?
        Category given        | {tech, business, ops} |          | []   | []
        Category and optional | tech                  | {ops}    | []   | []
        Null category         |                       |          | []   | []
        """)
    void returnsNothingForNoTags(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, tagFilter.filterTags(tags, category, optional));
    }

    private static List<String> unescape(List<String> tags) {
        return tags.stream().map(tag -> tag.replace("\\n", "\n")).toList();
    }
}
