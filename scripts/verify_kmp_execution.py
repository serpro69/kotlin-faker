"""Require fresh production common-test execution for each opted-in module (Python 3.9+)."""

import argparse
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET


TARGETS = {
    "jvm": ("jvmTest", "jvmMaxJdkTest"),
    "js": ("jsNodeTest", "jsBrowserTest"),
    "ios": ("iosSimulatorArm64Test",),
    "coverage": ("jvmTest", "jvmMaxJdkTest"),
}

# A partial XML report must not pass just because an unrelated common case ran.
REQUIRED_CORE_CASES = {
    "io.github.serpro69.kfaker.CommonFakerTest": (
        "everyProviderPropertyDrawsFromTheOwnerStream",
        "providersAreCreatedOnceWithoutDrawing",
        "constructorsAndDslApplyTheSameConfiguration",
        "uniqueValuesBelongToOneFaker",
    ),
    "io.github.serpro69.kfaker.provider.ComposedProvidersTest": (
        "emiratesCodeWorksForNamedAndSampledLookups",
        "addressTemplatesExpandNamesBeforeDigits",
        "addressFieldsAndNumericPostcodesFollowSeedOrder",
        "regionalPostcodeUsesPortablePatternAndLocalCountry",
        "swissPhonesCombineRegionalFormatsWithFrenchAndEnglishFields",
        "moneyUsesFallbackCurrencyAndDrawsOnlyRequestedDecimals",
        "generatedAndSuppliedEmailNamesShareTheOwnerStream",
        "uniqueInternetRetainsTheSuppliedNameProvider",
        "domainLabelsAndUserAgentKeysUsePortableTextRules",
        "networkAddressesUseTheSameSeededStream",
        "publicAddressesSkipPrivateCandidates",
        "publicAddressesRetryTheZeroPrefixOnTheOwnerStream",
        "publicAddressesAcceptTheLastCandidate",
        "publicAddressExhaustionLeavesTheNextCandidateForReuse",
        "personAndRandomProviderShareTheOwnerStream",
    ),
    "io.github.serpro69.kfaker.provider.CommonProvidersTest": (
        "nameTemplatesResolveNestedNamesInOrder",
        "dictionaryProvidersShareOneOwnerStream",
        "filesKeepNestedMimeTypeKeys",
        "measurementKeepsMetricAndCustomaryKeysDistinct",
        "sourceLoadsItsDictionaryWithoutDrawing",
        "templatesAndRegexShareDrawsAndUniquenessKeys",
        "invalidPatternsAndOptionsLeaveTheStreamIntact",
        "hashStringsHaveLowercaseHexDigitsAndExpectedWidths",
    ),
    "io.github.serpro69.kfaker.CommonRuntimeTest": (
        "eachOwnerSharesOneStreamAcrossServicesAndProviders",
        "snapshotOrderAndMutationAreIndependentOfResolution",
        "cachedSiblingLoadsLeaveTheNextDictionaryAndPrimitiveDrawsIntact",
        "rawValuesAndProviderKeysUseTheSameResolver",
        "localAndGlobalHistoriesRespectOwnerKeyAndView",
        "predicateRejectionsDoNotReserveEnumEntries",
        "interfaceDefaultsUseTheOwnerLocaleAndCurrentTime",
        "randomProviderDelegatesEveryOverloadInStreamOrder",
    ),
    "io.github.serpro69.kfaker.runtime.LocaleStringTest": (
        "allBundledLocalesResolveAndAcceptUnderscores",
        "exactTagsAliasesAndScriptParentsPrecedeLanguageFallback",
        "everyOptionCombinationPreservesCodePointOrderAndOmitsStringElements",
        "supplementaryRangesKeepWholePairsAndRepeatedIndexEntries",
        "rootOptionsAndInvalidSelectionsHaveExplicitDrawCounts",
        "fixedAndRangedStringsAdvanceOneSeededStream",
    ),
    "io.github.serpro69.kfaker.DateGenerationTest": (
        "birthDateAndTimestampsFollowOneSeededStream",
        "birthdayWindowsIncludeEveryEligibleDayExactlyOnce",
        "ageBoundsFailBeforeDrawingAndDefaultToUtcToday",
        "fractionalBoundsAndStrictReferencesWorkAcrossTheEpoch",
        "closedBoundsAndDefaultFutureHorizonIncludeTheLastSecond",
        "emptyTimestampIntervalsNeverAdvanceTheStream",
        "extremeReferencesCannotWrapOrSaturateIntoTheExcludedEndpoint",
        "timestampTextKeepsIsoExclusionKeysAndDistinctExtremes",
    ),
    "io.github.serpro69.kfaker.runtime.RandomUtilitiesTest": (
        "uuidUsesSixteenBytesInOrderWithOnlyVersionAndVariantReplaced",
        "rangedSlicesDrawSizeThenStartThenShuffleTheWholeInput",
        "slicesRespectInputOrderViewsAndInclusiveEndpoints",
        "unavailableSlicesFailBeforeBoundaryOrShuffleDraws",
    ),
    "io.github.serpro69.kfaker.helper.InternetUtilitiesTest": (
        "macPrefixesUseOneBoundedDrawPerMissingByte",
        "invalidMacPrefixesFailBeforeAnyDraw",
        "domainLabelsUseExplicitMappingsAndAsciiWordCharacters",
        "generatedEmailNamesFoldOnlyAsciiAndSuppliedNamesSkipGeneration",
        "userAgentKeysPreserveExistingCaseAliases",
    ),
    "io.github.serpro69.kfaker.CommonFakerConfigTest": (
        "builderDefaultsAndChangesAreSnapshottedAtBuildTime",
        "dslAndFluentBuilderKeepSeededOwnersIndependent",
    ),
    "io.github.serpro69.kfaker.regex.PortableRegexTest": (
        "seededRegexResultsMatchIndependentReference",
        "supportedGrammarProducesIndependentRegexMatches",
        "parsingAndLiteralNodesDoNotConsumeRandomness",
        "choicesRepetitionAndClassOrderHaveSpecifiedConsumption",
        "everyShorthandIndexUsesTheDocumentedAlphabet",
        "regexOverloadRejectsOptionsBeforeDrawing",
        "repetitionAndAlphabetBoundsAreInclusive",
        "unsupportedOrMalformedPatternsFailBeforeAnyDraw",
        "parserAndOutputLimitsFailBeforeAnyDraw",
    ),
    "io.github.serpro69.kfaker.regex.RegexCorpusTest": (
        "everyBundledRegexPatternIsClassifiedAndGeneratesMatchingValues",
        "placeholdersCannotChangeTheGrammarAfterSampling",
        "cryptographyLengthsAndPreprocessingLiteralsArePreserved",
    ),
    "io.github.serpro69.kfaker.runtime.StringTemplatesTest": (
        "templatesAndRegexAdvanceOneSeededStream",
        "templatePreprocessingUsesOnlyRequestedDraws",
    ),
    "io.github.serpro69.kfaker.provider.unique.UniquenessTest": (
        "localViewSharesClearsButLeavesOrdinaryCallsAlone",
        "globalHistoryIsPartitionedByOwnerProviderAndKey",
        "disabledProvidersIgnoreExclusionsUntilEnabled",
        "exclusionsAndResetScopesRemainDistinct",
        "everyRejectionConsumesTheSameBoundedBudget",
        "seededExclusionConsumesExactlyTheRejectedAndAcceptedDraws",
        "retryFailuresRetainTheirCauses",
    ),
    "io.github.serpro69.kfaker.runtime.GenerationContractsTest": (
        "configurationRetainsExplicitLocaleAndSeed",
        "resourceContractPreservesSourceAndCategoryIdentity",
        "randomContractAcceptsAnIndependentCommonImplementation",
    ),
    "io.github.serpro69.kfaker.random.RandomSamplingTest": (
        "kotlinRandomBridgePreservesBitByteAndExclusiveBoundContracts",
        "rawSeededWordsMatchIndependentReference",
        "mixedOperationsMatchIndependentReference",
        "rejectionUsesUnsignedThresholdAndConsumesEveryRejectedWord",
        "signedRangesIncludeEndpointsWithoutOverflow",
        "unitAndPowerOfTwoBoundsStillConsumeOneWord",
        "scalarBitConversionsHaveExactEndpoints",
        "bytesAreLittleEndianAndDiscardUnusedWordSuffixes",
        "shuffleUsesDescendingFisherYatesAndPreservesInput",
        "invalidArgumentsFailBeforeConsumingRandomness",
        "seededSamplingSatisfiesRangeAndPermutationInvariants",
        "sameSeedInstancesKeepIndependentState",
    ),
    "io.github.serpro69.kfaker.runtime.PrimitiveOperationsTest": (
        "seedsRestartWhileInjectedSourcesAdvanceInCallOrder",
        "inclusiveRangesAndChoicesFollowTheReferenceStream",
        "warmingSiblingViewsDoesNotAdvanceTheSeededStream",
    ),
    "io.github.serpro69.kfaker.dictionary.DictionaryResolverTest": (
        "embeddedPayloadIsCompleteAndDecodesByProjection",
        "exactBaseAndEnglishOverlayInOrder",
        "thirdLevelFallbackPreservesUnchangedLeavesAndReplacesArrays",
        "siblingLoadOrderAndWarmCachesDoNotChangeDraws",
        "nestedReferencesUseTheirOwnCategoryAndPreserveLiteralText",
        "phoneAliasesCellAndSymbolsKeepTheirFallbackRules",
        "mapSamplingAndRenderingUseSortedKeys",
        "missingAndMalformedLookupsFailExplicitly",
    ),
}


