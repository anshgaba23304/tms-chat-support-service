package com.seventythreestrings.tms_chat_support.onboarding;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * Checks if an organization is onboarded.
 * Onboarding rule: if any record exists in tx_transaction_types for the given org_id (and not deleted), the org is onboarded.
 */
@Service
public class OnboardingCheckService {

    private static final String EXISTS_SQL =
            "SELECT 1 FROM tx_transaction_types WHERE org_id = ? AND deleted_on IS NULL LIMIT 1";

    private final JdbcTemplate jdbcTemplate;

    public OnboardingCheckService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Returns true if the organization is onboarded (at least one non-deleted transaction type exists for this org).
     */
    public boolean isOnboarded(String orgId) {
        if (orgId == null || orgId.isBlank()) {
            return false;
        }
        Boolean exists = jdbcTemplate.query(EXISTS_SQL,
                rs -> rs.next() ? Boolean.TRUE : Boolean.FALSE,
                orgId.trim());
        return Boolean.TRUE.equals(exists);
    }
}
