/**
 * Deterministic assertion checkers for eval grading.
 *
 * Each checker: ({fileContent, allFiles}) => {passed: boolean, evidence: string}
 *   - fileContent: the primary generated test file content (or response.md fallback)
 *   - allFiles: array of {path, content} for all generated files
 */

// --- Helpers ---

/**
 * Extract method bodies for @TableTest-annotated methods using brace-counting.
 * Returns array of {methodSignature, name, body} objects.
 */
function extractTableTestMethodBodies(content) {
  const results = [];
  const swiftFunctions = new Map(swiftTableTestFunctions(content).map((f) => [f.attributeIndex, f]));
  const tableTestRegex = /@TableTest/g;
  let match;

  while ((match = tableTestRegex.exec(content)) !== null) {
    const swift = swiftFunctions.get(match.index);
    if (swift) {
      results.push({ methodSignature: swift.signature, name: swift.name, body: swift.body, language: "swift" });
      continue;
    }

    // Scan forward from @TableTest to find the method signature
    const after = content.slice(match.index);

    // Find the opening brace of the method body (after parameter list)
    // Java: returnType methodName(params) {
    // Kotlin: fun methodName(params) {  or  fun `name with spaces`(params): ReturnType {
    const methodMatch = after.match(/(?:fun|void|boolean|int|long|double|float|String|[A-Z]\w*(?:<[^>]*>)?)\s+(\w+|`[^`]+`)\s*\([^)]*\)\s*(?::\s*\S+\s*)?(?:throws\s+[^{]*)?\{/);
    if (!methodMatch) continue;

    const braceStart = match.index + after.indexOf(methodMatch[0]) + methodMatch[0].length - 1;
    let depth = 1;
    let i = braceStart + 1;

    while (i < content.length && depth > 0) {
      if (content[i] === '{') depth++;
      else if (content[i] === '}') depth--;
      i++;
    }

    const body = content.slice(braceStart + 1, i - 1);
    results.push({ methodSignature: methodMatch[0], name: methodMatch[1], body });
  }

  return results;
}

/** Is this line markdown's alignment row (`|---|:--:|`) rather than a row of data? */
function isAlignmentRow(line) {
  const cells = line.split("|").map(c => c.trim()).filter(c => c.length > 0);
  return cells.length > 0 && cells.every(c => /^:?-{1,}:?$/.test(c));
}

/** The pipe-delimited lines of one table block, header first, alignment row removed. */
function pipeLines(text) {
  return text
    .split("\n")
    .map(l => l.trim())
    .filter(l => l.length > 0 && l.includes("|") && !isAlignmentRow(l));
}

/**
 * Every `@TableTest` attribute whose table is a `"""` literal, as {index, literal, end}: where the
 * attribute starts, the table text, and the index just after its closing parenthesis.
 *
 * Java and Kotlin pass the table first (`"""` or `value = """`). Swift passes it first too, or
 * last, after a title and traits: `@TableTest("Title", .tags(.fast), table: """`. **The literal
 * is found by its delimiter, not by counting parentheses**, because a cell such as
 * `'Valtellina (Lombardia'` holds an unbalanced one and a title may hold one too.
 */
function tableTestAttributes(content) {
  const found = [];
  const start = /@TableTest\s*\(/g;
  let match;
  while ((match = start.exec(content)) !== null) {
    const argumentsStart = match.index + match[0].length;
    const open = content.indexOf('"""', argumentsStart);
    if (open === -1) break;
    const prefix = content.slice(argumentsStart, open);
    if (/@TableTest\b/.test(prefix)) continue;
    if (!/^\s*(?:value\s*=\s*)?$/.test(prefix) && !/\btable\s*:\s*$/.test(prefix)) continue;
    const close = content.indexOf('"""', open + 3);
    if (close === -1) break;
    const closing = content.slice(close + 3).match(/^\s*\)/);
    if (!closing) continue;
    found.push({ index: match.index, literal: content.slice(open + 3, close), end: close + 3 + closing[0].length });
    start.lastIndex = close + 3;
  }
  return found;
}

/** The text of every `@TableTest` table literal in Java, Kotlin or Swift source. */
function tableTestLiterals(content) {
  return tableTestAttributes(content).map((attribute) => attribute.literal);
}

/**
 * The Swift function a `@TableTest` attribute annotates, read from the text after the attribute:
 * other attributes and modifiers, then `func name(parameters)`. Null when the next declaration
 * is not a Swift function, which is how Java and Kotlin source is told apart.
 */
const SWIFT_FUNCTION_AFTER_ATTRIBUTE =
  /^(?:\s*@\w+(?:\([^)]*\))?)*\s*(?:(?:public|private|internal|fileprivate|static|mutating|nonisolated|final|override)\s+)*func\s+(\w+|`[^`]+`)\s*\(/;

function swiftFunctionAfter(text) {
  const head = text.match(SWIFT_FUNCTION_AFTER_ATTRIBUTE);
  if (!head) return null;
  const parametersStart = head[0].length;
  let depth = 1;
  let i = parametersStart;
  while (i < text.length && depth > 0) {
    if (text[i] === "(") depth++;
    else if (text[i] === ")") depth--;
    i++;
  }
  const bodyOpen = text.indexOf("{", i);
  if (bodyOpen === -1) return null;
  let bodyDepth = 1;
  let j = bodyOpen + 1;
  while (j < text.length && bodyDepth > 0) {
    if (text[j] === "{") bodyDepth++;
    else if (text[j] === "}") bodyDepth--;
    j++;
  }
  return {
    name: head[1],
    parameters: text.slice(parametersStart, i - 1),
    signature: text.slice(0, bodyOpen + 1).trim(),
    body: text.slice(bodyOpen + 1, j - 1),
  };
}

/** Every Swift function a `@TableTest` annotates, with the index of its attribute. */
function swiftTableTestFunctions(content) {
  return tableTestAttributes(content)
    .map((attribute) => ({ attribute, fn: swiftFunctionAfter(content.slice(attribute.end)) }))
    .filter(({ fn }) => fn !== null)
    .map(({ attribute, fn }) => ({ attributeIndex: attribute.index, ...fn }));
}

/**
 * How many braces are open at `index` in Swift source, not counting a brace inside a string
 * literal or a comment. A table cell such as `{10, 20}` is a set, not a scope.
 */
function swiftBraceDepthAt(content, index) {
  let depth = 0;
  let i = 0;
  while (i < index) {
    if (content.startsWith('"""', i)) {
      const close = content.indexOf('"""', i + 3);
      i = close === -1 ? index : close + 3;
    } else if (content[i] === '"') {
      let j = i + 1;
      while (j < content.length && content[j] !== '"' && content[j] !== "\n") j += content[j] === "\\" ? 2 : 1;
      i = j + 1;
    } else if (content.startsWith("//", i)) {
      const end = content.indexOf("\n", i);
      i = end === -1 ? index : end + 1;
    } else if (content.startsWith("/*", i)) {
      const end = content.indexOf("*/", i + 2);
      i = end === -1 ? index : end + 2;
    } else {
      if (content[i] === "{") depth++;
      else if (content[i] === "}") depth--;
      i++;
    }
  }
  return depth;
}

/**
 * Swift source with the text of every string literal and comment replaced by spaces, so the
 * result has the same length and every index still points at the same character. Braces, `?`
 * and keywords in a table literal or a doc comment then cannot read as code.
 */
function maskSwiftLiteralsAndComments(content) {
  const out = content.split("");
  const blank = (from, to) => {
    for (let k = from; k < to && k < out.length; k++) if (out[k] !== "\n") out[k] = " ";
  };
  let i = 0;
  while (i < content.length) {
    if (content.startsWith('"""', i)) {
      const close = content.indexOf('"""', i + 3);
      const end = close === -1 ? content.length : close + 3;
      blank(i, end);
      i = end;
    } else if (content[i] === '"') {
      let j = i + 1;
      while (j < content.length && content[j] !== '"' && content[j] !== "\n") j += content[j] === "\\" ? 2 : 1;
      blank(i, j + 1);
      i = j + 1;
    } else if (content.startsWith("//", i)) {
      const end = content.indexOf("\n", i);
      const stop = end === -1 ? content.length : end;
      blank(i, stop);
      i = stop;
    } else if (content.startsWith("/*", i)) {
      const end = content.indexOf("*/", i + 2);
      const stop = end === -1 ? content.length : end + 2;
      blank(i, stop);
      i = stop;
    } else {
      i++;
    }
  }
  return out.join("");
}

/**
 * Every Swift string literal outside comments, as `{start, end, text}`. The text of a `"""`
 * literal is its lines without their indentation, and a line that ends in `\` joins the next.
 */
function swiftStringLiterals(content) {
  const literals = [];
  let i = 0;
  while (i < content.length) {
    if (content.startsWith("//", i) || content.startsWith("/*", i)) {
      const end = content.startsWith("//", i) ? content.indexOf("\n", i) : content.indexOf("*/", i + 2) + 2;
      i = end <= i ? content.length : end;
    } else if (content.startsWith('"""', i)) {
      const close = content.indexOf('"""', i + 3);
      const end = close === -1 ? content.length : close + 3;
      const lines = content.slice(i + 3, close === -1 ? content.length : close).split("\n").slice(1, -1);
      const text = lines.map((line) => line.trim())
        .reduce((joined, line) => joined.endsWith("\\") ? joined.slice(0, -1) + line : (joined === "" ? line : `${joined}\n${line}`), "");
      literals.push({ start: i, end, text });
      i = end;
    } else if (content[i] === '"') {
      let j = i + 1;
      while (j < content.length && content[j] !== '"' && content[j] !== "\n") j += content[j] === "\\" ? 2 : 1;
      literals.push({ start: i, end: j + 1, text: content.slice(i + 1, j) });
      i = j + 1;
    } else {
      i++;
    }
  }
  return literals;
}

/** The index of the `}` that closes the `{` at `open`, in masked source; content.length if none. */
function matchingBrace(masked, open) {
  let depth = 0;
  for (let i = open; i < masked.length; i++) {
    if (masked[i] === "{") depth++;
    else if (masked[i] === "}" && --depth === 0) return i;
  }
  return masked.length;
}

/**
 * Every type block and every function of one Swift file.
 *
 * A block is `{kind, name, start, end}`: an `enum`, `extension`, `struct`, `class` or `actor`,
 * with the last component of its name (`extension Tests.Ward` is `Ward`). A function is
 * `{name, parameters, body, start, enclosing}`, where `enclosing` lists the blocks around it,
 * innermost last. Read from masked source, so a table literal never opens a scope.
 */
function swiftDeclarations(content) {
  const masked = maskSwiftLiteralsAndComments(content);
  const blocks = [];
  const blockStart = /\b(enum|extension|struct|class|actor)\s+([\w.]+)[^{;\n]*\{/g;
  let match;
  while ((match = blockStart.exec(masked)) !== null) {
    const open = match.index + match[0].length - 1;
    blocks.push({ kind: match[1], name: match[2].split(".").pop(), start: match.index, end: matchingBrace(masked, open) });
  }

  const functions = [];
  const funcStart = /\bfunc\s+(\w+|`[^`]+`)\s*(?:<[^>]*>)?\s*\(/g;
  while ((match = funcStart.exec(masked)) !== null) {
    const parametersStart = match.index + match[0].length;
    let depth = 1;
    let i = parametersStart;
    while (i < masked.length && depth > 0) {
      if (masked[i] === "(") depth++;
      else if (masked[i] === ")") depth--;
      i++;
    }
    const open = masked.indexOf("{", i);
    if (open === -1) continue;
    const close = matchingBrace(masked, open);
    functions.push({
      name: match[1],
      parameters: content.slice(parametersStart, i - 1),
      body: content.slice(open + 1, close),
      maskedBody: masked.slice(open + 1, close),
      start: match.index,
      enclosing: blocks.filter((b) => b.start < match.index && match.index < b.end),
    });
  }
  return { blocks, functions, masked };
}

/** Whether a dotted version is `lowest` or later. */
function versionAtLeast(version, lowest) {
  const [a, b] = [version, lowest].map((one) => one.split(".").map(Number));
  const index = [0, 1, 2].find((i) => (a[i] || 0) !== (b[i] || 0));
  return index === undefined || (a[index] || 0) > (b[index] || 0);
}

/** The answer's `Package.swift`, or an empty text where it has none. */
function packageManifest(allFiles) {
  const manifest = (allFiles || []).find((f) => /(^|\/)Package\.swift$/.test(f.path));
  return manifest ? manifest.content : "";
}

/** The text of each `.name(…)` call in Swift source, up to its closing parenthesis. */
function swiftCalls(source, namePattern) {
  return [...source.matchAll(new RegExp(`\\.${namePattern}\\s*\\(`, "g"))].map((match) => {
    let depth = 0;
    const open = match.index + match[0].length - 1;
    for (let i = open; i < source.length; i++) {
      if (source[i] === "(") depth++;
      if (source[i] === ")" && --depth === 0) return source.slice(match.index, i + 1);
    }
    return source.slice(match.index);
  });
}

/** Swift test files only: not `Package.swift`, nothing under `Sources/`. */
function swiftTestFiles(allFiles) {
  return (allFiles || []).filter((f) => f.path.endsWith(".swift")
    && !/(^|\/)Package\.swift$/.test(f.path) && !/(^|\/)Sources\//.test(f.path));
}

const escapeRegExp = (text) => text.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

/**
 * The branches a function body takes on `value`: a `switch` on it, an `if` or `guard` that
 * compares it with a case or matches a case, or a ternary whose condition compares it with a case.
 * A bare comparison passed on as a flag (`intensiveCare: ward == .intensiveCare`) is not a branch.
 */
function branchesOn(maskedBody, value) {
  const v = `(?:self\\.)?${escapeRegExp(value)}\\b`;
  const comparesWithCase = `(?:${v}\\s*[!=]==?\\s*\\.\\w+|\\.\\w+\\s*[!=]==?\\s*${v})`;
  const found = [];
  if (new RegExp(`\\bswitch\\s+\\(?${v}`).test(maskedBody)) found.push(`switch on ${value}`);
  if (new RegExp(`\\b(?:if|guard)\\b[^{\\n]*${comparesWithCase}`).test(maskedBody)) found.push(`if/guard on ${value}`);
  if (new RegExp(`\\b(?:if|guard)\\s+case\\b[^{\\n]*=\\s*${v}`).test(maskedBody)) found.push(`if case on ${value}`);
  if (new RegExp(`${comparesWithCase}\\s*\\)?\\s+\\?\\s`).test(maskedBody)) found.push(`ternary on ${value}`);
  return found;
}

/**
 * Every markdown table in the content, as its pipe-delimited lines.
 *
 * **The alignment row is what identifies a table**, and requiring it is deliberate: a prose
 * sentence mentioning `{yes | no}` also contains a pipe, and without the alignment row every
 * such sentence reads as a one-row table. A block ends at the first line that is not a row,
 * so two tables separated by prose stay two tables.
 */
function markdownTableBlocks(content) {
  const blocks = [];
  let current = [];
  let aligned = false;

  const flush = () => {
    if (aligned && current.length > 0) blocks.push(current);
    current = [];
    aligned = false;
  };

  for (const raw of content.split("\n")) {
    const line = raw.trim();
    if (line.includes("|")) {
      if (isAlignmentRow(line)) aligned = true;
      else current.push(line);
      continue;
    }
    flush();
  }
  flush();

  return blocks;
}

/**
 * Every table in the content, as its pipe-delimited lines with the header first.
 *
 * Two notations carry a table in this repo: a `@TableTest` text block in Java or Kotlin source,
 * and a markdown table in a `spec-by-example` response. Reading only the first is what made the
 * markdown checkers report "No table headers found" and fail authoritatively.
 *
 * **`@TableTest` wins when the content has any**, because its own table lines would otherwise be
 * found a second time by the markdown scan and double every row count.
 */
function tableLineBlocks(content) {
  const literals = tableTestLiterals(content);
  if (literals.length > 0) {
    return literals.map(pipeLines).filter(lines => lines.length > 0);
  }
  return markdownTableBlocks(content);
}

/**
 * Parse the column names of every table, in either notation.
 * The first pipe-delimited line of a table is its header.
 */
function parseTableHeaders(content) {
  return tableLineBlocks(content).map(lines =>
    lines[0].split("|").map(c => c.trim()).filter(c => c.length > 0)
  );
}

/** Count the data rows (non-header, non-alignment, non-empty) of every table. */
function countDataRows(content) {
  return tableLineBlocks(content).reduce((total, lines) => total + lines.length - 1, 0);
}

/**
 * Split a table row into the cells its pipes actually separate.
 *
 * `split("|")` shreds exactly the values these checkers exist to judge: the pipe in
 * `"tech:milestone|v2"` is data, not a separator. Depth tracks `[]`/`{}`, and **blank cells are
 * preserved** — dropping them, as the older `filter(c => c.length > 0)` idiom does, silently
 * changes a row's shape and hides the blank-cell defects outright.
 *
 * **A quote opens a quoted region only at the start of a value**, which is TableTest's own rule
 * (USERGUIDE § quoting). Opening one at any `'` made an apostrophe inside a scenario name swallow
 * the rest of its row: `Adult's discount | ADULT | 5` came back as a single cell, and a swallowed
 * row is not checked at all — a false pass on the quoting family eval-20 exists to measure.
 */
function splitRowCells(line) {
  const cells = [];
  let current = "";
  let depth = 0;
  let quote = null;

  for (const character of String(line)) {
    if (quote) {
      current += character;
      if (character === quote) quote = null;
      continue;
    }
    if ((character === '"' || character === "'") && current.trim() === "") {
      quote = character;
      current += character;
      continue;
    }
    if (character === "[" || character === "{") depth++;
    else if (character === "]" || character === "}") depth--;
    if (character === "|" && depth === 0) {
      cells.push(current.trim());
      current = "";
      continue;
    }
    current += character;
  }
  cells.push(current.trim());
  return cells;
}

/**
 * The elements of a collection cell, or null when the cell is not one.
 *
 * Splits on the commas at the collection's own depth, so nested collections and quoted commas
 * stay whole. Blank elements are preserved deliberately: `[a, , c]` must surface as a blank
 * element, since that is the defect `no-blank-collection-elements` exists to catch.
 */
function parseCollectionElements(cell) {
  const text = String(cell).trim();
  const open = text[0];
  if (open !== "[" && open !== "{") return null;
  const close = open === "[" ? "]" : "}";
  if (text[text.length - 1] !== close) return null;

  const inner = text.slice(1, -1);
  if (inner.trim() === "") return [];

  const elements = [];
  let current = "";
  let depth = 0;
  let quote = null;

  for (const ch of inner) {
    if (quote) {
      if (ch === quote) quote = null;
      current += ch;
    } else if (ch === '"' || ch === "'") {
      quote = ch;
      current += ch;
    } else if (ch === "[" || ch === "{") {
      depth++;
      current += ch;
    } else if (ch === "]" || ch === "}") {
      depth--;
      current += ch;
    } else if (ch === "," && depth === 0) {
      elements.push(current.trim());
      current = "";
    } else {
      current += ch;
    }
  }
  elements.push(current.trim());
  return elements;
}

/** Is the whole element wrapped in one pair of quotes? */
function isQuoted(element) {
  const t = String(element).trim();
  return t.length >= 2 && ((t[0] === '"' && t[t.length - 1] === '"') || (t[0] === "'" && t[t.length - 1] === "'"));
}

/**
 * Does the element hold a nested collection, so brackets in it are structure, not stray syntax?
 *
 * A map entry counts when its *value* is the nested collection — `W1: [p1: IN_STOCK]` in a
 * `Map<String, Map<String, String>>` column. Testing only the first character missed that shape and
 * demanded quotes that would turn the nested map into a string, which is a wrong verdict every time
 * rather than an unstable one. Found 2026-08-08 when the skill's own linter refused a nested-map
 * example that `iteration-66`'s 26/26 artefact also contains.
 */
function isNestedCollection(element) {
  const t = String(element).trim();
  if (t[0] === "[" || t[0] === "{") return true;
  const mapEntryValue = t.replace(/^[^:[\]{}]*:\s*/, "");
  return mapEntryValue !== t && (mapEntryValue[0] === "[" || mapEntryValue[0] === "{");
}

/**
 * Split a parameter list on the commas between parameters, not the ones inside generics, arrays,
 * dictionaries or tuples. Handles `List<String> tags` (Java), `tags: List<String>` (Kotlin) and
 * `_ tags: [String]` or `labelled tags: [String: Int] = [:]` (Swift: the second name is the
 * parameter, and a default value is not part of the type).
 */
function parseParameterList(text) {
  if (!text || !text.trim()) return [];
  const parts = [];
  let current = "";
  let depth = 0;
  let previous = "";
  for (const ch of text) {
    if (ch === "<" || ch === "(" || ch === "[") depth++;
    else if ((ch === ">" && previous !== "-") || ch === ")" || ch === "]") depth--;
    previous = ch;
    if (ch === "," && depth === 0) {
      parts.push(current.trim());
      current = "";
      continue;
    }
    current += ch;
  }
  parts.push(current.trim());

  return parts.filter(Boolean).map((part) => {
    const named = part.match(/^(?:\w+\s+)?(\w+)\s*:\s*(.+)$/);
    if (named) return { name: named[1], type: named[2].replace(/\s*=[\s\S]*$/, "").trim() };
    const split = part.lastIndexOf(" ");
    if (split === -1) return { name: part, type: part };
    return { name: part.slice(split + 1).trim(), type: part.slice(0, split).trim() };
  });
}

// Swift: `[Int]`, `[[Int]]`, `[[String: Int]]` or `[String]?` is a list; `[String: Int]` is a map.
const LIST_TYPE =
  /^(?:(?:java\.util\.)?(?:List|Collection|Iterable|ArrayList|MutableList)\b|Array<|\[(?:[^:\[\]]|\[[^\]]*\])*\]\??$)/;
const SET_TYPE = /^(?:java\.util\.)?(?:Set|HashSet|LinkedHashSet|MutableSet)\b/;

/**
 * Every `@TableTest` in the file, paired with the parameter list of the method it annotates.
 *
 * **Column i+1 feeds parameter i** — the scenario column is a display name, not a parameter — and
 * that mapping is what lets a checker ask "is this column declared `List`?" rather than guess from
 * the cell. Guessing is not good enough here: `{tech, business, urgent}` on a `String` column is a
 * value set that runs the row three times, not a `Set` literal, and only the declared type tells
 * them apart.
 */
function tableTestTables(content) {
  const tables = [];

  for (const attribute of tableTestAttributes(content)) {
    const lines = attribute.literal
      .split("\n")
      .map((l) => l.trim())
      .filter((l) => l.length > 0 && l.includes("|"));
    if (lines.length === 0) continue;

    const after = content.slice(attribute.end);
    const swift = swiftFunctionAfter(after);
    const signature = swift
      ? [null, swift.name, swift.parameters]
      : after.match(/(?:fun|void|[A-Za-z_$][\w<>,\[\].\s]*?)\s+(\w+|`[^`]+`)\s*\(([^)]*)\)/);

    // Leading/trailing pipes are optional, and whether one is present is a property of the
    // table's style, not of a row. Decide it from the header and apply it to every row —
    // deciding per row cannot tell `a | b | ` (a blank last cell) from `| a | b |` (edge pipes),
    // and guessing wrong shifts every column off its parameter.
    let headers = splitRowCells(lines[0]);
    let rows = lines.slice(1).map(splitRowCells);
    const dropLeading = headers.length > 1 && headers[0] === "" && lines[0].trimStart().startsWith("|");
    const dropTrailing =
      headers.length > 1 && headers[headers.length - 1] === "" && lines[0].trimEnd().endsWith("|");
    const trim = (cells) => {
      const out = cells.slice();
      if (dropLeading && out[0] === "") out.shift();
      if (dropTrailing && out[out.length - 1] === "") out.pop();
      return out;
    };
    if (dropLeading || dropTrailing) {
      headers = trim(headers);
      rows = rows.map(trim);
    }

    // **The scenario column is optional**, so column-to-parameter mapping cannot assume it.
    // A table with one more column than the method has parameters has a scenario column, which
    // is a display name and feeds nothing; a table whose counts match has none, and column 0
    // feeds parameter 0. Assuming it is always present shifts every column one parameter left
    // and makes an expectation column look like the collection column beside it.
    const params = signature ? parseParameterList(signature[2]) : [];
    tables.push({
      method: signature ? signature[1] : null,
      params,
      hasScenarioColumn: headers.length === params.length + 1,
      headers,
      rows,
    });
  }
  return tables;
}

/**
 * Walk every data cell of every table as {table, rowIndex, columnIndex, header, cell, param}.
 * `param` is the declared parameter the column feeds, or null for the scenario column.
 */
function eachDataCell(content) {
  const cells = [];
  for (const table of tableTestTables(content)) {
    table.rows.forEach((row, rowIndex) => {
      row.forEach((cell, columnIndex) => {
        cells.push({
          table,
          rowIndex,
          columnIndex,
          header: table.headers[columnIndex] || `column ${columnIndex + 1}`,
          cell,
          param: table.params[columnIndex - (table.hasScenarioColumn ? 1 : 0)] || null,
        });
      });
    });
  }
  return cells;
}

/** Standard shape for a checker that reports the first few violations it found. */
function verdict(violations, cleanEvidence) {
  return {
    passed: violations.length === 0,
    evidence: violations.length === 0 ? cleanEvidence : violations.slice(0, 3).join("; "),
  };
}

/**
 * Get content to check: prefer generated files from allFiles, fall back to fileContent.
 */
function getCheckContent(fileContent, allFiles) {
  if (allFiles && allFiles.length > 0) {
    return allFiles.map(f => f.content).join('\n\n');
  }
  return fileContent;
}

/**
 * Get test source content only (src/**.java|kt) — excludes build files, so
 * code-level checks aren't tripped by build-file references (e.g. a leftover
 * dependency coordinate). Falls back to fileContent when no test sources exist.
 */
function getTestSourceContent(fileContent, allFiles) {
  const testFiles = (allFiles || []).filter(f => /\.(java|kt)$/.test(f.path) && /(^|\/)src\//.test(f.path));
  if (testFiles.length > 0) {
    return testFiles.map(f => f.content).join('\n\n');
  }
  return fileContent;
}

/**
 * Test source files as {path, content}, so a checker reporting line numbers can
 * name the file the reader will open. Falls back to a single unnamed entry
 * holding fileContent when no test sources were collected.
 */
function getTestSourceFiles(fileContent, allFiles) {
  const testFiles = (allFiles || []).filter(f => /\.(java|kt)$/.test(f.path) && /(^|\/)src\//.test(f.path));
  if (testFiles.length > 0) {
    return testFiles;
  }
  return [{ path: null, content: fileContent }];
}

/**
 * Split source lines into one block per member declaration: the annotations
 * preceding a method plus its signature. A block never spans a method
 * boundary, so an annotation belonging to an earlier method cannot be read as
 * part of a later one. Returns arrays of 0-based line indices.
 */
function splitIntoMemberBlocks(lines) {
  const methodSignature = /(?:fun|void|boolean|int|long|double|float|String|[A-Z]\w*(?:<[^>]*>)?)\s+(?:\w+|`[^`]+`)\s*\([^)]*\)\s*(?::\s*\S+\s*)?(?:throws\s+[^{]*)?\{/;
  const blocks = [];
  let current = [];

  for (let i = 0; i < lines.length; i++) {
    current.push(i);
    const endsBlock = methodSignature.test(lines[i]) || /^\s*\}/.test(lines[i]);
    if (endsBlock) {
      blocks.push(current);
      current = [];
    }
  }
  if (current.length > 0) blocks.push(current);

  return blocks;
}

/**
 * Joined build-file content (pom.xml / build.gradle / build.gradle.kts), or null.
 */
function getBuildFileContent(allFiles) {
  const buildFiles = (allFiles || []).filter(f =>
    f.path === "pom.xml" || f.path === "build.gradle" || f.path === "build.gradle.kts"
  );
  if (buildFiles.length === 0) return null;
  return buildFiles.map(f => f.content).join('\n');
}

/**
 * Checker factory: build files must no longer reference the old test framework.
 */
function dependencyRemovedChecker(label, regex) {
  return ({ allFiles }) => {
    const content = getBuildFileContent(allFiles);
    if (content === null) {
      return { passed: true, evidence: "No build file in outputs — nothing to check" };
    }
    const found = regex.test(content);
    return {
      passed: !found,
      evidence: found
        ? `Build file still references ${label}`
        : `Build file has no ${label} reference`,
    };
  };
}

/**
 * Python test source content only (*.py files) — falls back to fileContent
 * when no Python files were collected.
 */
function getPythonTestContent(fileContent, allFiles) {
  const pyFiles = (allFiles || []).filter(f => f.path.endsWith(".py"));
  if (pyFiles.length > 0) {
    return pyFiles.map(f => f.content).join("\n\n");
  }
  return fileContent;
}

/**
 * Swift test source content only (*.swift files, excluding Package.swift and
 * Sources/) — falls back to fileContent when no Swift test files were collected.
 */
function getSwiftTestContent(fileContent, allFiles) {
  const swiftFiles = (allFiles || []).filter(f =>
    f.path.endsWith(".swift")
    && !/(^|\/)Package\.swift$/.test(f.path)
    && !/(^|\/)Sources\//.test(f.path)
  );
  if (swiftFiles.length > 0) {
    return swiftFiles.map(f => f.content).join("\n\n");
  }
  return fileContent;
}

/**
 * Extract the argument text of each @Test attribute using paren-counting,
 * so `arguments:` detection cannot leak across attribute boundaries.
 * @Test with no parenthesised arguments yields an empty string.
 */
function extractSwiftTestAttributes(content) {
  const results = [];
  const testAttrRegex = /@Test\b/g;
  let match;

  while ((match = testAttrRegex.exec(content)) !== null) {
    const after = content.slice(match.index + match[0].length);
    const parenStart = after.search(/\S/);
    if (parenStart === -1 || after[parenStart] !== "(") {
      results.push("");
      continue;
    }
    let depth = 1;
    let i = parenStart + 1;
    while (i < after.length && depth > 0) {
      if (after[i] === "(") depth++;
      else if (after[i] === ")") depth--;
      i++;
    }
    results.push(after.slice(parenStart + 1, i - 1));
  }

  return results;
}

/**
 * Extract function bodies of @Test-annotated functions using brace-counting.
 * Returns array of {name, body} objects.
 */
function extractSwiftTestFunctionBodies(content) {
  const results = [];
  const testAttrRegex = /@Test\b/g;
  let match;

  while ((match = testAttrRegex.exec(content)) !== null) {
    const after = content.slice(match.index);
    const funcMatch = after.match(/\bfunc\s+(\w+|`[^`]+`)\s*\([^)]*\)[^{]*\{/);
    if (!funcMatch) continue;

    const braceStart = match.index + after.indexOf(funcMatch[0]) + funcMatch[0].length - 1;
    let depth = 1;
    let i = braceStart + 1;
    while (i < content.length && depth > 0) {
      if (content[i] === "{") depth++;
      else if (content[i] === "}") depth--;
      i++;
    }

    results.push({ name: funcMatch[1], body: content.slice(braceStart + 1, i - 1) });
  }

  return results;
}

// --- Checkers ---

/**
 * A label naming no variation at all, which the assertion fails outright, whatever the eval.
 */
const GENERIC_SCENARIO_NAME = /^(test|case|scenario|row|example)\s*\d*$/i;

/**
 * How each eval's outcomes read when a scenario name paraphrases one instead of naming the
 * variation the row exercises.
 *
 * **Per eval, never derived.** Paraphrase is a language question — `REJECTED` is echoed by
 * "rejects" and a bonus of `0` by "gets no bonus" — and a stemmer that guessed would fail in the
 * direction that makes the verdict meaningless. An eval with no entry here fails loudly rather
 * than passing vacuously, so marking this assertion `deterministic` on a new eval cannot silently
 * grade it against another domain's vocabulary ([[deterministic-checkers-rot-silently]]).
 *
 * `shape-relations.js` reads these same entries, so the checker and the mechanical relation
 * cannot disagree about what counts as an echo.
 */
const SCENARIO_NAME_ECHOES = {
  "loan-approval-tt": [
    { expectation: /^APPROVED?$/, echo: /\bapprov(e|es|ed|al)\b/i },
    { expectation: /^REJECTED?$/, echo: /\breject(s|ed|ion)?\b|\bdeclin(e|es|ed)\b|\bturn(s|ed)? down\b|\bdenie[ds]\b/i },
    { expectation: /^PENDING_?REVIEW$/, echo: /\bpending\b|\bfor review\b|\bneeds review\b|\bmanual review\b/i },
  ],
  "bonus-contractor-structure": [
    { expectation: /^0(\.0+)?$/, echo: /\bno bonus\b|\bnone\b|\bzero\b|\bnothing\b|\bgets? nothing\b|\bno payout\b/i },
  ],
  "permission-check": [
    { expectation: /^(TRUE|YES|ALLOWED|PERMITTED)$/, echo: /\bcan\b|\bmay\b|\ballowed\b|\bpermitted\b|\bis able\b|\bhas access\b/i },
    {
      expectation: /^(FALSE|NO|DENIED|FORBIDDEN)$/,
      echo: /\bcannot\b|\bcan'?t\b|\bmay not\b|\bnot allowed\b|\bdenied\b|\bforbidden\b|\bno access\b|\bblocked\b|\brefused\b/i,
    },
  ],
};

/**
 * The scenario names that state their own row's outcome, given one eval's echo vocabulary.
 *
 * Shared with `shape-relations.js`, which walks a richer parsed shape: the traversals differ, the
 * judgement does not.
 */
function namesEchoingTheirOwnRow({ headers, rows, scenarioIndex }, echoes) {
  const expectationColumns = headers
    .map((header, index) => ({ header, index }))
    .filter(({ header, index }) => index !== scenarioIndex && /\?\s*$/.test(String(header).trim()));

  const found = [];
  rows.forEach((cells, rowIndex) => {
    const name = String(cells[scenarioIndex] ?? "").trim();
    if (!name) return;
    if (GENERIC_SCENARIO_NAME.test(name)) {
      found.push({ row: rowIndex + 1, name, why: "names no variation" });
      return;
    }
    for (const column of expectationColumns) {
      const cell = String(cells[column.index] ?? "").trim().toUpperCase();
      const echo = echoes.find((one) => one.expectation.test(cell));
      if (echo && echo.echo.test(name)) {
        found.push({ row: rowIndex + 1, name, why: `paraphrases ${column.header} = ${cell}` });
      }
    }
  });
  return found;
}

/**
 * The functions and computed properties of the app (`Sources/`) that the named function calls,
 * read from the answer's changed app files and, for the rest, the scaffold's,
 * each with the pattern that finds a call of it. `renderer` is a call prefix such as
 * `text(for:`. Null when no app file declares the renderer.
 */
function appMembersCalledBy(allFiles, renderer, scaffoldAppFiles = []) {
  const [, rendererName, rendererLabel] = renderer.match(/^(\w+)\(\s*(\w*)/) || [];
  const isApp = (f) => /(^|\/)Sources\/.*\.swift$/.test(f.path);
  const changed = (allFiles || []).filter(isApp);
  const appFiles = [...changed, ...scaffoldAppFiles.filter((f) => isApp(f) && !changed.some((c) => c.path === f.path))];
  const declarations = appFiles.map((f) => swiftDeclarations(f.content));
  const firstLabel = (parameters) => {
    const first = (parameters.split(",")[0] || "").trim();
    const labelled = first.match(/^(\w+)\s+\w+\s*:/);
    return labelled ? labelled[1] : (first.match(/^(\w+)\s*:/) || [])[1] || "";
  };
  const functions = declarations.flatMap((d) => d.functions).map((fn) => ({ ...fn, label: firstLabel(fn.parameters) }));
  const isRenderer = (fn) => fn.name === rendererName && fn.label === (rendererLabel || "_");
  const rendering = functions.find(isRenderer);
  if (!rendering) return null;

  const callOf = (fn) => fn.label === "_" || fn.label === ""
    ? { label: `${fn.name}(`, pattern: new RegExp(`\\b${escapeRegExp(fn.name)}\\s*\\(\\s*(?!\\w+\\s*:)`) }
    : { label: `${fn.name}(${fn.label}:`, pattern: new RegExp(`\\b${escapeRegExp(fn.name)}\\s*\\(\\s*${fn.label}\\s*:`) };
  const properties = declarations.flatMap((d) => [...d.masked.matchAll(/\bvar\s+(\w+)\s*:\s*[^={\n]+\{/g)].map((m) => m[1]))
    .map((name) => ({ label: `.${name}`, pattern: new RegExp(`\\.${escapeRegExp(name)}\\b(?!\\s*\\()`) }));
  const members = [...functions.filter((fn) => !isRenderer(fn)).map(callOf), ...properties];
  return members.filter((member) => member.pattern.test(rendering.maskedBody));
}

/** The `@TableTest` tables of the test files whose function body matches the call pattern. */
function tablesCalling(allFiles, callPattern) {
  return swiftTestFiles(allFiles).flatMap((f) => {
    const bodies = new Map(swiftTableTestFunctions(f.content).map((fn) => [fn.name, maskSwiftLiteralsAndComments(fn.body)]));
    return tableTestTables(f.content).filter((table) => callPattern.test(bodies.get(table.method) || ""));
  });
}

/** Passes when one of the tables holds both sides of every boundary, as a cell or a value-set element. */
function boundaryVerdict(tables, boundaries, call) {
  if (tables.length === 0) {
    return { passed: false, evidence: `No @TableTest function calls ${call}` };
  }
  const holds = (table, value) => table.rows.some((row) => row.some((cell) =>
    cell === String(value) || (parseCollectionElements(cell) || []).map((e) => e.trim()).includes(String(value))));
  const missingIn = (table) => boundaries.flat().filter((value) => !holds(table, value));
  const best = tables.map((table) => ({ table, missing: missingIn(table) }))
    .sort((a, b) => a.missing.length - b.missing.length)[0];
  return best.missing.length === 0
    ? { passed: true, evidence: `${best.table.method} calls ${call} and holds ${boundaries.map((b) => b.join("/")).join(", ")}` }
    : { passed: false, evidence: `${best.table.method} calls ${call} but has no row for ${best.missing.join(", ")}` };
}

/**
 * A source line with its comment text removed: a Javadoc or block-comment line is empty, and a
 * trailing line comment is cut. An annotation named in a comment is prose, not an annotation.
 */
/**
 * The `// @known-issue` markers inside the tables of the Swift test files, as {reason, row}: the
 * text after the colon, and the data row on the next line. `row` is null when the next line is no
 * data row, which the library refuses at compile time.
 */
/** The test files that can hold a `@TableTest`: Swift test files, and JVM files of a test source set. */
function tableTestFiles(allFiles) {
  const jvmTestFiles = (allFiles || []).filter((f) => /\.(java|kt)$/.test(f.path) && /(^|\/)src\/test\//.test(f.path));
  return [...swiftTestFiles(allFiles), ...jvmTestFiles];
}

function knownIssueMarkers(allFiles) {
  const marker = /^\/\/\s*@known-issue\b\s*:?\s*(.*)$/;
  return tableTestFiles(allFiles)
    .flatMap((f) => tableTestLiterals(f.content))
    .flatMap((literal) => {
      const lines = literal.split("\n").map((line) => line.trim());
      return lines.flatMap((line, index) => {
        const match = line.match(marker);
        if (!match) return [];
        const next = lines[index + 1] || "";
        const isDataRow = next !== "" && !next.startsWith("//") && lines.slice(0, index).some((l) => l !== "" && !l.startsWith("//"));
        return [{ reason: match[1].trim(), row: isDataRow ? next.replace(/\s+/g, " ") : null }];
      });
    });
}

function withoutComment(line) {
  const trimmed = line.trimStart();
  if (trimmed.startsWith("*") || trimmed.startsWith("/*") || trimmed.startsWith("//")) return "";
  return line.replace(/\s\/\/.*$/, "");
}

const checkers = {
  "scenario-names-describe-conditions": ({ fileContent, evalSlug }) => {
    const echoes = SCENARIO_NAME_ECHOES[evalSlug];
    if (!echoes) {
      return {
        passed: false,
        evidence:
          `No paraphrase vocabulary registered for "${evalSlug}" in SCENARIO_NAME_ECHOES. ` +
          "Add one before marking this assertion deterministic on a new eval — grading it against " +
          "another domain's vocabulary would be worse than the LLM judgement it replaces.",
      };
    }

    const tables = tableTestTables(fileContent);
    if (tables.length === 0) return { passed: false, evidence: "No @TableTest table found" };

    const offenders = [];
    for (const table of tables) {
      // The scenario column is optional, and `tableTestTables` already decides whether this
      // table has one — from the column count against the parameter count. Deciding it again
      // here would be a second copy of that rule, free to drift from the shape the relations read.
      if (!table.hasScenarioColumn) continue;
      const found = namesEchoingTheirOwnRow(
        { headers: table.headers, rows: table.rows, scenarioIndex: 0 },
        echoes,
      );
      offenders.push(...found.map((one) => `${table.method} row ${one.row}: "${one.name}" ${one.why}`));
    }

    // "A single offending name fails the assertion. Judge every @TableTest method in the class."
    return offenders.length === 0
      ? { passed: true, evidence: "Every scenario name states the variation, not the outcome" }
      : { passed: false, evidence: offenders.slice(0, 3).join("; ") };
  },

  "has-tabletest-annotation": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const found = /@TableTest/.test(content);
    return {
      passed: found,
      evidence: found ? "Found @TableTest annotation" : "No @TableTest annotation found",
    };
  },

  "annotation-order": ({ fileContent, allFiles }) => {
    // Within each method's annotation block, require @DisplayName < @Description < @TableTest.
    // Blocks are per method and per file, so an earlier method's @Description is never
    // read as this method's.
    const violations = [];
    // How many @TableTest methods actually carried an annotation this could order. A method with
    // neither @DisplayName nor @Description has nothing to get wrong, so it passes — correctly,
    // but for no reason the assertion is about. Counting them is what stops a later reader taking
    // "annotations are in the right order" for a win when the real change was the annotations
    // disappearing: iteration-49 recorded exactly that on eval-20.
    let orderable = 0;

    for (const file of getTestSourceFiles(fileContent, allFiles)) {
      const lines = file.content.split('\n');
      const where = file.path === null ? "" : `${file.path} `;

      for (const block of splitIntoMemberBlocks(lines)) {
        const lineOf = (regex) => {
          const index = block.find(i => regex.test(withoutComment(lines[i])));
          return index === undefined ? -1 : index;
        };
        const tableTestLine = lineOf(/@TableTest\s*\(/);
        if (tableTestLine === -1) continue;

        const displayNameLine = lineOf(/@DisplayName/);
        const descriptionLine = lineOf(/@Description/);
        if (displayNameLine !== -1 || descriptionLine !== -1) orderable++;

        if (displayNameLine !== -1 && descriptionLine !== -1 && displayNameLine > descriptionLine) {
          violations.push(`${where}@DisplayName (line ${displayNameLine + 1}) after @Description (line ${descriptionLine + 1})`);
        }
        if (displayNameLine > tableTestLine) {
          violations.push(`${where}@DisplayName (line ${displayNameLine + 1}) after @TableTest (line ${tableTestLine + 1})`);
        }
        if (descriptionLine > tableTestLine) {
          violations.push(`${where}@Description (line ${descriptionLine + 1}) after @TableTest (line ${tableTestLine + 1})`);
        }
      }
    }

    if (violations.length === 0 && orderable === 0) {
      return {
        passed: true,
        evidence:
          "VACUOUS: no @TableTest method carries a @DisplayName or @Description, so there was no " +
          "ordering to check. This pass is not evidence that ordering improved — do not read a " +
          "move onto it as a win.",
      };
    }
    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? `Annotations in correct order (@DisplayName, @Description, @TableTest) across ${orderable} annotated method(s)`
        : `Order violations: ${violations.join("; ")}`,
    };
  },

  "no-if-switch-in-method": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const methods = extractTableTestMethodBodies(content);
    if (methods.length === 0) {
      if (!/@TableTest/.test(content)) {
        return { passed: false, evidence: "No @TableTest methods found" };
      }
      // @TableTest present but bodies unparseable: checker limitation, not a
      // model failure — do not record a spurious fail.
      return { passed: true, evidence: "Could not parse @TableTest method bodies (checker limitation) — review manually" };
    }

    const violations = [];
    for (const m of methods) {
      if (m.language === "swift") {
        // `#if` is a compiler directive. A Swift ternary needs whitespace on both sides of its `?`,
        // which optional chaining, `try?`, `as?`, an optional type and `??` never have.
        if (/(?<!#)\bif\b/.test(m.body)) violations.push(`if statement found in ${m.name}`);
        if (/\bguard\b/.test(m.body)) violations.push(`guard statement found in ${m.name}`);
        if (/\bswitch\b/.test(m.body)) violations.push(`switch statement found in ${m.name}`);
        if (/\s\?\s/.test(m.body)) violations.push(`ternary operator found in ${m.name}`);
        continue;
      }
      if (/\bif\s*\(/.test(m.body)) violations.push("if statement found in method body");
      if (/\bswitch\s*\(/.test(m.body)) violations.push("switch statement found in method body");
      // A ternary's `?` and `:` always sit in one statement, so `[^;]` bounds the search
      // without anchoring it to a single line — a ternary broken across lines to fit a
      // margin is the same rule in the body. `(?<!<)` keeps `Class<? extends Throwable>`
      // from reading as one.
      if (/(?<!<)\?[^;]*:/.test(m.body)) violations.push("ternary operator found in method body");
    }

    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? `${methods.length} method(s) checked — no if/switch/ternary`
        : violations.join("; "),
    };
  },

  "scenario-column-present": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const headerSets = parseTableHeaders(content);
    if (headerSets.length === 0) {
      return { passed: false, evidence: "No table headers found" };
    }

    const failures = [];
    for (const headers of headerSets) {
      const first = headers[0];
      if (first && first.endsWith("?")) {
        failures.push(`First column "${first}" ends with '?' (output column, not scenario)`);
      }
    }

    return {
      passed: failures.length === 0,
      evidence: failures.length === 0
        ? `First column(s): ${headerSets.map(h => `"${h[0]}"`).join(", ")}`
        : failures.join("; "),
    };
  },

  "has-question-mark-column": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const headerSets = parseTableHeaders(content);
    if (headerSets.length === 0) {
      return { passed: false, evidence: "No table headers found" };
    }

    const qCols = [];
    for (const headers of headerSets) {
      for (const h of headers) {
        if (h.endsWith("?")) qCols.push(h);
      }
    }

    return {
      passed: qCols.length > 0,
      evidence: qCols.length > 0
        ? `Question-mark columns: ${qCols.join(", ")}`
        : "No column names ending with '?'",
    };
  },

  "description-uses-textblock": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    if (!/@Description/.test(content)) {
      return { passed: true, evidence: "No @Description present — passes by default" };
    }

    // Check for string concatenation with + in @Description
    const descRegex = /@Description\s*\(([\s\S]*?)\)\s*(?=@|\bpublic\b|\bprivate\b|\bprotected\b|\bvoid\b)/g;
    let match;
    const violations = [];

    while ((match = descRegex.exec(content)) !== null) {
      const descContent = match[1].trim();
      if (descContent.includes('"""')) continue; // text block — good
      if (/"\s*\+\s*"/.test(descContent)) {
        violations.push("@Description uses string concatenation with +");
      }
    }

    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? "@Description uses text block or is short single-line"
        : violations.join("; "),
    };
  },

  "uses-value-sets": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    // Value set syntax: {val1, val2} in table data
    const found = /\{[^}]+,\s*[^}]+\}/.test(content);
    return {
      passed: found,
      evidence: found ? "Value set syntax found" : "No value set syntax {a, b} found",
    };
  },

  "single-assertion-in-method": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const methods = extractTableTestMethodBodies(content);
    if (methods.length === 0) {
      if (!/@TableTest/.test(content)) {
        return { passed: false, evidence: "No @TableTest methods found" };
      }
      return { passed: true, evidence: "Could not parse @TableTest method bodies (checker limitation) — review manually" };
    }

    // A @TableTest body executes identically for every row, so several
    // unconditional assertions (one per observable output of a result object
    // that has no value equality) are still a single uniform pattern. What the
    // assertion forbids is *different assertions per scenario* — a body that
    // branches on a row value to choose what or how it asserts. That requires
    // row-dependent control flow: if/switch/ternary (also caught by
    // no-if-switch-in-method) or a try/catch that asserts exceptions on some
    // rows and values on others. Count of assertion statements is irrelevant.
    const violations = [];
    for (const m of methods) {
      const smells = [];
      if (/\bif\s*\(/.test(m.body)) smells.push("if");
      if (/\bswitch\s*\(/.test(m.body)) smells.push("switch");
      if (/\?[^:\n]*:/.test(m.body)) smells.push("ternary");
      if (/\btry\s*\{/.test(m.body) && /\bcatch\s*\(/.test(m.body)) smells.push("try/catch");
      if (smells.length > 0) {
        violations.push(`${m.name} branches the assertion on the row (${smells.join(", ")})`);
      }
    }

    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? `${methods.length} method(s) apply one uniform assertion pattern to all rows`
        : violations.join("; "),
    };
  },

  "has-three-data-rows": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const totalRows = countDataRows(content);
    return {
      passed: totalRows === 3,
      evidence: `Found ${totalRows} data row(s)`,
    };
  },

  "fewer-than-nine-rows": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const totalRows = countDataRows(content);
    return {
      passed: totalRows < 9,
      evidence: `Found ${totalRows} data row(s)`,
    };
  },

  "no-groovy-syntax": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const patterns = [
      { regex: /\bdef\s+/, label: "def keyword" },
      { regex: /\bwhere\s*:/, label: "where:" },
      { regex: /\bexpect\s*:/, label: "expect:" },
      { regex: /\bgiven\s*:/, label: "given:" },
      { regex: /#\w+/, label: "GString interpolation" },
      { regex: /\bthrown\s*\(/, label: "thrown()" },
      { regex: /\bold\s*\(/, label: "old()" },
    ];

    const found = [];
    for (const p of patterns) {
      if (p.regex.test(content)) found.push(p.label);
    }

    return {
      passed: found.length === 0,
      evidence: found.length === 0
        ? "No Groovy/Spock syntax found"
        : `Found: ${found.join(", ")}`,
    };
  },





  "spock-dependency-removed": dependencyRemovedChecker("Spock/Groovy", /org\.spockframework|spock-core|org\.codehaus\.groovy|apache\.groovy|groovy-all/),


  "has-descriptive-title": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    if (/@DisplayName/.test(content)) {
      return { passed: true, evidence: "@DisplayName annotation present" };
    }
    const methods = extractTableTestMethodBodies(content);
    if (methods.length === 0) {
      return { passed: false, evidence: "No @TableTest methods found" };
    }
    const offenders = [];
    for (const m of methods) {
      const raw = m.name;
      if (raw.startsWith("`")) {
        // Kotlin backtick name: qualifies if it reads as a multi-word phrase
        if (raw.slice(1, -1).trim().split(/\s+/).length < 2) offenders.push(raw);
        continue;
      }
      if (/^test(\d+|method|case\d*)?$/i.test(raw)) {
        offenders.push(raw);
        continue;
      }
      const words = raw.replace(/([a-z0-9])([A-Z])/g, "$1 $2").split(/[\s_]+/).filter(Boolean);
      if (words.length < 2) offenders.push(raw);
    }
    return {
      passed: offenders.length === 0,
      evidence: offenders.length === 0
        ? `${methods.length} @TableTest method name(s) read as descriptive titles (no @DisplayName needed)`
        : `Non-descriptive method name(s): ${offenders.join(", ")}`,
    };
  },

  "has-tabletest-dependency": ({ fileContent, allFiles }) => {
    // Deliberately version-agnostic: the assertion text requires the artifact, not a
    // particular release. A pinned version here silently fails every correct output
    // from the day the library is bumped, which reads as a skill regression.
    const buildFiles = (allFiles || []).filter(f =>
      f.path === "pom.xml" || f.path === "build.gradle" || f.path === "build.gradle.kts"
    );
    if (buildFiles.length === 0) {
      // Fall back to checking fileContent (response.md) for build file snippets
      if (/tabletest-junit/.test(fileContent)) {
        return { passed: true, evidence: "Found tabletest-junit in response" };
      }
      return { passed: false, evidence: "No build file found in outputs and no tabletest-junit reference in response" };
    }
    const content = buildFiles.map(f => f.content).join('\n');
    if (/tabletest-junit/.test(content)) {
      return { passed: true, evidence: "Build file contains tabletest-junit" };
    }
    return { passed: false, evidence: "Build file does not contain tabletest-junit dependency" };
  },

  "null-as-blank-cell": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    // Check that no table data row contains literal "null" as a cell value
    const tableTestRegex = /@TableTest\s*\(\s*(?:value\s*=\s*)?["\"]{3}([\s\S]*?)["\"]{3}\s*\)/g;
    let match;
    const violations = [];

    while ((match = tableTestRegex.exec(content)) !== null) {
      const tableContent = match[1];
      const lines = tableContent.split('\n').map(l => l.trim()).filter(l => l.length > 0 && l.includes('|'));
      // Skip header (first line), check data rows
      for (let i = 1; i < lines.length; i++) {
        const cells = lines[i].split('|').map(c => c.trim()).filter(c => c.length > 0);
        // Skip first cell (scenario column), check remaining for literal "null"
        for (let j = 1; j < cells.length; j++) {
          if (cells[j].toLowerCase() === 'null') {
            violations.push(`Row ${i}: cell "${cells[j]}" is literal null (should be blank)`);
          }
        }
      }
    }

    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? "No literal null values found in table data cells"
        : violations.slice(0, 3).join("; "),
    };
  },

  "empty-string-uses-quotes": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    // Check that at least one table cell contains "" or '' (quoted empty string)
    const found = /\|\s*(['"])\1\s*(?:\||$)/m.test(content);
    return {
      passed: found,
      evidence: found
        ? "Found quoted empty string in table cell"
        : "No quoted empty string ('\"\"' or \"''\") found in table cells",
    };
  },

  "list-syntax-correct": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const listCells = eachDataCell(content).filter((c) => c.param && LIST_TYPE.test(c.param.type));
    const violations = listCells
      .filter((c) => c.cell !== "" && !c.cell.startsWith("["))
      .map((c) => `${c.table.method} row ${c.rowIndex + 1}, column "${c.header}": ${c.cell} is not bracket syntax`);
    if (listCells.length === 0) {
      return { passed: true, evidence: "No List-typed column in any table — nothing to check." };
    }
    return verdict(violations, `All ${listCells.length} List-typed cell(s) use bracket syntax.`);
  },

  "set-syntax-correct": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const setCells = eachDataCell(content).filter((c) => c.param && SET_TYPE.test(c.param.type));
    const violations = setCells
      .filter((c) => c.cell !== "" && !c.cell.startsWith("{"))
      .map((c) => `${c.table.method} row ${c.rowIndex + 1}, column "${c.header}": ${c.cell} is not brace syntax`);
    if (setCells.length === 0) {
      return { passed: true, evidence: "No Set-typed column in any table — nothing to check." };
    }
    return verdict(violations, `All ${setCells.length} Set-typed cell(s) use brace syntax.`);
  },

  "empty-list-explicit": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const listCells = eachDataCell(content).filter((c) => c.param && LIST_TYPE.test(c.param.type));
    if (listCells.length === 0) {
      return { passed: true, evidence: "No List-typed column in any table — nothing to check." };
    }
    const explicit = listCells.find((c) => c.cell === "[]");
    return {
      passed: Boolean(explicit),
      evidence: explicit
        ? `${explicit.table.method} row ${explicit.rowIndex + 1} writes the empty list as [] in column "${explicit.header}".`
        : "No List-typed cell is written as []; an empty list is never distinguished from a blank cell (null).",
    };
  },

  "special-chars-quoted": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const violations = [];
    for (const c of eachDataCell(content)) {
      const elements = parseCollectionElements(c.cell);
      if (!elements) continue;
      // A Map cell is written `[k: v]`, so its colons are structure. Only a List or Set column
      // turns an unquoted colon into a mis-parse — the element becomes a map entry.
      const colonIsData = c.param && (LIST_TYPE.test(c.param.type) || SET_TYPE.test(c.param.type));
      for (const element of elements) {
        if (element === "" || isQuoted(element) || isNestedCollection(element)) continue;
        const offenders = [];
        if (colonIsData && element.includes(":")) offenders.push("colon");
        if (element.includes("|")) offenders.push("pipe");
        if (/[\][{}]/.test(element)) offenders.push("bracket");
        if (offenders.length > 0) {
          violations.push(
            `${c.table.method} row ${c.rowIndex + 1}, column "${c.header}": element ${element} contains an unquoted ${offenders.join("/")}`
          );
        }
      }
    }
    return verdict(violations, "Every collection element containing a colon, pipe or bracket is quoted.");
  },

  "pipe-quoted": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const violations = [];
    let quotedPipes = 0;
    for (const c of eachDataCell(content)) {
      const elements = parseCollectionElements(c.cell) || [c.cell];
      for (const element of elements) {
        if (!element.includes("|")) continue;
        if (isQuoted(element) || isNestedCollection(element)) quotedPipes++;
        else violations.push(`${c.table.method} row ${c.rowIndex + 1}, column "${c.header}": ${element} holds an unquoted pipe`);
      }
    }
    if (violations.length === 0 && quotedPipes === 0) {
      return { passed: true, evidence: "No value in any table contains a pipe — nothing to check." };
    }
    return verdict(violations, `All ${quotedPipes} pipe-containing value(s) are quoted.`);
  },

  "no-blank-collection-elements": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const violations = [];
    for (const c of eachDataCell(content)) {
      const elements = parseCollectionElements(c.cell);
      if (!elements) continue;
      elements.forEach((element, i) => {
        if (element === "") {
          violations.push(
            `${c.table.method} row ${c.rowIndex + 1}, column "${c.header}": ${c.cell} has a blank element at position ${i + 1}`
          );
        }
      });
    }
    return verdict(violations, "No collection value contains a blank element.");
  },

  "newline-in-cell": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    // A literal line break inside a row cannot survive as a row: it splits into two lines and the
    // halves carry the wrong number of cells. Column-count agreement with the header is therefore
    // the decidable form of "the newline did not break the row structure".
    const violations = [];
    for (const table of tableTestTables(content)) {
      table.rows.forEach((row, i) => {
        if (row.length !== table.headers.length) {
          violations.push(
            `${table.method} row ${i + 1}: ${row.length} cells against ${table.headers.length} headers — a row split by a literal line break, or an unquoted pipe`
          );
        }
      });
    }
    return verdict(violations, "Every data row has the same cell count as its header; no row is broken by a literal newline.");
  },

  "output-is-kotlin": ({ allFiles }) => {
    const ktFiles = allFiles.filter(f => f.path.endsWith(".kt") && /src\/test\//.test(f.path));
    const javaFiles = allFiles.filter(f => f.path.endsWith(".java") && /src\/test\//.test(f.path));
    if (ktFiles.length > 0 && javaFiles.length === 0) {
      return { passed: true, evidence: `Found ${ktFiles.length} Kotlin test file(s): ${ktFiles.map(f => f.path).join(", ")}` };
    }
    if (ktFiles.length === 0) {
      return { passed: false, evidence: `No Kotlin test files found. Java test files: ${javaFiles.map(f => f.path).join(", ") || "none"}` };
    }
    return { passed: false, evidence: `Mixed output: Kotlin: ${ktFiles.map(f => f.path).join(", ")}; Java: ${javaFiles.map(f => f.path).join(", ")}` };
  },

  "no-parameterized-test": ({ fileContent, allFiles }) => {
    const content = getTestSourceContent(fileContent, allFiles);
    const found = /@ParameterizedTest/.test(content);
    return {
      passed: !found,
      evidence: found
        ? "Test source uses @ParameterizedTest instead of @TableTest"
        : "No @ParameterizedTest in test source",
    };
  },

  // --- Markdown tables (spec-by-example skill) ---

  "produces-markdown-table": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const tables = parseTableHeaders(content);
    return {
      passed: tables.length > 0,
      evidence: tables.length > 0
        ? `${tables.length} markdown table(s); first header: ${tables[0].join(" | ")}`
        : "No markdown table found (a table needs a header row, an alignment row, and pipe-delimited cells)",
    };
  },

  "produces-multiple-tables": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const tables = parseTableHeaders(content);
    return {
      passed: tables.length >= 2,
      evidence: `${tables.length} markdown table(s): ${tables.map(h => `"${h[0]}"`).join(", ") || "none"}`,
    };
  },

  "output-columns-have-question-marks": ({ fileContent, allFiles }) => {
    const content = getCheckContent(fileContent, allFiles);
    const tables = parseTableHeaders(content);
    if (tables.length === 0) {
      return { passed: false, evidence: "No table headers found" };
    }
    const without = tables.filter(headers => !headers.some(h => h.endsWith("?")));
    return {
      passed: without.length === 0,
      evidence: without.length === 0
        ? `All ${tables.length} table(s) name at least one output column with '?'`
        : `No '?' column in: ${without.map(h => h.join(" | ")).join("; ")}`,
    };
  },

  // --- Python (table-driven-testing skill) ---

  "uses-parametrize": ({ fileContent, allFiles }) => {
    const content = getPythonTestContent(fileContent, allFiles);
    const found = /@pytest\.mark\.parametrize/.test(content);
    return {
      passed: found,
      evidence: found ? "Found @pytest.mark.parametrize" : "No @pytest.mark.parametrize found",
    };
  },

  "parametrize-has-ids": ({ fileContent, allFiles }) => {
    const content = getPythonTestContent(fileContent, allFiles);
    if (!/@pytest\.mark\.parametrize/.test(content)) {
      return { passed: false, evidence: "No @pytest.mark.parametrize found" };
    }
    const found = /\bids\s*=/.test(content) || /pytest\.param\([^)]*\bid\s*=/.test(content);
    return {
      passed: found,
      evidence: found
        ? "Parametrized cases carry ids (ids= or pytest.param id=)"
        : "No ids= argument or pytest.param(id=...) found",
    };
  },

  "no-if-in-python-test": ({ fileContent, allFiles }) => {
    const content = getPythonTestContent(fileContent, allFiles);
    const violations = [];
    let inTest = false;
    let defIndent = 0;
    for (const line of content.split("\n")) {
      const def = line.match(/^(\s*)def\s+(\w+)/);
      if (def) {
        inTest = def[2].startsWith("test_");
        defIndent = def[1].length;
        continue;
      }
      if (!inTest || line.trim() === "") continue;
      const indent = line.match(/^(\s*)/)[1].length;
      if (indent <= defIndent) {
        inTest = false;
        continue;
      }
      if (/^\s*(if|elif)\b/.test(line)) violations.push(line.trim());
    }
    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? "No if/elif statements in test function bodies"
        : `Branching in test body: ${violations.slice(0, 3).join("; ")}`,
    };
  },

  // --- Swift (tabletest-swift skill) ---

  // A form the app never decodes is a conversion in the test target, never an `init(from:)` in
  // the app. The outputs hold only the files the agent wrote or changed, so an eval's scaffold
  // must hold no `init(from:)` of its own in `Sources/`.
  "no-decoder-in-app-code": ({ allFiles }) => {
    const offenders = (allFiles || [])
      .filter((f) => /(^|\/)Sources\/.*\.swift$/.test(f.path))
      .filter((f) => /\binit\s*\(\s*from\s+\w+\s*:/.test(f.content))
      .map((f) => f.path);
    return offenders.length === 0
      ? { passed: true, evidence: "No init(from:) in app code" }
      : { passed: false, evidence: `init(from:) written into app code: ${offenders.join(", ")}` };
  },

  // A `@TableTest` function at file scope compiles, but the tabletest-swift README puts each one
  // inside a type: a suite groups the tables of one subject and holds their shared fixtures.
  "tabletest-function-in-a-type": ({ allFiles }) => {
    const testFiles = (allFiles || []).filter((f) => f.path.endsWith(".swift")
      && !/(^|\/)Package\.swift$/.test(f.path) && !/(^|\/)Sources\//.test(f.path));
    const functions = testFiles.flatMap((f) => swiftTableTestFunctions(f.content)
      .map((fn) => ({ name: fn.name, inType: swiftBraceDepthAt(f.content, fn.attributeIndex) > 0 })));
    if (functions.length === 0) {
      return { passed: false, evidence: "No @TableTest function found" };
    }
    const outside = functions.filter((fn) => !fn.inType).map((fn) => fn.name);
    return outside.length === 0
      ? { passed: true, evidence: `${functions.length} @TableTest function(s), each inside a type` }
      : { passed: false, evidence: `@TableTest at file scope: ${outside.join(", ")}` };
  },

  // A test-local enum with `String` raw values reads a situation or an action from its cell and
  // builds the fixture. Its branch belongs in a member of the enum: a helper of the test type that
  // takes the enum and branches on it is the branch of the test function, moved one call away.
  "no-branch-on-table-enum-outside-it": ({ allFiles }) => {
    const violations = [];
    let enums = 0;
    for (const file of swiftTestFiles(allFiles)) {
      const { functions, masked } = swiftDeclarations(file.content);
      const names = [...masked.matchAll(/\benum\s+(\w+)\s*:\s*String\b/g)].map((m) => m[1]);
      enums += names.length;
      for (const enumName of names) {
        const typed = new RegExp(`^(?:inout\\s+)?(?:[\\w]+\\.)*${enumName}[?!]?$`);
        const properties = [...masked.matchAll(new RegExp(`\\b(?:let|var)\\s+(\\w+)\\s*:\\s*(?:\\w+\\.)*${enumName}\\b`, "g"))]
          .map((m) => m[1]);
        for (const fn of functions) {
          const member = fn.enclosing.some((b) => (b.kind === "enum" || b.kind === "extension") && b.name === enumName);
          if (member) continue;
          const values = parseParameterList(fn.parameters)
            .filter((p) => typed.test(p.type.trim()))
            .map((p) => p.name)
            .concat(properties);
          const found = [...new Set(values)].flatMap((value) => branchesOn(fn.maskedBody, value));
          if (found.length > 0) {
            violations.push(`${file.path}: ${fn.name} branches on the test-local enum ${enumName} (${found.join(", ")}) outside enum ${enumName}`);
          }
        }
      }
    }
    if (violations.length === 0 && enums === 0) {
      return {
        passed: true,
        evidence: "VACUOUS: the test files declare no enum with String raw values, so there was no branch to place.",
      };
    }
    return verdict(violations, `${enums} test-local enum(s); every branch on one is a member of that enum`);
  },

  // A default or an optional map in the body converts a cell on the way in: the body takes a
  // branch the table does not show. The conversion belongs in a conformance in the test target.
  "no-default-in-test-function": ({ fileContent, allFiles }) => {
    const files = swiftTestFiles(allFiles);
    const sources = files.length > 0 ? files : [{ path: null, content: fileContent }];
    const functions = sources.flatMap((f) => swiftTableTestFunctions(f.content));
    if (functions.length === 0) return { passed: false, evidence: "No Swift @TableTest function found" };

    const violations = [];
    for (const fn of functions) {
      const body = maskSwiftLiteralsAndComments(fn.body);
      if (/\?\?/.test(body)) violations.push(`${fn.name} defaults a value with ??`);
      for (const p of parseParameterList(fn.parameters)) {
        if (new RegExp(`\\b${escapeRegExp(p.name)}\\s*\\??\\.(?:map|flatMap|compactMap)\\b`).test(body)) {
          violations.push(`${fn.name} maps its parameter ${p.name}`);
        }
      }
    }
    return verdict(violations, `${functions.length} @TableTest function(s); no ?? and no .map on a parameter`);
  },

  // A long text in a cell is the rendering of a decision. The table holds the decision as data,
  // and a sentence is asserted outside the table. One long cell makes the whole table wide, so
  // the test is on the longest cell, not on a count of rows. The width comes from the assertion.
  "no-long-text-cell": ({ allFiles, assertion }) => {
    const limit = (assertion && assertion.max_cell_chars) || 100;
    const tables = swiftTestFiles(allFiles).flatMap((f) => tableTestTables(f.content));
    if (tables.length === 0) return { passed: false, evidence: "No @TableTest table found" };
    const violations = tables.flatMap((table) => table.rows.flatMap((row, rowIndex) => row
      .filter((cell) => cell.length > limit)
      .map((cell) => `${table.method}, row ${rowIndex + 1}: a cell of ${cell.length} characters`)));
    return verdict(violations, `${tables.length} table(s); no cell over ${limit} characters`);
  },

  // A person reads the wording, so a test that compares a constant sentence with a copy of it
  // checks only that the two copies agree. One such sentence can be the wiring check; more is a
  // test for each constant. The cells of a table are the width check's, so table literals are
  // left out. The limits come from the assertion.
  "constant-text-not-restated": ({ allFiles, assertion }) => {
    const limit = (assertion && assertion.max_literal_chars) || 100;
    const allowed = assertion && assertion.max_long_literals !== undefined ? assertion.max_long_literals : 1;
    const files = swiftTestFiles(allFiles);
    if (files.length === 0) return { passed: false, evidence: "No Swift test file found" };
    const long = files.flatMap((file) => {
      const tables = tableTestAttributes(file.content);
      const inTable = (literal) => tables.some((t) => literal.start >= t.index && literal.end <= t.end);
      return swiftStringLiterals(file.content)
        .filter((literal) => !inTable(literal) && literal.text.length > limit)
        .map((literal) => `${file.path}: a string literal of ${literal.text.length} characters`);
    });
    if (long.length > allowed) {
      return { passed: false, evidence: `${long.length} string literals over ${limit} characters outside the tables (at most ${allowed}): ${long.join("; ")}` };
    }
    return { passed: true, evidence: `${long.length} string literal(s) over ${limit} characters outside the tables (at most ${allowed})` };
  },

  // The rule is in the function that decides, so a table calls it and straddles each line the
  // rule draws. A boundary reached only through a rendering of the decision is tested inside the
  // rendering's text. The assertion names the call (`decides`) and the lines (`boundaries`).
  //
  // Where the agent is to add the deciding function, it chooses the name, so the assertion names
  // the function that renders the decision instead (`decided_inside`). Any function or computed
  // property of the app that the renderer calls can then hold the decision.
  "rules-tested-on-the-decision": ({ allFiles, assertion, scaffoldAppFiles = [] }) => {
    const call = assertion && assertion.decides;
    const renderer = assertion && assertion.decided_inside;
    const boundaries = (assertion && assertion.boundaries) || [];
    if ((!call && !renderer) || boundaries.length === 0) {
      return { passed: false, evidence: 'The assertion names no call: give it "decides" or "decided_inside", and "boundaries", in eval.json.' };
    }
    if (!call) {
      const seams = appMembersCalledBy(allFiles, renderer, scaffoldAppFiles);
      if (seams === null) return { passed: false, evidence: `No ${renderer}) found under Sources/` };
      if (seams.length === 0) {
        return { passed: false, evidence: `${renderer}) calls no function or property of the app: the decision has no seam` };
      }
      const tables = seams.flatMap((seam) => tablesCalling(allFiles, seam.pattern));
      return boundaryVerdict([...new Set(tables)], boundaries, seams.map((seam) => seam.label).join(" or "));
    }
    const callPattern = new RegExp(`\\b${escapeRegExp(call).replace(/\\\(/, "\\s*\\(\\s*")}`);
    return boundaryVerdict(tablesCalling(allFiles, callPattern), boundaries, call);
  },

  // The tables a change does not touch stay as they were. The assertion names them in eval.json
  // (`functions`), and the runner hands the scaffold's own test files in as `scaffoldFiles`.
  "untouched-tables-unchanged": ({ allFiles, assertion, scaffoldFiles }) => {
    const names = (assertion && assertion.functions) || [];
    if (names.length === 0) {
      return { passed: false, evidence: 'The assertion names no table: give it "functions" in eval.json.' };
    }
    const literalsByFunction = (files) => {
      const found = new Map();
      for (const f of swiftTestFiles(files)) {
        for (const attribute of tableTestAttributes(f.content)) {
          const fn = swiftFunctionAfter(f.content.slice(attribute.end));
          if (fn) found.set(fn.name, attribute.literal);
        }
      }
      return found;
    };
    const before = literalsByFunction(scaffoldFiles);
    const after = literalsByFunction(allFiles);
    const violations = [];
    for (const name of names) {
      if (!before.has(name)) violations.push(`the scaffold has no @TableTest function ${name}`);
      else if (!after.has(name)) violations.push(`${name} is no longer a @TableTest in the answer`);
      else if (after.get(name) !== before.get(name)) violations.push(`the table of ${name} differs from the scaffold's`);
    }
    return verdict(violations, `${names.length} table(s) byte-equal to the scaffold: ${names.join(", ")}`);
  },

  // A `// @known-issue` comment on the line directly above a data row keeps a row that the code
  // gets wrong in its table: the row runs, and the test fails when the row starts to pass.
  "known-issue-marker-on-a-row": ({ allFiles }) => {
    const markers = knownIssueMarkers(allFiles);
    if (markers.length === 0) return { passed: false, evidence: "No @known-issue marker in a table" };
    const stray = markers.filter((marker) => marker.row === null);
    return stray.length === 0
      ? { passed: true, evidence: `Marked row(s): ${markers.map((marker) => marker.row).join("; ")}` }
      : { passed: false, evidence: `A @known-issue marker has no data row on the next line (${stray.length})` };
  },

  // The reason of a marker is what a report shows beside the row.
  "known-issue-marker-has-a-reason": ({ allFiles }) => {
    const markers = knownIssueMarkers(allFiles);
    if (markers.length === 0) return { passed: false, evidence: "No @known-issue marker in a table" };
    const bare = markers.filter((marker) => marker.reason === "");
    return bare.length === 0
      ? { passed: true, evidence: `Reason(s): ${markers.map((marker) => marker.reason).join("; ")}` }
      : { passed: false, evidence: `${bare.length} @known-issue marker(s) with no reason` };
  },

  // Some words must never be a cell: the keys under which an app stores a value, for example.
  // `values` in eval.json lists them. A cell holds one also inside a set, a list or quotes.
  "no-cell-holds-a-listed-value": ({ allFiles, assertion }) => {
    const values = (assertion && assertion.values) || [];
    if (values.length === 0) {
      return { passed: false, evidence: 'The assertion lists no value: give it "values" in eval.json.' };
    }
    const holds = (cell, value) => new RegExp(`(^|[^A-Za-z0-9_])${escapeRegExp(value)}([^A-Za-z0-9_]|$)`).test(cell);
    const violations = swiftTestFiles(allFiles)
      .flatMap((f) => eachDataCell(f.content))
      .flatMap(({ table, header, cell }) => values
        .filter((value) => holds(cell, value))
        .map((value) => `${table.method} column "${header}" holds ${value}`));
    return verdict([...new Set(violations)], `No cell holds one of the ${values.length} listed value(s)`);
  },

  // One line in the test target can change how a cell reads an app type: an extension that adds a
  // protocol and has no body. `typeName` and `protocol` in eval.json name the two.
  "empty-conformance-in-test-target": ({ allFiles, assertion }) => {
    const { typeName, protocol } = assertion || {};
    if (!typeName || !protocol) {
      return { passed: false, evidence: 'The assertion names no conformance: give it "typeName" and "protocol" in eval.json.' };
    }
    const head = new RegExp(`\\bextension\\s+${escapeRegExp(typeName)}\\s*:([^{]*)\\{`, "g");
    const found = [];
    for (const f of swiftTestFiles(allFiles)) {
      const masked = maskSwiftLiteralsAndComments(f.content);
      let match;
      while ((match = head.exec(masked)) !== null) {
        if (!new RegExp(`\\b${escapeRegExp(protocol)}\\b`).test(match[1])) continue;
        const open = match.index + match[0].length - 1;
        const close = matchingBrace(masked, open);
        found.push({ path: f.path, empty: close !== -1 && masked.slice(open + 1, close).trim() === "" });
      }
    }
    if (found.length === 0) {
      return { passed: false, evidence: `No extension ${typeName}: ${protocol} in the test target` };
    }
    const withBody = found.filter((one) => !one.empty);
    return withBody.length === 0
      ? { passed: true, evidence: `extension ${typeName}: ${protocol} {} in ${found[0].path}` }
      : { passed: false, evidence: `extension ${typeName}: ${protocol} has a body in ${withBody[0].path}` };
  },

  // A test library must not reach the users of a package. The lowest release of tabletest-swift that
  // the skill needs is in `assertion.version`.
  "tabletest-on-test-target-only": ({ allFiles, assertion }) => {
    const manifest = packageManifest(allFiles);
    const dependency = manifest.match(/\.package\([^)]*tabletest-swift(?:\.git)?"\s*,[^)]*?"(\d+(?:\.\d+)*)"/);
    if (!dependency) return { passed: false, evidence: "Package.swift has no versioned tabletest-swift package" };
    if (!versionAtLeast(dependency[1], assertion.version)) {
      return { passed: false, evidence: `tabletest-swift ${dependency[1]} is below ${assertion.version}` };
    }
    const usesTableTest = (call) => /\.product\(\s*name:\s*"TableTest"/.test(call);
    if (swiftCalls(manifest, "(?:executableTarget|target|macro|plugin)").some(usesTableTest)) {
      return { passed: false, evidence: "A target that ships depends on TableTest" };
    }
    return swiftCalls(manifest, "testTarget").some(usesTableTest)
      ? { passed: true, evidence: `tabletest-swift ${dependency[1]}, on the test target only` }
      : { passed: false, evidence: "No test target depends on the TableTest product" };
  },

  // The scaffold has the tools version in `assertion.tools_version` and no `platforms`.
  "package-manifest-otherwise-unchanged": ({ allFiles, assertion }) => {
    const manifest = packageManifest(allFiles);
    const tools = (manifest.match(/swift-tools-version:\s*([\d.]+)/) || [])[1];
    const changes = [
      ...(tools === assertion.tools_version ? [] : [`tools version ${tools}, was ${assertion.tools_version}`]),
      ...(/\bplatforms\s*:/.test(manifest) ? ["platforms added"] : []),
    ];
    return changes.length === 0
      ? { passed: true, evidence: `tools version ${tools}, no platforms` }
      : { passed: false, evidence: changes.join("; ") };
  },

  // `@ColumnRole` on a parameter tells a report how to show its column. `role` in eval.json names
  // the role without its dot, such as "lines".
  // The lowest release of tabletest-junit that the eval's feature needs is in `assertion.version`.
  "tabletest-junit-at-least": ({ allFiles, assertion }) => {
    const buildFiles = (allFiles || []).filter((f) => /(^|\/)(pom\.xml|build\.gradle(\.kts)?)$/.test(f.path));
    const versions = buildFiles.flatMap((f) => [
      ...f.content.matchAll(/org\.tabletest:tabletest-junit:(\d+(?:\.\d+)*)/g),
      ...f.content.matchAll(/<artifactId>tabletest-junit<\/artifactId>\s*<version>(\d+(?:\.\d+)*)<\/version>/g),
    ].map((match) => match[1]));
    if (versions.length === 0) return { passed: false, evidence: "No version of tabletest-junit in a build file" };
    const tooLow = versions.filter((version) => !versionAtLeast(version, assertion.version));
    return tooLow.length === 0
      ? { passed: true, evidence: `tabletest-junit ${versions.join(", ")}` }
      : { passed: false, evidence: `tabletest-junit ${tooLow.join(", ")} is below ${assertion.version}` };
  },

  "parameter-has-column-role": ({ allFiles, assertion }) => {
    const role = assertion && assertion.role;
    if (!role) return { passed: false, evidence: 'The assertion names no role: give it "role" in eval.json.' };
    const withRole = new RegExp(`@ColumnRole\\(\\s*\\.${escapeRegExp(role)}\\b(?:\\([^)]*\\))?\\s*\\)\\s*(\\w+)\\s*:`);
    const parameters = swiftTestFiles(allFiles)
      .flatMap((f) => swiftTableTestFunctions(f.content))
      .map((fn) => fn.parameters.match(withRole))
      .filter(Boolean)
      .map((match) => match[1]);
    return parameters.length > 0
      ? { passed: true, evidence: `@ColumnRole(.${role}) on the parameter ${parameters.join(", ")}` }
      : { passed: false, evidence: `No @TableTest parameter has @ColumnRole(.${role})` };
  },

  // --- Swift (table-driven-testing skill) ---

  "uses-test-arguments": ({ fileContent, allFiles }) => {
    const content = getSwiftTestContent(fileContent, allFiles);
    const attributes = extractSwiftTestAttributes(content);
    if (attributes.length === 0) {
      return { passed: false, evidence: "No @Test attribute found" };
    }
    const found = attributes.some(attr => /\barguments\s*:/.test(attr));
    return {
      passed: found,
      evidence: found
        ? "Found @Test(arguments:)"
        : `${attributes.length} @Test attribute(s) found, none with arguments:`,
    };
  },

  "no-loop-in-swift-test": ({ fileContent, allFiles }) => {
    const content = getSwiftTestContent(fileContent, allFiles);
    const bodies = extractSwiftTestFunctionBodies(content);
    if (bodies.length === 0) {
      return { passed: false, evidence: "No @Test function found" };
    }
    const violations = bodies.filter(({ body }) =>
      /\bfor\s+[\w`(]/.test(body) || /\bwhile\b/.test(body) || /\.forEach\b/.test(body)
    );
    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? "No loops in @Test function bodies"
        : `Loop over cases in @Test body: ${violations.map(v => v.name).join(", ")}`,
    };
  },

  "no-if-in-swift-test": ({ fileContent, allFiles }) => {
    const content = getSwiftTestContent(fileContent, allFiles);
    const bodies = extractSwiftTestFunctionBodies(content);
    if (bodies.length === 0) {
      return { passed: false, evidence: "No @Test function found" };
    }
    const violations = bodies.filter(({ body }) =>
      /\bif\b/.test(body) || /\bswitch\b/.test(body) || /\bguard\b/.test(body)
    );
    return {
      passed: violations.length === 0,
      evidence: violations.length === 0
        ? "No if/switch/guard statements in @Test function bodies"
        : `Branching in @Test body: ${violations.map(v => v.name).join(", ")}`,
    };
  },
};

// Aliases for eval-specific prefixed assertion IDs that map to the same checker
const aliases = {
  "1.12-format-annotation-order": "annotation-order",
  "1.13-format-description-textblock": "description-uses-textblock",
  "2.13-format-annotation-order": "annotation-order",
  "2.14-format-description-textblock": "description-uses-textblock",
  "result-column-with-question-mark": "has-question-mark-column",
  "output-column-has-question-mark": "has-question-mark-column",
  "1.10-format-displayname": "has-descriptive-title",
  "2.10-format-displayname": "has-descriptive-title",
};

for (const [alias, target] of Object.entries(aliases)) {
  if (checkers[target]) checkers[alias] = checkers[target];
}

module.exports = {
  checkers,
  extractTableTestMethodBodies,
  parseTableHeaders,
  countDataRows,
  splitRowCells,
  GENERIC_SCENARIO_NAME,
  SCENARIO_NAME_ECHOES,
  namesEchoingTheirOwnRow,
  parseCollectionElements,
  parseParameterList,
  tableTestTables,
  tableTestLiterals,
};
