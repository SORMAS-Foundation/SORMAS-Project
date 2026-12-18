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

package de.symeda.sormas.backend.caze;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.function.BiFunction;

import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Tuple;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.From;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Selection;
import javax.persistence.criteria.Subquery;

import org.apache.commons.collections4.CollectionUtils;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseCriteria;
import de.symeda.sormas.api.caze.CaseIndexDetailedDto;
import de.symeda.sormas.api.caze.CaseIndexDto;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.contact.ContactIndexDto;
import de.symeda.sormas.api.contact.FollowUpStatus;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.person.PersonContactDetailType;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.person.SymptomJournalStatus;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.backend.CaptionFunctions;
import de.symeda.sormas.backend.ExtendedPostgreSQL94Dialect;
import de.symeda.sormas.backend.common.AbstractDomainObject;
import de.symeda.sormas.backend.common.CriteriaBuilderHelper;
import de.symeda.sormas.backend.contact.Contact;
import de.symeda.sormas.backend.event.Event;
import de.symeda.sormas.backend.event.EventParticipant;
import de.symeda.sormas.backend.infrastructure.community.Community;
import de.symeda.sormas.backend.infrastructure.district.District;
import de.symeda.sormas.backend.infrastructure.facility.Facility;
import de.symeda.sormas.backend.infrastructure.pointofentry.PointOfEntry;
import de.symeda.sormas.backend.infrastructure.region.Region;
import de.symeda.sormas.backend.location.Location;
import de.symeda.sormas.backend.person.Person;
import de.symeda.sormas.backend.person.PersonContactDetail;
import de.symeda.sormas.backend.sample.Sample;
import de.symeda.sormas.backend.symptoms.Symptoms;
import de.symeda.sormas.backend.user.CurrentUserService;
import de.symeda.sormas.backend.user.User;
import de.symeda.sormas.backend.util.JurisdictionHelper;
import de.symeda.sormas.backend.util.ModelConstants;

@Stateless
@LocalBean
public class CaseListCriteriaBuilder {

	@PersistenceContext(unitName = ModelConstants.PERSISTENCE_UNIT_NAME)
	private EntityManager em;
	@EJB
	private CaseService caseService;

	@Inject
	private CurrentUserService currentUserService;

	private final CaptionFunctions captionFunctions = new CaptionFunctions();

	public CriteriaQuery<Tuple> buildIndexCriteria(CaseCriteria caseCriteria, List<SortProperty> sortProperties, List<Long> ids) {
		return buildIndexCriteria(this::getCaseIndexSelections, caseCriteria, this::getIndexOrders, sortProperties, false, ids);
	}

	public CriteriaQuery<Tuple> buildIndexDetailedCriteria(CaseCriteria caseCriteria, List<SortProperty> sortProperties, List<Long> ids) {

		return buildIndexCriteria(this::getCaseIndexDetailedSelections, caseCriteria, this::getIndexDetailOrders, sortProperties, true, ids);
	}

	public CriteriaQuery<Tuple> buildIndexCriteriaPrefetchIds(CaseCriteria caseCriteria, List<SortProperty> sortProperties) {
		return buildIndexCriteria(this::getCaseIndexSelections, caseCriteria, this::getIndexOrders, sortProperties, false, null);
	}

	public CriteriaQuery<Tuple> buildIndexDetailedCriteriaPrefetchIds(CaseCriteria caseCriteria, List<SortProperty> sortProperties) {

		return buildIndexCriteria(this::getCaseIndexDetailedSelections, caseCriteria, this::getIndexDetailOrders, sortProperties, true, null);
	}

