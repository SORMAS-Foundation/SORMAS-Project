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

package de.symeda.sormas.backend;

import java.sql.Types;

import org.hibernate.dialect.PostgreSQL94Dialect;
import org.hibernate.dialect.function.SQLFunctionTemplate;
import org.hibernate.dialect.function.StandardSQLFunction;
import org.hibernate.type.StandardBasicTypes;

import com.vladmihalcea.hibernate.type.json.JsonStringType;

import de.symeda.sormas.backend.vaccination.VaccinationService;

public class ExtendedPostgreSQL94Dialect extends PostgreSQL94Dialect {

	public final static String SIMILARITY_OPERATOR = "similarity_operator";
	public final static String ARRAY_CONTAINS_TEXT = "array_contains_operator";
	public final static String JSON_EXTRACT_PATH_TEXT = "json_extract_path_text";
	public final static String ARRAY_TO_STRING = "array_to_string";
	public final static String ARRAY_AGG = "array_agg";
	// forces the use of the concat function, by default hibernate uses `||` operator
	public final static String CONCAT_FUNCTION = "concat_function";
	public static final String DATE = "date";
	public final static String UNACCENT = "unaccent";
	public final static String ILIKE = "ilike";
	public final static String WINDOW_FIRST_VALUE_DESC = "window_first_value_desc";
	public final static String WINDOW_COUNT = "window_count";
	public final static String GREATEST = "greatest";
	public final static String TIMESTAMP_SUBTRACT_14_DAYS = "timestamp_subtract_14_days";
	public final static String AT_END_OF_DAY = "at_end_of_day";
	public final static String FULLTEXT_SEARCH = "fulltext_search";
	public final static String EMPTY_TO_NULL = "empty_to_null";
	/**
	 * Leading digits of a text value as a number, ignoring leading whitespace; {@code NULL} if the value does not start with a digit.
	 * Examples: "456" → 456, " 12a" → 12, "12-14" → 12, "0012" → 12, "Lot B" → NULL, "" → NULL, NULL → NULL.
	 * The result is {@code numeric} (unbounded), so a long digit sequence cannot overflow.
	 */
	public final static String LEADING_NUMBER = "leading_number";
	/**
	 * Age of a person as a sortable number (higher = older), from (?1) birth year, (?2) birth month, (?3) birth day, (?4) approximate age,
	 * (?5) approximate age type ('YEARS', 'MONTHS', 'DAYS').
	 * <ul>
	 * <li>Birth year set: age = today - birth date. A missing month counts as January, a missing day as the 1st of the month.</li>
	 * <li>No birth year, approximate age set: the approximate age in the same unit; a missing type counts as years.</li>
	 * <li>Neither: {@code NULL}.</li>
	 * </ul>
	 * Dates are counted as year * 372 + (month - 1) * 31 + (day - 1), i.e. every month has 31 days. This keeps the order of real dates,
	 * never builds a date (so invalid parts like day 31 in February or month 0 cannot throw), and puts approximate ages on the same
	 * scale (1 year = 372, 1 month = 31, 1 day = 1). All arithmetic is bigint, so large values cannot overflow.
	 * Examples with today = 2026-12-14 (key 2026 * 372 + 11 * 31 + 13 = 754,026):
	 * born 1996, no month/day (counts as 1996-01-01, key 742,512) → 11,514 (30 years + 11 months + 13 days);
	 * born 1996-12, no day (counts as 1996-12-01, key 742,853) → 11,173 (30 years + 13 days);
	 * approximately 7 years, no birth year → 2,604; approximately 8 months → 248; nothing set → NULL.
	 */
	public final static String AGE_SORT_KEY = "age_sort_key";
	/**
	 * SQL of {@link #AGE_SORT_KEY}, valid for PostgreSQL and H2.
	 */
	public final static String AGE_SORT_KEY_SQL = "CASE"
		+ " WHEN ?1 IS NOT NULL THEN"
		+ " (CAST(EXTRACT(YEAR FROM CURRENT_DATE) AS bigint) * 372 + (CAST(EXTRACT(MONTH FROM CURRENT_DATE) AS bigint) - 1) * 31"
		+ " + CAST(EXTRACT(DAY FROM CURRENT_DATE) AS bigint) - 1)"
		+ " - (CAST(?1 AS bigint) * 372 + (CAST(COALESCE(?2, 1) AS bigint) - 1) * 31 + CAST(COALESCE(?3, 1) AS bigint) - 1)"
		+ " WHEN ?4 IS NOT NULL THEN"
		+ " CAST(?4 AS bigint) * CASE ?5 WHEN 'MONTHS' THEN 31 WHEN 'DAYS' THEN 1 ELSE 372 END"
		+ " ELSE NULL END";

