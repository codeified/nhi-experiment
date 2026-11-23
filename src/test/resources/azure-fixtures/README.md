# Azure export fixtures: SYNTHETIC ONLY

Made-up IDs, documentation-range IP addresses (RFC 5737) and private addresses. **Not lab data**: no value here
comes from Azure, the researcher's tenant or any employer or customer system. No agent connected to Azure to make
them. The research IDs (NHI01-NHI05, NHI10; APP01-APP06) are reused only so that the fixtures have the shape of the
real mapping; the conditions are invented and do not describe the lab.

- `make_fixtures.py`: generates both export folders (`python3 -I src/test/resources/azure-fixtures/make_fixtures.py`).
- `export-basic/`: one identity per type: SPS (NHI01), SPC (NHI02), FED (NHI03), SMI (NHI04), UMI (NHI05),
  AGT (NHI10), plus one principal that is not on the allow-list (it must be dropped). Layout = what
  `scripts/azure-export/export-lab.sh` writes. Audit retention is 7 days, so the audit table does not cover the
  30-day window; the SQL table starts 11 days before the cut-off, so it does not cover it either.
- `export-with-secret/`: an export holding a secret value; the parser must refuse it.
- `mapping.json`, `declared.json`: fixture mapping file and declared inputs.
