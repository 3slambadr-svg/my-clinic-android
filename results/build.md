# Build

- commit: da8e6292dc775b9c04026c4de15378fcb7585b41
- run: 53308756345
- at: 2027-01-02T14:17:28Z
- result: success

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as no cached configuration is available for tasks: :app:testDemoUnitTest
> Task :app:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:preDemoUnitTestBuild UP-TO-DATE
> Task :app:generateDemoResValues FROM-CACHE
> Task :app:generateDemoBuildConfig FROM-CACHE
> Task :app:createDemoCompatibleScreenManifests
> Task :app:generateDemoResources FROM-CACHE
> Task :app:extractDeepLinksDemo FROM-CACHE
> Task :app:packageDemoResources FROM-CACHE
> Task :app:parseDemoLocalResources FROM-CACHE
> Task :app:mapDemoSourceSetPaths
> Task :app:javaPreCompileDemo FROM-CACHE
> Task :app:preDemoAndroidTestBuild SKIPPED
> Task :app:processDemoMainManifest FROM-CACHE
> Task :app:processDemoManifest FROM-CACHE
> Task :app:processDemoManifestForPackage FROM-CACHE
> Task :app:checkDemoAarMetadata
> Task :app:generateDemoAndroidTestResValues FROM-CACHE
> Task :app:checkDemoAndroidTestAarMetadata
> Task :app:mapDemoAndroidTestSourceSetPaths
> Task :app:generateDemoAndroidTestResources FROM-CACHE
> Task :app:javaPreCompileDemoUnitTest FROM-CACHE
> Task :app:mergeDemoResources FROM-CACHE
> Task :app:mergeDemoAndroidTestResources FROM-CACHE
> Task :app:mergeDemoShaders
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:processDemoResources FROM-CACHE
> Task :app:processDemoAndroidTestManifest
> Task :app:generateDemoAndroidTestBuildConfig FROM-CACHE
> Task :app:processDemoAndroidTestResources FROM-CACHE
> Task :app:mergeDemoAssets
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig

> Task :app:compileDemoKotlin
e: The daemon has terminated unexpectedly on startup attempt #1 with error code: 0. The daemon process output:
    1. Kotlin compile daemon is ready
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:1579:30 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/Today.kt:30:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/UpdateDialog.kt:84:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/settings/NotificationsPage.kt:217:21 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedThemePickerScreen.kt:217:29 Condition is always 'true'.

> Task :app:processDemoJavaRes
> Task :app:compileDemoJavaWithJavac
> Task :app:bundleDemoClassesToCompileJar
> Task :app:bundleDemoClassesToRuntimeJar

> Task :app:compileDemoUnitTestKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/test/java/com/drbadr/myclinic/BookingDocOracleTest.kt:114:31 Java type mismatch: inferred type is 'kotlin.String?', but 'kotlin.String' was expected.

> Task :app:compileDemoUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDemoUnitTestJavaRes

> Task :app:compileDemoAndroidTestKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/androidTest/java/com/drbadr/myclinic/money/MoneyDeviceZoneTest.kt:108:42 Check for instance is always 'true'.

> Task :app:testDemoUnitTest

> Task :app:robolectricClassesRan
robolectric classes in sources: 27, with a result file: 27
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798899185029.json

2 problems were found storing the configuration cache, 1 of which seems unique.
- Build file 'app/build.gradle.kts': external process started 'git rev-list --count HEAD'
  See https://docs.gradle.org/8.9/userguide/configuration_cache.html#config_cache:requirements:external_processes

See the complete report at file:///home/runner/work/my-clinic-android/my-clinic-android/build/reports/configuration-cache/3jdzub887bfjmglbg59gxouw9/7wlnk9gphdovb11de21eaj48d/configuration-cache-report.html

BUILD SUCCESSFUL in 2m 18s
38 actionable tasks: 20 executed, 18 from cache
Configuration cache entry stored with 2 problems.
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Calculating task graph as no cached configuration is available for tasks: :app:assembleDemo
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :app:preReadonlyBuild UP-TO-DATE
> Task :app:preDemoBuild UP-TO-DATE
> Task :app:mergeReadonlyNativeDebugMetadata NO-SOURCE
> Task :app:generateReadonlyResValues FROM-CACHE
> Task :app:generateReadonlyBuildConfig FROM-CACHE
> Task :app:generateReadonlyResources FROM-CACHE
> Task :app:createReadonlyCompatibleScreenManifests
> Task :app:packageReadonlyResources FROM-CACHE
> Task :app:parseReadonlyLocalResources FROM-CACHE
> Task :app:extractDeepLinksReadonly FROM-CACHE
> Task :app:mapReadonlySourceSetPaths
> Task :app:javaPreCompileReadonly FROM-CACHE
> Task :app:processReadonlyMainManifest FROM-CACHE
> Task :app:mergeReadonlyShaders
> Task :app:compileReadonlyShaders NO-SOURCE
> Task :app:generateReadonlyAssets UP-TO-DATE
> Task :app:processReadonlyManifest FROM-CACHE
> Task :app:processReadonlyManifestForPackage FROM-CACHE
> Task :app:checkReadonlyAarMetadata
> Task :app:desugarReadonlyFileDependencies FROM-CACHE
> Task :app:mergeReadonlyJniLibFolders
> Task :app:mergeReadonlyResources FROM-CACHE
> Task :app:mergeReadonlyAssets
> Task :app:compressReadonlyAssets FROM-CACHE
> Task :app:mergeReadonlyNativeLibs
> Task :app:processReadonlyResources FROM-CACHE
> Task :app:checkReadonlyDuplicateClasses

