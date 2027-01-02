# Tasks: Kotlin Multiplatform support

> Design: [design.md](design.md)
> Implementation: [implementation.md](implementation.md)
> Verification: [verification.md](verification.md)
> Review remediation: [review-remediation.md](review-remediation.md)
> Issue: [#226](https://github.com/serpro69/kotlin-faker/issues/226)
> Status: in-progress
> Created: 2026-11-23
> Feature base: 9a3844298b58c45d60e01d39cc72694163fcbdd1
> Release: next major
> Not Doing: desktop Native/Wasm, portable class construction/images, locale splitting, remote dictionaries, full regex parity, npm/Swift SDKs, new concurrency/crypto guarantees, cross-release seeded stability

Tasks 1–4 plus Task 25 are the mechanism-only feasibility milestone. Task 26 adopts the production toolchain/targets and Task 31 enforces CI/coverage/publication controls before extraction. Task 30 closes common runtime/base declarations; Tasks 27/28 close core providers; Task 13 exposes the facade and Task 29 validates its publications. New task IDs preserve the old review references and are placed in dependency order.

Tasks 1–16 and 25–31 are complete. Tasks 17–19 are next and can run in parallel. Required target checks, coverage and publication guards are in place. Size exemptions cover identical moves/registrations only, not new algorithms, generators, decoders, conventions or test families. The former exclusion-engine blocker is retired: Kotlin Regex remains, with equivalent caller-pattern behavior required for seeded equality. Dependencies below are technical prerequisites; shared wrapper-file edits need coordination without creating arbitrary correctness edges.

Target checks follow the design's explicit matrix: run JVM, browser, Node and the declared iOS simulator cases; compile/link the iOS device consumer. Do not treat a skipped or compile-only task as execution evidence.

## Task 1: Inventory inputs, test execution and consumer compatibility

- **Status:** done
- **Depends on:** —
- **Size:** M
- **Can run in parallel with:** —
- **Strategy:** Risk-First
- **Docs:** [implementation.md#task-1](implementation.md#task-1)

### Subtasks

- [x] 1.1 Inventory dictionary shapes, fallback cases, post-preprocessing regex inputs, locale acceptance, Java APIs and legacy resource consumers; record findings in `feasibility.md`.
- [x] 1.2 Select and verify the producer Kotlin/Gradle/Xcode/library tuple and explicit JVM/KMP minimum consumer Kotlin/stdlib floors; record upgrade impact and language/API settings.
- [x] 1.3 Initialize the minimal probe harness with kotlin.test common tests, JVM JUnit 5 integration and JS/Native runners; keep existing Kotest specs in jvmTest, without a new multiplatform Kotest/KSP runner.
- [x] 1.4 Record the compile/runtime matrix and exact task/runner names; prove common test discovery in each execution environment and device compilation/linking, inspect coverage instrumentation and record unavailable checks.

### Execution context

- **2026-11-23 — observed:** Started from clean revision `9a3844298b58c45d60e01d39cc72694163fcbdd1`. Scope is the standalone `test/fixtures/kmp-feasibility/` harness and input/toolchain evidence; production sources, versions and release configuration remain unchanged. Later mechanism and migration tasks remain pending.
- **2026-11-23 — explicitly accepted:** The user selected an existing GitHub Actions runner for Apple execution because the local host is Linux. Prepare an isolated feasibility branch/workflow to obtain actual simulator and device-link evidence.
- **2026-11-23 — observed:** Source inspection found no JaCoCo/Kover configuration or measured coverage gate. Task 1 will select and document measurement for Task 31; existing test success cannot establish 100% coverage.
- **2026-11-23 — observed:** [feasibility.md](feasibility.md) records the completed full-corpus inventory and two existing YAML Boolean coercions. Their explicit disposition belongs to Task 2; no source values were silently fixed or removed.
- **2026-11-23 — observed:** Local JVM/Node probes pass with producer Kotlin 2.3.21 and provisional consumer floor 2.3.20. The 2.2.21 attempt failed and is retained as evidence. Stdlib resolves to 2.3.20 for the lower compiler. Hosted run [45205602246](https://github.com/serpro69/kotlin-faker/actions/runs/45205602246) completed successfully: all five jobs passed, with 27 test cases across nine runtime/compiler configurations plus device linking for both compilers.
- **2026-11-23 — observed:** Isolated source reviewer inspected all nine changed files through `61c720914`, reported no source defect and withheld acceptance pending Apple evidence and the explicit stdlib declaration. The latter is now documented. External Claude review failed authentication before source inspection; no external-review coverage is claimed.
- **2026-11-23 — observed:** Producer Apple job 137800354997 remained unassigned while all other jobs passed. After confirming no job was running, cancelled the queued run and rescheduled that job alone. Successor 137808660696 passed in attempt 2; earlier successful jobs/reports are retained. No test failure was retried.
- **2026-11-23 — complete:** Final isolated reviewer approved Task 1 after inspecting both Apple XML reports, linking logs and documentation amendments; no findings or evidence requests remain. All four subtasks are complete. Kover JVM measurement is selected for installation in Task 31; production plugin adoption and published-artifact consumer checks remain assigned to Tasks 26 and 4/29/21 respectively. This completes only Task 1, not the mechanism feasibility milestone or a release.

## Task 2: Prove the full embedded payload and lazy decoding

- **Status:** done
- **Depends on:** Task 1
- **Size:** M
- **Can run in parallel with:** Task 25
- **Strategy:** Risk-First
- **Docs:** [implementation.md#task-2](implementation.md#task-2)

### Subtasks

- [x] 2.1 Resolve anchors and split locale-wide inputs into source/category projections with an overlay manifest; implement bounded suppliers and a minimal lazy accessor.
- [x] 2.2 Keep providers, expressions, uniqueness and random generators out of this payload task.
- [x] 2.3 Verify every source value survives projection; compile/access the full payload on all targets and prove one category lookup does not parse unrelated categories of a locale-wide file.
- [x] 2.4 Record generated-source/artifact sizes, decoded-category counts and compilation costs in `feasibility.md`.

### Execution context

- **2026-11-23 — observed:** Started from clean `ae5373ab90129e0c8ddb5d5660b71ca4e931f7cf` on `feat/kmp_support`. Task 1 is complete. Scope is the existing standalone harness, its CI checks and evidence; no production provider/resolver/RNG or publication code is introduced.
- **2026-11-23 — selected:** Preserve the current SnakeYAML/Jackson conversion in this probe, including the `no.yml` parsed root key `false` and the Spanish Boolean scalar. Retain logical file locale separately in the manifest and prove exact document reconstruction; do not edit YAML or silently coerce values. Task 5 must explicitly decide any behavior correction before resolver integration.
- **2026-11-23 — approach:** Two ordered slices keep the work bounded: (1) generator, manifest/accessor and build wiring; (2) full-source/shared tests, workflow measurements and evidence. Generate bounded string suppliers under build outputs, with independent source/category decoding and explicit locale/source overlay metadata.
- **2026-11-23 — observed:** [Run 45214931092](https://github.com/serpro69/kotlin-faker/actions/runs/45214931092) passed all five jobs at `b9942303b`, with 75 non-skipped cases and both iOS device links. JVM reconstruction covers all 326 original documents; every target checks all 666 compiled projections against pre-compilation lengths/fingerprints and round-trips them. Generation is reproducible across hosts. [Measured sizes/costs](feasibility.md#hosted-verification-and-measured-costs) include accounting limits and decoded counts.
- **2026-11-23 — complete:** The external P2 fidelity-test gap was corrected using test-only expectations; P3 source-kind semantics and map-order follow-up were clarified. Task 5/15 carry direct links. Both independent reviewers approved scoped Task 2 after final evidence review, with no remaining acceptance blocker. Optional naming/timing notes, review coverage limits and future harness-owner actions are recorded in feasibility.md. This completes the payload feasibility task, not the remaining RNG/regex/publication milestone or PR merge readiness.
- **2026-11-23 — separate inherited failure:** The repository-wide macOS commerce integration test rejected literal `Lime #5`; the dictionary/provider/helper are unchanged from the Task 2 base. [Evidence and concrete remediation](feasibility.md#separate-inherited-repository-check-failure) are assigned to Task 15 / PR maintainer. The full PR check gate is failed; the five isolated payload jobs all passed. This unrelated assertion is not retried or weakened within Task 2.

## Task 25: Prove seeded generation and sampling independently

- **Status:** done
- **Depends on:** Task 1
- **Size:** M
- **Can run in parallel with:** Task 2
- **Strategy:** Risk-First
- **Docs:** [implementation.md#task-25](implementation.md#task-25)

### Subtasks

- [x] 25.1 Implement the candidate raw seeded stream and explicit bounded-number/byte/float/shuffle operations in the minimal harness.
- [x] 25.2 Specify seed mapping, overflow/bit rules, consumption order and independent reference vectors without provider or payload logic.
- [x] 25.3 Execute mixed-operation, boundary and rejection cases on JVM, JS and iOS.
- [x] 25.4 Record the sampling specification and evidence in `feasibility.md`; raw RNG agreement alone does not complete the task.

### Execution context

- **2026-11-23 — observed:** Started from clean `ab013f348532ce6a088fc2144aef0daa724f5ee8` on `feat/kmp_support`. Tasks 1/2 are complete. This task changes only the standalone mechanism harness, its existing target workflow and evidence; production random/provider behavior remains at the baseline.
- **2026-11-23 — approach:** Implement separate SplitMix64 and sampling components, with signed seed bit preservation, unsigned modulo-2^64 arithmetic, rejection-based bounds, fixed float/byte consumption and descending Fisher–Yates. Use independent arbitrary-precision reference vectors and scripted-word boundary tests. Reuse the Task 1/2 hosted matrix for Apple execution; local Linux cannot execute iOS. No new runtime dependency or production API is introduced.
- **2026-11-23 — execution slices:** Keep mechanism/reference/tests (four substantive files) separate from coverage/workflow wiring (two files) and documentation. The isolated fixture uses Gradle's built-in JaCoCo plugin with verified stable 0.8.16 for the two handwritten random classes; this does not install or alter Task 31's production Kover gate.
- **2026-11-23 — observed:** First capture `5f879df3-d86c-47ae-8809-a7ffcf68e483` passed 20 JVM tests and failed one of 19 Node tests: Kotlin/JS emitted the expected Float literal as `0.99999994`, whereas the sampler returned exact `1 - 2^-24`. Corrected the endpoint test to compare IEEE bits and the exact Double value; no sampler or valid assertion was weakened. All six mixed-operation reference vectors passed in that run.
- **2026-11-23 — explicitly accepted:** After initially requesting local commits only, the user explicitly authorized pushing to test iOS in CI (“you can push to test iOS in CI, that's fine”). This supersedes the earlier no-push instruction. Push the Task 25 candidate to the existing feature branch and run the prepared hosted matrix; no merge or release is authorized.
- **2026-11-23 — complete:** [Run 45223240006](https://github.com/serpro69/kotlin-faker/actions/runs/45223240006) passed all five jobs at `15f72144f61898aeb680161b40167035550e4800`: 174 executed cases across nine runtime/compiler configurations, including all 99 random-test executions, both device links and 100% measured JVM line/branch coverage. Both independent reviewers accepted the final source/evidence with no open findings or evidence requests. Review receipt/attribution limits are recorded in feasibility.md. This completes Task 25 only; Task 3 may now start, while production migration/publication and the inherited commerce assertion remain separately scoped.

## Task 3: Prove the portable regex generation grammar

- **Status:** done
- **Depends on:** Tasks 1, 25
- **Size:** M
- **Can run in parallel with:** Task 2
- **Strategy:** Risk-First
- **Docs:** [implementation.md#task-3](implementation.md#task-3)

### Subtasks

- [x] 3.1 Use the actual post-preprocessing corpus and proven seeded stream to specify/implement the candidate regex parser and generator.
- [x] 3.2 Do not add address fallback, book providers or uniqueness; those are production behavior.
- [x] 3.3 Classify/support every bundled generation pattern and reject unsupported syntax before consuming randomness.
- [x] 3.4 Run semantic matching invariants and equal seeded generation cases on all targets; record unresolved constructs as feasibility blockers.

### Execution context

- **2026-11-23 — observed:** Started from clean `121a30e1c` after Task 25's completed target matrix and independent reviews. User explicitly requested this one additional task and then a stop. Scope remains the standalone harness, its corpus tests, coverage/workflow wiring and evidence; production preprocessing/provider behavior is unchanged.
- **2026-11-23 — observed:** Task 1 inventory has 122,923 occurrences / 122,872 distinct patterns: 312 distinct syntax patterns and 122,560 distinct literals. The four existing FakerService regex regressions add anchors, dot, `\S`, `*` and `+`; cryptography adds six fixed hexadecimal lengths. Slashes and finance `L` are literal input characters, as recorded in the inventory.
- **2026-11-23 — approach:** First implement the bounded parser/AST and generator with focused semantic/seeded tests and an offline reference script (four substantive files). Then add common full-corpus and JVM inventory-comparison tests plus build/workflow wiring (four files). Reuse Task 2's embedded projections for test inputs and Task 25's sampler for generation; introduce no provider, resolver or new runtime dependency.
- **2026-11-23 — observed:** Focused JVM grammar checks passed (`067e1ea0-ed27-48b0-802b-c452385fb3b8`). The first full run (`49fec876-d7e4-4eaf-82a3-9f07be699b8b`) passed all 30 JVM tests and the full Node corpus, but Node's matcher rejected `a` for `(|a)()`. Inspection of the compiled Kotlin 2.3.21 JS stdlib showed `matches` checks the first unanchored `RegExp.exec` match's extent. The independent matcher now wraps the entire pattern in explicit anchors, requiring backtracking to a complete match. Generator behavior and the empty-alternative requirement are unchanged; both targets already produced corpus fingerprint `61af7582c14d505d`.
- **2026-11-23 — observed:** Final local capture `70fc55c9-6b10-483c-a32e-951010f9139d` passed 30 JVM, 28 Node and 28 browser cases plus both coverage gates. Regex measurement is 165/165 lines, 197/197 branches, 1,444/1,444 instructions; random measurement remains 46/46 lines and 32/32 branches. The parser also rejects excessive expansion work from nested empty repetitions before any draw. Hosted matrix and independent review remain pending.
- **2026-11-23 — observed:** [Run 45228848073](https://github.com/serpro69/kotlin-faker/actions/runs/45228848073) passed all five jobs at `95f89b358e930d1f918f01cc876eac0ffc773389`, with 258 non-skipped cases across nine configurations, both device links, complete corpus matching/equality and both 100% JVM coverage gates. Downloaded XML and Apple logs confirm the result. Final independent evidence review is pending.
- **2026-11-23 — review corrections:** External P3 feedback led to explicit construct-start diagnostics, reason-specific/isolated limit checks, no-draw verification for every literal, deterministic shorthand endpoint checks and inventory uniqueness assertions. Local correction verification passed all 86 cases plus 100% coverage (regex 168/168 lines, 197/197 branches). The requested construct audit and inherited production-promotion follow-up are recorded in feasibility.md; final corrected-source target checks and review remain pending.
- **2026-11-23 — complete:** Final correction [run 45231592739](https://github.com/serpro69/kotlin-faker/actions/runs/45231592739) passed all five jobs at `d53cfaae56ffd98a265265b7950049e6ac6d2ce6`, with 258 successful cases, both device links and complete measured coverage. The nine common regex cases, strengthened within their existing test methods, ran in all nine configurations. Both independent reviewers approved the corrected source and evidence; no acceptance blocker or evidence request remains. Optional production-promotion test hardening is recorded with Task 8 / Task 31 owners in feasibility.md. Task 3 is complete; stop here per the user's requested scope, leaving Task 4 pending.

## Task 4: Consume one minimal probe artifact and decide feasibility

- **Status:** done
- **Depends on:** Tasks 2, 3, 25
- **Size:** M
- **Can run in parallel with:** —
- **Strategy:** Risk-First
- **Docs:** [implementation.md#task-4](implementation.md#task-4)

### Subtasks

- [x] 4.1 Publish one minimal probe under distinct local-only coordinates, outside root includes/BOM/release aggregation; consume it independently at the declared compiler floors.
- [x] 4.2 Run JVM, JS browser/Node and iOS simulator checks without copying Faker/provider code or emulating the production module graph.
- [x] 4.3 Complete `feasibility.md` with measured payload costs, grammar, seeded specification, toolchain/test tuple and consumer floors.
- [x] 4.4 Resolve genuine mechanism failures before production extraction; reserve production POM/signing/BOM validation for Tasks 29/21/22.

### Execution context

- **2026-11-23 — observed:** Started from clean `ee1434410eb9e482c5a569e0358eb248a205b964` on `feat/kmp_support`. Tasks 2/3/25 and their hosted matrices are complete. Scope is the standalone probe, an independent coordinate consumer, the existing feasibility workflow and evidence; production configuration and mechanisms remain unchanged.
- **2026-11-23 — approach:** First add local publication, a primitive-valued probe boundary and an independent Kotlin 2.3.20 consumer (five substantive files). Then wire hosted verification and evidence. Stage producer Kotlin 2.3.21 artifacts into a file repository; prohibit Maven Local fallback and project substitution. Verify every payload projection, lazy decoding, seeded sampling and regex semantics on JVM 11/21, browser, Node and iOS simulator, with device linking. Record actual transitive stdlib resolution separately from compiler floors.
- **2026-11-23 — authorization:** Reuse the earlier explicit permission recorded under Task 25 to push this feature branch for hosted iOS verification. This authorizes CI execution, not a merge, remote artifact release or production migration.
- **2026-11-23 — observed:** Capture `9310cf13-1217-47a2-88ee-c5c224e1868d` failed common metadata transformation because the Linux staging subset lacked Apple publications. Run that explicit check on macOS against the complete staged repository; Linux still compiles the actual consumer common source for JVM/JS. Final local capture `0497e43f-519a-487a-992b-10bac0201da3` passed all 15 JVM/Node/browser cases and the boundary coverage gate. Hosted minimum-JDK/Apple checks and independent review remain pending.
- **2026-11-23 — observed:** [Run 45241697525](https://github.com/serpro69/kotlin-faker/actions/runs/45241697525) passed all eight jobs at `9b7ba49b42e5f98f2a6ef4245761e4fea4fecd2e`: 283 successful cases, including 25 independent artifact-consumer executions; common metadata compilation and all three device links executed. The published boundary has 17/17 JVM lines covered and no branch instructions. The tested consumer compiler floor is 2.3.20; the published JVM/JS stdlib requirement is 2.3.21. Full measurements and the feasible representation decision are in feasibility.md. Independent final evidence review remains pending.
- **2026-11-23 — complete:** Both independent reviewers approved the final source/evidence and documentation corrections, with no remaining finding or essential evidence request. The reproducible fingerprint command, source of seeded vectors, publication sizes/costs, review limits and inherited dictionary-trigger follow-up are recorded in feasibility.md/README. Task 4 and the mechanism feasibility milestone are complete. Stop after this requested task; Task 26 is next, and production publication/release remain separately gated.

## Task 26: Enable production targets and common tests early

- **Status:** done
- **Depends on:** Task 4
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** The mechanism decision precedes production wiring; every subsequent production slice uses these actual target runners.
- **Docs:** [implementation.md#task-26](implementation.md#task-26)

### Subtasks

- [x] 26.1 Apply the validated tuple to the production catalog/wrapper/plugins and wire reusable portable targets; retain the JVM facade and verify existing JVM checks.
- [x] 26.2 Scope JVM dependencies correctly and install the selected kotlin.test commonTest/JVM JUnit 5 integration while preserving existing JVM Kotest specs.
- [x] 26.3 Define only closed common configuration/resource/random contracts and execute a real production common test on every target; later components may not reference legacy JVM facades.
- [x] 26.4 Verify actual production common test discovery/execution on every target using the selected tuple; Task 31 must enforce those checks before extraction.

### Execution context

- **2026-11-23 — observed:** Started from clean `66d8752afc046f4fd185ae489a6d17130f1a2348` on `feat/kmp_support`, after Task 4's completed mechanism gate. The production baseline uses Kotlin 2.1.21 / Gradle 8.14.3, JVM 11/21 test launchers and compiler JDK 21; core has only JVM sources. Capture `ad033c5f-d95b-4e1b-9f7a-a2c138a5decb` completed core JVM minimum/maximum checks and repository API checks successfully before changes.
- **2026-11-23 — approach:** Bounded slices: validate the producer compiler with existing JVM/API tooling; stabilize the two failing JVM documentation cases; scope JVM dependencies/resources and add the reusable portable convention; add minimal internal common configuration/resource/random contracts, shared discovery tests and hosted execution evidence. Preserve the legacy JVM facade/provider behavior and existing Kotest specs. No resolver, seeded algorithm, provider migration or production publication is part of this task.
- **2026-11-23 — authorization:** Existing permission to push this feature branch for hosted iOS verification remains applicable. Task 26 verifies production targets; required CI/coverage/publication guard enforcement remains Task 31 and must precede extraction.
- **2026-11-23 — observed:** The application Kotlin BOM forced 2.3 metadata into Gradle 8.14.3's embedded build-logic compiler. Temporary compiler/language/frontend overrides exposed further script incompatibilities and were removed. The final correction removes that BOM from buildSrc, retaining Gradle's embedded compiler while using KGP 2.3.21 for production. Configuration succeeds without custom compiler flags (`8093fcb9-28e5-48e7-a52d-a6e34b0c4081`). The API baseline records seven additive synthetic IRandom dispatchers; existing DefaultImpls signatures remain.
- **2026-11-23 — observed:** Verification exposed two inherited probabilistic documentation assertions: PICK_RANDOMLY assumed mixed choices, and clearAll assumed independently sampled batches must overlap. Tests now use explicit choices/replayed draws and stronger exact assertions; production behavior is unchanged. Restoring generated resources specifically to jvmTest preserved all three locale cases lost during initial resource scoping. Node/Yarn downloads needed module-scoped Ivy repositories under the existing PREFER_SETTINGS policy.
- **2026-11-23 — observed:** Capture `3849fb60-4440-407d-aa93-c9d47a5bd4e2` passed core JVM 11/21, Node/browser, common metadata compilation, repository API and formatting checks. Both JVM reports contain 4,423 cases: all 4,415 baseline cases, three common cases and five existing Java cases newly discovered through Jupiter. Each JS runner executed all three common cases. Local coverage from `00bf29bc-de9c-4829-9901-e913824c0b8f` covers all 15 instructions/3 methods/1 line in GenerationConfiguration; the interfaces contain no executable bodies. Hosted production execution, tooling checks and final review remain pending.
- **2026-11-23 — observed:** [Run 45250478318](https://github.com/serpro69/kotlin-faker/actions/runs/45250478318) passed both jobs at `57156de08bd7f8d9fde6d6be6e18293d73b876de`: 16,333 passing cases with zero skips, including 15 common-case executions across JVM 11/21, browser, Node and iOS. Device linking and common metadata compilation executed. Repository-wide JVM/API/formatting checks passed; local core Dokka and six CLI cases also passed. Native-image, signing and publication-readiness claims remain outside Task 26. Final independent evidence review is pending.
- **2026-11-23 — verification corrections:** The separate existing PR run `45250494766` passed API/docs/native-image checks but exposed inherited assertion failures on all three hosts: a shuffled subset may legitimately stay sorted; separately sampled name batches need not overlap after disableAll; `Wagga Wagga` is valid literal data. Fixed the shuffle checks with controlled draws and exact flag-dependent results, disableAll with a repeated draw, and the existing literal exceptions for Wagga Wagga and the previously recorded Lime #5. No production generator or dictionary changed. Capture `30f569e5-ca8b-4509-86cd-840587fd1f0a` passed focused JVM 11/21, travel, JS and formatting checks. External P3 feedback also led to explicit Faker initialization in the Markdown snippets and exclusive Node/Yarn repository routing. Corrected-source hosted checks and review remain pending.
- **2026-11-23 — observed:** Corrected candidate `263938beb6481fce4cd368f559e073cb7869b374` passed [production run 45254467042](https://github.com/serpro69/kotlin-faker/actions/runs/45254467042) (16,333 cases, zero skips) and [the complete PR workflow 45254478142](https://github.com/serpro69/kotlin-faker/actions/runs/45254478142), including all three host checks and native-image smoke tests. The source fixes and documentation clarifications are verified; final evidence-review closure remains pending.
- **2026-11-23 — complete:** Both independent reviewers approved the corrected source and final evidence, with no outstanding finding or essential evidence request. Task 26 is complete; stop after this requested task. Task 31 is next and remains a prerequisite for extraction. The exact literal exception is implemented, while Task 15 still owns deterministic literal/unresolved-placeholder coverage. Review receipt limits and PR synthetic-merge provenance are recorded in feasibility.md; no release or remote publication readiness is claimed.

## Task 31: Enforce target checks, coverage and publication guards

- **Status:** done
- **Depends on:** Task 26
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Production behavior must enter with required target/coverage checks and no incomplete remote-release path.
- **Docs:** [implementation.md#task-31](implementation.md#task-31)

### Subtasks

- [x] 31.1 Add required PR jobs for actual JVM/JS/iOS tests using Task 1 environments; select enabled portable modules as they opt in and require non-empty shared-test evidence.
- [x] 31.2 Install the selected coverage measurement before new production behavior, recording instrumentation limits separately from target behavior.
- [x] 31.3 Guard direct Maven and NMCP uploads, the root publish wrapper and release/tag entry points through Task 24; preserve project-local staging and prevent tagging after a skipped publish.
- [x] 31.4 Test the actual guard configuration with inert upload/tag actions in an isolated build and controlled failing target/coverage cases; dry-run alone is not proof and no real upload/tag is performed.

### Execution context

- **2026-11-23 — observed:** Started from clean `28a2aba03457afad5268cc997b24abf9422ca3d4` on `feat/kmp_support`. Task 26 is complete. The current PR aggregator accepts skipped jobs, production target evidence is a separate push workflow, and Maven file staging inherits dev/snapshot filters. Baseline configuration passed in capture `542d3246-76e6-4d81-b529-72eba60521bb`.
- **2026-11-23 — approach:** Work in bounded slices: publication guard and inert-action integration checks; Kover measurement and shared-source coverage verification; required target workflows and evidence checks. Preserve JVM/provider behavior and API baselines. Enable checks for every module applying the portable convention. Keep the remote gate unconditionally closed; reopening it requires Task 24 completion and a separately authorized release change.
- **2026-11-23 — verification scope:** Exercise actual configuration with inert uploads/tags, confirm real file staging, and inject controlled test/coverage failures in isolated copies. Reuse the recorded permission to push this feature branch for hosted Apple verification; no remote artifact upload, tag, merge or release is authorized. JVM coverage measures shared handwritten production sources only; browser/iOS execution remains separate evidence.
- **2026-11-23 — observed:** Production `kmpCoverageCheck` passed with 4,423 tests on each JVM and 1/1 measured common lines (no executable branches), capture `ad16ca5f-e685-4fc4-8e73-22ec7d056afa`. Node/browser, repository API and formatting checks passed in `1207e9db-e740-44f5-b7c1-75ec848ec617`. Evidence-verifier negative checks passed in `c12e38dd-7db3-4a7b-bcf0-37d6102d9db6`.
- **2026-11-23 — review correction:** The isolated reviewer found that one grouped upload/tag rejection could mask a missing direct-upload predicate. Strengthened the test to check every inventoried rejected path and invoke direct Maven and both NMCP upload types separately. Corrected-source execution and final evidence review remain pending; this finding is not treated as closed from the author edit alone.
- **2026-11-23 — inherited assertion correction:** Control capture `60b6cde3-a0ba-4a80-ae37-f60316e5d6ed` verified all registered guard paths, skipped-upload/tag, configuration-cache attempts and actual dev/snapshot staging, then stopped on the existing FakerServiceTest assertion rejecting `The Hon. Burton Jacobi`. The English name dictionary permits the two-word prefix and the adjacent recursive-name test already permits four words. Aligned the cross-category author assertion with that data contract; no production data or resolver behavior changed. This failure is retained, not retried unchanged.
- **2026-11-23 — observed:** Corrected guard capture `830df925-935f-4518-88e2-7969977a711d` passed the three isolated direct uploads, all-path/cache/tag checks and both staging versions. Its coverage-control setup then hit an inherited probabilistic assertion in `RandomClassProviderTest.kt:617` (five generated elements contained no configured `foo`). Negative controls now select common tests, which exercise the measured code; normal production checks still run the full JVM suites. **Deferred owner: Task 9 implementer** — make that collection-choice test deterministic with controlled draws and verify both nullable/custom-generation paths. The failure log remains under `build/kmp-controls/evidence/coverage-4zqli94t/` and in the capture; no retry of the unchanged failing control is claimed as evidence.
- **2026-11-23 — observed:** Effective GitHub rules for `master` require `Final PR results` and CodeQL (ruleset 4466739); classic branch-protection endpoint returns 404 because enforcement is via a ruleset. The final PR job now requires selected KMP and dictionary-fidelity jobs to succeed. The unchanged master snapshot publishing job intentionally fails closed at the migration guard until Task 24 and a separately authorized release change.
- **2026-11-23 — observed:** Corrected coverage controls passed in `079a6314-f4b6-4402-8dae-73c71f496616`: all 72 inventoried paths plus the root wrapper are named in rejection, direct Maven and both NMCP uploads fail independently, dev/snapshot staging produces JAR/POM files, and injected code reports one missed line/two missed branches before removal restores success. `581b2737-cc04-4200-924e-62788108e748` executes the actual PR selector against two dictionary-only paths and confirms both `run_tests` and `run_fidelity`; a docs-only control selects neither.
- **2026-11-23 — review corrections:** Both reviewers closed the direct-upload finding in source. The external review's corpus-trigger concern was withdrawn after checking the accepted fixture baseline-update policy; contributor guidance now lists every pinned count/fingerprint and its update evidence. Target failure controls inspect each runner's failed XML rather than console text. Full JVM suites run in production checks; disposable controls select common tests. With PR enforcement installed, the old standalone production push trigger becomes manual-only and the feature-branch feasibility push duplicate is removed, avoiding duplicate Apple jobs while retaining both diagnostic workflows.
- **2026-11-23 — observed:** Candidate `db7ed30b017384f17e25a90a355fbe8ebeb1bc63` is under [required PR verification 45263832590](https://github.com/serpro69/kotlin-faker/actions/runs/45263832590). Downloaded JVM/JS evidence verifies 4,423 successful cases per JVM, three per JS runtime and all four injected failure XMLs (`f88bfac6-13a8-4d4e-848f-c68049622336`). Hosted coverage/guard evidence verifies the 72 inventoried paths, three direct-upload rejections, both staging versions and coverage rejection/recovery (`db5db4ef-8b42-44bc-a932-f271d030a9c2`). iOS and complete final aggregation remain pending. Earlier duplicate diagnostic runs were cancelled because this candidate superseded them; no failed test was retried.

### Resume checkpoint — 2026-11-23

The user requested leaving CI running, recording the state and committing this checkpoint. At that point the four subtask checks were complete, but Task 5 remained blocked pending PR results and final review. The [December verification](#verification-resumed-on-2026-12-13) supersedes this checkpoint.

- **Candidate:** implementation commits `49edcbba0` and `db7ed30b017384f17e25a90a355fbe8ebeb1bc63` are pushed to `feat/kmp_support` / PR #290. This documentation checkpoint is committed locally so the running candidate is unchanged.
- **Verified production matrix:** required JVM, JS, iOS and coverage jobs all passed in [PR run 45263832590](https://github.com/serpro69/kotlin-faker/actions/runs/45263832590), a `pull_request` run at `db7ed30b0`. JVM 11/21 each executed 4,423 successful cases; Node, browser and iOS simulator each executed all three common cases. All five runtime failure controls produced the expected failed test XML. iOS device linking and common metadata compilation executed. Capture `59fa11c7-10e1-4ca5-8eaf-aa7b42efd05d` verifies the downloaded Apple reports. The iOS job took 10.62 minutes and coverage 5.27 minutes, both below the 40-minute limit.
- **Other successful checks:** API validation, docs, native-image build/smoke, full Ubuntu and Windows checks, Linux fidelity/probe-consumer jobs, and the iOS compiler-floor probe. At the checkpoint, only the full macOS check is actively running: [job 138007242975](https://github.com/serpro69/kotlin-faker/actions/runs/45263832590/job/138007242975), in its `Run tests` step since 21:03:51 UTC.
- **Scheduler cancellations, not test failures:** [producer iOS probe 138005743473](https://github.com/serpro69/kotlin-faker/actions/runs/45263832590/job/138005743473) and [published iOS consumer 138005743363](https://github.com/serpro69/kotlin-faker/actions/runs/45263832590/job/138005743363) were cancelled with empty runner names and no steps. GitHub annotations state: "The job was not acquired by Runner of type hosted even after multiple attempts" and report macOS Arm64 capacity constraints. Neither job executed tests. A targeted retry request was rejected while the overall run was still active; no retry started.
- **Review:** the isolated code reviewer found no remaining source defect after reviewing the final aggregate diff and local raw evidence. External Claude review (`claude-opus-5-5`, PAL clink) also has no remaining P0–P2 finding; its P3 inherited collection-test concern is already assigned to Task 9 above. Both reviews still require the completed hosted evidence before task acceptance. External read receipts were stripped and some inspection commands denied, so its claimed read coverage is not independently certified. No systemic P0/P1 finding needs indexing.
- **Evidence locations:** downloaded hosted reports, logs, run metadata, required-check rules and cancellation annotations are in `/tmp/kmp-task31-hosted/`; final source snapshot, criteria manifest, diff and local control evidence are in `/tmp/kmp-task31-final-review/`. Local raw control runs remain under `build/kmp-controls/evidence/`. These temporary paths supplement the linked GitHub artifacts and capture IDs, not a permanent retention guarantee.
- **Remaining work — owner: next Task 31 implementer:** leave the active macOS job running. Once the run settles, inspect its result; diagnose any actual failure without retrying it unchanged. Reschedule only the two jobs cancelled before runner assignment and their required final aggregation, retaining successful results. `gh run rerun --job <databaseId>` takes the job ID alone; `gh run rerun <run-id> --failed` can be used only after confirming that unsuccessful jobs are the scheduler cancellations and dependent aggregation. Verify actual iOS fidelity/consumer execution and a successful `Final PR results`, then supply the final logs/metadata to the isolated reviewers (external continuation `0940d7c7-b757-4ce3-b713-4b3e7dc19cd1` if still available). Record the final disposition and mark Task 31 done only after those acceptance gates close. Remote publication and tagging remain blocked through Task 24 and a separately authorized release change.

### Verification resumed on 2026-12-13

- **Observed** — [PR #290](https://github.com/serpro69/kotlin-faker/pull/290) had been rebased to `f7c4a9e1d` when work resumed. The November run ended with three cancellations, including the full macOS check, and a failed final job. [Run 49100163580](https://github.com/serpro69/kotlin-faker/actions/runs/49100163580) superseded that run. Its merge commit `1bd3767f3` has the same Git tree as `f7c4a9e1d`. No obsolete job was retried.
- **Observed** — Independent review identified two gaps in the checks. A Git rename from a dictionary to `docs/` reported only the destination to the PR selector. A reduced copy of the iOS report with one of three cases passed the verifier (capture `884a3a69-7d35-4b30-9bba-beab93fa46d3`). The corrections preserve the three Task 26 cases alongside dynamic discovery and include both paths when selecting checks for moves.
- **Verified locally** — The corrected selector processed both sides of a Git rename, the dictionary deletion alone and the docs addition alone (`8a57e041-92e7-4e6f-9f9e-94a654c64631`). The verifier rejected missing and duplicate core cases in the unit test, accepted the four complete hosted report sets and rejected the reduced iOS XML (`c41c40cd-4bee-466d-92c2-8103382a161d`).
- **Observed** — All KMP and fidelity jobs in run 49100163580 passed, including 4,425 cases on each JVM and all five iOS consumer cases. [Windows check 151037048817](https://github.com/serpro69/kotlin-faker/actions/runs/49100163580/job/151037048817) failed in the nullable collection example in `Extras.kt`, so the final job failed. Repeated keys can overwrite earlier map values, and all surviving values can legitimately be `"foo"`. This is the same probabilistic assumption recorded against `RandomClassProviderTest` in November.
- **Corrected** — Both tests now use distinct keys and explicit custom and null results. A second seeded instance supplies the exact expected fallback values. This resolves the earlier Task 9 test follow-up here because it now blocks the PR. Local `:kotlin-faker:jvmTest` and `:kotlin-faker:jvmMaxJdkTest` filtered to `Extras` and `RandomClassProviderTest` passed 97 cases per JDK with zero skips, alongside `:kotlin-faker:spotlessCheck` (`ecd699b6-70b4-4361-8536-0962b549901e`). No production behavior changed.

- **Verified on GitHub** — [Run 49101727426](https://github.com/serpro69/kotlin-faker/actions/runs/49101727426) passed all 20 jobs at `8b463cc5f`, including Windows and `Final PR results`. CodeQL passed separately. Attempt 2 rescheduled the three jobs stopped by Maven Central HTTP 429 and their dependents. [Hosted evidence](feasibility.md#task-31-hosted-verification-on-2026-12-13) records the tested tree, runner counts, coverage and release controls.
- **Complete** — Both isolated reviewers approved `12c5792e6..8b463cc5f` after reviewing the corrections and hosted evidence. No acceptance findings or evidence requests remain. Task 5 is ready. Remote publication and tagging remain blocked through Task 24 and until a separate release action is authorized.
- **Review follow-up for Task 5** — The current verifier pins the three established core cases. It cannot prove that every case in a future suite was discovered. When adding resolver tests, the Task 5 implementer should check their names against every runner's XML and demonstrate that a missing resolver case fails verification.
- **Review follow-up for Task 22** — `VerifyCommonCoverage` checks counters present in Kover XML. A file absent from the report has no counters to check. Today's only handwritten common file is present. When expanding coverage enforcement, the Task 22 implementer should compare executable sources against report entries and verify rejection of an omitted executable file while allowing declaration-only sources.

## Task 5: Integrate dictionary resolution and remove legacy resources

- **Status:** done
- **Depends on:** Task 31
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Requires real production target/test wiring, not only the prototype's runners.
- **Docs:** [implementation.md#task-5](implementation.md#task-5)

### Subtasks

- [x] 5.1 Promote internal generator/accessor code only; implement immutable projected/merged views keyed by locale, source/category/secondary-resource identity and overlay order, with JVM adapters.
- [x] 5.2 Preserve overlays/aliases/special categories; characterize third-level localized merging, record the preserve/fix decision and update stale reflection-based resolver KDoc. Audit map sampling/rendering and English secondary-source selection per [Task 2's map-order follow-up](feasibility.md#migration-follow-up-map-order-and-iban-extraction).
- [x] 5.3 Remove main-artifact locales/** YAML/JSON at runtime cutover while retaining authoring/test inputs; adapt FakerIT enumeration to a generated locale manifest and explicit test-fixture lookup.
- [x] 5.4 Verify cold/warm caches and reversed sibling loads with identical generation calls on every target; inspect the JAR for complete embedded data, no legacy locale files and no probe scaffolding.

### Execution context

- **2026-12-13 — observed** — Started from clean `5aec5187a` after Task 31. The existing JVM service uses an accumulating category map and classloader streams. The standalone probe owns the tested generator and lazy decoder. Production and the probe will share those two mechanisms while keeping fixture APIs and integrity expectations out of production. Preserve JVM load signatures, aliases and one-to-three-key calls.
- **2026-12-13 — decisions** — Work in slices covering generation and packaging, common decoding and resolution, JVM adaptation and immediate consumers, then verification. Capture `02d99385-162f-4f0b-91b9-67ab3fef1103` found no bundled partial third-level object requiring the old shallow replacement behavior. Merge missing leaves through the supported third level and characterize this with an explicit fixture. Select Norwegian by filename, preserve the parsed Boolean metadata and Spanish scalar, and reject unsupported Boolean generation explicitly. Keep canonical key order. Pull the named IBAN field lookup forward from Task 15 because canonical ordering otherwise breaks the existing provider.
- **2026-12-13 — verification** — Initial JVM run `a850e722-a8c7-4070-aea1-688154d44f40` failed the address key-order check because Kotest rejected a set/list comparison. Compare two lists in canonical order. Coverage runs `a58f84bb-8e81-4744-8bd7-965a004d20bb` and `3cb5b455-ad2f-493d-864f-a25a21fcccd6` found uncovered branches and an unused compiler-generated companion getter. Added targeted cases and moved the shared regex to a file-private value. No coverage exclusions were added.
- **2026-12-13 — verified locally** — Capture `7a4802ca-04c0-4ae1-9607-3cbab614bd6b` passed `kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries :kotlin-faker:apiCheck`. XML and Kover inspection `6e3ffdc0-6d2f-43f6-a0a5-9e1627a2d335` found 4,489 cases including 59 locale checks per JVM, 11 cases each on Node and headless Brave, and 326/326 lines plus 100/100 branches measured on JVM. Fixture `jvmTest` passed all 30 tests including source reconstruction (`e65fcb81-98b7-41f8-9969-f26c33dd568e`). The updated CI verifier rejected missing and duplicate cases for both required suites (`24a3f950-5cdd-4a71-94af-2bbe4ceea06e`). See [resolution and packaging decisions](feasibility.md#task-5--embedded-production-dictionaries).
- **2026-12-13 — authorization** — Used the existing feature-branch permission for hosted iOS verification on PR #290.
- **2026-12-13 — explicitly accepted** — The user chose “Reject unknown locales consistently, as the current candidate does. Keep English fallback for known partial locales.” This resolves the conflict between the old special cases and the design's unknown-locale rule. For example, `eo` now fails for currency, separator and cell phone as well as address. For known locales, exact overrides base, which overrides English.
- **2026-12-13 — explicitly accepted** — For partial regional phone files, the user chose “Use exact locale, then base language, then English for all providers.” Added cases for `fr-CH` landline and cell formats, French country code, English area code, Japanese base fallback and consistent unknown-locale errors.
- **2026-12-13 — review corrections** — [Run 49106232935](https://github.com/serpro69/kotlin-faker/actions/runs/49106232935) at `3769c93f8` passed the production iOS check. Its coverage control reported three missed lines in `Category.ofName` when selecting only shared tests. The sibling test now uses the real category factory. Local control `c243fdd0-2a7b-49d3-ba31-3126ecee9b5a` rejected only the injected line and two branches, then passed 326 lines and 100 branches. The Ubuntu job could not resolve Kotlin build dependencies. Full local `jvmTest test apiCheck spotlessCheck` passed in `95250dbd-2cd1-4d02-9df6-8a60686ba5f0`. The JAR check now includes all generated indexes and rejects generated expectation classes. The fixture README identifies the new production corpus pins.

- **2026-12-13 — verified** — The initial run was superseded while macOS was still active. A local Gradle daemon stopped during `fd931d8c-1e15-4b7f-b1ac-a73567aecca8`. Repeating with `--no-daemon --max-workers=3` passed the strengthened JAR check, both JVMs, browser, Node, common metadata, coverage, API and formatting checks (`058363d3-565d-4b9b-af74-0b4a1b3186a2`). [Corrected hosted run 49107618000](https://github.com/serpro69/kotlin-faker/actions/runs/49107618000) passed all 20 jobs, including the revised iOS assertions. [Verification evidence](feasibility.md#task-5-verification-on-2026-12-13) records the two dependency-resolution interruptions, the successful Java 11 probe and the tested tree.
- **2026-12-13 — complete** — The isolated code reviewer approved `5aec5187a..28b0de9ef` after inspecting the corrections, hosted XML, task logs and job metadata. All findings and evidence requests are closed. External Claude review via PAL timed out after 1,800 seconds without a result. No external corroboration is claimed. Task 6 can now begin. Remote publication and release tagging remain disabled.

## Task 6: Integrate controlled seeded primitive operations

- **Status:** done
- **Depends on:** Tasks 5, 25
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Uses the production resource/runtime boundary from Task 5 and the seeded specification from Task 25.
- **Docs:** [implementation.md#task-6](implementation.md#task-6)

### Subtasks

- [x] 6.1 Promote the approved seeded stream/sampling and refactor runtime/configuration ownership so scalar seeds create independent same-start streams per Faker.
- [x] 6.2 Route primitive operations and owned collection selection through common components used by the JVM adapters; common code cannot depend on legacy JVM interfaces.
- [x] 6.3 Test/document same-seed cross-family correlation, intentionally shared injected Random state, interleaving, seed precedence and caller-input conditions; do not add per-family seed mixing.
- [x] 6.4 Execute actual production common boundary/mixed-operation/cache-independence vectors on every Task 26 target and retain JVM facade checks.

### Execution context

- **2026-12-13 — observed** — Clean start at `173e224b2` on PR #290. `FakerConfig.Builder.build` creates one advancing seeded Kotlin Random and each `AbstractFaker.fakerService` access creates another service. Direct draws occur in RandomService, Person and the JVM regex bridge. Class generation and its copies create their own services. RandomProvider already delegates to the service through uniqueness wrappers. Domain providers use the inherited services.
- **2026-12-13 — explicitly accepted** — The user chose inclusive endpoints for both Long overloads, matching IRandom and the Task 25 sampler. Previously `nextLong(7L..7L)` failed and `nextLong(6L, 8L)` could never return 8. Keep the existing timestamp sampling interval separate until Task 11.
- **2026-12-13 — approach** — Promote the mechanism and vectors once and compile them in both builds. Then integrate per-owner configuration and services, route JVM consumers and collection draws, and verify behavior and CI evidence in separate slices. Preserve public builder and provider calls and injected Random identity. The user explicitly authorized committing and pushing Task 6 to the existing feature branch for CI. No release action is in scope.
- **2026-12-13 — local verification** — Fixture JVM and Node plus both JaCoCo gates passed in `413748d8-028f-4b6f-bcd0-67ec57c0c529`. Focused JVM tests passed in `cde07037-210c-4b8a-9581-948ff9800eda`, but the API check exposed the common configuration in a synthetic constructor. The revised signature adds only a nullable Long to the synthetic constructor. Updated the active JVM baseline. Production coverage, JS, common metadata, API, formatting and books passed in `735130c5-317e-4e3c-9130-fccbf2266d6e` before the last JVM shuffle test. XML inspection `f85760a1-2119-4894-aef1-f556e4d93972` confirmed 15 new cases per runner, 4,508 cases on each JVM, 26 each on Node and Brave, and 229 in books. Kover measured 390 shared lines and 168 branches with no misses. Python 3.12 verifier controls passed in `ad8ae8bf-7033-4909-9379-c82238720706`.

- **2026-12-13 — review and user decision** — Local full JVM, API, formatting and KMP checks passed on `c5f76a3e4` (`a25ba7c9-fabf-41b2-801a-a9a0865b6019`). The isolated reviewer identified two compatibility gaps. Tracing `FakerExt.kt` confirmed that reconstructing the provider on each call replayed the first value (P1). The user explicitly chose an advancing stream for direct config reads and standalone JVM helpers. Each seeded Faker still starts independently. Tracing the Int overloads confirmed that a custom `nextInt(until)` override could be bypassed (P2). Preserve bounded dispatch where the width fits, and range dispatch for letter, date and collection selections. See [seeded randomness](design.md#seeded-randomness). The corrected candidate supersedes [the first CI run](https://github.com/serpro69/kotlin-faker/actions/runs/49111326074).

- **2026-12-13 — corrections verified** — Full local `jvmTest test apiCheck spotlessCheck kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata` passed at `8bb76adb4` (`c76aaa09-47e8-494f-93f6-daba6e70d5c4`). The reviewer found one remaining P3 dispatch difference for a virtual list of size `Int.MAX_VALUE`. Kotlin 2.3.21 bytecode confirmed the shifted two-argument call. The final correction also rejects unavailable collection and locale choices before a custom draw. All 13 focused configuration tests passed (`d0fd8ad9-5e37-4bcb-89a4-313bdb3eb763`). Both JVMs, coverage, books, core API and formatting checks passed at `9310304ad` (`be4a9f65-aff5-4653-b8a3-11be5e47b920`).
- **2026-12-13 — complete** — [PR run 49112339194](https://github.com/serpro69/kotlin-faker/actions/runs/49112339194) passed all 20 jobs after a targeted retry of the JVM job interrupted by Maven Central HTTP 429. [Verification evidence](feasibility.md#task-6-verification-on-2026-12-13) records CodeQL, target execution, device linking and coverage. The isolated reviewer approved `173e224b2..9310304ad` after inspecting the corrections, source, XML and logs. All three findings are closed. PAL was unavailable, so no external corroboration is claimed. Task 7 is next. Remote publication and tagging remain disabled.

- **2026-12-13 — CI follow-up** — The [Windows host check](https://github.com/serpro69/kotlin-faker/actions/runs/49114868622/job/151083538363) on the evidence-only commit passed all Task 6 cases but timed out in the existing Task 5 Node projection check (3.402 seconds against Mocha's two-second default). The dedicated JS job passed. Set a ten-second timeout for core Node cases only, keeping every payload assertion, required case and coverage check. Local `:kotlin-faker:jsNodeTest --rerun --info` (`146ac6fa-58c0-412c-b431-439f41ab4059`) confirmed `--timeout 10s` on the actual runner and 26 passing cases. Core formatting passed in `f533d2df-5068-45fd-9a60-3ec21725510c`.

- **2026-12-13 — CI follow-up** — [Windows run 49116707632](https://github.com/serpro69/kotlin-faker/actions/runs/49116707632/job/151089269827) passed the Node check, then the existing music integration heuristic rejected the literal title `Sweet Sweet` from `smashing_pumpkins.yml` line 330. Allow only that title for `smashingPumpkins.songs`. The deterministic regression also checks a different repeated title, a different method and another provider. Production generation and dictionary data are unchanged.

- **2026-12-13 — CI follow-up** — Both local music suites passed 239 cases (`4fed545c-150c-49f1-ac61-129a7d55789b`). Windows passed on `09ddde929`. The [Ubuntu host](https://github.com/serpro69/kotlin-faker/actions/runs/49118297202/job/151094234128) hit the same two-second timeout on the dictionary projection test in headless Chrome. Apply the same ten-second per-test limit in the core Karma configuration. The separate JVM/web consumer job stopped during plugin resolution on Maven Central HTTP 429.

## Task 7: Port uniqueness with Kotlin Regex exclusions

- **Status:** done
- **Depends on:** Task 6
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-7](implementation.md#task-7)

### Subtasks

- [x] 7.1 Replace reflective clone/return-type inspection with common state, identities and typed factories, including additional Internet/Dune/Finance dependencies.
- [x] 7.2 Preserve provider/function global scopes, local precedence and characterized reset/wrapped-call behavior.
- [x] 7.3 Keep Regex.containsMatchIn exclusions; document cross-target equivalent matching as a caller-input condition and bound every rejection path, including all-values-excluded cases.
- [x] 7.4 Run actual common interleaving/reset/exclusion/exhaustion tests on all targets plus JVM adapter checks; no exclusion DSL or separate engine gate is introduced.

### Execution context

- **2026-12-13 — observed** — Started from clean `f05ed452c`. The JVM delegate already reflects over extra constructor arguments. Replace those lookups with typed factories, preserving the same services, provider references and nested keys. Keep the bound provider references in configuration, using the instance for class identity. Global `clearAll()` drops function records and function exclusions but retains provider and global exclusions. Clearing one provider also drops its provider exclusions. Local records are separate.
- **2026-12-13 — explicitly accepted** — The user chose an initial draw plus the configured retries. With a limit of one, a fresh second candidate succeeds. The previous duplicate path discarded it. Apply the same budget to exclusions. The user authorized committing and pushing Task 7 to `feat/kmp_support` for CI on PR #290.
- **2026-12-13 — approach** — Separate common state and configuration, typed factory registrations and adapter integration, then target tests and verification. Custom providers will use `override val unique by uniqueView { MyProvider(fakerService) }` in place of the reflective delegate. Keep the concrete JVM facade until the planned runtime and provider migrations.

- **2026-12-13 — observed** — The first compile passed but changed the erased return type of `getUnique()`. Moving the type constraint to the protected factory preserved those getters (`2c8f3ed2-f83d-4ac8-b0b2-f2f14d276a70`). The core API dump records removal of the old delegate and changes to published internals. Recompile callers of inline exclusions. The configuration syntax is unchanged. Reading a bound property now initializes its provider.
- **2026-12-13 — verification** — Focused JVM, domain and JS checks passed (`7bef08e7-add8-4814-bcde-ab34902e6fdb`). The first full check (`1be71a04-6ba0-4657-8cf8-5b0f4e854992`) reported three uncovered branches in disabled-provider exclusions. Added a shared case exercising every overload before enabling and checking the provider.

- **2026-12-13 — verified locally** — Capture `310c03ee-a9bc-44d8-b5d8-0f2a42bf6138` passed the Python evidence control, `kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata apiCheck spotlessCheck jvmTest test` on the tree committed as `dd4a87e31`. Both JVM reports contain 4,522 passing core cases. Node and browser each passed 33 cases. All four reports contain the seven required uniqueness cases. Kover measured all 73 lines and 40 branches in the shared uniqueness and retry files with zero misses.
- **2026-12-13 — review correction** — The isolated reviewer identified a P2 mismatch between the anonymous European Union airport subclass and typed `IataCode` exclusions. Capture `0e2d879b-dab7-4262-b736-0d61ed439139` reproduced the missing retry exception. Use the same provider type for both countries and preserve the missing EU small-airport error on ordinary and unique calls. The regression exercises per-country keys, provider exclusions and clearing.

- **2026-12-13 — correction verified** — The travel API and formatting checks passed and both JVMs passed all 123 `TravelFakerIT` cases (`e3302ff9-4686-4413-b1bc-3ba2a1f2deb7`). The reviewer closed the P2 and identified a P3 migration note. The [uniqueness contract](design.md#uniqueness) records the change from `DictionaryKeyNotFoundException` to `NoSuchElementException` for `europeanUnion.iataCode.unique.small()`. The ordinary call keeps its exception. The first [Ubuntu check](https://github.com/serpro69/kotlin-faker/actions/runs/49127590065/job/151123849419) stopped during build plugin resolution on Maven Central HTTP 429. The airport correction superseded that run.

- **2026-12-13 — verified on GitHub** — All 20 jobs passed in [PR #290 run 49129931077](https://github.com/serpro69/kotlin-faker/actions/runs/49129931077), including the three host checks, native image, API, coverage and final aggregation. [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/49129931026) passed separately. Head `39d43ee4f` and merge commit `80fbb2b71` shared tree `a51783a25b8e6f2b8ee58d8aa5e8364c4850d098`.
- **2026-12-13 — execution evidence** — Capture `4f9a1b90-5c71-4373-a8f7-20847f6e9144` checked downloaded XML and logs. All seven uniqueness cases ran exactly once per target, among 4,522 passing core tests per JVM and 33 each on Node, Chrome and iOS Arm64 simulator. Common metadata compilation and iOS device linking executed. Kover measured 467/467 handwritten common lines and 214/214 branches on JVM, including 73 lines and 40 branches in uniqueness and retry files. JS and iOS evidence covers execution only.
- **2026-12-13 — complete** — The isolated code reviewer approved `f05ed452c..39d43ee4f` and the migration note after inspecting the corrections and target reports. Both findings are closed. The external Claude review via PAL timed out after 1,800 seconds without a result. Task 8 is next. Publication and release tags remain gated.

## Task 8: Integrate portable string and regex generation

- **Status:** done
- **Depends on:** Tasks 5, 6
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Requires resource/resolver and random contracts, not the uniqueness refactor. Coordinate shared adapter edits without a Task 7 edge.
- **Docs:** [implementation.md#task-8](implementation.md#task-8)

### Subtasks

- [x] 8.1 Promote the Task 3 parser/generator into common production code and route JVM StringProvider/FakerService adapters through that exact implementation.
- [x] 8.2 Preserve address/bank/finance/vehicle/cryptography preprocessing and specify any retained Regex-overload options.
- [x] 8.3 Update grammar KDoc and remove runtime RgxGen after its final caller migrates.
- [x] 8.4 Run actual common corpus/semantic/seeded/fail-loud tests on all targets; current uniqueness wrappers may remain until Task 7.

### Execution context

- **2026-12-13 — observed** — Started from clean `651883b17`. Tasks 5–7 are complete. Only `FakerService` calls RgxGen, using the owner's random source. `StringProvider` currently discards options. Address skips regex generation for digit templates and strips slashes after regex generation. Bank reads the named BBAN field. Finance and Vehicle substitute placeholders first. Cryptography constructs fixed-length lowercase hexadecimal patterns.
- **2026-12-13 — explicitly accepted** — The user chose to retain the `Regex` overload and reject nonempty options before drawing randomness. The user authorized committing and pushing Task 8 to `feat/kmp_support` for PR #290 CI.
- **2026-12-13 — approach** — Promote the Task 3 mechanism and share its sources with the fixture. Then route template and regex calls through the same per-owner stream, preserve uniqueness keys, and remove RgxGen. Verify the common corpus against current projections and the independent JVM YAML inventory, pin the target evidence, and exercise unsupported dictionary input in isolation. The public provider facade stays in JVM sources for now.

- **2026-12-13 — verified locally** — The standalone fixture passed JVM, Node, browser and both JaCoCo gates (`de4523c2-20ea-4b01-a54a-054753c53137`). It matched 122,923 occurrences to the YAML inventory, including duplicate patterns. The shared tests check every shorthand index and the existing output fingerprint. The fixture imports the promoted sources and tests directly.
- **2026-12-13 — verified locally** — Focused JVM and JS tests, metadata and API passed (`50551887-b03c-459e-97bd-b14accb50ea1`). Capture `d46d8fdb-2cdb-4bc6-9681-1b192ba4a5eb` passed the Python evidence control, `kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata apiCheck spotlessCheck jvmTest test` and core runtime dependency reporting. Core ran 4,537 cases on each JVM and 46 each in Node and browser. The regex and template files had 173/173 lines and 217/217 branches covered on JVM.
- **2026-12-13 — negative control** — In a disposable checkout, adding only `(?=bad)bad` to the English postcode list selected both tests and fidelity in the PR selector. The production JVM `RegexCorpusTest` failed on the unsupported group at position zero (`474d76a9-33fc-4c0b-9e6a-7b22eeb30f61`). The real dictionaries are unchanged.

- **2026-12-13 — review corrections** — The reviewer found two P2 gaps and one P3 CI omission in `33fda3df8`. A JDK 21 check with Kotlin 2.3.21 (`61ae4366-80c7-4dfe-b9e7-8a7aa05beb17`) showed `Pattern.UNICODE_CHARACTER_CLASS` produced native flags 320 and an empty Kotlin options set. Reject Java-only flags in the JVM adapter. A Finance template containing `[#-5]` could pass as `[0-5]` and later expand to `[9-5]`. Check the parsed position of every substitution against literal atoms, keep all four count assertions on every target after semantic validation, and require the new names in both workflows.
- **2026-12-13 — incremental JS failure** — Capture `3371a8ea-3d96-4a5d-9845-1f16f962aac8` failed the malformed-surrogate case. The compiled Node test contained `[?]` instead of the intended unpaired high surrogate in brackets. Construct those code units at runtime and assert their numeric values before the unchanged rejection checks.

- **2026-12-13 — corrections verified** — Focused production and fixture JVM and JS suites passed with fixture coverage (`3d30828b-9904-4b2f-a0d7-0263c3d67ca9`). Capture `700ae9c0-2388-4915-8c47-bfbc26516ca1` passed the full local checks on the source committed as `762b8ff47`. The isolated Finance control (`65f8fe98-1958-420b-876c-9a09c880b11c`) rejected the nonliteral placeholder at offset 4 of `diners_club[0]`. The reviewer closed all three original findings.
- **2026-12-13 — review follow-up** — The reviewer identified a P3 bypass for future postcode references. The resolver expands dictionary references before the provider checks for digit placeholders. Reject unclassified references such as `#{city_prefix}(?=bad)bad` before the inventory skips digit templates. Keep `#####` and `#{4}?` valid. No dictionary edits are required.

- **2026-12-13 — verified on GitHub** — Local production and fixture checks passed after the postcode regression (`c291b043-fb87-46c1-ad0b-84cb734e4a78`). The two review corrections superseded the initial PR runs. [Run 49135681279](https://github.com/serpro69/kotlin-faker/actions/runs/49135681279) passed all 20 jobs, including the three hosts, fixture and consumer matrix, native image and final aggregation. [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/49135681245) passed separately. Head `05a1d51b3` and merge commit `17ee64642` shared tree `54a8c76b6c4d155285779a392cdc53406aa8a64d`.
- **2026-12-13 — execution evidence** — Downloaded reports and logs (`74cbea51-ac01-4e08-a9e0-fe237c0c2014`) show 4,538 passing core cases on each JVM and 47 each in Node, Chrome and the iOS Arm64 simulator. All 14 Task 8 cases ran exactly once on each runner. Common metadata compilation and iOS device linking executed. JVM Kover reported 640/640 common lines and 431/431 branches, including 173 lines and 217 branches in the regex and template files. JS and iOS results establish execution only.
- **2026-12-13 — complete** — The isolated code reviewer approved `651883b17..05a1d51b3` after checking all four fixes and the hosted reports. No findings or evidence requests remain. External review was unavailable because PAL model discovery timed out after 1,800 seconds. Task 9 is next. Publication and release tags remain gated.

## Task 9: Isolate JVM class-generation APIs

- **Status:** done
- **Depends on:** Task 6
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-9](implementation.md#task-9)

### Subtasks

- [x] 9.1 Remove reflection-only configuration, define the JVM factory and move clean FakerConfig/builder declarations to common sources.
- [x] 9.2 Keep `RandomClassProvider`, `ParameterInfo`, class-generation helpers and Java `FunctionalUtil` in JVM sources.
- [x] 9.3 Adapt JVM callers to existing common primitives; retain Java date/locale bridges until Tasks 11/12 supply replacements, avoiding a dependency on future date APIs.
- [x] 9.4 Verify class-construction/Java tests and absence of JVM-only types or throwing target stubs in the common contract.

### Execution context

- **2026-12-13 — observed** — Clean start at `dc4d2bfaf`. The JVM `FakerConfig.Builder` retains a mutable `RandomProviderConfig` and `Faker.randomClass` creates its provider lazily on the owner's stream. Standalone helpers use `config.random`. Retain the Task 6 stream contract, configuration precedence, `new()` and `copy()`, Java builder entry points and the existing JVM date and locale bridges.
- **2026-12-13 — baseline** — The [previous JVM job](https://github.com/serpro69/kotlin-faker/actions/runs/49137662733/job/151155119117) failed at `RandomClassProviderTest.kt:116` when `PICK_RANDOMLY` selected no recognized default. A valid random choice can select all generated values. Use a scripted source to verify each choice. [Ubuntu](https://github.com/serpro69/kotlin-faker/actions/runs/49137662733/job/151155816493) stopped while resolving the Kotlin build plugin BOM.
- **2026-12-13 — approach** — First move the configuration, DSL marker and builder into common sources with common tests for both builder styles. Retain Java's static `FakerConfig.builder()` and `FakerConfigBuilder.fakerConfig(...)` through the common optional annotations. Then isolate JVM class construction, update its callers and examples, and verify target execution and the active JVM API dump.

- **2026-12-13 — explicitly accepted** — The user agreed to `val classes = faker.randomClassProvider { … }`. Each factory call creates a separate, reusable JVM provider on the Faker's existing stream. The user authorized committing and pushing Task 9 to `feat/kmp_support` for PR #290 CI.
- **2026-12-13 — API decisions** — Keep both standalone helper families and provide `randomClassProvider(config) { … }` for callers combining standalone seeded generation with reusable settings. Capture the initial settings once. `new()` restores that snapshot, `copy()` copies the current rules and `reset()` restores library defaults. One-call overrides remain independent. Java can use `FakerExtKt.randomClassProvider(faker, FunctionalUtil.fromConsumer(...))` and `classes.randomClassInstance(MyType.class)`. Remove the old builder hook and Faker getter in this major-version migration.
- **2026-12-13 — baseline correction verified** — Before moving configuration, the controlled default-value test passed with all 67 `RandomClassProviderTest` cases on both JDKs (`52fd7df4-6dd6-4b79-97e8-b20ddde6f15a`).

- **2026-12-13 — local verification** — Common metadata, the JVM API dump and both JS runtimes passed in `904d4d2b-1b5a-468d-98ee-f8aca5428eec`. Inspection of the compiled common package metadata showed the builder, configuration, type alias and DSL marker without class construction or JVM reflection types. No target stubs were added. The JVM configuration test, Java callers, Kotest extension and executable examples passed in `eb600d6c-e634-4f2c-8292-cf19afcf9b92`. The existing reset implementation omitted collection element and map generators. Reset now clears them too, with a regression for restoring the original factory snapshot.
- **2026-12-13 — coverage control** — Local `kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata apiCheck spotlessCheck jvmTest test` and the Python verifier unit test passed (`b84777a2-ccde-42f8-9755-a8d46db9b4c8`). A separate run restricted to common tests (`db9b3e1a-dd76-4362-bf98-9be64bd6e144`) missed one line attributed to the static Java bridge for `FakerConfig.builder()`. Kotlin calls the companion directly. Include `FakerConfigTestJava` in the disposable coverage control without excluding code from measurement.

- **2026-12-13 — controls verified** — The revised disposable build caught only the injected line and two branches, then recovered to 663 lines and 431 branches with zero misses (`f1a696a3-199b-445a-9c00-88d5549c7653`). Core coverage, formatting and API verification passed in `ecccfcb7-4f7d-4220-9039-112a595d5e49`.
- **2026-12-13 — verified on GitHub** — Head `166d3b97a` and PR merge commit `58f98bb4d` shared tree `a7b8f45d1dd3d6bc71c68c9897deb74ac1a42349`. All 20 jobs passed in [PR #290 run 49140021981](https://github.com/serpro69/kotlin-faker/actions/runs/49140021981). [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/49140022002) passed separately. Attempt 2 rescheduled the JS and Ubuntu checks interrupted by Maven Central HTTP 429, the iOS compiler-floor probe cancelled without a runner or steps, and the dependent final job. No failed assertion was retried.
- **2026-12-13 — execution evidence** — Downloaded XML and logs (`87c75c51-c114-450c-affd-38f8c5038faf`) confirm 4,544 successful core cases per JDK, including 69 class-provider tests and six Java tests. Node, Chrome and iOS Arm64 simulator each passed 49 shared cases. Both configuration cases ran once on each runner. Common metadata compilation, simulator execution and device linking ran. Hosted JVM coverage measured 663/663 lines and 431/431 branches in common code, including all 23 measured lines of `FakerConfig.kt`. JS and iOS results establish execution only.
- **2026-12-13 — complete** — The isolated code reviewer approved `dc4d2bfaf..166d3b97a` and the migration notes after inspecting the target reports. No findings or evidence requests remain. PAL discovery was stopped after over 20 minutes without a response, so no external review is claimed. Task 10 is next. Release and publication remain gated.

## Task 10: Port UUID, collections and text utilities

- **Status:** done
- **Depends on:** Task 6
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Uses controlled random operations; it does not require regex generation or uniqueness. Coordinate shared random-wrapper edits.
- **Docs:** [implementation.md#task-10](implementation.md#task-10)

### Subtasks

- [x] 10.1 Finish common UUID/collection sampling and shuffle components, specifying UUID version/format and ordering.
- [x] 10.2 Replace JVM formatting and ambiguous owned text operations in Internet/helper paths while retaining explicit transliteration.
- [x] 10.3 Audit money/formatting consumers for controlled randomness; keep JVM adapters calling the same common functions.
- [x] 10.4 Execute actual production utility tests on all targets for UUID/range/order/MAC/Unicode invariants and equal vectors.

### Execution context

- **2026-12-13 — observed** — Clean start at `62033679c`. Task 6 already supplies inclusive ranges, byte ordering and descending Fisher–Yates. JVM `RandomService` chooses slice boundaries before shuffling and hashes masked UUID bytes. `RandomProvider` wraps those service calls with existing uniqueness keys. Keep the public signatures, injected source dispatch and owner stream.
- **2026-12-13 — explicitly accepted** — The user chose lowercase v4 UUIDs from the same 16 bytes and preservation of Russian transliteration, including omission of ы and Ы. The user authorized committing and pushing Task 10 to `feat/kmp_support` for PR #290 CI.
- **2026-12-13 — approach** — First extract UUID and collection operations with shared tests. Then port Internet text and MAC helpers, audit formatting consumers and require the new cases in runner reports. Tasks 30 and 28 own the common facade and provider moves.
- **2026-12-13 — explicitly accepted** — The user chose ASCII lowercasing for generated email names, preserving all other characters and the casing of caller-supplied names.
- **2026-12-13 — audit** — `Money.amount` already uses the owner's inclusive Int range for the amount and optional hundredths, then resolves its lazy currency symbol. IPv4 and IPv6 call the same service. MAC uses one bounded draw per missing byte. The JVM regression interleaves ordinary and unique UUIDs, a prefixed MAC, a supplied domain, a money amount and two raw words. No new random source or JVM API signature is needed.
- **2026-12-13 — verified locally** — Focused JVM tests, common metadata and formatting passed in `cb1bdd97-630d-480f-834f-f360ed4cbaaf`. Python 3.12 verifier controls and `kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:apiCheck :kotlin-faker:spotlessCheck` passed in `1fe9eb16-fb02-42eb-9be2-9d8b39ac8d7a`. Both JVMs passed 4,553 cases each. Node and headless Brave passed 57 each. All four reports include the eight new common cases. JVM Kover measured 793/793 common lines and 489/489 branches, including 130 lines and 58 branches in the new utilities.

- **2026-12-13 — review corrections** — Full local `jvmTest test apiCheck spotlessCheck` and shared checks passed at `dbe769801` (`c0aae788-1895-409a-9116-7a2714cd4292`). The isolated reviewer identified the Angstrom sign in domain labels and the Kelvin sign in bot keys. A direct comparison against the original `Char.kt` blob `5676ff0b3` found exactly two domain differences per locale on JDK 11 and 21 for all 65,536 single UTF-16 units in English, Ukrainian and Russian (`efed3e13-736b-4988-90ff-2b55433dd1fd`). Preserve `Å` → `aa`, omit `ẞ` and accept `DuckDucKBot` as `duckduckbot`. The correction supersedes [the initial run](https://github.com/serpro69/kotlin-faker/actions/runs/49151227901).

- **2026-12-13 — corrections verified** — At `ab502b288`, the same comparison against `62033679c` reported zero differences for all three locales on both JDKs. The common and public regressions, Python verifier, JVM coverage, JS checks, metadata, API and formatting passed (`305dc192-016a-4248-8bb4-722cee1496bd`). Repository-wide `jvmTest test apiCheck spotlessCheck` passed in `c3ba8cf2-c1d9-4467-9457-222454afd20f`.
- **2026-12-13 — target execution** — [PR #290 run 49151744568](https://github.com/serpro69/kotlin-faker/actions/runs/49151744568) tested merge `c5047ec8b` with the same tree `fae33a06ef53508a271e7f8795e36c42a823b00c` as `ab502b288`. Downloaded XML and logs confirmed 4,555 successful core cases per JDK and 58 each on Node, Chrome and the iOS Arm64 simulator. All nine new cases ran exactly once on every runner. Common metadata compilation and iOS device linking ran (`e463b517-a299-4a5f-ba24-896b050b26cd`, `6bc13080-08a1-4758-bacd-6dc794636de9`). Kover measured 794/794 common lines and 489/489 branches on JVM, including 131 lines and 58 branches in the utility files (`6121e53f-b2d7-4277-9a22-173e1a56586e`). JS and iOS results establish execution only.

- **2026-12-13 — hosted checks** — All 20 jobs in [run 49151744568](https://github.com/serpro69/kotlin-faker/actions/runs/49151744568) and [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/49151744545) passed. Maven Central HTTP 429 interrupted the first Ubuntu and CodeQL builds during dependency resolution. Only those jobs and the dependent final result were rescheduled. No failed assertion was retried.
- **2026-12-13 — complete** — The isolated code reviewer approved `62033679c..ab502b288` after reviewing both corrections and hosted evidence. No open findings or evidence requests remain. PAL was unavailable for external review. Task 11 is next. Publication and release tags remain gated.

## Task 11: Port birth dates and random timestamps

- **Status:** done
- **Depends on:** Tasks 6, 9
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Needs the seeded contract and the isolated JVM facade for conversions, not the text/UUID task.
- **Docs:** [implementation.md#task-11](implementation.md#task-11)

### Subtasks

- [x] 11.1 Record common date/timestamp return shapes, offsets, precision, bounds and clock defaults before changing signatures.
- [x] 11.2 Implement common Person/date operations with explicit reference times and JVM adapters to those actual components.
- [x] 11.3 Adapt the Task 9 JVM class-generation facade and conversion helpers, recording API-baseline/migration changes.
- [x] 11.4 Execute actual common age/leap-day/bounds/offset cases with equal seeded outputs on all Task 26 targets.

### Execution context

- **2026-12-13 — observed** — Clean start at `1ab4f4830`. `Person` draws three times and can miss valid birthdays. JVM `RandomService` truncates both bounds and samples below the upper second, conflicting with `IRandom`'s inclusive interval. A future draw can precede the reference. `RandomProvider.randomDate` incorrectly shares the subset history. `Database.mongodbObjectId` consumes epoch seconds and the native CLI registers the JVM birth-date signature.
- **2026-12-13 — approach** — Use Task 1's Kotlin 2.3.21 and kotlinx-datetime 0.8.0. First implement the common calendar and timestamp components with shared tests, then migrate the JVM wrappers, consumers and API baseline. `RandomClassProvider` has no built-in calendar cases. Preserve its existing `typeGenerator` precedence and verify Java date construction through that factory and JVM conversions.

- **2026-12-13 — explicitly accepted** — The user selected `FakerTimestamp` with an instant and fixed offset for all three methods, whole seconds inside documented bounds, strict reference exclusion and rejection of empty intervals. Use a single day draw, March 1 for leap birthdays in non-leap years and UTC for the default date. The user authorized committing and pushing Task 11 to `feat/kmp_support` for PR #290 CI. The [date contract](design.md#locale-characters-dates-and-other-jvm-types) records signatures, defaults, range and conversion decisions before changing callers.

- **2026-12-13 — local checks** — Core metadata, JS, database compilation and the active `kotlin-faker.api` dump passed in `1c8e371a-8563-4e7c-9f89-a42378056c7f`. Focused JVM, Node and browser tests passed in `ee30ea41-5146-43f4-a316-9e2c101b9bfc`. The broader build in `247108e1-557e-4cd7-98b5-bed1cbafccfd` exposed a Java example using a Kotlin-only parsing shortcut. The [Java example](../../../wiki/java-interop.md#timestamps) now uses `ConvertersKt.toKotlinUtcOffset`. Added explicit minimum and maximum instant tests as a seventh required common case.

- **2026-12-13 — coverage** — The first full run after the Java correction (`824bfb80-c594-4562-afa1-a192d1b80a51`) missed one branch for a reference beyond year 999999. A Java caller now tests that JVM-only input and the next seeded word. The corrected run (`c45f2efb-60da-4c37-8a9c-646c442c05d1`) passed both JVMs, JS, common metadata, repository tests, API, formatting, CLI and verifier checks at `996953867`. The [first PR run](https://github.com/serpro69/kotlin-faker/actions/runs/49157377107) stopped in both JS and JVM controls when Maven Central returned HTTP 429 for the build plugins.
- **2026-12-13 — review corrections** — The isolated reviewer identified two compatibility issues. Java conversion can exceed the local date range. Both JDKs reproduced the documented `DateTimeException` for the earliest instant and for an eastward offset at the last UTC second of year 999999999 (`4ad86256-0ff6-40c7-93e3-e9933f7fb85d`). Global exclusions match `candidate.toString()`. The user explicitly chose the prior ISO offset representation for generated timestamps. The common formatter retains zero-second omission and distinguishes values beyond the range of a shifted instant.

- **2026-12-13 — corrections verified** — The new exclusion test used the wrong DSL receiver (`13fa2419-8f03-455c-962d-6e88d8ac7edd`). Registering exclusions via `faker.unique.configuration` fixed compilation. Python verifier controls and `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata apiCheck spotlessCheck jvmTest test :cli-bot:check` passed with the corrections (`a4e5810b-9d75-41e0-bc92-3e28ba257d84`). The [timestamp migration guide](../../../pages/data-provider/core/random.md#timestamps) explains the function exclusion key change from `RANDOM_SUBSET` to `RANDOM_DATE`.
- **2026-12-13 — target evidence** — [PR #290 run 49158064754](https://github.com/serpro69/kotlin-faker/actions/runs/49158064754) tested merge `0cb9a43fb` with the same tree `d4e9ac80863f3afdaeb6f447d719acb21d9281b5` as `1c53f44c9`. Downloaded XML and logs confirm all eight shared date cases ran once on each runner, among 4,569 core cases per JDK and 66 each in Node, Chrome and the iOS Arm64 simulator. Common metadata compilation and device linking ran. JVM Kover covered 812/812 common lines and 511/511 branches, including 18 lines and 22 branches in Person and FakerTimestamp. JS and iOS establish execution only (`80a1180d-e5ae-490b-b40b-2fc3fcdfaf9e`, `33c3e499-c681-43f8-aee0-f9faa477983b`). The [native CLI job](https://github.com/serpro69/kotlin-faker/actions/runs/49158064754/job/151221366966) compiled and passed verbose list and lookup checks.

- **2026-12-13 — complete** — All 20 jobs passed on the corrected revision, including the three full host checks and final aggregation. [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/49158064774) also passed. The isolated code reviewer approved `1ab4f4830..1c53f44c9` after reviewing both fixes and hosted reports. No findings or evidence requests remain. PAL was unavailable for external review. Task 12 is next. Publication and release tags remain gated.

## Task 12: Port locale-aware random strings

- **Status:** done
- **Depends on:** Tasks 1, 6
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Uses the locale inventory and common random contract; dates are unrelated. Coordinate shared RandomService/IRandom edits without a Task 11 edge.
- **Docs:** [implementation.md#task-12](implementation.md#task-12)

### Subtasks

- [x] 12.1 Generate deterministic exemplar tables from pinned build-time ICU data, preserving character-option flags.
- [x] 12.2 Settle tags outside bundled locales and empty-table behavior explicitly, recording accepted-input changes.
- [x] 12.3 Implement common locale-string components and update JVM delegations, removing runtime ICU when its last consumer migrates.
- [x] 12.4 Execute actual production locale/Unicode/options/seeded cases on all targets without consumer ICU.

### Execution context

- **2026-12-25 — observed** — Started at `a4dd5d123d1c7c1cd536f4bad8c871bf69ae831f` on `feat/kmp_support` with no staged, unstaged or untracked changes. Tasks 1 and 6 are complete. Only JVM `RandomService` reads ICU in production. The baseline core runtime resolves ICU4J 77.1 (`c74eee91-63e7-4f91-8c17-ac3b477b108e`). The independent feasibility inventory uses its own build classpath.
- **2026-12-25 — observed** — The full 77.1 inventory includes 881 regular locales and 933 entries with legacy aliases. Chakma and Adlam have supplementary code points outside the original Task 1 sample (`ea167436-9898-4290-aa5b-5739549c1c2f`, `fae5a3a2-9b05-4e21-95a3-3e71ea95f324`). Split the work into generation, shared sampling and tests, then JVM migration and evidence. Preserve the ASCII overload, option order, owner stream and uniqueness key. Task 30 still owns promotion of the service declarations.

- **2026-12-25 — explicitly accepted** — The user chose all ICU locales plus bundled tags, hyphen and underscore normalization, parent lookup, unknown-language rejection, explicit `und` and failure for empty positive-length selections. The [locale contract](design.md#locale-characters-dates-and-other-jvm-types) records the API and draw order. The user authorized committing and pushing Task 12 for PR #290 CI.

- **2026-12-25 — observed** — Generation (`f11a6bca-8f74-49c0-a990-c7edbed37ff9`) produced 936 sorted lookup keys. Common metadata compilation, the active JVM API dump and dependency reporting passed (`fd7b589f-af1d-4d5c-ad54-7bbb2d424abe`). ICU4J is absent from core's JVM runtime. Focused JVM, Node, API and formatting checks passed (`6eea3b94-650d-4657-a27c-b1bb79b0a1ba`).
- **2026-12-25 — compatibility** — Compared the compiled JAR against independent ICU set iteration (`d6f962ff-6a12-46b3-8632-4801cdae6bcc`, `7658d0eb-3920-4689-a15f-3772526cc751`). All four sets matched for 933 ICU entries plus root. Of 59 bundled tags only `en-NEP` differed on this host. Java parsed it as Nepali. The selected parent policy resolves it to English, as it does for `en-IND` and `en-PAK`. The [migration guide](../../../pages/data-provider/core/random.md#locale-aware-strings) specifies `ne` for Nepali.

- **2026-12-25 — local verification** — Python verifier controls and `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` passed (`75ab8665-c92e-40dc-a514-53a5d163466e`). After adding the `en-NEP` test, forced regeneration gave the same SHA-256 (`609b8f46…`) and core KMP, metadata, API and formatting checks passed (`b2932187-4059-4627-a677-159f15ead249`).
- **2026-12-25 — target execution** — [PR #290 run 51789683147](https://github.com/serpro69/kotlin-faker/actions/runs/51789683147) tested merge `c4265d02f` with the same tree as `3f801186d`. Downloaded XML and logs showed 4,577 passing core cases per JDK and 72 each on Node, Chrome and iOS simulator. All six locale cases ran once per runner. Common metadata and device linking executed. JVM Kover measured 850 lines and 537 branches with zero misses, including all 38 lines and 26 branches in `LocaleString.kt` (`50675aa8-b960-4e90-8d91-6c6a7578ca4e`, `41419510-0efd-4769-b2ca-49405ac42b12`, `f9afd4f9-d7e6-4cde-91a1-31e7b4b76a7b`).
- **2026-12-25 — isolated reviews** — Reviewed the 16 implementation files in `a4dd5d123..3f801186d`, excluding task bookkeeping. The code reviewer returned COMMENT (P2) and security reviewer COMMENT (P3) on repeated prefix copying in `LocaleString.kt`. The behavior reviewer approved after checking caller and Apple evidence. The CLI excludes RandomProvider. No new external data destination was found. The version check establishes the loaded ICU version, without artifact authentication.
- **2026-12-25 — external reviews** — PAL clink used Claude (observed `claude-opus-5-5[1m]`, configured model unknown) for each review. Quality COMMENT, behavior APPROVE with P3 migration feedback, security APPROVE. Read receipts were unavailable, so these are attributed observations only. The proposed cache has no measured need. Keep length-first behavior, including a zero draw from a mixed range returning an empty string. The separate feasibility inventory also pins 77.1. Future ICU upgrades should update both pins and rerun the inventory.
- **2026-12-25 — review corrections** — Repeating the comparison with a German default confirmed host-dependent fallback for `en-BORK` and `en-PAK` (`c08a7668-8758-4cdb-a96a-4edd0de64d82`). Updated the migration guide. The shared test now checks the entire ordered pool for 52 exact and seven parent lookups. Repeated substring copies grew quadratically for long tags. Limit the lookup prefix to one character beyond the longest generated key, preserving the boundary separator without rejecting any tag. Check both success and failure with 10,000 trailing subtags.

- **2026-12-25 — corrections verified locally** — The full local checks above passed on the corrected files (`226c8c75-d27f-476a-a7b7-9b1df0ad31a1`). Generated JVM POM and Gradle metadata listed only Kotlin and kotlinx dependencies. All 936 tag keys and Unicode strings validated (`2e736f32-49d8-44ed-8369-ba25818cc6df`). The longest key is 19 characters. The lookup examines at most 20 input units before trying parents. This addresses the source of the quality and security comments without adding an input limit.
- **2026-12-25 — corrected targets** — [PR #290 run 51791590485](https://github.com/serpro69/kotlin-faker/actions/runs/51791590485) tested merge `e9eaf1f47` with tree `1c6f8e0b3a68361d030e689f5e8d87da6620cea8`, identical to `eb798c50a`. The first run was superseded. Downloaded reports confirmed 4,577 passing cases per JDK and 72 in each JS runtime, with all six required locale cases. JVM Kover measured all 38 lines and 26 branches in the common locale implementation (`ff2b1d7d-11ca-4cfb-8cf4-9a7c3c2fc98a`). [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/51791590465), API, docs, native CLI, Windows and macOS passed. The [first iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/51791590485/job/160114332613) had zero steps and no runner assigned. GitHub reported capacity constraints. Rescheduled only that job.

- **2026-12-25 — complete** — The [second iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/51791590485/job/160122572030) also received no runner. The [third job](https://github.com/serpro69/kotlin-faker/actions/runs/51791590485/job/160128604785) passed. Downloaded reports and the task log confirmed 72 successful cases on the Arm64 simulator, each locale test exactly once, common metadata compilation and device linking (`1b604bf8-9242-432c-a190-1ffdd2f3490c`). JS and iOS provide execution evidence only. All Task 12 target checks passed on `eb798c50a`. The independently reviewed changes and directly verified corrections have no open Task 12 findings.
- **2026-12-25 — PR status** — The unrelated Ubuntu address assertion and the dependent final result failed. Only runner cancellations were rescheduled. The [Task 28 follow-up](#task-28-close-composed-and-locale-special-core-providers) records the evidence and next action. Task 30 is next. Publication and tagging remain gated.

## Task 30: Close common runtime and provider-base declarations

- **Status:** done
- **Depends on:** Tasks 7, 8, 9, 10, 11, 12
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Component algorithms and API decisions must be complete before their JVM facades/base signatures can become common.
- **Docs:** [implementation.md#task-30](implementation.md#task-30)

### Subtasks

- [x] 30.1 Promote/audit AbstractFaker, FakerService, IRandom, RandomService and provider-base/uniqueness declarations; reuse completed components and the Task 9 common configuration.
- [x] 30.2 Close their annotation/identifier/exception/helper dependencies and remove obsolete JVM forwarders, retaining only genuine Java conveniences.
- [x] 30.3 Verify one runtime per owner and common constructor/property signatures without bringing the concrete Faker registry forward from Task 13.
- [x] 30.4 Exercise actual runtime/base types on all targets and compile the still-JVM concrete providers against those same promoted declarations.

### Execution context

- **2026-12-25 — observed** — Started at `5aa580bce0024edea03f3efbef137cc0822016fc` with no staged, unstaged or untracked changes. Tasks 7–12 are done. `AbstractFaker` already owns one random service and one dictionary service. The configuration, uniqueness state, identifiers, exceptions and DSL marker are common. Preserve the owner stream, detached dictionary snapshots (including Bank's IBAN lookup), provider keys and retry behavior. Keep the concrete Faker registry in JVM sources until Task 13.
- **2026-12-25 — approach** — Work in slices covering the random interface and JVM enum helpers, dictionary service and provider bases, then common runtime tests and runner evidence. The user authorized committing and pushing Task 30 on `feat/kmp_support` for PR #290 CI. Hosted Apple execution is required. Publication and tagging remain gated.
- **2026-12-25 — explicitly accepted** — The user approved a common mutable map for `FakerService.load` with category iteration in enum order and JVM extension helpers for `nextEnum(Class, …)`. Recompile callers. Use arrays in common code, import `io.github.serpro69.kfaker.nextEnum` on Kotlin/JVM or call `RandomJvmKt.nextEnum` from Java. Keep predicate rejection inside the enum draw, before uniqueness checks.
- **2026-12-25 — observed** — Common metadata, JS and JVM compilation and JVM API dump passed (`6467ea04-6444-40d4-9335-afb71ea21ab7`). The seven initial shared runtime cases passed on both JDKs and JS runners. The filtered JVM run excluded the rest of the common suite, so the aggregate coverage check failed (`54fe5972-f2c5-4c44-ab80-88604d4d00b7`). The report also identified seven uncovered lines in `IRandom` defaults. Added an eighth case for default arguments and required all eight in the CI verifier.

- **2026-12-25 — local verification** — Python verifier controls and `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` passed on the implementation committed as `05b059b39` (`fb57a0e8-a257-4391-917c-b9cc85fbf060`). All 17 domain modules executed JVM compilation. Both JDKs passed 4,586 core tests each. Node and browser each passed 80. Compiled common metadata contains the runtime, RandomProvider, both provider bases and RawExpression. The concrete Faker registry and class generator remain JVM-only.
- **2026-12-25 — initial CI** — [PR run 51800404359](https://github.com/serpro69/kotlin-faker/actions/runs/51800404359) passed JVM and JS. The downloaded reports confirmed all eight runtime cases once per runner (`7f893ad5-292d-4c4c-b484-3844a77836f1`). The [coverage job](https://github.com/serpro69/kotlin-faker/actions/runs/51800404359/job/160142133867) rejected the controlled coverage gap and recovered to zero misses. Its full JVM test run then failed the inherited `Homepage.kt:100` assertion. English templates can yield 1,000 distinct cities without uniqueness enabled.
- **2026-12-25 — correction verified** — The example now uses a fixed seed and Spanish city names drawn from a list smaller than 1,000. It still checks 100 distinct countries and repeated cities on the same owner. Both JVMs passed the 11 homepage cases (`b35f9c0e-42ce-41c4-b3ca-254089fef219`). At `5a78a37d2` core coverage, JVM API and formatting checks passed (`288e86c6-ec62-448f-ae7c-2e93c9011606`) with 1,064 measured common lines and 567 branches covered. The correction changes only the JVM example and baseline descriptions in the design.
- **2026-12-25 — isolated reviews** — The 23 implementation paths in `5aa580bce..05b059b39` exclude task bookkeeping. The code reviewer approved the runtime, provider wiring, ABI and verifier after confirmation of domain compilation. The behavior reviewer returned COMMENT pending Apple evidence. The security reviewer approved after checking embedded resource binding, snapshot isolation, clearing and exception propagation. No new external destination or privilege is involved.
- **2026-12-25 — external reviews** — PAL offered clink only. Claude (observed Anthropic `claude-opus-5-5[1m]`, configured model unknown) returned quality COMMENT, behavior APPROVE for source and security APPROVE. Codex shared the authoring provider, agy was absent and gemini retired. Read receipts were unavailable and some larger files were inspected only in part. No independent corroboration is claimed. Of the three P3 quality comments, the design table now distinguishes the historical JVM implementation. Keep `RandomJvmKt` as the Java owner, matching `FakerTimestampJvmKt` and checked by the ABI dump and Java caller. Keep the repeated service identity assertion because it reads a custom getter twice and would catch the original per-access allocation. No systemic findings to index.

- **2026-12-25 — corrected CI** — [PR run 51801622205](https://github.com/serpro69/kotlin-faker/actions/runs/51801622205) uses merge `923659968` with tree `f51066da217c4ff90680fc85ec097612a7251591`, identical to `5a78a37d2`. The downloaded JVM and JS reports passed the case verifier (`bf0efbea-6c16-4920-a11c-c7120c64c8e3`). JDK 11 and 21 each passed 4,586 core cases. Node and Chrome each passed 80. Both coverage runners passed the corrected example and all eight new cases (`b97817bb-fd4f-485a-b9a3-18b2101dd9d6`). The negative control caught only the injected line and two branches. Its recovery and the full job each measured 1,064 lines and 567 branches with zero misses. JS and iOS provide execution evidence only.

- **2026-12-25 — Apple verification** — GitHub cancelled three macOS Arm64 jobs before runner assignment, citing capacity constraints. Only these jobs and their dependent final result ran in attempt 2. The [production iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/51801622205/job/160153760385) passed all 80 simulator cases, including each runtime case once. The downloaded XML and Gradle log confirm simulator execution, common metadata compilation and device linking (`9b8d2403-ef6d-47b6-97ba-67bd2ec1374d`). All 20 PR jobs and [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/51801622328) passed.
- **2026-12-25 — complete** — The isolated behavior reviewer approved `5aa580bce..5a78a37d2` after inspecting the Apple evidence and corrected example. External behavior review also approved within its inspected scope. The quality follow-up confirmed the baseline wording fix and found no new issue. The two remaining suggestions were assessed above. The correction left production and security boundaries unchanged. No material findings remain. Task 27 is next. Publication and tagging remain gated.

## Task 27: Close dictionary-only and template core providers

- **Status:** done
- **Depends on:** Task 30
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Task 30 must have made the actual runtime/base declarations common; component tests alone do not establish that.
- **Docs:** [implementation.md#task-27](implementation.md#task-27)

### Subtasks

- [x] 27.1 Move common-ready Name/Color/Currency/File/Gender/IdNumber/Measurement/Source providers to common sources using the established runtime.
- [x] 27.2 Move StringProvider/CryptographyProvider through the proven generator paths and adapt identical factory registrations.
  - Preserve Task 8's JVM-only flag rejection when moving StringProvider. Java Pattern flags can be absent from Kotlin's options set. Keep that check behind a JVM boundary and verify with the existing `FakerServiceTest` regression.
- [x] 27.3 Add typed invocation coverage and remaining provider-specific semantic assertions; no target convention or new runtime algorithm belongs in this task.
- [x] 27.4 Run every listed provider path on all production targets; split any discovered bespoke behavior rather than treating it as a mechanical move.

### Execution context

- **2026-12-25 — observed** — Started at `53f51e6a74ffc694044ec5a60fef0ea338573bdd` on `feat/kmp_support` with no staged, unstaged or untracked changes. Task 30 is complete. The ten providers already have typed factories. File includes FileMimeType. Source loads its dictionary and has no generator methods or Faker property. Preserve those boundaries and the existing owner stream, function keys and JVM signatures.
- **2026-12-25 — approach** — Move the providers intact except for isolating the Java Pattern flag check behind a platform function. Then add typed common tests and require their names in each runner report. The user authorized committing and pushing Task 27 for PR #290 CI. Linux cannot run the Apple checks locally.
- **2026-12-25 — local verification** — At `dfa74b062`, nine files moved unchanged. StringProvider calls a platform check before generation. Kotlin options still fail in the common generator. The JVM check rejects flags absent from those options. The focused `FakerServiceTest`, metadata, JS compilation and JVM API check passed (`ada61d58-57ab-4204-b301-7a8ce8a3a38d`).
- **2026-12-25 — local verification** — Python 3.12 verifier controls and `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` passed (`d8d0c789-d219-453e-bb1d-8f74e558746e`). Each JDK passed 4,594 core cases. Node and headless Brave each passed 88. All four reports contain eight CommonProvidersTest cases, covering all 43 generator methods including both regex overloads, nested MIME types and all six hash string sizes. Seed-zero values use English YAML order and Task 25 sampling. JVM Kover measured 1,195 common lines and 567 branches with zero misses, including 131 lines in the ten moved files. The JVM adapter covered three lines and four branches. Compiled metadata includes all eleven classes.
- **2026-12-25 — coverage correction** — [First run 51815082190](https://github.com/serpro69/kotlin-faker/actions/runs/51815082190) passed JVM and JS. Its [coverage control](https://github.com/serpro69/kotlin-faker/actions/runs/51815082190/job/160188966022) missed one line when selecting only common tests and the Java builder tests. Reproduced with the 94-case filter on both JVMs (`806522ba-e438-4ccd-97c0-96379f7c81d3`). Kover identified `StringProvider.kt:28`, the default argument of `letterify`. Added one seeded assertion for mixed case after invalid patterns. No production or coverage rule changed.
- **2026-12-25 — locally verified** — At `ecac3a627`, the filtered `kmpCoverageCheck` passed with all 14 StringProvider lines covered, then the full local checks above passed with the same counts (`f201ee82-9eaf-4bad-9fde-b63f170f9150`). [Corrected PR run 51816022174](https://github.com/serpro69/kotlin-faker/actions/runs/51816022174) supersedes the first run. Merge `decd8503b` and the pushed candidate have identical tree `9a7e884f9834845fb36863c98b22ed5e20baf3ac`.
- **2026-12-25 — hosted verification** — Downloaded JVM, JS and coverage reports from [run 51816022174](https://github.com/serpro69/kotlin-faker/actions/runs/51816022174) passed the execution verifier (`d8024b64-faf9-414a-b7b1-ae0ce6bd68fa`). All eight provider cases ran exactly once on each runner. JDK 11 and 21 passed 4,594 core cases each. Node and Chrome each passed 88. The [coverage job](https://github.com/serpro69/kotlin-faker/actions/runs/51816022174/job/160192134242) caught only the injected line and two branches. Recovery and full verification both measured 1,195 common lines and 567 branches with zero misses. JS and iOS reports measure execution only.
- **2026-12-25 — Apple verification** — [Production iOS job 160192134167](https://github.com/serpro69/kotlin-faker/actions/runs/51816022174/job/160192134167) compiled common metadata and both Apple targets, executed 88 Arm64 simulator cases and linked the Arm64 device test binary. The first local report check used the wrong extraction directory for a single artifact (`f4056276-a585-4c29-b15b-4d3d6a099715`). Using the extracted root, the verifier passed all eight new cases exactly once with zero skips or failures (`572456fa-b052-4fd4-ae4f-9565013633b7`).
- **2026-12-25 — isolated reviews** — The quality, behavior and security reviewers each checked the 15 implementation paths in `53f51e6a7..dfa74b062` and returned COMMENT pending Apple evidence. All three approved `53f51e6a7..ecac3a627` after checking the one-line correction and hosted evidence. Quality confirmed the typed factories and bounded retries. Behavior verified the shared uniqueness key, rejection before draws and unchanged JDK API dump. Security traced the caller inputs through the parser and the embedded dictionary and owner-local histories. No new data recipient or privilege. No material issues or systemic findings to index.
- **2026-12-25 — external reviews** — PAL offered clink only. Claude (observed Anthropic `claude-opus-5-5[1m]`, configured model unknown) returned quality COMMENT, behavior COMMENT and security APPROVE initially. All three approved the corrected range within the supplied evidence. Tool read receipts were unavailable, so no independent corroboration is claimed. Codex shared the authoring provider, agy was absent and gemini retired. The Kotlin 2.3.21 Native sources and JS ABI confirm the public constructors take Kotlin options (`0f18022c-a1cc-4c58-9fbc-e3a17a0d5bc0`).
- **2026-12-25 — review dispositions** — Retain the inherited behaviors. Name loads `category`, whose final getter returns `yamlCategory`. FileMimeType loads the FILE snapshot per view, reusing the cached projection. Neither P3 observation warrants changing these identical moves. IdNumber still resolves uniqueness on the template before expanding digits. The task preserves existing uniqueness keys without adding a guarantee about final numbers.
- **2026-12-25 — complete** — Task 27 passed all required production targets and reviews. The three host builds, JVM API, native CLI, documentation and [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/51816022215) passed. Task 28 is next. Publication and tagging remain gated.
- **2026-12-25 — PR follow-up for the PR maintainer** — [Run 51816022174](https://github.com/serpro69/kotlin-faker/actions/runs/51816022174) failed final aggregation. GitHub reported macOS Arm64 capacity constraints for the separate feasibility fixture jobs `Probe ios` and `Probe ios-compiler-floor`. Both had empty runner names and zero steps in attempts 1 and 2. Only those jobs and their dependent result were rescheduled. The production simulator, device link and published probe consumer passed. Check the next PR run for both fixture executions and a successful final result before merge. Reschedule unassigned jobs when capacity returns and investigate any actual test failure separately.

## Task 28: Close composed and locale-special core providers

- **Status:** done
- **Depends on:** Task 27
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Composed providers use the common provider/runtime types closed by Task 27.
- **Docs:** [implementation.md#task-28](implementation.md#task-28)

### Subtasks

- [x] 28.1 Move Address/Internet/Money/PhoneNumber/CurrencySymbol/Separator onto the tested common resolver and utility paths.
  - **2026-12-25 — inherited failure, Task 28 implementer** — [Ubuntu job 160115185618](https://github.com/serpro69/kotlin-faker/actions/runs/51791590485/job/160115185618) failed `FakerIT.kt:38` on `address.countryByName`. In `en/address.yml` line 754, `united_arab_emirates` has an empty value while `country_by_code.AE` names the country. Both the named lookup and the first `countryByName("")` draw from seed 436 returned empty in `3ec83db0-8e60-4e5a-9753-99f180caa8ce`. These files are unchanged by Task 12. The dictionary correction is outside the locale-string port. Review the proposed `AE` value, verify direct and sampled lookups, reconstruct the YAML sources and update the [reviewed payload baseline](../../../../test/fixtures/kmp-feasibility/README.md#updating-the-reviewed-dictionary-baseline) before rerunning the PR suite. Do not weaken the nonempty assertion.
- [x] 28.2 Wire provider composition such as Internet's Name reference and verify typed unique-factory dependencies.
- [x] 28.3 Confirm Person/RandomProvider common signatures are ready for Faker; defer no missing provider type to Task 13.
- [x] 28.4 Run actual common cross-category/phone/currency/money/Internet composition tests on every target.

### Execution context

- **2026-12-25 — observed** — Clean start at `d27c4545933de2af663815187db2c265fad02a85` on `feat/kmp_support`. Task 27 is done. The existing factories pass the owner service and Internet's Name instance. Person accepts the owner's Random and RandomProvider accepts FakerService in common code. Keep the concrete registry on JVM for Task 13. First move the six providers and IPv4 helper, then verify the dictionary correction and add typed composition tests.
- **2026-12-25 — explicitly accepted** — The user approved replacing the empty English UAE code with `AE`, matching the reverse lookup, and updating the consumer fingerprint after direct and sampled checks and full source reconstruction. The user authorized committing and pushing Task 28 to PR #290 for hosted CI.
- **2026-12-25 — verified** — In `253f0ff0-2094-4a50-bab7-b288ceddc2fd`, the reverse lookup returned United Arab Emirates, while the named lookup and the first sampled lookup on seed 436 both returned empty. With the single English value changed to `AE`, both calls passed. Fixture `inventoryInputs generatePayload jvmTest jsNodeTest jsBrowserTest randomCoverageVerification regexCoverageVerification` passed, including reconstruction of all 326 sources in 59 locales (`82748cff-2fff-485d-8b2a-19e8f09aa6ba`).
- **2026-12-25 — reviewed baseline** — Only the English address projection changed among 666 pre-compilation expectations. Its UTF-16 length grew from 22,598 to 22,600. The fixture README's Python reference returned `0d1b53d919a7b527` and the regex inventory retained 122,923 occurrences and 122,872 distinct patterns (`57d59563-3377-44e1-b006-42dd3632214f`). Updated the published consumer expectation and README. The local probe publications, consumer JVM 21 and 11, browser and Node tests and boundary coverage passed (`393ca2fa-ee75-4be6-bc10-c7dceb8d633b`).
- **2026-12-25 — coverage** — Focused JVM tests, API and formatting passed (`3c038bec-3234-4369-9ff1-b9a1f6f957eb`). The first shared coverage run (`68360663-b7bd-4d6c-b5e4-aabca6b6c021`) found two unused internal pattern getters and a branch for a null result from `joinToString`. Both lists are used only inside the IPv4 helper. Make them private and check the two lists without allocating a combined list. Use one domain assembly path that draws a missing name, suffix and optional prefix in that order. The 106-case JVM filter and both JS runners now pass with all 166 lines and 22 branches in the seven moved files covered on JVM. No exclusions added.
- **2026-12-25 — verified locally** — `553173f1f` passed the Python evidence verifier controls, filtered JVM coverage, Node and browser checks, then `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` (`98707172-f7bb-44a1-a0e2-78fa92b0970e`). JDK 11 and 21 each passed 4,606 core cases. Headless Brave and Node each passed 100. The JVM API dump is unchanged. Common metadata lists all six providers, CellPhone, Person and RandomProvider. A distinct seeded Name instance verifies that the cached Internet unique view retains the supplied dependency. All 12 cases are required by the report verifier.
- **2026-12-25 — hosted candidate** — [PR run 51835694410](https://github.com/serpro69/kotlin-faker/actions/runs/51835694410) uses merge `6cf209717` with tree `4e7b191b10d3fc4ce5d39f8d0c6a4197ca7bac1b`, identical to `553173f1f`.
- **2026-12-25 — hosted JVM and JS** — The downloaded production and coverage XML passed the verifier (`006f5d39-e548-4bd8-ad96-c47760770645`, `f454cc58-b5c2-4ad1-8895-d201afec5040`). Each JDK passed 4,606 core cases and Chrome and Node each passed 100. Each runner executed the 12 new cases once. The negative control detected only its injected line and two branches. Recovery and the full run measured 1,361 common lines and 589 branches on JVM with zero misses. JS and iOS establish execution only.
- **2026-12-25 — explicitly accepted** — The user chose to correct the inherited zero-prefix IPv4 pattern and test the retry on every target. A first candidate in `0.0.0.0/8` now consumes another address draw. This changes later seeded results for such sequences. Keep the existing private-address retry and check both the replacement and next random word.
- **2026-12-25 — IPv4 correction verified locally** — The regression reproduced `0.153.70.144` on seed 6 (`670f739f-e5d7-4d0f-9e99-e0a18599bda7`). After removing the stray slash, the same call consumes the reserved address and returns `39.112.148.80`. The following word is `2174459033575661147`. Both JDKs and JS runners passed the new case. The filtered coverage and full local checks above passed at `f91b9ed85` (`7f45d6ff-a4f0-40de-aefc-a2ec612f0be3`), now 4,607 core tests per JDK and 101 on each JS runner. All 13 new cases are mandatory.
- **2026-12-25 — corrected candidate** — All five macOS jobs in the first run ended with no assigned runner or steps. GitHub reported macOS Arm64 capacity constraints. [Run 51838165798](https://github.com/serpro69/kotlin-faker/actions/runs/51838165798) supersedes that run. Merge `b30f6b0ba` has the same Git tree `11450e44e58549005529e4f421710e4d6d093134` as `f91b9ed85`.
- **2026-12-25 — production acceptance** — [Production iOS job 160262560126](https://github.com/serpro69/kotlin-faker/actions/runs/51838165798/job/160262560126) compiled common metadata, ran 101 simulator cases and linked the Arm64 device test binary. The downloaded reports passed the verifier for all five runtimes (`646c984b-6f6c-4e06-a2ed-f3c3f3cb92b4`, `64ae448f-3f80-495e-8478-d10dea66f50e`). JDK 11 and 21 each passed 4,607 core cases. Node, Chrome and the Arm64 simulator each passed 101. All 13 provider cases including the IPv4 retry ran once on each runner. The coverage control again caught only its deliberate gap and recovered to 1,361 lines and 589 branches with zero misses.
- **2026-12-25 — review verification** — The isolated quality and security reviewers identified stack exhaustion after long sequences of zero-prefixed candidates from a caller-supplied Random. A scripted common test reproduced `StackOverflowError` at Internet.kt:50 before reaching a valid result after 20,000 rejections (`c717e57a-926d-44a1-832d-5c142470e671`). Replace recursive calls with iteration, still drawing four octets per candidate. The new test checks the result and 80,004 draws. A cutoff would also reject a finite source whose valid candidate comes after that cutoff.
- **2026-12-25 — verified correction** — At `64b927301`, the 108-case coverage selection and full local checks passed on JDK 11 and 21, Node and headless Brave (`5e3c9803-c4d5-404d-bbb8-f3bba196fbdc`). Each JDK passed 4,608 core cases and each JS runner passed 102. The 14 required composition cases include both seeded retry tests and the long scripted input. The loop retains the existing requirement for an injected source to eventually supply an acceptable address and documents it on `publicIPv4Address`.
- **2026-12-25 — fixture checks** — Both standalone Apple probes and all five [iOS published consumer cases](https://github.com/serpro69/kotlin-faker/actions/runs/51838165798/job/160262560206) passed on `f91b9ed85`. The [JVM/web consumer job](https://github.com/serpro69/kotlin-faker/actions/runs/51838165798/job/160262560191) stopped before staging because Maven Central returned HTTP 403 resolving Kotlin 2.3.21. The loop correction triggers a fresh run of this same fixture.
- **2026-12-25 — explicitly accepted** — The user chose explicit failure after exactly 100,000 rejected IPv4 candidates, even if the next candidate would succeed. This supersedes the unbounded loop on `64b927301`. Use the existing `RetryLimitException`, independently of uniqueness configuration, and preserve the next candidate for a subsequent call.
- **2026-12-25 — final local verification** — The 100,000-candidate limit at `82a1a1520` passed filtered coverage and the full checks (`f2e9cb91-1b6f-4001-acdc-ecdd65e73681`). All 15 composition cases ran on both JVMs and JS runners, among 4,609 cases per JDK and 103 per JS runtime. After 99,999 rejected candidates, the final allowed address succeeds. After 100,000, the exception leaves the next address for the next call. The [JVM/web fixture](https://github.com/serpro69/kotlin-faker/actions/runs/51840499268/job/160269968705) passed on the intermediate loop revision.
- **2026-12-25 — limit verification** — [Run 51841053502](https://github.com/serpro69/kotlin-faker/actions/runs/51841053502) uses merge `6d7877e02` with tree `ad2ab9102794d1cdae378b5dd1119b542e0d865c`, matching `82a1a1520`. Downloaded JVM, JS and coverage results passed the verifier (`2c98b8f1-1261-4bfc-93ca-0cec6703419f`). Each JVM ran 4,609 core cases, and Chrome and Node ran 103 each. All 15 provider cases passed once per runner. Kover measured 1,365 common lines and 591 branches with zero misses, including 170 lines and 24 branches in the seven moved files. [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/51841053510) passed.
- **2026-12-25 — Apple acceptance** — The [final production Apple job](https://github.com/serpro69/kotlin-faker/actions/runs/51841053502/job/160271948365) compiled metadata, linked the Arm64 device test binary and ran all 103 common cases on the Arm64 simulator. The downloaded XML and log passed the case verifier (`ae032551-5bfc-4564-97ff-283bfe686fc9`). Both 100,000-candidate boundary tests ran with the other 13 provider cases. The staged JVM/web consumer also passed. The separate macOS host and three Apple fixture jobs received no runners or steps in attempt 1. GitHub reported capacity constraints. Only those four jobs and final aggregation were rescheduled.
- **2026-12-25 — isolated reviews** — The quality and security reviewers returned COMMENT on `f91b9ed85` for the reproduced stack overflow. Both approved the bounded loop after checking `82a1a1520`. The behavior reviewer approved after checking the owner stream ordering and final Apple evidence. Reviews cover the cumulative 14 changed paths from `d27c45459`, excluding task progress. No new permissions or data recipients were introduced. Actual repository secret settings and artifact retention were outside scope.
- **2026-12-25 — inherited formatting follow-up, unassigned** — Money's existing grouping reverses multi-character separators and can separate the minus sign from the digits, for example `-123` becomes `$-,123` without decimals. Keep this separate from the provider move and approved address fixes because a change would affect existing output. For a dedicated fix, group only the digits, keep separators in their supplied order and verify negative multiples of three digits, Int.MIN_VALUE and multi-character delimiters on all targets.
- **2026-12-25 — external reviews** — PAL offered clink only. Claude (observed Anthropic `claude-opus-5-5[1m]`, configured model unknown) approved quality and security. Behavior moved from COMMENT to APPROVE after the rescheduled fixture jobs passed. Codex shared the authoring provider, agy was absent and gemini retired. External review relied on supplied reports and partial reads of large files, with no verifiable read receipts. No independent corroboration is claimed. Retain the real limit in the two boundary tests, which together took about six seconds on the simulator. The attempt count equals the rejection count on exhaustion. No systemic findings to index.
- **2026-12-25 — complete** — All 20 jobs in [run 51841053502](https://github.com/serpro69/kotlin-faker/actions/runs/51841053502) succeeded on `82a1a1520`, including the [macOS host](https://github.com/serpro69/kotlin-faker/actions/runs/51841053502/job/160279841176), both Apple probes, the published iOS consumer and [final aggregation](https://github.com/serpro69/kotlin-faker/actions/runs/51841053502/job/160285561924). The downloaded minimum-JDK and iOS consumer reports each show five passes with no skips. This also closes Task 27's pending fixture verification. Task 13 is next. Publication and tagging remain gated.

## Task 13: Expose the common Faker facade

- **Status:** done
- **Depends on:** Tasks 27, 28
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-13](implementation.md#task-13)

### Subtasks

- [x] 13.1 Move only Faker and its builder/DSL facade once all property types and runtime dependencies are common.
- [x] 13.2 Finalize public API baselines while retaining JVM-only helper/facade placement.
- [x] 13.3 Add common consumer-style smoke cases for the complete Faker entry point, using already-tested providers.
- [x] 13.4 Verify the facade on all production targets and existing JVM/Java checks; target setup and publication are not hidden in this task.

### Execution context

- **2027-01-01 — observed** — Clean start at `087245e8d964e1426d034ff8a32069045759b818` on `feat/kmp_support`. Tasks 27 and 28 are done. All 17 provider types exposed by `Faker`, `AbstractFaker`, `FakerConfig`, `fakerConfig` and `FakerDsl` are already common. `Faker.kt` uses no JVM type. Its only platform dependency is `@JvmOverloads`, available to common code as `kotlin.jvm.JvmOverloads`. `FakerExt.kt`, `RandomJvm.kt`, `FakerTimestampJvm.kt`, the class generator and `FunctionalUtil` are genuine JVM conveniences and stay in place.
- **2027-01-01 — approach** — Move `Faker.kt` unchanged apart from that import. Preserve the `Faker` constructors and `FakerKt.faker` in the JVM API dump. Add typed cases that use the complete entry point and require them in every runner report.
- **2027-01-01 — baseline** — Ran the new suite against the unmoved JVM facade in a separate clone of `087245e8d` (`177d9912-abd8-4386-8d4e-7f245d5fd8c0`, `38820758-078f-4297-9d63-120e47edd5b4`). Pinned its 17 provider values and the following raw word `7649363419283438802`. The moved facade returns the same sequence. Two concurrent Gradle builds crashed their shared Kotlin daemon in the second capture. Later parallel runs compile one build in process.
- **2027-01-01 — API baseline** — `kotlin-faker.api` is unchanged, including both `Faker` constructors, `Faker$Builder` and `FakerKt.faker`. Common metadata compilation confirms that no public facade signature needs a JVM type.
- **2027-01-01 — verified locally** — `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` passed on the working tree, together with a separate coverage run limited to common tests and the Java builder tests (`2de3028d-18ca-42b2-bf33-6088336d8c0e`). Each JDK passed 4,613 core cases. Node and headless Brave each passed 107. Every required case ran once on each runner, including the four `CommonFakerTest` cases. Both coverage runs measured 1,388 common lines and 591 branches with zero misses. Verifier controls passed on Python 3.12.
- **2027-01-01 — isolated reviews** — Quality and behavior reviewers inspected the three implementation paths against `087245e8d`, excluding progress edits. Both returned COMMENT pending target evidence. Behavior found no defect. Quality identified a P3: comparing the set size of 17 providers of different types could never fail, so caching was checked for two properties only. Security review skipped. The move adds no data handling, access, dependency, logging or privilege change.
- **2027-01-01 — external reviews** — PAL offered clink only. Codex (provider assumed OpenAI from the shipped client name, model not reported) returned quality COMMENT and behavior COMMENT with no findings, pending target evidence. Its command trace shows the criteria and changed files were read. Claude shares the authoring provider, agy was absent and gemini retired.
- **2027-01-01 — review correction** — The case now reads every property twice and asserts identity for all 17. In a disposable copy, replacing the lazy `color` property with a getter failed only that case (`d51c5e25-5b97-48d3-9f37-ab04adf05ec2`). Both reviewers asked about a klib API dump. The repository configures none, so the JVM dump is the only API baseline. No systemic findings to index.
- **2027-01-01 — correction verified locally** — `kmpCoverageCheck kmpJsCheck :kotlin-faker:apiCheck :kotlin-faker:spotlessCheck` passed on the corrected test (same batch) with the counts and coverage above. Only the test changed after the full checks.
- **2027-01-01 — target verification** — [PR run 53116477008](https://github.com/serpro69/kotlin-faker/actions/runs/53116477008) tested merge `06366b8cb` with tree `71abd2807e8a4a9676a117e3fd0b1c9325fc92e3`, identical to `31700d704`. The downloaded JVM, JS, iOS and coverage reports passed the verifier. Each JDK passed 4,613 core cases. Node, Chrome and the iOS Arm64 simulator each passed 107. All four facade cases ran once on each runner with the same seeded values. The [production iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/53116477008/job/164481835521) also compiled common metadata and linked the Arm64 device test binary. Hosted JVM coverage measured 1,388 common lines and 591 branches with zero misses. JS and iOS establish execution only.
- **2027-01-01 — complete** — All 20 jobs passed in the first attempt, including the three hosts, native CLI, both Apple probes, the published consumers and final aggregation. [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/53116477095) passed. This supplies the target evidence both reviews were waiting for. No findings remain open. Task 29 is next. Publication and tagging remain gated.
- **2027-01-01 — history** — The maintainer amended `31700d704` into `32274e9f3`, adding this record and deleting the stale `core/api/core.api`. Code and tests are identical to the verified revision.
- **2027-01-01 — stale dump, unassigned** — `core/api/core.api` predates the module rename and still lists the removed `Faker.randomClass` getter. `apiCheck` reads only `kotlin-faker.api`. Left in place because it was already unused before this task. `:kotlin-faker:apiCheck` also passes with the file deleted. Commit the deletion once the maintainer confirms it.

## Task 29: Consume actual core publications before domain migration

- **Status:** done
- **Depends on:** Task 13
- **Size:** M
- **Can run in parallel with:** —
- **Dependency rationale:** Requires the complete common facade; this is production publication evidence, unlike Task 4's minimal probe.
- **Docs:** [implementation.md#task-29](implementation.md#task-29)

### Subtasks

- [x] 29.1 Stage actual core artifacts and prepare the shared opt-in domain convention: portable targets/tests, common api(core), and JVM-only testHelper; keep remote publication gated.
- [x] 29.2 Point the external consumer harness at these coordinates, with no copied runtime/provider code or project substitution.
- [x] 29.3 Compile/run JVM/KMP consumers at declared minimum Kotlin floors and verify Maven/JVM fallback separately from Gradle metadata discovery.
- [x] 29.4 Verify root-POM behavior, resource removal and absence of probe APIs/scaffolding in JAR/klib/source/API surfaces; compile the domain convention and test actual core paths.

### Execution context

- **2027-01-01 — observed** — Clean start at `32274e9f3c165fa44dd45e715d9b34f39f748059`. Task 13 is done. `:kotlin-faker:publishAllPublicationsToRootBuildDirRepository` stages root, JVM, JS and both iOS publications on Linux (`23ffa948-2910-4413-b83a-fd4d1bf8a41f`). The version came from Git as `2.1.0-SNAPSHOT`. The root POM has one compile dependency on `kotlin-faker-jvm`. The root module metadata redirects to all four targets.
- **2027-01-01 — approach** — Repoint the retained `consumer/` build at staged core instead of adding a second harness. Add a JVM Kotlin/Java project that runs with Gradle metadata and with POMs only, and a Maven project that reuses the Java tests. Check archives and metadata with a script that CI also runs. Add the domain convention and try it on a real module in a disposable copy, because Task 14 is the first adopter.
- **2027-01-01 — inherited defect found and fixed** — The first Maven run could not resolve `kotlin-stdlib-common:2.3.21:jar`. Kotlin publishes only its POM and module file. The JAR is also absent at 2.1.21, the version before this migration (`9cc2ac78-f719-4e5e-bd49-28875a3e8946`), so the defect predates it. Gradle consumers never request that JAR. Removed the entry from the shared `kotlin` bundle, which every published module uses. `kotlin-stdlib` already supplies these declarations. The same Maven build then passed.
- **2027-01-01 — root POM decision** — Keep the JVM redirect in `Publishing.kt`. Maven and POM-only Gradle both reach `kotlin-faker-jvm` and its dependencies through it. Gradle metadata selects `jvmRuntimeElements-published` and POM-only resolution selects `runtime`. `:jvm:test` asserts the variant in each mode.
- **2027-01-01 — consumer floors** — The Kotlin 2.3.20 compiler compiled common metadata, JVM and JS code against core built with 2.3.21. Core requires stdlib 2.3.21. All 17 providers returned core's reviewed seeded values. All 59 locales resolved on JVM 11 and 21, Node and headless Brave (`d204606b-f261-423a-8a28-12419b7df142`, `65f25d98-19b7-4991-a140-8aca31dcb3e5`, `cb0b41d5-5b79-49d4-9149-28a48d143d47`).
- **2027-01-01 — verifier controls** — `verify_core_publication.py` accepted the staged repository. `test_core_publication.py` alters copies of it and requires 12 rejections: old YAML or JSON dictionaries, probe code in a JAR, klib, sources or common metadata, a resource in the Javadoc JAR, a changed checksum, a missing target, a wrong POM dependency or packaging, and two staged versions. CI runs these controls after staging.
- **2027-01-01 — domain convention** — `faker-multiplatform-provider-conventions` adds common `api` on core and keeps `testHelper` in `jvmTest`. In a disposable copy, books moved to `commonMain` with only a `kotlin.jvm.JvmOverloads` import added. It compiled for all targets and passed 230 JVM tests. Each published variant exposes the matching core artifact and none mentions `testHelper` (`aa9b6159-72f7-4c67-b912-e8936799dbb6`). Task 14 should expect that import.
- **2027-01-01 — fixture** — The local probe publication and its `MechanismProbe` wrapper are retired. `PayloadTest` now pins the reviewed `0d1b53d919a7b527` fingerprint and runs on every fixture target.
- **2027-01-01 — verified locally** — `-PkotlinFaker_enableCli kmpCoverageCheck kmpJsCheck :kotlin-faker:compileCommonMainKotlinMetadata :kotlin-faker:verifyEmbeddedDictionaries apiCheck spotlessCheck jvmTest test :cli-bot:check` passed after the bundle change (`aa9b6159-72f7-4c67-b912-e8936799dbb6`). The fixture's own JVM, Node and browser suites passed (`cb0b41d5-5b79-49d4-9149-28a48d143d47`).
- **2027-01-01 — isolated reviews** — Quality, behavior and security reviewers returned COMMENT on the candidate against `32274e9f3`, with no P0 or P1 and no broken requirement. Hosted and iOS runs were missing. Codex through PAL clink (provider assumed OpenAI, model not reported) also returned COMMENT for all three. Claude shares the authoring provider, agy was absent and gemini retired. The supplied patch omitted the `MechanismProbe.kt` deletion by mistake. Two reviewers confirmed that nothing references it.
- **2027-01-01 — review corrections** — Maven can fall back to Central, so compare the POM and JAR it resolved with the staged bytes (P2/P3, four reviews). Scan the Javadoc JARs, which Gradle metadata does not list (P2). Drop `-PcoreVersion`, which the verifier and Maven could not follow, and require one staged version everywhere (P2/P3, three reviews). Match whole package names, commit the rejection tests and give the JS locale case core's 10-second limit (P3). With the old prefix match restored, the new boundary case fails.
- **2027-01-01 — explicitly accepted** — Two reviewers rated the narrow consumer trigger P2. A PR that changes seeded values could pass, then break the next PR that selects the job. The user chose to run the consumer jobs for every `core/` change. They also run for `buildSrc/`, the version catalog and the publication scripts. These changes skip the five probe jobs, which still run for dictionary and fixture inputs.
- **2027-01-01 — inherited CI exposure, maintainer** — `validate-api` and `gradle-check` in `pr.yml` pass repository secrets to build code from same-repository pull requests. Only the Maven Central username and password are set. The signing and build-cache variables are empty. Fork pull requests receive none, and only the maintainer can push branches. The 53 retained failure artifacts contain no heap dump and no mention of these variables, and the inspected job log masks the password. These jobs never publish, so the user chose to remove `secrets: inherit` from both and stop uploading `**/*.hprof`, which could capture the credentials. The consumer job receives no secrets and a read-only token.
- **2027-01-01 — hosted verification** — [PR run 53124032622](https://github.com/serpro69/kotlin-faker/actions/runs/53124032622) tested merge `5cd373479` with the same tree as `38e133b43`. The downloaded reports passed the consumer verifier. The [iOS consumer](https://github.com/serpro69/kotlin-faker/actions/runs/53124032622/job/164505581375) compiled common metadata, ran all four cases on the Arm64 simulator and linked the device test binary. The [JDK 11 job](https://github.com/serpro69/kotlin-faker/actions/runs/53124032622/job/164505581420) passed with Gradle metadata, POM-only resolution and Maven, which used the staged bytes. The [JVM and web job](https://github.com/serpro69/kotlin-faker/actions/runs/53124032622/job/164505581352) passed on JVM 21, Node and Chrome and rejected every altered publication. The consumer jobs took between 4.7 and 7.5 minutes.
- **2027-01-01 — CI exposure closed** — `38e133b43` removes `secrets: inherit` from both PR jobs and the heap dump upload. Both Maven Central variables are empty in the new API job log, and the PR checks pass without them.
- **2027-01-01 — complete** — All 20 jobs passed in the first attempt, and so did [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/53124032612). This supplies the hosted evidence the reviews were waiting for. No findings remain open. Publication and tagging remain gated.

## Task 14: Port books and education providers

- **Status:** done
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 15, 16, 17, 18, 19
- **Docs:** [implementation.md#task-14](implementation.md#task-14)

### Subtasks

- [x] 14.1 Move `faker/books` and `faker/edu` implementations to common sources and expose core through common API dependencies.
- [x] 14.2 Adapt nested education/book factories and additional constructor dependencies; preserve cross-category name lookup.
- [x] 14.3 Add common invocation cases and focused nested/fallback/seeded tests for both modules.
- [x] 14.4 Extend the actual-artifact consumer with books/education variants; the probe contains no domain implementation to retire.

### Execution context

- **2027-01-01 — observed** — Clean start at `b9799be4b5f30192f4927db810665fe563872cf0`. Task 29 is done. Every provider in both modules already uses typed factories from Task 7, so 14.2 needs no factory change. The only platform reference is `@JvmOverloads`. `Dune` receives the owner's `RandomService`. `Educator`, `Tertiary`, `Science` and `Tolkien` create nested providers.
- **2027-01-01 — approach** — Write the shared suites first and run them against the unmoved JVM modules in a separate clone to record the seeded values. Then move the sources and apply the Task 29 convention. Extend the published consumer and the execution and publication verifiers, which cover only core today.
- **2027-01-01 — baseline** — Ran the new suites against the unmoved modules in a clone of `b9799be4b` (`5441e4b0-38df-4490-a409-5efd04a83320`). Pinned one seeded value for each of the 92 generator functions. A Python model built only from the YAML files and `random_reference.py` returned the same 92 values, so the pins do not rest on Kotlin output alone.
- **2027-01-01 — move** — All 14 provider files moved unchanged. `BooksFaker.kt` and `EduFaker.kt` gained the `kotlin.jvm.JvmOverloads` import. Both active JVM API dumps are unchanged. Published variants now depend on core at the same version. Previously users had to add core themselves.
- **2027-01-01 — verifiers** — `verify_kmp_execution.py` requires every `@Test` function found in a domain module's common sources once per runner. Core keeps its pinned list. `verify_core_publication.py` checks books and education artifacts and requires each variant and POM to depend on the matching core. The KMP consumer declares only the two domain modules, so core must arrive through them. `:jvm` and Maven still declare core.
- **2027-01-01 — verified locally** — `kmpCoverageCheck kmpJsCheck`, common metadata and iOS klib compilation passed (`758ff051-683c-44b0-bbcf-903a6134cbec`). Repository-wide `apiCheck spotlessCheck jvmTest test :cli-bot:check` passed in a copy of the candidate (`df0b9d51-1615-488d-8737-212ffa1a3f1f`). Common tests alone cover 198 books and 105 education lines on JVM with zero misses and no branches (`b0467e5c-0630-49dc-9379-8c0c69536a61`).
- **2027-01-01 — published artifacts** — All target publications of the three modules passed the verifier, which rejected every altered copy. The Kotlin 2.3.20 consumer passed six cases each on JVM, Node and headless Brave. A one-off Maven and Java project declaring only the two domain artifacts resolved core from staging and passed. It is not committed because Task 21 owns Maven and BOM consumers.
- **2027-01-01 — reviews** — Isolated quality and behavior reviewers returned COMMENT with no P0 or P1. Codex through PAL clink (provider assumed OpenAI, model not reported) returned quality REQUEST_CHANGES and behavior COMMENT. Claude shares the authoring provider, agy was absent and gemini retired. All four found the provider move correct and lacked iOS evidence. Security review skipped. The change adds no data handling, privilege or external dependency, and the consumer jobs still receive no secrets.
- **2027-01-01 — review corrections** — The consumer called domain code only from tests, so its common metadata compilation never checked books or education (P2/P3, two reviewers). `DomainConsumer.kt` now does. Added the three-part education path to the consumer (P3), rejection cases for mixed versions and a missing klib package (P3), and one call through every unique view.
- **2027-01-01 — corrections verified locally** — Books now has nine common cases and education eight. Each passed once on JDK 11 and 21, Node and headless Brave, with coverage, API, formatting and iOS test compilation (`9dd11659-6ad6-4d6b-9f34-f35225490abe`). The consumer and both script controls passed with their corrections (`823c401f-dcd4-4bc1-a60a-cd78e570de14`). No production source changed after the reviews.
- **2027-01-01 — declined** — Codex based REQUEST_CHANGES on the verifier requiring one version for all modules (P2). No current build can mix versions: semantic versioning has no per-module setup, tags are not per module and all 15 staged artifacts share `2.1.0-SNAPSHOT`. Mixed versions would fail loudly. Recorded under [Task 21](#task-21-verify-the-complete-publication-and-bom-graph). `SeededFamiliesTest` overlaps the new suite and stays, because the design keeps existing JVM specs.
- **2027-01-01 — explicitly accepted** — The maintainer chose to fix the hand-maintained module lists. `stagePortableModules` and `stagePortableJvmModules` stage every module that uses the portable convention. The consumer dependencies and the verifier read the same `modules.json`. The verifier finds each entry point in the sources and fails until the consumer's `commonMain` uses it. Tasks 15–19 only add calls to `DomainConsumer.kt` and `PublishedDomainTest.kt`. A PR that moves a module without them fails.
- **2027-01-01 — module lists verified** — `:clean stagePortableJvmModules` staged exactly the three modules' root and JVM artifacts. JDK 11 passed with Gradle metadata, POM-only resolution and Maven. In a disposable copy, switching lorem to the portable convention staged it automatically. The verifier then rejected it, first for having no common entry point and, after the move, because the consumer did not use it (`b8d46491-cb3a-419d-9d7a-5f893f18bada`). Full staging, all altered-copy controls and the JVM, Node and browser consumers passed (`ea7aa75c-75a4-44e9-ba4d-f7dff4f4aea7`, `e91ccf53-00af-4516-89a5-a4c5154868d2`).
- **2027-01-01 — stale dumps, maintainer** — 19 dumps in the domain and extension modules are unused since the module rename, including `books.api` and `edu.api`. `apiCheck` passed in a copy without them (`302aede9-40af-4094-8fce-ed60ac190689`). The maintainer deleted them.
- **2027-01-01 — iOS acceptance** — [PR run 53150626167](https://github.com/serpro69/kotlin-faker/actions/runs/53150626167) tested `78d4f3e01`. The downloaded reports show 107 core, nine books and eight education cases on the Arm64 simulator, each once with no failures or skips. Common metadata compiled and all three device test binaries linked. The [iOS consumer](https://github.com/serpro69/kotlin-faker/actions/runs/53150626167/job/164588801744) passed all six cases, compiled common metadata and linked. The other consumers, all five probes, JVM, JS, API, native CLI, Ubuntu, Windows and CodeQL passed.
- **2027-01-01 — coverage control corrected** — The [coverage job](https://github.com/serpro69/kotlin-faker/actions/runs/53150626167/job/164588801532) failed in its disposable build. The control replaced every project version after evaluation, so core wrote `kotlin-faker-jvm-0.0.0.jar` while books and education looked for the original name. Core had no portable dependents before this task. Local checks missed it because they ran only the control's unit test. The control now overrides the version only for the two staging runs. Real builds never change versions this way.
- **2027-01-01 — inherited test failure corrected** — The [macOS check](https://github.com/serpro69/kotlin-faker/actions/runs/53150626167/job/164589827273) drew the literal title `#REHASH`, already recorded under Task 18. Allow that title and `#HappyHolograms`, and verify that placeholders still fail.
- **2027-01-01 — corrections verified locally** — The complete coverage control passed in a clean clone (`9a86b28a-2d17-43ce-997e-2722bd96a04d`). It rejected only the injected line and two branches, then recovered to 1,388 core, 198 books and 105 education lines with zero misses. TV suites passed 423 cases on each JDK, along with five other modules that use the shared checker (`782ea910-42ec-421b-968f-c34891276c3d`). The next PR run must pass coverage and final aggregation before this task closes.
- **2027-01-02 — hosted acceptance, complete** — [PR run 53194494692](https://github.com/serpro69/kotlin-faker/actions/runs/53194494692) tested `23fcf4adc`. In the first attempt the [coverage job](https://github.com/serpro69/kotlin-faker/actions/runs/53194494692/job/164727286189), macOS, Ubuntu, Windows, iOS and every consumer job passed. GitHub never assigned a macOS runner to the iOS probe ("The job was not acquired by Runner of type hosted"), so that job ran nothing and final aggregation failed. Rerunning the failed jobs on the same commit passed the [iOS probe](https://github.com/serpro69/kotlin-faker/actions/runs/53194494692/job/164977804748) and [final aggregation](https://github.com/serpro69/kotlin-faker/actions/runs/53194494692/job/164979364851). [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/53194494715) passed. No findings remain open.

## Task 15: Port commerce and technology providers

- **Status:** done
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 14, 16, 17, 18, 19
- **Docs:** [implementation.md#task-15](implementation.md#task-15)

### Subtasks

- [x] 15.1 Move `faker/commerce` and `faker/tech` to common sources/dependencies and typed factories.
- [x] 15.2 Adapt Finance/Bank/Company/Vehicle behavior to the common utilities without losing argument/preprocessing semantics. Replace IBAN last-field string parsing with named `bban_pattern` access per [Task 2's map-order follow-up](feasibility.md#migration-follow-up-map-order-and-iban-extraction).
- [x] 15.3 Cover every shared function through typed cases and focused banking/card/plate pattern tests. Retain Task 26's `Lime #5` literal exception and add deterministic coverage of that literal and a genuinely unresolved placeholder per [the recorded CI failure](feasibility.md#separate-inherited-repository-check-failure).
- [x] 15.4 Verify published variants and seeded/semantic behavior on JVM, JS and iOS.

### Execution context

- **2027-01-02 — observed** — Clean start at `23fcf4adc7de1b6d6a27602067f0c8a2e0d94d8c`. Earlier tasks already gave every provider typed factories, `Bank` named `bban_pattern` access and the test helper its `Lime #5` exception. `@JvmOverloads` is the only platform reference in the moved code.
- **2027-01-02 — baseline** — A Python model built only from the YAML files, `random_reference.py` and Python's own regex parser predicted one seeded value for each generator call, 94 in commerce and 87 in technology. The unmoved JVM modules returned all 181 (`e22611fb-28a4-44f8-9373-73028e8aafcf`). The model also gives the card and Montana plate values that `FinanceIT` and `VehicleIT` already pinned.
- **2027-01-02 — move** — 20 commerce and 12 technology provider files moved unchanged. The two entry points gained the `kotlin.jvm.JvmOverloads` import. Both JVM API dumps are unchanged. Published variants now bring in core.
- **2027-01-02 — Invoice stays in `jvmMain`** — Nothing can create `Invoice`: its constructor is internal, `CommerceFaker` has no property for it and both functions are deprecated as errors. Moving it would publish an unusable class on three more targets. Move it when the provider is implemented.
- **2027-01-02 — focused tests** — The common suites check all 68 BBAN lengths, every card type, all 50 state plates, four regional plate formats, VAT and barcode templates, argument keys and locale fallback. Fixed seeds return `Lime #5`, `F#` and a serial number containing `#` unchanged. `CommerceFakerIT` accepts that strain and rejects four unresolved placeholders.
- **2027-01-02 — test regex corrected** — One technology case failed only on Node and the browser, with the correct value. Kotlin/JS `Regex.matches` checks only the first alternative that matches a prefix. The suites now anchor patterns as `^(?:…)$`, as `RegexCorpusTest` does.
- **2027-01-02 — verified locally** — Repository-wide `kmpCoverageCheck kmpJsCheck apiCheck spotlessCheck jvmTest test :cli-bot:check` passed apart from that case (`6b4e85ba-b154-449b-b25c-883aea024c7d`). After the corrections, 13 commerce and 12 technology cases each passed once on JDK 11 and 21, Node and headless Brave, with coverage, API, formatting and iOS test compilation (`ef26ef6f-b145-4a2c-a671-f717ade7b62a`). Common coverage is 303 commerce lines with two branches and 211 technology lines, with zero misses. The complete coverage control passed (`48e9334d-50f5-4e67-bbb6-fc61b33ccd0c`).
- **2027-01-02 — published artifacts** — All 20 target publications of the five modules passed the verifier, which rejected every altered copy. The Kotlin 2.3.20 consumer passed seven cases each on JVM, Node and headless Brave. `patternProvidersUsePublishedGrammarAndArguments` covers both new modules.
- **2027-01-02 — reviews** — Isolated quality and behavior reviewers returned COMMENT with no P0–P2. Codex through PAL clink (provider assumed OpenAI, model not reported) returned quality APPROVE and behavior COMMENT. Claude shares the authoring provider and agy was absent. All found the move correct. Their open evidence was the JS rerun and published consumer, since supplied above, and iOS. Security review skipped. The change adds no data handling, privilege or external dependency.
- **2027-01-02 — review corrections** — No test proved that `ticker(NYSE)` reads the NYSE list, and the checks for separate unique histories could not fail (P3). Both exchanges are now pinned. Two countries and two states that share a template prove that histories are separate.
- **2027-01-02 — inherited behavior recorded, maintainer** — These predate the move and are unchanged. `dessert.dessert()` returns a function instead of text. `finance.vatNumber("MX")` in `es-MX` and `vehicle.licensePlate()` in `es` return the unexpanded pattern, because neither calls `regexify()`. A second `unique` call for a country or card type with one template throws `RetryLimitException`, because uniqueness applies before digits are drawn. Decide separately whether to fix them in the major release.
- **2027-01-02 — pending** — iOS simulator execution, device linking and the hosted jobs need a push. Close 15.4 and the task after the PR run passes the iOS job, the iOS consumer and final aggregation.
- **2027-01-02 — hosted acceptance, complete** — [PR run 53280695530](https://github.com/serpro69/kotlin-faker/actions/runs/53280695530) passed every job on `4b2a2fe3b` in its first attempt. The [iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/53280695530/job/165002610880) ran 13 commerce and 12 technology cases on the Arm64 simulator, compiled common metadata and linked both device test binaries. The [iOS consumer](https://github.com/serpro69/kotlin-faker/actions/runs/53280695530/job/165002610919) passed all seven cases and linked. [Final aggregation](https://github.com/serpro69/kotlin-faker/actions/runs/53280695530/job/165012933848) and [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/53280695422) passed. No findings remain open.

## Task 16: Port creatures, games and Japanese media

- **Status:** done
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 14, 15, 17, 18, 19
- **Docs:** [implementation.md#task-16](implementation.md#task-16)

### Subtasks

- [x] 16.1 Move `faker/creatures`, `faker/games` and `faker/japmedia` to common sources/dependencies and explicit factories.
- [x] 16.2 Preserve primary/secondary aliases, nested properties and Unicode values.
- [x] 16.3 Register typed invocation cases for every shared function and retain focused behavior tests.
- [x] 16.4 Verify all three artifacts and cross-target seeded results; split newly discovered non-mechanical work before expanding this task.

### Execution context

- **2027-01-02 — observed** — Clean start at `4b2a2fe3bc833a38451fd7b8e219c4376dd3b790`. Task 15 waits only for its hosted run, and Task 16 depends on Task 29. All providers already have typed factories. `@JvmOverloads` is the only platform reference in the moved code.
- **2027-01-02 — seeded model, maintainer** — The maintainer asked to commit the Python model with this task. `provider_reference.py` covers all seven portable domain modules, including secondary files and child references such as `#{Bird.geo}`. It reproduced the 273 values already pinned for books, education, commerce and technology. It is an offline tool like `random_reference.py`, so CI does not run it.
- **2027-01-02 — baseline** — The model predicted one seeded value for each generator call: 67 for creatures, 180 for games and 47 for Japanese media. The unmoved JVM modules returned all 294 (`b9a5d48e-6b45-46ce-80da-09559e46df54`).
- **2027-01-02 — move** — 44 provider files moved unchanged. The three entry points gained the `kotlin.jvm.JvmOverloads` import. All JVM API dumps are unchanged. `Dota` keeps 38 functions deprecated as errors. The reflective JVM test skips them, so the common suite calls them with `@Suppress("DEPRECATION_ERROR")` to meet the coverage rule.
- **2027-01-02 — focused tests** — The suites cover mismatched file and key names, nested providers, exhausted unique values, Unicode text and per-file locale fallback. The six Dragon Ball planets that contain `#` stay unchanged, and `JapaneseMediaFakerIT` rejects four unresolved placeholders.
- **2027-01-02 — repeated browser cases corrected** — Local parallel runs sometimes reported a module's browser suite two or three times, which `verify_kmp_execution.py` rejects. All Karma servers used the same default port. After one stopped, its browser could reconnect to another module's server and run that suite again. Rerunning the eight browser tasks reproduced it on the second attempt. Each server now gets a free port from the operating system. Nine parallel runs then reported every case once. Core's 10-second timeout moved to the same shared directory, `gradle/karma.config.d`.
- **2027-01-02 — verified locally** — Repository-wide `kmpCoverageCheck kmpJsCheck apiCheck spotlessCheck jvmTest test :cli-bot:check` passed. Creatures has eight common cases, games nine and Japanese media eight. Each passed once on JDK 11 and 21, Node and headless Brave. Common coverage is 139 creatures, 440 games and 170 Japanese media lines with zero misses. The complete coverage control passed.
- **2027-01-02 — local test process failure** — One `edu:jvmMaxJdkTest` process ran out of heap in Kotest's classpath scan before any test started. It had passed in the previous full run and passed when rerun. The scan uses a thread for each of this machine's 16 cores within Gradle's default 512 MB. Raise the test heap if it happens again or in CI. Owner unassigned.
- **2027-01-02 — published artifacts** — All 32 target publications of the eight modules passed the verifier, which rejected every altered copy. The Kotlin 2.3.20 consumer passed eight cases each on JVM, Node and headless Brave.
- **2027-01-02 — reviews** — Isolated quality and behavior reviewers returned COMMENT. Codex through PAL clink (provider assumed OpenAI, model not reported) returned COMMENT for both. None found a defect in the move. Claude shares the authoring provider and agy was absent. Their open evidence was execution results, since supplied above, and iOS. The Karma fix came later and was checked directly. Security review skipped. The change adds no data handling, privilege or published dependency. PyYAML is used only by the offline script.
- **2027-01-02 — review corrections** — The model would have hung on an unbounded pattern and now rejects it (P3). Drawing all 90 planets within the default retry limit depended on the seed, so that test raises the limit (P3).
- **2027-01-02 — pending** — iOS simulator execution, device linking and the hosted jobs need a push. Close 16.4 and the task after the PR run passes the iOS job, the iOS consumer and final aggregation.
- **2027-01-02 — hosted acceptance, complete** — [PR run 53284077872](https://github.com/serpro69/kotlin-faker/actions/runs/53284077872) passed all 20 jobs on `1df2336b5` in its first attempt. The [iOS job](https://github.com/serpro69/kotlin-faker/actions/runs/53284077872/job/165013286136) ran eight creatures, nine games and eight Japanese media cases on the Arm64 simulator and linked the device test binaries. The [iOS consumer](https://github.com/serpro69/kotlin-faker/actions/runs/53284077872/job/165013286272) passed all eight cases and linked. The [JS job](https://github.com/serpro69/kotlin-faker/actions/runs/53284077872/job/165013286207) counted each Node and browser case once with the new Karma ports. [Final aggregation](https://github.com/serpro69/kotlin-faker/actions/runs/53284077872/job/165021854952) and [CodeQL](https://github.com/serpro69/kotlin-faker/actions/runs/53284077803) passed. No findings remain open.

## Task 17: Port databases, humor, lorem and miscellaneous providers

- **Status:** in-progress
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 14, 15, 16, 18, 19
- **Docs:** [implementation.md#task-17](implementation.md#task-17)

### Subtasks

- [x] 17.1 Move the four modules to common sources/dependencies and explicit factories.
- [x] 17.2 Preserve arguments, defaults and literal content that resembles expression syntax.
- [x] 17.3 Add typed invocation coverage and punctuation/hash/Unicode regression cases.
- [ ] 17.4 Verify published variants and deterministic behavior for every module on each target.

### Execution context

- **2027-01-02 — observed** — Clean start at `a8d8968b027d9d7c8ea08e7cc1b3a66d6784dbd0`. Tasks 15 and 16 are done, and Task 17 depends on Task 29. All providers already have typed factories. `@JvmOverloads` is the only platform reference in the moved code.
- **2027-01-02 — baseline** — `provider_reference.py` now covers the four modules and can draw a nested key, which `license()`, `familial()` and `punctuation()` need. It predicted one seeded value for each generator call: nine for databases, eight for humor, 33 for lorem and 28 for misc. The unmoved JVM modules returned all 78 (`3a480b96-3a54-430f-8175-ec47f1a2b38b`), and the seven earlier lists still match.
- **2027-01-02 — move** — 28 provider files moved unchanged. The four entry points gained the `kotlin.jvm.JvmOverloads` import. All JVM API dumps are unchanged. Published variants now bring in core.
- **2027-01-02 — object IDs depend on the clock** — `mongodbObjectId()` takes no reference time, so a seed alone cannot pin it. Its test reads the clock before and after the call and accepts only the IDs that core's `randomPastDate` gives for those times with the same seed.
- **2027-01-02 — focused tests** — The suites keep `#chuck and #norris`, `π`, `$100`, `5$`, Markdown markers, a single space, Spanish punctuation and line breaks unchanged. They cover all 51 license keys, literal characters in license templates, separate unique histories, collation text and per-key locale fallback. `Lorem.multibyte()` is deprecated as an error and is called with `@Suppress("DEPRECATION_ERROR")` to meet the coverage rule.
- **2027-01-02 — reviews** — Isolated quality and behavior reviewers returned COMMENT. Codex through PAL clink (provider assumed OpenAI, model not reported) returned COMMENT for both. None found a defect in the move. Claude shares the authoring provider, agy was absent and gemini is retired. Their open evidence was the published consumer, since supplied below, and iOS. Security review skipped. The change adds no data handling, privilege or external dependency.
- **2027-01-02 — review correction** — Two suites imported a `fakerConfig` function that they never used (P3). Removed.
- **2027-01-02 — inherited behavior recorded, maintainer** — These predate the move and are unchanged. Decide separately whether to fix them in the major release.
  - `mongodbObjectId()` does not pad its timestamp. Times before July 1978, about 15% of draws, give fewer than 24 digits. To fix it, pad to eight digits and tighten the test's pattern. An optional reference time would also make it reproducible.
  - A second `drivingLicense.unique` call for a state with one template throws `RetryLimitException`, because uniqueness applies before digits are drawn. Task 15 recorded the same for bank accounts and cards.
  - `military.marinesRank()` and `spaceForceRank()` return empty text in `es-AR`, because that dictionary defines them as empty.
- **2027-01-02 — verified locally** — Repository-wide `kmpCoverageCheck kmpJsCheck apiCheck spotlessCheck jvmTest test :cli-bot:check` passed, reusing current results for unchanged modules (`00a88d2c-9566-42cb-8927-2efa73eb232b`). After the correction, eight databases, seven humor, seven lorem and ten misc cases each passed once on JDK 11 and 21, Node and headless Brave, with coverage, API, formatting and iOS test compilation (`5df3696d-1640-45b6-b388-63f2c6b62a5a`). Common coverage is 81, 61, 119 and 106 lines with zero misses. The complete coverage control passed (`f6af3d8c-1d1a-458e-a1d2-8d85455dd9e7`).
- **2027-01-02 — published artifacts** — All 48 target publications of the 12 modules passed the verifier, which rejected every altered copy. The Kotlin 2.3.20 consumer passed nine cases each on JVM, Node and headless Brave (`a4baf9ac-7cc7-4d14-8494-fa8348c7cdc3`). `literalTextAndArgumentsArePublished` covers the four new modules.
- **2027-01-02 — pending** — iOS simulator execution, device linking and the hosted jobs need a push. Close 17.4 and the task after the PR run passes the iOS job, the iOS consumer and final aggregation.
- **2027-01-02 — first hosted run, incomplete** — [PR run 53323337449](https://github.com/serpro69/kotlin-faker/actions/runs/53323337449) on `a6246d6c7` could not pass. GitHub never assigned a macOS runner to the feasibility iOS probe, and the Windows check hit a 2-second Node timeout that Task 18 corrects. Close this task on the Task 18 run, which contains the same code.

## Task 18: Port movies, music and television providers

- **Status:** in-progress
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 14, 15, 16, 17, 19
- **Docs:** [implementation.md#task-18](implementation.md#task-18)

### Subtasks

- [x] 18.1 Move `faker/movies`, `faker/music` and `faker/tvshows` to common sources/dependencies, retaining current package names.
- [x] 18.2 Adapt factories and nested providers and preserve dedicated behavior tests such as Star Wars cases.
  - **2026-12-13 — inherited test issue, Task 18 implementer** — [Ubuntu before Task 10](https://github.com/serpro69/kotlin-faker/actions/runs/49142580074/job/151171421186) rejected the literal episode title `#HappyHolograms`. The unrelated TV provider stays outside the utility port. Test both that title and `#REHASH` from `south_park.yml` as literals for `southPark.episodes`, and verify that an actual unresolved placeholder still fails.
  - **2027-01-01 — resolved in Task 14** — `#REHASH` blocked the PR. `TvShowsFakerIT` now covers both titles and three unresolved placeholders.
- [x] 18.3 Cover every shared function with typed common invocations and seeded cases.
- [ ] 18.4 Verify all three published modules execute on every advertised target.

### Execution context

- **2027-01-02 — observed** — Clean start at `a6246d6c70f87c40e2ec62f6403802f139d50e94`. Task 17 waits only for its hosted run, and Task 18 depends on Task 29. All providers already have typed factories. `@JvmOverloads` is the only platform reference in the moved code.
- **2027-01-02 — baseline** — `provider_reference.py` now covers the three modules. It predicted one seeded value for each generator call: 76 for movies, 61 for music and 121 for TV shows. The unmoved JVM modules returned all 258 (`09651667-e306-4899-b5ed-91f00736a648`), and the 11 earlier lists still match.
- **2027-01-02 — move** — 71 provider files moved unchanged. The three entry points gained the `kotlin.jvm.JvmOverloads` import. TV shows keep the `io.github.serpro69.kfaker.tv` package. All JVM API dumps are unchanged. Published variants now bring in core.
- **2027-01-02 — focused tests** — `StarWarsTest` and `TvShowsFakerIT` stay in `jvmTest`. The common suites cover Star Wars names and call signs, every Tron argument and its draw order, the three opera languages, per-key locale fallback and literal text. That text includes `#REHASH`, `#HappyHolograms`, `S#arp`, `Wa$$up`, `NP#`, `$pringfield` and titles that start or end with a space.
- **2027-01-02 — publication control corrected** — `test_core_publication.py` used `tvshows` as its example of a module that is not staged yet, so this move broke it. It now uses an invented module, and later moves cannot break it.
- **2027-01-02 — Node timeout corrected** — The [Windows job](https://github.com/serpro69/kotlin-faker/actions/runs/53323337449/job/165138020062) for Task 17 stopped `CommonMiscFakerTest.statesSelectTheirOwnLicenseTemplates` on Node at Mocha's default 2 seconds. The case takes 48 ms locally. Only core had the 10-second Node limit, although every module already had it for browsers. The limit moved from core to `faker-multiplatform-conventions`.
- **2027-01-02 — reviews** — Isolated quality and behavior reviewers returned COMMENT. Codex through PAL clink (provider assumed OpenAI, model not reported) returned COMMENT for both. Its first quality request failed before reaching the model, because Codex refuses directories outside a Git repository. None found a defect in the move. Claude shares the authoring provider, agy was absent and gemini is retired. Their open evidence was the published consumer, since supplied below, and iOS. The publication control and Node timeout changes came later and were checked directly. Security review skipped. The change adds no data handling, privilege or external dependency.
- **2027-01-02 — review corrections** — The Korean check rebuilt its Faker for each draw and saw one value 26 times (P3, three reviews). It now draws all 26 groups. Two opera comments and a test name claimed more than the test showed (P3). One raised retry limit was unnecessary (P3).
- **2027-01-02 — inherited behavior recorded** — These predate the move and are unchanged. Decide separately whether to fix them in the major release. Owner unassigned.
  - `opera.unique.german` and the other two languages return ordinary providers. Use `opera.german.unique`.
  - `tron.unique` draws an omitted argument once, outside the retry loop. After `bit` is used, a call that draws `OTHER` throws `RetryLimitException` while other types still have values.
  - `starWars.unique.callSign()` has 18 results, because uniqueness applies before digits are drawn. Tasks 15 and 17 recorded the same for other templates.
  - `starWars.quotes` accepts a display name such as `Admiral Ackbar`, but `alternateCharacterSpellings` needs the dictionary key.
  - `MusicFaker.show` is deprecated for removal in 2.0. Settle it with the migration guide in Task 23.
- **2027-01-02 — verified locally** — Repository-wide `kmpCoverageCheck kmpJsCheck apiCheck spotlessCheck jvmTest test :cli-bot:check` passed after the corrections (`87609db4-2152-4155-907d-f2652c258265`). Movies has nine common cases, music seven and TV shows six. Each passed once on JDK 11 and 21, Node and headless Brave. All 15 modules ran Node with the 10-second limit. Common coverage is 293 movie, 220 music and 469 TV lines with zero misses. iOS tests compiled (`9efc83e0-417e-46f8-b366-39b7e779b156`), and the complete coverage control passed (`5f779885-06c2-4ab8-a43f-37420e589f57`).
- **2027-01-02 — published artifacts** — All 60 target publications of the 15 modules passed the verifier, which rejected every altered copy. The Kotlin 2.3.20 consumer passed ten cases each on JVM, Node and headless Brave (`dc208f27-640d-4f52-9b59-3e7b302520c7`). `screenAndMusicProvidersArePublished` covers the three new modules.
- **2027-01-02 — pending** — iOS simulator execution, device linking and the hosted jobs need a push. Close 18.4 and the task after the PR run passes the iOS job, the iOS consumer and final aggregation.

## Task 19: Port sports and travel providers

- **Status:** pending
- **Depends on:** Task 29
- **Size:** M
- **Can run in parallel with:** Tasks 14, 15, 16, 17, 18
- **Docs:** [implementation.md#task-19](implementation.md#task-19)

### Subtasks

- [ ] 19.1 Move `faker/sports` and `faker/travel` to common sources/dependencies and explicit factories.
- [ ] 19.2 Preserve arguments, default enums and category references.
- [ ] 19.3 Add typed invocation catalogues and focused semantic/seeded tests.
- [ ] 19.4 Verify both modules through published coordinates on all targets.

## Task 20: Preserve JVM pictures, extensions and CLI

- **Status:** pending
- **Depends on:** Tasks 14, 15, 16, 17, 18, 19
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-20](implementation.md#task-20)

### Subtasks

- [ ] 20.1 Adapt pictures, BLNS, Kotest extension and Java helper callers to migrated core while retaining their JVM artifact boundaries.
- [ ] 20.2 Update CLI introspection/native-image configuration; narrow the broad JSON resource include after legacy core locale removal while preserving other required JSON/image/reflection resources.
- [ ] 20.3 Verify existing JVM integration, avatar conversion and class-generation usage tests.
- [ ] 20.4 Run existing CLI tests/native-image smoke paths and record target availability in migration documentation.

## Task 21: Verify the complete publication and BOM graph

- **Status:** pending
- **Depends on:** Task 20
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-21](implementation.md#task-21)

### Subtasks

- [ ] 21.1 Extend the Task 29 production publication/root-POM evidence to the complete independently versioned core/domain/BOM graph.
  - **2027-01-01 — review follow-up, Task 21 implementer** — `staged_version` and the consumer's staged catalog require one version for every module, which holds for any single build today. If modules become separately versioned, read one version per module, check domain dependencies against core's version and add a control that accepts mixed versions.
- [ ] 21.2 Maintain/rename the external-coordinate consumer harness; it contains no duplicated Faker implementation.
  - **2027-01-02 — local staging gap, Task 21 implementer** — The dev-publish plugin does not track `build/maven-repo`. After `:clean`, `stagePortableModules` succeeded but skipped the unchanged core, books and education modules as `UP-TO-DATE`. The verifier caught it. CI starts fresh and is unaffected. The [fixture README](../../../../test/fixtures/kmp-feasibility/README.md#published-consumer) gives the `--rerun` workaround. Make the staging tasks always publish, then check that `:clean stagePortableModules` restores every module twice in a row.
- [ ] 21.3 Validate metadata discovery, target artifacts and transitive core APIs without project substitution or Maven Local fallback.
- [ ] 21.4 Run KMP and JVM Kotlin/Java/Maven consumers at declared compiler floors, checking runtime/stdlib resolution and JVM-only variant boundaries.

## Task 22: Enforce target execution and publication coverage in CI

- **Status:** pending
- **Depends on:** Task 21
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-22](implementation.md#task-22)

### Subtasks

- [ ] 22.1 Extend Task 31's existing required target checks across the full migrated module/consumer matrix and compiler-floor fixtures.
- [ ] 22.2 Prepare one validated macOS publisher for root/JVM/JS/iOS/BOM once each with signing; keep its remote gate closed through Task 24 and until a separate authorized release action.
- [ ] 22.3 Preserve API/formatting/JVM/CLI checks and extend Task 31's coverage enforcement to the complete scope with honest instrumentation limits.
- [ ] 22.4 Verify skipped/missing target jobs cannot report KMP success and each required check produces traceable evidence.

## Task 23: Document common usage and major-version migration

- **Status:** pending
- **Depends on:** Task 22
- **Size:** M
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-23](implementation.md#task-23)

### Subtasks

- [ ] 23.1 Update README, relevant MkDocs pages/navigation and tested common dependency examples.
  - **2027-01-01 — Task 23 implementer** — The books and education READMEs still say that `kotlin-faker` must be added beside the domain module. Migrated modules bring it transitively. Correct every migrated module's README for the next major release.
- [ ] 23.2 Document minimum JVM/KMP consumer Kotlin/stdlib versions, removed locale resource paths, all API/platform boundaries, regex-generation syntax and caller-exclusion matching conditions.
- [ ] 23.3 Document same-seed cross-family correlation versus shared injected Random behavior; update CONTRIBUTING for kotlin.test common cases, retained JVM specs, factories and dictionaries.
  - **2027-01-02 — partly resolved in Task 16** — `provider_reference.py` now predicts the seeded lists, and the [fixture README](../../../../test/fixtures/kmp-feasibility/README.md#seeded-domain-values) explains how to update them. Mention it in CONTRIBUTING.
- [ ] 23.4 Verify examples through consumer tests and run the repository's MkDocs check.

## Task 24: Final verification

- **Kind:** final-verification
- **Status:** pending
- **Depends on:** Tasks 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 25, 26, 27, 28, 29, 30, 31
- **Size:** S
- **Can run in parallel with:** —
- **Docs:** [implementation.md#task-24](implementation.md#task-24)

Review all KMP changes since the feature base recorded at the start of Task 1, including pending edits. After documentation updates, run the four reviews separately in order on the same revision and pending changes. Record each result, its evidence and any limits in the execution context.

### Subtasks

- [ ] 24.1 Run `$kk:test` against the production [target matrix](design.md#build-publication-and-supported-environments) and required repository and release suites. Link passing target reports, device link results, full dictionary and pattern checks, equal seeded vectors with independent semantic assertions, staged artifact and BOM consumer results, and coverage reports with instrumentation limits. Broaden checks for shared runtime regressions, unsupported real inputs, target discrepancies, publication mismatches or toolchain changes.
- [ ] 24.2 Run `$kk:document` to reconcile the migration guide, tested consumer examples and contributor instructions with the final APIs, supported targets, compiler floors and resource changes.
- [ ] 24.3 Run `$kk:review-code` with Kotlin guidance across common code, platform adapters, generated dictionaries, build conventions and tests. Inspect API changes and packaged artifacts.
- [ ] 24.4 Run `$kk:review-behavior` for cross-target determinism, locale fallback, regex rejection and uniqueness exhaustion. Check documented breaking changes and compatibility for KMP, JVM Kotlin/Java, Maven/BOM and JVM-only integrations.
- [ ] 24.5 Run `$kk:review-security` for security and privacy risks in caller-supplied patterns, dictionary generation and release workflows. Check how CI protects signing credentials and sensitive log data. Confirm that Task 31's inert tests still cover direct Maven uploads, NMCP uploads and tagging.
- [ ] 24.6 Run `$kk:review-spec` against the design, implementation plan and Tasks 1–23 and 25–31, including shared contracts between the runtime, providers, published variants and consumers. Keep Task 24 in progress during this review.
- [ ] 24.7 Resolve material acceptance gaps and complete outstanding checks before closure. Agree on follow-up for nonblocking findings with the user and record each finding's scope, reason for deferral and next action.
- [ ] 24.8 Link the final evidence, move completed docs to `docs/feat/done/kotlin-multiplatform/` and update references. Keep upload and tag guards closed. Document the handoff to the release owner, who must obtain separate release authorization, publish and verify remote coordinates with external consumers before closing #226.

## Dependency Graph

```text
1 -> 2
1 -> 25
[1,25] -> 3
[2,3,25] -> 4 -> 26 -> 31 -> 5
[5,25] -> 6 -> 7
         6 -> 9
         6 -> 10
[5,6] -> 8
[6,9] -> 11
[1,6] -> 12
[7,8,9,10,11,12] -> 30 -> 27 -> 28
[27,28] -> 13 -> 29 -> 14
                29 -> 15
                29 -> 16
                29 -> 17
                29 -> 18
                29 -> 19
[14,15,16,17,18,19] -> 20 -> 21 -> 22 -> 23 -> 24
```

Square brackets denote prerequisites that must all complete. Per-task fields are authoritative. Shared-file coordination does not add correctness edges.
