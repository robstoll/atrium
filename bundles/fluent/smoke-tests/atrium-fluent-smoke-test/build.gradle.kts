plugins {
    id("build-logic.kotlin-jvm")
    id("build-logic.smoke-test-conventions")
}

dependencies {
    testImplementation(prefixedProject("fluent"))
}
