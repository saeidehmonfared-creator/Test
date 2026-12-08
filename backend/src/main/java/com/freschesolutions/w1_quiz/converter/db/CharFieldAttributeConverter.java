package com.freschesolutions.w1_quiz.converter.db;

import java.util.Objects;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Normalizes IBM i {@code CHAR}/{@code VARCHAR} column values at the JPA boundary. Applied
 * globally via {@code autoApply = true}, it intercepts <b>every</b> {@code String} entity
 * attribute regardless of the underlying column type.
 *
 * <p>This converter does <b>two</b> things — only one of which the former name
 * "StringTrimmingAttributeConverter" implied:
 * <ol>
 *   <li><b>Trims trailing padding</b> from fixed-length DB2 {@code CHAR} values on read via
 *       {@link String#stripTrailing()}. Only <em>trailing</em> whitespace is removed; leading
 *       whitespace is significant in RPG semantics and must be preserved, so {@code trim()}
 *       (which strips both ends) must not be used here.</li>
 *   <li><b>Coerces {@code null} to {@code ""}</b> in both directions. This is a deliberate,
 *       load-bearing design decision — not an incidental side effect.</li>
 * </ol>
 *
 * <p><b>Why {@code null} is coerced to {@code ""} — do NOT change this to return {@code null}:</b>
 * the generated application relies on the invariant that {@code String} entity fields are never
 * {@code null}; a DB2 {@code NULL} is represented as {@code ""} throughout the Java app. This
 * converter enforces that invariant at the JPA read boundary. The same invariant is assumed by:
 * <ul>
 *   <li>entity generation — non-nullable {@code String} fields are initialized to {@code ""}
 *       (see {@code JavaEntitySourceBuilder#resolveDefaultInitializer});</li>
 *   <li>generated mappers — produced <b>without null checks</b>, on the explicit instruction that
 *       "entities will NEVER have null values… it will be handled by the AttributeConverter"
 *       (see {@code ibmi_business_logic_plan_user_prompt.txt});</li>
 *   <li>DTO creation — an absent optional value is represented as {@code ""}, not {@code null}
 *       (see the {@code backend-dto-creation} skill).</li>
 * </ul>
 * Returning {@code null} here would break that contract and cause {@code NullPointerException}s in
 * the null-unsafe generated mappers.
 *
 * <p><b>Known limitation:</b> because {@code null} becomes {@code ""} on read, a genuine DB2
 * {@code NULL} in a nullable column is silently converted to {@code ""}; if the entity is saved
 * back, the {@code NULL} is lost with no indication anything changed. The C# target
 * ({@code TrimmedStringTypeHandler}) preserves {@code NULL} because {@code string?} expresses
 * nullability natively. This Java/C# divergence is an accepted trade-off; preserving {@code NULL}
 * on the Java side would require removing the "never null" contract across the entity, mapper, and
 * DTO generation prompts.
 */
@Converter(autoApply = true)
public class CharFieldAttributeConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {

        return Objects.nonNull(attribute) ? attribute : "";
    }

    @Override
    public String convertToEntityAttribute(String dbData) {

        return Objects.nonNull(dbData) ? dbData.stripTrailing() : "";
    }
}
