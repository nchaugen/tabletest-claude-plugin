"use strict";

const fs = require("fs");
const path = require("path");

const repoRoot = path.join(__dirname, "..");

/**
 * Every stored verdict for one slot, oldest first, over the draws that used the same eval definition
 * the run did — a moved slot means nothing until you know how often it moves by itself. Draws at
 * other fingerprints are left out because their verdicts answer a different question.
 */
function priorVerdicts(skill, evalId, fingerprint, assertion, excludeIteration) {
  const officialDir = path.join(repoRoot, "iterations", skill);
  if (!fs.existsSync(officialDir)) return [];
  const iterationNumber = (name) => parseInt(name.split("-")[1], 10);
  return fs.readdirSync(officialDir)
    .filter((name) => name.startsWith("iteration-") && name !== `iteration-${excludeIteration}`)
    .filter((name) => fs.existsSync(path.join(officialDir, name, "benchmark.json")))
    .sort((a, b) => iterationNumber(a) - iterationNumber(b))
    .flatMap((name) => {
      const benchmark = JSON.parse(fs.readFileSync(path.join(officialDir, name, "benchmark.json"), "utf-8"));
      const entry = benchmark.evals.find((candidate) => candidate.id === evalId);
      if (!entry || entry.fingerprint !== fingerprint) return [];
      const results = entry.results || {};
      if (!results.failed_assertions || results.assertions_total === 0) return [];
      return [results.failed_assertions.includes(assertion) ? "F" : "P"];
    });
}

module.exports = { priorVerdicts };
