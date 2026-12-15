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

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;

import org.hibernate.dialect.function.SQLFunction;
import org.hibernate.engine.spi.Mapping;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.type.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.Language;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.contact.ContactCategory;
import de.symeda.sormas.api.contact.ContactClassification;
import de.symeda.sormas.api.contact.ContactRelation;
import de.symeda.sormas.api.contact.ContactStatus;
import de.symeda.sormas.api.contact.FollowUpStatus;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.person.SymptomJournalStatus;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.sample.SamplePurpose;
import de.symeda.sormas.api.therapy.Drug;
import de.symeda.sormas.api.utils.YesNoUnknown;

/**
 * Database functions that turn a stored value into the text a list shows for it (its caption from the properties files, in lower case),
 * so a list can be sorted by that text instead of by the stored value.
 * <p>
 * All functions work the same way: a fixed list of stored values with their captions (see {@link CaptionFunction}). They differ only in
 * where that list comes from:
 * <ul>
 * <li>Enums: one function per enum in {@link #ENUMS}, named {@code enum_caption_<enum>_<language>}, e.g.
 * {@code enum_caption_caseclassification_en}. The stored value is the enum name, for {@link PresentCondition} its ordinal.</li>
 * <li>Constant facilities: {@code facility_caption_<language>}. The facilities with uuid {@link FacilityDto#OTHER_FACILITY_UUID} and
 * {@link FacilityDto#NONE_FACILITY_UUID} are stored with the names "OTHER_FACILITY" / "NO_FACILITY" and shown with their caption, e.g.
 * "Autre établissement" / "Maison ou autre lieu" in FR (see
 * {@link de.symeda.sormas.api.infrastructure.facility.FacilityHelper#buildFacilityString(String, String)}). All other facilities show
 * their name, passed as the second argument.</li>
 * </ul>
 * Every list sorted through {@link de.symeda.sormas.backend.common.CriteriaBuilderHelper#orders} sorts its enum columns by caption
 * automatically, for the enums in {@link #ENUMS}. To support another enum, add it to {@link #ENUMS}; it must be stored by its name
 * ({@code @Enumerated(EnumType.STRING)}) in every entity, otherwise its values match no caption and sort like empty values. To support
 * another kind of column, add a method that returns its stored values with their captions (like {@link #facilityCaptions(Language)}) and
 * register it in {@link #register(BiConsumer)}; no new SQL is needed.
 * <p>
 * The language is part of every function name because Hibernate caches the SQL of a query by its query text: a function that chose the
 * language while rendering would reuse the first language's captions for all others. New languages are covered automatically.
 */
public class CaptionFunctions {

	private static final Logger logger = LoggerFactory.getLogger(CaptionFunctions.class);

	private static final List<Class<? extends Enum<?>>> ENUMS = Arrays.asList(
		Disease.class,
		CaseClassification.class,
		InvestigationStatus.class,
		CaseOutcome.class,
		YesNoUnknown.class,
		FollowUpStatus.class,
		VaccinationStatus.class,
		Sex.class,
		SymptomJournalStatus.class,
		PresentCondition.class,
		ContactRelation.class,
		ContactStatus.class,
		ContactClassification.class,
		ContactCategory.class,
		Drug.class,
		SampleMaterial.class,
		SamplePurpose.class,
		PathogenTestResultType.class);

	/**
	 * Registers all functions for all languages, e.g. {@code new CaptionFunctions().register(this::registerFunction)} in a dialect
	 * constructor. Reads no captions; they are read on the first use of a function.
	 */
	public void register(BiConsumer<String, SQLFunction> registry) {

		if (registry == null) {
			return;
		}
		for (Language language : Language.values()) {
			for (Class<? extends Enum<?>> enumClass : ENUMS) {
				registry.accept(functionName(enumClass, language), new CaptionFunction(language, () -> enumCaptions(enumClass, language)));
			}
			registry.accept(facilityFunctionName(language), new CaptionFunction(language, () -> facilityCaptions(language)));
		}
	}

	/**
	 * @return the function name for the enum in the language, e.g. {@code enum_caption_caseclassification_en}, or {@code null} if no
	 *         function is registered for the enum. A {@code null} language counts as {@link Language#EN}.
	 */
	public String functionName(Class<?> enumClass, Language language) {

		if (enumClass == null || !ENUMS.contains(enumClass)) {
			return null;
		}
		return toFunctionName("enum_caption_" + enumClass.getSimpleName(), language);
	}

