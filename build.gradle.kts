plugins {
    id("java")
}

group = "me.thiagorigonatti"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/public/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:26.1.2-R0.1-SNAPSHOT:shaded@jar")
}

tasks.withType<Jar> {
    archiveFileName.set("TimeScheduler.jar")
}