	public ExtendedPostgreSQL94Dialect() {
		super();
		// needed because of hibernate bug: https://hibernate.atlassian.net/browse/HHH-11938
		registerFunction("regexp_replace", new StandardSQLFunction("regexp_replace"));
		registerFunction(ARRAY_TO_STRING, new StandardSQLFunction(ARRAY_TO_STRING));
		registerFunction(CONCAT_FUNCTION, new StandardSQLFunction("concat"));
		registerFunction(ARRAY_AGG, new StandardSQLFunction(ARRAY_AGG));
		registerHibernateType(Types.OTHER, JsonStringType.class.getName());
		registerFunction(SIMILARITY_OPERATOR, new SQLFunctionTemplate(StandardBasicTypes.BOOLEAN, "?1 % ?2"));
		registerFunction(UNACCENT, new SQLFunctionTemplate(StandardBasicTypes.STRING, "unaccent(?1)"));
		registerFunction(ILIKE, new SQLFunctionTemplate(StandardBasicTypes.BOOLEAN, "?1 ILIKE ?2"));
		registerFunction(
			WINDOW_FIRST_VALUE_DESC,
			new SQLFunctionTemplate(
				StandardBasicTypes.STRING,
				"FIRST_VALUE(?1) OVER (PARTITION BY ?2 ORDER BY ?3 DESC RANGE BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING)"));
		registerFunction(
			WINDOW_COUNT,
			new SQLFunctionTemplate(
				StandardBasicTypes.LONG,
				"COUNT(?1) OVER (PARTITION BY ?2 RANGE BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING)"));
		registerFunction(GREATEST, new StandardSQLFunction(GREATEST));
		registerFunction(ARRAY_CONTAINS_TEXT, new SQLFunctionTemplate(StandardBasicTypes.BOOLEAN, "?1 @> array[?2]::text[]"));
		registerFunction(JSON_EXTRACT_PATH_TEXT, new SQLFunctionTemplate(StandardBasicTypes.STRING, "json_extract_path_text(?1, ?2)"));
		registerFunction(
			TIMESTAMP_SUBTRACT_14_DAYS,
			new SQLFunctionTemplate(StandardBasicTypes.DATE, "?1 - interval '" + VaccinationService.REPORT_DATE_RELEVANT_DAYS + " days'"));
		registerFunction(AT_END_OF_DAY, new SQLFunctionTemplate(StandardBasicTypes.DATE, "?1::date + interval '1 day' - interval '1 microsecond'"));
		registerFunction(FULLTEXT_SEARCH, new SQLFunctionTemplate(StandardBasicTypes.BOOLEAN, "?1 @@ plainto_tsquery('simple', unaccent(?2))"));
		registerFunction(EMPTY_TO_NULL, new SQLFunctionTemplate(StandardBasicTypes.STRING, "NULLIF(TRIM(?1), '')"));
		registerFunction(LEADING_NUMBER, new SQLFunctionTemplate(StandardBasicTypes.BIG_DECIMAL, "CAST(SUBSTRING(?1 FROM '^\\s*([0-9]+)') AS numeric)"));
		registerFunction(AGE_SORT_KEY, new SQLFunctionTemplate(StandardBasicTypes.LONG, AGE_SORT_KEY_SQL));
		new CaptionFunctions().register(this::registerFunction);
	}
}
