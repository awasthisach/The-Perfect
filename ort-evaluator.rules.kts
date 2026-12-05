/*
 * Copyright (C) 2019 The ORT Project Copyright Holders <https://github.com/oss-review-toolkit/ort/blob/main/NOTICE>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 * License-Filename: LICENSE
 */

/*******************************************************
 * Example OSS Review Toolkit (ORT) .rules.kts file    *
 * Modified: GitHub Actions are CI-only and excluded    *
 * from the app license rules (see isCiOnlyGitHubAction)*
 *******************************************************/

val permissiveLicenses = licenseClassifications.licensesByCategory["permissive"].orEmpty()

val copyleftLicenses = licenseClassifications.licensesByCategory["copyleft"].orEmpty()

val copyleftLimitedLicenses = licenseClassifications.licensesByCategory["copyleft-limited"].orEmpty()

val publicDomainLicenses = licenseClassifications.licensesByCategory["public-domain"].orEmpty()

val handledLicenses = listOf(
    permissiveLicenses,
    publicDomainLicenses,
    copyleftLicenses,
    copyleftLimitedLicenses
).flatten().let {
    it.getDuplicates().let { duplicates ->
        require(duplicates.isEmpty()) {
            "The classifications for the following licenses overlap: $duplicates"
        }
    }

    it.toSet()
}

fun PackageRule.howToFixDefault() = """
        A text written in MarkDown to help users resolve policy violations
        which may link to additional resources.
    """.trimIndent()

fun PackageRule.LicenseRule.isHandled() =
    object : RuleMatcher {
        override val description = "isHandled($license)"

        override fun matches() =
            license in handledLicenses && ("-exception" !in license.toString() || " WITH " in license.toString())
    }

fun PackageRule.LicenseRule.isCopyleft() =
    object : RuleMatcher {
        override val description = "isCopyleft($license)"

        override fun matches() = license in copyleftLicenses
    }

fun PackageRule.LicenseRule.isCopyleftLimited() =
    object : RuleMatcher {
        override val description = "isCopyleftLimited($license)"

        override fun matches() = license in copyleftLimitedLicenses
    }

/**
 * Matches GitHub Actions packages. They are CI tooling that is never shipped in the app, so they are
 * excluded from the app license gate here. Their upstream licenses are pinned in ort-curations.yml.
 */
fun PackageRule.isCiOnlyGitHubAction() =
    object : RuleMatcher {
        override val description = "isCiOnlyGitHubAction()"

        override fun matches() = pkg.metadata.id.type == "GitHubAction"
    }

// Binary-only proprietary Google SDKs with no published source. Approval: PENDING legal review.
val binaryOnlyAllowlist = mapOf(
    "com.google.android.gms:play-services-auth-api-phone:18.0.2" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-auth-base:18.0.10" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-auth-blockstore:16.4.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-auth:21.6.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-base:18.5.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-base:18.9.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-basement:18.9.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-fido:20.0.1" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-fido:21.0.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-identity-credentials:16.0.0-alpha02" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-mlkit-text-recognition-common:19.1.1" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.android.gms:play-services-mlkit-text-recognition-devanagari:16.0.1" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.android.gms:play-services-mlkit-text-recognition:19.0.2" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.android.gms:play-services-recaptchabase:16.1.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-tasks:18.2.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.gms:play-services-tasks:18.4.0" to "LicenseRef-Android-SDK-License",
    "com.google.android.libraries.identity.googleid:googleid:1.1.1" to "LicenseRef-Android-SDK-License",
    "com.google.android.odml:image:1.0.0-beta1" to "LicenseRef-Android-SDK-License",
    "com.google.android.play:core-common:2.0.4" to "LicenseRef-Play-Core-SDK-Terms-of-Service",
    "com.google.android.play:integrity:1.4.0" to "LicenseRef-Play-Integrity-API-Terms-of-Service",
    "com.google.android.recaptcha:recaptcha:18.7.1" to "LicenseRef-Android-SDK-License",
    "com.google.firebase:firebase-auth-interop:20.0.0" to "LicenseRef-Android-SDK-License",
    "com.google.firebase:firebase-auth:25.0.0" to "LicenseRef-Android-SDK-License",
    "com.google.mlkit:common:18.11.0" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.mlkit:text-recognition-bundled-common:17.0.0" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.mlkit:text-recognition-devanagari:16.0.1" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.mlkit:vision-common:17.3.0" to "LicenseRef-ML-Kit-Terms-of-Service",
    "com.google.mlkit:vision-interfaces:16.3.0" to "LicenseRef-ML-Kit-Terms-of-Service",
)

fun PackageRule.LicenseRule.isApprovedBinaryOnly() =
    object : RuleMatcher {
        override val description = "isApprovedBinaryOnly($license)"

        override fun matches() = binaryOnlyAllowlist[pkg.metadata.id.toCoordinates()] == license.toString()
    }

