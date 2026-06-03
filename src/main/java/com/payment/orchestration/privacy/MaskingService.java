package com.payment.orchestration.privacy;

import org.springframework.stereotype.Service;

/**
 * Masks PII fields for safe display in UI/logs.
 * Never used on data at rest — only on decrypted values before rendering.
 */
@Service
public class MaskingService {

    /**
     * j***@gmail.com — first char + *** + @domain
     */
    public String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        int at = email.indexOf('@');
        String local  = email.substring(0, at);
        String domain = email.substring(at);
        String prefix = local.length() > 1 ? String.valueOf(local.charAt(0)) : local;
        return prefix + "***" + domain;
    }

    /**
     * +994**1234 — first 4 chars + ** + last 4 chars
     */
    public String maskPhone(String phone) {
        if (phone == null) return "***";
        if (phone.length() <= 8) return "***" + last4(phone);
        return phone.substring(0, 4) + "**" + last4(phone);
    }

    /**
     * ***1234 — *** + last 4 chars
     */
    public String maskDocument(String doc) {
        if (doc == null) return "***";
        return "***" + last4(doc);
    }

    /**
     * ****1234 — **** + last 4 chars
     */
    public String maskAccount(String account) {
        if (account == null) return "****";
        return "****" + last4(account);
    }

    /**
     * Returns last N characters or the whole string if shorter.
     */
    public String last4(String value) {
        if (value == null) return "";
        return value.length() <= 4 ? value : value.substring(value.length() - 4);
    }

    /**
     * Convenience: mask or return placeholder for null values.
     */
    public String maskOrEmpty(String value, MaskType type) {
        if (value == null) return null;
        return switch (type) {
            case EMAIL    -> maskEmail(value);
            case PHONE    -> maskPhone(value);
            case DOCUMENT -> maskDocument(value);
            case ACCOUNT  -> maskAccount(value);
        };
    }

    public enum MaskType { EMAIL, PHONE, DOCUMENT, ACCOUNT }
}
