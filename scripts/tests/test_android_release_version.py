import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
GRADLE = ROOT / "app/build.gradle.kts"
RELEASE = ROOT / ".github/workflows/release.yml"
PLAY_INTERNAL = ROOT / ".github/workflows/play-internal.yml"


class ForkAndroidReleaseTest(unittest.TestCase):
    def test_version_name_uses_fork_md3_scheme(self):
        text = GRADLE.read_text(encoding="utf-8")
        match = re.search(
            r'(?m)^        versionName = "(\d+\.\d+\.\d+)-md3\.(\d+)"$', text
        )
        self.assertIsNotNone(match, "versionName must be <upstream>-md3.<n>")
        self.assertRegex(text, r"(?m)^        val vCode = \d+$")

    def test_release_builds_and_drafts_fork_tag(self):
        workflow = RELEASE.read_text(encoding="utf-8")
        self.assertIn("workflow_dispatch:", workflow)
        self.assertIn("bash build-apk.sh", workflow)
        self.assertIn("tag: v${{ needs.apk.outputs.version_name }}", workflow)
        self.assertIn("bodyFile: release-notes.md", workflow)
        self.assertIn("draft: true", workflow)
        # The changelog finds the previous fork release, never upstream's
        # numeric-only tags.
        self.assertIn("git tag --list 'v*-md3.*'", workflow)
        # Rust core is required since v4.0.17.
        self.assertIn("rustup toolchain install --no-self-update", workflow)

    def test_play_jobs_are_opt_in(self):
        release = RELEASE.read_text(encoding="utf-8")
        self.assertIn("vars.ENABLE_PLAY_PUBLISH == 'true'", release)
        play = PLAY_INTERNAL.read_text(encoding="utf-8")
        self.assertIn("vars.ENABLE_PLAY_PUBLISH == 'true'", play)


if __name__ == "__main__":
    unittest.main()
