plugins {
    id("build-logic.publish-to-tmp-maven-repo")
    id("build-logic.publish-conventions")
    id("java-platform")
}


description = "Bom module of Atrium"

javaPlatform {
    allowDependencies()
}

val excludes = arrayOf(":atrium-bom", ":atrium-fluent-smoke-test", ":js-stubs", ":readme-examples")

dependencies {
    constraints {
        project.rootProject.subprojects.forEach { subproject ->
            if (subproject.name !in excludes) {
                api(subproject)
            }
        }
    }
}

publishing {
    publications.create<MavenPublication>("maven") {
        from(project.components["javaPlatform"])
    }
}
