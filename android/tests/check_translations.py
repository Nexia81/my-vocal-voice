"""Check language coverage and formatting placeholders before packaging."""
from pathlib import Path
import json
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
catalog = json.loads((root / "translations.json").read_text(encoding="utf-8"))
for source, texts in catalog.items():
    assert set(texts) == {"it", "en", "fr", "es"}, source
    assert all(value.strip() for value in texts.values()), source
for filename in ("ui.xml", "strings.xml", "speech.xml"):
    base = ET.parse(root / "res/values" / filename).getroot()
    expected = {item.attrib["name"] for item in base}
    placeholders = {item.attrib["name"]: set(re.findall(r"%[0-9]+\$[a-z]", "".join(item.itertext()))) for item in base}
    for language in ("it", "fr", "es"):
        translated = ET.parse(root / f"res/values-{language}" / filename).getroot()
        assert {item.attrib["name"] for item in translated} == expected, (filename, language)
        for item in translated:
            assert set(re.findall(r"%[0-9]+\$[a-z]", "".join(item.itertext()))) == placeholders[item.attrib["name"]], (language, item.attrib["name"])
print(f"PASS: {len(catalog)} UI entries, speech notices and permission text covered in all four languages")
