lazy val `volatile-source-input` = (project in file("."))
  .settings(
    Test / testOptions += Tests.Argument(TestFrameworks.MUnit, "+l"),
    libraryDependencies ++= Seq(
      "org.scalameta" %% "munit" % "1.2.1" % Test
    ),
    Compile / sourceGenerators += Def.task {
      val file = (Compile / sourceManaged).value / "example" / "BuildInfo.scala"
      val content =
        s"""package example
           |
           |object BuildInfo {
           |  val buildTimestamp: String = "${java.time.Instant.now()}"
           |}
           |""".stripMargin
      IO.write(file, content)
      Seq(file)
    }.taskValue
  )

ThisBuild / develocityConfiguration ~= { previous =>
  previous
    .withServer(
      previous.server
        .withUrl(url("https://ge.solutions-team.gradle.com"))
    )
}
