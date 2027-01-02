pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // **مرآة Google لـMaven Central** (٢ يناير ٢٠٢٧): Maven Central رد 429
        // (Too Many Requests) على runners جيتهاب ٣ مرات النهاردة، وكل مرة كانت
        // بتضيّع رن كامل. المرآة دي بتخفّض الطلبات على repo.maven.apache.org.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // نفس السبب: المرآة قبل المستودع الأصلي.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

rootProject.name = "MyClinic"
include(":app")
