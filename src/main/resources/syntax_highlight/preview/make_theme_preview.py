#!/usr/bin/env python3
"""
Builds theme_preview.html: a single, self-contained page for editing the
highlight.js themes used by the AI Chat and Preview windows.

It inlines highlight.js, the Codegen and CPUSim64 language definitions,
both GitHub themes and the sample programs in samples/, so the page opens
straight from disk (file://) with no server and no network access.

The C++, Java, JavaScript, Perl, Python, Rust and Swift samples are the code
Codegen generates from GuideClasses.src (src/test/resources), e.g.
    ./codegen.sh GuideClasses py   ->   test/GuideClasses.py

Run it again after changing codegen.js, cpusim64.js, the theme files or a sample:

    python3 make_theme_preview.py

Paths can be overridden with environment variables:
    HLJS_RESOURCES   folder with highlight.min.js and hljs-glowingcat*.min.css
    CPUSIM64_JS      path to the CPUSim64 language definition
"""
import json
import os
import re
from pathlib import Path

HERE = Path(__file__).resolve().parent
RESOURCES = Path(os.environ.get(
    "HLJS_RESOURCES",
    HERE.parent ))
CPUSIM64_JS = Path(os.environ.get(
    "CPUSIM64_JS",
    HERE.parent / "hljs-cpusim64.js"))
CODEGEN_JS = Path(os.environ.get(
    "CODEGEN_JS",
    HERE.parent / "hljs-codegen.js"))

# Languages shown on the page: (id, label, highlight.js language, sample file in samples/)
LANGUAGES = [
    ("codegen", "Codegen", "codegen", "codegen.src"),
    ("cpusim64", "CPUSim64", "cpusim64", "cpusim64.asm"),
    ("cpp", "C++", "cpp", "GuideClasses.cpp"),
    ("java", "Java", "java", "GuideClasses.java"),
    ("javascript", "JavaScript", "javascript", "GuideClasses.js"),
    ("perl", "Perl", "perl", "GuideClasses.pl"),
    ("python", "Python", "python", "GuideClasses.py"),
    ("rust", "Rust", "rust", "GuideClasses.rs"),
    ("swift", "Swift", "swift", "GuideClasses.swift"),
]


def pretty_css(text):
    """Puts one declaration per line so a minified theme is easy to edit."""
    text = re.sub(r"\s*\{\s*", " {\n    ", text)
    text = re.sub(r";\s*(?=[^\s}])", ";\n    ", text)
    text = re.sub(r"\s*\}\s*", "\n}\n", text)
    text = re.sub(r"\*/\s*", "*/\n", text)
    text = re.sub(r",(?=\S)", ", ", text)
    return text.strip() + "\n"


def script_safe(js):
    """Stops an inlined script from ending the <script> element early."""
    return js.replace("</script", "<\\/script")


def main():
    template = (HERE / "theme_preview_template.html").read_text(encoding="utf-8")
    replacements = {
        "/*__HIGHLIGHT_JS__*/": script_safe((RESOURCES / "highlight.min.js").read_text(encoding="utf-8")),
        "/*__CODEGEN_JS__*/": script_safe(CODEGEN_JS.read_text(encoding="utf-8")),
        "/*__CPUSIM64_JS__*/": script_safe(CPUSIM64_JS.read_text(encoding="utf-8")),
        "/*__LIGHT_CSS__*/": script_safe(json.dumps(pretty_css((RESOURCES / "hljs-glowingcat.css").read_text(encoding="utf-8")))),
        "/*__DARK_CSS__*/": script_safe(json.dumps(pretty_css((RESOURCES / "hljs-glowingcat-dark.css").read_text(encoding="utf-8")))),
        "/*__LANGS__*/": script_safe(json.dumps([
            {"id": i, "label": label, "lang": lang,
             "sample": (HERE / "samples" / f).read_text(encoding="utf-8").expandtabs(4)}
            for i, label, lang, f in LANGUAGES])),
    }
    for marker, value in replacements.items():
        if marker not in template:
            raise SystemExit("Template is missing " + marker)
        template = template.replace(marker, value)
    out = HERE / "theme_preview.html"
    out.write_text(template, encoding="utf-8")
    print("Wrote", out, "(%d KB)" % (out.stat().st_size // 1024))


if __name__ == "__main__":
    main()
