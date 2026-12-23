# Build

- commit: 8275533612a09e5d85d27308460330835bbf9373
- run: 51447954447
- at: 2026-12-23T22:00:18Z
- result: success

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
> Task :app:bundleDemoClassesToCompileJar
> Task :app:bundleDemoClassesToRuntimeJar
> Task :app:mergeDemoShaders
> Task :app:compileDemoUnitTestKotlin NO-SOURCE
> Task :app:compileDemoUnitTestJavaWithJavac NO-SOURCE
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig
> Task :app:processDemoJavaRes
> Task :app:processDemoUnitTestJavaRes NO-SOURCE
> Task :app:testDemoUnitTest NO-SOURCE
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798063196202.json

BUILD SUCCESSFUL in 14s
25 actionable tasks: 10 executed, 15 from cache
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :app:preBuild UP-TO-DATE
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:mergeDemoNativeDebugMetadata NO-SOURCE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:generateDemoBuildConfig UP-TO-DATE
> Task :app:checkDemoAarMetadata UP-TO-DATE
> Task :app:generateDemoResValues UP-TO-DATE
> Task :app:mapDemoSourceSetPaths UP-TO-DATE
> Task :app:generateDemoResources UP-TO-DATE
> Task :app:mergeDemoResources UP-TO-DATE
> Task :app:packageDemoResources UP-TO-DATE
> Task :app:parseDemoLocalResources UP-TO-DATE
> Task :app:createDemoCompatibleScreenManifests UP-TO-DATE
> Task :app:extractDeepLinksDemo UP-TO-DATE
> Task :app:processDemoMainManifest UP-TO-DATE
> Task :app:processDemoManifest UP-TO-DATE
> Task :app:processDemoManifestForPackage UP-TO-DATE
> Task :app:processDemoResources UP-TO-DATE
> Task :app:compileDemoKotlin UP-TO-DATE
> Task :app:javaPreCompileDemo UP-TO-DATE
> Task :app:compileDemoJavaWithJavac UP-TO-DATE
> Task :app:mergeDemoShaders UP-TO-DATE
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets UP-TO-DATE
> Task :app:compressDemoAssets FROM-CACHE
> Task :app:desugarDemoFileDependencies FROM-CACHE
> Task :app:dexBuilderDemo FROM-CACHE
> Task :app:mergeDemoGlobalSynthetics FROM-CACHE
> Task :app:processDemoJavaRes UP-TO-DATE
> Task :app:checkDemoDuplicateClasses
> Task :app:mergeDemoJniLibFolders
> Task :app:mergeExtDexDemo FROM-CACHE
> Task :app:mergeLibDexDemo FROM-CACHE
> Task :app:mergeProjectDexDemo FROM-CACHE
> Task :app:mergeDemoNativeLibs
> Task :app:mergeDemoJavaResource
> Task :app:validateSigningDemo
> Task :app:writeDemoAppMetadata
> Task :app:writeDemoSigningConfigVersions

> Task :app:stripDemoDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:packageDemo
> Task :app:createDemoApkListingFileRedirect
> Task :app:assembleDemo
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798063209161.json

BUILD SUCCESSFUL in 10s
37 actionable tasks: 10 executed, 7 from cache, 20 up-to-date
```
