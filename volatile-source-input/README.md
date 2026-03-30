# Volatile Source Input

This sample demonstrates a **compile cache miss** caused by a source generator that embeds a timestamp into generated code.

## The Problem

The `build.sbt` contains a `sourceGenerators` task that writes a `BuildInfo.scala` file with the current time:

```scala
object BuildInfo {
  val buildTimestamp: String = "2025-01-15T10:30:00Z" // changes every build
}
```

Since generated source file content is an input to the [compile cache key][cache-compile], the key changes on every build — even when no real source code has changed. This means compilation is **never cached**.

## Reproducing the Issue

Run a clean compile twice in **separate sbt sessions**:

```bash
sbt -Ddevelocity.internal.cache.verbose=true \
    -Ddevelocity.internal.cache.defaultLogLevel=info \
    'clean; compile'
```

```bash
sbt -Ddevelocity.internal.cache.verbose=true \
    -Ddevelocity.internal.cache.defaultLogLevel=info \
    'clean; compile'
```

The second run will show a cache **miss** even though no source code changed.

## Diagnosing

1. **[Verbose logging][verbose-logging]** — The output shows the cache key computation. Compare the two runs and note that the cache key for `Compile / compile` differs. The `develocitySources / outputFileStamps` component will have a different hash due to the generated `BuildInfo.scala` content changing.

2. **Build Scan** — Open the Build Scan on the Develocity server and inspect the cache performance section to see the compile cache miss.

3. **Inspect the cache key** — In the sbt shell:
   ```
   sbt> show Compile / compile / develocityTaskCacheKey
   ```

## Fixing

Replace the volatile timestamp with a stable value:

```scala
Compile / sourceGenerators += Def.task {
  val file = (Compile / sourceManaged).value / "example" / "BuildInfo.scala"
  val content =
    s"""package example
       |
       |object BuildInfo {
       |  val version: String = "1.0.0"
       |}
       |""".stripMargin
  IO.write(file, content)
  Seq(file)
}.taskValue
```

After the fix, running `sbt 'clean; compile'` twice will produce a cache **hit** on the second run.

[cache-compile]: https://docs.gradle.com/develocity/sbt-plugin/#caching%5Fthe%5Fcompile%5Ftask
[verbose-logging]: https://docs.gradle.com/develocity/sbt-plugin/#debugging%5Fcache%5Foperations
