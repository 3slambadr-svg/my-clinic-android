# Build

- commit: b975c2cbb9301008d2f0ca280be8708d17f24c54
- run: 53164978584
- at: 2027-01-01T16:24:49Z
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
> Task :app:javaPreCompileDemo FROM-CACHE
> Task :app:preDemoAndroidTestBuild SKIPPED
> Task :app:processDemoAndroidTestManifest
> Task :app:generateDemoAndroidTestBuildConfig FROM-CACHE
> Task :app:checkDemoAndroidTestAarMetadata
> Task :app:generateDemoAndroidTestResValues FROM-CACHE
> Task :app:mapDemoAndroidTestSourceSetPaths
> Task :app:generateDemoAndroidTestResources FROM-CACHE
> Task :app:mergeDemoAndroidTestResources FROM-CACHE
> Task :app:processDemoAndroidTestResources FROM-CACHE
> Task :app:preDemoUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDemoUnitTest FROM-CACHE
> Task :app:mergeDemoShaders
> Task :app:compileDemoShaders NO-SOURCE
> Task :app:generateDemoAssets UP-TO-DATE
> Task :app:mergeDemoAssets
> Task :app:packageDemoUnitTestForUnitTest
> Task :app:generateDemoUnitTestConfig
> Task :app:compileDemoKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:1435:30 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/Today.kt:29:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/UpdateDialog.kt:84:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/settings/NotificationsPage.kt:217:21 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedThemePickerScreen.kt:215:29 Condition is always 'true'.

> Task :app:compileDemoJavaWithJavac
> Task :app:processDemoJavaRes
> Task :app:bundleDemoClassesToRuntimeJar
> Task :app:bundleDemoClassesToCompileJar

> Task :app:compileDemoUnitTestKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/test/java/com/drbadr/myclinic/BookingDocOracleTest.kt:114:31 Java type mismatch: inferred type is 'kotlin.String?', but 'kotlin.String' was expected.

> Task :app:compileDemoUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDemoUnitTestJavaRes

> Task :app:compileDemoAndroidTestKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/androidTest/java/com/drbadr/myclinic/money/MoneyDeviceZoneTest.kt:108:42 Check for instance is always 'true'.

> Task :app:testDemoUnitTest

> Task :app:robolectricClassesRan
robolectric classes in sources: 21, with a result file: 21
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run-1798820518248.json

BUILD SUCCESSFUL in 1m 26s
38 actionable tasks: 20 executed, 18 from cache
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.9/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :app:preBuild UP-TO-DATE
> Task :app:preReadonlyBuild UP-TO-DATE
> Task :app:mergeReadonlyNativeDebugMetadata NO-SOURCE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:generateReadonlyBuildConfig FROM-CACHE
> Task :app:generateReadonlyResValues FROM-CACHE
> Task :app:checkReadonlyAarMetadata
> Task :app:mapReadonlySourceSetPaths
> Task :app:generateReadonlyResources FROM-CACHE
> Task :app:mergeReadonlyResources FROM-CACHE
> Task :app:packageReadonlyResources FROM-CACHE
> Task :app:parseReadonlyLocalResources FROM-CACHE
> Task :app:createReadonlyCompatibleScreenManifests
> Task :app:extractDeepLinksReadonly FROM-CACHE
> Task :app:processReadonlyMainManifest FROM-CACHE
> Task :app:processReadonlyManifest FROM-CACHE
> Task :app:processReadonlyManifestForPackage FROM-CACHE
> Task :app:processReadonlyResources FROM-CACHE
> Task :app:javaPreCompileReadonly FROM-CACHE
> Task :app:mergeReadonlyShaders
> Task :app:compileReadonlyShaders NO-SOURCE
> Task :app:generateReadonlyAssets UP-TO-DATE
> Task :app:mergeReadonlyAssets
> Task :app:compressReadonlyAssets FROM-CACHE
> Task :app:desugarReadonlyFileDependencies FROM-CACHE
> Task :app:mergeReadonlyJniLibFolders
> Task :app:checkReadonlyDuplicateClasses
> Task :app:mergeReadonlyNativeLibs
> Task :app:mergeExtDexReadonly FROM-CACHE
> Task :app:mergeLibDexReadonly FROM-CACHE

> Task :app:stripReadonlyDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:validateSigningReadonly
> Task :app:writeReadonlyAppMetadata
> Task :app:writeReadonlySigningConfigVersions
> Task :app:preDemoBuild UP-TO-DATE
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

> Task :app:compileReadonlyKotlin
e: The daemon has terminated unexpectedly on startup attempt #1 with error code: 0. The daemon process output:
    1. Kotlin compile daemon is ready

> Task :app:dexBuilderDemo
> Task :app:mergeDemoGlobalSynthetics FROM-CACHE
> Task :app:processDemoJavaRes UP-TO-DATE
> Task :app:mergeDemoJniLibFolders
> Task :app:mergeDemoNativeLibs
> Task :app:checkDemoDuplicateClasses

> Task :app:stripDemoDebugSymbols
Unable to strip the following libraries, packaging them as they are: libandroidx.graphics.path.so.

> Task :app:mergeExtDexDemo FROM-CACHE
> Task :app:mergeLibDexDemo FROM-CACHE
> Task :app:validateSigningDemo
> Task :app:writeDemoAppMetadata
> Task :app:writeDemoSigningConfigVersions
> Task :app:mergeDemoJavaResource
> Task :app:mergeProjectDexDemo
> Task :app:packageDemo
> Task :app:createDemoApkListingFileRedirect

> Task :app:compileReadonlyKotlin
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/App.kt:1435:30 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/Today.kt:29:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/UpdateDialog.kt:84:17 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/settings/NotificationsPage.kt:217:21 'val LocalLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner>' is deprecated. Moved to lifecycle-runtime-compose library in androidx.lifecycle.compose package.
w: file:///home/runner/work/my-clinic-android/my-clinic-android/app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedThemePickerScreen.kt:215:29 Condition is always 'true'.

> Task :app:compileReadonlyJavaWithJavac
> Task :app:dexBuilderReadonly
> Task :app:mergeReadonlyGlobalSynthetics FROM-CACHE
> Task :app:processReadonlyJavaRes
> Task :app:mergeReadonlyJavaResource
> Task :app:mergeProjectDexReadonly
> Task :app:packageReadonly
> Task :app:createReadonlyApkListingFileRedirect
> Task :app:assembleReadonly
> Task :app:assembleDemo
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798820603775.json

BUILD SUCCESSFUL in 1m 25s
74 actionable tasks: 32 executed, 22 from cache, 20 up-to-date
```
