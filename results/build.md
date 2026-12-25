# Build

- commit: 67b4d77d992aad2afdf6d3acd12f7e14813b3080
- run: 51693998512
- at: 2026-12-25T00:28:23Z
- result: cancelled

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:generateDemoBuildConfig FROM-CACHE
> Task :app:generateDemoResValues FROM-CACHE
> Task :app:checkDemoAarMetadata
> Task :app:mapDemoSourceSetPaths
> Task :app:generateDemoResources FROM-CACHE
> Task :app:mergeDemoResources FROM-CACHE
> Task :app:packageDemoResources FROM-CACHE
> Task :app:parseDemoLocalResources FROM-CACHE
> Task :app:createDemoCompatibleScreenManifests
> Task :app:extractDeepLinksDemo FROM-CACHE
> Task :app:processDemoMainManifest FROM-CACHE
> Task :app:processDemoManifest FROM-CACHE
> Task :app:processDemoManifestForPackage FROM-CACHE
> Task :app:processDemoResources FROM-CACHE
> Task :app:compileDemoKotlin FROM-CACHE
> Task :app:javaPreCompileDemo FROM-CACHE
> Task :app:compileDemoJavaWithJavac FROM-CACHE
> Task :app:preDemoUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDemoUnitTest FROM-CACHE
> Task :app:mergeDemoShaders
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:bundleDemoClassesToRuntimeJar
> Task :app:bundleDemoClassesToCompileJar
> Task :app:mergeDemoAssets
> Task :app:compileDemoUnitTestKotlin FROM-CACHE
> Task :app:compileDemoUnitTestJavaWithJavac NO-SOURCE
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig
> Task :app:processDemoJavaRes
> Task :app:processDemoUnitTestJavaRes
> Task :app:testDemoUnitTest FROM-CACHE
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798158493370.json

BUILD SUCCESSFUL in 11s
28 actionable tasks: 11 executed, 17 from cache
```
