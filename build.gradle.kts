apply plugin: "java"

version '1.0'

sourceCompatibility = 17
targetCompatibility = 17

repositories {
    mavenCentral()
    maven { url "https://githubusercontent.com" }
    maven { url "https://jitpack.io" }
}

ext {
    mindustryVersion = 'v160'
}

dependencies {
    compileOnly "com.github.Anuken.Arc:arc-core:$mindustryVersion"
    compileOnly "com.github.Anuken.Mindustry:core:$mindustryVersion"
    
    // Pulls Masatomo via JitPack if its repository is public/tagged
    compileOnly "com.github.grapeleaf:Masatomo:main-SNAPSHOT"
}

tasks.withType(JavaCompile) {
    options.encoding = "UTF-8"
}

jar {
    archiveFileName = "${project.name}-desktop.jar"
    from {
        configurations.runtimeClasspath.collect { it.isDirectory() ? it : zipTree(it) }
    }
    from("assets/") {
        include "**"
    }
}
