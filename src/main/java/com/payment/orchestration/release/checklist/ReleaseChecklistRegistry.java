package com.payment.orchestration.release.checklist;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory registry of release process checklists.
 * These are version-controlled process documents — not user-editable at runtime.
 *
 * Checklists:
 *   pre-release       — before any deploy to staging or production
 *   db-migration      — when the release includes Flyway migrations
 *   staging-validation— after deploying to staging, before prod
 *   production-go-live— final checklist before production deploy
 *   rollback          — if something goes wrong post-deploy
 */
@Component
public class ReleaseChecklistRegistry {

    private final Map<String, ReleaseChecklist> checklists = new LinkedHashMap<>();

    public ReleaseChecklistRegistry() {
        register(preRelease());
        register(dbMigration());
        register(stagingValidation());
        register(productionGoLive());
        register(rollback());
        register(apiChange());
    }

    public Collection<ReleaseChecklist> all()            { return checklists.values(); }
    public Optional<ReleaseChecklist>   find(String id)  { return Optional.ofNullable(checklists.get(id)); }

    private void register(ReleaseChecklist c) { checklists.put(c.id(), c); }

    // ── Checklist definitions ─────────────────────────────────────────────────

    private static ReleaseChecklist preRelease() {
        return new ReleaseChecklist("pre-release", "Pre-Release Checklist",
                "Complete before creating a release branch or tagging.",
                List.of(
                        "All feature branches merged to main/develop",
                        "mvn compile passes with zero warnings",
                        "All tests pass (mvn test)",
                        "No hardcoded secrets or credentials in code",
                        "CHANGELOG / release notes updated with semver",
                        "Version bumped in pom.xml (major.minor.patch)",
                        "All new @PreAuthorize annotations verified in permission matrix",
                        "New Flyway migrations reviewed (see db-migration checklist)",
                        "Feature flags for risky features confirmed OFF by default",
                        "Dependency versions reviewed — no known CVEs",
                        "API breaking changes documented (see api-change checklist)"
                ));
    }

    private static ReleaseChecklist dbMigration() {
        return new ReleaseChecklist("db-migration", "Database Migration Review Checklist",
                "Review each Flyway migration before deploying to production.",
                List.of(
                        "Migration script is idempotent (IF NOT EXISTS / IF EXISTS guards)",
                        "No DROP TABLE, DROP COLUMN, or TRUNCATE without explicit approval",
                        "Adding NOT NULL column: has DEFAULT or is nullable first (then tighten)",
                        "Renaming column: done in two releases (add new, copy data, remove old)",
                        "Adding index: use CONCURRENTLY on existing production tables to avoid lock",
                        "Large table migration: estimated duration < 60 sec or run with concurrency",
                        "Migration tested on a data copy of similar size",
                        "Rollback SQL documented in migration comment",
                        "Foreign keys added: impact on existing rows analyzed",
                        "Constraint changes: validated against current data distribution"
                ));
    }

    private static ReleaseChecklist stagingValidation() {
        return new ReleaseChecklist("staging-validation", "Staging Validation Checklist",
                "Complete after deploying to staging, before approving production deploy.",
                List.of(
                        "Application starts without errors (check startup logs)",
                        "Flyway migrations applied successfully",
                        "Health check /actuator/health returns UP",
                        "Backup health indicator reports OK",
                        "Authentication works (login, 2FA if configured)",
                        "Payment create → SUCCEEDED end-to-end with SANDBOX credentials",
                        "Webhook delivery confirmed with test merchant",
                        "Settlement generation produces correct amounts",
                        "Financial consistency check runs clean (POST /admin/consistency/run)",
                        "Feature flags verified: new flags default OFF, old flags unchanged",
                        "No new CRITICAL notifications in /admin/notifications",
                        "Dashboard metrics load correctly",
                        "Swagger UI accessible (staging only)"
                ));
    }

    private static ReleaseChecklist productionGoLive() {
        return new ReleaseChecklist("production-go-live", "Production Go-Live Checklist",
                "Final checklist before executing production deployment.",
                List.of(
                        "Staging validation checklist passed",
                        "Deployment window communicated to team (off-peak hours preferred)",
                        "Database backup confirmed recent (< 24h) — check /admin/backup/status",
                        "PROVIDER_ENVIRONMENT=PRODUCTION confirmed in env vars",
                        "StartupConfigValidator will pass (no dev secrets, correct env)",
                        "Rollback plan documented and team briefed",
                        "On-call engineer notified and available",
                        "Monitoring dashboard open (metrics, error rates)",
                        "Post-deploy smoke test script ready",
                        "Merchants notified if maintenance window needed"
                ));
    }

    private static ReleaseChecklist rollback() {
        return new ReleaseChecklist("rollback", "Rollback Procedure",
                "Steps to revert a failed production deployment.",
                List.of(
                        "1. Confirm the issue is deployment-related (not pre-existing)",
                        "2. Deploy previous image/JAR (keep same DB — don't roll back migrations yet)",
                        "3. Verify application starts and /actuator/health returns UP",
                        "4. Check payment flow with a test transaction",
                        "5. If DB migration is the issue: run manual DOWN script from ops/migrations/",
                        "6. Notify team via incident channel (create SEV1/SEV2 incident)",
                        "7. Do NOT remove the failed migration from Flyway history",
                        "8. Post-mortem: document root cause within 24h",
                        "IMPORTANT: Never use --no-verify or bypass hooks in hotfix pushes",
                        "IMPORTANT: Rollback binary first, DB last — binary must be backward-compatible"
                ));
    }

    private static ReleaseChecklist apiChange() {
        return new ReleaseChecklist("api-change", "API Change Policy",
                "Rules for adding, modifying, or deprecating API endpoints.",
                List.of(
                        "ADDING a field: always backward-compatible — add it",
                        "REMOVING a field: mark @ApiDeprecated first, remove in next major version",
                        "RENAMING a field: add new field, deprecate old, remove after migration window",
                        "CHANGING field type: treat as breaking — new major version required",
                        "NEW endpoint: OK — document in changelog",
                        "REMOVING endpoint: mark @ApiDeprecated with sunsetDate >= 6 months from now",
                        "CHANGING endpoint path: add redirect/alias, deprecate old path",
                        "ERROR CODE change: considered breaking — major version bump",
                        "Merchant-facing API (v1/*): 6-month deprecation window minimum",
                        "Admin-only API: 1-month deprecation window minimum"
                ));
    }
}
