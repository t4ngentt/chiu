# CI workflow (inactive template)

`android.yml` is the Android CI workflow. It is **not** in `.github/workflows/` yet
because the GitHub credential used by this development environment has no `workflow`
scope, and GitHub rejects workflow-file pushes from such tokens.

## Enable it once

1. Authorize the `workflow` scope:

   ```bash
   env -u GITHUB_TOKEN gh auth refresh -h github.com -s workflow
   ```

2. Move the workflow into place and push:

   ```bash
   mkdir -p .github/workflows
   cp docs/ci/android.yml .github/workflows/android.yml
   git add .github/workflows/android.yml
   git commit -m "ci: enable Android build/test/lint workflow"
   git push origin main
   ```

Keep this file as the single source of truth so the workflow cannot be lost when the
repository is cloned elsewhere. Do not edit the copy under `.github/workflows/` without
updating this one.