fun RuleSet.unhandledLicenseRule() = packageRule("UNHANDLED_LICENSE") {
    require {
        -isExcluded()
    }

    licenseRule("UNHANDLED_LICENSE", LicenseView.CONCLUDED_OR_DECLARED_AND_DETECTED) {
        require {
            -isExcluded()
            -isCiOnlyGitHubAction()
            -isHandled()
            -isApprovedBinaryOnly()
        }

        error(
            "The license $license is currently not covered by policy rules. " +
                    "The license was ${licenseSource.name.lowercase()} in package " +
                    "${pkg.metadata.id.toCoordinates()}.",
            howToFixDefault()
        )
    }
}

fun RuleSet.unmappedDeclaredLicenseRule() = packageRule("UNMAPPED_DECLARED_LICENSE") {
    require {
        -isExcluded()
    }

    resolvedLicenseInfo.licenseInfo.declaredLicenseInfo.processed.unmapped.forEach { unmappedLicense ->
        warning(
            "The declared license '$unmappedLicense' could not be mapped to a valid license or parsed as an SPDX " +
                    "expression. The license was found in package ${pkg.metadata.id.toCoordinates()}.",
            howToFixDefault()
        )
    }
}

fun RuleSet.copyleftInSourceRule() = packageRule("COPYLEFT_IN_SOURCE") {
    require {
        -isExcluded()
    }

    licenseRule("COPYLEFT_IN_SOURCE", LicenseView.CONCLUDED_OR_DECLARED_AND_DETECTED) {
        require {
            -isExcluded()
            -isCiOnlyGitHubAction()
            +isCopyleft()
        }

        val message = if (licenseSource == LicenseSource.DETECTED) {
            "The ScanCode copyleft categorized license $license was ${licenseSource.name.lowercase()} " +
                    "in package ${pkg.metadata.id.toCoordinates()}."
        } else {
            "The package ${pkg.metadata.id.toCoordinates()} has the ${licenseSource.name.lowercase()} ScanCode copyleft " +
                    "catalogized license $license."
        }

        error(message, howToFixDefault())
    }
}

fun RuleSet.copyleftInSourceLimitedRule() = packageRule("COPYLEFT_LIMITED_IN_SOURCE") {
    require {
        -isExcluded()
    }

    licenseRule("COPYLEFT_LIMITED_IN_SOURCE", LicenseView.CONCLUDED_OR_DECLARED_OR_DETECTED) {
        require {
            -isExcluded()
            -isCiOnlyGitHubAction()
            +isCopyleftLimited()
        }

        val licenseSourceName = licenseSource.name.lowercase()
        val message = if (licenseSource == LicenseSource.DETECTED) {
            "The ScanCode copyleft-limited categorized license $license was $licenseSourceName in package " +
                    "${pkg.metadata.id.toCoordinates()}."
        } else {
            "The package ${pkg.metadata.id.toCoordinates()} has the $licenseSourceName ScanCode copyleft-limited " +
                    "categorized license $license."
        }

        error(message, howToFixDefault())
    }
}

fun RuleSet.dependencyInProjectSourceRule() = projectSourceRule("DEPENDENCY_IN_PROJECT_SOURCE_RULE") {
    val denyDirPatterns = listOf(
        "**/node_modules" to setOf("NPM", "Yarn", "PNPM"),
        "**/vendor" to setOf("GoMod")
    )

    denyDirPatterns.forEach { (pattern, packageManagers) ->
        val offendingDirs = projectSourceFindDirectories(pattern)

        if (offendingDirs.isNotEmpty()) {
            issue(
                Severity.ERROR,
                "The directories ${offendingDirs.joinToString()} belong to the package manager(s) " +
                        "${packageManagers.joinToString()} and must not be committed.",
                "Please delete the directories: ${offendingDirs.joinToString()}."
            )
        }
    }
}

fun RuleSet.vulnerabilityInPackageRule() = packageRule("VULNERABILITY_IN_PACKAGE") {
    require {
        -isExcluded()
        +hasVulnerability()
    }

    issue(
        Severity.WARNING,
        "The package ${pkg.metadata.id.toCoordinates()} has a vulnerability",
        howToFixDefault()
    )
}

fun RuleSet.highSeverityVulnerabilityInPackageRule() = packageRule("HIGH_SEVERITY_VULNERABILITY_IN_PACKAGE") {
    val scoreThreshold = 5.0f
    val scoringSystem = "CVSS:3.1"

    require {
        -isExcluded()
        +hasVulnerability(scoreThreshold, scoringSystem)
    }

    issue(
        Severity.ERROR,
        "The package ${pkg.metadata.id.toCoordinates()} has a vulnerability with $scoringSystem severity > " +
            "$scoreThreshold.",
        howToFixDefault()
    )
}

fun RuleSet.copyleftInDependencyRule() = dependencyRule("COPYLEFT_IN_DEPENDENCY") {
    licenseRule("COPYLEFT_IN_DEPENDENCY", LicenseView.CONCLUDED_OR_DECLARED_OR_DETECTED) {
        require {
            +isCopyleft()
        }

        issue(
            Severity.ERROR,
            "The project ${project.id.toCoordinates()} has a dependency licensed under the ScanCode " +
                    "copyleft categorized license $license.",
            howToFixDefault()
        )
    }
}

