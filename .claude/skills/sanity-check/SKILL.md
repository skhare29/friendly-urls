---
name: sanity-check
description: Build, test, start the app, and verify health API
---

Run a complete development sanity check: builds the project, runs all tests, starts the application, waits for it to be ready, and calls the health API to verify everything is working correctly.

```bash
bash .claude/scripts/dev-ready.sh
```