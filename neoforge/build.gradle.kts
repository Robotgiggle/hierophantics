plugins {
    id("hierophantics.platform")
}

val modId = project.property("modId") as String

architectury {
    platformSetupLoomIde()
    neoForge()
}

loom {
    accessWidenerPath.set(project(":common").loom.accessWidenerPath)
    runs {
        register("commonDatagen") {
            data()
            programArgs(
                "--mod", modId,
                "--all",
                // we use forge to do the common datagen because fabric's datagen kind of sucks
                "--output", project(":common").file("src/generated/resources").absolutePath,
                "--existing", file("src/main/resources").absolutePath,
                "--existing", project(":common").file("src/main/resources").absolutePath,
            )
            property("hierophantics.apply-datagen-mixin", "true")
        }
    }
}

hierophanticsModDependencies {
    // expand versions in neoforge.mods.toml
    filesMatching.add("META-INF/neoforge.mods.toml")

    // transform Gradle version ranges into a Forge-compatible format
    anyVersion = ""
    mapVersions {
        replace(Regex("""\](\S+)"""), "($1")
        replace(Regex("""(\S+)\["""), "$1)")
    }

    // CurseForge/Modrinth mod dependency metadata
    requires("architectury-api")
    requires("cloth-config")
    requires(curseforge = "hexcasting", modrinth = "hex-casting")
    requires("kotlin-for-forge")
}

dependencies {
    neoForge(libs.forge)
    modApi(libs.architectury.neoforge)

    implementation(libs.kotlin.neoforge)

    // this uses api() rather than modApi() base hex's xplat accesswidener mapping is named rather than mojang
    api(libs.hexcasting.neoforge) { isTransitive = false }
    // Hex Casting dependencies
    // we use modLocalRuntime to add these to the development runtime, but not at compile time or for consumers of this project
    // but we use PAUCAL for datagen, so that's part of the actual implementation
    modImplementation(libs.paucal.neoforge)
    modLocalRuntime(libs.patchouli.neoforge)
    modLocalRuntime(libs.caelus)
    modLocalRuntime(libs.inline.neoforge) { isTransitive = false }

    modApi(libs.clothConfig.neoforge)

    libs.mixinExtras.common.also {
        compileOnly(it)
        annotationProcessor(it)
    }

    libs.mixinExtras.neoforge.also {
        localRuntime(it)
        include(it)
    }
}

tasks {
    shadowJar {
        exclude("fabric.mod.json")
    }

    named("runCommonDatagen") {
        doFirst {
            // avoid keeping stale generated resources
            project(":common").delete("src/generated/resources")
        }
    }
}
