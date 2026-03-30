# sbt Sample Caching Issues

A collection of self-contained sbt projects, each demonstrating a specific build cache issue that can be diagnosed using the [Develocity sbt plugin][manual]'s verbose cache logging.

## Samples

| Sample | Cache issue | Affected task |
|--------|-------------|---------------|
| [`volatile-source-input/`](volatile-source-input/) | Generated source with timestamp changes compile cache key every build | `Compile / compile` |
| [`volatile-test-config/`](volatile-test-config/) | Volatile JVM option injected into forked test process changes test cache key every session | `Test / test` |
| [`require-clean-violation/`](require-clean-violation/) | Incremental compilation state prevents cache storage when `requireClean` is true (the default) | `Compile / compile` |

Each sample includes a README with the problem description, reproduction steps, diagnosis workflow, and fix.

## Prerequisites

- [sbt](https://www.scala-sbt.org/1.x/docs/Setup.html)
- JDK 21+

## Verbose Cache Logging

All samples are designed to be diagnosed with verbose cache logging enabled:

```bash
cd <sample-dir>
sbt -Ddevelocity.internal.cache.verbose=true \
    -Ddevelocity.internal.cache.defaultLogLevel=info \
    'clean; compile'
```

## License

This project is open-source software released under the [Apache 2.0 License][apache-license].

[apache-license]: https://www.apache.org/licenses/LICENSE-2.0.html
[manual]: https://docs.gradle.com/develocity/sbt-plugin
