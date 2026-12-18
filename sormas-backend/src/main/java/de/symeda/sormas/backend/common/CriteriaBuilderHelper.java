/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package de.symeda.sormas.backend.common;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;

import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.uuid.HasUuid;
import de.symeda.sormas.backend.CaptionFunctions;
import de.symeda.sormas.backend.ExtendedPostgreSQL94Dialect;
import de.symeda.sormas.backend.user.User;
import de.symeda.sormas.backend.util.ModelConstants;

public class CriteriaBuilderHelper {

	private static final CaptionFunctions CAPTION_FUNCTIONS = new CaptionFunctions();

	public static Predicate and(CriteriaBuilder cb, Predicate... predicates) {
		return reduce(cb::and, predicates);
	}

	@SafeVarargs
	public static Optional<Predicate> and(CriteriaBuilder cb, Optional<Predicate>... predicates) {
		return reduce(cb::and, Arrays.stream(predicates));
	}

	public static Predicate or(CriteriaBuilder cb, Predicate... predicates) {
		return reduce(cb::or, predicates);
	}

	@SafeVarargs
	public static Optional<Predicate> or(CriteriaBuilder cb, Optional<Predicate>... predicates) {
		return reduce(cb::or, Arrays.stream(predicates));
	}

	static Optional<Predicate> reduce(Function<Predicate[], Predicate> op, Stream<Optional<Predicate>> predicates) {

		Predicate[] cleaned = predicates.filter(Optional::isPresent).map(Optional::get).toArray(Predicate[]::new);
		switch (cleaned.length) {
		case 0:
			return Optional.empty();
		case 1:
			return Optional.of(cleaned[0]);
		default:
			return Optional.of(op.apply(cleaned));
		}
	}

	static Predicate reduce(Function<Predicate[], Predicate> op, Predicate... predicates) {
		return reduce(op, Arrays.stream(predicates).map(Optional::ofNullable)).orElse(null);
	}

	public static Predicate greaterThanAndNotNull(CriteriaBuilder cb, Expression<? extends Date> path, Date date) {
		return cb.and(cb.greaterThan(path, date), cb.isNotNull(path));
	}

	public static Predicate greaterThanOrEqualToAndNotNull(CriteriaBuilder cb, Expression<? extends Date> path, Date date) {
		return cb.and(cb.greaterThanOrEqualTo(path, date), cb.isNotNull(path));
	}

	public static Predicate greaterThanAndNotNull(CriteriaBuilder cb, Expression<? extends Date> path, Expression<? extends Date> date) {
		return cb.and(cb.greaterThan(path, date), cb.isNotNull(path));
	}

	/**
	 * @param cb
	 *            The builder of the query to filter.
	 * @param entityPath
	 *            The path in which {@code entityProperty} will to be applied.
	 * @param filter
	 *            The filter to amend.
	 * @param filterValue
	 *            The value to filter by.
	 * @param entityProperty
	 *            The property on which to filter.
	 * @return The original filter if {@code filterValue == null} or the amended filter combined with AND.
	 */
	public static Predicate andEquals(CriteriaBuilder cb, Path<?> entityPath, Predicate filter, Object filterValue, String entityProperty) {

		return filterValue == null ? filter : and(cb, filter, cb.equal(entityPath.get(entityProperty), filterValue));
	}

	/**
	 * @param cb
	 *            The builder of the query to filter.
	 * @param joinSupplier
	 *            Provides a join that is called if {@code hasUuid != null}. Not executing the {@link Supplier} prevents a superfluous join.
	 * @param filter
	 *            The filter to amend.
	 * @param hasUuid
	 *            The entity or reference object on which to filter.
	 * @return The original filter if {@code hasUuid == null} or the amended filter combined with AND.
	 */
	public static Predicate andEquals(CriteriaBuilder cb, Supplier<Join<?, ?>> joinSupplier, Predicate filter, HasUuid hasUuid) {

		return hasUuid == null ? filter : andEquals(cb, joinSupplier.get(), filter, hasUuid.getUuid(), AbstractDomainObject.UUID);
	}

	/**
	 * 
	 * @param cb
	 *            The builder of the query to filter.
	 * @param expression
	 *            string field to check for null and "empty-ness".
	 * @return Predicate that results to true if field is not null and not empty.
	 *         Example: "" -> false, null -> false, "SORMAS" -> true.
	 */
	public static Predicate notNullAndNotEmpty(CriteriaBuilder cb, Expression<String> expression) {
		Predicate notNull = cb.isNotNull(expression);
		Predicate notEmpty = cb.gt(cb.length(expression), 0);

		return cb.and(notNull, notEmpty);
	}

	public static Predicate andInValues(Collection<?> values, Predicate filter, CriteriaBuilder cb, Path<Object> path) {
		if (CollectionUtils.isEmpty(values)) {
			return filter;
		}

		Predicate or = null;
		for (List<?> batch : ListUtils.partition(new ArrayList<>(values), ModelConstants.PARAMETER_LIMIT)) {
			if (CollectionUtils.isNotEmpty(batch)) {
				or = CriteriaBuilderHelper.or(cb, or, cb.in(path).value(batch));
			}
		}
		return CriteriaBuilderHelper.and(cb, filter, or);
	}

