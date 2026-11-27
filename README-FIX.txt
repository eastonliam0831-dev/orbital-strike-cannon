Extract into the repo root (overwrites gradle.properties and the workflow files), commit, push.
Changes: loom_version 1.17-SNAPSHOT -> 1.15-SNAPSHOT (works with Gradle 9.2.1), workflows pinned to Gradle 9.5.0.
If a different workflow file in .github/workflows still pins 9.2.1 that's fine now, but delete extras you don't need.