	/**
	 * Returns the text the list shows for the enum value, in lower case and in the current user's language, so a list column sorts by that
	 * text instead of by the stored value. Example: case classification ascending gives "Confirmed case", "Not a case", "Not yet
	 * classified", "Possible case", "Probable case" instead of the stored order CONFIRMED, NOT_CLASSIFIED, NO_CASE, PROBABLE, SUSPECT.
	 * {@code values}: the stored value, for {@link Disease} followed by the disease details (shown for OTHER).
	 * Falls back to the stored value for a class without a registered function (any class that is not in {@link #ENUMS}, e.g. an enum
	 * not registered yet), so a missing registration never makes the query fail.
	 */
	public Expression<?> enumCaption(CriteriaBuilder cb, Class<?> enumClass, Expression<?>... values) {

		if (values == null || values.length == 0 || values[0] == null) {
			return cb.nullLiteral(String.class);
		}
		String functionName = functionName(enumClass, I18nProperties.getUserLanguage());
		return functionName != null ? cb.function(functionName, String.class, values) : values[0];
	}

	/**
	 * @return the name of the facility function for the language, e.g. {@code facility_caption_fr}. Arguments: (?1) facility uuid,
	 *         (?2) facility name. A {@code null} language counts as {@link Language#EN}.
	 */
	public String facilityFunctionName(Language language) {
		return toFunctionName("facility_caption", language);
	}

	private String toFunctionName(String prefix, Language language) {
		return (prefix + "_" + (language != null ? language : Language.EN).name()).toLowerCase(Locale.ROOT);
	}

	/**
	 * @return the stored value of every enum constant with the caption the list shows (same rules as the enum's toString(), resp.
	 *         Disease.toShortString()). Example for {@link CaseClassification} in {@link Language#EN}: "CONFIRMED" → "Confirmed case",
	 *         "NO_CASE" → "Not a case", ... {@link Disease#OTHER} is left out: the list shows its details, passed as the second argument.
	 */
	private Map<Object, String> enumCaptions(Class<? extends Enum<?>> enumClass, Language language) {

		// PresentCondition is stored as its ordinal (a number), all other enums as their name
		boolean ordinal = enumClass == PresentCondition.class;
		Map<Object, String> captions = new LinkedHashMap<>();
		for (Enum<?> constant : enumClass.getEnumConstants()) {
			if (constant != Disease.OTHER) {
				captions.put(ordinal ? constant.ordinal() : constant.name(), enumCaption(constant, language));
			}
		}
		return captions;
	}

	/**
	 * @return the caption the list shows for the constant, e.g. "COVID-19" for {@link Disease#CORONAVIRUS}; the enum name if it cannot
	 *         be read. Never {@code null}.
	 */
	private String enumCaption(Enum<?> constant, Language language) {

		try {
			Enum<?> shown = constant == VaccinationStatus.RECOVERED ? VaccinationStatus.HAD_THE_DISEASE : constant;
			String caption = null;
			if (shown instanceof Disease) {
				// returns the name itself if there is no short caption
				caption = I18nProperties.getEnumCaption(language, "Disease.Short", shown.name());
			}
			if (caption == null || caption.equals(shown.name())) {
				caption = I18nProperties.getEnumCaption(language, shown);
			}
			return caption != null ? caption : constant.name();
		} catch (RuntimeException e) {
			logger.warn("Could not read the caption of {} for {}, using its name", constant, language, e);
			return constant.name();
		}
	}

	/**
	 * @return the uuids of the constant facilities with their caption, e.g. for {@link Language#FR}: "SORMAS-CONSTID-OTHERS-FACILITY" →
	 *         "Autre établissement", "SORMAS-CONSTID-ISNONE-FACILITY" → "Maison ou autre lieu".
	 */
	private Map<Object, String> facilityCaptions(Language language) {

		Map<Object, String> captions = new LinkedHashMap<>();
		captions.put(FacilityDto.OTHER_FACILITY_UUID, facilityCaption(FacilityDto.OTHER_FACILITY, language));
		captions.put(FacilityDto.NONE_FACILITY_UUID, facilityCaption(FacilityDto.NO_FACILITY, language));
		return captions;
	}

	/**
	 * @return the caption of the constant facility, e.g. "Autre établissement" for OTHER_FACILITY in {@link Language#FR}; the key itself
	 *         (the stored name) if it cannot be read. Never {@code null}.
	 */
	private String facilityCaption(String captionKey, Language language) {

		try {
			String caption = I18nProperties.getPrefixCaption(language, FacilityDto.I18N_PREFIX, captionKey, captionKey);
			return caption != null ? caption : captionKey;
		} catch (RuntimeException e) {
			logger.warn("Could not read the caption of {} for {}, using the stored name", captionKey, language, e);
			return captionKey;
		}
	}

