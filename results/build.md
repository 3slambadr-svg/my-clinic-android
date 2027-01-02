# Build

- commit: 97e3434b68d281a5bf0e88de9e25b604bec08f0b
- run: 53311053233
- at: 2027-01-02T14:33:10Z
- result: success

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as no cached configuration is available for tasks: :app:testDemoUnitTest
> Task :app:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:createDemoCompatibleScreenManifests
> Task :app:generateDemoBuildConfig FROM-CACHE
> Task :app:generateDemoResValues FROM-CACHE
> Task :app:preDemoAndroidTestBuild SKIPPED
> Task :app:extractDeepLinksDemo FROM-CACHE
> Task :app:generateDemoResources FROM-CACHE
> Task :app:mapDemoSourceSetPaths
> Task :app:packageDemoResources FROM-CACHE
> Task :app:processDemoMainManifest FROM-CACHE
> Task :app:checkDemoAarMetadata
> Task :app:mergeDemoResources FROM-CACHE
> Task :app:processDemoManifest FROM-CACHE
> Task :app:parseDemoLocalResources FROM-CACHE
> Task :app:javaPreCompileDemo FROM-CACHE
> Task :app:processDemoManifestForPackage FROM-CACHE
> Task :app:generateDemoAndroidTestResValues FROM-CACHE
> Task :app:mapDemoAndroidTestSourceSetPaths
> Task :app:generateDemoAndroidTestResources FROM-CACHE
> Task :app:mergeDemoAndroidTestResources FROM-CACHE
> Task :app:preDemoUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDemoUnitTest FROM-CACHE
> Task :app:checkDemoAndroidTestAarMetadata
> Task :app:mergeDemoShaders
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:processDemoResources FROM-CACHE
> Task :app:mergeDemoAssets
> Task :app:processDemoAndroidTestManifest
> Task :app:generateDemoAndroidTestBuildConfig FROM-CACHE
> Task :app:processDemoAndroidTestResources FROM-CACHE
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig
> Task :app:compileDemoKotlin FROM-CACHE
> Task :app:processDemoJavaRes
> Task :app:compileDemoJavaWithJavac FROM-CACHE
> Task :app:bundleDemoClassesToCompileJar
> Task :app:bundleDemoClassesToRuntimeJar
> Task :app:compileDemoAndroidTestKotlin FROM-CACHE
> Task :app:compileDemoUnitTestKotlin FROM-CACHE
> Task :app:compileDemoUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDemoUnitTestJavaRes
> Task :app:testDemoUnitTest FROM-CACHE

> Task :app:robolectricClassesRan
robolectric classes in sources: 27, with a result file: 27
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798900349875.json

2 problems were found storing the configuration cache, 1 of which seems unique.
- Build file 'app/build.gradle.kts': external process started 'git rev-list --count HEAD'
  See https://docs.gradle.org/8.9/userguide/configuration_cache.html#config_cache:requirements:external_processes

See the complete report at file:///home/runner/work/my-clinic-android/my-clinic-android/build/reports/configuration-cache/c4ow61zpull8su4djgtx4urns/7wlnk9gphdovb11de21eaj48d/configuration-cache-report.html

BUILD SUCCESSFUL in 22s
38 actionable tasks: 15 executed, 23 from cache
Configuration cache entry stored with 2 problems.
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as no cached configuration is available for tasks: :app:assembleDemo
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:preReadonlyBuild UP-TO-DATE
> Task :app:mergeReadonlyNativeDebugMetadata NO-SOURCE
> Task :app:generateReadonlyBuildConfig FROM-CACHE
> Task :app:generateReadonlyResValues FROM-CACHE
> Task :app:javaPreCompileReadonly FROM-CACHE
> Task :app:createReadonlyCompatibleScreenManifests
> Task :app:extractDeepLinksReadonly FROM-CACHE
> Task :app:generateReadonlyResources FROM-CACHE
> Task :app:mapReadonlySourceSetPaths
> Task :app:processReadonlyMainManifest FROM-CACHE
> Task :app:processReadonlyManifest FROM-CACHE
> Task :app:processReadonlyManifestForPackage FROM-CACHE
> Task :app:packageReadonlyResources FROM-CACHE
> Task :app:checkReadonlyAarMetadata
> Task :app:parseReadonlyLocalResources FROM-CACHE
> Task :app:desugarReadonlyFileDependencies FROM-CACHE
> Task :app:mergeReadonlyResources FROM-CACHE
> Task :app:mergeReadonlyJniLibFolders
> Task :app:mergeReadonlyShaders
> Task :app:compileReadonlyShaders NO-SOURCE
> Task :app:generateReadonlyAssets UP-TO-DATE
> Task :app:processReadonlyResources FROM-CACHE
> Task :app:mergeReadonlyNativeLibs
> Task :app:mergeReadonlyAssets

