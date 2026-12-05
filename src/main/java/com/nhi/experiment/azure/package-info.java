/**
 * Azure lab layer: EXPORT-THEN-PARSE only. No connection code exists in this package and none may be added: no
 * agent connects to Azure (protocol P-063 section 12).
 *
 * <p>The researcher runs the read-only export script {@code scripts/azure-export/export-lab.sh} under their own
 * interactive {@code az login}; it writes raw JSON to a folder outside the repository. This package only reads such a
 * folder from the local disk: {@link com.nhi.experiment.azure.ExportSnapshot} loads and pseudonymises it (keyed
 * HMAC-SHA-256, key outside the repository), {@link com.nhi.experiment.azure.LabExtractor} applies the per-signal
 * extraction rules from a configurable {@link com.nhi.experiment.azure.RuleSet} (draft, not frozen) under P-064
 * provenance, and {@link com.nhi.experiment.azure.LabExtractionRunner} writes lab cards L01-L10 in the scenario-file
 * shape, separate from S01-S30, for the baseline view and each source-removal replay DG1-DG9.
 *
 * <p>There is no Azure SDK dependency, no credential handling and no network code here. Nothing in this package
 * changes any model, rule, parameter, default or S01-S30 datum. Tests run on synthetic fixtures only
 * ({@code src/test/resources/azure-fixtures/}).
 */
package com.nhi.experiment.azure;
