import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { predictProbability } from "../src/inference.js";

const model = JSON.parse(await readFile(new URL("../public/model.json", import.meta.url), "utf8"));
const base = {
  "Approved/Declined Amount": 12500000,
  "Tenor Days": 365,
  "Small Business Authorized Amount": 12500000,
  "Woman Owned Authorized Amount": 0,
  "Minority Owned Authorized Amount": 0,
  "Loan Interest Rate Numeric": 6.5,
  "Decision Year": 2024,
  "Decision Month": 6,
  "Decision Quarter": 2,
  Program: "Working Capital",
  Term: "Short Term",
  "Policy Type": "EXP",
  "Decision Authority": "Board",
  "Country Grouped": "Other",
  "Loan Interest Rate Label": "Fixed Rate",
  "Brokered (bool)": 0,
  "Working Capital Delegated Authority (bool)": 1,
  "Is Small Business": 1,
  "Is Woman Owned": 0,
  "Is Minority Owned": 0,
  "Is Multi Country": 0,
};
const cases = [
  ["typical row", base, 0.4027599393724216],
  ["alternate categories", {
    ...base,
    "Approved/Declined Amount": 500000,
    "Tenor Days": 90,
    Program: "Insurance",
    Term: "Long Term",
    "Policy Type": "ASB",
    "Decision Authority": "Individual Delegated Authority",
    "Loan Interest Rate Label": "Undisbursed",
    "Brokered (bool)": 1,
    "Is Small Business": 0,
    "Is Woman Owned": 1,
    "Is Multi Country": 1,
  }, 0.1394150899359925],
  ["imputed and unknown values", {
    ...base,
    "Approved/Declined Amount": null,
    "Loan Interest Rate Numeric": null,
    Program: "unknown-category",
    Term: null,
    "Policy Type": "unknown-category",
    "Decision Authority": "unknown-category",
    "Country Grouped": "unknown-category",
    "Loan Interest Rate Label": null,
  }, 0.47771252054598534],
];

for (const [label, input, expected] of cases) {
  const actual = predictProbability(model, input);
  assert.ok(Math.abs(actual - expected) < 1e-12, `${label}: expected ${expected}, got ${actual}`);
  console.log(`${label}: ${actual.toFixed(12)} matches scikit-learn`);
}