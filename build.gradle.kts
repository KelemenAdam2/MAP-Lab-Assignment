plugins {
    id("java")
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

javafx { // new
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}

group = "org.example"
version = "1.0-SNAPSHOT"

application {
    mainClass = "view.gui.GuiMain" // the GUI starts by default
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runText") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "Main"
    standardInput = System.`in`
    workingDir = rootDir
}