package dev.dmitriirussu.petclinic.resource.presentation.exception;

import java.util.Map;
import java.util.Set;

public final class IntegrityPolicy {

    // 23505: labels by constraint name.
    private static final Map<String, String> CONSTRAINT_LABELS = Map.of(
            "pk_owner", "Owner profile",
            "uq_pet_identity", "Pet",
            "uq_visit_pet_slot", "Pet visit time",
            "uq_visit_vet_slot", "Vet time slot"
    );

    // 23503: FKs whose values come from the request body.
    // Other FKs are server-filled, their violation stays integrity_violation.
    private static final Set<String> CLIENT_FOREIGN_KEYS = Set.of(
            "fk_visit_vet", "fk_pet_type"
    );

    // 23514: CHECKs on request body fields already validated by the DTO.
    private static final Set<String> VALIDATION_CHECKS = Set.of(
            "chk_owner_first_name_length",
            "chk_owner_last_name_length",
            "chk_owner_street_length",
            "chk_owner_city_length",
            "chk_owner_telephone_length",
            "chk_pet_name_length",
            "chk_pet_birth_date_not_future",
            "chk_visit_description_length"
    );

    // 23502: columns whose values come from the request body.
    // Server columns (id, owner_id, pet_id) are excluded:
    // a null there is a server bug, not DTO drift.
    private static final Set<String> VALIDATED_COLUMNS = Set.of(
            "first_name", "last_name", "street", "city", "telephone",  // owners
            "name", "birth_date", "type",                              // pets
            "starts_at", "description", "vet_id"                       // visits
    );

    private IntegrityPolicy() {}

    public static String duplicateLabel(String constraint) {
        return CONSTRAINT_LABELS.getOrDefault(constraint, "Resource");
    }

    // 23505 = unique_violation
    public static boolean isDuplicate(String sqlState) {
        return "23505".equals(sqlState);
    }

    // 23503 = foreign_key_violation
    public static boolean isClientForeignKey(String state, String constraint) {
        return "23503".equals(state) && CLIENT_FOREIGN_KEYS.contains(constraint);
    }

    // 23514 = check_violation, 23502 = not_null_violation
    public static String reason(String state, String constraint, String column) {
        return switch (state) {
            case "23514" -> VALIDATION_CHECKS.contains(constraint)
                    ? "validation_schema_mismatch" : "integrity_violation";
            case "23502" -> VALIDATED_COLUMNS.contains(column)
                    ? "validation_schema_mismatch" : "integrity_violation";
            default -> "integrity_violation";
        };
    }
}