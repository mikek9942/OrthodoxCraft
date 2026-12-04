plugins {
    java
    alias(libs.plugins.run.paper)
    alias(libs.plugins.spotless)
}

group = "com.orthodoxcraft"
// Version comes from the latest git tag (v1.2.3 -> 1.2.3); untagged commits get a -dev suffix.
version = providers.exec {
    commandLine("git", "describe", "--tags", "--match", "v*", "--dirty")
    isIgnoreExitValue = true
}.standardOutput.asText.map { out ->
    val d = out.trim().removePrefix("v")
    when {
        d.isEmpty() -> "0.0.0-dev"
        Regex("""^\d+\.\d+\.\d+$""").matches(d) -> d
        else -> d.substringBefore('-') + "-dev"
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
        target("*.md", "*.kts", ".gitignore", ".gitattributes", "src/**/*.yml", ".github/**/*.yml", "docs/**/*.css")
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
    test { useJUnitPlatform() }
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
