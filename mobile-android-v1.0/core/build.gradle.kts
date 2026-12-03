plugins { kotlin("jvm") }
kotlin { jvmToolchain(17) }
val hostChecks by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Run deterministic synthetic fixture and regression checks"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.EngineChecksKt")
}
tasks.named("check") { dependsOn(hostChecks) }
val mobileChecks by tasks.registering(JavaExec::class) {
    group = "verification"
    dependsOn(tasks.named("testClasses"))
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.chargeguardian.core.MobileChecksKt")
}
tasks.named("check") { dependsOn(mobileChecks) }
