"""Stop: if plugin source changed but the wiki didn't, send Claude back once to update it."""
import json
import os
import subprocess
import sys

data = json.load(sys.stdin)
if data.get("stop_hook_active"):
    sys.exit(0)  # already reminded this turn; don't loop

root = os.environ.get("CLAUDE_PROJECT_DIR") or os.getcwd()
out = subprocess.run(["git", "status", "--porcelain", "-uall", "--", "src/main", "wiki/src"],
                     cwd=root, capture_output=True, text=True).stdout
paths = [line[3:] for line in out.splitlines()]
src = any(p.startswith("src/main") for p in paths)
docs = any(p.startswith("wiki/src") for p in paths)
if src and not docs:
    print("Plugin source changed but wiki/src didn't. Per CLAUDE.md: update the affected pages in "
          "wiki/src/content and add a changelog entry, or say why no wiki change is needed.", file=sys.stderr)
    sys.exit(2)
