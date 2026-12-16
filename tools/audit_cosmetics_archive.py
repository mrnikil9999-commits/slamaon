"""Inventory an input archive without unpacking or loading executable content."""

from collections import Counter
import io
import json
from pathlib import Path, PurePosixPath
import re
import sys
import zipfile


COSMETICS = re.compile(r"wardrobe|cosmetic|wearable|outfit", re.IGNORECASE)
LICENSE = re.compile(r"(?:^|/)(license|licence|copying|notice|credits|readme)(?:[._/-]|$)", re.IGNORECASE)
TERMS = re.compile(r"SPDX-License-Identifier:\s*([^\r\n*]+)|MIT License|Apache License|Creative Commons|all rights reserved", re.IGNORECASE)
MAX_NESTED = 48 * 1024 * 1024
MAX_TEXT = 256 * 1024
MAX_TOTAL_NESTED = 256 * 1024 * 1024
SUPPORTED_NESTED = {".jar", ".zip", ".mcpack", ".mcaddon"}
NON_DATA = {".java", ".class", ".dll", ".so", ".dylib", ".ps1", ".bat", ".lua", ".onnx"}


def cell(value):
    return str(value).replace("|", "&#124;").replace("\n", " ").replace("\r", " ")


def collect(archive, parent, budget, entries, licenses, notes, registries):
    for member in archive.infolist():
        if member.is_dir():
            continue
        path = PurePosixPath(member.filename)
        name = f"{parent}!/{path}" if parent else path.as_posix()
        suffix = path.suffix.lower()
        relevant = bool(COSMETICS.search(member.filename))
        if LICENSE.search(member.filename):
            try:
                with archive.open(member) as text_file:
                    body = text_file.read(MAX_TEXT).decode("utf-8", "replace")
                indicated = sorted({match.group(1).strip() if match.group(1) else match.group()
                                    for match in TERMS.finditer(body)})
                licenses.append((name, indicated or ["no standard license marker found"]))
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                licenses.append((name, ["unreadable"]))
        if relevant and path.name.lower() == "registry.json" and member.file_size <= MAX_TEXT:
            try:
                with archive.open(member) as registry:
                    document = json.load(registry)
                registries.append((name, type(document).__name__, len(document) if isinstance(document, (list, dict)) else 0))
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                notes.append(f"Could not parse registry: {name}")
        entries.append((name, suffix or "(none)", member.file_size, relevant))
        if suffix in SUPPORTED_NESTED:
            if parent.count("!/") >= 2 or member.file_size > MAX_NESTED or member.file_size > budget[0]:
                notes.append(f"Nested archive outside audit bounds: {name} ({member.file_size:,} bytes)")
                continue
            budget[0] -= member.file_size
            try:
                with zipfile.ZipFile(io.BytesIO(archive.read(member))) as inner:
                    collect(inner, name, budget, entries, licenses, notes, registries)
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                notes.append(f"Unreadable nested archive: {name}")


def main(source, output):
    entries, licenses, notes, registries = [], [], [], []
    with zipfile.ZipFile(source) as archive:
        collect(archive, "", [MAX_TOTAL_NESTED], entries, licenses, notes, registries)
    relevant = [(name, suffix, size) for name, suffix, size, matched in entries if matched]
    counts = Counter(suffix for _, suffix, _ in relevant)
    print(f"::notice title=Cosmetic source inventory::{len(entries)} entries scanned; {len(relevant)} wardrobe-related paths; "
          + ", ".join(f"{suffix}: {count}" for suffix, count in sorted(counts.items())))
    print(f"::notice title=Archive licensing::{' | '.join(cell(name) + ': ' + ', '.join(terms) for name, terms in licenses)[:2600] or 'No license or credit file candidates located'}")
    for name, kind, size in registries[:3]:
        print(f"::notice title=Cosmetic registry::{cell(name)[:255]} ({kind}, {size} top-level entries)")
    lines = ["# Zenith source inventory", "",
             "Recorded from archive paths and metadata. No file was executed or imported.",
             "A wardrobe path is a candidate for review. Format compatibility, model links and redistribution rights still require inspection.",
             "", "## License and credit candidates", ""]
    lines += [f"- {cell(name)} — {cell(', '.join(terms))}" for name, terms in licenses] or ["No candidates found."]
    lines += ["", "## Registry candidates", ""]
    lines += [f"- {cell(name)} — {kind}, {size} top-level entries" for name, kind, size in registries] or ["No matching registry found."]
    lines += ["", "## Wardrobe-related entries", "", "| Original path | Format | Bytes | Disposition |",
              "| --- | --- | ---: | --- |"]
    for name, suffix, size in sorted(relevant):
        status = "Source or executable; inspected as metadata" if suffix in NON_DATA else "Pending review"
        lines.append(f"| {cell(name)} | {cell(suffix)} | {size} | {status} |")
    lines += ["", "## Nested archive limits", ""]
    lines += [f"- {cell(note)}" for note in notes] or ["All supported nested archives were enumerated within the audit bounds."]
    Path(output).write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main(*sys.argv[1:])
