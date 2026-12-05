package com.nhi.experiment.azure;

import com.nhi.experiment.models.common.V3Signal;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Per-signal extraction rules (protocol P-063 section 7; design-intent register section 2.2), applied to one export
 * under one {@link Replay}. Provenance follows P-064: S or S0 only when the source covered the window and fixes the
 * value; R when telemetry sets only a floor; M when the source is absent, excluded, too short or lacks a baseline;
 * never A. Declared inputs are marked {@code declared} and are removed when {@link LabSource#DECLARED} is excluded
 * (the telemetry-only view, DG9). Every cut-off and table comes from the {@link RuleSet}.
 */
public final class LabExtractor {

    private static final String DB_LABEL = "declared (database grant not observed)";
    private static final String SENS_DROPPED_REASON = "catalog sensitive-read flag treated as declared in telemetry-only view (Q145, 2026-11-27)";
    private static final String SENS_DROPPED_RAW = "catalog sensitive-read flag removed (declared in this view)";
    private static final String SENS_DROPPED_PART = "database sensitive-read flag (declared in this view, removed)";
    private static final String CAT_LABEL = "observed (researcher catalog query)";
    private static final Set<String> MULTI_TENANT = Set.of("azureadmultipleorgs", "azureadandpersonalmicrosoftaccount", "personalmicrosoftaccount");
    private static final Set<String> CROSSING = Set.of("subscription", "other-subscription", "management-group", "other-resource-group", "other-rg-resource");
    private static final Set<String> BROADER = Set.of("resource-group", "subscription", "management-group", "other-subscription", "other-resource-group");

    private final ExportSnapshot snap;
    private final LabMapping mapping;
    private final DeclaredInputs declared;
    private final RuleSet rules;
    private final Pseudonymiser pz;

    public LabExtractor(ExportSnapshot snap, LabMapping mapping, DeclaredInputs declared, RuleSet rules, Pseudonymiser pz) {
        this.snap = snap; this.mapping = mapping; this.declared = declared; this.rules = rules; this.pz = pz;
    }

    public List<LabCard> extract(Replay replay) {
        List<LabCard> cards = new ArrayList<>();
        mapping.identities().stream().sorted(Comparator.comparing(LabMapping.Identity::researchId))
                .forEach(i -> cards.add(new Ctx(i, replay).card()));
        return cards;
    }

    /** Extraction state for one identity under one replay. */
    private final class Ctx {
        final LabMapping.Identity id;
        final String rid;
        final Replay replay;
        final Instant t, upper, lower;
        final int w;
        final Optional<DeclaredInputs.Identity> decl;
        final List<String> findings = new ArrayList<>();
        String kind, kindSource, type;

        Ctx(LabMapping.Identity id, Replay replay) {
            this.id = id; this.rid = id.researchId(); this.replay = replay;
            this.t = snap.cutoff();
            this.w = replay.windowDays() != null ? replay.windowDays() : rules.windowDays();
            this.upper = t.minus(replay.delay());
            this.lower = t.minus(Duration.ofDays(w));
            this.decl = declared.of(rid);
            resolveKind();
        }

        boolean avail(LabSource s) { return snap.present(s) && !replay.excludes(s); }
        boolean declaredAvail() { return avail(LabSource.DECLARED) && decl.isPresent(); }
        boolean inWindow(Instant x) { return x != null && x.isAfter(lower) && !x.isAfter(upper); }

        /**
         * Observation window of one log table (Accepted 2026-11-25, window shorter than configured). The window starts at
         * the table's earliest record when that is later than T - W (and no earlier than T - retention); the shortened
         * window is stated on the card. A table with no rows, an unknown retention, or no record near T has no window.
         */
        record Win(boolean ok, Instant start, boolean shortened, long days, String note) {
            static Win none(String note) { return new Win(false, null, false, 0, note); }
        }

        Win window(LabSource s) {
            if (!avail(s) || !s.isLog()) return Win.none(s.key() + " not available");
            Optional<ExportSnapshot.Coverage> c = snap.coverage(s);
            if (c.isEmpty()) return Win.none(s.key() + " coverage not recorded");
            ExportSnapshot.Coverage cov = c.get();
            Duration slack = Duration.ofDays(rules.coverageSlackDays());
            if (cov.retentionDays() == null) return Win.none(s.key() + " retention unknown");
            if (cov.rows() <= 0 || cov.earliest() == null || cov.latest() == null) return Win.none(s.key() + " has no records");
            Instant latest = cov.latest().isAfter(upper) ? upper : cov.latest();
            if (latest.isBefore(t.minus(slack))) return Win.none(s.key() + " has no record near the cut-off (ingestion stopped)");
            Instant start = lower;
            if (cov.earliest().isAfter(start)) start = cov.earliest();
            Instant retained = t.minus(Duration.ofDays(cov.retentionDays()));
            if (retained.isAfter(start)) start = retained;
            if (!start.isBefore(t)) return Win.none(s.key() + " window is empty");
            boolean shortened = start.isAfter(lower.plus(slack));
            long days = shortened ? Duration.between(start, t).toDays() : w;
            return new Win(true, start, shortened, days, shortened
                    ? s.key() + " window shortened to " + days + " days (of " + w + "); earliest record "
                      + Duration.between(cov.earliest(), t).toDays() + " days before T, retention " + cov.retentionDays() + " days"
                    : s.key() + " covered " + w + " days");
        }

        boolean covered(LabSource s) { return window(s).ok(); }
        boolean shortWindow(LabSource s) { Win x = window(s); return x.ok() && x.shortened(); }

        String coverageNote(LabSource s) {
            if (!snap.present(s)) return s.key() + " absent from export";
            if (replay.excludes(s)) return s.key() + " excluded (" + replay.id() + ")";
            Win x = window(s);
            return x.note();
        }

        void resolveKind() {
            Optional<ExportSnapshot.DirIdentity> d = avail(LabSource.DIRECTORY) ? snap.dirIdentity(rid) : Optional.empty();
            if (d.isPresent()) {
                kindSource = "directory";
                if ("ManagedIdentity".equalsIgnoreCase(d.get().spType())) {
                    Boolean ex = d.get().explicitManagedIdentity();
                    kind = Boolean.TRUE.equals(ex) ? "UMI" : Boolean.FALSE.equals(ex) ? "SMI" : armKind();
                    if (kind == null) kind = "MI";
                } else kind = "SP";
            } else if (avail(LabSource.ARM) && armKind() != null) {
                kind = armKind(); kindSource = "arm";
            } else if (decl.isPresent()) {
                String dt = decl.get().type();
                kind = dt.equals("SMI") ? "SMI" : dt.equals("UMI") || dt.equals("AGT") ? "UMI" : "SP";
                kindSource = "declared type";
            } else { kind = "unknown"; kindSource = "none"; }

            switch (kind) {
                case "SP" -> {
                    if (avail(LabSource.DIRECTORY) && snap.dirIdentity(rid).isPresent()) {
                        boolean secret = active("secret").size() > 0, cert = active("certificate").size() > 0;
                        boolean fed = snap.fics().stream().anyMatch(f -> f.rid().equals(rid) && !f.fromArm());
                        type = secret ? "SPS" : cert ? "SPC" : fed ? "FED" : "SP-no-credential";
                    } else type = "SP";
                }
                case "UMI" -> type = decl.map(x -> x.type().equals("AGT")).orElse(false) ? "AGT" : "UMI";
                default -> type = kind;
            }
            if (decl.isPresent()) {
                String dt = decl.get().type();
                boolean definite = !type.equals("SP") && !type.equals("MI") && !type.equals("unknown");
                if (definite && !dt.equals(type)) findings.add("declared type " + dt + " differs from type seen in telemetry " + type);
            }
        }

        String armKind() {
            if (!avail(LabSource.ARM)) return null;
            if (snap.umi(rid).isPresent()) return "UMI";
            if (snap.hosts().stream().anyMatch(h -> rid.equals(h.systemRid()))) return "SMI";
            if (snap.hosts().stream().anyMatch(h -> h.userAssignedRids().contains(rid))) return "UMI";
            return null;
        }

        boolean isMi() { return kind.equals("SMI") || kind.equals("UMI") || kind.equals("MI"); }
        LabSource signInSource() { return kind.equals("SP") ? LabSource.SP_SIGNIN : isMi() ? LabSource.MI_SIGNIN : null; }

        List<ExportSnapshot.Credential> active(String k) {
            return snap.credentials().stream().filter(c -> c.rid().equals(rid) && c.kind().equals(k))
                    .filter(c -> c.end() == null || c.end().isAfter(t)).toList();
        }

        LabCell typeFixed(V3Signal s) {
            return LabCell.of(s).evidence("fixed by type").raw("type", type).raw("type_from", kindSource)
                    .supportedZero(rules.typeFixedReason(s.id()));
        }
        boolean isTypeFixed(V3Signal s) { return rules.typeFixed(s.id()).contains(type); }

        List<ExportSnapshot.SignIn> signIns(boolean successOnly) {
            LabSource src = signInSource();
            if (src == null || !avail(src)) return List.of();
            return snap.signIns().stream().filter(x -> x.source() == src && x.rid().equals(rid) && inWindow(x.time()))
                    .filter(x -> !successOnly || x.success()).toList();
        }

        List<ExportSnapshot.ResourceOp> ops(LabSource s) {
            if (!avail(s)) return List.of();
            return snap.resourceOps().stream().filter(o -> o.source() == s && o.rid().equals(rid) && inWindow(o.time())).toList();
        }

        LabCard card() {
            EnumMap<V3Signal, LabCell> cells = new EnumMap<>(V3Signal.class);
            cells.put(V3Signal.D1_1, d11());
            cells.put(V3Signal.D1_2, d12());
            cells.put(V3Signal.D1_3, d13());
            cells.put(V3Signal.D2_1, d21());
            cells.put(V3Signal.D2_2, d22());
            cells.put(V3Signal.D2_3, d23());
            cells.put(V3Signal.D3_1, d31());
            cells.put(V3Signal.D3_2, d32());
            cells.put(V3Signal.D3_3, d33());
            Grants g = grants();
            cells.put(V3Signal.D4_1, d41(g));
            cells.put(V3Signal.D4_2, d42(g));
            cells.put(V3Signal.D4_3, d43(g));
            cells.put(V3Signal.D5_1, d51());
            cells.put(V3Signal.D5_2, d52());
            cells.put(V3Signal.D5_3, d53());
            cells.put(V3Signal.D6_1, d61());
            cells.put(V3Signal.D6_2, d62());
            stateShortWindows(cells);
            return new LabCard(LabCard.cardIdOf(rid), rid, decl.map(DeclaredInputs.Identity::type).orElse(null), kind, type,
                    kindSource, cells, findings);
        }

        /**
         * Accepted 2026-11-25: the shortened window is stated on the card. Every cell that reads a shortened table records the
         * window in days; D3 cells (and D2.3, in its own rule) from a shortened window are flagged short-window.
         */
        void stateShortWindows(EnumMap<V3Signal, LabCell> cells) {
            Set<V3Signal> d3 = EnumSet.of(V3Signal.D3_1, V3Signal.D3_2, V3Signal.D3_3);
            Set<LabSource> stated = new TreeSet<>();
            for (V3Signal sig : new ArrayList<>(cells.keySet())) {
                LabCell c = cells.get(sig);
                Map<String, Object> days = new TreeMap<>();
                for (LabSource s : LabSource.values()) {
                    if (!s.isLog() || !c.sources().contains(s.key())) continue;
                    Win x = window(s);
                    if (x.ok() && x.shortened()) { days.put(s.key(), x.days()); stated.add(s); }
                }
                if (days.isEmpty()) continue;
                Map<String, Object> extra = new LinkedHashMap<>();
                extra.put("window_days_by_shortened_source", days);
                if (d3.contains(sig)) extra.put("short_window", true);
                cells.put(sig, c.withRaw(extra));
            }
            for (LabSource s : stated) findings.add("window: " + window(s).note() + "; signals read from it are flagged short-window (D3) or limited to what it supports (D2.3)");
        }

        // ---- D1 credential security ----

        LabCell d11() {
            V3Signal s = V3Signal.D1_1;
            if (isTypeFixed(s)) return typeFixed(s);
            LabCell.Builder b = LabCell.of(s);
            if (!kind.equals("SP")) return b.missing("identity type not established");
            List<ExportSnapshot.SignIn> used = signIns(true);
            SortedSet<String> usedKinds = used.stream().map(ExportSnapshot.SignIn::credKind).filter(Objects::nonNull)
                    .collect(Collectors.toCollection(TreeSet::new));
            boolean sigCovered = covered(LabSource.SP_SIGNIN);
            if (sigCovered) b.raw("types_used_in_window", List.copyOf(usedKinds)).source(LabSource.SP_SIGNIN);
            if (avail(LabSource.DIRECTORY) && snap.dirIdentity(rid).isPresent()) {
                b.source(LabSource.DIRECTORY);
                SortedSet<String> configured = new TreeSet<>();
                if (!active("secret").isEmpty()) configured.add("secret");
                if (!active("certificate").isEmpty()) configured.add("certificate");
                if (snap.fics().stream().anyMatch(f -> f.rid().equals(rid) && !f.fromArm())) configured.add("federated");
                long expired = snap.credentials().stream().filter(c -> c.rid().equals(rid) && c.end() != null && !c.end().isAfter(t)).count();
                b.raw("types_configured_active", List.copyOf(configured)).raw("expired_credentials", expired);
                Optional<String> worst = rules.credentialStrengthOrder().stream().filter(configured::contains).findFirst();
                if (worst.isEmpty()) return b.rawSupported("no active credential configured; no anchor for this case");
                Integer score = rules.mechanismScore(worst.get());
                b.raw("strongest_risk_type", worst.get());
                return score != null ? b.supported(score, "configured credential types at T (directory config complete at T)")
                        : b.rawSupported("type '" + worst.get() + "' has no ruled score in this rule set");
            }
            if (sigCovered && !usedKinds.isEmpty()) {
                Optional<String> worst = rules.credentialStrengthOrder().stream().filter(usedKinds::contains).findFirst();
                Integer floor = worst.map(rules::mechanismScore).orElse(null);
                return floor != null ? b.range(floor, "directory config not read; types used in sign-ins set a floor")
                        : b.rawRange("directory config not read; used type has no ruled score");
            }
            return b.missing("directory config not read and " + coverageNote(LabSource.SP_SIGNIN));
        }

        LabCell d12() {
            V3Signal s = V3Signal.D1_2;
            if (isTypeFixed(s)) return typeFixed(s);
            LabCell.Builder b = LabCell.of(s);
            if (!kind.equals("SP")) return b.missing("identity type not established");
            if (!(avail(LabSource.DIRECTORY) && snap.dirIdentity(rid).isPresent()))
                return b.missing("directory config not read");
            b.source(LabSource.DIRECTORY);
            List<ExportSnapshot.Credential> act = new ArrayList<>(active("secret"));
            act.addAll(active("certificate"));
            long maxLife = act.stream().filter(c -> c.start() != null && c.end() != null)
                    .mapToLong(c -> Duration.between(c.start(), c.end()).toDays()).max().orElse(-1);
            long maxAge = act.stream().filter(c -> c.start() != null).mapToLong(c -> Duration.between(c.start(), t).toDays()).max().orElse(-1);
            b.raw("active_credentials", act.size()).raw("max_lifetime_days", maxLife < 0 ? null : maxLife)
             .raw("max_age_days_at_T", maxAge < 0 ? null : maxAge)
             .raw("never_expires", act.stream().anyMatch(c -> c.end() == null));
            // Accepted 2026-11-25: the credential-change activity list stays empty, so the audit log is not read for rotations.
            // D1.2 comes from the credential start and end dates in the directory configuration only.
            if (rules.credentialChangeActivities().isEmpty()) {
                b.raw("rotations_in_window", "M: rotation history not observed (credential-change activity list is empty by ruling)");
                // Q130 (Accepted 2026-11-25, option A): Report 5 Appendix A8 D1.2 = 50 for a secret valid over 90 days or with no end date.
                Integer q130 = rules.d12LongLivedSecretScore();
                boolean longLivedSecret = active("secret").stream().anyMatch(c -> c.start() != null
                        && (c.end() == null || Duration.between(c.start(), c.end()).toDays() > rules.d12SecretOverDays()));
                if (q130 != null && rules.d12ScoredResearchIds().contains(rid) && longLivedSecret)
                    return b.supported(q130, "Q130: active secret valid over " + rules.d12SecretOverDays() + " days or with no end date, from credential start and end dates (Report 5 Appendix A8 D1.2 = 50); rotation history not observed, so higher bands cannot be shown");
                return b.rawSupported("lifetime and age from directory config (credential dates only); rotation history not observed; not scored (Q121)");
            }
            boolean auditOk = covered(LabSource.AUDIT);
            if (auditOk) {
                long rotations = snap.audit().stream().filter(a -> a.rid().equals(rid) && inWindow(a.time()))
                        .filter(a -> a.activity() != null && rules.credentialChangeActivities().contains(a.activity())).count();
                b.source(LabSource.AUDIT).raw("rotations_in_window", rotations);
                return b.rawSupported("lifetime and age from directory config; rotations from audit; Report 5 bands not ruled for the lab (Q121)");
            }
            b.raw("rotations_in_window", "M: " + coverageNote(LabSource.AUDIT));
            return b.rawRange("rotation history not covered, so only part of the condition is known; not scored (Q121)");
        }

        LabCell d13() {
            V3Signal s = V3Signal.D1_3;
            if (isTypeFixed(s)) return typeFixed(s);
            LabCell.Builder b = LabCell.of(s).evidence("generated traffic");
            if (kind.equals("SP")) {
                if (!covered(LabSource.SP_SIGNIN)) return b.missing(coverageNote(LabSource.SP_SIGNIN));
                List<ExportSnapshot.SignIn> ok = signIns(true);
                if (ok.isEmpty()) return b.source(LabSource.SP_SIGNIN).missing("no successful sign-in in the window, so sharing cannot be bounded");
                Map<String, List<ExportSnapshot.SignIn>> perKey = ok.stream()
                        .collect(Collectors.groupingBy(x -> x.keyLabel() == null ? "" : x.keyLabel(), TreeMap::new, Collectors.toList()));
                List<Map<String, Object>> keys = new ArrayList<>();
                for (List<ExportSnapshot.SignIn> rows : perKey.values()) {
                    Map<String, Object> k = new LinkedHashMap<>();
                    k.put("networks", rows.stream().map(x -> x.net().netLabel()).filter(Objects::nonNull).distinct().count());
                    k.put("asns", rows.stream().map(x -> x.net().asnLabel()).filter(Objects::nonNull).distinct().count());
                    k.put("user_agents", rows.stream().map(ExportSnapshot.SignIn::userAgent).filter(Objects::nonNull).distinct().count());
                    k.put("resources", rows.stream().map(ExportSnapshot.SignIn::resourceLabel).filter(Objects::nonNull).distinct().count());
                    keys.add(k);
                }
                boolean interactive = ok.stream().map(ExportSnapshot.SignIn::userAgent).filter(Objects::nonNull)
                        .anyMatch(ua -> rules.interactiveUserAgentSubstrings().stream().anyMatch(ua::contains));
                b.source(LabSource.SP_SIGNIN).raw("keys_used", perKey.size()).raw("per_key", keys)
                 .raw("sign_ins_without_key_id", ok.stream().anyMatch(x -> x.keyLabel() == null))
                 .raw("interactive_user_agent_seen", rules.interactiveUserAgentSubstrings().isEmpty() ? "not evaluated (list empty in draft)" : interactive);
                return b.rawSupported("per-key distinct networks, ASNs, user agents and resources; not scored (Q78)");
            }
            if (kind.equals("UMI")) {
                if (!avail(LabSource.ARM)) return b.evidence("configured").missing("ARM config not read");
                long att = snap.hosts().stream().filter(h -> h.userAssignedRids().contains(rid)).count();
                b.evidence("configured").source(LabSource.ARM).raw("attachments", att);
                if (type.equals("AGT")) {
                    b.raw("human_use_through_agent_app", "M: not visible in platform telemetry");
                    return b.rawRange("attachments known; human use through the agent app is not observable");
                }
                return b.rawSupported("attachment count from ARM; not scored (Q78)");
            }
            return b.missing("identity type not established");
        }

        // ---- D2 lifecycle ----

        LabCell d21() {
            LabCell.Builder b = LabCell.of(V3Signal.D2_1);
            if (kind.equals("SMI") || kind.equals("UMI")) {
                if (!avail(LabSource.ARM)) return b.missing("ARM config not read");
                b.source(LabSource.ARM);
                if (kind.equals("SMI")) b.raw("host_resources", snap.hosts().stream().filter(h -> rid.equals(h.systemRid())).count());
                else b.raw("attachments", snap.hosts().stream().filter(h -> h.userAssignedRids().contains(rid)).count());
                return b.rawSupported("binding from ARM; not scored (Q78)");
            }
            if (type.equals("FED")) {
                if (!avail(LabSource.DIRECTORY)) return b.missing("directory config not read");
                List<ExportSnapshot.Fic> f = snap.fics().stream().filter(x -> x.rid().equals(rid) && !x.fromArm()).toList();
                return b.source(LabSource.DIRECTORY).raw("federated_subjects", f.size())
                        .raw("subject_scopes", f.stream().map(ExportSnapshot.Fic::subjectScope).distinct().sorted().toList())
                        .rawSupported("federated subject names the workload; not scored (Q78)");
            }
            if (kind.equals("SP")) {
                if (covered(LabSource.SP_SIGNIN))
                    b.source(LabSource.SP_SIGNIN).evidence("declared + generated traffic")
                     .raw("sign_in_resources", signIns(true).stream().map(ExportSnapshot.SignIn::resourceLabel).filter(Objects::nonNull).distinct().count());
                if (declaredAvail() && decl.get().workload() != null)
                    return b.source(LabSource.DECLARED).declared().evidence("declared").raw("declared_workload", decl.get().workload())
                            .rawSupported("service principal has no native binding; workload is declared");
                return b.missing(avail(LabSource.DECLARED) ? "no native binding and no declared workload" : "declared workload removed (telemetry-only view)");
            }
            return b.missing("identity type not established");
        }

        LabCell d22() {
            LabCell.Builder b = LabCell.of(V3Signal.D2_2);
            if (kind.equals("SP")) {
                if (!avail(LabSource.DIRECTORY) || !snap.hasOwnerFile(rid)) return b.missing("owner list not read");
                List<ExportSnapshot.Owner> o = snap.owners().stream().filter(x -> x.rid().equals(rid)).toList();
                return b.source(LabSource.DIRECTORY).raw("owners", o.size())
                        .raw("enabled_owners", o.stream().filter(x -> Boolean.TRUE.equals(x.enabled())).count())
                        .raw("owner_kinds", o.stream().map(ExportSnapshot.Owner::kind).distinct().sorted().toList())
                        .rawSupported("an owner record shows an owner exists, not accountability; not scored (Q78)");
            }
            if (isMi()) {
                if (!avail(LabSource.ARM)) return b.missing("ARM config not read");
                if (kind.equals("UMI") && snap.umi(rid).isPresent())
                    return b.source(LabSource.ARM).raw("tag_keys", snap.umi(rid).get().tagKeys()).raw("owner_tag", snap.umi(rid).get().ownerTag())
                            .rawSupported("tags of the identity resource; not scored (Q78)");
                Optional<ExportSnapshot.HostLink> h = snap.hosts().stream().filter(x -> rid.equals(x.systemRid())).findFirst();
                if (h.isPresent())
                    return b.source(LabSource.ARM).raw("host_tag_keys", h.get().tagKeys()).raw("owner_tag", h.get().ownerTag())
                            .rawSupported("tags of the host resource; not scored (Q78)");
                return b.missing("no tags read for this identity");
            }
            return b.missing("identity type not established");
        }

        LabCell d23() {
            LabCell.Builder b = LabCell.of(V3Signal.D2_3).evidence("generated traffic");
            LabSource src = signInSource();
            if (src == null) return b.missing("identity type not established");
            b.source(src);
            Win win = window(src);
            Optional<Instant> last = signIns(true).stream().map(ExportSnapshot.SignIn::time).max(Comparator.naturalOrder());
            if (last.isPresent()) {
                if (win.shortened()) b.raw("short_window", true).raw("window_days", win.days());
                return b.raw("days_since_last_success", Duration.between(last.get(), t).toDays())
                        .rawSupported("last successful sign-in in the window; Report 5 bands not ruled for the lab (Q121)");
            }
            if (!win.ok()) return b.missing(coverageNote(src));
            if (!win.shortened())
                return b.raw("days_since_last_success_at_least", w)
                        .rawRange("no successful sign-in in a covered " + w + "-day window: dormant at least " + w + " days; floor not scored");
            // Accepted 2026-11-25 (window shorter than configured; NHI07 expected cadence): the score is limited to what the
            // shortened window supports under Report 5 Appendix A8's D2.3 table. Fewer than 30 days supports at most 25
            // (1-29 days since last activity), and only when the inactivity is abnormal relative to the expected cadence.
            b.raw("days_since_last_success_at_least", win.days()).raw("short_window", true).raw("window_days", win.days());
            if (win.days() < 1) return b.rawRange("no use in a window shorter than one day: the D2.3 table needs at least 1 day; not scored");
            boolean regular = declaredAvail() && "regular".equals(decl.get().expectedCadence());
            if (!regular)
                return b.rawRange("no use in a " + win.days() + "-day window; expected cadence not declared, so abnormal inactivity cannot be judged; not scored");
            return b.source(LabSource.DECLARED).declared().evidence("generated traffic + declared cadence")
                    .raw("expected_cadence", "regular")
                    .supported(25, "no use in a " + win.days() + "-day window (short-window), abnormal for a regular cadence: at most 25 under the D2.3 table");
        }

        // ---- D3 behaviour ----

        LabCell d31() {
            LabCell.Builder b = LabCell.of(V3Signal.D3_1).evidence("generated traffic");
            List<LabSource> srcs = new ArrayList<>();
            if (signInSource() != null) srcs.add(signInSource());
            srcs.addAll(List.of(LabSource.KEYVAULT, LabSource.STORAGE, LabSource.SQL, LabSource.ACTIVITY));
            Map<String, Object> counts = new LinkedHashMap<>();
            Instant earliest = null;
            List<String> notCovered = new ArrayList<>();
            for (LabSource src : srcs) {
                if (!covered(src)) { notCovered.add(src.key()); continue; }
                b.source(src);
                List<Instant> times = src == LabSource.SP_SIGNIN || src == LabSource.MI_SIGNIN
                        ? signIns(false).stream().map(ExportSnapshot.SignIn::time).toList()
                        : ops(src).stream().map(ExportSnapshot.ResourceOp::time).toList();
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("rows", times.size());
                c.put("active_days", times.stream().map(x -> x.toString().substring(0, 10)).distinct().count());
                counts.put(src.key(), c);
                for (Instant x : times) if (earliest == null || x.isBefore(earliest)) earliest = x;
            }
            b.raw("counts", counts).raw("sources_not_covered", notCovered);
            if (counts.isEmpty()) return b.missing("no covered behaviour source");
            long history = earliest == null ? 0 : Duration.between(earliest, t).toDays();
            b.raw("history_days", history).raw("baseline_days_needed", rules.baselineDays());
            if (history < rules.baselineDays()) return b.missing("history shorter than the baseline period; counts reported only");
            return b.rawSupported("counts against a baseline period; not scored (Q121)");
        }

        LabCell d32() {
            LabCell.Builder b = LabCell.of(V3Signal.D3_2).evidence("generated traffic");
            List<ExportSnapshot.ResourceOp> all = new ArrayList<>();
            List<String> notCovered = new ArrayList<>();
            for (LabSource src : List.of(LabSource.KEYVAULT, LabSource.STORAGE, LabSource.SQL, LabSource.ACTIVITY)) {
                if (!covered(src)) { notCovered.add(src.key()); continue; }
                b.source(src);
                all.addAll(ops(src));
            }
            b.raw("sources_not_covered", notCovered);
            if (type.equals("AGT")) b.raw("agent_tool_calls", "M: agent tool-call logs are not in platform telemetry");
            if (notCovered.size() == 4) return b.missing("no covered resource-log source");
            all.sort(Comparator.comparing(ExportSnapshot.ResourceOp::time));
            Set<String> bigrams = new TreeSet<>();
            for (int i = 1; i < all.size(); i++) bigrams.add(all.get(i - 1).operation() + " > " + all.get(i).operation());
            Instant earliest = all.isEmpty() ? null : all.get(0).time();
            long history = earliest == null ? 0 : Duration.between(earliest, t).toDays();
            b.raw("operations", all.size()).raw("distinct_operations", all.stream().map(ExportSnapshot.ResourceOp::operation).distinct().count())
             .raw("distinct_bigrams", bigrams.size()).raw("history_days", history).raw("baseline_days_needed", rules.baselineDays());
            if (history < rules.baselineDays()) return b.missing("history shorter than the baseline period; counts reported only");
            if (type.equals("AGT")) return b.rawRange("resource operations seen; agent tool use not observable");
            return b.rawSupported("operation sequences against a baseline period; not scored (Q78)");
        }

        LabCell d33() {
            LabCell.Builder b = LabCell.of(V3Signal.D3_3).evidence("generated traffic");
            List<ExportSnapshot.Net> nets = new ArrayList<>();
            List<String> countries = new ArrayList<>();
            boolean any = false;
            LabSource sig = signInSource();
            if (sig != null && covered(sig)) {
                any = true; b.source(sig);
                for (ExportSnapshot.SignIn x : signIns(false)) { nets.add(x.net()); if (x.country() != null) countries.add(x.country()); }
            }
            for (LabSource src : List.of(LabSource.KEYVAULT, LabSource.STORAGE))
                if (covered(src)) { any = true; b.source(src); ops(src).forEach(o -> nets.add(o.net())); }
            if (!any) return b.missing("no covered source with caller addresses");
            List<ExportSnapshot.Net> withIp = nets.stream().filter(n -> n.netLabel() != null).toList();
            if (withIp.isEmpty()) return b.missing("IP empty on all rows");
            return b.raw("ip_classes", withIp.stream().map(ExportSnapshot.Net::ipClass).distinct().sorted().toList())
                    .raw("networks", withIp.stream().map(ExportSnapshot.Net::netLabel).distinct().count())
                    .raw("asns", nets.stream().map(ExportSnapshot.Net::asnLabel).filter(Objects::nonNull).distinct().count())
                    .raw("countries", countries.stream().distinct().sorted().toList())
                    .rawSupported("IP class, ASN and country computed before pseudonymisation; not scored (Q78)");
        }

        // ---- D4 capability and privilege gap ----

        record Grants(int highest, boolean escalation, boolean sensitiveRead, boolean broaderAtHighest,
                      List<String> missingParts, List<Map<String, Object>> list, List<ExportSnapshot.Grant> armGrants,
                      boolean usedDeclaredSensitivity, Set<String> actionsAtHighest, boolean actionsKnown, List<String> rolesForReview,
                      boolean usedDbStandIn, boolean usedCatalog, boolean catalogSensDropped) { }

        boolean same(DeclaredInputs.DbGrant a, DeclaredInputs.DbGrant b) {
            return a.capabilityClass() == b.capabilityClass() && a.sensitiveRead() == b.sensitiveRead()
                    && new TreeSet<>(a.actions() == null ? List.of() : a.actions()).equals(new TreeSet<>(b.actions() == null ? List.of() : b.actions()));
        }

        /** Declared sensitivity that makes a data read a sensitive read ("confidential" counts, Accepted 2026-11-24). */
        boolean declaredSensitive() {
            if (!declaredAvail()) return false;
            String c = decl.get().dataSensitivity();
            if (c == null) return false;
            String l = c.toLowerCase(Locale.ROOT);
            return l.contains("confidential") || l.contains("regulated") || l.contains("highly sensitive");
        }

        Grants grants() {
            if (!avail(LabSource.ARM)) return null;
            boolean dir = avail(LabSource.DIRECTORY);
            List<String> missing = new ArrayList<>();
            if (!dir) missing.add("directory roles and Graph app roles (directory config not read)");
            else if (!snap.hasAppRoleFile(rid) || !snap.hasDirectoryRoleFile(rid)) missing.add("directory roles or Graph app roles not exported");
            boolean sqlTarget = id.targets().stream().map(x -> mapping.resourceOf(x).orElse(""))
                    .anyMatch(r -> r.contains("/providers/microsoft.sql/"));
            if (sqlTarget) missing.add("SQL in-database roles (metadata query not run)");
            int highest = -1; boolean esc = false, sens = false, usedDecl = false;
            List<String> review = new ArrayList<>();
            List<Map<String, Object>> list = new ArrayList<>();
            List<ExportSnapshot.Grant> mine = snap.grants().stream().filter(g -> g.rid().equals(rid))
                    .filter(g -> g.table().equals("role_classes") || dir).toList();
            for (ExportSnapshot.Grant g : mine) {
                Optional<RuleSet.RoleClass> rc = g.name() == null ? Optional.empty() : rules.roleClass(g.table(), g.name());
                Map<String, Object> e = new LinkedHashMap<>();
                String label = g.name() == null ? "(no name)" : pz.label(Pseudonymiser.Field.ROLE, g.name());
                e.put("role", rc.isPresent() ? g.name() : label);
                e.put("class", rc.map(r -> "C" + r.capabilityClass()).orElse("unclassified"));
                e.put("scope", g.scopeKind());
                if (g.scopeTarget() != null) e.put("target", g.scopeTarget());
                if (rc.isPresent()) {
                    highest = Math.max(highest, rc.get().capabilityClass());
                    esc |= rc.get().escalation();
                    sens |= rc.get().sensitiveRead();
                    boolean primary = decl.isPresent() && g.scopeTarget() != null && g.scopeTarget().equals(decl.get().primaryTarget());
                    if (rc.get().dataRead() && primary && declaredSensitive()) { sens = true; usedDecl = true; e.put("sensitive_by_declared_category", true); }
                    if (rc.get().escalation()) e.put("escalation", true);
                } else {
                    if (!missing.contains("unclassified roles (class is a floor)")) missing.add("unclassified roles (class is a floor)");
                    review.add(label + " at " + g.scopeKind() + (g.scopeTarget() != null ? " " + g.scopeTarget() : ""));
                }
                list.add(e);
            }
            list.sort(Comparator.comparing(m -> Json.compact(m)));
            final int h = highest;
            boolean broader = mine.stream().filter(g -> g.name() != null)
                    .filter(g -> rules.roleClass(g.table(), g.name()).map(r -> r.capabilityClass() == h).orElse(false))
                    .anyMatch(g -> BROADER.contains(g.scopeKind()));
            Set<String> acts = new TreeSet<>();
            boolean actsKnown = true;
            for (ExportSnapshot.Grant g : mine) {
                if (g.name() == null) continue;
                Optional<RuleSet.RoleClass> rc = rules.roleClass(g.table(), g.name());
                if (rc.isEmpty() || rc.get().capabilityClass() != h) continue;
                if (rc.get().actions() == null) actsKnown = false; else acts.addAll(rc.get().actions());
            }
            if (!review.isEmpty())
                findings.add("ROLE-REVIEW: role(s) not in the role-to-class table, flagged for the researcher's review; D4.1 is a floor from the listed roles until reviewed: "
                        + String.join("; ", review));
            // Accepted 2026-11-25 (Q131, option C): in-database roles are not exported, so the declared database grant stands in,
            // labelled "declared (database grant not observed)". Without declared inputs (telemetry-only view) the part stays
            // missing and the cell keeps the existing floor rule (a range from the roles that were observed).
            boolean dbStandIn = false, catalogUsed = false, catalogSensDropped = false;
            Optional<DeclaredInputs.DbGrant> cat = declared.catalogOf(rid);
            boolean sqlPartOpen = missing.contains("SQL in-database roles (metadata query not run)");
            Optional<DeclaredInputs.DbGrant> standIn = declaredAvail() ? Optional.ofNullable(decl.get().databaseGrant()) : Optional.empty();
            // Priority (Accepted 2026-11-25): the researcher's catalog check, kept in every view; else the declared stand-in.
            Optional<DeclaredInputs.DbGrant> dgOpt = sqlTarget && sqlPartOpen ? (cat.isPresent() ? cat : standIn) : Optional.empty();
            if (dgOpt.isPresent()) {
                DeclaredInputs.DbGrant dg = dgOpt.get();
                catalogUsed = cat.isPresent();
                dbStandIn = !catalogUsed;
                missing.remove("SQL in-database roles (metadata query not run)");
                Map<String, Object> e = new LinkedHashMap<>();
                e.put("role", catalogUsed ? "database grant from the researcher's catalog check" : "declared database grant (not observed)");
                e.put("class", "C" + dg.capabilityClass());
                list.add(e);
                if (dg.capabilityClass() > highest) { highest = dg.capabilityClass(); acts.clear(); actsKnown = true; }
                if (dg.capabilityClass() == highest) {
                    if (dg.actions() == null) actsKnown = false; else acts.addAll(dg.actions());
                }
                // Ruling Q145 (2026-11-27): in the telemetry-only view the catalog record's sensitive-read flag is a declared
                // fact and is removed; class and actions stay (observed permissions). The flag is then an unstated fact: it is
                // not read, and where it could change the score the cell is a floor from the parts that were read.
                if (catalogUsed && replay.excludes(LabSource.DECLARED)) catalogSensDropped = true;
                else sens |= dg.sensitiveRead();
                if (catalogUsed && standIn.isPresent() && !same(standIn.get(), dg))
                    findings.add("DECLARED-VS-OBSERVED: the catalog check differs from the register's declared database grant (declared C"
                            + standIn.get().capabilityClass() + ", sensitive read " + standIn.get().sensitiveRead() + ", actions " + standIn.get().actions()
                            + "; observed C" + dg.capabilityClass() + ", sensitive read " + dg.sensitiveRead() + ", actions " + dg.actions()
                            + "); the observed grant is used, not corrected");
            }
            if (catalogSensDropped && !sens && highest >= 0 && highest <= 2 && rules.d41SensitiveReadScore() != null) {
                Integer classScore = rules.d41Score(highest);
                if (classScore == null || classScore < rules.d41SensitiveReadScore())
                    missing.add(SENS_DROPPED_PART);
            }
            List<ExportSnapshot.Grant> arm = mine.stream().filter(g -> g.table().equals("role_classes")).toList();
            return new Grants(highest, esc, sens, broader, missing, list, arm, usedDecl, acts, actsKnown, List.copyOf(review), dbStandIn, catalogUsed, catalogSensDropped);
        }

        LabCell d41(Grants g) {
            LabCell.Builder b = LabCell.of(V3Signal.D4_1);
            if (g == null) return b.missing("ARM config not read");
            b.source(LabSource.ARM);
            if (avail(LabSource.DIRECTORY)) b.source(LabSource.DIRECTORY);
            b.raw("grants", g.list()).raw("highest_class", g.highest() < 0 ? "none" : "C" + g.highest())
             .raw("escalation_capable", g.escalation());
            if (g.catalogSensDropped() && !g.sensitiveRead()) b.raw("sensitive_read", "M: " + SENS_DROPPED_RAW);
            else b.raw("sensitive_read", g.sensitiveRead());
            if (!g.missingParts().isEmpty()) b.raw("parts_not_read", g.missingParts());
            if (!g.rolesForReview().isEmpty()) b.raw("roles_for_researcher_review", g.rolesForReview());
            if (g.usedDbStandIn()) b.source(LabSource.DECLARED).declared().evidence(DB_LABEL);
            if (g.usedCatalog()) {
                b.source(LabSource.CATALOG).evidence(CAT_LABEL);
                if (declared.catalogOffsetHours(rid) != null) b.raw("catalog_check_offset_hours_before_cutoff", declared.catalogOffsetHours(rid));
            }
            if (g.usedDeclaredSensitivity()) b.source(LabSource.DECLARED).declared().raw("data_sensitivity_declared", decl.get().dataSensitivity());
            if (g.catalogSensDropped()) b.reasonSuffix(SENS_DROPPED_REASON);
            Integer score = null;
            if (g.highest() >= 0) {
                score = rules.d41Score(g.highest());
                if (g.highest() <= 2 && g.sensitiveRead() && rules.d41SensitiveReadScore() != null)
                    score = score == null ? rules.d41SensitiveReadScore() : Math.max(score, rules.d41SensitiveReadScore());
            }
            if (g.missingParts().isEmpty())
                return score != null ? b.supported(score, "highest capability class from all grants (SPEC_v3 D4.1 at 50)")
                        : b.rawSupported("class " + (g.highest() < 0 ? "none" : "C" + g.highest()) + " has no ruled score (register E-D4.1; G6/Q115)");
            return score != null ? b.range(score, "some grants not read; the class seen is a floor")
                    : b.rawRange("some grants not read; floor class has no ruled score");
        }

        LabCell d42(Grants g) {
            LabCell.Builder b = LabCell.of(V3Signal.D4_2);
            if (g == null) return b.missing("ARM config not read");
            b.source(LabSource.ARM);
            long crossing = g.armGrants().stream().filter(x -> CROSSING.contains(x.scopeKind())).count();
            boolean outsideSub = g.armGrants().stream().anyMatch(x -> x.scopeKind().equals("other-subscription") || x.scopeKind().equals("management-group"));
            b.raw("scopes_outside_home_rg", crossing).raw("outside_subscription", outsideSub);
            boolean partsOk = true;
            Boolean multi = false;
            if (kind.equals("SP")) {
                if (!avail(LabSource.DIRECTORY)) { partsOk = false; multi = null; b.raw("multi_tenant", "M: directory config not read"); }
                else {
                    b.source(LabSource.DIRECTORY);
                    String aud = snap.appSignInAudience(rid).or(() -> snap.dirIdentity(rid).map(ExportSnapshot.DirIdentity::signInAudience)).orElse(null);
                    if (aud == null) { partsOk = false; multi = null; b.raw("multi_tenant", "M: sign-in audience not read"); }
                    else { multi = MULTI_TENANT.contains(aud.toLowerCase(Locale.ROOT)); b.raw("multi_tenant", multi); }
                }
            } else b.raw("multi_tenant", false);
            if (partsOk) {
                if (crossing == 0 && !Boolean.TRUE.equals(multi) && rules.d42NoCrossingIsZero())
                    return b.supportedZero("no assignment scope outside the home resource group; single tenant");
                return b.rawSupported("boundary crossing seen; not scored (Q78)");
            }
            if (crossing > 0) return b.rawRange("crossing seen; multi-tenant setting not read");
            return b.missing("multi-tenant setting not read, and no crossing seen");
        }

        LabCell d43(Grants g) {
            LabCell.Builder b = LabCell.of(V3Signal.D4_3).evidence("declared + configured").declared();
            if (!avail(LabSource.DECLARED)) return b.missing("declared need removed (telemetry-only view, DG9)");
            if (decl.isEmpty()) return b.missing("identity not in the declared inputs");
            DeclaredInputs.Identity d = decl.get();
            b.source(LabSource.DECLARED);
            if (g != null && g.usedDbStandIn()) b.evidence(DB_LABEL);
            if (g != null && g.usedCatalog()) b.source(LabSource.CATALOG).evidence(CAT_LABEL);
            if (!d.needStated()) return b.missing("need not stated in the register (Q89 open: the arm rule is not applied to lab cards)");
            if (g == null) return b.missing("granted access unknown: ARM config not read");
            b.source(LabSource.ARM);
            int gr = g.highest(), rq = d.requiredClass();
            b.raw("granted_class", gr < 0 ? "none" : "C" + gr).raw("required_class", "C" + rq)
             .raw("escalation_granted", g.escalation()).raw("escalation_needed", d.needsEscalation())
             .raw("broader_scope_at_granted_class", g.broaderAtHighest()).raw("sensitive_read_granted", g.sensitiveRead());
            if (!g.missingParts().isEmpty()) b.raw("parts_not_read", g.missingParts());
            boolean actionSurplus = d.neededActions() != null && g.actionsKnown() && !d.neededActions().containsAll(g.actionsAtHighest());
            if (d.neededActions() != null) b.raw("needed_actions", d.neededActions()).raw("granted_actions_at_highest_class", g.actionsKnown() ? g.actionsAtHighest() : "not listed in the role table");
            Integer score; String why;
            if (g.escalation() && d.needsEscalation() == null) { score = null; why = "escalation need not declared"; }
            else if (g.escalation() && !d.needsEscalation()) { score = 100; why = "escalation-capable surplus"; }
            else if (gr < 0) { score = 0; why = "no grant found"; }
            else if (gr >= 3 && rq <= 2) { score = 75; why = "administrative surplus"; }
            else if (rq == 3 && gr == 4) { score = null; why = "required C3, granted C4 without escalation: not covered by the table (Q90)"; }
            else if (gr == rq + 1) { score = 50; why = "one class above requirement"; }
            else if (gr >= rq + 2) { score = null; why = "two or more classes above, not administrative: not covered by the table (Q90)"; }
            else if (g.sensitiveRead() && Boolean.FALSE.equals(d.needsSensitiveRead())) { score = 50; why = "sensitive read beyond need"; }
            else if (gr == rq && (g.broaderAtHighest() || actionSurplus)) {
                score = 25;
                why = "surplus within the required class (" + (g.broaderAtHighest() ? "broader scope" : "actions beyond the declared need") + ")";
            }
            else { score = 0; why = "no verified gap"; }
            String note = "SPEC_v3 D4.3 table, checked in order 100, 75, 50, 25, 0: " + why
                    + "; NA rule not applied (workload association is not scored)";
            if (g.missingParts().isEmpty())
                return score != null ? b.supported(score, note) : b.rawSupported(note);
            return score != null ? b.range(score, note + "; granted class is a floor") : b.rawRange(note + "; granted class is a floor");
        }

        // ---- D5 exposure ----

        LabCell d51() {
            LabCell.Builder b = LabCell.of(V3Signal.D5_1);
            if (!avail(LabSource.ARM)) return b.missing("ARM config not read");
            b.source(LabSource.ARM);
            SortedSet<String> labels = new TreeSet<>();
            List<String> nonArm = new ArrayList<>();
            for (String tgt : id.targets()) {
                String res = mapping.resourceOf(tgt).orElse("");
                if (LabMapping.isArm(res)) labels.add(tgt); else nonArm.add(tgt);
            }
            snap.hosts().stream().filter(h -> rid.equals(h.systemRid()) || h.userAssignedRids().contains(rid))
                    .forEach(h -> labels.add(h.resourceLabel()));
            if (!nonArm.isEmpty()) b.raw("non_arm_targets", nonArm);
            if (labels.isEmpty()) return b.missing("no ARM target or host resource for this identity");
            List<Map<String, Object>> list = new ArrayList<>();
            int known = 0;
            for (String l : labels) {
                Map<String, Object> e = new LinkedHashMap<>();
                e.put("resource", l);
                Optional<ExportSnapshot.ResourceInfo> ri = snap.resource(l);
                if (ri.isPresent()) {
                    ExportSnapshot.ResourceInfo r = ri.get();
                    e.put("public_network_access", r.publicNetworkAccess());
                    e.put("default_action", r.defaultAction());
                    e.put("allow_blob_public_access", r.allowBlobPublicAccess());
                    e.put("private_endpoints", r.privateEndpoints());
                    e.put("web_access_restrictions", r.webRestrictions());
                    e.values().removeIf(Objects::isNull);
                    if (e.size() > 1) known++;
                }
                if (e.size() == 1) e.put("network_properties", "M: not in export");
                list.add(e);
            }
            b.raw("resources", list);
            if (known == 0) return b.missing("network properties absent for every resource");
            if (known < labels.size()) return b.rawRange("network properties known for some resources only");
            return b.rawSupported("public access and restrictions of targets and hosts; not scored (Q78)");
        }

        LabCell d52() {
            V3Signal s = V3Signal.D5_2;
            if (isTypeFixed(s)) return typeFixed(s);
            LabCell.Builder b = LabCell.of(s);
            if (!kind.equals("SP")) return b.missing("identity type not established");
            if (rules.idpFeedLicensed() && avail(LabSource.IDP) && snap.hasIdpFile(rid))
                return b.source(LabSource.IDP).raw("leaked_credential_detections", snap.idpDetections(rid).orElse(0))
                        .rawSupported("leaked-credential detections (licensed feed); Report 5 0 anchor needs full scan coverage, not met by this feed alone");
            return b.missing("no licensed leaked-credential feed in the export; app-setting values are never read (protocol 12)");
        }

        LabCell d53() {
            V3Signal s = V3Signal.D5_3;
            if (isTypeFixed(s)) return typeFixed(s);
            LabCell.Builder b = LabCell.of(s);
            List<ExportSnapshot.Fic> f;
            Boolean multi = false;
            boolean partsOk = true;
            if (kind.equals("SP")) {
                if (!avail(LabSource.DIRECTORY) || !snap.hasFicFile(rid)) return b.missing("federated credentials not read");
                b.source(LabSource.DIRECTORY);
                f = snap.fics().stream().filter(x -> x.rid().equals(rid) && !x.fromArm()).toList();
                String aud = snap.appSignInAudience(rid).or(() -> snap.dirIdentity(rid).map(ExportSnapshot.DirIdentity::signInAudience)).orElse(null);
                if (aud == null) { partsOk = false; multi = null; b.raw("multi_tenant", "M: sign-in audience not read"); }
                else { multi = MULTI_TENANT.contains(aud.toLowerCase(Locale.ROOT)); b.raw("multi_tenant", multi); }
            } else if (kind.equals("UMI")) {
                if (!avail(LabSource.ARM) || !snap.hasUmiFicFile(rid)) return b.missing("federated credentials of the identity not read");
                b.source(LabSource.ARM);
                f = snap.fics().stream().filter(x -> x.rid().equals(rid) && x.fromArm()).toList();
                b.raw("multi_tenant", false);
            } else return b.missing("identity type not established");
            b.raw("federated_credentials", f.size());
            if (!f.isEmpty())
                b.raw("issuer_kinds", f.stream().map(ExportSnapshot.Fic::issuerKind).distinct().sorted().toList())
                 .raw("subject_scopes", f.stream().map(ExportSnapshot.Fic::subjectScope).distinct().sorted().toList())
                 .raw("max_audiences", f.stream().mapToInt(ExportSnapshot.Fic::audiences).max().orElse(0));
            if (f.stream().anyMatch(x -> x.issuerKind().contains("Azure DevOps"))) {
                List<ExportSnapshot.DevopsEndpoint> eps = avail(LabSource.DEVOPS)
                        ? snap.endpoints().stream().filter(e -> e.rid().equals(rid)).toList() : List.of();
                if (eps.isEmpty() || eps.stream().anyMatch(e -> e.allPipelines() == null)) {
                    partsOk = false;
                    b.raw("all_pipelines_grant", "M: " + (avail(LabSource.DEVOPS) ? "pipeline permission not read" : "Azure DevOps not read"));
                } else {
                    b.source(LabSource.DEVOPS).raw("all_pipelines_grant", eps.stream().anyMatch(e -> Boolean.TRUE.equals(e.allPipelines())));
                }
            }
            if (partsOk && f.isEmpty() && !Boolean.TRUE.equals(multi))
                return b.supportedZero("no federated credential; single tenant");
            if (partsOk) return b.rawSupported("federation issuer, subject scope and grants; not scored (Q78)");
            return f.isEmpty() && !Boolean.TRUE.equals(multi) ? b.missing("multi-tenant setting not read")
                    : b.rawRange("part of the trust configuration not read");
        }

        // ---- D6 consequence (declared) ----

        LabCell d61() {
            LabCell.Builder b = LabCell.of(V3Signal.D6_1).evidence("declared").declared();
            if (!avail(LabSource.DECLARED)) return b.missing("declared criticality removed (telemetry-only view, DG9)");
            if (decl.isEmpty()) return b.missing("identity not in the declared inputs");
            DeclaredInputs.Identity d = decl.get();
            b.source(LabSource.DECLARED).raw("primary_target", d.primaryTarget());
            List<DeclaredInputs.Target> ts = d.allTargets();
            Integer score = null;
            boolean anyDeclared = false;
            for (DeclaredInputs.Target t : ts) {
                Integer s = rules.d61TierScore(t.criticalityTier());
                if (s != null && (score == null || s > score)) score = s;
                anyDeclared |= t.criticalityTier() != null || t.criticalityNumber() != null;
            }
            if (ts.size() == 1) {
                if (d.criticalityTier() != null) b.raw("declared_tier", d.criticalityTier());
                if (d.criticalityNumber() != null) b.raw("declared_number", d.criticalityNumber());
            } else {
                b.raw("targets_considered", ts.size());
                b.raw("declared_tiers", ts.stream().map(t -> String.valueOf(t.criticalityTier())).toList());
            }
            if (score != null) return b.supported(score, ts.size() > 1
                    ? "highest declared tier among the targets the identity can reach (Q129), on the Report 5 D6.1 tier anchors"
                    : "declared tier on the Report 5 D6.1 tier anchors");
            if (anyDeclared) return b.rawSupported("declared criticality has no ruled mapping to a score (Q77)");
            return b.missing("criticality not declared");
        }

        LabCell d62() {
            LabCell.Builder b = LabCell.of(V3Signal.D6_2).evidence("declared").declared();
            if (!avail(LabSource.DECLARED)) return b.missing("declared data sensitivity removed (telemetry-only view, DG9)");
            if (decl.isEmpty()) return b.missing("identity not in the declared inputs");
            DeclaredInputs.Identity d = decl.get();
            b.source(LabSource.DECLARED);
            List<DeclaredInputs.Target> ts = d.allTargets();
            Integer score = null;
            boolean anyDeclared = false;
            for (DeclaredInputs.Target t : ts) {
                anyDeclared |= t.dataSensitivity() != null || t.assetConsequence() != null;
                Integer s = rules.d62CategoryScore(t.dataSensitivity());
                if (s != null && (score == null || s > score)) score = s;
                if (rules.d62DeclaredValueAllowed(t.assetConsequence()) && (score == null || t.assetConsequence() > score)) score = t.assetConsequence();
            }
            if (!anyDeclared) return b.missing("data sensitivity not declared");
            if (ts.size() == 1) {
                if (d.dataSensitivity() != null) b.raw("declared_category", d.dataSensitivity());
                if (d.assetConsequence() != null) b.raw("declared_asset_consequence", d.assetConsequence());
            } else {
                b.raw("targets_considered", ts.size());
                b.raw("declared_categories", ts.stream().map(t -> String.valueOf(t.dataSensitivity())).toList());
            }
            if (score != null) return b.supported(score, ts.size() > 1
                    ? "highest declared value among the targets the identity can reach (Q129); Report 5 Appendix A8 D6.2 table, SPEC_v3 revision at 75"
                    : "declared asset consequence or SPEC_v3 D6.2 anchor at 75 (Report 5 Appendix A8 D6.2 table)");
            return b.rawSupported("category has no written anchor (G10); not scored");
        }
    }
}