> Task :app:stripReadonlyDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:mergeLibDexReadonly FROM-CACHE
> Task :app:writeReadonlyAppMetadata
> Task :app:writeReadonlySigningConfigVersions
> Task :app:mergeDemoNativeDebugMetadata NO-SOURCE
> Task :app:generateDemoBuildConfig UP-TO-DATE
> Task :app:checkDemoAarMetadata UP-TO-DATE
> Task :app:generateDemoResValues UP-TO-DATE
> Task :app:mapDemoSourceSetPaths UP-TO-DATE
> Task :app:generateDemoResources UP-TO-DATE
> Task :app:validateSigningReadonly
> Task :app:packageDemoResources UP-TO-DATE
> Task :app:mergeDemoResources UP-TO-DATE
> Task :app:parseDemoLocalResources UP-TO-DATE
> Task :app:createDemoCompatibleScreenManifests UP-TO-DATE
> Task :app:extractDeepLinksDemo UP-TO-DATE
> Task :app:javaPreCompileDemo UP-TO-DATE
> Task :app:mergeDemoShaders UP-TO-DATE
> Task :app:processDemoMainManifest UP-TO-DATE
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets UP-TO-DATE
> Task :app:processDemoManifest UP-TO-DATE
> Task :app:processDemoManifestForPackage UP-TO-DATE
> Task :app:compressDemoAssets FROM-CACHE
> Task :app:desugarDemoFileDependencies FROM-CACHE
> Task :app:processDemoResources UP-TO-DATE
> Task :app:checkDemoDuplicateClasses
> Task :app:mergeExtDexReadonly FROM-CACHE
> Task :app:mergeLibDexDemo FROM-CACHE
> Task :app:mergeDemoJniLibFolders
> Task :app:mergeDemoNativeLibs

> Task :app:stripDemoDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:validateSigningDemo
> Task :app:writeDemoAppMetadata
> Task :app:writeDemoSigningConfigVersions
> Task :app:compileDemoKotlin UP-TO-DATE
> Task :app:compileDemoJavaWithJavac UP-TO-DATE
> Task :app:processDemoJavaRes UP-TO-DATE
> Task :app:mergeExtDexDemo FROM-CACHE
> Task :app:mergeDemoJavaResource
> Task :app:compileReadonlyKotlin
> Task :app:dexBuilderDemo
> Task :app:mergeDemoGlobalSynthetics FROM-CACHE
> Task :app:mergeProjectDexDemo
> Task :app:packageDemo
> Task :app:createDemoApkListingFileRedirect

> Task :app:compileReadonlyKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:1579:30 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/Today.kt:30:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/UpdateDialog.kt:84:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/settings/NotificationsPage.kt:217:21 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedThemePickerScreen.kt:217:29 Condition is always 'true'.

> Task :app:processReadonlyJavaRes
> Task :app:mergeReadonlyJavaResource
> Task :app:compileReadonlyJavaWithJavac
> Task :app:dexBuilderReadonly
> Task :app:mergeReadonlyGlobalSynthetics FROM-CACHE
> Task :app:mergeProjectDexReadonly
> Task :app:packageReadonly
> Task :app:assembleReadonly
> Task :app:assembleDemo
> Task :app:createReadonlyApkListingFileRedirect
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798899320320.json

2 problems were found storing the configuration cache, 1 of which seems unique.
- Build file 'app/build.gradle.kts': external process started 'git rev-list --count HEAD'
  See https://docs.gradle.org/8.9/userguide/configuration_cache.html#config_cache:requirements:external_processes

See the complete report at file:///home/runner/work/my-clinic-android/my-clinic-android/build/reports/configuration-cache/82ie3xefejmkp37dd7m54lvns/4uftmil87u00zrynlpp26r9be/configuration-cache-report.html

BUILD SUCCESSFUL in 2m 5s
74 actionable tasks: 32 executed, 22 from cache, 20 up-to-date
Configuration cache entry stored with 2 problems.
```
