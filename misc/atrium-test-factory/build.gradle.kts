plugins {
    id("build-logic.published-kotlin-multiplatform")
}
description = "Provides common test factory utility functions and types."

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(kotlin("test"))
                api(prefixedProject("core"))
                api(prefixedProject("logic"))
            }
        }

        commonTest {
            dependencies {
                implementation(prefixedProject("specs"))
                implementation(prefixedProject("api-fluent"))
            }
        }

        jvmMain {
            dependencies {
                api(project.dependencies.platform(libs.junit.bom))
                api(libs.junit.jupiter.api)
            }
        }
    }
}
