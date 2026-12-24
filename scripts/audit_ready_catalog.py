"""Offline audit of packaged community listings and separately evidenced permissions.

A URL that passes syntax checks is NOT proven reachable, playable or licensed.
No stream is contacted. Reports contain no stream URLs or access tokens.
"""
import argparse
import datetime as dt
import hashlib
import json
import re
from collections import Counter
from pathlib import Path
from urllib.parse import parse_qsl, urlsplit

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "app/src/main/assets/turkiye.json"
RIGHTS = ROOT / "docs/ready_broadcast_rights.json"
SENSITIVE = {"token", "access_token", "auth", "password", "signature", "sig", "expires", "key", "session", "sid", "listenerid"}
HOST = re.compile(r"[a-z0-9.-]+\.[a-z]{2,63}\Z")
BLOCKED_SUFFIXES = (".local", ".internal", ".localhost", ".lan", ".test", ".invalid", ".home", ".onion")


def digest(url):
    return hashlib.sha256(url.encode("utf-8")).hexdigest()


def inspect_url(raw):
    if not isinstance(raw, str):
        return "invalid"
    url = raw.strip()
    if not 1 <= len(url) <= 2048 or any(c.isspace() or ord(c) < 32 or ord(c) == 127 for c in url):
        return "invalid"
    try:
        parsed = urlsplit(url)
        host = (parsed.hostname or "").lower().rstrip(".")
        port = parsed.port
        if port is not None and not 1 <= port <= 65535:
            return "invalid"
        if parsed.scheme not in ("http", "https") or parsed.username is not None or parsed.password is not None or parsed.fragment:
            return "invalid"
        if not HOST.fullmatch(host) or host.endswith(BLOCKED_SUFFIXES) or host in ("localhost", "localtest.me") or host.endswith(".localtest.me"):
            return "nonpublic_host"
        if any(k.strip().lower() in SENSITIVE for k, _ in parse_qsl(parsed.query, keep_blank_values=True)):
            return "session_or_secret"
        return "eligible_syntax"
    except (ValueError, UnicodeError):
        return "invalid"


def approval_reason(grant, channel_id, url_hash, today):
    if not grant:
        return "unreviewed"
    if grant.get("status") != "approved":
        return "withdrawn_or_unapproved"
    if grant.get("channel_id") != channel_id or grant.get("stream_sha256") != url_hash:
        return "mismatched_scope"
    if not isinstance(grant.get("publisher"), str) or not grant["publisher"].strip():
        return "missing_evidence"
    if "embedded_playback" not in grant.get("scopes", []) or "TR" not in grant.get("territories", []):
        return "mismatched_scope"
    evidence = grant.get("evidence_url", "")
    if inspect_url(evidence) != "eligible_syntax" or not evidence.startswith("https://"):
        return "missing_evidence"
    try:
        reviewed = dt.date.fromisoformat(grant["reviewed_on"])
        expires = dt.date.fromisoformat(grant["expires_on"]) if grant.get("expires_on") else None
        if reviewed > today or (expires and (expires < reviewed or expires < today)):
            return "expired_or_future"
    except (ValueError, KeyError, TypeError):
        return "missing_evidence"
    return "documented_approval"


def audit(catalog, rights, today):
    if rights.get("schema_version") != 1 or not isinstance(rights.get("grants"), list):
        raise ValueError("İzin kayıt şeması geçersiz")
    grants = {}
    for grant in rights["grants"]:
        key = (grant.get("channel_id"), grant.get("stream_sha256"))
        if key in grants:
            raise ValueError("Tekrarlanan izin kaydı")
        if not isinstance(key[0], str) or not isinstance(key[1], str) or not re.fullmatch(r"[0-9a-f]{64}", key[1]):
            raise ValueError("İzin kaydı kimliği geçersiz")
        grants[key] = grant
    report = {"date": today.isoformat(), "network_tested": False, "license_note": "Belge kaydı hukuki incelemenin yerine geçmez.", "sections": {}}
    seen_grants = set()
    for kind in ("tv", "radio"):
        rows = catalog[kind]
        if not isinstance(rows, list):
            raise ValueError(f"{kind} listesi geçersiz")
        counts = Counter()
        details = []
        seen_ids = set()
        for row in rows:
            channel_id = row.get("id")
            name = row.get("name")
            urls = row.get("urls")
            if not isinstance(channel_id, str) or not channel_id.strip() or channel_id in seen_ids or not isinstance(name, str) or not name.strip() or not isinstance(urls, list):
                raise ValueError(f"{kind} kaydı geçersiz veya tekrarlanmış")
            seen_ids.add(channel_id)
            counts["channels"] += 1
            reasons = Counter()
            legal = Counter()
            for url in dict.fromkeys(urls):
                reason = inspect_url(url)
                reasons[reason] += 1
                if reason == "eligible_syntax":
                    key = (channel_id, digest(url.strip()))
                    if key in grants:
                        seen_grants.add(key)
                    legal[approval_reason(grants.get(key), *key, today)] += 1
            counts["syntax_eligible_channels"] += int(reasons["eligible_syntax"] > 0)
            counts["documented_approval_channels"] += int(legal["documented_approval"] > 0)
            counts["rejected_links"] += sum(v for k, v in reasons.items() if k != "eligible_syntax")
            counts["eligible_links"] += reasons["eligible_syntax"]
            details.append({"id": channel_id, "name": name, "transport": dict(reasons), "rights": dict(legal)})
        report["sections"][kind] = {"counts": dict(counts), "channels": details}
    report["unmatched_grants"] = len(set(grants) - seen_grants)
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--catalog", type=Path, default=CATALOG)
    parser.add_argument("--rights", type=Path, default=RIGHTS)
    parser.add_argument("--report", type=Path, required=True)
    args = parser.parse_args()
    report = audit(json.loads(args.catalog.read_text(encoding="utf-8")),
                   json.loads(args.rights.read_text(encoding="utf-8")), dt.date.today())
    args.report.parent.mkdir(parents=True, exist_ok=True)
    args.report.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for kind, section in report["sections"].items():
        print(kind, json.dumps(section["counts"], ensure_ascii=False))
    print("Ağ/oynatma testi yapılmadı; izin belgeleri ayrı değerlendirilmelidir.")


if __name__ == "__main__":
    main()
