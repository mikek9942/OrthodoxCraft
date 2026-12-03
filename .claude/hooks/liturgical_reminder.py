"""PostToolUse: after an edit to liturgical content, remind Claude to cite a source from docs/REFERENCES.md."""
import json
import sys

data = json.load(sys.stdin)
path = (data.get("tool_input") or {}).get("file_path", "").replace("\\", "/")
watched = ("/com/orthodoxcraft/calendar/", "/resources/messages.yml", "/wiki/src/content/calendar.tsx")
if any(w in path for w in watched):
    print(json.dumps({"hookSpecificOutput": {"hookEventName": "PostToolUse", "additionalContext":
          "Liturgical content edited. Every fast, feast or term must be backed by a source in "
          "docs/REFERENCES.md (Tier 1 preferred). Cite it in code as `// src: <id>` and in the "
          "commit as `Source: <id>`. If no listed source covers it, add one before continuing."}}))