	/**
	 * One function: (?1) the stored value, (?2, optional) the text shown for values without a caption. Gives the caption of the value in
	 * lower case, else (?2) in lower case with "" treated like {@code NULL}, else {@code NULL}. A {@code NULL} value gives {@code NULL}.
	 * Example for {@link Disease} in {@link Language#EN} (OTHER has no caption, so it shows the details):
	 *
	 * <pre>
	 * (CASE WHEN cases.disease IS NULL THEN CAST(NULL AS VARCHAR) ELSE (CASE cases.disease WHEN 'AFP' THEN 'afp' ...
	 *  WHEN 'CORONAVIRUS' THEN 'covid-19' ... ELSE LOWER(NULLIF(TRIM(cases.diseasedetails), '')) END) END)
	 * </pre>
	 *
	 * Values are SQL literals (numbers as they are, text in single quotes), captions are text literals; single quotes are doubled. The
	 * captions are read on the first render and then kept, so every render of a query gives identical SQL. If they cannot be read at all,
	 * every value shows (?2), so sorting never fails.
	 */
	private static class CaptionFunction implements SQLFunction {

		private static final String NULL_TEXT = "CAST(NULL AS VARCHAR)";

		private final Language language;
		private final Locale locale;
		private final Supplier<Map<Object, String>> captionSupplier;
		/**
		 * " WHEN 'A' THEN 'caption a' ..."; built once.
		 */
		private volatile String whenClauses;

		private CaptionFunction(Language language, Supplier<Map<Object, String>> captionSupplier) {
			this.language = language;
			this.locale = language != null && language.getLocale() != null ? language.getLocale() : Locale.ENGLISH;
			this.captionSupplier = captionSupplier;
		}

		@Override
		public boolean hasArguments() {
			return true;
		}

		@Override
		public boolean hasParenthesesIfNoArguments() {
			return true;
		}

		@Override
		public Type getReturnType(Type firstArgumentType, Mapping mapping) {
			return StandardBasicTypes.STRING;
		}

		@SuppressWarnings("rawtypes")
		@Override
		public String render(Type firstArgumentType, List arguments, SessionFactoryImplementor factory) {

			if (arguments == null || arguments.isEmpty() || arguments.get(0) == null) {
				return NULL_TEXT;
			}
			Object value = arguments.get(0);
			String otherText = arguments.size() > 1 && arguments.get(1) != null ? "LOWER(NULLIF(TRIM(" + arguments.get(1) + "), ''))" : NULL_TEXT;
			return "(CASE WHEN " + value + " IS NULL THEN " + NULL_TEXT + " ELSE (CASE " + value + getWhenClauses() + " ELSE " + otherText
				+ " END) END)";
		}

		private String getWhenClauses() {

			if (whenClauses == null) {
				synchronized (this) {
					if (whenClauses == null) {
						whenClauses = buildWhenClauses();
					}
				}
			}
			return whenClauses;
		}

		private String buildWhenClauses() {

			Map<Object, String> captions;
			try {
				captions = captionSupplier != null ? captionSupplier.get() : null;
			} catch (RuntimeException e) {
				logger.warn("Could not read the captions for {}, sorting by the stored text", language, e);
				captions = null;
			}
			if (captions == null || captions.isEmpty()) {
				// CASE needs at least one WHEN; this one never matches, so every value shows the other text
				return " WHEN NULL THEN " + NULL_TEXT;
			}

			StringBuilder clauses = new StringBuilder();
			for (Map.Entry<Object, String> entry : captions.entrySet()) {
				if (entry.getKey() != null) {
					clauses.append(" WHEN ")
						.append(toSqlLiteral(entry.getKey()))
						.append(" THEN ")
						.append(toSqlLiteral((entry.getValue() != null ? entry.getValue() : String.valueOf(entry.getKey())).toLowerCase(locale)));
				}
			}
			return clauses.length() > 0 ? clauses.toString() : " WHEN NULL THEN " + NULL_TEXT;
		}

		/**
		 * @return a number as it is, anything else as a text literal with single quotes doubled, e.g. 2 → {@code 2},
		 *         "children's fever" → {@code 'children''s fever'}.
		 */
		private String toSqlLiteral(Object value) {

			if (value instanceof Number) {
				return value.toString();
			}
			return "'" + String.valueOf(value).replace("'", "''") + "'";
		}
	}
}
