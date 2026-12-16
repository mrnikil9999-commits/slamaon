"""Inventory an input archive without unpacking or loading executable content."""

from collections import Counter
import io
import json
from pathlib import Path, PurePosixPath
import re
import sys
import zipfile
from urllib.parse import urlsplit


COSMETICS = re.compile(r"wardrobe|cosmetic|wearable|outfit", re.IGNORECASE)
LICENSE = re.compile(r"(?:^|/)(license|licence|copying|notice|credits|readme)(?:[._/-]|$)", re.IGNORECASE)
TERMS = re.compile(r"SPDX-License-Identifier:\s*([^\r\n*]+)|MIT License|Apache License|Creative Commons|all rights reserved", re.IGNORECASE)
MAX_NESTED = 48 * 1024 * 1024
MAX_TEXT = 256 * 1024
MAX_TOTAL_NESTED = 256 * 1024 * 1024
SUPPORTED_NESTED = {".jar", ".zip", ".mcpack", ".mcaddon"}
ASSET = re.compile(r"[\w@.+/-]+\.(?:png|svg|jpe?g|gif|gltf|glb|obj|fbx|zm3d|json|mcmeta|ogg)\b", re.IGNORECASE)
HTTP = re.compile(r'https?://[^\s<>"\x27)]+', re.IGNORECASE)
NON_DATA = {".java", ".class", ".dll", ".so", ".dylib", ".ps1", ".bat", ".lua", ".onnx"}


def cell(value):
    return str(value).replace("|", "&#124;").replace("\n", " ").replace("\r", " ")


def reference_hosts(text):
    hosts = set()
    for match in HTTP.finditer(text):
        try:
            hostname = urlsplit(match.group()).hostname
        except ValueError:
            continue
        if hostname and re.fullmatch(r"[a-z0-9.-]+", hostname, re.IGNORECASE):
            hosts.add(hostname)
    return hosts


def summarize_registry(document):
    if not isinstance(document, dict):
        return type(document).__name__
    return ", ".join(
        f"{key}={type(value).__name__}" + (f"[{len(value)}]" if isinstance(value, (dict, list)) else "")
        for key, value in document.items()
        if re.fullmatch(r"[A-Za-z0-9_-]{1,60}", key)
    )


def registry_items(document):
    if not isinstance(document, dict) or not isinstance(document.get("items"), list):
        return []
    return [entry for entry in document["items"] if isinstance(entry, dict)]


def asset_fields(entries):
    counts = Counter()

    def scan(value):
        if isinstance(value, dict):
            for key, child in value.items():
                if re.fullmatch(r"[A-Za-z0-9_-]{1,60}", key):
                    counts[f"{key}:{type(child).__name__}"] += 1
                scan(child)
        elif isinstance(value, list):
            for child in value:
                scan(child)

    scan(entries)
    return counts


def safe_key(value):
    text = str(value)
    return text if re.fullmatch(r"[A-Za-z0-9_./:+ -]{1,120}", text) else ""


def row_value(entry, fields):
    for name in fields:
        if name in entry and (value := safe_key(entry[name])):
            return value
    return ""


def runtime_markers(body):
    safe_paths = {
        match.group(1)
        for match in re.finditer(r'"([A-Za-z0-9_./:+ -]{3,110})"', body)
        if re.search(r"asset|cosmetic|wardrobe|model|texture|animat|\.zip|\.png|\.json|\.geo", match.group(1), re.I)
    }
    methods = re.compile(r"(getResourceAsStream|newInputStream|createDirectories|isRegularFile|readAllBytes|getResource|download|resolve|exists)\s*\(")
    return sorted(safe_paths), sorted(set(methods.findall(body)))


def collect(archive, parent, budget, entries, licenses, notes, registries, sources):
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
                content = json.dumps(document, ensure_ascii=False)
                registries.append((name, summarize_registry(document), sorted(reference_hosts(content)), registry_items(document)))
                sources[name] = (set(ASSET.findall(content)), reference_hosts(content), bool(TERMS.search(content)), ([], []))
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                notes.append(f"Could not parse registry: {name}")
        if relevant and suffix == ".java" and member.file_size <= MAX_TEXT:
            try:
                with archive.open(member) as text_file:
                    body = text_file.read(MAX_TEXT).decode("utf-8", "replace")
                sources[name] = (set(ASSET.findall(body)), reference_hosts(body), bool(TERMS.search(body)), runtime_markers(body))
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                notes.append(f"Could not inspect reference literals: {name}")
        entries.append((name, suffix or "(none)", member.file_size, relevant))
        if suffix in SUPPORTED_NESTED:
            if parent.count("!/") >= 2 or member.file_size > MAX_NESTED or member.file_size > budget[0]:
                notes.append(f"Nested archive outside audit bounds: {name} ({member.file_size:,} bytes)")
                continue
            budget[0] -= member.file_size
            try:
                with zipfile.ZipFile(io.BytesIO(archive.read(member))) as inner:
                    collect(inner, name, budget, entries, licenses, notes, registries, sources)
            except (RuntimeError, ValueError, zipfile.BadZipFile):
                notes.append(f"Unreadable nested archive: {name}")


