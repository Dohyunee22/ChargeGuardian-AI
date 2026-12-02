plugins { base }
val vehicleSdk by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}
dependencies { add(vehicleSdk.name, "ai.pleos.playground:Vehicle:2.3.2") }
tasks.register("resolveVehicleSdk") {
    group = "verification"
    description = "Resolve the documented Vehicle SDK artifact without executing SDK APIs"
    doLast {
        val resolved = vehicleSdk.resolve()
        check(resolved.isNotEmpty()) { "No SDK artifact resolved" }
        resolved.forEach { println("Resolved artifact: ${it.name}") }
        println("Dependency resolution only; permission, compilation and emulator remain unverified.")
    }
}