	private CriteriaQuery<Tuple> buildIndexCriteria(
		BiFunction<Root<Case>, CaseQueryContext, List<Selection<?>>> selectionProvider,
		CaseCriteria caseCriteria,
		OrderExpressionProvider orderExpressionProvider,
		List<SortProperty> sortProperties,
		boolean detailed,
		List<Long> ids) {

		boolean prefetchIds = ids == null;

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Tuple> cq = cb.createQuery(Tuple.class);
		Root<Case> caze = cq.from(Case.class);
		final CaseQueryContext caseQueryContext = new CaseQueryContext(cb, cq, caze);
		final CaseJoins joins = caseQueryContext.getJoins();

		Subquery<Integer> visitCountSq = cq.subquery(Integer.class);
		Root<Case> visitCountRoot = visitCountSq.from(Case.class);
		visitCountSq.where(cb.equal(visitCountRoot.get(AbstractDomainObject.ID), caze.get(AbstractDomainObject.ID)));
		visitCountSq.select(cb.size(visitCountRoot.get(Case.VISITS)));

		List<Selection<?>> selectionList = new ArrayList<>();

		Expression<Date> latestChangedDateFunction =
			cb.function(ExtendedPostgreSQL94Dialect.GREATEST, Date.class, caze.get(Contact.CHANGE_DATE), joins.getPerson().get(Person.CHANGE_DATE));

		List<Selection<?>> orderBySelections = new ArrayList<>();
		List<Order> order = new ArrayList<>();
		if (!CollectionUtils.isEmpty(sortProperties)) {
			for (SortProperty sortProperty : sortProperties) {
				// house numbers: shared natural sort; all others: shared orders. Both put empty values last in both directions.
				List<Order> propertyOrders = detailed && CaseIndexDetailedDto.HOUSE_NUMBER.equals(sortProperty.propertyName)
					? CriteriaBuilderHelper.naturalSortOrders(cb, joins.getPersonAddress().get(Location.HOUSE_NUMBER), sortProperty.ascending)
					: CriteriaBuilderHelper.orders(
						cb,
						sortProperty.ascending,
						orderExpressionProvider.forProperty(sortProperty, caze, joins, cb).toArray(new Expression<?>[0]));
				// select the orders' expressions, not the provided ones: for text they differ
				propertyOrders.forEach(propertyOrder -> orderBySelections.add(propertyOrder.getExpression()));
				order.addAll(propertyOrders);
			}
		} else {
			orderBySelections.add(latestChangedDateFunction);
			order.add(cb.desc(latestChangedDateFunction));
		}

		// Tie-breaker: rows with equal sort values (e.g. many cases with the same city) would otherwise come back in an arbitrary order
		// that can change between queries, which looks unsorted and lets rows repeat or disappear across lazy-loaded pages.
		Expression<Long> idTieBreaker = caze.get(AbstractDomainObject.ID);
		orderBySelections.add(idTieBreaker);
		order.add(cb.asc(idTieBreaker));
		cq.orderBy(order);

		if (prefetchIds) {
			selectionList.add(caze.get(AbstractDomainObject.ID));
		} else {
			selectionList.addAll(selectionProvider.apply(caze, caseQueryContext));
			selectionList.add(visitCountSq);

			if (detailed) {
				// Events count subquery
				if (currentUserService.hasUserRight(UserRight.EVENT_VIEW)) {
					Subquery<Long> eventCountSq = cq.subquery(Long.class);
					Root<EventParticipant> eventCountRoot = eventCountSq.from(EventParticipant.class);
					Join<EventParticipant, Event> event = eventCountRoot.join(EventParticipant.EVENT, JoinType.INNER);
					Join<EventParticipant, Case> resultingCase = eventCountRoot.join(EventParticipant.RESULTING_CASE, JoinType.INNER);
					eventCountSq.where(
						cb.and(
							cb.equal(resultingCase.get(Case.ID), caze.get(Case.ID)),
							cb.isFalse(event.get(Event.DELETED)),
							cb.isFalse(eventCountRoot.get(EventParticipant.DELETED))));
					eventCountSq.select(cb.countDistinct(event.get(Event.ID)));
					selectionList.add(eventCountSq);
				}

				// Latest sampleDateTime subquery
				Subquery<Timestamp> latestSampleDateTimeSq = cq.subquery(Timestamp.class);
				Root<Sample> sample = latestSampleDateTimeSq.from(Sample.class);
				Path<Timestamp> sampleDateTime = sample.get(Sample.SAMPLE_DATE_TIME);
				latestSampleDateTimeSq.where(
					cb.equal(sample.join(Sample.ASSOCIATED_CASE, JoinType.LEFT).get(AbstractDomainObject.ID), caze.get(AbstractDomainObject.ID)),
					cb.isFalse(sample.get(Sample.DELETED)));
				latestSampleDateTimeSq.select(cb.greatest(sampleDateTime));
				selectionList.add(latestSampleDateTimeSq);

				// Samples count subquery
				Subquery<Long> sampleCountSq = cq.subquery(Long.class);
				Root<Sample> sampleCountRoot = sampleCountSq.from(Sample.class);
				sampleCountSq.where(
					cb.equal(
						sampleCountRoot.join(Sample.ASSOCIATED_CASE, JoinType.LEFT).get(AbstractDomainObject.ID),
						caze.get(AbstractDomainObject.ID)),
					cb.isFalse(sampleCountRoot.get(Sample.DELETED)));
				sampleCountSq.select(cb.countDistinct(sampleCountRoot.get(AbstractDomainObject.ID)));
				selectionList.add(sampleCountSq);
			}
		}

		// include order by in the select
		selectionList.addAll(orderBySelections);

		cq.multiselect(selectionList);
		cq.distinct(true);

		CaseUserFilterCriteria caseUserFilterCriteria = new CaseUserFilterCriteria();
		if (caseCriteria != null) {
			caseUserFilterCriteria.setIncludeCasesFromOtherJurisdictions(caseCriteria.getIncludeCasesFromOtherJurisdictions());
		}

		Predicate filter = caseService.createUserFilter(caseQueryContext, caseUserFilterCriteria);

		if (!prefetchIds) {
			filter = CriteriaBuilderHelper.and(cb, filter, caze.get(AbstractDomainObject.ID).in(ids));
		}

		if (caseCriteria != null) {
			Predicate criteriaFilter = caseService.createCriteriaFilter(caseCriteria, caseQueryContext);
			filter = CriteriaBuilderHelper.and(cb, filter, criteriaFilter);
		}

		if (filter != null) {
			cq.where(filter);
		}

		return cq;
	}

