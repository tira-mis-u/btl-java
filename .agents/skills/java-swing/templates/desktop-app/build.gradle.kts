plugins {
    application
}

group = "app"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    // modern look and feel: light/dark themes, HiDPI, styling by client properties
    implementation("com.formdev:flatlaf:3.7.2")

    testImplementation(platform("org.junit:junit-bom:5.14.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all,-serial,-this-escape", "-Werror"))
}

application {
    mainClass = "app.App"
    applicationName = "Tasks"
    // keep runs from Gradle away from your real settings
    applicationDefaultJvmArgs = listOf("-Dapp.prefs=/tasks-app-dev")
}

tasks.test {
    useJUnitPlatform()
    // screenshots render without a window, so tests run on any machine and in CI
    systemProperty("java.awt.headless", "true")
    systemProperty("app.prefs", "/tasks-app-test")
    systemProperty("snapshots", layout.buildDirectory.dir("snapshots").get().asFile.absolutePath)
}

// ./gradlew snapshots: renders the window in light and dark, at 1x and 2x, into build/snapshots
val snapshots by tasks.registering(Test::class) {
    description = "Renders the UI to PNG files to look at."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform()
    filter { includeTestsMatching("app.SnapshotTest") }
    systemProperty("java.awt.headless", "true")
    systemProperty("app.prefs", "/tasks-app-test")
    systemProperty("snapshots", layout.buildDirectory.dir("snapshots").get().asFile.absolutePath)
    outputs.upToDateWhen { false }
}