fun RuleSet.copyleftLimitedInDependencyRule() = dependencyRule("COPYLEFT_LIMITED_IN_DEPENDENCY_RULE") {
    require {
        +isAtTreeLevel(0)
        +isStaticallyLinked()
    }

    licenseRule("COPYLEFT_LIMITED_IN_DEPENDENCY_RULE", LicenseView.CONCLUDED_OR_DECLARED_OR_DETECTED) {
        require {
            +isCopyleftLimited()
        }

        issue(
            Severity.WARNING,
            "The project ${project.id.toCoordinates()} has a statically linked direct dependency licensed " +
                    "under the ScanCode copyleft-left categorized license $license.",
            howToFixDefault()
        )
    }
}

fun RuleSet.deprecatedScopeExcludeReasonInOrtYmlRule() = ortResultRule("DEPRECATED_SCOPE_EXCLUDE_REASON_IN_ORT_YML") {
    val reasons = ortResult.repository.config.excludes.scopes.mapTo(mutableSetOf()) { it.reason }

    @Suppress("DEPRECATION")
    val deprecatedReasons = setOf(ScopeExcludeReason.TEST_TOOL_OF)

    reasons.intersect(deprecatedReasons).forEach { offendingReason ->
        warning(
            "The repository configuration is using the deprecated scope exclude reason '$offendingReason'.",
            "Please use only non-deprecated scope exclude reasons, see " +
                    "https://github.com/oss-review-toolkit/ort/blob/main/model/src/main/" +
                    "kotlin/config/ScopeExcludeReason.kt."
        )
    }
}

fun RuleSet.missingCiConfigurationRule() = projectSourceRule("MISSING_CI_CONFIGURATION") {
    require {
        -AnyOf(
            projectSourceHasFile(
                ".appveyor.yml",
                ".bitbucket-pipelines.yml",
                ".gitlab-ci.yml",
                ".travis.yml"
            ),
            projectSourceHasDirectory(
                ".circleci",
                ".github/workflows"
            )
        )
    }

    error(
        message = "This project does not have any known CI configuration files.",
        howToFix = "Please setup a CI. If you already have setup a CI and the error persists, please contact support."
    )
}

fun RuleSet.missingContributingFileRule() = projectSourceRule("MISSING_CONTRIBUTING_FILE") {
    require {
        -projectSourceHasFile("CONTRIBUTING.md")
    }

    error("The project's code repository does not contain the file 'CONTRIBUTING.md'.")
}

fun RuleSet.missingReadmeFileRule() = projectSourceRule("MISSING_README_FILE") {
    require {
        -projectSourceHasFile("README.md")
    }

    error("The project's code repository does not contain the file 'README.md'.")
}

fun RuleSet.missingReadmeFileLicenseSectionRule() = projectSourceRule("MISSING_README_FILE_LICENSE_SECTION") {
    require {
        +projectSourceHasFile("README.md")
        -projectSourceHasFileWithContent(".*^#{1,2} License$.*", "README.md")
    }

    error(
        message = "The file 'README.md' is missing a \"License\" section.",
        howToFix = "Please add a \"License\" section to the file 'README.md'."
    )
}

fun RuleSet.wrongLicenseInLicenseFileRule() = projectSourceRule("WRONG_LICENSE_IN_LICENSE_FILE_RULE") {
    require {
        +projectSourceHasFile("LICENSE")
    }

    val allowedRootLicenses = setOf("Apache-2.0", "MIT")
    val detectedRootLicenses = projectSourceGetDetectedLicensesByFilePath("LICENSE").values.flatten().toSet()
    val wrongLicenses = detectedRootLicenses - allowedRootLicenses

    if (wrongLicenses.isNotEmpty()) {
        error(
            message = "The file 'LICENSE' contains the following disallowed licenses ${wrongLicenses.joinToString()}.",
            howToFix = "Please use only the following allowed licenses: ${allowedRootLicenses.joinToString()}."
        )
    } else if (detectedRootLicenses.isEmpty()) {
        error(
            message = "The file 'LICENSE' does not contain any license which is not allowed.",
            howToFix = "Please use one of the following allowed licenses: ${allowedRootLicenses.joinToString()}."
        )
    }
}

val ruleSet = ruleSet(ortResult, licenseInfoResolver, resolutionProvider) {
    unhandledLicenseRule()
    unmappedDeclaredLicenseRule()
    copyleftInSourceRule()
    copyleftInSourceLimitedRule()
    vulnerabilityInPackageRule()
    highSeverityVulnerabilityInPackageRule()

    copyleftInDependencyRule()
    copyleftLimitedInDependencyRule()

    deprecatedScopeExcludeReasonInOrtYmlRule()

    dependencyInProjectSourceRule()
    missingCiConfigurationRule()
    missingContributingFileRule()
    missingReadmeFileRule()
    missingReadmeFileLicenseSectionRule()
    wrongLicenseInLicenseFileRule()
}

ruleViolations += ruleSet.violations
