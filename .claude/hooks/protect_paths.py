"""PreToolUse: refuse edits to the Gradle wrapper jar and generated build output."""
import json
import sys

data = json.load(sys.stdin)
path = (data.get("tool_input") or {}).get("file_path", "").replace("\\", "/")
blocked = (path.endswith("gradle-wrapper.jar") or "/build/" in path or "/.gradle/" in path
           or "/wiki/dist/" in path or "/node_modules/" in path)
if blocked:
    print(f"{path} is generated or pinned; don't edit it by hand.", file=sys.stderr)
    sys.exit(2)
