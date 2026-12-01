package org.ikigaidigital.model;

import java.util.Locale;

/** Supported time deposit plan identifiers. Interest behavior lives in plan policies. */
public enum PlanType {
    BASIC("basic"),
    STUDENT("student"),
    PREMIUM("premium");

    private final String value;

    PlanType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static PlanType fromValue(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT));
    }
}
