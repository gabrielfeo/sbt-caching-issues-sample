# Require Clean Violation

This sample demonstrates how **incremental compilation state prevents cache storage** due to the [`requireClean`][require-clean] default.

## The Problem

The [Develocity sbt plugin][sbt-plugin] defaults to [`requireClean = true`][require-clean], meaning it only stores task outputs in the build cache when the project scope is [clean][what-is-clean]. If you run `compile` or `test` without running `clean` first, incremental compilation state from a previous build exists, and the plugin refuses to cache the outputs.

This is the most common sbt caching pitfall: developers and CI pipelines run `compile` or `test` without `clean`, so the cache is never populated and subsequent builds always miss.

## Reproducing the Issue

1. Run compile **without** `clean` first (or run compile twice without cleaning in between):

   ```bash
   sbt -Ddevelocity.internal.cache.verbose=true \
       -Ddevelocity.internal.cache.defaultLogLevel=info \
       compile
   ```

   ```bash
   sbt -Ddevelocity.internal.cache.verbose=true \
       -Ddevelocity.internal.cache.defaultLogLevel=info \
       compile
   ```

2. The verbose output will show that outputs are **not stored** because the scope is not clean.

3. Verify in the sbt shell:
   ```
   sbt> show Compile / develocityIsClean
   [info] false
   ```

## Diagnosing

1. **[Verbose logging][verbose-logging]** — Look for the line `Not pushing compilation results (requireClean = true, isClean = false)`, indicating the cache store was skipped.

2. **Build Scan** — Open the Build Scan on the Develocity server. The cache performance section will show that outputs were not stored, with `requireClean` as the reason.

3. **Check clean status** — In the sbt shell:
   ```
   sbt> show Compile / develocityIsClean
   ```

## Fixing

Always run `clean` before `compile` or `test` to ensure the scope is clean:

```bash
sbt 'clean; compile'
```

The verbose output will now show `Pushing compilation results (requireClean = true, isClean = true)`, and outputs will be stored in the local cache.

For convenience, define a command alias in `build.sbt`:

```scala
addCommandAlias("cleanCompile", ";clean;compile")
addCommandAlias("cleanTest", ";clean;test")
```

[sbt-plugin]: https://docs.gradle.com/develocity/sbt-plugin/
[require-clean]: https://docs.gradle.com/develocity/sbt-plugin/#understanding-requireclean-true
[what-is-clean]: https://docs.gradle.com/develocity/sbt-plugin/#what%5Fis%5Fa%5Fclean%5Fbuild
[verbose-logging]: https://docs.gradle.com/develocity/sbt-plugin/#debugging%5Fcache%5Foperations
