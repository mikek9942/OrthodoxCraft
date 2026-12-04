plugins {
    java
    alias(libs.plugins.run.paper)
    alias(libs.plugins.spotless)
}

group = "com.orthodoxcraft"
// Version comes from the latest git tag (v1.2.3 -> 1.2.3). Commits after it (or uncommitted changes) are the next
// patch with a -dev suffix (1.2.4-dev), so a dev build always sorts above the release it follows.
version = providers.exec {
    commandLine("git", "describe", "--tags", "--match", "v*", "--dirty")
    isIgnoreExitValue = true
}.standardOutput.asText.map { out ->
    val d = out.trim().removePrefix("v")
    when {
        d.isEmpty() -> "0.0.0-dev"
        Regex("""^\d+\.\d+\.\d+$""").matches(d) -> d
        else -> {
            val (major, minor, patch) = d.substringBefore('-').split('.').map(String::toInt)
            "$major.$minor.${patch + 1}-dev"
        }
    }
}.get()

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") { name = "papermc" }
    maven("https://repo.extendedclip.com/releases/") { name = "placeholderapi" }
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.placeholderapi) { isTransitive = false }
    testImplementation(libs.paper.api.test)
    testImplementation(libs.mockbukkit)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }

spotless {
    java {
        palantirJavaFormat(libs.versions.palantir.get())
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
    format("misc") {
        target("*.md", "*.kts", ".gitignore", ".gitattributes", "src/**/*.yml", ".github/**/*.yml", "docs/**/*.md")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(25)
        options.compilerArgs.addAll(listOf("-Xlint:all,-processing,-classfile", "-Werror"))
    }
    compileTestJava { options.encoding = "UTF-8" }
    test {
        useJUnitPlatform()
        testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        // ReferencesTest and GeneratedWikiDataTest read these files, not just classes.
        inputs.file("docs/REFERENCES.md").withPropertyName("references").withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir("src/main/java").withPropertyName("javaSources").withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir("src/main/resources").withPropertyName("resources").withPathSensitivity(PathSensitivity.RELATIVE)
        inputs.dir("wiki/src/data").withPropertyName("wikiData").withPathSensitivity(PathSensitivity.RELATIVE)
        // ./gradlew test --tests '*GeneratedWikiDataTest' -Pregenerate rewrites wiki/src/data/generated/*.json
        val regenerate = providers.gradleProperty("regenerate").isPresent
        inputs.property("regenerate", regenerate)
        if (regenerate) systemProperty("oc.regenerate", "true")
        // ReferencesTest's warning about unverified sources, shown whenever the test task runs (not when it's up to date).
        addTestOutputListener { _, event ->
            if (event.message.startsWith("WARNING: cited sources")) logger.warn(event.message.trimEnd())
        }
    }
    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filesMatching("plugin.yml") { expand(props) }
    }
    runServer { minecraftVersion("26.3") }

    register<Exec>("installGitHooks") {
        description = "Points git at the repo's .githooks folder."
        group = "help"
        commandLine("git", "config", "core.hooksPath", ".githooks")
    }
}
