lazy val `volatile-test-config` = (project in file("."))
  .settings(
    Test / testOptions += Tests.Argument(TestFrameworks.MUnit, "+l"),
    libraryDependencies ++= Seq(
      "org.scalameta" %% "munit" % "1.2.1" % Test
    ),
    Test / fork := true,
    Test / javaOptions += s"-Dbuild.id=${System.currentTimeMillis()}"
  )

ThisBuild / develocityConfiguration ~= { previous =>
  previous
    .withServer(
      previous.server
        .withUrl(url("https://ge.solutions-team.gradle.com"))
    )
}
