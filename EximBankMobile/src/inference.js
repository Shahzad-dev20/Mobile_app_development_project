function isMissing(value) {
  return value === null || value === undefined || value === "";
}

function booleanValue(value) {
  if (typeof value === "string") {
    return ["true", "yes", "1"].includes(value.trim().toLowerCase());
  }
  return Boolean(value);
}

export function transformInput(model, input) {
  const transformed = [];

  model.numeric.features.forEach((feature, index) => {
    const raw = input[feature];
    const numeric = isMissing(raw) ? model.numeric.impute[index] : Number(raw);
    const value = Number.isFinite(numeric) ? numeric : model.numeric.impute[index];
    transformed.push((value - model.numeric.mean[index]) / model.numeric.scale[index]);
  });

  model.categorical.features.forEach((feature, index) => {
    const raw = input[feature];
    const isNotANumber = typeof raw === "number" && Number.isNaN(raw);
    const value = String(raw === undefined || isNotANumber ? model.categorical.impute[index] : raw);
    const categories = model.categorical.categories[index];
    categories.forEach((category) => transformed.push(category === value ? 1 : 0));
  });

  model.boolean.features.forEach((feature, index) => {
    const raw = input[feature];
    const value = isMissing(raw) ? model.boolean.impute[index] : raw;
    transformed.push(booleanValue(value) ? 1 : 0);
  });

  if (transformed.length !== model.transformedFeatureCount) {
    throw new Error("The bundled model feature layout is invalid.");
  }
  return transformed;
}

export function predictProbability(model, input) {
  const features = transformInput(model, input);
  let totalProbability = 0;

  for (const tree of model.trees) {
    let node = 0;
    while (tree.feature[node] >= 0) {
      const featureIndex = tree.feature[node];
      node = features[featureIndex] <= tree.threshold[node]
        ? tree.left[node]
        : tree.right[node];
    }
    totalProbability += tree.positiveProbability[node];
  }

  return totalProbability / model.trees.length;
}

function roundHalfEven(value) {
  const lower = Math.floor(value);
  const fraction = value - lower;
  if (Math.abs(fraction - 0.5) < 1e-12) {
    return lower % 2 === 0 ? lower : lower + 1;
  }
  return Math.round(value);
}

export function summarizeRisk(probability) {
  const boundedProbability = Math.min(1, Math.max(0, probability));
  const riskScore = roundHalfEven(boundedProbability * 100);
  const riskBand = riskScore >= 75
    ? "High"
    : riskScore >= 55
      ? "Elevated"
      : riskScore >= 35
        ? "Moderate"
        : "Low";

  return {
    cancellation_probability: boundedProbability,
    risk_score: riskScore,
    risk_band: riskBand,
  };
}