	public static Predicate unaccentedIlike(CriteriaBuilder cb, Expression<String> valueExpression, String pattern) {
		return unaccentedIlike(cb, valueExpression, cb.literal("%" + pattern + "%"));
	}

	public static Predicate unaccentedIlikePrecise(CriteriaBuilder cb, Expression<String> valueExpression, String value) {
		return unaccentedIlike(cb, valueExpression, cb.literal(value));
	}

	public static Predicate unaccentedIlike(CriteriaBuilder cb, Expression<String> valueExpression, Expression<String> patternExpression) {
		Expression<String> unaccentedValueExpression = cb.function(ExtendedPostgreSQL94Dialect.UNACCENT, String.class, valueExpression);
		Expression<String> unaccentedPatternExpression = cb.function(ExtendedPostgreSQL94Dialect.UNACCENT, String.class, patternExpression);
		return ilike(cb, unaccentedValueExpression, unaccentedPatternExpression);
	}

	public static Predicate ilike(CriteriaBuilder cb, Expression<String> valueExpression, String pattern) {
		return ilike(cb, valueExpression, cb.literal("%" + pattern + "%"));
	}

	public static Predicate ilikePrecise(CriteriaBuilder cb, Expression<String> valueExpression, String value) {
		return ilike(cb, valueExpression, cb.literal(value));
	}

	public static Predicate ilike(CriteriaBuilder cb, Expression<String> valueExpression, Expression<String> patternExpression) {
		return cb.isTrue(cb.function(ExtendedPostgreSQL94Dialect.ILIKE, Boolean.class, valueExpression, patternExpression));
	}

	public static Expression<String> windowFirstValueDesc(
		CriteriaBuilder cb,
		Path<Object> valueProperty,
		Path<Object> partitionProperty,
		Path<Object> orderProperty) {
		return cb.function(ExtendedPostgreSQL94Dialect.WINDOW_FIRST_VALUE_DESC, String.class, valueProperty, partitionProperty, orderProperty);
	}

	public static Expression<String> windowCount(CriteriaBuilder cb, Path<Object> valueProperty, Path<Object> partitionProperty) {
		return cb.function(ExtendedPostgreSQL94Dialect.WINDOW_COUNT, String.class, valueProperty, partitionProperty);
	}

	public static Predicate buildFreeTextSearchPredicate(CriteriaBuilder cb, String searchTerm, Function<String, Predicate> createTextFilter) {
		Predicate predicate = cb.conjunction();

		String[] textFilters = searchTerm.split("\\s+");
		for (String textFilter : textFilters) {
			if (DataHelper.isNullOrEmpty(textFilter)) {
				continue;
			}

			predicate = CriteriaBuilderHelper.and(cb, predicate, createTextFilter.apply(textFilter));
		}

		return predicate;
	}

	@SafeVarargs
	public static <T> Expression<T> coalesce(CriteriaBuilder cb, Class<T> type, Expression<T>... expressions) {
		return cb.function("COALESCE", type, expressions);
	}

	@SafeVarargs
	public static Expression<String> coalesce(CriteriaBuilder cb, Expression<String>... expressions) {
		return coalesce(cb, String.class, expressions);
	}

	public static Predicate applyDateFilter(CriteriaBuilder cb, Predicate filter, Expression path, Date fromDate, Date toDate) {
		if (fromDate != null && toDate != null) {
			filter = and(cb, filter, cb.between(path, fromDate, toDate));
		} else if (fromDate != null) {
			filter = and(cb, filter, cb.greaterThanOrEqualTo(path, fromDate));
		} else if (toDate != null) {
			filter = and(cb, filter, cb.lessThanOrEqualTo(path, toDate));
		}
		return filter;
	}

	public static Predicate limitedDiseasePredicate(CriteriaBuilder cb, User currentUser, Expression<?> diseaseExpression) {
		return limitedDiseasePredicate(cb, currentUser, diseaseExpression, null);
	}

	public static Predicate limitedDiseasePredicate(CriteriaBuilder cb, User currentUser, Expression<?> diseaseExpression, Predicate orElse) {
		if (currentUser == null || CollectionUtils.isEmpty(currentUser.getLimitedDiseases())) {
			return null;
		}

		return or(cb, diseaseExpression.in(currentUser.getLimitedDiseases()), orElse);
	}

	public static Expression<Double> dateDiff(CriteriaBuilder cb, Expression<?> date1, Expression<?> date2) {
		return cb.abs(
			cb.diff(
				cb.function("date_part", Double.class, cb.literal("epoch"), date1),
				cb.function("date_part", Double.class, cb.literal("epoch"), date2)));
	}

