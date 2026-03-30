# Volatile Test Configuration

This sample demonstrates a **test cache miss** caused by a volatile JVM option injected into the forked test process.

## The Problem

The `build.sbt` sets a system property with the current timestamp on the forked test JVM:

```scala
Test / fork := true
Test / javaOptions += s"-Dbuild.id=${System.currentTimeMillis()}"
```

The `-Dbuild.id` value is evaluated when sbt loads the build definition, so each sbt session gets a different value. Since `javaOptions` is a direct [test cache key][cache-test] input for `Test / test` (visible as the `Test / javaOptions` component in verbose logging), the test cache key changes every session.

This pattern is common in CI environments that inject build numbers, run IDs, or random seeds as system properties.

## Reproducing the Issue

Run a clean test twice in **separate sbt sessions**:

```bash
sbt -Ddevelocity.internal.cache.verbose=true \
    -Ddevelocity.internal.cache.defaultLogLevel=info \
    'clean; test'
```

```bash
sbt -Ddevelocity.internal.cache.verbose=true \
    -Ddevelocity.internal.cache.defaultLogLevel=info \
    'clean; test'
```

The second run will show a test cache **miss** even though no code changed. Note that the `Compile / compile` cache key remains stable — only the test is affected.

## Diagnosing

1. **[Verbose logging][verbose-logging]** — Compare the two runs. The `Test / javaOptions` hash will differ between sessions while all other components stay the same.

2. **Build Scan** — Open the Build Scan on the Develocity server and inspect the cache performance section to see the test cache miss.

3. **Inspect the cache key** — In the sbt shell:
   ```
   sbt> show Test / test / develocityTaskCacheKey
   ```

## Fixing

Remove the volatile system property entirely:

```scala
Test / fork := true
// Test / javaOptions += s"-Dbuild.id=${System.currentTimeMillis()}"  // removed
```

Or replace it with a stable value:

```scala
Test / javaOptions += s"-Dbuild.id=${sys.env.getOrElse("BUILD_ID", "local")}"
```

After the fix, running `sbt 'clean; test'` twice will produce a test cache **hit** on the second run.

[cache-test]: https://docs.gradle.com/develocity/sbt-plugin/#caching%5Fthe%5Ftest%5Ftestonly%5Fand%5Ftestquick%5Ftasks
[verbose-logging]: https://docs.gradle.com/develocity/sbt-plugin/#debugging%5Fcache%5Foperations
