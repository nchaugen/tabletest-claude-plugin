package org.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class TagFilterTest {

    private final TagFilter filter = new DefaultTagFilter();

    @DisplayName("Keeps only tags whose prefix belongs to the category")
    @Description("""
        Matching is case-sensitive and the prefix must be followed by a colon (assumption).
        An empty-string category is treated like any other category, i.e. keeps tags starting
        with ":" (assumption). Kept tags retain their input order (assumption).
        """)
    @TableTest("""
        Scenario                          | Category | Tags                                                           | Kept?
        Tech accepts tech and dev         | tech     | ['tech:java', 'dev:ops', 'biz:sales', 'ops:deploy']            | ['tech:java', 'dev:ops']
        Tech rejects near-miss prefixes   | tech     | ['technology:java', 'tech', 'dev', 'TECH:java', 'tech-java:x'] | []
        Business accepts only biz         | business | ['biz:sales', 'tech:java', 'dev:ops', 'business:sales']        | ['biz:sales']
        Business rejects near-miss        | business | ['biz', 'bizz:sales', 'BIZ:sales']                             | []
        Other category uses own prefix    | ops      | ['ops:deploy', 'tech:java', 'biz:sales', 'ops:alerts']         | ['ops:deploy', 'ops:alerts']
        Other category needs the colon    | ops      | ['ops', 'opsx:deploy', 'xops:deploy', 'OPS:deploy']            | []
        Dev is an ordinary other category | dev      | ['dev:ops', 'tech:java']                                       | ['dev:ops']
        Empty category                    | ''       | [':x', 'tech:java']                                            | [':x']
        No tag matches                    | ops      | ['tech:java', 'biz:sales']                                     | []
        """)
    void filtersTagsByCategoryPrefix(String category, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, category, null));
    }

    @DisplayName("Adds tags from optional categories to those the category keeps")
    @TableTest("""
        Scenario                              | Category | Optional   | Tags                                     | Kept?
        Optional adds another prefix          | tech     | {biz}      | ['tech:java', 'biz:sales', 'ops:deploy'] | ['tech:java', 'biz:sales']
        Several optional categories           | tech     | {biz, ops} | ['ops:deploy', 'tech:java', 'biz:sales'] | ['ops:deploy', 'tech:java', 'biz:sales']
        Optional matches nothing present      | tech     | {legal}    | ['tech:java', 'biz:sales']               | ['tech:java']
        Optional on business category         | business | {ops}      | ['biz:sales', 'ops:deploy', 'tech:java'] | ['biz:sales', 'ops:deploy']
        Optional tech brings only tech prefix | business | {tech}     | ['biz:sales', 'tech:java', 'dev:ops']    | ['biz:sales', 'tech:java']
        Optional on other category            | ops      | {biz}      | ['ops:deploy', 'biz:sales', 'tech:java'] | ['ops:deploy', 'biz:sales']
        Optional needs the colon              | tech     | {biz}      | ['biz', 'bizz:sales', 'BIZ:sales']       | []
        Optional repeats a kept prefix        | tech     | {tech}     | ['tech:java', 'dev:ops']                 | ['tech:java']
        """)
    void keepsTagsOfOptionalCategories(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, category, optional));
    }

    @DisplayName("Applies no optional filter when optional is null or empty")
    @TableTest("""
        Scenario          | Category | Optional | Tags                                  | Kept?
        Optional is null  | tech     |          | ['tech:java', 'biz:sales', 'dev:ops'] | ['tech:java', 'dev:ops']
        Optional is empty | tech     | {}       | ['tech:java', 'biz:sales', 'dev:ops'] | ['tech:java', 'dev:ops']
        """)
    void ignoresAbsentOptional(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, category, optional));
    }

    @DisplayName("Returns every non-empty tag when the category is null")
    @TableTest("""
        Scenario                 | Optional | Tags                                          | Kept?
        Null optional            |          | ['tech:java', 'biz:sales', 'ops:deploy', 'x'] | ['tech:java', 'biz:sales', 'ops:deploy', 'x']
        Empty optional           | {}       | ['tech:java', 'biz:sales', 'ops']             | ['tech:java', 'biz:sales', 'ops']
        Optional does not narrow | {legal}  | ['tech:java', 'biz:sales', 'ops']             | ['tech:java', 'biz:sales', 'ops']
        """)
    void keepsAllTagsWithoutCategory(Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, null, optional));
    }

    @DisplayName("Drops empty tags whatever the category")
    @Description("""
        A null category still drops empty tags (assumption: "never kept" overrides "unfiltered").
        """)
    @TableTest("""
        Scenario                  | Category | Optional | Tags                       | Kept?
        Tech category             | tech     |          | ['', 'tech:java']          | ['tech:java']
        Business category         | business |          | ['', 'biz:x']              | ['biz:x']
        Other category            | ops      |          | ['', 'ops:y']              | ['ops:y']
        Null category             |          |          | ['', 'tech:java', '']      | ['tech:java']
        Optional category present | tech     | {biz}    | ['', 'tech:java', 'biz:x'] | ['tech:java', 'biz:x']
        Only empty tags           | tech     | {biz}    | ['', '']                   | []
        """)
    void dropsEmptyTags(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, category, optional));
    }

    @DisplayName("Returns an empty list for an empty input list")
    @TableTest("""
        Scenario                | Category | Optional
        Category with own rule  | tech     |
        Category with optional  | ops      | {biz}
        Null category           |          |
        Null category, optional |          | {biz}
        """)
    void returnsEmptyForEmptyInput(String category, Set<String> optional) {
        assertEquals(List.of(), filter.filterTags(List.of(), category, optional));
    }

    @DisplayName("Preserves tags containing pipes and brackets as-is")
    @TableTest("""
        Scenario          | Category | Optional | Tags                                   | Kept?
        Pipe in tag       | tech     |          | ['tech:a|b', 'biz:c|d']                | ['tech:a|b']
        Brackets in tag   | tech     |          | ['dev:[x]', 'tech:list[0]', 'ops:[y]'] | ['dev:[x]', 'tech:list[0]']
        Pipe and brackets | ops      | {biz}    | ['ops:[a|b]', 'biz:|]', 'tech:[z]']    | ['ops:[a|b]', 'biz:|]']
        Null category     |          |          | ['tech:a|b', 'x:[1]']                  | ['tech:a|b', 'x:[1]']
        """)
    void preservesSpecialCharacters(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(kept, filter.filterTags(tags, category, optional));
    }

    @DisplayName("Preserves tags containing newlines as-is")
    @Description("""
        A newline is written as \\n in the table and expanded before the call, because a real
        newline would split the table row.
        """)
    @TableTest("""
        Scenario                     | Category | Optional | Tags                                            | Kept?
        Newline after the prefix     | tech     |          | ['tech:java\\nEnterprise Edition', 'biz:a\\nb'] | ['tech:java\\nEnterprise Edition']
        Newline in optional category | tech     | {biz}    | ['biz:a\\nb', 'ops:c\\nd']                      | ['biz:a\\nb']
        Newline before the prefix    | tech     |          | ['\\ntech:java', 'tech:java']                   | ['tech:java']
        Null category                |          |          | ['tech:java\\nEE', 'x:y\\nz']                   | ['tech:java\\nEE', 'x:y\\nz']
        """)
    void preservesNewlines(String category, Set<String> optional, List<String> tags, List<String> kept) {
        assertEquals(withNewlines(kept), filter.filterTags(withNewlines(tags), category, optional));
    }

    private static List<String> withNewlines(List<String> values) {
        return values.stream().map(value -> value.replace("\\n", "\n")).toList();
    }
}