def main(source, output):
    entries, licenses, notes, registries, sources = [], [], [], [], {}
    with zipfile.ZipFile(source) as archive:
        collect(archive, "", [MAX_TOTAL_NESTED], entries, licenses, notes, registries, sources)
    with zipfile.ZipFile(source) as archive:
        for entry in archive.infolist():
            if entry.filename.endswith(("BuiltinCosmeticsPath.java", "CosmeticFileLoader.java")):
                body = archive.read(entry).decode("utf-8", "replace")
                for i in range(0, min(len(body), 16000), 2400):
                    chunk = body[i:i+2400].replace("%", "%25").replace("\n", "%0A").replace("\r", "%0D")
                    print(f"::notice title=Loader source {PurePosixPath(entry.filename).name} {i}::{chunk}")
        for name, _, _, items in registries:
            model_ids = {item["model"] for item in items if isinstance(item.get("model"), str)}
            all_names = [member.filename.replace("\\", "/") for member in archive.infolist() if not member.is_dir()]
            found = []
            missing = []
            for model in sorted(model_ids):
                normalized = model.replace(":", "/").lstrip("/")
                candidates = [file for file in all_names if file.endswith("/" + normalized)
                    or file.endswith("/" + normalized + ".json") or file.endswith("/" + normalized + ".zm3d")]
                (found if candidates else missing).append(model)
            print(f"::notice title=Registry model availability::{len(items)} records, {len(model_ids)} unique model references, {len(found)} matching archive paths, {len(missing)} unmatched. Sample references: {', '.join(missing[:8])[:1000]}")
            notes.append(f"Registry contains {len(model_ids)} unique model references. Direct suffix lookup matched {len(found)} archive paths. Unmatched {len(missing)}.")
    relevant = [(name, suffix, size) for name, suffix, size, matched in entries if matched]
    counts = Counter(suffix for _, suffix, _ in relevant)
    print(f"::notice title=Cosmetic source inventory::{len(entries)} entries scanned; {len(relevant)} wardrobe-related paths; "
          + ", ".join(f"{suffix}: {count}" for suffix, count in sorted(counts.items())))
    print(f"::notice title=Archive licensing::{' | '.join(cell(name) + ': ' + ', '.join(terms) for name, terms in licenses)[:2600] or 'No license or credit file candidates located'}")
    for name, shape, hosts, items in registries[:3]:
        print(f"::notice title=Cosmetic registry::{cell(name)[:255]} ({shape[:600]}); hosts: {', '.join(hosts)[:600] or 'none'}")
        fields = ", ".join(f"{key}={count}" for key, count in sorted(asset_fields(items).items()))
        print(f"::notice title=Registry fields::{len(items)} object records. {fields[:2400]}")
        categories = Counter(row_value(item, ("category", "type", "slot")) or "(unspecified)" for item in items)
        print("::notice title=Registry categories::" + ", ".join(f"{key}={count}" for key, count in sorted(categories.items()))[:1500])
    known_files = {PurePosixPath(name).name for name, _, _, _ in entries}
    all_assets = set().union(*(assets for assets, _, _, _ in sources.values()))
    hosts = sorted(set().union(*(hosts for _, hosts, _, _ in sources.values())))
    missing = {ref for ref in all_assets if PurePosixPath(ref).name not in known_files}
    license_sources = [PurePosixPath(file).name for file, (_, _, licensed, _) in sources.items() if licensed]
    print(f"::notice title=Wardrobe references::{len(all_assets)} literal file references; {len(missing)} basenames absent. Hosts: {', '.join(hosts)[:700] or 'none'}. License markers in wardrobe code: {', '.join(license_sources)[:500] or 'none'}")
    print("::notice title=Wardrobe filenames::" + ", ".join(PurePosixPath(name).name for name, _, _ in relevant)[:2400])
    for name, (_, _, _, (paths, calls)) in sources.items():
        leaf = PurePosixPath(name).name
        if leaf in ("BuiltinCosmeticsPath.java", "CosmeticFileLoader.java", "Wardrobe.java"):
            details = f"{leaf}: constants {', '.join(paths)}; calls {', '.join(calls)}"
            print(f"::notice title=Wardrobe loader evidence::{details[:2300]}")
    lines = ["# Zenith source inventory", "",
             "Recorded from archive paths and metadata. No file was executed or imported.",
             "A wardrobe path is a candidate for review. Format compatibility, model links and redistribution rights still require inspection.",
             "", "## License and credit candidates", ""]
    lines += [f"- {cell(name)} — {cell(', '.join(terms))}" for name, terms in licenses] or ["No candidates found."]
    lines += ["", "## Registry candidates", ""]
    lines += [f"- {cell(name)} — {cell(shape)}. Hosts: {cell(', '.join(hosts)) or 'none'}" for name, shape, hosts, _ in registries] or ["No matching registry found."]
    lines += ["", "## Literal asset references", "",
              "A missing basename can mean a remote asset, a generated file or a literal example. It does not prove a missing runtime dependency.", "",
              "| Reference | Archive basename |", "| --- | --- |"]
    for ref in sorted(all_assets):
        lines.append(f"| {cell(ref)} | {'Absent' if ref in missing else 'Present'} |")
    lines += ["", "## Wardrobe-related entries", "", "| Original path | Format | Bytes | Disposition |",
              "| --- | --- | ---: | --- |"]
    for name, suffix, size in sorted(relevant):
        status = "Source or executable; inspected as metadata" if suffix in NON_DATA else "Pending review"
        lines.append(f"| {cell(name)} | {cell(suffix)} | {size} | {status} |")
    for name, _, _, items in registries:
        lines += ["", f"## Registry entries · {cell(name)}", "",
                  "| ID | Category | Model reference | Texture reference |", "| --- | --- | --- | --- |"]
        for item in items:
            values = [row_value(item, fields) for fields in (("id", "key", "name"), ("category", "type", "slot"),
                      ("model", "modelPath", "geometry", "file"), ("texture", "texturePath", "sprite"))]
            lines.append("| " + " | ".join(cell(value) for value in values) + " |")
    lines += ["", "## Nested archive limits", ""]
    lines += [f"- {cell(note)}" for note in notes] or ["All supported nested archives were enumerated within the audit bounds."]
    Path(output).write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main(*sys.argv[1:])
