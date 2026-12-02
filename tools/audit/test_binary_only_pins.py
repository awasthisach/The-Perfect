import tempfile
import unittest
from pathlib import Path

import verify_ort_outputs as v

HASH = "a" * 40
BLOCK_OK = (
    '- id: "Maven:com.example:lib:1.0"\n'
    "  curations:\n"
    '    comment: "binary_only_pom_url=https://dl.google.com/x.pom binary_only_pom_sha1=' + HASH + '"\n'
    '    concluded_license: "Apache-2.0"\n'
)


class BinaryOnlyPinTest(unittest.TestCase):
    def run_validator(self, text):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "ort-curations.yml"
            path.write_text(text, encoding="utf-8")
            return v.validate_source_artifact_pins({"analyzer": {"result": {"packages": []}}}, path)

    def test_binary_only_pin_is_accepted(self):
        self.assertEqual(self.run_validator(BLOCK_OK), [])

    def test_binary_only_pin_rejects_source_artifact(self):
        text = BLOCK_OK + '    source_artifact:\n      url: "https://example.com/x.jar"\n'
        problems = self.run_validator(text)
        self.assertTrue(any("must not declare source_artifact" in p for p in problems), problems)


if __name__ == "__main__":
    unittest.main()
