val zioVersion = "2.1.27"
val zioJsonVersion = "1.1.1"
val zioLoggingVersion = "2.5.3"
val testcontainersVersion = "0.44.1"

scalaVersion := "3.9.0"
semanticdbEnabled := true
semanticdbVersion := scalafixSemanticdb.revision
scalacOptions += "-Wunused:imports"

assembly / assemblyMergeStrategy := {
  case PathList("META-INF", "services", xs @ _*) =>
    MergeStrategy.filterDistinctLines
  case PathList("META-INF", xs @ _*) => MergeStrategy.discard
  case x                             => MergeStrategy.first
}

lazy val domain =
  project
    .in(file("modules/1-domain"))
    .settings(
      publish / skip := true
    )

lazy val effects =
  project
    .in(file("modules/2-effects"))
    .dependsOn(domain)
    .settings(
      publish / skip := true,
      libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
    )

lazy val use_cases =
  project
    .in(file("modules/3-use-cases"))
    .enablePlugins(BuildInfoPlugin)
    .settings(
      publish / skip := true,
      buildInfoKeys := Seq[BuildInfoKey](version),
      buildInfoPackage := "sectery.usecases",
      libraryDependencies += "org.jsoup" % "jsoup" % "1.23.2",
      libraryDependencies += "org.ocpsoft.prettytime" % "prettytime" % "5.0.9.Final",
      libraryDependencies += "net.objecthunter" % "exp4j" % "0.4.8",
      libraryDependencies += "com.earldouglas" %% "outdent" % "0.0.1",
      libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test,
      libraryDependencies += "org.scalacheck" %% "scalacheck" % "1.20.0" % Test
    )
    .dependsOn(domain, effects)

lazy val adaptors =
  project
    .in(file("modules/4-adaptors"))
    .enablePlugins(BuildInfoPlugin)
    .settings(
      publish / skip := true,
      buildInfoKeys := Seq[BuildInfoKey](version),
      buildInfoPackage := "sectery.adaptors",
      libraryDependencies += "dev.zio" %% "zio-json" % zioJsonVersion,
      libraryDependencies += "com.earldouglas" %% "outdent" % "0.0.1",
      libraryDependencies += "com.h2database" % "h2" % "2.5.252" % Test,
      libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
    )
    .dependsOn(effects)

lazy val adaptors_with_zio =
  project
    .in(file("modules/4-adaptors-with-zio"))
    .settings(
      publish / skip := true,
      libraryDependencies += "com.rabbitmq" % "amqp-client" % "5.37.0",
      libraryDependencies += "dev.zio" %% "zio" % zioVersion,
      libraryDependencies += "dev.zio" %% "zio-json" % zioJsonVersion
    )
    .dependsOn(domain, effects, use_cases)

lazy val producers =
  project
    .in(file("modules/5-producers"))
    .settings(
      publish / skip := true,
      libraryDependencies += "com.h2database" % "h2" % "2.5.252",
      libraryDependencies += "org.mariadb.jdbc" % "mariadb-java-client" % "3.5.11",
      libraryDependencies += "net.java.dev.jna" % "jna" % "5.19.1",
      libraryDependencies += "ch.qos.logback" % "logback-classic" % "1.6.5",
      libraryDependencies += "dev.zio" %% "zio-logging" % zioLoggingVersion,
      libraryDependencies += "dev.zio" %% "zio-logging-slf4j2" % zioLoggingVersion,
      libraryDependencies += "org.slf4j" % "slf4j-simple" % "2.0.17",
      assembly / mainClass := Some("sectery.producers.Main"),
      assembly / assemblyJarName := s"${name.value}.jar",
      Compile / run / fork := true
    )
    .dependsOn(adaptors_with_zio, use_cases, adaptors)

lazy val irc =
  project
    .in(file("modules/5-irc"))
    .settings(
      publish / skip := true,
      resolvers += "jitpack" at "https://jitpack.io/", // needed for pircbotx
      libraryDependencies += "com.github.pircbotx" % "pircbotx" % "2.3.1",
      libraryDependencies += "ch.qos.logback" % "logback-classic" % "1.6.5",
      libraryDependencies += "dev.zio" %% "zio-logging" % zioLoggingVersion,
      libraryDependencies += "dev.zio" %% "zio-logging-slf4j2" % zioLoggingVersion,
      libraryDependencies += "org.slf4j" % "slf4j-simple" % "2.0.17",
      assembly / mainClass := Some("sectery.irc.Main"),
      assembly / assemblyJarName := s"${name.value}.jar",
      Compile / run / fork := true
    )
    .dependsOn(adaptors_with_zio, use_cases, adaptors)

lazy val slack =
  project
    .in(file("modules/5-slack"))
    .settings(
      publish / skip := true,
      libraryDependencies += "com.slack.api" % "bolt-socket-mode" % "1.52.0",
      libraryDependencies += "javax.websocket" % "javax.websocket-api" % "1.1" % Provided,
      libraryDependencies += "org.glassfish.tyrus.bundles" % "tyrus-standalone-client" % "2.2.2",
      libraryDependencies += "ch.qos.logback" % "logback-classic" % "1.6.5",
      libraryDependencies += "dev.zio" %% "zio-logging" % zioLoggingVersion,
      libraryDependencies += "dev.zio" %% "zio-logging-slf4j2" % zioLoggingVersion,
      libraryDependencies += "org.slf4j" % "slf4j-simple" % "2.0.17",
      assembly / mainClass := Some("sectery.slack.Main"),
      assembly / assemblyJarName := s"${name.value}.jar",
      Compile / run / fork := true
    )
    .dependsOn(adaptors_with_zio, use_cases, adaptors)

lazy val producers_assembly =
  project
    .settings(
      name := "sectery-producers",
      autoScalaLibrary := false,
      Compile / packageBin := Def.uncached((producers / assembly).value)
    )

lazy val irc_assembly =
  project
    .settings(
      name := "sectery-irc",
      autoScalaLibrary := false,
      Compile / packageBin := Def.uncached((irc / assembly).value)
    )

lazy val slack_assembly =
  project
    .settings(
      name := "sectery-slack",
      autoScalaLibrary := false,
      Compile / packageBin := Def.uncached((slack / assembly).value)
    )

lazy val root =
  project
    .in(file("."))
    .settings(
      publish / skip := true,
      libraryDependencies += "com.dimafeng" %% "testcontainers-scala-rabbitmq" % testcontainersVersion % Test,
      libraryDependencies += "com.dimafeng" %% "testcontainers-scala-mariadb" % testcontainersVersion % Test,
      Test / run / fork := true
    )
    .dependsOn(producers, irc, slack)
    .aggregate(
      producers,
      irc,
      slack,
      adaptors_with_zio,
      adaptors,
      use_cases,
      effects,
      domain,
      producers_assembly,
      irc_assembly,
      slack_assembly
    )

lazy val integration =
  project
    .in(file("integration"))
    .settings(
      publish / skip := true,
      libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test
    )
    .dependsOn(adaptors)
