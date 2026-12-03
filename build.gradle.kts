// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.android.library) apply false
  alias(libs.plugins.android.dynamic.feature) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.kotlin.serialization) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.hilt) apply false
  alias(libs.plugins.roborazzi) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
  jacoco
}

subprojects {
  apply(plugin = "jacoco")

  jacoco {
    toolVersion = "0.8.11"
  }
}

tasks.register<Exec>("cpasVerify") {
  group = "cpas"
  description = "Validate CPAS assurance contracts and emit cpas-status.json"
  commandLine("python3", file("tools/audit/cpas_verify.py").absolutePath, "--root", rootDir.absolutePath)
}


// Test-classpath only: pin vulnerable transitive deps (OSV: GHSA-574f-3g2m-x479, GHSA-9pwp-9qqc-pr26, GHSA-c4c3-7fpv-j4q5)
subprojects {
    configurations.matching { it.name.contains("UnitTest") }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "io.netty" && requested.name.startsWith("netty-")) {
                useVersion("4.1.137.Final")
            }
            if (requested.group == "org.bouncycastle" && requested.name.startsWith("bc")) {
                useVersion("1.85")
            }
        }
    }
}

// Test-classpath only: guava advisories GHSA-5mg8-w23w-74h3, GHSA-7g45-4rm6-3mm3, GHSA-xxph-c9ww-hj94 (fixed in 33.7.2-android)
subprojects {
    configurations.matching { it.name.contains("UnitTest") }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "com.google.guava" && requested.name == "guava") {
                useVersion("33.7.2-android")
            }
        }
    }
}
