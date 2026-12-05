export interface ModelBundle {
  modelName: string
  modelVersion: string
  classes: (number | string)[]
  numeric: { features: string[]; impute: number[]; mean: number[]; scale: number[] }
  categorical: { features: string[]; impute: string[]; categories: (number | string)[][] }
  boolean: { features: string[]; impute: (number | string | boolean)[] }
  transformedFeatureCount: number
  trees: {
    feature: number[]
    threshold: number[]
    left: number[]
    right: number[]
    positiveProbability: number[]
  }[]
}

export type ModelInput = Record<string, string | number | boolean | null | undefined>

export interface RiskSummary {
  cancellation_probability: number
  risk_score: number
  risk_band: 'Low' | 'Moderate' | 'Elevated' | 'High'
}

export function transformInput(model: ModelBundle, input: ModelInput): number[]
export function predictProbability(model: ModelBundle, input: ModelInput): number
export function summarizeRisk(probability: number): RiskSummary