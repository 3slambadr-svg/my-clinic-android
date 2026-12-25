# real/ is refreshed by CI

The four files in `real/` are copies of `app/src/main/java/com/drbadr/myclinic/core/`
taken at `b58200a`. The CI job overwrites them with the branch's current sources
before compiling, so the scenarios always measure today's code, not the copy.

If the refreshed sources stop compiling against `stubs/`, the job fails on purpose:
that means the stubs no longer match the app and the findings would be about old code.
Fix the stubs; do not fall back to the committed copies.
