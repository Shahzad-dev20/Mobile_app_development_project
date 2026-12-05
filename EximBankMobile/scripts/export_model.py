import json
import pickle
from pathlib import Path
from typing import Any


APP_ROOT = Path(__file__).resolve().parents[1]
MODEL_PATH = APP_ROOT / "models" / "cancellation_model_pipeline.pkl"
OUTPUT_PATH = APP_ROOT / "public" / "model.json"


def as_json_values(values: Any) -> list[Any]:
    return [value.item() if hasattr(value, "item") else value for value in values]


def export_model() -> None:
    with MODEL_PATH.open("rb") as model_file:
        pipeline = pickle.load(model_file)

    preprocessor = pipeline.named_steps["preprocessor"]
    forest = pipeline.named_steps["model"]
    numeric = preprocessor.named_transformers_["num"].named_steps
    categorical = preprocessor.named_transformers_["cat"].named_steps
    boolean = preprocessor.named_transformers_["bool"].named_steps
    encoder = categorical["onehot"]

    trees = []
    for estimator in forest.estimators_:
        tree = estimator.tree_
        probabilities = []
        for values in tree.value[:, 0, :]:
            total = float(values.sum())
            probabilities.append(float(values[1] / total) if total else 0.0)
        trees.append(
            {
                "feature": as_json_values(tree.feature),
                "threshold": as_json_values(tree.threshold),
                "left": as_json_values(tree.children_left),
                "right": as_json_values(tree.children_right),
                "positiveProbability": probabilities,
            }
        )

    payload = {
        "modelName": "random_forest",
        "modelVersion": "checked-in-artifact",
        "classes": as_json_values(forest.classes_),
        "numeric": {
            "features": as_json_values(numeric["imputer"].feature_names_in_),
            "impute": as_json_values(numeric["imputer"].statistics_),
            "mean": as_json_values(numeric["scaler"].mean_),
            "scale": as_json_values(numeric["scaler"].scale_),
        },
        "categorical": {
            "features": as_json_values(categorical["imputer"].feature_names_in_),
            "impute": as_json_values(categorical["imputer"].statistics_),
            "categories": [as_json_values(values) for values in encoder.categories_],
        },
        "boolean": {
            "features": as_json_values(boolean["imputer"].feature_names_in_),
            "impute": as_json_values(boolean["imputer"].statistics_),
        },
        "transformedFeatureCount": len(preprocessor.get_feature_names_out()),
        "trees": trees,
    }

    OUTPUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_PATH.write_text(json.dumps(payload, separators=(",", ":")), encoding="utf-8")
    print(f"Exported {len(trees)} trees to {OUTPUT_PATH}")
    print(f"Transformed features: {payload['transformedFeatureCount']}")
    print(f"Model asset size: {OUTPUT_PATH.stat().st_size:,} bytes")


if __name__ == "__main__":
    export_model()