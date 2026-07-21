#!/usr/bin/env python3
"""Stopwatch web demo: static files + gen-hub APK proxy (avoids browser CORS)."""

from __future__ import annotations

import json
import os
import socket
import urllib.error
import urllib.parse
import urllib.request
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

ROOT = Path(__file__).resolve().parent
GEN_HUB_BASE = os.environ.get(
    "GEN_HUB_BASE_URL",
    "https://gen-hub-641208627683.asia-southeast1.run.app",
).rstrip("/")
PORT = int(os.environ.get("PORT", "8080"))

# Metadata server for GCP identity token (only works when running on Cloud Run)
METADATA_URL = (
    "http://metadata.google.internal/computeMetadata/v1/instance/"
    "service-accounts/default/identity?audience=https://gen-hub-6b76gkialq-as.a.run.app"
)


def _get_identity_token() -> str | None:
    """Fetch GCP identity token for gen-hub audience. Returns None if not on GCP."""
    try:
        req = urllib.request.Request(METADATA_URL, headers={"Metadata-Flavor": "Google"})
        with urllib.request.urlopen(req, timeout=5) as resp:
            return resp.read().decode("utf-8").strip()
    except (urllib.error.URLError, socket.timeout, OSError):
        return None


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT), **kwargs)

    def log_message(self, fmt: str, *args) -> None:
        if self.path.startswith("/api/"):
            super().log_message(fmt, *args)

    def do_GET(self) -> None:
        if self.path.startswith("/api/apk/latest"):
            self._apk_latest()
            return
        if self.path in ("/", ""):
            self.path = "/index.html"
        super().do_GET()

    def end_headers(self) -> None:
        self.send_header("Cache-Control", "no-store, no-cache, must-revalidate")
        super().end_headers()

    def _apk_latest(self) -> None:
        query = urllib.parse.urlsplit(self.path).query
        params = urllib.parse.parse_qs(query)
        channel = (params.get("channel") or ["release"])[0]
        url = f"{GEN_HUB_BASE}/api/v1/apk/latest?{urllib.parse.urlencode({'channel': channel})}"

        # Fetch identity token for authenticated calls to gen-hub
        token = _get_identity_token()
        headers = {"User-Agent": "stopwatch-web-demo/1.0"}
        if token:
            headers["Authorization"] = f"Bearer {token}"

        try:
            req = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(req, timeout=20) as resp:
                body = resp.read()
                code = resp.status
        except urllib.error.HTTPError as exc:
            body = exc.read()
            code = exc.code
        except OSError as exc:
            self.send_response(502)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.end_headers()
            self.wfile.write(
                json.dumps({"error": str(exc)}, ensure_ascii=False).encode("utf-8"),
            )
            return

        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)


def main() -> None:
    server = ThreadingHTTPServer(("0.0.0.0", PORT), Handler)
    print(f"Stopwatch web demo on http://0.0.0.0:{PORT}", flush=True)
    server.serve_forever()


if __name__ == "__main__":
    main()