	public List<Selection<?>> getCaseIndexSelections(From<?, Case> root, CaseQueryContext caseQueryContext) {

		final CaseJoins joins = caseQueryContext.getJoins();
		final CriteriaBuilder cb = caseQueryContext.getCriteriaBuilder();
		return Arrays.asList(
			root.get(AbstractDomainObject.ID),
			root.get(Case.UUID),
			root.get(Case.EPID_NUMBER),
			root.get(Case.EXTERNAL_ID),
			root.get(Case.EXTERNAL_TOKEN),
			root.get(Case.INTERNAL_TOKEN),
			root.get(Case.CASE_REFERENCE_NUMBER),
			joins.getPerson().get(Person.UUID),
			joins.getPerson().get(Person.NATIONAL_HEALTH_ID),
			joins.getPerson().get(Person.FIRST_NAME),
			joins.getPerson().get(Person.LAST_NAME),
			root.get(Case.DISEASE),
			root.get(Case.DISEASE_VARIANT_VALUE),
			root.get(Case.DISEASE_DETAILS),
			root.get(Case.CASE_CLASSIFICATION),
			root.get(Case.INVESTIGATION_STATUS),
			joins.getPerson().get(Person.PRESENT_CONDITION),
			root.get(Case.REPORT_DATE),
			root.get(AbstractDomainObject.CREATION_DATE),
			joins.getRegion().get(Region.UUID),
			joins.getDistrict().get(District.UUID),
			joins.getFacility().get(Facility.UUID),
			joins.getFacility().get(Facility.NAME),
			root.get(Case.HEALTH_FACILITY_DETAILS),
			joins.getPointOfEntry().get(PointOfEntry.UUID),
			joins.getPointOfEntry().get(PointOfEntry.NAME),
			root.get(Case.POINT_OF_ENTRY_DETAILS),
			joins.getSurveillanceOfficer().get(User.UUID),
			root.get(Case.OUTCOME),
			joins.getPerson().get(Person.APPROXIMATE_AGE),
			joins.getPerson().get(Person.APPROXIMATE_AGE_TYPE),
			joins.getPerson().get(Person.BIRTHDATE_DD),
			joins.getPerson().get(Person.BIRTHDATE_MM),
			joins.getPerson().get(Person.BIRTHDATE_YYYY),
			joins.getPerson().get(Person.SEX),
			root.get(Case.QUARANTINE_TO),
			root.get(Case.COMPLETENESS),
			root.get(Case.FOLLOW_UP_STATUS),
			root.get(Case.FOLLOW_UP_UNTIL),
			joins.getPerson().get(Person.SYMPTOM_JOURNAL_STATUS),
			root.get(Case.VACCINATION_STATUS),
			root.get(Case.CHANGE_DATE),
			joins.getFacility().get(Facility.ID),
			joins.getResponsibleRegion().get(Region.UUID),
			joins.getResponsibleDistrict().get(District.UUID),
			joins.getResponsibleDistrict().get(District.NAME),
			root.get(Case.DELETION_REASON),
			root.get(Case.OTHER_DELETION_REASON),
			JurisdictionHelper.booleanSelector(cb, caseService.inJurisdictionOrOwned(caseQueryContext)));
	}