def common_test_cases(directory: Path) -> dict:
    """Map each top-level common test class to the @Test functions declared after it."""
    suites = {}
    for source in (directory / "src/commonTest/kotlin").rglob("*.kt"):
        text = source.read_text()
        package = re.search(r"(?m)^package\s+([\w.]+)", text)
        suite = None
        for name, method in re.findall(r"(?m)^class\s+(\w+)|@Test\s+fun\s+(\w+)", text):
            if name:
                suite = f"{package.group(1)}.{name}" if package else name
            else:
                suites.setdefault(suite, []).append(method)
    return suites


def common_test_classes(directory: Path) -> set[str]:
    """Find the ordinary kotlin.test classes used by the repository's common suites."""
    classes = set()
    for source in (directory / "src/commonTest/kotlin").rglob("*.kt"):
        text = source.read_text()
        if not re.search(r"@Test\b", text):
            continue
        package = re.search(r"(?m)^package\s+([\w.]+)", text)
        prefix = package.group(1) + "." if package else ""
        classes.update(prefix + name for name in re.findall(r"\bclass\s+(\w+)", text))
    return classes


def verify(root: Path, target: str) -> None:
    evidence = root / "build/kmp-evidence"
    modules = json.loads((evidence / "modules.json").read_text())
    if not modules or not any(module["path"] == ":kotlin-faker" for module in modules):
        raise ValueError("Production core is missing from the portable-module plan")
    executed = set((evidence / "tasks.log").read_text().splitlines())
    for module in modules:
        directory = root / module["directory"]
        classes = common_test_classes(directory)
        if not classes:
            raise ValueError(f"{module['path']}: no common test classes")
        required = list(TARGETS[target])
        if target == "ios":
            required += ["linkDebugTestIosArm64", "compileCommonMainKotlinMetadata"]
        if target == "coverage":
            required += ["koverXmlReport", "verifyCommonCoverage"]
        for task in required:
            task_path = f"{module['path']}:{task}"
            if f"> Task {task_path}" not in executed:
                raise ValueError(f"{task_path}: did not execute (skipped/cached/missing)")
        for task in TARGETS[target]:
            cases = [case for path in (directory / "build/test-results" / task).glob("TEST-*.xml")
                     for case in ET.parse(path).iter("testcase")
                     if case.attrib.get("classname") in classes]
            if not cases:
                raise ValueError(f"{module['path']}:{task}: no executed common tests")
            bad = [case.attrib["name"] for case in cases
                   if any(case.find(status) is not None for status in ("skipped", "failure", "error"))]
            if bad:
                raise ValueError(f"{module['path']}:{task}: unsuccessful common tests: {bad}")
            # Core pins its reviewed cases. Domain modules require every case found in their sources.
            suites = REQUIRED_CORE_CASES if module["path"] == ":kotlin-faker" else common_test_cases(directory)
            # JVM adds () and each runner appends its own [target] suffix.
            for suite, methods in suites.items():
                names = [case.attrib["name"].split("[", 1)[0].removesuffix("()")
                         for case in cases if case.attrib["classname"] == suite]
                for name in methods:
                    count = names.count(name)
                    if count != 1:
                        raise ValueError(f"{module['path']}:{task}: expected {name} once, found {count}")
            print(f"{module['path']}:{task}: {len(cases)} executed common cases")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("target", choices=TARGETS)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    arguments = parser.parse_args()
    verify(arguments.root, arguments.target)
