package br.com.nexdom.desafio.utils;

import br.com.nexdom.desafio.dtos.TableFilterDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.exceptions.ConsultaInvalidaException;
import com.fasterxml.jackson.databind.JsonNode;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.core.types.dsl.DateTimePath;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.StringExpression;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public final class QueryDslUtils {

    public static final String CONTAINS = "contains";
    public static final String STARTS_WITH = "startsWith";
    public static final String ENDS_WITH = "endsWith";
    public static final String EQUALS = "equals";
    public static final String NOT_EQUALS = "notEquals";
    public static final String IN = "in";
    public static final String LESS_THAN = "lt";
    public static final String LESS_THAN_OR_EQUAL_TO = "lte";
    public static final String GREATER_THAN = "gt";
    public static final String GREATER_THAN_OR_EQUAL_TO = "gte";
    public static final String DATE_IS = "dateIs";
    public static final String DATE_BEFORE = "dateBefore";
    public static final String DATE_AFTER = "dateAfter";

    private QueryDslUtils() {}

    public static Pageable createPageable(TableQueryDto query) {
        int page = Optional.ofNullable(query.getPage()).orElse(0);
        int rows = Optional.ofNullable(query.getRows()).orElse(10);
        return PageRequest.of(page, rows);
    }

    public static Map<String, TableFilterDto> getFilters(TableQueryDto query) {
        return isNull(query.getFilters()) ? Map.of() : query.getFilters();
    }

    public static void append(BooleanBuilder builder, Predicate predicate) {
        if (nonNull(predicate)) {
            builder.and(predicate);
        }
    }

    public static boolean hasText(String value) {
        return StringUtils.hasText(value);
    }

    public static String normalizeText(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public static String getTextValue(JsonNode value) {
        if (isNull(value) || value.isNull()) {
            return "";
        }

        return value.isTextual() ? value.asText() : value.toString();
    }

    public static List<String> getTextValues(JsonNode value) {
        if (isNull(value) || value.isNull()) {
            return List.of();
        }

        if (!value.isArray()) {
            return List.of(getTextValue(value));
        }

        List<String> values = new ArrayList<>();
        value.forEach(node -> values.add(getTextValue(node)));
        return values;
    }

    public static Optional<Long> parseLong(String value) {
        try {
            return Optional.of(Long.parseLong(value.trim()));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    public static Optional<BigDecimal> parseBigDecimal(String value) {
        try {
            return Optional.of(new BigDecimal(value.trim().replace(",", ".")));
        } catch (NumberFormatException ex) {
            return Optional.empty();
        }
    }

    public static Optional<LocalDate> parseLocalDate(String value) {
        try {
            return Optional.of(LocalDate.parse(value.trim()));
        } catch (DateTimeParseException ex) {
            return Optional.empty();
        }
    }

    public static Optional<LocalDateTime> parseLocalDateTime(String value) {
        try {
            return Optional.of(LocalDateTime.parse(value.trim()));
        } catch (DateTimeParseException ex) {
            return Optional.empty();
        }
    }

    public static <E extends Enum<E>> Optional<E> parseEnum(String value, Class<E> enumType) {
        for (E enumConstant : enumType.getEnumConstants()) {
            if (enumConstant.name().equalsIgnoreCase(value.trim())) {
                return Optional.of(enumConstant);
            }

            if (enumConstant instanceof EnumLabelValue enumLabelValue && enumLabelValue.matches(value)) {
                return Optional.of(enumConstant);
            }
        }

        return Optional.empty();
    }

    public static BooleanExpression buildStringPredicate(
            StringExpression field,
            TableFilterDto filter,
            String defaultMatchMode
    ) {
        if (isNull(filter) || !filter.hasValue()) {
            return null;
        }

        String matchMode = resolveMatchMode(filter, defaultMatchMode);
        String value = normalizeText(getTextValue(filter.getValue()));

        return switch (matchMode) {
            case EQUALS -> field.equalsIgnoreCase(value);
            case NOT_EQUALS -> field.equalsIgnoreCase(value).not();
            case STARTS_WITH -> field.startsWithIgnoreCase(value);
            case ENDS_WITH -> field.endsWithIgnoreCase(value);
            case IN -> field.lower().in(getTextValues(filter.getValue()).stream().map(QueryDslUtils::normalizeText).toList());
            default -> field.containsIgnoreCase(value);
        };
    }

    public static <N extends Number & Comparable<N>> BooleanExpression buildNumberPredicate(
            NumberPath<N> field,
            TableFilterDto filter,
            Function<String, Optional<N>> parser,
            String defaultMatchMode
    ) {
        if (isNull(filter) || !filter.hasValue()) {
            return null;
        }

        String matchMode = resolveMatchMode(filter, defaultMatchMode);
        if (IN.equals(matchMode) && nonNull(filter.getValue()) && filter.getValue().isArray()) {
            List<N> values = getTextValues(filter.getValue())
                    .stream()
                    .map(parser)
                    .flatMap(Optional::stream)
                    .toList();
            return values.isEmpty() ? null : field.in(values);
        }

        N value = parser.apply(getTextValue(filter.getValue()))
                .orElseThrow(() -> new ConsultaInvalidaException("Valor numérico inválido para o filtro."));

        return switch (matchMode) {
            case NOT_EQUALS -> field.ne(value);
            case LESS_THAN -> field.lt(value);
            case LESS_THAN_OR_EQUAL_TO -> field.loe(value);
            case GREATER_THAN -> field.gt(value);
            case GREATER_THAN_OR_EQUAL_TO -> field.goe(value);
            default -> field.eq(value);
        };
    }

    public static <E extends Enum<E>> BooleanExpression buildEnumPredicate(
            EnumPath<E> field,
            TableFilterDto filter,
            Class<E> enumType,
            String defaultMatchMode
    ) {
        if (isNull(filter) || !filter.hasValue()) {
            return null;
        }

        String matchMode = resolveMatchMode(filter, defaultMatchMode);
        if (IN.equals(matchMode) && nonNull(filter.getValue()) && filter.getValue().isArray()) {
            List<E> values = getTextValues(filter.getValue()).stream()
                    .map(value -> parseEnum(value, enumType)
                            .orElseThrow(() -> new ConsultaInvalidaException("Valor inválido para o filtro enum.")))
                    .toList();
            return values.isEmpty() ? null : field.in(values);
        }

        E value = parseEnum(getTextValue(filter.getValue()), enumType)
                .orElseThrow(() -> new ConsultaInvalidaException("Valor inválido para o filtro enum."));

        return NOT_EQUALS.equals(matchMode) ? field.ne(value) : field.eq(value);
    }

    public static BooleanExpression buildLocalDateTimePredicate(
            DateTimePath<LocalDateTime> field,
            TableFilterDto filter,
            String defaultMatchMode
    ) {
        if (isNull(filter) || !filter.hasValue()) {
            return null;
        }

        String matchMode = resolveDateMatchMode(filter, defaultMatchMode);
        LocalDateTime value = parseDateTimeValue(filter.getValue());

        return switch (matchMode) {
            case DATE_BEFORE -> field.before(value);
            case DATE_AFTER -> field.after(value);
            default -> field.between(value.toLocalDate().atStartOfDay(), value.toLocalDate().atTime(LocalTime.MAX));
        };
    }

    public static OrderSpecifier<?> buildOrder(
            TableQueryDto query,
            Map<String, ? extends ComparableExpressionBase<?>> sortableFields,
            OrderSpecifier<?> defaultOrder
    ) {
        if (!hasText(query.getSortField())) {
            return defaultOrder;
        }

        ComparableExpressionBase<?> expression = sortableFields.get(query.getSortField());
        if (isNull(expression)) {
            throw new ConsultaInvalidaException("Campo de ordenação não suportado: " + query.getSortField());
        }

        Order direction = Optional.ofNullable(query.getSortOrder()).orElse(1) < 0 ? Order.DESC : Order.ASC;
        return new OrderSpecifier<>(direction, expression);
    }

    private static String resolveMatchMode(TableFilterDto filter, String defaultMatchMode) {
        String matchMode = hasText(filter.getMatchMode()) ? filter.getMatchMode() : defaultMatchMode;
        return CONTAINS.equals(matchMode) && !CONTAINS.equals(defaultMatchMode) ? defaultMatchMode : matchMode;
    }

    private static String resolveDateMatchMode(TableFilterDto filter, String defaultMatchMode) {
        String matchMode = resolveMatchMode(filter, defaultMatchMode);
        return CONTAINS.equals(matchMode) ? DATE_IS : matchMode;
    }

    private static LocalDateTime parseDateTimeValue(JsonNode value) {
        String rawValue = getTextValue(value);
        return parseLocalDateTime(rawValue)
                .or(() -> parseLocalDate(rawValue).map(LocalDate::atStartOfDay))
                .orElseThrow(() -> new ConsultaInvalidaException("Valor de data inválido para o filtro."));
    }
}
