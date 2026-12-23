plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
}

group = "net.developerden"
version = "1.0.3-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.bristermitten.me/public/")
    maven("https://jitpack.io")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://repo.william278.net/releases")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1") {
        exclude(group = "org.bukkit")
    }
    compileOnly("net.william278.huskclaims:huskclaims-bukkit:1.5.10")
    compileOnly("net.william278.huskclaims:huskclaims-common:1.5.10")
    compileOnly("com.github.Redempt:RedClaims:298da532bd")
    compileOnly("org.popcraft:chunkyborder-common:1.2.75") { isTransitive = false }
    compileOnly("org.popcraft:chunky-common:1.5.66") { isTransitive = false }

    implementation("me.bristermitten:mittenlib-core:7.1.0-SNAPSHOT")
    implementation("me.bristermitten:mittenlib-minimessage:7.1.0-SNAPSHOT")
    annotationProcessor("me.bristermitten:mittenlib-annotation-processor:7.1.0-SNAPSHOT")

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.shadowJar {
    minimize()
    relocate("net.kyori", "me.bristermitten.randomtp.libs.kyori")
    relocate("me.bristermitten.mittenlib", "me.bristermitten.randomtp.libs.mittenlib")
}

tasks.getByName<Test>("test") {
    useJUnitPlatform()
}
