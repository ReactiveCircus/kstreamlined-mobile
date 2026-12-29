---
name: pin-r8-version
description: Pin R8 to a specific published release or to a particular commit on R8's `main` branch (and bisect/retrace R8 compiler crashes).
---

## When to use this skill

Use this skill when overriding the R8 version used by AGP is necessary (e.g. working around an R8 regression or bisecting R8 commits).

## Check the current R8 version

1. If `:app:minifyProdReleaseWithR8` **succeeds**:
   ```bash
   ./gradlew :app:minifyProdReleaseWithR8 --rerun-tasks
   head -6 android/app/build/outputs/mapping/prodRelease/mapping.txt
   ```
   Look at `compiler_version` (e.g. `9.7.0-alpha04`, or `main`) and
   `compiler_hash` (a git commit SHA on R8's repo).

2. If `:app:minifyProdReleaseWithR8` **crashes**:
   Do **not** rely on `mapping.txt` (it will be missing or stale from an earlier
   build). Instead, run with `--stacktrace` and check the R8 frames in the
   exception:
   - `at Version.fakeStackEntry(Version_9.7.0-alpha04.java:0)`
   - `at com.android.tools.r8... (R8_9.7.0-alpha04_<pg_map_hash>:...)`

## Locating an R8 version

### Published releases (on a release branch)

R8 maintains release branches named `9.5`, `9.6`, `9.7`, etc. Starting in `9.6`,
tagged releases use `Version 9.7.0-alpha01`, `Version 9.7.0-alpha02`,
`Version 9.6.3`, etc. (older branches `<= 9.5` used `Version X.Y.Z-dev`).

- Releases from `9.6+` are published to **both** Google Maven (`google()`) and
  `https://storage.googleapis.com/r8-releases/raw` under
  `com.android.tools:r8:<version>`.

List available branches:

```bash
curl -sL "https://r8.googlesource.com/r8/+refs/heads?format=JSON" \
  | sed '1d' \
  | jq -r 'keys[] | select(test("^[0-9]|^main$"))'
```

List tagged versions on a specific release branch (replace `9.7`):

```bash
curl -sL "https://r8.googlesource.com/r8/+log/refs/heads/9.7?n=100&format=JSON" \
  | sed '1d' \
  | jq -r '.log[] | select(.message | test("^Version ")) | "\(.commit) \(.committer.time) \(.message | split("\n")[0])"'
```

Verify a version is published on Google Maven (should return HTTP 200):

```bash
curl -sI "https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.7.0-alpha02/r8-9.7.0-alpha02.pom" | head -1
```

### Specific commits on `main`

R8 publishes every merged commit on `main` as an **unshrunk, unobfuscated** raw
jar (with Java `assert`s intact) keyed by the **full 40-character commit SHA**
at `https://storage.googleapis.com/r8-releases/raw/main/<FULL_40_CHAR_SHA>/r8.jar`
(no Maven POM).

List recent commits on `main` (or between two commits `<GOOD_SHA>..<BAD_SHA>`):

```bash
curl -sL "https://r8.googlesource.com/r8/+log/refs/heads/main?n=30&format=JSON" \
  | sed '1d' \
  | jq -r '.log[] | "\(.commit) \(.message | split("\n")[0])"'
```

Verify a specific commit's jar is published (should return HTTP 200):

```bash
curl -sI "https://storage.googleapis.com/r8-releases/raw/main/<FULL_40_CHAR_SHA>/r8.jar" | head -1
```

## Applying the pin (AGP 9.7+)

Starting in AGP 9.7, AGP resolves `com.android.tools:r8` via a detached
configuration (`R8FromMaven`) against `dependencyResolutionManagement.repositories`
(ignoring `buildscript.dependencies`).

### Option A — published release on Google Maven (`9.6+`)

No extra repository is needed when `google()` includes `com.android`. Configure
`android.r8.version` in the root `settings.gradle.kts`:

```kotlin
android {
    r8 {
        version = "9.7.0-alpha02"
    }
}
```

### Option B — specific commit on `main` (raw jar via Ivy)

1. Add the Ivy repository inside `dependencyResolutionManagement { repositories { ... } }`
   in `settings.gradle.kts`, scoped strictly to 40-character hex SHAs so
   `google()` continues serving normal versions:

   ```kotlin
   dependencyResolutionManagement {
       repositories {
           // ... existing repositories ...
           ivy("https://storage.googleapis.com/r8-releases/raw/main") {
               patternLayout {
                   artifact("[revision]/[artifact].[ext]")
               }
               metadataSources { artifact() }
               content {
                   includeVersionByRegex("com\\.android\\.tools", "r8", "[0-9a-f]{40}")
               }
           }
       }
   }
   ```

2. Pin the 40-character SHA either in `settings.gradle.kts`:

   ```kotlin
   android {
       r8 {
           version = "51a2ed0744935f60f82cdcde2c85c6c26b32c5c6"
       }
   }
   ```

   Or pass it on the CLI (convenient when bisecting without modifying
   `settings.gradle.kts` on each step):

   ```bash
   ./gradlew :app:minifyProdReleaseWithR8 -Pandroid.r8.versionOverride=<FULL_40_CHAR_SHA> --stacktrace
   ```

   *(If overriding across major R8 versions, e.g. `8.x` on AGP `9.x`, also pass
   `-Pandroid.r8.ignoreVersionCompatibilityCheck=true`.)*

## Diagnosing R8 compiler crashes

- **Retracing an obfuscated release stack trace**: Download
  `https://storage.googleapis.com/r8-releases/raw/<version>/r8lib.jar.map` and run:
  ```bash
  java -cp <path-to-r8.jar> com.android.tools.r8.retrace.Retrace r8lib.jar.map stacktrace.txt
  ```
- **Checking internal R8 invariants**: Pin to a `main` commit SHA (unshrunk jar)
  and add `"-ea"` to `android.execution.profiles.<profile>.r8.jvmOptions` in
  `settings.gradle.kts` to surface earlier `AssertionError`s.

## Verifying the pin took effect

1. Re-run the minify task:

   ```bash
   ./gradlew :app:minifyProdReleaseWithR8 --rerun-tasks
   ```

2. Inspect the mapping header:

   ```bash
   head -6 android/app/build/outputs/mapping/prodRelease/mapping.txt
   ```

   Confirm both:
   - `compiler_version` — `<version>` for Option A, or `main` for Option B.
   - `compiler_hash` — matches the release commit (Option A) or the exact
     40-char SHA (Option B).

## Reference URLs

- R8 git browser: <https://r8.googlesource.com/r8/>
- R8 raw storage bucket root: <https://storage.googleapis.com/r8-releases/raw/>
- R8 Issue Tracker component: <https://issuetracker.google.com/issues?q=componentid:326788>