	private List<Expression<?>> getIndexOrders(SortProperty sortProperty, Root<Case> caze, CaseJoins joins, CriteriaBuilder cb) {

		// be careful to not put in the wrong place with the "leaky" switch case usage.

		switch (sortProperty.propertyName) {
		// person fields
		case CaseIndexDto.PERSON_UUID:
			return Collections.singletonList(joins.getPerson().get(Person.UUID));
		// enum fields: sorted by the caption shown in the list, not by the stored value
		case CaseIndexDto.PRESENT_CONDITION:
			return Collections.singletonList(captionFunctions.enumCaption(cb, PresentCondition.class, joins.getPerson().get(Person.PRESENT_CONDITION)));
		case CaseIndexDto.SEX:
			return Collections.singletonList(captionFunctions.enumCaption(cb, Sex.class, joins.getPerson().get(Person.SEX)));
		case ContactIndexDto.SYMPTOM_JOURNAL_STATUS:
			return Collections.singletonList(captionFunctions.enumCaption(cb, SymptomJournalStatus.class, joins.getPerson().get(Person.SYMPTOM_JOURNAL_STATUS)));
		case CaseIndexDto.PERSON_NATIONAL_HEALTH_ID:
			return Collections.singletonList(CriteriaBuilderHelper.lowerAndEmptyToNull(cb, joins.getPerson().get(Person.NATIONAL_HEALTH_ID)));
		case CaseIndexDto.PERSON_FIRST_NAME:
			return Collections.singletonList(cb.lower(joins.getPerson().get(Person.FIRST_NAME)));
		case CaseIndexDto.PERSON_LAST_NAME:
			return Collections.singletonList(cb.lower(joins.getPerson().get(Person.LAST_NAME)));
		case CaseIndexDto.AGE_AND_BIRTH_DATE:
			// Sort by the real age: from the birth date if the year is known (missing month = January, missing day = 1st),
			// otherwise from the approximate age in its unit (years/months/days). Ascending = youngest first.
			return Collections.singletonList(
				cb.function(
					ExtendedPostgreSQL94Dialect.AGE_SORT_KEY,
					Long.class,
					joins.getPerson().get(Person.BIRTHDATE_YYYY),
					joins.getPerson().get(Person.BIRTHDATE_MM),
					joins.getPerson().get(Person.BIRTHDATE_DD),
					joins.getPerson().get(Person.APPROXIMATE_AGE),
					joins.getPerson().get(Person.APPROXIMATE_AGE_TYPE)));

		// other
		case CaseIndexDto.REGION_UUID:
			return Collections.singletonList(joins.getRegion().get(Region.UUID));
		case CaseIndexDto.DISTRICT_UUID:
			return Collections.singletonList(joins.getDistrict().get(District.UUID));
		case CaseIndexDto.RESPONSIBLE_DISTRICT_NAME:
			return Collections.singletonList(cb.lower(joins.getResponsibleDistrict().get(District.NAME)));
		case CaseIndexDto.HEALTH_FACILITY_UUID:
			return Collections.singletonList(joins.getFacility().get(Facility.UUID));
		case CaseIndexDto.HEALTH_FACILITY_NAME:
			// Sort by the visible text, not by the facility join, which orders by the facility's database id: the facility name, and for
			// the constant facilities their caption ("Other facility", "Home or other place") instead of the stored "OTHER_FACILITY" /
			// "NO_FACILITY". The details are the tie-breaker for cases in the same facility.
			return Arrays.asList(
				cb.function(
					captionFunctions.facilityFunctionName(I18nProperties.getUserLanguage()),
					String.class,
					joins.getFacility().get(Facility.UUID),
					joins.getFacility().get(Facility.NAME)),
				CriteriaBuilderHelper.lowerAndEmptyToNull(cb, caze.get(Case.HEALTH_FACILITY_DETAILS)));
		case CaseIndexDto.POINT_OF_ENTRY_NAME:
			return Collections.singletonList(cb.lower(joins.getPointOfEntry().get(PointOfEntry.NAME)));
		case CaseIndexDto.SURVEILLANCE_OFFICER_UUID:
			return Collections.singletonList(joins.getSurveillanceOfficer().get(User.UUID));

		// case fields
		case CaseIndexDto.DISEASE_VARIANT:
			return Collections.singletonList(caze.get(Case.DISEASE_VARIANT_VALUE));
		case CaseIndexDto.DISEASE:
			// the list shows the short caption, and for OTHER the disease details: OTHER cases sort by their details among the other diseases
			return Collections.singletonList(captionFunctions.enumCaption(cb, Disease.class, caze.get(Case.DISEASE), caze.get(Case.DISEASE_DETAILS)));
		// enum fields: sorted by the caption shown in the list, not by the stored value
		case CaseIndexDto.CASE_CLASSIFICATION:
			return Collections.singletonList(captionFunctions.enumCaption(cb, CaseClassification.class, caze.get(Case.CASE_CLASSIFICATION)));
		case CaseIndexDto.INVESTIGATION_STATUS:
			return Collections.singletonList(captionFunctions.enumCaption(cb, InvestigationStatus.class, caze.get(Case.INVESTIGATION_STATUS)));
		case CaseIndexDto.OUTCOME:
			return Collections.singletonList(captionFunctions.enumCaption(cb, CaseOutcome.class, caze.get(Case.OUTCOME)));
		case CaseIndexDetailedDto.RE_INFECTION:
			return Collections.singletonList(captionFunctions.enumCaption(cb, YesNoUnknown.class, caze.get(Case.RE_INFECTION)));
		case CaseIndexDto.FOLLOW_UP_STATUS:
			return Collections.singletonList(captionFunctions.enumCaption(cb, FollowUpStatus.class, caze.get(Case.FOLLOW_UP_STATUS)));
		case CaseIndexDto.VACCINATION_STATUS:
			return Collections.singletonList(captionFunctions.enumCaption(cb, VaccinationStatus.class, caze.get(Case.VACCINATION_STATUS)));
		// 		case normal fields
		case CaseIndexDto.REPORT_DATE:
		case CaseIndexDto.CREATION_DATE:
		case CaseIndexDto.ID:
		case CaseIndexDto.UUID:
		case CaseIndexDto.QUARANTINE_TO:
		case CaseIndexDto.COMPLETENESS:
		case CaseIndexDto.FOLLOW_UP_UNTIL:
		case CaseIndexDto.DISEASE_DETAILS:
			return Collections.singletonList(caze.get(sortProperty.propertyName));
		// text fields that may be empty: '' is treated like NULL, so empty values sort last (in both directions, see buildIndexCriteria)
		case CaseIndexDto.EPID_NUMBER:
		case CaseIndexDto.EXTERNAL_ID:
		case CaseIndexDto.EXTERNAL_TOKEN:
		case CaseIndexDto.INTERNAL_TOKEN:
		case CaseIndexDto.CASE_REFERENCE_NUMBER:
			return Collections.singletonList(CriteriaBuilderHelper.lowerAndEmptyToNull(cb, caze.get(sortProperty.propertyName)));
		default:
			throw new IllegalArgumentException(sortProperty.propertyName);
		}
	}