> Task :app:stripReadonlyDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:checkReadonlyDuplicateClasses
> Task :app:compressReadonlyAssets FROM-CACHE
> Task :app:mergeLibDexReadonly FROM-CACHE
> Task :app:writeReadonlyAppMetadata
> Task :app:writeReadonlySigningConfigVersions
> Task :app:mergeDemoNativeDebugMetadata NO-SOURCE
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
> Task :app:mergeExtDexReadonly FROM-CACHE
> Task :app:javaPreCompileDemo UP-TO-DATE
> Task :app:processDemoManifestForPackage UP-TO-DATE
> Task :app:mergeDemoShaders UP-TO-DATE
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets UP-TO-DATE
> Task :app:compressDemoAssets FROM-CACHE
> Task :app:desugarDemoFileDependencies FROM-CACHE
> Task :app:processDemoResources UP-TO-DATE
> Task :app:checkDemoDuplicateClasses
> Task :app:validateSigningReadonly
> Task :app:mergeLibDexDemo FROM-CACHE
> Task :app:mergeDemoJniLibFolders
> Task :app:mergeDemoNativeLibs

> Task :app:stripDemoDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:validateSigningDemo
> Task :app:writeDemoAppMetadata
> Task :app:compileReadonlyKotlin FROM-CACHE
> Task :app:writeDemoSigningConfigVersions
> Task :app:processReadonlyJavaRes
> Task :app:mergeExtDexDemo FROM-CACHE
> Task :app:compileDemoKotlin UP-TO-DATE
> Task :app:processDemoJavaRes UP-TO-DATE
> Task :app:compileDemoJavaWithJavac UP-TO-DATE
> Task :app:compileReadonlyJavaWithJavac FROM-CACHE
> Task :app:dexBuilderDemo FROM-CACHE
> Task :app:dexBuilderReadonly FROM-CACHE
> Task :app:mergeDemoGlobalSynthetics FROM-CACHE
> Task :app:mergeReadonlyGlobalSynthetics FROM-CACHE
> Task :app:mergeProjectDexReadonly FROM-CACHE
> Task :app:mergeProjectDexDemo FROM-CACHE
> Task :app:mergeDemoJavaResource
> Task :app:mergeReadonlyJavaResource
> Task :app:packageDemo
> Task :app:createDemoApkListingFileRedirect
> Task :app:packageReadonly
> Task :app:assembleReadonly
> Task :app:assembleDemo
> Task :app:createReadonlyApkListingFileRedirect
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798900370457.json

2 problems were found storing the configuration cache, 1 of which seems unique.
- Build file 'app/build.gradle.kts': external process started 'git rev-list --count HEAD'
  See https://docs.gradle.org/8.9/userguide/configuration_cache.html#config_cache:requirements:external_processes

See the complete report at file:///home/runner/work/my-clinic-android/my-clinic-android/build/reports/configuration-cache/4v2iar9a8do0dzdpqmlckkjyl/4uftmil87u00zrynlpp26r9be/configuration-cache-report.html

BUILD SUCCESSFUL in 19s
74 actionable tasks: 26 executed, 28 from cache, 20 up-to-date
Configuration cache entry stored with 2 problems.
```