	/**
	 * Useful for sorting purposes: to lower case and replace '' (empty string) by NULL.
	 * 
	 * @param cb
	 *            CriteriaBuilder that used to create the expression.
	 * @param expression
	 *            field on which the expression will be applied.
	 * @return changes expression to lower case and replace '' by null.
	 */
	public static Expression<String> lowerAndEmptyToNull(CriteriaBuilder cb, Expression<String> expression) {
		return cb.lower(cb.function(ExtendedPostgreSQL94Dialect.EMPTY_TO_NULL, String.class, expression));
	}

	/**
	 * Sort orders for a text column whose values start with a number ("natural sort"), so that the numbers sort by their value. Use it
	 * for any such column, e.g. house numbers ("12a", "12-14", "Lot B").
	 * <p>
	 * Rows are ordered
	 * <ol>
	 * <li>by the leading number, so "5" &lt; "47" &lt; "456" (as plain text, "456" would come before "5"),</li>
	 * <li>then by the whole text in lower case, so "12a" &lt; "12b" and values without a leading number are ordered among
	 * themselves.</li>
	 * </ol>
	 * Rows without a leading number, resp. without text ('' or NULL), come after all others in both directions (see
	 * {@link #orders(CriteriaBuilder, boolean, Expression...)}).
	 * <p>
	 * Example: ascending gives 5, 12a, 12b, 456, Lot B, (empty); descending gives 456, 12b, 12a, 5, Lot B, (empty).
	 * <p>
	 * A query with {@code distinct(true)} must also select the {@link Order#getExpression()} of every returned order.
	 *
	 * @param cb
	 *            CriteriaBuilder used to create the expressions.
	 * @param value
	 *            The text column to sort by, e.g. {@code location.get(Location.HOUSE_NUMBER)}.
	 * @param ascending
	 *            The requested direction.
	 * @return Two orders: leading number, text. An empty, modifiable list if {@code value} is {@code null}.
	 */
	public static List<Order> naturalSortOrders(CriteriaBuilder cb, Expression<String> value, boolean ascending) {

		if (value == null) {
			return new ArrayList<>();
		}

		return orders(
			cb,
			ascending,
			cb.function(ExtendedPostgreSQL94Dialect.LEADING_NUMBER, BigDecimal.class, value),
			lowerAndEmptyToNull(cb, value));
	}

	/**
	 * Sort orders for the expressions, in their order of priority, all in the requested direction.
	 * <p>
	 * Text expressions (Java type {@link String}) are sorted with '' and whitespace-only text treated as NULL, so empty text sorts like a
	 * missing value: after all values in both directions, by {@code hibernate.order_by.default_null_ordering=last} in persistence.xml.
	 * <p>
	 * Enum expressions are sorted by the caption the list shows, in the user's language, for the enums registered in
	 * {@link CaptionFunctions} (see {@link CaptionFunctions#enumCaption}); other enums by their stored value. Other expressions (dates,
	 * numbers, booleans...) are sorted as they are.
	 * <p>
	 * Examples: {@code orders(cb, ascending, cb.lower(externalId))} with external IDs "b", "A", "", NULL gives "A", "b", then "" and NULL
	 * when ascending, and "b", "A", then "" and NULL when descending. {@code orders(cb, true, sample.get(Sample.PATHOGEN_TEST_RESULT))}
	 * for a FR user gives "En attente", "Indéterminé", "Négatif", "Non terminé", "Positif" instead of the stored order INDETERMINATE,
	 * NEGATIVE, NOT_DONE, PENDING, POSITIVE.
	 * <p>
	 * A query with {@code distinct(true)} must select the {@link Order#getExpression()} of every returned order, not the expressions
	 * passed in: for text they differ.
	 *
	 * @return One order per expression; {@code null} expressions are skipped. An empty, modifiable list if {@code expressions} is
	 *         {@code null}.
	 */
	public static List<Order> orders(CriteriaBuilder cb, boolean ascending, Expression<?>... expressions) {

		if (expressions == null) {
			return new ArrayList<>();
		}

		return Stream.of(expressions).filter(Objects::nonNull).map(expression -> {
			Class<?> javaType = expression.getJavaType();
			Expression<?> sortValue;
			if (javaType != null && javaType.isEnum()) {
				// the caption shown in the list; the stored value itself for enums without a caption function
				sortValue = CAPTION_FUNCTIONS.enumCaption(cb, javaType, expression);
			} else if (String.class.equals(javaType)) {
				sortValue = cb.function(ExtendedPostgreSQL94Dialect.EMPTY_TO_NULL, String.class, expression);
			} else {
				sortValue = expression;
			}
			return ascending ? cb.asc(sortValue) : cb.desc(sortValue);
		}).collect(Collectors.toList());
	}

	public interface OrderBuilder {

		List<Order> build(Expression<?>... expressions);
	}

	/**
	 * @return a builder for {@link #orders(CriteriaBuilder, boolean, Expression...)} in the given direction, so empty text sorts last
	 *         here too.
	 */
	public static OrderBuilder createOrderBuilder(CriteriaBuilder cb, boolean ascending) {
		return (Expression<?>... expressions) -> orders(cb, ascending, expressions);
	}
}