	private List<Selection<?>> getCaseIndexDetailedSelections(Root<Case> caze, CaseQueryContext caseQueryContext) {

		CaseJoins joins = caseQueryContext.getJoins();

		CriteriaBuilder cb = caseQueryContext.getCriteriaBuilder();
		Join<Person, PersonContactDetail> phone = getPrimaryPhoneJoin(joins, cb);

		List<Selection<?>> selections = new ArrayList<>(getCaseIndexSelections(caze, caseQueryContext));
		selections.addAll(
			Arrays.asList(
				caze.get(Case.RE_INFECTION),
				joins.getPersonAddress().get(Location.CITY),
				joins.getPersonAddress().get(Location.STREET),
				joins.getPersonAddress().get(Location.HOUSE_NUMBER),
				joins.getPersonAddress().get(Location.ADDITIONAL_INFORMATION),
				joins.getPersonAddress().get(Location.POSTAL_CODE),
				phone.get(PersonContactDetail.CONTACT_INFORMATION),
				joins.getReportingUser().get(User.UUID),
				joins.getReportingUser().get(User.FIRST_NAME),
				joins.getReportingUser().get(User.LAST_NAME),
				joins.getSymptoms().get(Symptoms.ONSET_DATE),
				joins.getResponsibleRegion().get(Region.NAME),
				joins.getResponsibleCommunity().get(Community.NAME)));

		return selections;
	}

