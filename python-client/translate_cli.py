import argparse
import getpass
import os
import sys

import requests


def parse_args():
    parser = argparse.ArgumentParser(
        description="CLI client for the LLM-powered Darija translation REST service."
    )
    parser.add_argument(
        "--url",
        default=os.getenv("BACKEND_BASE_URL", "http://localhost:9080/api/translate"),
        help="Backend translation endpoint URL",
    )
    parser.add_argument(
        "--username",
        default=os.getenv("BACKEND_BASIC_AUTH_USERNAME"),
        help="Basic Auth username",
    )
    parser.add_argument(
        "--password",
        default=os.getenv("BACKEND_BASIC_AUTH_PASSWORD"),
        help="Basic Auth password",
    )
    parser.add_argument(
        "--source-language",
        default="auto",
        help="Source language code or auto",
    )
    parser.add_argument(
        "--text",
        help="Text to translate. If omitted, the CLI will prompt for it.",
    )
    return parser.parse_args()


def main():
    args = parse_args()
    text = args.text or input("Enter text to translate: ").strip()
    if not text:
        print("Text must not be empty.", file=sys.stderr)
        sys.exit(1)

    username = args.username or input("Basic Auth username: ").strip()
    if not username:
        print("Username is required.", file=sys.stderr)
        sys.exit(1)

    password = args.password or getpass.getpass("Basic Auth password: ")
    if not password:
        print("Password is required.", file=sys.stderr)
        sys.exit(1)

    response = requests.post(
        args.url,
        auth=(username, password),
        headers={"Content-Type": "application/json"},
        json={
            "text": text,
            "sourceLanguage": args.source_language,
            "targetLanguage": "darija",
        },
        timeout=30,
    )

    try:
        payload = response.json()
    except ValueError:
        print(f"Unexpected response from backend: {response.text}", file=sys.stderr)
        sys.exit(1)

    if response.ok and payload.get("success"):
        print("Darija translation:")
        print(payload["translatedText"])
        return

    print(payload.get("details") or payload.get("error") or "Translation failed.", file=sys.stderr)
    sys.exit(1)


if __name__ == "__main__":
    main()

