plugins {
    id("build-logic.published-kotlin-multiplatform")
}

description = "Convenience module which depends on atrium-api-fluent and atrium-verbs"

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                // just in case someone wants to depend on other modules this bundle does not already depend on
                // this way the consumer doesn't have to provide a version
                api(project.dependencies.platform(prefixedProject("bom")))
                api(prefixedProject("verbs"))
                api(prefixedProject("api-fluent"))
                api(prefixedProject("translations-en_GB"))
            }
        }
        jvmMain {
            dependencies {
                api(prefixedProject("verbs"))
                api(prefixedProject("api-fluent"))
                api(prefixedProject("translations-en_GB"))
            }
        }
    }
}

junitjacoco {
    additionalProjectSources.addAll(
        prefixedProject("verbs"),
        prefixedProject("translations-en_GB"),
        prefixedProject("logic"),
        prefixedProject("core")
    )
}