	private List<Expression<?>> getIndexDetailOrders(SortProperty sortProperty, Root<Case> caze, CaseJoins joins, CriteriaBuilder cb) {

		switch (sortProperty.propertyName) {
		case CaseIndexDetailedDto.HOUSE_NUMBER:
			// Normally not reached: buildIndexCriteria sorts house numbers with CriteriaBuilderHelper.naturalSortOrders.
			// Kept as a fallback, so a call that bypasses it still sorts by the text instead of throwing.
		case CaseIndexDetailedDto.CITY:
		case CaseIndexDetailedDto.STREET:
		case CaseIndexDetailedDto.ADDITIONAL_INFORMATION:
		case CaseIndexDetailedDto.POSTAL_CODE:
			// '' is treated like NULL, so empty values sort last (in both directions, see buildIndexCriteria)
			return Collections.singletonList(CriteriaBuilderHelper.lowerAndEmptyToNull(cb, joins.getPersonAddress().get(sortProperty.propertyName)));
		case CaseIndexDetailedDto.PHONE:
			return Collections
				.singletonList(CriteriaBuilderHelper.lowerAndEmptyToNull(cb, getPrimaryPhoneJoin(joins, cb).get(PersonContactDetail.CONTACT_INFORMATION)));
		case CaseIndexDetailedDto.REPORTING_USER:
			return Arrays.asList(cb.lower(joins.getReportingUser().get(User.FIRST_NAME)), cb.lower(joins.getReportingUser().get(User.LAST_NAME)));
		case CaseIndexDetailedDto.SYMPTOM_ONSET_DATE:
			return Collections.singletonList(joins.getSymptoms().get(Symptoms.ONSET_DATE));
		case CaseIndexDetailedDto.RESPONSIBLE_REGION:
			return Collections.singletonList(cb.lower(joins.getResponsibleRegion().get(Region.NAME)));
		case CaseIndexDetailedDto.RESPONSIBLE_COMMUNITY:
			return Collections.singletonList(cb.lower(joins.getResponsibleCommunity().get(Community.NAME)));
		default:
			return getIndexOrders(sortProperty, caze, joins, cb);
		}
	}

	/**
	 * Returns the person's contact detail join, restricted to the primary phone number. Must be used by every query that reads or sorts by
	 * the phone; without the restriction the join matches all contact details of the person (e.g. e-mail addresses, secondary numbers), so a
	 * case is matched once per contact detail and the sort uses whichever value comes first.
	 * Setting the same ON condition again (the order and the selection both call this for the same query) replaces it and has no further
	 * effect.
	 */
	private Join<Person, PersonContactDetail> getPrimaryPhoneJoin(CaseJoins joins, CriteriaBuilder cb) {

		Join<Person, PersonContactDetail> phone = joins.getPersonJoins().getPhone();
		phone.on(
			cb.and(
				cb.isTrue(phone.get(PersonContactDetail.PRIMARY_CONTACT)),
				cb.equal(phone.get(PersonContactDetail.PERSON_CONTACT_DETAIL_TYPE), PersonContactDetailType.PHONE)));
		return phone;
	}

	private interface OrderExpressionProvider {

		List<Expression<?>> forProperty(SortProperty sortProperty, Root<Case> caze, CaseJoins joins, CriteriaBuilder cb);
	}
}
