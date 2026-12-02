"""PostToolUse: format a .java file Claude just edited with Spotless (palantir-java-format)."""
import json
import os
import subprocess
import sys

data = json.load(sys.stdin)
path = (data.get("tool_input") or {}).get("file_path", "")
root = os.environ.get("CLAUDE_PROJECT_DIR") or os.getcwd()
if not path.endswith(".java") or not os.path.abspath(path).startswith(os.path.abspath(root)):
    sys.exit(0)

gradlew = os.path.join(root, "gradlew.bat" if os.name == "nt" else "gradlew")
r = subprocess.run(
    [gradlew, "spotlessApply", "-q", f"-PspotlessIdeHook={os.path.abspath(path)}"],
    cwd=root, capture_output=True, text=True,
)
if r.returncode != 0:
    # Usually a syntax error; tell Claude without blocking.
    print(json.dumps({"hookSpecificOutput": {"hookEventName": "PostToolUse",
          "additionalContext": "spotlessApply failed: " + (r.stderr or r.stdout)[-800:]}}))
