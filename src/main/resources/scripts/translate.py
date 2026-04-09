#!/usr/bin/env python3.11
"""Translation script using Helsinki-NLP opus-mt models."""

import sys
import json
import os

# Cache directory for downloaded models
CACHE_DIR = os.path.expanduser("~/.djl/cache/huggingface")

MODELS = {
    "en-fr": "Helsinki-NLP/opus-mt-en-fr",
    "fr-en": "Helsinki-NLP/opus-mt-fr-en",
}

# Cache loaded pipelines
_pipelines = {}


def get_pipeline(direction):
    """Load or retrieve cached translation pipeline."""
    if direction not in _pipelines:
        from transformers import pipeline as hf_pipeline
        model_name = MODELS[direction]
        local_dir = os.path.join(CACHE_DIR, model_name.replace("/", "_"))

        # Use local cache if available, otherwise download
        if os.path.exists(local_dir) and os.path.exists(os.path.join(local_dir, "config.json")):
            _pipelines[direction] = hf_pipeline("translation", model=local_dir, device=-1)
        else:
            _pipelines[direction] = hf_pipeline("translation", model=model_name, device=-1)

    return _pipelines[direction]


def translate(direction, text):
    """Translate text using the specified direction."""
    pipe = get_pipeline(direction)
    result = pipe(text, max_length=512)
    return result[0]["translation_text"]


def main():
    if len(sys.argv) < 3:
        print("Usage: translate.py <direction> <text>", file=sys.stderr)
        sys.exit(1)

    direction = sys.argv[1]
    text = sys.argv[2]

    if direction not in MODELS:
        print(f"Invalid direction: {direction}. Use 'en-fr' or 'fr-en'", file=sys.stderr)
        sys.exit(1)

    try:
        translated = translate(direction, text)
        # Output JSON for easy parsing
        output = {"translated": translated, "status": "success"}
        print(json.dumps(output, ensure_ascii=False))
    except Exception as e:
        output = {"translated": "", "status": "error", "error": str(e)}
        print(json.dumps(output), file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()