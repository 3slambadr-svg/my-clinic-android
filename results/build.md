# Build

- commit: 208e545e4326c957ce07e319efd13952686bfd3c
- run: 51504568106
- at: 2026-12-24T03:57:01Z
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
> Task :app:javaPreCompileDemo FROM-CACHE
> Task :app:preDemoUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDemoUnitTest FROM-CACHE
> Task :app:mergeDemoShaders
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig

> Task :app:compileDemoKotlin
e: The daemon has terminated unexpectedly on startup attempt #1 with error code: 0. The daemon process output:
    1. Kotlin compile daemon is ready
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:251:47 'val Icons.Filled.List: ImageVector' is deprecated. Use the AutoMirrored version at Icons.AutoMirrored.Filled.List.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:268:72 'val Icons.Filled.List: ImageVector' is deprecated. Use the AutoMirrored version at Icons.AutoMirrored.Filled.List.

> Task :app:compileDemoJavaWithJavac
> Task :app:processDemoJavaRes
> Task :app:bundleDemoClassesToRuntimeJar
> Task :app:bundleDemoClassesToCompileJar
```
