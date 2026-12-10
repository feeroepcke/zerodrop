package com.zerodrop.zerodrop.service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

public final class ActionOutcomeClassifier {

    public static final Set<String> RETAINED_OUTCOMES_NORM = Set.of(
            "retained", "saved", "success", "accepted",
            "retido", "retida", "salvo", "sucesso", "aceitou"
    );

    public static final Set<String> NOT_RETAINED_OUTCOMES_NORM = Set.of(
            "churned", "cancelled", "canceled", "lost", "rejected", "not retained",
            "cancelou", "cancelado", "cancelada", "perdido", "perdida", "recusou", "nao retido", "nao retida"
    );

    public static final Set<String> CONCLUDED_OUTCOMES_RAW_LOWER = Set.of(
            "retained", "saved", "success", "accepted",
            "churned", "cancelled", "canceled", "lost", "rejected", "not retained",
            "retido", "retida", "salvo", "sucesso", "aceitou",
            "cancelou", "cancelado", "cancelada", "perdido", "perdida", "recusou",
            "não retido", "nao retido", "não retida", "nao retida"
    );

    private ActionOutcomeClassifier() {
    }

    public static boolean isRetained(String outcome) {
        return RETAINED_OUTCOMES_NORM.contains(normalize(outcome));
    }

    public static boolean isNotRetained(String outcome) {
        return NOT_RETAINED_OUTCOMES_NORM.contains(normalize(outcome));
    }

    public static boolean isConcluded(String outcome) {
        String norm = normalize(outcome);
        return RETAINED_OUTCOMES_NORM.contains(norm) || NOT_RETAINED_OUTCOMES_NORM.contains(norm);
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        String withoutAccents = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return withoutAccents.toLowerCase(Locale.ROOT);
    }
}
