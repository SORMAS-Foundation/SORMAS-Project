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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.Query;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.apache.commons.lang3.time.DateUtils;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import de.symeda.sormas.api.CaseMeasure;
import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.Language;
import de.symeda.sormas.api.VisitOrigin;
import de.symeda.sormas.api.activityascase.ActivityAsCaseDto;
import de.symeda.sormas.api.activityascase.ActivityAsCaseType;
import de.symeda.sormas.api.caze.CaseBulkEditData;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseCriteria;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseExportDto;
import de.symeda.sormas.api.caze.CaseExportType;
import de.symeda.sormas.api.caze.CaseIndexDetailedDto;
import de.symeda.sormas.api.caze.CaseIndexDto;
import de.symeda.sormas.api.caze.CaseLogic;
import de.symeda.sormas.api.caze.CaseMergeIndexDto;
import de.symeda.sormas.api.caze.CaseOrigin;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.CasePersonDto;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.caze.CaseSelectionDto;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.caze.MapCaseDto;
import de.symeda.sormas.api.caze.PreviousCaseDto;
import de.symeda.sormas.api.caze.VaccinationInfoSource;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.caze.VaccineManufacturer;
import de.symeda.sormas.api.caze.surveillancereport.ReportingType;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.clinicalcourse.ClinicalVisitDto;
import de.symeda.sormas.api.clinicalcourse.HealthConditionsDto;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.common.progress.ProcessedEntity;
import de.symeda.sormas.api.common.progress.ProcessedEntityStatus;
import de.symeda.sormas.api.contact.ContactCriteria;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.contact.ContactReferenceDto;
import de.symeda.sormas.api.contact.FollowUpStatus;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.document.DocumentDto;
import de.symeda.sormas.api.document.DocumentRelatedEntityType;
import de.symeda.sormas.api.epidata.EpiDataDto;
import de.symeda.sormas.api.event.EventCriteria;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.event.EventInvestigationStatus;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.event.EventReferenceDto;
import de.symeda.sormas.api.event.EventStatus;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.exposure.ExposureType;
import de.symeda.sormas.api.externalsurveillancetool.ExternalSurveillanceToolRuntimeException;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.immunization.ImmunizationDto;
import de.symeda.sormas.api.immunization.ImmunizationManagementStatus;
import de.symeda.sormas.api.immunization.ImmunizationStatus;
import de.symeda.sormas.api.immunization.MeansOfImmunization;
import de.symeda.sormas.api.importexport.ExportConfigurationDto;
import de.symeda.sormas.api.importexport.ExportPropertyMetaInfo;
import de.symeda.sormas.api.importexport.ImportExportUtils;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.infrastructure.facility.FacilityTypeGroup;
import de.symeda.sormas.api.infrastructure.pointofentry.PointOfEntryDto;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.messaging.MessageType;
import de.symeda.sormas.api.person.ApproximateAgeType;
import de.symeda.sormas.api.person.CauseOfDeath;
import de.symeda.sormas.api.person.PersonContactDetailDto;
import de.symeda.sormas.api.person.PersonContactDetailType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PersonReferenceDto;
import de.symeda.sormas.api.person.PhoneNumberType;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.sample.AdditionalTestDto;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleCriteria;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.share.ExternalShareStatus;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.task.TaskContext;
import de.symeda.sormas.api.task.TaskCriteria;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.task.TaskStatus;
import de.symeda.sormas.api.task.TaskType;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TherapyDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.travelentry.TravelEntryDto;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.JurisdictionLevel;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.AccessDeniedException;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.OutdatedEntityException;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.api.utils.UtilDate;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.criteria.ExternalShareDateType;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.api.visit.VisitCriteria;
import de.symeda.sormas.api.visit.VisitDto;
import de.symeda.sormas.api.visit.VisitIndexDto;
import de.symeda.sormas.api.visit.VisitStatus;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.MockProducer;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.backend.TestDataCreator.RDCF;
import de.symeda.sormas.backend.common.ConfigFacadeEjb;
import de.symeda.sormas.backend.customizableenum.CustomizableEnumValue;
import de.symeda.sormas.backend.infrastructure.district.District;
import de.symeda.sormas.backend.infrastructure.region.Region;
import de.symeda.sormas.backend.share.ExternalShareInfo;
import de.symeda.sormas.backend.util.DtoHelper;

public class CaseFacadeEjbTest extends AbstractBeanTest {

	private RDCF rdcf;
	private RDCF rdcf1;
	private UserDto nationalUser;
	private UserDto surveillanceSupervisor;
	private UserDto surveillanceOfficer;
	private UserDto surveillanceOfficerWithRestrictedAccessToAssignedEntities;

	@Override
	public void init() {
		super.init();

		rdcf = creator.createRDCF("Region", "District", "Community", "Facility");
		rdcf1 = creator.createRDCF("Region1", "District1", "Community1", "Facility1");
		surveillanceSupervisor = creator.createSurveillanceSupervisor(rdcf);
		surveillanceOfficer = creator.createSurveillanceOfficer(rdcf);
		surveillanceOfficerWithRestrictedAccessToAssignedEntities = creator.createSurveillanceOfficerWithRestrictedAccessToAssignedEntities(rdcf);
		nationalUser = creator.createNationalUser();
	}

	@Test
	public void testValidateWithNullReportingUser() {

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		assertThrows(
			ValidationRuntimeException.class,
			() -> creator
				.createCase(null, cazePerson.toReference(), Disease.EVD, CaseClassification.PROBABLE, InvestigationStatus.PENDING, new Date(), rdcf));
	}

	@Test
	public void testFilterByResponsibleRegionAndDistrictOfCase() {

		RDCF rdcf2 = creator.createRDCF("Region2", "District2", "Community2", "Facility2");

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		SampleDto caseSample = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);

		ContactDto contact = creator.createContact(
			surveillanceSupervisor.toReference(),
			null,
			creator.createPerson("John", "Smith").toReference(),
			caze,
			new Date(),
			new Date(),
			Disease.CORONAVIRUS,
			null);
		SampleDto contactSample = creator
			.createSample(contact.toReference(), new Date(), new Date(), surveillanceSupervisor.toReference(), SampleMaterial.BLOOD, rdcf.facility);

		ContactDto otherContact =
			creator.createContact(surveillanceSupervisor.toReference(), creator.createPerson("John", "Doe").toReference(), new Date());
		SampleDto otherContactSample = creator.createSample(
			otherContact.toReference(),
			new Date(),
			new Date(),
			surveillanceSupervisor.toReference(),
			SampleMaterial.BLOOD,
			rdcf.facility);
		otherContact.setResultingCase(caze.toReference());
		getContactFacade().save(otherContact);

		caze.setRegion(new RegionReferenceDto(rdcf2.region.getUuid(), null, null));
		caze.setDistrict(new DistrictReferenceDto(rdcf2.district.getUuid(), null, null));
		caze.setCommunity(new CommunityReferenceDto(rdcf2.community.getUuid(), null, null));
		caze.setHealthFacility(new FacilityReferenceDto(rdcf2.facility.getUuid(), null, null));

		getCaseFacade().save(caze);

		final CaseCriteria caseCriteria = new CaseCriteria().region(new RegionReferenceDto(rdcf.region.getUuid(), null, null))
			.district(new DistrictReferenceDto(rdcf.district.getUuid(), null, null));
		assertEquals(1, getCaseFacade().getIndexList(caseCriteria, 0, 100, null).size());

		assertEquals(3, getSampleFacade().getIndexList(new SampleCriteria(), 0, 100, null).size());

		final SampleCriteria sampleCriteria = new SampleCriteria().region(new RegionReferenceDto(rdcf.region.getUuid(), null, null))
			.district(new DistrictReferenceDto(rdcf.district.getUuid(), null, null));
		assertEquals(2, getSampleFacade().getIndexList(sampleCriteria, 0, 100, null).size());

		assertEquals(1, getTaskFacade().getIndexList(new TaskCriteria(), 0, 100, null).size());

		final TaskCriteria taskCriteria = new TaskCriteria().region(new RegionReferenceDto(rdcf.region.getUuid(), null, null))
			.district(new DistrictReferenceDto(rdcf.district.getUuid(), null, null));
		assertEquals(1, getTaskFacade().getIndexList(taskCriteria, 0, 100, null).size());

		assertEquals(2, getContactFacade().getIndexList(new ContactCriteria(), 0, 100, null).size());

		final ContactCriteria contactCriteriaRdcf2 = new ContactCriteria().region(new RegionReferenceDto(rdcf2.region.getUuid(), null, null))
			.district(new DistrictReferenceDto(rdcf2.district.getUuid(), null, null))
			.community(new CommunityReferenceDto(rdcf2.community.getUuid(), null, null));
		assertEquals(1, getContactFacade().getIndexList(contactCriteriaRdcf2, 0, 100, null).size());

		final ContactCriteria contactCriteriaRdcf1 = new ContactCriteria().region(new RegionReferenceDto(rdcf.region.getUuid(), null, null))
			.district(new DistrictReferenceDto(rdcf.district.getUuid(), null, null));
		assertEquals(1, getContactFacade().getIndexList(contactCriteriaRdcf1, 0, 100, null).size());
	}

	@Test
	public void testGetCasesForDuplicateMerging() {

		final Date today = new Date();
		final Date threeDaysAgo = DateUtils.addDays(today, -3);

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			today,
			rdcf);

		executeInTransaction(em -> {
			Query query = em.createQuery("select c from cases c where c.uuid=:uuid");
			query.setParameter("uuid", caze.getUuid());
			Case singleResult = (Case) query.getSingleResult();

			singleResult.setCreationDate(new Timestamp(threeDaysAgo.getTime()));
			singleResult.setReportDate(threeDaysAgo);
			em.persist(singleResult);
		});

		PersonDto cazePerson2 = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		CaseDataDto case2 = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateUtils.addDays(today, -1),
			rdcf);

		executeInTransaction(em -> {
			Query query = em.createQuery("select c from cases c where c.uuid=:uuid");
			query.setParameter("uuid", case2.getUuid());
			Case singleResult = (Case) query.getSingleResult();

			singleResult.setCreationDate(new Timestamp(DateUtils.addDays(today, -1).getTime()));
			em.persist(singleResult);
		});

		final List<CaseMergeIndexDto[]> casesForDuplicateMergingToday =
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(today).creationDateTo(new Date()), 100, true);
		final List<CaseMergeIndexDto[]> casesForDuplicateMergingThreeDaysAgo =
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(threeDaysAgo).creationDateTo(threeDaysAgo), 100, true);
		final List<CaseMergeIndexDto[]> casesForDuplicateMergingThreeDaysInterval =
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(threeDaysAgo).creationDateTo(new Date()), 100, true);

		assertEquals(0, casesForDuplicateMergingToday.size());
		assertEquals(0, casesForDuplicateMergingThreeDaysAgo.size());
		assertEquals(1, casesForDuplicateMergingThreeDaysInterval.size());
	}

	@Test
	public void testGetDuplicateCasesOfSameSexAndDifferentBirthDateIsEmpty() {

		final Date today = new Date();

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			today,
			rdcf);

		PersonDto cazePerson2 = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 2);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateUtils.addMinutes(today, -3),
			rdcf);

		assertEquals(
			0,
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(today).creationDateTo(today), 100, true).size());
	}

	@Test
	public void testGetDuplicateCasesOfDifferentSexAndSameBirthDateIsEmpty() {

		final Date today = new Date();

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			today,
			rdcf);

		PersonDto cazePerson2 = creator.createPerson("Case", "Person", Sex.FEMALE, 1980, 1, 1);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateUtils.addMinutes(today, -3),
			rdcf);

		assertEquals(
			0,
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(today).creationDateTo(today), 100, true).size());
	}

	@Test
	public void testGetDuplicateCasesOfSexUnknownAndSameBirthDateMatches() {

		final Date today = new Date();

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			today,
			rdcf);

		PersonDto cazePerson2 = creator.createPerson("Case", "Person", Sex.UNKNOWN, 1980, 1, 1);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateUtils.addMinutes(today, -3),
			rdcf);

		assertEquals(
			1,
			getCaseFacade().getCasesForDuplicateMerging(new CaseCriteria().creationDateFrom(today).creationDateTo(new Date()), 100, true).size());
	}

	@Test
	public void testGetCasesForDuplicateMergingWithPseudonymization() {

		RDCF rdcf = creator.createRDCF();
		//User without SEE_PERSONAL_DATA_IN_JURISDICTION right
		UserDto user = creator.createUser(
			null,
			null,
			null,
			"User",
			"User",
			"User",
			JurisdictionLevel.NATION,
			UserRight.CONTACT_VIEW,
			UserRight.CONTACT_EDIT,
			UserRight.CASE_VIEW,
			UserRight.PERSON_VIEW,
			UserRight.PERSON_EDIT,
			UserRight.CONTACT_MERGE);

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze1 = creator.createCase(
			user.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		CaseDataDto caze2 = creator.createCase(
			user.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setIncludeCasesFromOtherJurisdictions(true);

		loginWith(user);

		List<CaseMergeIndexDto[]> cases = getCaseFacade().getCasesForDuplicateMerging(caseCriteria, 100, false);
		CaseMergeIndexDto[] casePair = cases.get(0);

		assertNotNull(cases);
		assertEquals(I18nProperties.getCaption(Captions.inaccessibleValue), casePair[0].getPersonFirstName());
		assertEquals(I18nProperties.getCaption(Captions.inaccessibleValue), casePair[0].getPersonLastName());
		assertEquals(I18nProperties.getCaption(Captions.inaccessibleValue), casePair[1].getPersonFirstName());
		assertEquals(I18nProperties.getCaption(Captions.inaccessibleValue), casePair[1].getPersonLastName());
	}

	@Test
	public void testDiseaseChangeUpdatesContacts() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		PersonDto contactPerson = creator.createPerson("Contact", "Person");
		ContactDto contact = creator.createContact(
			surveillanceSupervisor.toReference(),
			surveillanceSupervisor.toReference(),
			contactPerson.toReference(),
			caze,
			new Date(),
			new Date(),
			null);

		// Follow-up status and duration should be set to the requirements for EVD
		assertEquals(FollowUpStatus.FOLLOW_UP, contact.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21), UtilDate.toLocalDate(contact.getFollowUpUntil()));

		caze.setDisease(Disease.MEASLES);
		getCaseFacade().save(caze);

		// Follow-up status and duration should be set to no follow-up and null
		// respectively because
		// Measles does not require a follow-up
		// As per latest commit 199db4db282aee51ffed6571fdab208df0569626 Measles required followup
		contact = getContactFacade().getContactByUuid(contact.getUuid());
		assertEquals(FollowUpStatus.FOLLOW_UP, contact.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21), UtilDate.toLocalDate(contact.getFollowUpUntil()));

		caze.setDisease(Disease.DENGUE);
		getCaseFacade().save(caze);

		// Dengue does not require a follow-up
		contact = getContactFacade().getContactByUuid(contact.getUuid());
		assertEquals(FollowUpStatus.NO_FOLLOW_UP, contact.getFollowUpStatus());
		assertNull(contact.getFollowUpUntil());

		// IPI does not require a follow-up
		caze.setDisease(Disease.INVASIVE_PNEUMOCOCCAL_INFECTION);
		getCaseFacade().save(caze);
		contact = getContactFacade().getContactByUuid(contact.getUuid());
		assertEquals(FollowUpStatus.NO_FOLLOW_UP, contact.getFollowUpStatus());
		assertNull(contact.getFollowUpUntil());

		// IMI required the follow-up
		caze.setDisease(Disease.INVASIVE_MENINGOCOCCAL_INFECTION);
		getCaseFacade().save(caze);
		contact = getContactFacade().getContactByUuid(contact.getUuid());
		assertEquals(FollowUpStatus.FOLLOW_UP, contact.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(7), UtilDate.toLocalDate(contact.getFollowUpUntil()));
	}

	@Test
	public void testCountCasesWithMisingContactInformation() {
		loginWith(surveillanceOfficer);

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		assertEquals(1, getCaseFacade().countCasesWithMissingContactInformation(Arrays.asList(caze.getUuid()), MessageType.SMS));

		cazePerson.setPhone("40742140797");
		getPersonFacade().save(cazePerson);

		assertEquals(0, getCaseFacade().countCasesWithMissingContactInformation(Arrays.asList(caze.getUuid()), MessageType.SMS));
	}

	@Test
	public void testMovingCaseUpdatesTaskAssigneeAndCreatesPreviousHospitalization() {

		RDCF rdcf = creator.createRDCF("Region", "District", "Community", "Facility");
		RDCF newRDCF = creator.createRDCF("New Region", "New District", "New Community", "New Facility");
		UserDto caseOfficer = creator.createUser(newRDCF, creator.getUserRoleReference(DefaultUserRole.CASE_OFFICER));

		loginWith(surveillanceOfficer);

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		TaskDto pendingTask = creator.createTask(
			TaskContext.CASE,
			TaskType.CASE_INVESTIGATION,
			TaskStatus.PENDING,
			caze.toReference(),
			null,
			null,
			null,
			new Date(),
			surveillanceOfficer.toReference());
		TaskDto doneTask = creator.createTask(
			TaskContext.CASE,
			TaskType.CASE_INVESTIGATION,
			TaskStatus.DONE,
			caze.toReference(),
			null,
			null,
			null,
			new Date(),
			surveillanceOfficer.toReference());

		caze.setResponsibleRegion(new RegionReferenceDto(newRDCF.region.getUuid(), null, null));
		caze.setResponsibleDistrict(new DistrictReferenceDto(newRDCF.district.getUuid(), null, null));
		caze.setResponsibleCommunity(new CommunityReferenceDto(newRDCF.community.getUuid(), null, null));

		caze.setRegion(new RegionReferenceDto(newRDCF.region.getUuid(), null, null));
		caze.setDistrict(new DistrictReferenceDto(newRDCF.district.getUuid(), null, null));
		caze.setCommunity(new CommunityReferenceDto(newRDCF.community.getUuid(), null, null));

		caze.setHealthFacility(new FacilityReferenceDto(newRDCF.facility.getUuid(), null, null));
		caze.setSurveillanceOfficer(caseOfficer.toReference());
		CaseDataDto oldCase = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		CaseLogic.handleHospitalization(caze, oldCase, true);
		getCaseFacade().save(caze);

		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		pendingTask = getTaskFacade().getTaskByUuid(pendingTask.getUuid());
		doneTask = getTaskFacade().getTaskByUuid(doneTask.getUuid());

		// Case should have the new region, district, community and facility set
		assertEquals(caze.getRegion().getUuid(), newRDCF.region.getUuid());
		assertEquals(caze.getDistrict().getUuid(), newRDCF.district.getUuid());
		assertEquals(caze.getCommunity().getUuid(), newRDCF.community.getUuid());
		assertEquals(caze.getHealthFacility().getUuid(), newRDCF.facility.getUuid());

		// Pending task is reassigned to the case officer
		// Done task is not reassigned
		assertEquals(pendingTask.getAssigneeUser().getUuid(), caseOfficer.getUuid());
		assertEquals(doneTask.getAssigneeUser().getUuid(), surveillanceOfficer.getUuid());

		// A previous hospitalization with the former facility should have been created
		List<PreviousHospitalizationDto> previousHospitalizations = caze.getHospitalization().getPreviousHospitalizations();
		assertEquals(1, previousHospitalizations.size());
	}

	@Test
	public void testMapCaseListCreation() {

		PersonDto cazePerson = creator.createPerson("Case", "Person", p -> {
			p.getAddress().setLatitude(0.0);
			p.getAddress().setLongitude(0.0);
		});
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		Long count = getCaseFacade().countCasesForMap(
			caze.getRegion(),
			caze.getDistrict(),
			caze.getDisease(),
			DateHelper.subtractDays(new Date(), 1),
			DateHelper.addDays(new Date(), 1),
			null,
			null);

		List<MapCaseDto> mapCaseDtos = getCaseFacade().getCasesForMap(
			caze.getRegion(),
			caze.getDistrict(),
			caze.getDisease(),
			DateHelper.subtractDays(new Date(), 1),
			DateHelper.addDays(new Date(), 1),
			null,
			null);

		// List should have one entry
		assertEquals((long) count, mapCaseDtos.size());
		assertEquals(1, mapCaseDtos.size());
	}

	@Test
	public void testGetIndexList() {

		loginWith(surveillanceOfficer);

		String lastName = "Person";
		PersonDto cazePerson = creator.createPerson("Case", lastName);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> c.setHealthFacilityDetails("abc"));
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> c.setHealthFacilityDetails("xyz"));

		List<CaseIndexDto> results = getCaseFacade().getIndexList(
			null,
			0,
			100,
			Arrays.asList(
				new SortProperty(CaseIndexDto.DISEASE),
				new SortProperty(CaseIndexDto.PERSON_FIRST_NAME),
				new SortProperty(CaseIndexDto.RESPONSIBLE_DISTRICT_NAME),
				new SortProperty(CaseIndexDto.HEALTH_FACILITY_NAME, false),
				new SortProperty(CaseIndexDto.SURVEILLANCE_OFFICER_UUID)));

		// List should have one entry
		assertEquals(3, results.size());

		assertEquals(rdcf.district.getCaption(), results.get(0).getResponsibleDistrictName());
		assertEquals(lastName, results.get(0).getPersonLastName());
		assertEquals("Facility - xyz", results.get(0).getHealthFacilityName());
		assertEquals("Facility - abc", results.get(1).getHealthFacilityName());
		assertEquals("Facility", results.get(2).getHealthFacilityName());
	}

	/**
	 * #14093: sorting the case directory by health facility must follow the facility name (case-insensitive), not the facility's
	 * database id. The facilities are created in an order where id order and name order differ: "Hôpital du Nord" gets the lowest id
	 * and would come first if the sort used the id. The facilities are created before switching to the surveillance officer, who has no
	 * right to create infrastructure data.
	 */
	@Test
	public void testGetIndexListSortedByHealthFacilityName() {

		FacilityReferenceDto hospital = creator.createFacility("Hôpital du Nord", rdcf.region, rdcf.district, rdcf.community).toReference();
		FacilityReferenceDto healthCentre =
			creator.createFacility("centre de santé", rdcf.region, rdcf.district, rdcf.community).toReference();
		FacilityReferenceDto clinic = creator.createFacility("Clinique Sud", rdcf.region, rdcf.district, rdcf.community).toReference();

		loginWith(surveillanceOfficer);

		PersonDto person = creator.createPerson("Case", "Person");
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(hospital));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(healthCentre));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(clinic));

		assertEquals(Arrays.asList("centre de santé", "Clinique Sud", "Hôpital du Nord"), getHealthFacilityNamesSortedBy(true));
		assertEquals(Arrays.asList("Hôpital du Nord", "Clinique Sud", "centre de santé"), getHealthFacilityNamesSortedBy(false));
	}

	/**
	 * #14093: the constant facilities are stored with the names "OTHER_FACILITY" and "NO_FACILITY" but shown with their caption, so
	 * they must sort by that caption in the user's language, not between N and O.
	 * FR: "Autre établissement - Zoo", "Centre Médical", "Clinique Sud", "Maison ou autre lieu", "Polyclinique Est". Sorting by the
	 * stored name would give Centre, Clinique, Maison (no_facility), Autre (other_facility), Polyclinique.
	 * EN: "Centre Médical", "Clinique Sud", "Home or other place", "Other facility - Zoo", "Polyclinique Est".
	 */
	@Test
	public void testGetIndexListSortedByHealthFacilityNameUsesCaptionOfConstantFacilities() {

		getFacilityService().createConstantFacilities();
		FacilityReferenceDto medicalCentre = creator.createFacility("Centre Médical", rdcf.region, rdcf.district, rdcf.community).toReference();
		FacilityReferenceDto clinic = creator.createFacility("Clinique Sud", rdcf.region, rdcf.district, rdcf.community).toReference();
		FacilityReferenceDto polyclinic = creator.createFacility("Polyclinique Est", rdcf.region, rdcf.district, rdcf.community).toReference();
		FacilityReferenceDto otherFacility = getFacilityFacade().getReferenceByUuid(FacilityDto.OTHER_FACILITY_UUID);
		FacilityReferenceDto noFacility = getFacilityFacade().getReferenceByUuid(FacilityDto.NONE_FACILITY_UUID);

		loginWith(surveillanceOfficer);

		PersonDto person = creator.createPerson("Case", "Person");
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(polyclinic));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> {
			c.setFacilityType(null);
			c.setHealthFacility(noFacility);
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> {
			c.setHealthFacility(otherFacility);
			c.setHealthFacilityDetails("Zoo");
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(clinic));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setHealthFacility(medicalCentre));

		try {
			I18nProperties.setUserLanguage(Language.FR);
			List<String> frenchAscending = Arrays.asList(
				"Autre établissement - Zoo",
				"Centre Médical",
				"Clinique Sud",
				"Maison ou autre lieu",
				"Polyclinique Est");
			assertEquals(frenchAscending, getHealthFacilityNamesSortedBy(true));
			List<String> frenchDescending = new ArrayList<>(frenchAscending);
			Collections.reverse(frenchDescending);
			assertEquals(frenchDescending, getHealthFacilityNamesSortedBy(false));

			I18nProperties.setUserLanguage(Language.EN);
			assertEquals(
				Arrays.asList("Centre Médical", "Clinique Sud", "Home or other place", "Other facility - Zoo", "Polyclinique Est"),
				getHealthFacilityNamesSortedBy(true));
		} finally {
			I18nProperties.removeUserLanguage();
		}
	}

	private List<String> getHealthFacilityNamesSortedBy(boolean ascending) {

		return getCaseFacade()
			.getIndexList(null, 0, 100, Collections.singletonList(new SortProperty(CaseIndexDto.HEALTH_FACILITY_NAME, ascending)))
			.stream()
			.map(CaseIndexDto::getHealthFacilityName)
			.collect(Collectors.toList());
	}

	/**
	 * #14093: the address columns of the detailed case directory sort by the person's address, case-insensitive. The house number sorts
	 * numerically ("2" before "10"), see {@link #testGetIndexDetailedListSortedByHouseNumber()}. Equal values (P1 and P4 share the city
	 * "Luxembourg") are ordered by case id, i.e. creation order, in both directions, so the order is stable between reloads.
	 */
	@Test
	public void testGetIndexDetailedListSortedByAddressFields() {

		loginWith(surveillanceOfficer);

		createCaseWithAddress("P1", "Luxembourg", "rue des patients-2", "10", "12345", "b");
		createCaseWithAddress("P2", "esch-sur-alzette", "Avenue de la Gare", "2", "1234", "A");
		createCaseWithAddress("P3", "Differdange", "rue des patients", "1", "4512", "c");
		createCaseWithAddress("P4", "Luxembourg", "Rue Principale", "3", "9999", "d");

		assertEquals(Arrays.asList("P3", "P2", "P1", "P4"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.CITY, true));
		assertEquals(Arrays.asList("P1", "P4", "P2", "P3"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.CITY, false));

		assertEquals(Arrays.asList("P2", "P3", "P1", "P4"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.STREET, true));
		assertEquals(Arrays.asList("P4", "P1", "P3", "P2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.STREET, false));

		assertEquals(Arrays.asList("P3", "P2", "P4", "P1"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.HOUSE_NUMBER, true));
		assertEquals(Arrays.asList("P1", "P4", "P2", "P3"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.HOUSE_NUMBER, false));

		assertEquals(Arrays.asList("P2", "P1", "P3", "P4"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.POSTAL_CODE, true));
		assertEquals(Arrays.asList("P4", "P3", "P1", "P2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.POSTAL_CODE, false));

		assertEquals(Arrays.asList("P2", "P1", "P3", "P4"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.ADDITIONAL_INFORMATION, true));
		assertEquals(Arrays.asList("P4", "P3", "P1", "P2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.ADDITIONAL_INFORMATION, false));
	}

	/**
	 * #14093: house numbers sort by their leading number, then by the full text (case-insensitive). The values come from the QA screenshot
	 * ("60", "6", "57", "5", "47", "456" were in text order) plus real-world variants. Expected ascending order:
	 * <ol>
	 * <li>numbers: "5" (H6), "6" (H2), "12a" (H5) before "12b" (H4) - same number, text decides, "60" (H1), "456" (H3)</li>
	 * <li>no leading number, by text: "Lot B" (H7)</li>
	 * <li>no value, by case id: "" (H8), not set (H9)</li>
	 * </ol>
	 * Descending reverses the numbers and the "12a"/"12b" text, but values without a number stay last in the same order: empty values
	 * are last in both directions, and H8/H9 keep creation order (the id tie-breaker is always ascending).
	 */
	@Test
	public void testGetIndexDetailedListSortedByHouseNumber() {

		loginWith(surveillanceOfficer);

		createCaseWithHouseNumber("H1", "60");
		createCaseWithHouseNumber("H2", "6");
		createCaseWithHouseNumber("H3", "456");
		createCaseWithHouseNumber("H4", "12b");
		createCaseWithHouseNumber("H5", "12a");
		createCaseWithHouseNumber("H6", "5");
		createCaseWithHouseNumber("H7", "Lot B");
		createCaseWithHouseNumber("H8", "");
		createCaseWithHouseNumber("H9", null);

		assertEquals(
			Arrays.asList("H6", "H2", "H5", "H4", "H1", "H3", "H7", "H8", "H9"),
			getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.HOUSE_NUMBER, true));
		assertEquals(
			Arrays.asList("H3", "H1", "H4", "H5", "H2", "H6", "H7", "H8", "H9"),
			getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.HOUSE_NUMBER, false));
	}

	private void createCaseWithHouseNumber(String firstName, String houseNumber) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> p.getAddress().setHouseNumber(houseNumber));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	private void createCaseWithAddress(String firstName, String city, String street, String houseNumber, String postalCode, String additionalInformation) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> {
			p.getAddress().setCity(city);
			p.getAddress().setStreet(street);
			p.getAddress().setHouseNumber(houseNumber);
			p.getAddress().setPostalCode(postalCode);
			p.getAddress().setAdditionalInformation(additionalInformation);
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	private List<String> getDetailedFirstNamesSortedBy(String propertyName, boolean ascending) {
		return getDetailedFirstNamesSortedBy(propertyName, ascending, 100);
	}

	private List<String> getDetailedFirstNamesSortedBy(String propertyName, boolean ascending, int max) {

		return getCaseFacade().getIndexDetailedList(null, 0, max, Collections.singletonList(new SortProperty(propertyName, ascending)))
			.stream()
			.map(CaseIndexDto::getPersonFirstName)
			.collect(Collectors.toList());
	}

	/**
	 * #14093: empty text ("") is treated like a missing value, and empty values are last in both sort directions. E1 has "" and E2 has no
	 * value; between those two the case id decides, in both directions. The case column is the external ID, which is saved as given; the
	 * EPID number (same sort code) cannot be used here, because saving a case replaces an empty or incomplete EPID number with a generated
	 * one.
	 */
	@Test
	public void testGetIndexDetailedListSortsEmptyValuesLikeMissingValues() {

		loginWith(surveillanceOfficer);

		createCaseWithCityAndExternalId("E1", "", "");
		createCaseWithCityAndExternalId("E2", null, null);
		createCaseWithCityAndExternalId("E3", "Luxembourg", "LUX-002");
		createCaseWithCityAndExternalId("E4", "Differdange", "LUX-001");

		assertEquals(Arrays.asList("E4", "E3", "E1", "E2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.CITY, true));
		assertEquals(Arrays.asList("E3", "E4", "E1", "E2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.CITY, false));

		assertEquals(Arrays.asList("E4", "E3", "E1", "E2"), getDetailedFirstNamesSortedBy(CaseIndexDto.EXTERNAL_ID, true));
		assertEquals(Arrays.asList("E3", "E4", "E1", "E2"), getDetailedFirstNamesSortedBy(CaseIndexDto.EXTERNAL_ID, false));
	}

	private void createCaseWithCityAndExternalId(String firstName, String city, String externalId) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> p.getAddress().setCity(city));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setExternalID(externalId));
	}

	/**
	 * #14093: the disease variant column sorts by the stored variant value, not by its caption. The captions of customizable enum values
	 * (the stored caption, its translations, or the caption from the properties files for default values) are not used by the list query.
	 * The values and captions are in opposite order: V1 "ZZZ" (caption "Alpha"), V2 "AAA" ("Zeta"), V3 "MMM" ("Mu"). Sorted by caption the
	 * order would be V1, V3, V2; sorted by value it is V2, V3, V1. V4 has no variant and is last in both directions.
	 */
	@Test
	public void testGetIndexListSortedByDiseaseVariantUsesStoredValue() {

		createDiseaseVariantValue("ZZZ", "Alpha");
		createDiseaseVariantValue("AAA", "Zeta");
		createDiseaseVariantValue("MMM", "Mu");

		loginWith(surveillanceOfficer);

		createCaseWithDiseaseVariantValue("V1", "ZZZ");
		createCaseWithDiseaseVariantValue("V2", "AAA");
		createCaseWithDiseaseVariantValue("V3", "MMM");
		createCaseWithDiseaseVariantValue("V4", null);

		assertEquals(Arrays.asList("V2", "V3", "V1", "V4"), getFirstNamesSortedBy(CaseIndexDto.DISEASE_VARIANT, true));
		assertEquals(Arrays.asList("V1", "V3", "V2", "V4"), getFirstNamesSortedBy(CaseIndexDto.DISEASE_VARIANT, false));
	}

	private void createDiseaseVariantValue(String value, String caption) {

		CustomizableEnumValue diseaseVariant = new CustomizableEnumValue();
		diseaseVariant.setDataType(CustomizableEnumType.DISEASE_VARIANT);
		diseaseVariant.setValue(value);
		diseaseVariant.setCaption(caption);
		diseaseVariant.setDiseases(new HashSet<>(Collections.singletonList(Disease.CORONAVIRUS)));
		diseaseVariant.setActive(true);
		getCustomizableEnumValueService().ensurePersisted(diseaseVariant);
	}

	/**
	 * Creates a COVID-19 case and stores the variant value directly on the entity, so the test does not depend on the mocked customizable
	 * enum facade that converts between a variant and its value.
	 */
	private void createCaseWithDiseaseVariantValue(String firstName, String diseaseVariantValue) {

		PersonDto person = creator.createPerson(firstName, "Person");
		CaseDataDto caze =
			creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf, c -> c.setDisease(Disease.CORONAVIRUS));
		executeInTransaction(em -> {
			Query query = em.createQuery("select c from cases c where c.uuid=:uuid");
			query.setParameter("uuid", caze.getUuid());
			Case singleResult = (Case) query.getSingleResult();
			singleResult.setDiseaseVariantValue(diseaseVariantValue);
			em.persist(singleResult);
		});
	}

	private List<String> getFirstNamesSortedBy(String propertyName, boolean ascending) {

		return getCaseFacade().getIndexList(null, 0, 100, Collections.singletonList(new SortProperty(propertyName, ascending)))
			.stream()
			.map(CaseIndexDto::getPersonFirstName)
			.collect(Collectors.toList());
	}

	/**
	 * #14093: the phone column sorts by the primary phone number only. Every person also has an e-mail address, and T3's e-mail
	 * ("000@example.lu") sorts before all phone numbers: if the query that selects the page used all contact details, T3 would be on the
	 * first page of size 1 instead of T2.
	 */
	@Test
	public void testGetIndexDetailedListSortedByPhoneUsesPrimaryPhoneOnly() {

		loginWith(surveillanceOfficer);

		createCaseWithPhoneAndEmail("T1", "00352 691 000 222", "t1@example.lu");
		createCaseWithPhoneAndEmail("T2", "00352 621 000 111", "t2@example.lu");
		createCaseWithPhoneAndEmail("T3", null, "000@example.lu");

		assertEquals(Collections.singletonList("T2"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.PHONE, true, 1));
		assertEquals(Arrays.asList("T2", "T1", "T3"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.PHONE, true));
		assertEquals(Arrays.asList("T1", "T2", "T3"), getDetailedFirstNamesSortedBy(CaseIndexDetailedDto.PHONE, false));
	}

	private void createCaseWithPhoneAndEmail(String firstName, String phone, String email) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> {
			if (phone != null) {
				p.setPhone(phone);
			}
			p.setEmailAddress(email);
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	/**
	 * #14093: the age column sorts by the real age, not by the age number alone. Birth years are relative to today so the test does not
	 * age. Expected ascending order (youngest first):
	 * <ol>
	 * <li>A6: approximately 3 days (no birth date)</li>
	 * <li>A4: approximately 8 months (no birth date) - before the fix, 8 sorted between 7 and 30 years</li>
	 * <li>A8: born 1 January, 5 years ago</li>
	 * <li>A5: approximately 7 years (no birth date)</li>
	 * <li>A3: born 31 December, 30 years ago</li>
	 * <li>A2: born December, no day, 30 years ago - counts as 1 December, so older than A3</li>
	 * <li>A1: born 30 years ago, no month and no day - counts as 1 January, so older than A2</li>
	 * <li>A7: no birth date and no approximate age - last in both directions</li>
	 * </ol>
	 */
	@Test
	public void testGetIndexDetailedListSortedByAge() {

		loginWith(surveillanceOfficer);

		int thirtyYearsAgo = LocalDate.now().getYear() - 30;
		int fiveYearsAgo = LocalDate.now().getYear() - 5;

		createCaseWithBirthdate("A1", thirtyYearsAgo, null, null);
		createCaseWithBirthdate("A2", thirtyYearsAgo, 12, null);
		createCaseWithBirthdate("A3", thirtyYearsAgo, 12, 31);
		createCaseWithApproximateAge("A4", 8, ApproximateAgeType.MONTHS);
		createCaseWithApproximateAge("A5", 7, ApproximateAgeType.YEARS);
		createCaseWithApproximateAge("A6", 3, ApproximateAgeType.DAYS);
		createCaseWithBirthdate("A7", null, null, null);
		createCaseWithBirthdate("A8", fiveYearsAgo, 1, 1);

		assertEquals(
			Arrays.asList("A6", "A4", "A8", "A5", "A3", "A2", "A1", "A7"),
			getDetailedFirstNamesSortedBy(CaseIndexDto.AGE_AND_BIRTH_DATE, true));
		assertEquals(
			Arrays.asList("A1", "A2", "A3", "A5", "A8", "A4", "A6", "A7"),
			getDetailedFirstNamesSortedBy(CaseIndexDto.AGE_AND_BIRTH_DATE, false));
	}

	private void createCaseWithBirthdate(String firstName, Integer year, Integer month, Integer day) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> {
			p.setBirthdateYYYY(year);
			p.setBirthdateMM(month);
			p.setBirthdateDD(day);
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	private void createCaseWithApproximateAge(String firstName, Integer approximateAge, ApproximateAgeType approximateAgeType) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> {
			p.setBirthdateYYYY(null);
			p.setBirthdateMM(null);
			p.setBirthdateDD(null);
			p.setApproximateAge(approximateAge);
			p.setApproximateAgeType(approximateAgeType);
		});
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	/**
	 * #14093: case classification sorts by the caption shown in the list (English), not by the stored value. Stored order would be
	 * CONFIRMED, NOT_CLASSIFIED, NO_CASE, PROBABLE, SUSPECT (C1, C2, C3, C4, C5); caption order is "Confirmed case", "Not a case",
	 * "Not yet classified", "Possible case" (SUSPECT), "Probable case".
	 */
	@Test
	public void testGetIndexDetailedListSortedByCaseClassificationCaption() {

		loginWith(surveillanceOfficer);
		I18nProperties.setUserLanguage(Language.EN);
		try {
			createCaseWithDiseaseAndClassification("C1", Disease.EVD, null, CaseClassification.CONFIRMED);
			createCaseWithDiseaseAndClassification("C2", Disease.EVD, null, CaseClassification.NOT_CLASSIFIED);
			createCaseWithDiseaseAndClassification("C3", Disease.EVD, null, CaseClassification.NO_CASE);
			createCaseWithDiseaseAndClassification("C4", Disease.EVD, null, CaseClassification.PROBABLE);
			createCaseWithDiseaseAndClassification("C5", Disease.EVD, null, CaseClassification.SUSPECT);

			assertEquals(Arrays.asList("C1", "C3", "C2", "C5", "C4"), getDetailedFirstNamesSortedBy(CaseIndexDto.CASE_CLASSIFICATION, true));
			assertEquals(Arrays.asList("C4", "C5", "C2", "C3", "C1"), getDetailedFirstNamesSortedBy(CaseIndexDto.CASE_CLASSIFICATION, false));
		} finally {
			I18nProperties.removeUserLanguage();
		}
	}

	/**
	 * #14093: disease sorts by the text shown in the list: the short caption, and the details for OTHER. Stored order would be
	 * CORONAVIRUS, CSM, MEASLES, MONKEYPOX, OTHER; shown order is "COVID-19" (D2), "Leptospirosis-like fever" (D5, OTHER with details),
	 * "Measles" (D3), "Meningitis" (D1, CSM), "Mpox" (D4). D6 is OTHER without details, shows no text and is last in both directions.
	 */
	@Test
	public void testGetIndexDetailedListSortedByDiseaseCaption() {

		loginWith(surveillanceOfficer);
		I18nProperties.setUserLanguage(Language.EN);
		try {
			createCaseWithDiseaseAndClassification("D1", Disease.CSM, null, CaseClassification.SUSPECT);
			createCaseWithDiseaseAndClassification("D2", Disease.CORONAVIRUS, null, CaseClassification.SUSPECT);
			createCaseWithDiseaseAndClassification("D3", Disease.MEASLES, null, CaseClassification.SUSPECT);
			createCaseWithDiseaseAndClassification("D4", Disease.MONKEYPOX, null, CaseClassification.SUSPECT);
			createCaseWithDiseaseAndClassification("D5", Disease.OTHER, "Leptospirosis-like fever", CaseClassification.SUSPECT);
			createCaseWithDiseaseAndClassification("D6", Disease.OTHER, null, CaseClassification.SUSPECT);

			assertEquals(Arrays.asList("D2", "D5", "D3", "D1", "D4", "D6"), getDetailedFirstNamesSortedBy(CaseIndexDto.DISEASE, true));
			assertEquals(Arrays.asList("D4", "D1", "D3", "D5", "D2", "D6"), getDetailedFirstNamesSortedBy(CaseIndexDto.DISEASE, false));
		} finally {
			I18nProperties.removeUserLanguage();
		}
	}

	private void createCaseWithDiseaseAndClassification(String firstName, Disease disease, String diseaseDetails, CaseClassification classification) {

		PersonDto person = creator.createPerson(firstName, "Person");
		creator.createCase(
			surveillanceSupervisor.toReference(),
			person.toReference(),
			disease,
			classification,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> c.setDiseaseDetails(diseaseDetails));
	}

	/**
	 * #14093: present condition is stored as a number (ALIVE = 0, DEAD = 1, BURIED = 2, UNKNOWN = 3) and sorts by its caption: "Alive",
	 * "Buried", "Dead", "Unknown". P5 has no present condition and is last in both directions.
	 */
	@Test
	public void testGetIndexDetailedListSortedByPresentConditionCaption() {

		loginWith(surveillanceOfficer);
		I18nProperties.setUserLanguage(Language.EN);
		try {
			createCaseWithPresentCondition("P1", PresentCondition.ALIVE);
			createCaseWithPresentCondition("P2", PresentCondition.DEAD);
			createCaseWithPresentCondition("P3", PresentCondition.BURIED);
			createCaseWithPresentCondition("P4", PresentCondition.UNKNOWN);
			createCaseWithPresentCondition("P5", null);

			assertEquals(Arrays.asList("P1", "P3", "P2", "P4", "P5"), getDetailedFirstNamesSortedBy(CaseIndexDto.PRESENT_CONDITION, true));
			assertEquals(Arrays.asList("P4", "P2", "P3", "P1", "P5"), getDetailedFirstNamesSortedBy(CaseIndexDto.PRESENT_CONDITION, false));
		} finally {
			I18nProperties.removeUserLanguage();
		}
	}

	private void createCaseWithPresentCondition(String firstName, PresentCondition presentCondition) {

		PersonDto person = creator.createPerson(firstName, "Person", p -> p.setPresentCondition(presentCondition));
		creator.createCase(surveillanceSupervisor.toReference(), person.toReference(), rdcf);
	}

	@Test
	public void testGetIndexListByFreeText() {

		loginWith(surveillanceOfficer);

		PersonDto person1 = creator.createPerson("FirstName1", "LastName1", p -> {
			p.getAddress().setPostalCode("10115");
			p.getAddress().setCity("Berlin");
			p.setPhone("+4930-90-1820");
		});
		creator.createCase(
			surveillanceSupervisor.toReference(),
			person1.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		PersonDto person2 = creator.createPerson("FirstName2", "LastName2", p -> {
			p.getAddress().setPostalCode("20095");
			p.getAddress().setCity("Hamburg");
			p.setPhone("+49-30-901822");
		});
		creator.createCase(
			surveillanceSupervisor.toReference(),
			person2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		PersonDto person3 = creator.createPerson("FirstName3", "Last Name3", p -> {
			p.getAddress().setPostalCode("80331");
			p.getAddress().setCity("Munich");
			p.setPhone("+49 31 9018 20");
		});
		creator.createCase(
			surveillanceSupervisor.toReference(),
			person3.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		assertEquals(3, getCaseFacade().getIndexList(null, 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().personLike("Munich"), 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().personLike("Last Name3"), 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().personLike("20095"), 0, 100, null).size());
		assertEquals(2, getCaseFacade().getIndexList(new CaseCriteria().personLike("+49-31-901-820"), 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().personLike("4930901822"), 0, 100, null).size());
	}

	@Test
	public void testGetIndexListByEventFreeText() {

		loginWith(surveillanceOfficer);

		PersonDto person1 = creator.createPerson();
		PersonDto person2 = creator.createPerson();

		EventDto event1 = creator.createEvent(
			EventStatus.SIGNAL,
			EventInvestigationStatus.PENDING,
			"Signal foo",
			"A long description for this event",
			surveillanceSupervisor.toReference(),
			null,
			null);

		EventParticipantDto event1Participant1 =
			creator.createEventParticipant(event1.toReference(), person1, "Involved", surveillanceSupervisor.toReference(), rdcf);
		EventParticipantDto event1Participant2 = creator.createEventParticipant(event1.toReference(), person2, surveillanceSupervisor.toReference());

		CaseDataDto case1 = creator.createCase(
			surveillanceSupervisor.toReference(),
			person1.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		creator.createCase(
			surveillanceSupervisor.toReference(),
			person2.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		event1Participant1.setResultingCase(case1.toReference());
		getEventParticipantFacade().save(event1Participant1);

		assertEquals(2, getCaseFacade().getIndexList(null, 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().eventLike("signal"), 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().eventLike(event1.getUuid()), 0, 100, null).size());
		assertEquals(1, getCaseFacade().getIndexList(new CaseCriteria().eventLike("signal description"), 0, 100, null).size());
	}

	@Test
	public void testGetIndexListByARestrictedAccessToAssignedEntities() {
		loginWith(surveillanceOfficerWithRestrictedAccessToAssignedEntities);
		assertTrue(getCurrentUserService().isRestrictedToAssignedEntities());

		String lastName = "Person";
		PersonDto cazePerson = creator.createPerson("Case", lastName);
		final CaseDataDto firstCase = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> c.setHealthFacilityDetails("abc"));
		creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			c -> c.setHealthFacilityDetails("xyz"));

		List<CaseIndexDto> results = getCaseFacade().getIndexList(
			null,
			0,
			100,
			Arrays.asList(
				new SortProperty(CaseIndexDto.DISEASE),
				new SortProperty(CaseIndexDto.PERSON_FIRST_NAME),
				new SortProperty(CaseIndexDto.RESPONSIBLE_DISTRICT_NAME),
				new SortProperty(CaseIndexDto.HEALTH_FACILITY_NAME, false),
				new SortProperty(CaseIndexDto.SURVEILLANCE_OFFICER_UUID)));

		assertEquals(0, results.size());

		loginWith(nationalUser);
		firstCase.setSurveillanceOfficer(surveillanceOfficerWithRestrictedAccessToAssignedEntities.toReference());
		CaseDataDto caze = getCaseFacade().save(firstCase);

		loginWith(surveillanceOfficerWithRestrictedAccessToAssignedEntities);
		List<CaseIndexDto> results2 = getCaseFacade().getIndexList(
			null,
			0,
			100,
			Arrays.asList(
				new SortProperty(CaseIndexDto.DISEASE),
				new SortProperty(CaseIndexDto.PERSON_FIRST_NAME),
				new SortProperty(CaseIndexDto.RESPONSIBLE_DISTRICT_NAME),
				new SortProperty(CaseIndexDto.HEALTH_FACILITY_NAME, false),
				new SortProperty(CaseIndexDto.SURVEILLANCE_OFFICER_UUID)));
		assertEquals(1, results2.size());
	}

	@Test
	public void testGetIndexListWithLimitedDisease() {

		String lastName = "Person";
		PersonDto cazePerson1 = creator.createPerson("Case1", lastName);
		final CaseDataDto case1 = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson1.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		PersonDto cazePerson2 = creator.createPerson("Case2", lastName);
		final CaseDataDto case2 = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson2.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		PersonDto cazePerson3 = creator.createPerson("Case3", lastName);
		final CaseDataDto case3 = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson3.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf1);

		PersonDto cazePerson4 = creator.createPerson("Case2", lastName);
		final CaseDataDto case4 = creator.createCase(
			surveillanceOfficer.toReference(),
			cazePerson4.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf1);

		loginWith(nationalAdmin);
		Set<Disease> diseaseList = new HashSet<>();
		diseaseList.add(Disease.CORONAVIRUS);
		surveillanceOfficer.setLimitedDiseases(diseaseList);
		getUserFacade().saveUser(surveillanceOfficer, false);

		loginWith(surveillanceOfficer);
		assertEquals(2, getCaseFacade().getIndexList(null, 0, 100, null).size());

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setIncludeCasesFromOtherJurisdictions(true);
		assertEquals(4, getCaseFacade().getIndexList(caseCriteria, 0, 100, null).size());
	}

	@Test
	public void testCaseExportWithPrescriptionsTreatmentsVisits() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		ExposureDto exposure = ExposureDto.build(ExposureType.TRAVEL);
		exposure.getLocation().setDetails("Ghana");
		exposure.setStartDate(new Date());
		exposure.setEndDate(new Date());
		caze.getEpiData().getExposures().add(exposure);
		caze.getSymptoms().setAbdominalPain(SymptomState.YES);
		caze = getCaseFacade().save(caze);
		creator.createPrescription(caze);
		creator.createTreatment(caze);
		creator.createTreatment(caze);
		creator.createClinicalVisit(caze);

		getPersonFacade().save(cazePerson);

		List<CaseExportDto> results =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_MANAGEMENT, 0, 100, null, Language.EN);
		assertEquals(1, results.size());
		CaseExportDto exportDto = results.get(0);
		assertNotNull(exportDto.getSymptoms());
		assertEquals(1, exportDto.getNumberOfPrescriptions());
		assertEquals(2, exportDto.getNumberOfTreatments());
		assertEquals(1, exportDto.getNumberOfClinicalVisits());
	}

	@Test
	public void testCaseExportWithSamples() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		SampleDto sample = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		SampleDto lastSample = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);

		lastSample.setPathogenTestResult(PathogenTestResultType.NEGATIVE);

		List<CaseExportDto> results =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_SURVEILLANCE, 0, 100, null, Language.EN);
		assertEquals(1, results.size());
		CaseExportDto exportDto = results.get(0);
		assertNotNull(exportDto.getSymptoms());

		assertEquals(lastSample.getUuid(), exportDto.getSample1().getUuid());
		assertEquals("Facility", exportDto.getSample1().getLab());
		assertEquals(lastSample.getPathogenTestResult(), PathogenTestResultType.NEGATIVE);

		assertEquals(sample.getUuid(), exportDto.getSample2().getUuid());
		assertEquals("Facility", exportDto.getSample2().getLab());
		assertEquals(sample.getPathogenTestResult(), PathogenTestResultType.PENDING);
		assertEquals(sample.getPathogenTestResult(), PathogenTestResultType.PENDING);

		assertEquals(2, exportDto.getOtherSamples().size());
		assertEquals("Facility", exportDto.getOtherSamples().get(0).getLab());
	}

	@Test
	public void testGetExportListWithRelevantVaccinations() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		ExposureDto exposure = ExposureDto.build(ExposureType.TRAVEL);
		exposure.getLocation().setDetails("Ghana");
		exposure.setStartDate(new Date());
		exposure.setEndDate(new Date());
		caze.getEpiData().getExposures().add(exposure);
		caze.getSymptoms().setAbdominalPain(SymptomState.YES);
		caze = getCaseFacade().save(caze);
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -1);
		creator.createSample(caze.toReference(), new Date(), new Date(), surveillanceSupervisor.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		creator.createSample(
			caze.toReference(),
			cal.getTime(),
			cal.getTime(),
			surveillanceSupervisor.toReference(),
			SampleMaterial.CRUST,
			rdcf.facility);
		creator.createPathogenTest(caze, PathogenTestType.LATERAL_FLOW_ASSAY, PathogenTestResultType.POSITIVE);
		creator.createPrescription(caze);
		ImmunizationDto immunization = creator.createImmunization(
			caze.getDisease(),
			caze.getPerson(),
			caze.getReportingUser(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf,
			DateHelper.subtractDays(new Date(), 10),
			DateHelper.subtractDays(new Date(), 5),
			DateHelper.subtractDays(new Date(), 1),
			DateHelper.addDays(new Date(), 1));
		creator.createImmunization(
			caze.getDisease(),
			caze.getPerson(),
			caze.getReportingUser(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf,
			DateHelper.subtractDays(new Date(), 8),
			DateHelper.subtractDays(new Date(), 7),
			null,
			null);

		VaccinationDto firstVaccination = creator.createVaccinationWithDetails(
			caze.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			DateHelper.subtractDays(new Date(), 7),
			Vaccine.OXFORD_ASTRA_ZENECA,
			VaccineManufacturer.ASTRA_ZENECA,
			VaccinationInfoSource.UNKNOWN,
			"inn1",
			"123",
			"code123",
			"3");
		VaccinationDto secondVaccination = creator.createVaccinationWithDetails(
			caze.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			DateHelper.subtractDays(new Date(), 4),
			Vaccine.MRNA_1273,
			VaccineManufacturer.MODERNA,
			VaccinationInfoSource.UNKNOWN,
			"inn2",
			"456",
			"code456",
			"2");
		VaccinationDto thirdVaccination = creator.createVaccinationWithDetails(
			caze.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			new Date(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			VaccinationInfoSource.UNKNOWN,
			"inn3",
			"789",
			"code789",
			"1");

		final String primaryPhone = "0000444888";
		final String primaryEmail = "primary@email.com";
		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());
		cazePerson.setPhone(primaryPhone);
		cazePerson.setEmailAddress(primaryEmail);

		cazePerson.getPersonContactDetails()
			.add(
				PersonContactDetailDto.build(
					cazePerson.toReference(),
					false,
					PersonContactDetailType.PHONE,
					PhoneNumberType.LANDLINE,
					"",
					"0265590500",
					"",
					false,
					"",
					""));
		cazePerson.getPersonContactDetails()
			.add(
				PersonContactDetailDto
					.build(cazePerson.toReference(), false, PersonContactDetailType.EMAIL, null, "", "secondary@email.com", "", false, "", ""));
		cazePerson.getPersonContactDetails()
			.add(
				PersonContactDetailDto
					.build(cazePerson.toReference(), false, PersonContactDetailType.OTHER, null, "SkypeID", "personSkype", "", false, "", ""));

		getPersonFacade().save(cazePerson);

		List<CaseExportDto> results =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_SURVEILLANCE, 0, 100, null, Language.EN);

		// List should have one entry
		assertEquals(1, results.size());

		assertTrue(results.get(0).getSampleDateTime2().after(results.get(0).getSampleDateTime3()));
		// Make sure that everything that is added retrospectively (symptoms, sample
		// dates, lab results, address, travel history) is present
		CaseExportDto exportDto = results.get(0);
		assertNotNull(exportDto.getSymptoms());
//		assertNotNull(exportDto.getSampleDateTime1());
//		assertNotNull(exportDto.getSampleLab1());
//		assertTrue(StringUtils.isNotEmpty(exportDto.getAddress()));
//		assertTrue(StringUtils.isNotEmpty(exportDto.getTravelHistory()));
		assertEquals(primaryPhone, exportDto.getPhone());
		assertEquals(primaryEmail, exportDto.getEmailAddress());
		final String otherContactDetails = exportDto.getOtherContactDetails();
		assertTrue(otherContactDetails.contains("0265590500 (PHONE)"));
		assertTrue(otherContactDetails.contains("secondary@email.com (EMAIL)"));
		assertTrue(otherContactDetails.contains("personSkype (SkypeID)"));
		assertEquals(VaccinationStatus.VACCINATED, exportDto.getVaccinationStatus());
		assertEquals(firstVaccination.getVaccinationDate(), exportDto.getFirstVaccinationDate());
		assertEquals(secondVaccination.getVaccineName(), exportDto.getVaccineName());
		assertEquals(secondVaccination.getVaccinationDate(), exportDto.getLastVaccinationDate());
		assertEquals(secondVaccination.getVaccinationInfoSource(), exportDto.getVaccinationInfoSource());
		assertEquals(secondVaccination.getVaccineInn(), exportDto.getVaccineInn());
		assertEquals(secondVaccination.getVaccineBatchNumber(), exportDto.getVaccineBatchNumber());
		assertEquals(secondVaccination.getVaccineAtcCode(), exportDto.getVaccineAtcCode());
		assertEquals(secondVaccination.getVaccineDose(), exportDto.getNumberOfDoses());

		// Test with full export columns
		results = getCaseFacade().getExportList(
			new CaseCriteria(),
			Collections.emptySet(),
			CaseExportType.CASE_SURVEILLANCE,
			0,
			100,
			createFullExportConfig(),
			Language.EN);
		assertThat(results, hasSize(1));
	}

	@Test
	public void testGetExportListWithoutRelevantVaccinations() {

		getOutbreakFacade().startOutbreak(rdcf.district, Disease.CORONAVIRUS);

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateHelper.addDays(new Date(), 1),
			rdcf);

		caze.setRegion(rdcf.region);
		caze.setDistrict(rdcf.district);
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		caze.getSymptoms().setAbdominalPain(SymptomState.YES);
		caze = getCaseFacade().save(caze);

		ImmunizationDto immunization = creator.createImmunization(
			caze.getDisease(),
			caze.getPerson(),
			caze.getReportingUser(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf,
			DateHelper.subtractDays(new Date(), 10),
			DateHelper.subtractDays(new Date(), 5),
			DateHelper.subtractDays(new Date(), 1),
			null);

		VaccinationDto vaccination = creator.createVaccinationWithDetails(
			caze.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			DateHelper.addDays(new Date(), 1),
			Vaccine.MRNA_1273,
			VaccineManufacturer.MODERNA,
			VaccinationInfoSource.UNKNOWN,
			"inn2",
			"456",
			"code456",
			"2");

		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());
		getPersonFacade().save(cazePerson);

		List<CaseExportDto> results =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_SURVEILLANCE, 0, 100, null, Language.EN);

		// List should have one entry
		assertEquals(1, results.size());
		CaseExportDto exportDto = results.get(0);

		assertEquals(I18nProperties.getString(Strings.yes), exportDto.getAssociatedWithOutbreak());
		assertNull(exportDto.getFirstVaccinationDate());
		assertNull(exportDto.getVaccineName());
		assertNull(exportDto.getLastVaccinationDate());
		assertNull(exportDto.getVaccinationInfoSource());
		assertNull(exportDto.getVaccineInn());
		assertNull(exportDto.getVaccineBatchNumber());
		assertNull(exportDto.getVaccineAtcCode());
		assertEquals(exportDto.getNumberOfDoses(), "");
	}

	/**
	 * Assure that n cardinalities do not duplicate case
	 */
	@Test
	public void testGetExportListNoDuplicates() {

		PersonDto cazePerson = creator.createPerson("Case", "Person", p -> {
			p.getAddress().setLatitude(50.0);
			p.getAddress().setLongitude(10.0);
			p.getAddress().setLatLonAccuracy(3F);
		});
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		caze.getEpiData().setExposureDetailsKnown(YesNoUnknown.YES);

		{
			ExposureDto exposure = ExposureDto.build(ExposureType.TRAVEL);
			exposure.getLocation().setDetails("Ghana");
			exposure.setStartDate(new Date());
			exposure.setEndDate(new Date());
			caze.getEpiData().getExposures().add(exposure);
		}
		{
			ExposureDto exposure = ExposureDto.build(ExposureType.TRAVEL);
			exposure.getLocation().setDetails("Nigeria");
			exposure.setStartDate(new Date());
			exposure.setEndDate(new Date());
			caze.getEpiData().getExposures().add(exposure);
		}

		caze = getCaseFacade().save(caze);

		List<CaseExportDto> result =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_SURVEILLANCE, 0, 100, null, Language.EN);
		assertThat(result, hasSize(1));
		CaseExportDto exportDto = result.get(0);
		assertNotNull(exportDto.getEpiDataId());
		assertEquals("50.0, 10.0 +-3m", exportDto.getAddressGpsCoordinates());
		assertThat(exportDto.getUuid(), equalTo(caze.getUuid()));
		assertTrue(exportDto.isTraveled());
	}

	@Test
	public void testGeRelevantCasesForVaccination() {

		PersonDto cazePerson1 = creator.createPerson("Case1", "Person1");
		CaseDataDto caze1 = creator.createCase(surveillanceSupervisor.toReference(), cazePerson1.toReference(), rdcf);

		ImmunizationDto immunization = creator.createImmunization(
			caze1.getDisease(),
			caze1.getPerson(),
			caze1.getReportingUser(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf,
			DateHelper.subtractDays(new Date(), 10),
			DateHelper.subtractDays(new Date(), 5),
			DateHelper.subtractDays(new Date(), 1),
			null);

		VaccinationDto firstRelevantVaccinationForCase1 = creator.createVaccinationWithDetails(
			caze1.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			DateHelper.subtractDays(new Date(), 7),
			Vaccine.OXFORD_ASTRA_ZENECA,
			VaccineManufacturer.ASTRA_ZENECA,
			VaccinationInfoSource.UNKNOWN,
			"inn1",
			"123",
			"code123",
			"3");

		VaccinationDto notRelevantVaccinationForCase1 = creator.createVaccinationWithDetails(
			caze1.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			new Date(),
			Vaccine.MRNA_1273,
			VaccineManufacturer.MODERNA,
			VaccinationInfoSource.UNKNOWN,
			"inn2",
			"456",
			"code456",
			"2");

		List<CaseDataDto> cases1 = new ArrayList<>();
		cases1.add(caze1);
		assertEquals(getCaseFacade().getRelevantCasesForVaccination(firstRelevantVaccinationForCase1), cases1);
		assertTrue(getCaseFacade().getRelevantCasesForVaccination(notRelevantVaccinationForCase1).isEmpty());
		// IPI vaccination test
		final Date today = new Date();
		caze1 = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson1.toReference(),
			Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateUtils.addDays(today, -1),
			rdcf);
		cases1.add(caze1);
		VaccinationDto ipiVaccincation = creator.createVaccinationWithDetails(
			caze1.getReportingUser(),
			immunization.toReference(),
			HealthConditionsDto.build(),
			DateHelper.subtractDays(new Date(), 7),
			Vaccine.PNEUMOVAX_23_MERCK,
			VaccineManufacturer.MERCK,
			VaccinationInfoSource.UNKNOWN,
			"inn1",
			"123",
			"code123",
			"1");
		assertEquals(getCaseFacade().getRelevantCasesForVaccination(ipiVaccincation), cases1);
	}

	/**
	 * Test with {@link CaseExportType#CASE_MANAGEMENT} and full export columns.
	 */
	@Test
	public void testGetExportListCaseManagement() {

		// 0. Run without data
		List<CaseExportDto> result = getCaseFacade()
			.getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_MANAGEMENT, 0, 100, createFullExportConfig(), Language.EN);
		assertThat(result, is(empty()));
	}

	private ExportConfigurationDto createFullExportConfig() {

		boolean withFollowUp = true;
		boolean withClinicalCourse = true;
		boolean withTherapy = true;

		ExportConfigurationDto config = new ExportConfigurationDto();
		config.setProperties(
			ImportExportUtils
				.getCaseExportProperties(
					(a, b) -> "Case",
					withFollowUp,
					withClinicalCourse,
					withTherapy,
					getConfigFacade().getCountryLocale(),
					getFeatureConfigurationFacade().getActiveServerFeatureConfigurations())
				.stream()
				.map(ExportPropertyMetaInfo::getPropertyId)
				.collect(Collectors.toSet()));

		return config;
	}

	@Test
	public void testGetExportListWithoutDeletedSamples() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);
		cazePerson.getAddress().setCity("City");
		getPersonFacade().save(cazePerson);

		SampleDto sample1 = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		SampleDto sample2 = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);
		getSampleFacade().delete(sample1.getUuid(), new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));

		List<CaseExportDto> results =
			getCaseFacade().getExportList(new CaseCriteria(), Collections.emptySet(), CaseExportType.CASE_SURVEILLANCE, 0, 100, null, Language.EN);

		// List should have one entry
		assertEquals(1, results.size());
		CaseExportDto exportDto = results.get(0);

		assertEquals(exportDto.getSample1().getUuid(), sample2.getUuid());
		assertNull(exportDto.getSample2().getUuid());
		assertNull(exportDto.getSample3().getUuid());
	}

	@Test
	public void testCaseDeletionAndRestoration() throws ExternalSurveillanceToolRuntimeException {
		Date since = new Date();

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		PersonDto contactPerson = creator.createPerson("Contact", "Person");
		ContactDto contact = creator.createContact(
			surveillanceSupervisor.toReference(),
			surveillanceSupervisor.toReference(),
			contactPerson.toReference(),
			caze,
			new Date(),
			new Date(),
			null);
		TaskDto task = creator.createTask(
			TaskContext.CASE,
			TaskType.CASE_INVESTIGATION,
			TaskStatus.PENDING,
			caze.toReference(),
			null,
			null,
			null,
			new Date(),
			surveillanceSupervisor.toReference());
		SampleDto sample = creator
			.createSample(caze.toReference(), new Date(), new Date(), surveillanceSupervisor.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		SampleDto sampleAssociatedToContactAndCase = creator
			.createSample(caze.toReference(), new Date(), new Date(), surveillanceSupervisor.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		ContactDto contact2 = creator.createContact(
			surveillanceSupervisor.toReference(),
			surveillanceSupervisor.toReference(),
			contactPerson.toReference(),
			caze,
			new Date(),
			new Date(),
			null);
		sampleAssociatedToContactAndCase.setAssociatedContact(new ContactReferenceDto(contact2.getUuid()));
		getSampleFacade().saveSample(sampleAssociatedToContactAndCase);

		PathogenTestDto pathogenTest = creator.createPathogenTest(sample.toReference(), caze);
		AdditionalTestDto additionalTest = creator.createAdditionalTest(sample.toReference());

		// Database should contain the created case, contact, task and sample
		assertNotNull(getCaseFacade().getCaseDataByUuid(caze.getUuid()));
		assertNotNull(getContactFacade().getContactByUuid(contact.getUuid()));
		assertNotNull(getSampleFacade().getSampleByUuid(sample.getUuid()));
		assertNotNull(getPathogenTestFacade().getByUuid(pathogenTest.getUuid()));
		assertNotNull(getAdditionalTestFacade().getByUuid(additionalTest.getUuid()));
		assertNotNull(getTaskFacade().getTaskByUuid(task.getUuid()));

		getCaseFacade().delete(caze.getUuid(), new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));

		// Deleted flag should be set for case, sample and pathogen test; Additional test should be deleted; Contact should not have the deleted flag; Task should not be deleted
		assertTrue(getCaseFacade().getDeletedUuidsSince(since).contains(caze.getUuid()));
		assertFalse(getContactFacade().getDeletedUuidsSince(since).contains(contact.getUuid()));
		assertTrue(getSampleFacade().getDeletedUuidsSince(since).contains(sample.getUuid()));
		assertFalse(getSampleFacade().getDeletedUuidsSince(since).contains(sampleAssociatedToContactAndCase.getUuid()));
		assertTrue(getPathogenTestFacade().getDeletedUuidsSince(since).contains(pathogenTest.getUuid()));
		assertNotNull(getAdditionalTestFacade().getByUuid(additionalTest.getUuid()));
		assertNotNull(getTaskFacade().getTaskByUuid(task.getUuid()));
		assertEquals(DeletionReason.OTHER_REASON, getCaseFacade().getCaseDataByUuid(caze.getUuid()).getDeletionReason());
		assertEquals("test reason", getCaseFacade().getByUuid(caze.getUuid()).getOtherDeletionReason());

		getCaseFacade().restore(caze.getUuid());

		// Deleted flag should be set for case, sample and pathogen test; Additional test should be deleted; Contact should not have the deleted flag; Task should not be deleted
		assertFalse(getCaseFacade().getDeletedUuidsSince(since).contains(caze.getUuid()));
		assertFalse(getContactFacade().getDeletedUuidsSince(since).contains(contact.getUuid()));
		assertFalse(getSampleFacade().getDeletedUuidsSince(since).contains(sample.getUuid()));
		assertFalse(getSampleFacade().getDeletedUuidsSince(since).contains(sampleAssociatedToContactAndCase.getUuid()));
		assertFalse(getPathogenTestFacade().getDeletedUuidsSince(since).contains(pathogenTest.getUuid()));
		assertNotNull(getAdditionalTestFacade().getByUuid(additionalTest.getUuid()));
		assertNotNull(getAdditionalTestFacade().getByUuid(additionalTest.getUuid()));
		assertNotNull(getTaskFacade().getTaskByUuid(task.getUuid()));
		assertNull(getCaseFacade().getCaseDataByUuid(caze.getUuid()).getDeletionReason());
		assertNull(getCaseFacade().getCaseDataByUuid(caze.getUuid()).getOtherDeletionReason());
	}

	@Test
	public void testOutcomePersonConditionUpdate() {

		final Date today = new Date();

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto firstCase = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			today,
			rdcf);

		// case deceased -> person should be set to dead, causeofdeath(disease) filled in
		firstCase.setOutcome(CaseOutcome.DECEASED);
		firstCase = getCaseFacade().save(firstCase);
		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());

		assertNull(firstCase.getOutcomeDate());
		assertEquals(PresentCondition.DEAD, cazePerson.getPresentCondition());
		assertEquals(CauseOfDeath.EPIDEMIC_DISEASE, cazePerson.getCauseOfDeath());
		assertEquals(firstCase.getDisease(), cazePerson.getCauseOfDeathDisease());

		// update just the outcomeDate -> person should also get the deathdate set
		firstCase.setOutcomeDate(today);
		firstCase = getCaseFacade().save(firstCase);
		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());

		assertTrue(DateHelper.isSameDay(firstCase.getOutcomeDate(), cazePerson.getDeathDate()));

		// case has no outcome again -> person should be alive
		firstCase.setOutcome(CaseOutcome.NO_OUTCOME);
		firstCase = getCaseFacade().save(firstCase);
		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());
		assertNull(firstCase.getOutcomeDate());
		assertEquals(PresentCondition.DEAD, cazePerson.getPresentCondition());

		// additional, newer cases for the the person
		firstCase.setReportDate(DateHelper.subtractDays(today, 17));
		firstCase.getSymptoms().setOnsetDate(firstCase.getReportDate());
		firstCase = getCaseFacade().save(firstCase);
		CaseDataDto secondCase = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateHelper.subtractDays(today, 12),
			rdcf);
		secondCase.setOutcome(CaseOutcome.RECOVERED);
		secondCase.setOutcomeDate(DateHelper.subtractDays(today, 10));
		secondCase = getCaseFacade().save(secondCase);
		CaseDataDto thirdCase = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.MEASLES,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			DateHelper.subtractDays(today, 7),
			rdcf);
		thirdCase.setOutcome(CaseOutcome.DECEASED);
		thirdCase.setOutcomeDate(DateHelper.subtractDays(today, 5));
		thirdCase = getCaseFacade().save(thirdCase);

		// the newest case is set to deceased -> person should be dead
		cazePerson = getPersonFacade().getByUuid(cazePerson.getUuid());
		firstCase = getCaseFacade().getCaseDataByUuid(firstCase.getUuid());
		secondCase = getCaseFacade().getCaseDataByUuid(secondCase.getUuid());
		assertEquals(PresentCondition.DEAD, cazePerson.getPresentCondition());
		assertEquals(CauseOfDeath.EPIDEMIC_DISEASE, cazePerson.getCauseOfDeath());
		assertEquals(thirdCase.getDisease(), cazePerson.getCauseOfDeathDisease());
		assertEquals(CaseOutcome.NO_OUTCOME, firstCase.getOutcome());
		assertEquals(CaseOutcome.RECOVERED, secondCase.getOutcome());
		assertEquals(CaseOutcome.DECEASED, thirdCase.getOutcome());
		assertTrue(DateHelper.isSameDay(cazePerson.getDeathDate(), thirdCase.getOutcomeDate()));

		// person alive again -> deceased case has to be set to no outcome
		cazePerson.setPresentCondition(PresentCondition.ALIVE);
		cazePerson = getPersonFacade().save(cazePerson);
		firstCase = getCaseFacade().getCaseDataByUuid(firstCase.getUuid());
		secondCase = getCaseFacade().getCaseDataByUuid(secondCase.getUuid());
		thirdCase = getCaseFacade().getCaseDataByUuid(thirdCase.getUuid());
		assertEquals(CaseOutcome.NO_OUTCOME, firstCase.getOutcome());
		assertEquals(CaseOutcome.RECOVERED, secondCase.getOutcome());
		assertEquals(CaseOutcome.NO_OUTCOME, thirdCase.getOutcome());
		assertNull(thirdCase.getOutcomeDate());
	}

	@Test
	public void testOutcomePersonConditionUpdateForAppSync() throws InterruptedException {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto firstCase = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		// simulate short delay between transmissions
		Thread.sleep(DtoHelper.CHANGE_DATE_TOLERANCE_MS + 1);

		// set person to dead so that case will be updated automatically
		cazePerson.setPresentCondition(PresentCondition.DEAD);
		cazePerson.setDeathDate(new Date());
		cazePerson.setCauseOfDeath(CauseOfDeath.EPIDEMIC_DISEASE);
		cazePerson.setCauseOfDeathDisease(firstCase.getDisease());
		getPersonFacade().save(cazePerson);

		// this should throw an exception
		assertThrows(OutdatedEntityException.class, () -> getCaseFacade().save(firstCase));
	}

	@Test
	public void testGetAllActiveCasesDoesNotIncludeExtendedChangeDateFiltersSample() throws InterruptedException {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		SampleDto sample = creator.createSample(caze.toReference(), surveillanceSupervisor.toReference(), rdcf.facility);

		Date date = new Date();
		//the delay is needed in order to ensure the time difference between the date and the case dependent objects update
		Thread.sleep(10L);

		sample.setComment("one comment");
		getSampleFacade().saveSample(sample);

		assertEquals(0, getCaseFacade().getAllAfter(date).size());
	}

	@Test
	public void testGetCaseDataByUuidForArchivedCase() {
		RDCF rdcf = creator.createRDCF();

		UserDto user1 = creator.createUser(
			null,
			null,
			null,
			"User1",
			"User1",
			"User1",
			JurisdictionLevel.NATION,
			UserRight.CASE_VIEW,
			UserRight.PERSON_VIEW,
			UserRight.PERSON_EDIT,
			UserRight.CONTACT_VIEW,
			UserRight.CONTACT_EDIT,
			UserRight.CASE_VIEW_ARCHIVED);

		UserDto user2 = creator.createUser(
			null,
			null,
			null,
			"User",
			"User",
			"User",
			JurisdictionLevel.NATION,
			UserRight.CASE_VIEW,
			UserRight.PERSON_VIEW,
			UserRight.PERSON_EDIT,
			UserRight.CONTACT_VIEW,
			UserRight.CONTACT_EDIT);

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			user1.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		CaseFacadeEjb.CaseFacadeEjbLocal cut = getBean(CaseFacadeEjb.CaseFacadeEjbLocal.class);
		cut.archive(caze.getUuid(), null);

		//user1 has CASE_VIEW_ARCHIVED right
		loginWith(user1);
		assertEquals(getCaseFacade().getCaseDataByUuid(caze.getUuid()).getUuid(), caze.getUuid());

		//user2 does not have CASE_VIEW_ARCHIVED right
		loginWith(user2);
		assertThrows(AccessDeniedException.class, () -> getCaseFacade().getCaseDataByUuid(caze.getUuid()));
	}

	@Test
	public void testGenerateEpidNumber() throws ExternalSurveillanceToolRuntimeException {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);

		Calendar calendar = Calendar.getInstance();
		String year = String.valueOf(calendar.get(Calendar.YEAR)).substring(2);

		assertEquals("COU-REG-DIS-" + year + "-001", caze.getEpidNumber());

		CaseDataDto secondCaze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);

		assertEquals("COU-REG-DIS-" + year + "-002", secondCaze.getEpidNumber());

		secondCaze.setEpidNumber("COU-REG-DIS-" + year + "-0004");
		getCaseFacade().save(secondCaze);

		CaseDataDto thirdCaze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);

		assertEquals("COU-REG-DIS-" + year + "-005", thirdCaze.getEpidNumber());

		thirdCaze.setEpidNumber("COU-REG-DIS-" + year + "-3");
		getCaseFacade().save(thirdCaze);

		CaseDataDto fourthCaze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);

		assertEquals("COU-REG-DIS-" + year + "-005", fourthCaze.getEpidNumber());

		fourthCaze.setEpidNumber("COU-REG-DIS-" + year + "-AAA");
		getCaseFacade().save(fourthCaze);
		fourthCaze = getCaseFacade().getCaseDataByUuid(fourthCaze.getUuid());

		assertEquals("COU-REG-DIS-" + year + "-005", fourthCaze.getEpidNumber());

		// Make sure that deleted cases are ignored when searching for the highest existing epid nummber
		getCaseFacade().delete(fourthCaze.getUuid(), new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));

		CaseDataDto fifthCaze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf);

		assertEquals("COU-REG-DIS-" + year + "-005", fifthCaze.getEpidNumber());

	}

	@Test
	public void testMergeCase() throws IOException {

		// 1. Create

		// Create leadCase
		UserDto leadUser = surveillanceOfficer;
		UserReferenceDto leadUserReference = new UserReferenceDto(leadUser.getUuid());

		PersonDto leadPerson = creator.createPerson("Alex", "Miller");
		PersonReferenceDto leadPersonReference = new PersonReferenceDto(leadPerson.getUuid());
		RDCF leadRdcf = creator.createRDCF();
		CaseDataDto leadCase = creator.createCase(
			leadUserReference,
			leadPersonReference,
			Disease.DENGUE,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			leadRdcf,
			(c) -> {
				c.setAdditionalDetails("Test additional details");
				c.setFollowUpComment("Test followup comment");
			});
		leadCase.setPregnant(YesNoUnknown.UNKNOWN);
		leadCase.getEpiData().setActivityAsCaseDetailsKnown(YesNoUnknown.NO);
		getCaseFacade().save(leadCase);
		VisitDto leadVisit = creator.createVisit(leadCase.getDisease(), leadCase.getPerson(), leadCase.getReportDate());
		leadVisit.getSymptoms().setAnorexiaAppetiteLoss(SymptomState.YES);
		getVisitFacade().save(leadVisit);

		// Create otherCase
		UserDto otherUser = creator.createUser(rdcf, "Second", "User", creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER));
		UserReferenceDto otherUserReference = new UserReferenceDto(otherUser.getUuid());
		PersonDto otherPerson = creator.createPerson("Max", "Smith");
		otherPerson.setBirthWeight(2);
		getPersonFacade().save(otherPerson);
		PersonReferenceDto otherPersonReference = new PersonReferenceDto(otherPerson.getUuid());
		RDCF otherRdcf = creator.createRDCF("Reg2", "Dis2", "Comm2", "Fac2", "Poe2");
		CaseDataDto otherCase = creator.createCase(
			otherUserReference,
			otherPersonReference,
			Disease.CHOLERA,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			otherRdcf,
			(c) -> {
				c.setAdditionalDetails("Test other additional details");
				c.setFollowUpComment("Test other followup comment");
			});
		otherCase.setCaseIdIsm(12345);
		CaseReferenceDto otherCaseReference = getCaseFacade().getReferenceByUuid(otherCase.getUuid());
		ContactDto contact =
			creator.createContact(otherUserReference, otherUserReference, otherPersonReference, otherCase, new Date(), new Date(), null);
		Region region = creator.createRegion("");
		District district = creator.createDistrict("", region);
		SampleDto sample = creator.createSample(
			otherCaseReference,
			otherUserReference,
			creator.createFacility("", region, district, creator.createCommunity("", district)));
		TaskDto task = creator.createTask(
			TaskContext.CASE,
			TaskType.CASE_INVESTIGATION,
			TaskStatus.PENDING,
			otherCaseReference,
			new ContactReferenceDto(),
			new EventReferenceDto(),
			null,
			new Date(),
			otherUserReference);
		TreatmentDto treatment = creator.createTreatment(otherCase);
		PrescriptionDto prescription = creator.createPrescription(otherCase);
		ClinicalVisitDto visit = creator.createClinicalVisit(otherCase);

		otherCase.getEpiData().setActivityAsCaseDetailsKnown(YesNoUnknown.YES);
		final ArrayList<ActivityAsCaseDto> otherActivitiesAsCase = new ArrayList<>();
		ActivityAsCaseDto activityAsCaseDto = ActivityAsCaseDto.build(ActivityAsCaseType.GATHERING);
		otherActivitiesAsCase.add(activityAsCaseDto);
		otherCase.getEpiData().setActivitiesAsCase(otherActivitiesAsCase);

		getCaseFacade().save(otherCase);
		VisitDto otherVisit = creator.createVisit(otherCase.getDisease(), otherCase.getPerson(), otherCase.getReportDate());
		otherVisit.getSymptoms().setAbdominalPain(SymptomState.YES);
		getVisitFacade().save(otherVisit);
		EventDto event = creator.createEvent(otherUserReference);
		event.setDisease(otherCase.getDisease());
		getEventFacade().save(event);
		EventParticipantDto otherCaseEventParticipant = creator.createEventParticipant(event.toReference(), otherPerson, otherUserReference);
		otherCaseEventParticipant.setResultingCase(otherCaseReference);
		getEventParticipantFacade().save(otherCaseEventParticipant);

		creator.createSurveillanceReport(otherUserReference, otherCaseReference);
		TravelEntryDto travelEntry = creator.createTravelEntry(otherPersonReference, otherUserReference, otherRdcf, (t) -> {
			t.setDisease(otherCase.getDisease());
			t.setResultingCase(otherCaseReference);
		});

		byte[] contentAsBytes =
			("%PDF-1.0\n1 0 obj<</Type/Catalog/Pages " + "2 0 R>>endobj 2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj 3 0 obj<</Ty"
				+ "pe/Page/MediaBox[0 0 3 3]>>endobj\nxref\n0 4\n0000000000 65535 f\n000000001"
				+ "0 00000 n\n0000000053 00000 n\n0000000102 00000 n\ntrailer<</Size 4/Root 1 " + "0 R>>\nstartxref\n149\n%EOF").getBytes();

		DocumentDto document = creator.createDocument(
			leadUserReference,
			"document.pdf",
			"application/pdf",
			42L,
			DocumentRelatedEntityType.CASE,
			leadCase.getUuid(),
			contentAsBytes);
		DocumentDto otherDocument = creator.createDocument(
			leadUserReference,
			"other_document.pdf",
			"application/pdf",
			42L,
			DocumentRelatedEntityType.CASE,
			otherCase.getUuid(),
			contentAsBytes);

		// 2. Merge

		getCaseFacade().merge(leadCase.getUuid(), otherCase.getUuid());

		// 3. Test

		CaseDataDto mergedCase = getCaseFacade().getCaseDataByUuid(leadCase.getUuid());

		// Check no values
		assertNull(mergedCase.getClassificationComment());

		// Check 'lead and other have different values'
		assertEquals(leadCase.getDisease(), mergedCase.getDisease());

		// Check 'lead has value, other has not'
		assertEquals(leadCase.getPregnant(), mergedCase.getPregnant());

		// Check 'lead has no value, other has'
		assertEquals(otherCase.getCaseIdIsm(), mergedCase.getCaseIdIsm());

		PersonDto mergedPerson = getPersonFacade().getByUuid(mergedCase.getPerson().getUuid());

		// Check no values
		assertNull(mergedPerson.getBirthdateDD());

		// Check 'lead and other have different values'
		assertEquals(leadCase.getPerson().getFirstName(), mergedPerson.getFirstName());

		// Check 'lead has value, other has not'
		assertEquals(leadCase.getPerson().getLastName(), mergedPerson.getLastName());

		// Check 'lead has no value, other has'
		assertEquals(otherPerson.getBirthWeight(), mergedPerson.getBirthWeight());

		// Check merge comments
		assertEquals("Test additional details Test other additional details", mergedCase.getAdditionalDetails());
		assertEquals("Test followup comment Test other followup comment", mergedCase.getFollowUpComment());

		// 4. Test Reference Changes
		// 4.1 Contacts
		List<String> contactUuids = new ArrayList<>();
		contactUuids.add(contact.getUuid());
		assertEquals(leadCase.getUuid(), getContactFacade().getByUuids(contactUuids).get(0).getCaze().getUuid());

		// 4.2 Samples
		List<String> sampleUuids = new ArrayList<>();
		sampleUuids.add(sample.getUuid());
		assertEquals(leadCase.getUuid(), getSampleFacade().getByUuids(sampleUuids).get(0).getAssociatedCase().getUuid());

		// 4.3 Tasks
		List<String> taskUuids = new ArrayList<>();
		taskUuids.add(task.getUuid());
		assertEquals(leadCase.getUuid(), getTaskFacade().getByUuids(taskUuids).get(0).getCaze().getUuid());

		// 4.4 Treatments
		List<String> treatmentUuids = new ArrayList<>();
		treatmentUuids.add(treatment.getUuid());
		assertEquals(leadCase.getTherapy().getUuid(), getTreatmentFacade().getByUuids(treatmentUuids).get(0).getTherapy().getUuid());

		// 4.5 Prescriptions
		List<String> prescriptionUuids = new ArrayList<>();
		prescriptionUuids.add(prescription.getUuid());
		assertEquals(leadCase.getTherapy().getUuid(), getPrescriptionFacade().getByUuids(prescriptionUuids).get(0).getTherapy().getUuid());

		// 4.6 Clinical Visits
		List<String> visitUuids = new ArrayList<>();
		visitUuids.add(visit.getUuid());
		assertEquals(leadCase.getClinicalCourse().getUuid(), getClinicalVisitFacade().getByUuids(visitUuids).get(0).getClinicalCourse().getUuid());

		// 4.7 Visits;
		List<String> mergedVisits = getVisitFacade().getIndexList(new VisitCriteria().caze(mergedCase.toReference()), null, null, null)
			.stream()
			.map(VisitIndexDto::getUuid)
			.collect(Collectors.toList());
		assertEquals(2, mergedVisits.size());
		assertTrue(mergedVisits.contains(leadVisit.getUuid()));
		assertTrue(mergedVisits.contains(otherVisit.getUuid()));
		// and symptoms
		assertEquals(SymptomState.YES, mergedCase.getSymptoms().getAbdominalPain());
		assertEquals(SymptomState.YES, mergedCase.getSymptoms().getAnorexiaAppetiteLoss());
		assertTrue(mergedCase.getSymptoms().getSymptomatic());

		// 4.8 Linked Events
		assertEquals(1, getEventFacade().count(new EventCriteria().caze(mergedCase.toReference())));

		// 4.8 Linked Surveillance Reports
		List<SurveillanceReportDto> surveillanceReportList =
			getSurveillanceReportFacade().getByCaseUuids(Collections.singletonList(mergedCase.getUuid()));
		MatcherAssert.assertThat(surveillanceReportList, hasSize(1));

		// 5 Documents
		List<DocumentDto> mergedDocuments = getDocumentFacade().getDocumentsRelatedToEntity(DocumentRelatedEntityType.CASE, leadCase.getUuid());

		assertEquals(2, mergedDocuments.size());
		List<String> documentUuids = mergedDocuments.stream().map(DocumentDto::getUuid).collect(Collectors.toList());
		assertTrue(documentUuids.contains(document.getUuid()));
		assertTrue(documentUuids.contains(otherDocument.getUuid()));

		// 10 Activities as case
		final EpiDataDto epiData = mergedCase.getEpiData();
		assertEquals(YesNoUnknown.YES, epiData.getActivityAsCaseDetailsKnown());
		final List<ActivityAsCaseDto> activitiesAsCase = epiData.getActivitiesAsCase();
		assertEquals(1, activitiesAsCase.size());
		assertEquals(ActivityAsCaseType.GATHERING, activitiesAsCase.get(0).getActivityAsCaseType());

		// Travel entry
		travelEntry = getTravelEntryFacade().getTravelEntryByUuid(travelEntry.getUuid());
		assertEquals(mergedCase.toReference(), travelEntry.getResultingCase());
	}

	@Test
	public void testMergeCaseWithDuplicatedVaccines() {
		// Create leadCase
		UserDto leadUser = surveillanceOfficer;

		PersonDto leadPerson = creator.createPerson("Alex", "Miller");
		CaseDataDto leadCase = creator.createCase(
			leadUser.toReference(),
			leadPerson.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		ImmunizationDto immunizationDto = creator.createImmunization(leadCase.getDisease(), leadPerson.toReference(), leadUser.toReference(), rdcf);
		HealthConditionsDto healthConditions = new HealthConditionsDto();
		Calendar calendar = Calendar.getInstance();
		calendar.set(2022, 6, 1);

		//vaccine without duplicate
		creator.createVaccinationWithDetails(
			leadUser.toReference(),
			immunizationDto.toReference(),
			healthConditions,
			new Date(),
			Vaccine.OXFORD_ASTRA_ZENECA,
			VaccineManufacturer.ASTRA_ZENECA,
			null,
			null,
			null,
			null,
			null);

		//pfizer vaccines duplicate
		VaccinationDto duplicateLeadVacc1 = creator.createVaccinationWithDetails(
			leadUser.toReference(),
			immunizationDto.toReference(),
			healthConditions,
			calendar.getTime(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			null,
			null,
			null,
			null,
			"dose1");
		VaccinationDto duplicateLeadVacc2 = creator.createVaccinationWithDetails(
			leadUser.toReference(),
			immunizationDto.toReference(),
			healthConditions,
			calendar.getTime(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			null,
			null,
			null,
			null,
			"dose2");

		//------------------------------------------------
		UserDto followUser = creator.createUser(rdcf, "Second", "User", creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER));
		PersonDto followPerson = creator.createPerson("Scott", "Miller");

		CaseDataDto followCase = creator.createCase(
			followUser.toReference(),
			followPerson.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		ImmunizationDto followImmunizationDto =
			creator.createImmunization(followCase.getDisease(), followPerson.toReference(), followUser.toReference(), rdcf);
		//vaccine without duplicate
		creator.createVaccinationWithDetails(
			followUser.toReference(),
			followImmunizationDto.toReference(),
			healthConditions,
			new Date(),
			Vaccine.AD26_COV2_S,
			VaccineManufacturer.JOHNSON_JOHNSON,
			null,
			null,
			null,
			null,
			null);
		//set of duplicate vaccines ,also duplicate with the ones from lead case
		creator.createVaccinationWithDetails(
			followUser.toReference(),
			followImmunizationDto.toReference(),
			healthConditions,
			calendar.getTime(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			VaccinationInfoSource.ORAL_COMMUNICATION,
			"inn1",
			null,
			null,
			null);
		creator.createVaccinationWithDetails(
			followUser.toReference(),
			followImmunizationDto.toReference(),
			healthConditions,
			calendar.getTime(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			VaccinationInfoSource.ORAL_COMMUNICATION,
			null,
			null,
			"abc",
			null);
		creator.createVaccinationWithDetails(
			followUser.toReference(),
			followImmunizationDto.toReference(),
			healthConditions,
			calendar.getTime(),
			Vaccine.COMIRNATY,
			VaccineManufacturer.BIONTECH_PFIZER,
			VaccinationInfoSource.VACCINATION_CARD,
			null,
			"123",
			null,
			"dose99");

		assertEquals(null, duplicateLeadVacc1.getVaccinationInfoSource());
		assertEquals(null, duplicateLeadVacc2.getVaccinationInfoSource());

		getCaseFacade().merge(leadCase.getUuid(), followCase.getUuid());

		List<VaccinationDto> mergedVaccines = getVaccinationFacade().getAllVaccinations(leadPerson.getUuid(), leadCase.getDisease());

		assertEquals(4, mergedVaccines.size());
		VaccinationDto mergedDuplciateVacc1 =
			mergedVaccines.stream().filter(v -> v.getUuid().equals(duplicateLeadVacc1.getUuid())).findFirst().orElse(null);
		assertEquals(null, mergedDuplciateVacc1.getVaccinationInfoSource());
		assertEquals("dose1", mergedDuplciateVacc1.getVaccineDose());

		VaccinationDto mergedDuplciateVacc2 =
			mergedVaccines.stream().filter(v -> v.getUuid().equals(duplicateLeadVacc2.getUuid())).findFirst().orElse(null);
		assertEquals(VaccinationInfoSource.VACCINATION_CARD, mergedDuplciateVacc2.getVaccinationInfoSource());
		assertEquals("123", mergedDuplciateVacc2.getVaccineBatchNumber());
		assertEquals("inn1", mergedDuplciateVacc2.getVaccineInn());
		assertEquals("dose2", mergedDuplciateVacc2.getVaccineDose());
		assertEquals("abc", mergedDuplciateVacc2.getVaccineAtcCode());
	}

	@Test
	public void testCloneCaseActivityAsCaseIsCloned() {

		loginWith(nationalUser);
		// 1. Create

		// Create aCase
		PersonDto person = creator.createPerson("Max", "Smith");
		person.setBirthWeight(2);
		getPersonFacade().save(person);
		PersonReferenceDto personReferenceDto = new PersonReferenceDto(person.getUuid());
		RDCF rdcf = creator.createRDCF();
		CaseDataDto aCase = creator.createCase(
			surveillanceOfficer.toReference(),
			personReferenceDto,
			Disease.CHOLERA,
			CaseClassification.SUSPECT,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf,
			(c) -> {
				c.setAdditionalDetails("Test other additional details");
				c.setFollowUpComment("Test other followup comment");
			});

		aCase.getEpiData().setActivityAsCaseDetailsKnown(YesNoUnknown.YES);
		final ArrayList<ActivityAsCaseDto> otherActivitiesAsCase = new ArrayList<>();
		ActivityAsCaseDto activityAsCaseDto = ActivityAsCaseDto.build(ActivityAsCaseType.GATHERING);
		otherActivitiesAsCase.add(activityAsCaseDto);
		aCase.getEpiData().setActivitiesAsCase(otherActivitiesAsCase);

		CaseDataDto caseDataDto = getCaseFacade().save(aCase);

		// 2. Clone
		CaseDataDto clonedCase = getCaseFacade().cloneCase(caseDataDto);

		final EpiDataDto epiData = clonedCase.getEpiData();
		assertEquals(YesNoUnknown.YES, epiData.getActivityAsCaseDetailsKnown());
		final List<ActivityAsCaseDto> activitiesAsCase = epiData.getActivitiesAsCase();
		assertEquals(1, activitiesAsCase.size());
		assertEquals(ActivityAsCaseType.GATHERING, activitiesAsCase.get(0).getActivityAsCaseType());
	}

	@Test
	public void testCloneCaseWithOtherDieseseDontChangeOriginalCase() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		String diseaseDetails = "this is a test disease";
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), cazePerson.toReference(), rdcf, c -> {
			c.setCaseClassification(CaseClassification.SUSPECT);
			c.setDisease(Disease.CORONAVIRUS);
			c.setDiseaseDetails(diseaseDetails);
		});

		// check values on original case
		CaseDataDto originalCase = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(caze.getUuid(), originalCase.getUuid());
		assertEquals(Disease.CORONAVIRUS, originalCase.getDisease());
		assertEquals(CaseClassification.SUSPECT, originalCase.getCaseClassification());
		assertEquals(diseaseDetails, originalCase.getDiseaseDetails());
		assertEquals(caze.getPerson(), originalCase.getPerson());
		assertEquals(caze.getDistrict(), originalCase.getDistrict());
		assertEquals(caze.getRegion(), originalCase.getRegion());

		// make changes on original DTO and clone it. check the clone DTO has the new values
		originalCase.setDisease(Disease.DENGUE);
		originalCase.setCaseClassification(CaseClassification.CONFIRMED);
		originalCase.setDiseaseDetails(null);

		CaseDataDto cloneCase = getCaseFacade().cloneCase(originalCase);
		assertNotEquals(caze.getUuid(), cloneCase.getUuid());
		assertEquals(Disease.DENGUE, cloneCase.getDisease());
		assertEquals(CaseClassification.CONFIRMED, cloneCase.getCaseClassification());
		assertNull(cloneCase.getDiseaseDetails());
		assertEquals(caze.getPerson(), cloneCase.getPerson());
		assertEquals(caze.getDistrict(), cloneCase.getDistrict());
		assertEquals(caze.getRegion(), cloneCase.getRegion());

		// recheck values for the original DTO it has the same values.
		originalCase = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(caze.getUuid(), originalCase.getUuid());
		assertEquals(Disease.CORONAVIRUS, originalCase.getDisease());
		assertEquals(CaseClassification.SUSPECT, originalCase.getCaseClassification());
		assertEquals(diseaseDetails, originalCase.getDiseaseDetails());
		assertEquals(caze.getPerson(), originalCase.getPerson());
		assertEquals(caze.getDistrict(), originalCase.getDistrict());
		assertEquals(caze.getRegion(), originalCase.getRegion());

	}

	@Test
	public void testDoesEpidNumberExist() {

		PersonReferenceDto cazePerson = creator.createPerson("Horst", "Meyer").toReference();
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson,
			Disease.CHOLERA,
			CaseClassification.NOT_CLASSIFIED,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		// 1. Same case
		assertFalse(getCaseFacade().doesEpidNumberExist(caze.getEpidNumber(), caze.getUuid(), caze.getDisease()));

		// 2. Same disease and epid number
		assertTrue(getCaseFacade().doesEpidNumberExist(caze.getEpidNumber(), "abc", caze.getDisease()));

		// 3. Same disease, different epid number
		assertFalse(getCaseFacade().doesEpidNumberExist("123", "abc", caze.getDisease()));

		// 4. Different disease and same epid number
		assertFalse(getCaseFacade().doesEpidNumberExist(caze.getEpidNumber(), "abc", Disease.ANTHRAX));

		// 5. Different disease and different epid number
		assertFalse(getCaseFacade().doesEpidNumberExist("def", "abc", Disease.ANTHRAX));
	}

	@Test
	public void testSymptomsUpdatedByVisit() {

		PersonReferenceDto cazePerson = creator.createPerson("Foo", "Bar").toReference();
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson,
			Disease.CORONAVIRUS,
			CaseClassification.NOT_CLASSIFIED,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		caze.getSymptoms().setChestPain(SymptomState.YES);

		// Add a new visit to the case
		VisitDto visit = creator.createVisit(caze.getDisease(), caze.getPerson(), caze.getReportDate(), VisitStatus.COOPERATIVE, VisitOrigin.USER);
		visit.getSymptoms().setAbdominalPain(SymptomState.YES);
		visit.getSymptoms().setChestPain(SymptomState.NO);

		getCaseFacade().save(caze);
		getVisitFacade().save(visit);
		CaseDataDto updatedCase = getCaseFacade().getCaseDataByUuid(caze.getUuid());

		assertEquals(SymptomState.YES, updatedCase.getSymptoms().getChestPain());
		assertEquals(SymptomState.YES, updatedCase.getSymptoms().getAbdominalPain());

		// Update an existing visit
		visit.getSymptoms().setAcuteRespiratoryDistressSyndrome(SymptomState.YES);
		getVisitFacade().save(visit);

		updatedCase = getCaseFacade().getCaseDataByUuid(caze.getUuid());

		assertEquals(SymptomState.YES, updatedCase.getSymptoms().getChestPain());
		assertEquals(SymptomState.YES, updatedCase.getSymptoms().getAbdominalPain());
		assertEquals(SymptomState.YES, updatedCase.getSymptoms().getAcuteRespiratoryDistressSyndrome());
		assertTrue(updatedCase.getSymptoms().getSymptomatic());
	}

	@Test
	public void testDoesEpidNumberExistLargeNumbers() {

		/*
		 * Running into Integer overflow is accepted since epid number follow a certain pattern
		 * and are not supposed to be bigger than Integer maxvalue.
		 */
		assertThrows(IllegalArgumentException.class, () -> getCaseFacade().doesEpidNumberExist("NIE-08034912345", "not-a-uuid", Disease.OTHER));
	}

	@Test
	public void testCreateInvestigationTask() {

		UserReferenceDto informant = creator.createUser(rdcf, creator.getUserRoleReference(DefaultUserRole.COMMUNITY_INFORMANT)).toReference();

		PersonReferenceDto person = creator.createPerson("Case", "Person").toReference();
		CaseDataDto caze = creator.createCase(informant, person, rdcf);

		List<TaskDto> caseTasks = getTaskFacade().getAllPendingByCase(caze.toReference());
		final UserReferenceDto assigneeUser = caseTasks.get(0).getAssigneeUser();
		assertThat(assigneeUser, anyOf(is(surveillanceOfficer), is(surveillanceOfficerWithRestrictedAccessToAssignedEntities)));
	}

	@Test
	public void testSetResponsibleSurveillanceOfficer() {
		RDCF rdcf2 = creator.createRDCF("Region2", "District2", "Community2", "Facility2");
		RDCF rdcf3 = creator.createRDCF("Region3", "District3", "Community3", "Facility3");
		creator.createUser(rdcf, "First", "User", creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER)).toReference();
		UserReferenceDto survOff2 =
			creator.createUser(rdcf, "Second", "User", creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER)).toReference();
		UserReferenceDto survOff3 =
			creator.createUser(rdcf2, "Third", "User", creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER)).toReference();
		UserDto informant = creator.createUser(rdcf, creator.getUserRoleReference(DefaultUserRole.HOSPITAL_INFORMANT));
		informant.setAssociatedOfficer(survOff3);
		getUserFacade().saveUser(informant, false);

		// Reporting user is set as surveillance officer
		CaseDataDto caze = creator.createCase(survOff2, creator.createPerson().toReference(), rdcf);
		assertThat(caze.getSurveillanceOfficer(), is(survOff2));

		// Surveillance officer is removed if the responsible district changes
		caze.setResponsibleRegion(new RegionReferenceDto(rdcf3.region.getUuid(), null, null));
		caze.setResponsibleDistrict(new DistrictReferenceDto(rdcf3.district.getUuid(), null, null));
		caze.setResponsibleCommunity(new CommunityReferenceDto(rdcf3.community.getUuid(), null, null));
		caze.setHealthFacility(new FacilityReferenceDto(rdcf3.facility.getUuid(), null, null));
		caze = getCaseFacade().save(caze);
		assertNull(caze.getSurveillanceOfficer());

		// Surveillance officer is set to the associated officer of an informant if available
		caze.setRegion(new RegionReferenceDto(rdcf2.region.getUuid(), null, null));
		caze.setDistrict(new DistrictReferenceDto(rdcf2.district.getUuid(), null, null));
		caze.setCommunity(new CommunityReferenceDto(rdcf2.community.getUuid(), null, null));
		caze.setHealthFacility(new FacilityReferenceDto(rdcf2.facility.getUuid(), null, null));
		caze = getCaseFacade().save(caze);
		assertThat(caze.getSurveillanceOfficer(), is(survOff3));
	}

	@Test
	public void testSearchCasesFreetext() {

		CaseDataDto caze = creator.createCase(surveillanceOfficer.toReference(), creator.createPerson().toReference(), rdcf);
		caze.setInternalToken("internalToken");
		caze.setExternalToken("externalToken");
		caze.setExternalID("externalID");
		getCaseFacade().save(caze);

		CaseDataDto secondCaze = creator.createCase(surveillanceOfficer.toReference(), creator.createPerson().toReference(), rdcf);
		secondCaze.setInternalToken("internalToken2");
		getCaseFacade().save(secondCaze);

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(new CaseCriteria(), 0, 100, Collections.emptyList());

		// test several freetext variations
		assertEquals(2, indexList.size());

		CaseCriteria caseCriteria = new CaseCriteria();

		caseCriteria.setCaseLike("internal");
		List<CaseIndexDto> indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(2, indexListFiltered.size());

		caseCriteria.setCaseLike("Token");
		indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(2, indexListFiltered.size());

		caseCriteria.setCaseLike("externalToken");
		indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(1, indexListFiltered.size());
		assertThat(indexListFiltered.get(0).getUuid(), is(caze.getUuid()));

		caseCriteria.setCaseLike("externalID");
		indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(1, indexListFiltered.size());
		assertThat(indexListFiltered.get(0).getUuid(), is(caze.getUuid()));

		caseCriteria.setCaseLike("unmatchableString");
		indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(0, indexListFiltered.size());

		caseCriteria.setCaseLike(caze.getUuid());
		indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertEquals(1, indexListFiltered.size());
		assertThat(indexListFiltered.get(0).getUuid(), is(caze.getUuid()));
	}

	@Test
	public void testSearchCasesWithExtendedQuarantine() {
		CaseDataDto caze = creator.createCase(surveillanceOfficer.toReference(), creator.createPerson().toReference(), rdcf);
		caze.setQuarantineExtended(true);
		getCaseFacade().save(caze);

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(new CaseCriteria(), 0, 100, Collections.emptyList());
		assertThat(indexList.get(0).getUuid(), is(caze.getUuid()));

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setWithExtendedQuarantine(true);

		List<CaseIndexDto> indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertThat(indexListFiltered.get(0).getUuid(), is(caze.getUuid()));
	}

	@Test
	public void testSearchCasesWithReducedQuarantine() {
		CaseDataDto caze = creator.createCase(surveillanceOfficer.toReference(), creator.createPerson().toReference(), rdcf);
		caze.setQuarantineReduced(true);
		getCaseFacade().save(caze);

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(new CaseCriteria(), 0, 100, Collections.emptyList());
		assertThat(indexList.get(0).getUuid(), is(caze.getUuid()));

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setWithReducedQuarantine(true);

		List<CaseIndexDto> indexListFiltered = getCaseFacade().getIndexList(caseCriteria, 0, 100, Collections.emptyList());
		assertThat(indexListFiltered.get(0).getUuid(), is(caze.getUuid()));
	}

	@Test
	public void testGetDuplicates() {

		//case and person matching for asserts
		PersonDto person = creator.createPerson("Fname", "Lname", (p) -> {
			p.setBirthdateDD(12);
			p.setBirthdateMM(3);
			p.setBirthdateYYYY(1968);
		});

		CaseDataDto caze = creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(person.toReference());
			c.setExternalID("test-ext-id");
			c.setExternalToken("test-ext-token");
			c.setDisease(Disease.CORONAVIRUS);
			c.setDistrict(rdcf.district);
			c.setReportDate(new Date());
		});

		// case and person matching for some asserts
		PersonDto person2 = creator.createPerson("Fname", "Lname", (p) -> {
			p.setBirthdateMM(3);
			p.setBirthdateYYYY(1968);
		});
		creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(person2.toReference());
			c.setDisease(Disease.CORONAVIRUS);
		});

		creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(creator.createPerson().toReference());
			c.setDisease(Disease.CHOLERA);
		});

		creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(person.toReference());
			c.setDisease(Disease.CHOLERA);
		});

		CasePersonDto casePerson = new CasePersonDto();
		PersonDto duplicatePerson = PersonDto.build();
		CaseDataDto duplicateCaze = CaseDataDto.build(duplicatePerson.toReference(), Disease.CORONAVIRUS);
		duplicateCaze.setResponsibleDistrict(rdcf.district);
		duplicateCaze.setReportDate(new Date());

		casePerson.setCaze(duplicateCaze);
		casePerson.setPerson(duplicatePerson);

		List<CasePersonDto> duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(0));

		// match by external ID
		duplicateCaze.setExternalID("test-ext-id");
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(1));

		// match by external ID case insensitive + trim
		duplicateCaze.setExternalID(" test-EXT-id ");
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(1));

		// match by external token
		duplicateCaze.setExternalID(null);
		duplicateCaze.setExternalToken(caze.getExternalToken());
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(1));

		// match by external token case insensitive + trim
		duplicateCaze.setExternalToken(" Test-ext-TOKEN ");
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(1));

		// match by first name and last name
		duplicateCaze.setExternalToken(null);
		duplicatePerson.setFirstName("Fname");
		duplicatePerson.setLastName("Lname");
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));

		// match by name and birth day should match also the one with missing birth day
		duplicatePerson.setBirthdateDD(12);
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));

		// match by name and birth day / month should match also the one with missing birth day
		duplicatePerson.setBirthdateMM(3);
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));

		// match by name and birth day / month / year should match also the one with missing birth day
		duplicatePerson.setBirthdateYYYY(1968);
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));

		// match by name and birth month / year
		duplicatePerson.setBirthdateDD(null);
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));

		// case insensitive name
		duplicatePerson.setFirstName(" fnamE");
		duplicatePerson.setLastName("lName ");
		duplicates = getCaseFacade().getDuplicates(casePerson);
		MatcherAssert.assertThat(duplicates, hasSize(2));
	}

	@Test
	public void testCreateCaseWithoutUuid() {
		PersonReferenceDto person = creator.createPerson().toReference();
		CaseDataDto caze = CaseDataDto.build(person, Disease.CORONAVIRUS);

		caze.setReportDate(new Date());
		caze.setReportingUser(surveillanceOfficer.toReference());
		caze.setCaseClassification(CaseClassification.PROBABLE);
		caze.setInvestigationStatus(InvestigationStatus.PENDING);
		caze.setResponsibleRegion(rdcf.region);
		caze.setResponsibleDistrict(rdcf.district);
		caze.setFacilityType(FacilityType.HOSPITAL);
		caze.setHealthFacility(rdcf.facility);

		ExposureDto exposure = ExposureDto.build(ExposureType.WORK);
		caze.getEpiData().setExposures(Collections.singletonList(exposure));

		CaseDataDto savedCaze = getCaseFacade().save(caze);

		MatcherAssert.assertThat(savedCaze.getUuid(), not(isEmptyOrNullString()));
		MatcherAssert.assertThat(savedCaze.getTherapy().getUuid(), not(isEmptyOrNullString()));
		MatcherAssert.assertThat(savedCaze.getSymptoms().getUuid(), not(isEmptyOrNullString()));
		MatcherAssert.assertThat(savedCaze.getEpiData().getUuid(), not(isEmptyOrNullString()));
		MatcherAssert.assertThat(savedCaze.getEpiData().getExposures().get(0).getUuid(), not(isEmptyOrNullString()));
	}

	@Test
	public void testSearchByFacilityTypeAndGroup() {
		PersonReferenceDto personDto = creator.createPerson().toReference();
		CaseDataDto savedCaze1 = createCaseOfFacilityType(rdcf, personDto, FacilityType.HOSPITAL);
		CaseDataDto savedCaze2 = createCaseOfFacilityType(rdcf, personDto, FacilityType.MATERNITY_FACILITY);
		CaseDataDto savedCaze3 = createCaseOfFacilityType(rdcf, personDto, FacilityType.HOTEL);
		CaseDataDto savedCaze4 = createCaseOfFacilityType(rdcf, personDto, FacilityType.REFUGEE_ACCOMMODATION);

		MatcherAssert.assertThat(getCaseFacade().getIndexList(new CaseCriteria(), 0, 100, null), hasSize(4));

		final CaseCriteria facilityTypeGroupFilter = new CaseCriteria();
		facilityTypeGroupFilter.setFacilityTypeGroup(FacilityTypeGroup.MEDICAL_FACILITY);
		MatcherAssert.assertThat(getCaseFacade().getIndexList(facilityTypeGroupFilter, 0, 100, null), hasSize(2));

		final CaseCriteria facilityTypeAndGroupFilter = new CaseCriteria();
		facilityTypeAndGroupFilter.setFacilityTypeGroup(FacilityTypeGroup.MEDICAL_FACILITY);
		facilityTypeAndGroupFilter.setFacilityType(FacilityType.HOSPITAL);
		MatcherAssert.assertThat(getCaseFacade().getIndexList(facilityTypeAndGroupFilter, 0, 100, null), hasSize(1));

		final CaseCriteria facilityTypeFilter = new CaseCriteria();
		facilityTypeFilter.setFacilityType(FacilityType.HOTEL);
		final List<CaseIndexDto> indexListByFacilityTYpe = getCaseFacade().getIndexList(facilityTypeFilter, 0, 100, null);
		MatcherAssert.assertThat(indexListByFacilityTYpe, hasSize(1));
		assertEquals(indexListByFacilityTYpe.get(0).getUuid(), savedCaze3.getUuid());

		final CaseCriteria facilityTypeAndGroupNonMatchingFilter = new CaseCriteria();
		facilityTypeAndGroupNonMatchingFilter.setFacilityTypeGroup(FacilityTypeGroup.MEDICAL_FACILITY);
		facilityTypeAndGroupNonMatchingFilter.setFacilityType(FacilityType.HOTEL);
		MatcherAssert.assertThat(getCaseFacade().getIndexList(facilityTypeAndGroupNonMatchingFilter, 0, 100, null), hasSize(0));
	}

	private CaseDataDto createCaseOfFacilityType(RDCF rdcf, PersonReferenceDto personDto, FacilityType facilityType) {
		CaseDataDto caze1 = CaseDataDto.build(personDto, Disease.CORONAVIRUS);
		caze1.setReportDate(new Date());
		caze1.setReportingUser(surveillanceOfficer.toReference());
		caze1.setCaseClassification(CaseClassification.PROBABLE);
		caze1.setInvestigationStatus(InvestigationStatus.PENDING);
		caze1.setDisease(Disease.CORONAVIRUS);
		caze1.setPerson(personDto);
		caze1.setResponsibleRegion(rdcf.region);
		caze1.setResponsibleDistrict(rdcf.district);
		caze1.setFacilityType(facilityType);
		caze1.setHealthFacility(rdcf.facility);
		caze1.setTherapy(new TherapyDto());
		caze1.setSymptoms(SymptomsDto.build());
		EpiDataDto epiData = EpiDataDto.build();
		ExposureDto exposure = ExposureDto.build(ExposureType.WORK);
		epiData.setExposures(Collections.singletonList(exposure));
		caze1.setEpiData(epiData);

		return getCaseFacade().save(caze1);
	}

	@Test
	public void testCreatePointOfEntryCase() {
		PersonReferenceDto personDto = creator.createPerson().toReference();
		PointOfEntryDto newPointOfEntry = creator.createPointOfEntry("New point of entry", rdcf.region, rdcf.district);

		CaseDataDto caze1 = CaseDataDto.build(personDto, Disease.CORONAVIRUS);
		caze1.setReportDate(new Date());
		caze1.setReportingUser(surveillanceOfficer.toReference());
		caze1.setCaseClassification(CaseClassification.PROBABLE);
		caze1.setInvestigationStatus(InvestigationStatus.PENDING);
		caze1.setDisease(Disease.CORONAVIRUS);
		caze1.setPerson(personDto);
		caze1.setResponsibleRegion(rdcf.region);
		caze1.setResponsibleDistrict(rdcf.district);
		caze1.setCaseOrigin(CaseOrigin.POINT_OF_ENTRY);
		caze1.setPointOfEntry(newPointOfEntry.toReference());
		getCaseFacade().save(caze1);

		MatcherAssert.assertThat(getCaseFacade().getIndexList(new CaseCriteria(), 0, 100, null), hasSize(1));
	}

	@Test
	public void testGetDuplicatesWithReportDateThreshold() {

		LocalDateTime now = LocalDateTime.now();

		//case and person matching for asserts
		PersonDto person = creator.createPerson("Fname", "Lname", (p) -> {
			p.setBirthdateDD(12);
			p.setBirthdateMM(3);
			p.setBirthdateYYYY(1968);
		});

		CaseDataDto caze = creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(person.toReference());
			c.setDisease(Disease.CORONAVIRUS);
			c.setDistrict(rdcf.district);
			c.setReportDate(new Date());
		});

		PersonDto person2 = creator.createPerson("Fname", "Lname", (p) -> {
			p.setBirthdateMM(3);
			p.setBirthdateYYYY(1968);
		});
		creator.createCase(surveillanceOfficer.toReference(), rdcf, (c) -> {
			c.setPerson(person2.toReference());
			c.setDisease(Disease.CORONAVIRUS);
			c.setReportDate(UtilDate.from(now.minusDays(1)));
		});

		CasePersonDto casePerson = new CasePersonDto();
		PersonDto duplicatePerson = PersonDto.build();
		CaseDataDto duplicateCaze = CaseDataDto.build(duplicatePerson.toReference(), Disease.CORONAVIRUS);
		duplicateCaze.setResponsibleDistrict(rdcf.district);
		duplicateCaze.setReportDate(new Date());

		casePerson.setCaze(duplicateCaze);
		casePerson.setPerson(duplicatePerson);

		List<CasePersonDto> duplicates;

		duplicateCaze.setExternalToken(null);
		duplicatePerson.setFirstName("Fname");
		duplicatePerson.setLastName("Lname");
		duplicates = getCaseFacade().getDuplicates(casePerson, 1);
		MatcherAssert.assertThat(duplicates, hasSize(2));
	}

	@Test
	public void testGetCasesByPersonUuids() {

		PersonReferenceDto person1 = creator.createPerson().toReference();
		CaseDataDto case1 = getCaseFacade().save(creator.createCase(surveillanceSupervisor.toReference(), person1, rdcf));

		PersonReferenceDto person2 = creator.createPerson().toReference();
		CaseDataDto case2 = getCaseFacade().save(creator.createCase(surveillanceSupervisor.toReference(), person2, rdcf));

		List<CaseDataDto> casesByPerson = getCaseFacade().getByPersonUuids(Collections.singletonList(person1.getUuid()));

		assertEquals(1, casesByPerson.size());
		assertEquals(case1.getUuid(), casesByPerson.get(0).getUuid());
		assertNotEquals(case2.getUuid(), casesByPerson.get(0).getUuid());

		casesByPerson = getCaseFacade().getByPersonUuids(Arrays.asList(person1.getUuid(), person2.getUuid()));

		assertEquals(2, casesByPerson.size());
		assertEquals(case1.getUuid(), casesByPerson.get(0).getUuid());
		assertEquals(case2.getUuid(), casesByPerson.get(1).getUuid());
	}

	@Test
	public void testUpdateFollowUpUntilAndStatus() {

		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		assertEquals(FollowUpStatus.FOLLOW_UP, caze.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21), UtilDate.toLocalDate(caze.getFollowUpUntil()));

		VisitDto visit = creator
			.createVisit(caze.getDisease(), cazePerson.toReference(), DateUtils.addDays(new Date(), 21), VisitStatus.UNAVAILABLE, VisitOrigin.USER);

		// Follow-up until should be increased by one day
		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(FollowUpStatus.FOLLOW_UP, caze.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21 + 1), UtilDate.toLocalDate(caze.getFollowUpUntil()));

		visit.setVisitStatus(VisitStatus.COOPERATIVE);
		visit = getVisitFacade().save(visit);

		// Follow-up until should be back at the original date and follow-up should be completed
		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(FollowUpStatus.COMPLETED, caze.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21), UtilDate.toLocalDate(caze.getFollowUpUntil()));

		// Manually overwrite and increase the follow-up until date
		caze.setFollowUpUntil(DateUtils.addDays(new Date(), 23));
		caze.setOverwriteFollowUpUntil(true);
		caze = getCaseFacade().save(caze);
		assertEquals(FollowUpStatus.FOLLOW_UP, caze.getFollowUpStatus());

		// Add a cooperative visit AFTER the follow-up until date; should set follow-up to completed
		visit.setVisitStatus(VisitStatus.UNAVAILABLE);
		visit.setVisitDateTime(caze.getFollowUpUntil());
		getVisitFacade().save(visit);
		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(FollowUpStatus.FOLLOW_UP, caze.getFollowUpStatus());
		creator
			.createVisit(caze.getDisease(), cazePerson.toReference(), DateUtils.addDays(new Date(), 24), VisitStatus.COOPERATIVE, VisitOrigin.USER);
		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(FollowUpStatus.COMPLETED, caze.getFollowUpStatus());

		// Increasing the onset date should extend follow-up
		caze.getSymptoms().setOnsetDate(DateHelper.addDays(caze.getSymptoms().getOnsetDate(), 10));
		caze = getCaseFacade().save(caze);
		assertEquals(FollowUpStatus.FOLLOW_UP, caze.getFollowUpStatus());
		assertEquals(LocalDate.now().plusDays(21 + 10), UtilDate.toLocalDate(caze.getFollowUpUntil()));
	}

	@Test
	public void testCaseCriteriaSharedWithReportingTool() {

		CaseDataDto sharedCase = creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);
		ExternalShareInfo shareInfo = new ExternalShareInfo();
		shareInfo.setCaze(getCaseService().getByUuid(sharedCase.getUuid()));
		shareInfo.setSender(getUserService().getByUuid(nationalUser.getUuid()));
		shareInfo.setStatus(ExternalShareStatus.SHARED);
		getExternalShareInfoService().ensurePersisted(shareInfo);

		CaseDataDto notSharedCase = creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);

		CaseCriteria caseCriteriaForShared = new CaseCriteria();
		caseCriteriaForShared.setOnlyEntitiesSharedWithExternalSurvTool(true);

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(caseCriteriaForShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(1));
		MatcherAssert.assertThat(indexList.get(0).getUuid(), is(sharedCase.getUuid()));

		CaseCriteria caseCriteriaForNotShared = new CaseCriteria();
		caseCriteriaForNotShared.setOnlyEntitiesNotSharedWithExternalSurvTool(true);

		indexList = getCaseFacade().getIndexList(caseCriteriaForNotShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(1));
		MatcherAssert.assertThat(indexList.get(0).getUuid(), is(notSharedCase.getUuid()));
	}

	@Test
	public void testCaseCriteriaChangedSinceLastShareWithReportingTool() {

		CaseDataDto sharedCase = creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);
		ExternalShareInfo shareInfo = new ExternalShareInfo();
		shareInfo.setCreationDate(Timestamp.valueOf(LocalDateTime.of(2021, Month.APRIL, 20, 12, 31)));
		shareInfo.setCaze(getCaseService().getByUuid(sharedCase.getUuid()));
		shareInfo.setSender(getUserService().getByUuid(nationalUser.getUuid()));
		shareInfo.setStatus(ExternalShareStatus.DELETED);
		getExternalShareInfoService().ensurePersisted(shareInfo);

		sharedCase.setReInfection(YesNoUnknown.YES);
		getCaseFacade().save(sharedCase);

		creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);
		creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);

		CaseCriteria caseCriteriaForShared = new CaseCriteria();
		caseCriteriaForShared.setOnlyEntitiesChangedSinceLastSharedWithExternalSurvTool(true);

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(caseCriteriaForShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(1));
		MatcherAssert.assertThat(indexList.get(0).getUuid(), is(sharedCase.getUuid()));
	}

	@Test
	public void testCaseCriteriaLastShareWithReportingToolBetweenDates() {

		CaseDataDto sharedCase = creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);
		ExternalShareInfo shareInfoMarch = new ExternalShareInfo();
		shareInfoMarch.setCreationDate(Timestamp.valueOf(LocalDateTime.of(2021, Month.MARCH, 20, 12, 31)));
		shareInfoMarch.setCaze(getCaseService().getByUuid(sharedCase.getUuid()));
		shareInfoMarch.setSender(getUserService().getByUuid(nationalUser.getUuid()));
		shareInfoMarch.setStatus(ExternalShareStatus.SHARED);
		getExternalShareInfoService().ensurePersisted(shareInfoMarch);

		ExternalShareInfo shareInfoApril = new ExternalShareInfo();
		shareInfoApril.setCreationDate(Timestamp.valueOf(LocalDateTime.of(2021, Month.APRIL, 20, 12, 31)));
		shareInfoApril.setCaze(getCaseService().getByUuid(sharedCase.getUuid()));
		shareInfoApril.setSender(getUserService().getByUuid(nationalUser.getUuid()));
		shareInfoApril.setStatus(ExternalShareStatus.DELETED);
		getExternalShareInfoService().ensurePersisted(shareInfoApril);

		sharedCase.setReInfection(YesNoUnknown.YES);
		getCaseFacade().save(sharedCase);

		creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);
		creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);

		CaseCriteria caseCriteriaForShared = new CaseCriteria();
		caseCriteriaForShared.setNewCaseDateType(ExternalShareDateType.LAST_EXTERNAL_SURVEILLANCE_TOOL_SHARE);
		caseCriteriaForShared
			.setNewCaseDateFrom(Date.from(LocalDateTime.of(2021, Month.APRIL, 18, 12, 31).atZone(ZoneId.systemDefault()).toInstant()));
		caseCriteriaForShared.setNewCaseDateTo(Date.from(LocalDateTime.of(2021, Month.APRIL, 21, 12, 31).atZone(ZoneId.systemDefault()).toInstant()));

		List<CaseIndexDto> indexList = getCaseFacade().getIndexList(caseCriteriaForShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(1));
		MatcherAssert.assertThat(indexList.get(0).getUuid(), is(sharedCase.getUuid()));

		// range before last share
		caseCriteriaForShared
			.setNewCaseDateFrom(Date.from(LocalDateTime.of(2021, Month.MARCH, 10, 12, 31).atZone(ZoneId.systemDefault()).toInstant()));
		caseCriteriaForShared.setNewCaseDateTo(Date.from(LocalDateTime.of(2021, Month.APRIL, 19, 10, 31).atZone(ZoneId.systemDefault()).toInstant()));
		indexList = getCaseFacade().getIndexList(caseCriteriaForShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(0));

		// range after last share
		caseCriteriaForShared
			.setNewCaseDateFrom(Date.from(LocalDateTime.of(2021, Month.APRIL, 21, 12, 31).atZone(ZoneId.systemDefault()).toInstant()));
		caseCriteriaForShared.setNewCaseDateTo(Date.from(LocalDateTime.of(2021, Month.APRIL, 22, 10, 31).atZone(ZoneId.systemDefault()).toInstant()));
		indexList = getCaseFacade().getIndexList(caseCriteriaForShared, 0, 100, null);
		MatcherAssert.assertThat(indexList, hasSize(0));

	}

	@Test
	public void testCaseCompletenessWhenCaseFound() {

		int casesWithNoCompletenessFound = getCaseFacade().updateCompleteness();
		MatcherAssert.assertThat(casesWithNoCompletenessFound, is(0));

		PersonDto cazePerson = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		CaseDataDto caseNoCompleteness = creator.createCase(
			nationalUser.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.NOT_CLASSIFIED,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		PersonDto cazePerson2 = creator.createPerson("Case2", "Person2", Sex.MALE, 1981, 1, 1);
		CaseDataDto caseWithCompleteness = creator.createCase(
			nationalUser.toReference(),
			cazePerson2.toReference(),
			Disease.EVD,
			CaseClassification.NOT_CLASSIFIED,
			InvestigationStatus.PENDING,
			DateUtils.addMinutes(new Date(), -3),
			rdcf);

		executeInTransaction(em -> {
			Query query2 = em.createQuery("select c from cases c where c.uuid=:uuid");
			query2.setParameter("uuid", caseWithCompleteness.getUuid());
			Case caseWithCompletenessSingleResult = (Case) query2.getSingleResult();
			caseWithCompletenessSingleResult.setCompleteness(0.7f);
			em.persist(caseWithCompletenessSingleResult);
		});

		int changedCases = getCaseFacade().updateCompleteness();

		Case completenessUpdateResult = getCaseService().getByUuid(caseNoCompleteness.getUuid());
		Case completenessUpdateResult2 = getCaseService().getByUuid(caseWithCompleteness.getUuid());

		MatcherAssert.assertThat(completenessUpdateResult.getCompleteness(), notNullValue());
		MatcherAssert.assertThat(completenessUpdateResult.getChangeDate(), equalTo(caseNoCompleteness.getChangeDate()));
		MatcherAssert.assertThat(completenessUpdateResult2.getCompleteness(), is(0.7f));
		MatcherAssert.assertThat(changedCases, is(1));

		int changedCasesAfterUpdateCompleteness = getCaseFacade().updateCompleteness();

		MatcherAssert.assertThat(changedCasesAfterUpdateCompleteness, is(0));
	}

	@Test
	public void testStringLengthValidations() {

		CaseDataDto caze = creator.createCase(nationalUser.toReference(), creator.createPerson().toReference(), rdcf);

		caze.setDisease(Disease.OTHER);
		caze.setDiseaseDetails(randomString(600));

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();

		final Set<ConstraintViolation<CaseDataDto>> validate = validator.validate(caze);
		assertTrue(validate.stream().anyMatch(violation -> CaseDataDto.DISEASE_DETAILS.equals(violation.getPropertyPath().toString())));
	}

	@Test
	public void testGetCaseMeasurePerDistrict() {
		List<DataHelper.Pair<DistrictDto, BigDecimal>> caseMeasurePerDistrict =
			getCaseFacade().getCaseMeasurePerDistrict(null, null, Disease.EVD, CaseMeasure.CASE_COUNT);
		assertTrue(caseMeasurePerDistrict.isEmpty());

		RDCF rdcf2 = creator.createRDCF("Region", "District2", "Community", "Facility");

		CaseDataDto caze = creator.createCase(nationalUser.toReference(), creator.createPerson("Person", "One").toReference(), rdcf);

		caseMeasurePerDistrict = getCaseFacade().getCaseMeasurePerDistrict(null, null, Disease.EVD, CaseMeasure.CASE_COUNT);

		assertEquals(1, caseMeasurePerDistrict.size());
		DataHelper.Pair<DistrictDto, BigDecimal> districtCaseCount = caseMeasurePerDistrict.get(0);
		assertEquals(rdcf.district.getUuid(), districtCaseCount.getElement0().getUuid());
		assertEquals(1, districtCaseCount.getElement1().intValue());

		creator.createCase(nationalUser.toReference(), creator.createPerson("Person", "Two").toReference(), rdcf);

		caseMeasurePerDistrict = getCaseFacade().getCaseMeasurePerDistrict(null, null, Disease.EVD, CaseMeasure.CASE_COUNT);

		assertEquals(1, caseMeasurePerDistrict.size());
		districtCaseCount = caseMeasurePerDistrict.get(0);
		assertEquals(rdcf.district.getUuid(), districtCaseCount.getElement0().getUuid());
		assertEquals(2, districtCaseCount.getElement1().intValue());

		caze.setDistrict(rdcf2.district);
		getCaseFacade().save(caze);
		creator.createCase(nationalUser.toReference(), creator.createPerson("Person", "Three").toReference(), rdcf2);

		caseMeasurePerDistrict = getCaseFacade().getCaseMeasurePerDistrict(null, null, Disease.EVD, CaseMeasure.CASE_COUNT);

		assertEquals(2, caseMeasurePerDistrict.size());

		districtCaseCount = caseMeasurePerDistrict.get(0);
		assertEquals(rdcf.district.getUuid(), districtCaseCount.getElement0().getUuid());
		assertEquals(1, districtCaseCount.getElement1().intValue());

		districtCaseCount = caseMeasurePerDistrict.get(1);
		assertEquals(rdcf2.district.getUuid(), districtCaseCount.getElement0().getUuid());
		assertEquals(2, districtCaseCount.getElement1().intValue());
	}

	@Test
	public void testGetMostRecentPreviousCase() {

		PersonDto person1 = creator.createPerson();
		PersonDto person2 = creator.createPerson();
		Date now = new Date();

		CaseDataDto newCase = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> c.setDisease(Disease.EVD));
		CaseDataDto previousCase1 = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.setReportDate(DateHelper.subtractDays(now, 1));
			c.getSymptoms().setOnsetDate(DateHelper.subtractDays(now, 7));
		});
		creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.setReportDate(DateHelper.subtractDays(now, 3));
			c.getSymptoms().setOnsetDate(DateHelper.subtractDays(now, 9));
		});
		creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> c.setDisease(Disease.EVD));
		creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> {
			c.setDisease(Disease.CHOLERA);
			c.getSymptoms().setOnsetDate(DateHelper.subtractDays(now, 2));
		});
		creator.createCase(nationalUser.toReference(), person2.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.getSymptoms().setOnsetDate(DateHelper.subtractDays(now, 2));
		});

		assertThat(
			getCaseFacade().getMostRecentPreviousCase(person1.toReference(), Disease.EVD, newCase.getReportDate()).getUuid(),
			is(previousCase1.getUuid()));
	}

	@Test
	public void testGetMostRecentPreviousCaseWhenPreviousCaseIsDeleted() {

		PersonDto person1 = creator.createPerson();
		Date now = new Date();

		CaseDataDto newCase = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> c.setDisease(Disease.EVD));
		CaseDataDto previousCase1 = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.setReportDate(DateHelper.subtractDays(now, 1));
			c.getSymptoms().setOnsetDate(DateHelper.subtractDays(now, 7));
		});

		PreviousCaseDto mostRecentPreviousCase =
			getCaseFacade().getMostRecentPreviousCase(person1.toReference(), Disease.EVD, newCase.getReportDate());
		assertEquals(previousCase1.getUuid(), mostRecentPreviousCase.getUuid());

		getCaseFacade().delete(previousCase1.getUuid(), new DeletionDetails());
		mostRecentPreviousCase = getCaseFacade().getMostRecentPreviousCase(person1.toReference(), Disease.EVD, newCase.getReportDate());
		assertNull(mostRecentPreviousCase);
	}

	@Test
	public void testDeleteWithContacts() {
		PersonDto person1 = creator.createPerson();
		PersonDto person2 = creator.createPerson();

		CaseDataDto caze = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf);
		ContactDto contact = creator.createContact(nationalUser.toReference(), person2.toReference(), caze);

		assertEquals(1, getCaseFacade().getAllActiveUuids().size());
		assertEquals(1, getContactFacade().getAllActiveUuids().size());

		getCaseFacade().deleteWithContacts(caze.getUuid(), new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));

		assertEquals(0, getCaseFacade().getAllActiveUuids().size());
		assertEquals(0, getContactFacade().getAllActiveUuids().size());
		assertEquals(DeletionReason.OTHER_REASON, getCaseFacade().getCaseDataByUuid(caze.getUuid()).getDeletionReason());
		assertEquals("test reason", getCaseFacade().getCaseDataByUuid(caze.getUuid()).getOtherDeletionReason());
	}

	@Test
	public void testDeleteCasesOutsideJurisdiction() {

		TestDataCreator.RDCF rdcf2 = creator.createRDCF("Region2", "District2", "Community2", "Faciity2");
		PersonDto person1 = creator.createPerson();
		PersonDto person2 = creator.createPerson();
		CaseDataDto caze1 = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf);
		CaseDataDto caze2 = creator.createCase(nationalUser.toReference(), person2.toReference(), rdcf2);

		assertEquals(2, getCaseFacade().getAllActiveUuids().size());

		List<String> caseUuidList = new ArrayList<>();
		caseUuidList.add(caze1.getUuid());
		caseUuidList.add(caze2.getUuid());

		loginWith(surveillanceOfficer);

		List<ProcessedEntity> processedEntities =
			getCaseFacade().delete(caseUuidList, new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));
		List<String> deletedUuids = processedEntities.stream()
			.filter(processedEntity -> processedEntity.getProcessedEntityStatus().equals(ProcessedEntityStatus.SUCCESS))
			.map(ProcessedEntity::getEntityUuid)
			.collect(Collectors.toList());

		assertEquals(1, deletedUuids.size());
		assertEquals(caze1.getUuid(), deletedUuids.get(0));

		loginWith(nationalUser);
		getCaseFacade().delete(caseUuidList, new DeletionDetails(DeletionReason.OTHER_REASON, "test reason"));
		assertEquals(0, getCaseFacade().getAllActiveUuids().size());
	}

	@Test
	public void testUpdateFollowUpComment() {
		PersonDto person = creator.createPerson();

		String initialComment = "comment1";

		CaseDataDto caze = creator.createCase(nationalUser.toReference(), person.toReference(), rdcf, c -> {
			c.setFollowUpComment(initialComment);
		});

		CaseDataDto resultCaseDto = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(initialComment, resultCaseDto.getFollowUpComment());

		String updateComment = "comment2";
		caze.setFollowUpComment(updateComment);
		CaseDataDto updateCase = getCaseFacade().updateFollowUpComment(caze);

		assertEquals(updateComment, updateCase.getFollowUpComment());
		resultCaseDto = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(updateComment, resultCaseDto.getFollowUpComment());
	}

	@Test
	public void searchCasesByPersonEmail() {
		PersonDto personWithEmail = creator.createPerson("personWithEmail", "test");
		PersonDto personWithoutEmail = creator.createPerson("personWithoutEmail", "test");

		PersonContactDetailDto primaryEmail =
			creator.createPersonContactDetail(personWithEmail.toReference(), true, PersonContactDetailType.EMAIL, "test1@email.com");
		PersonContactDetailDto secondaryEmail =
			creator.createPersonContactDetail(personWithEmail.toReference(), false, PersonContactDetailType.EMAIL, "test2@email.com");

		personWithEmail.getPersonContactDetails().add(primaryEmail);
		personWithEmail.getPersonContactDetails().add(secondaryEmail);
		getPersonFacade().save(personWithEmail);

		CaseDataDto caze1 = creator.createCase(nationalUser.toReference(), personWithEmail.toReference(), rdcf);
		CaseDataDto caze2 = creator.createCase(nationalUser.toReference(), personWithoutEmail.toReference(), rdcf);

		CaseCriteria caseCriteria = new CaseCriteria();
		List<CaseIndexDetailedDto> caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(2, caseIndexDetailedDtos.size());
		List<String> uuids = caseIndexDetailedDtos.stream().map(c -> c.getUuid()).collect(Collectors.toList());
		assertTrue(uuids.contains(caze1.getUuid()));
		assertTrue(uuids.contains(caze2.getUuid()));

		caseCriteria.setPersonLike("test1@email.com");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(1, caseIndexDetailedDtos.size());
		assertEquals(caze1.getUuid(), caseIndexDetailedDtos.get(0).getUuid());

		caseCriteria.setPersonLike("test2@email.com");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(0, caseIndexDetailedDtos.size());
	}

	@Test
	public void searchCasesByPersonPhone() {
		PersonDto personWithPhone = creator.createPerson("personWithPhone", "test");
		PersonDto personWithoutPhone = creator.createPerson("personWithoutPhone", "test");

		PersonContactDetailDto primaryPhone =
			creator.createPersonContactDetail(personWithPhone.toReference(), true, PersonContactDetailType.PHONE, "111222333");
		PersonContactDetailDto secondaryPhone =
			creator.createPersonContactDetail(personWithoutPhone.toReference(), false, PersonContactDetailType.PHONE, "444555666");

		personWithPhone.getPersonContactDetails().add(primaryPhone);
		personWithPhone.getPersonContactDetails().add(secondaryPhone);
		getPersonFacade().save(personWithPhone);

		CaseDataDto caze1 = creator.createCase(nationalUser.toReference(), personWithPhone.toReference(), rdcf);
		CaseDataDto caze2 = creator.createCase(nationalUser.toReference(), personWithoutPhone.toReference(), rdcf);

		CaseCriteria caseCriteria = new CaseCriteria();
		List<CaseIndexDetailedDto> caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(2, caseIndexDetailedDtos.size());
		List<String> uuids = caseIndexDetailedDtos.stream().map(c -> c.getUuid()).collect(Collectors.toList());
		assertTrue(uuids.contains(caze1.getUuid()));
		assertTrue(uuids.contains(caze2.getUuid()));

		caseCriteria.setPersonLike("111222333");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(1, caseIndexDetailedDtos.size());
		assertEquals(caze1.getUuid(), caseIndexDetailedDtos.get(0).getUuid());

		caseCriteria.setPersonLike("444555666");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(0, caseIndexDetailedDtos.size());
	}

	@Test
	public void searchCasesByPersonOtherDetail() {
		PersonDto personWithOtherDetail = creator.createPerson("personWithOtherDetail", "test");
		PersonDto personWithoutOtherDetail = creator.createPerson("personWithoutOtherDetail", "test");

		PersonContactDetailDto primaryOtherDetail =
			creator.createPersonContactDetail(personWithOtherDetail.toReference(), true, PersonContactDetailType.OTHER, "detail1");
		PersonContactDetailDto secondaryOtherDetail =
			creator.createPersonContactDetail(personWithOtherDetail.toReference(), false, PersonContactDetailType.OTHER, "detail2");

		personWithOtherDetail.getPersonContactDetails().add(primaryOtherDetail);
		personWithOtherDetail.getPersonContactDetails().add(secondaryOtherDetail);
		getPersonFacade().save(personWithOtherDetail);

		CaseDataDto caze1 = creator.createCase(nationalUser.toReference(), personWithOtherDetail.toReference(), rdcf);
		CaseDataDto caze2 = creator.createCase(nationalUser.toReference(), personWithoutOtherDetail.toReference(), rdcf);

		CaseCriteria caseCriteria = new CaseCriteria();
		List<CaseIndexDetailedDto> caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(2, caseIndexDetailedDtos.size());
		List<String> uuids = caseIndexDetailedDtos.stream().map(c -> c.getUuid()).collect(Collectors.toList());
		assertTrue(uuids.contains(caze1.getUuid()));
		assertTrue(uuids.contains(caze2.getUuid()));

		caseCriteria.setPersonLike("detail1");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(1, caseIndexDetailedDtos.size());
		assertEquals(caze1.getUuid(), caseIndexDetailedDtos.get(0).getUuid());

		caseCriteria.setPersonLike("detail2");
		caseIndexDetailedDtos = getCaseFacade().getIndexDetailedList(caseCriteria, 0, 100, null);
		assertEquals(0, caseIndexDetailedDtos.size());
	}

	@Test
	public void testGetCasesByPersonNationalHealthId() {
		MockProducer.getProperties().setProperty(ConfigFacadeEjb.COUNTRY_LOCALE, CountryHelper.COUNTRY_CODE_LUXEMBOURG);
		PersonReferenceDto person1 = creator.createPerson().toReference();
		PersonDto personDto1 = getPersonFacade().getByUuid(person1.getUuid());
		personDto1.setNationalHealthId("firstNationalId");
		getPersonFacade().save(personDto1);
		CaseDataDto case1 = getCaseFacade().save(creator.createCase(surveillanceOfficer.toReference(), person1, rdcf));

		PersonReferenceDto person2 = creator.createPerson().toReference();
		PersonDto personDto2 = getPersonFacade().getByUuid(person2.getUuid());
		personDto2.setNationalHealthId("secondNationalId");
		getPersonFacade().save(personDto2);
		getCaseFacade().save(creator.createCase(surveillanceOfficer.toReference(), person2, rdcf));

		PersonReferenceDto person3 = creator.createPerson().toReference();
		PersonDto personDto3 = getPersonFacade().getByUuid(person3.getUuid());
		personDto3.setNationalHealthId("third");
		getPersonFacade().save(personDto3);
		getCaseFacade().save(creator.createCase(surveillanceOfficer.toReference(), person3, rdcf));

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setPersonLike("firstNationalId");

		List<CaseIndexDto> caseIndexDtos1 = getCaseFacade().getIndexList(caseCriteria, 0, 100, null);
		assertEquals(1, caseIndexDtos1.size());
		assertEquals(case1.getUuid(), caseIndexDtos1.get(0).getUuid());

		caseCriteria.setPersonLike("National");
		List<CaseIndexDto> caseIndexDtosNational = getCaseFacade().getIndexList(caseCriteria, 0, 100, null);
		assertEquals(2, caseIndexDtosNational.size());

		caseCriteria.setPersonLike(null);
		List<CaseIndexDto> caseIndexDtosAll = getCaseFacade().getIndexList(caseCriteria, 0, 100, null);
		assertEquals(3, caseIndexDtosAll.size());
	}

	@Test
	public void testArchiveAllArchivableCases() {

		PersonReferenceDto person = creator.createPerson("Walter", "Schuster").toReference();

		// One archived case
		CaseDataDto case1 = creator.createCase(surveillanceSupervisor.toReference(), person, rdcf);

		CaseFacadeEjb.CaseFacadeEjbLocal cut = getBean(CaseFacadeEjb.CaseFacadeEjbLocal.class);
		cut.archive(case1.getUuid(), null);
		assertTrue(cut.isArchived(case1.getUuid()));

		// One other case
		CaseDataDto case2 = creator.createCase(surveillanceSupervisor.toReference(), person, rdcf);
		assertFalse(cut.isArchived(case2.getUuid()));

		// Case of "today" shouldn't be archived
		cut.archiveAllArchivableCases(70, LocalDate.now().plusDays(69));
		assertTrue(cut.isArchived(case1.getUuid()));
		assertFalse(cut.isArchived(case2.getUuid()));

		// Case of "yesterday" should be archived
		cut.archiveAllArchivableCases(70, LocalDate.now().plusDays(71));
		assertTrue(cut.isArchived(case1.getUuid()));
		assertTrue(cut.isArchived(case2.getUuid()));
	}

	@Test
	public void testArchiveAndDearchiveCase() {
		PersonDto cazePerson = creator.createPerson("Case", "Person");
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			cazePerson.toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		Date testStartDate = new Date();

		// getAllActiveCases and getAllUuids should return length 1
		assertEquals(1, getCaseFacade().getAllAfter(null).size());
		assertEquals(1, getCaseFacade().getAllActiveUuids().size());

		getCaseFacade().archive(caze.getUuid(), null);

		// getAllActiveCases and getAllUuids should return length 0
		assertEquals(0, getCaseFacade().getAllAfter(null).size());
		assertEquals(0, getCaseFacade().getAllActiveUuids().size());

		// getArchivedUuidsSince should return length 1
		assertEquals(1, getCaseFacade().getArchivedUuidsSince(testStartDate).size());

		getCaseFacade().dearchive(Collections.singletonList(caze.getUuid()), null);

		// getAllActiveCases and getAllUuids should return length 1
		assertEquals(1, getCaseFacade().getAllAfter(null).size());
		assertEquals(1, getCaseFacade().getAllActiveUuids().size());

		// getArchivedUuidsSince should return length 0
		assertEquals(0, getCaseFacade().getArchivedUuidsSince(testStartDate).size());
	}

	@Test
	public void testGetCaseSelectionListWithArchivedCases() {
		PersonDto personDto = creator.createPerson("John", "Doe");

		CaseDataDto case1 = creator.createCase(surveillanceSupervisor.toReference(), personDto.toReference(), rdcf);
		CaseDataDto case2 = creator.createCase(surveillanceSupervisor.toReference(), personDto.toReference(), rdcf);

		CaseCriteria caseCriteria = new CaseCriteria();
		caseCriteria.setSourceCaseInfoLike("John");

		List<CaseSelectionDto> caseSelectionDtos = getCaseFacade().getCaseSelectionList(caseCriteria);
		assertEquals(2, caseSelectionDtos.size());
		List<String> caseUuids = caseSelectionDtos.stream().map(c -> c.getUuid()).collect(Collectors.toList());
		assertTrue(caseUuids.contains(case1.getUuid()));
		assertTrue(caseUuids.contains(case2.getUuid()));

		getCaseFacade().archive(case1.getUuid(), null);
		caseSelectionDtos = getCaseFacade().getCaseSelectionList(caseCriteria);
		assertEquals(1, caseSelectionDtos.size());
		caseUuids = caseSelectionDtos.stream().map(c -> c.getUuid()).collect(Collectors.toList());
		assertFalse(caseUuids.contains(case1.getUuid()));
		assertTrue(caseUuids.contains(case2.getUuid()));
	}

	@Test
	public void testDuplicatesWithPathogenTest() {
		PersonDto personDto = creator.createPerson();

		CaseDataDto covidCase = creator.createCase(
			nationalUser.toReference(),
			personDto.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.CONFIRMED,
			InvestigationStatus.DONE,
			new Date(),
			rdcf);
		SampleDto sampleDto =
			creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		PathogenTestDto pathogenTestDto = creator.createPathogenTest(
			sampleDto.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.ANTHRAX,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.POSITIVE,
			"",
			true);

		covidCase.setDisease(Disease.ANTHRAX);
		CaseDataDto anthraxCase = getCaseFacade().cloneCase(covidCase);

		List<CaseDataDto> duplicatedCases = getCaseFacade().getDuplicatesWithPathogenTest(covidCase.getPerson(), pathogenTestDto);
		assertEquals(1, duplicatedCases.size());
		assertEquals(anthraxCase.getUuid(), duplicatedCases.get(0).getUuid());
	}

	@Test
	public void testCloneCaseWithNewDiseaseCopiesOnlySamplesAndPathogenTestsOfNewDisease() {

		PersonDto personDto = creator.createPerson();
		CaseDataDto covidCase = creator.createCase(
			nationalUser.toReference(),
			personDto.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.CONFIRMED,
			InvestigationStatus.DONE,
			new Date(),
			rdcf);

		// sample 1: CORONAVIRUS negative + ANTHRAX positive -> copied, with the ANTHRAX test only
		SampleDto mixedSample =
			creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		creator.createPathogenTest(
			mixedSample.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.CORONAVIRUS,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.NEGATIVE,
			"",
			true);
		PathogenTestDto anthraxTest = creator.createPathogenTest(
			mixedSample.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.ANTHRAX,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.POSITIVE,
			"",
			true);

		// sample 2: CORONAVIRUS only -> not copied
		SampleDto covidOnlySample =
			creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.NASAL_SWAB, rdcf.facility);
		creator.createPathogenTest(
			covidOnlySample.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.CORONAVIRUS,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.POSITIVE,
			"",
			true);

		// sample 3: only a deleted ANTHRAX test -> not copied
		SampleDto deletedTestSample =
			creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.SERA, rdcf.facility);
		PathogenTestDto deletedAnthraxTest = creator.createPathogenTest(
			deletedTestSample.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.ANTHRAX,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.POSITIVE,
			"",
			true);
		getPathogenTestFacade().deletePathogenTest(deletedAnthraxTest.getUuid(), new DeletionDetails(DeletionReason.OTHER_REASON, "test"));

		// same preparation as PathogenTestController.showCaseCloningWithNewDiseaseDialog
		CaseDataDto caseToClone = getCaseFacade().getCaseDataByUuid(covidCase.getUuid());
		caseToClone.setDisease(Disease.ANTHRAX);
		caseToClone.setCaseClassification(CaseClassification.NOT_CLASSIFIED);
		caseToClone.setEpidNumber(null);
		CaseDataDto anthraxCase = getCaseFacade().cloneCase(caseToClone);

		assertNotEquals(covidCase.getUuid(), anthraxCase.getUuid());
		assertEquals(Disease.ANTHRAX, anthraxCase.getDisease());
		assertEquals(covidCase.getPerson(), anthraxCase.getPerson());

		// the new case gets a copy of sample 1 with the ANTHRAX test only
		List<SampleDto> newCaseSamples = getSampleFacade().getByCaseUuids(Collections.singletonList(anthraxCase.getUuid()));
		assertEquals(1, newCaseSamples.size());
		SampleDto copiedSample = newCaseSamples.get(0);
		assertNotEquals(mixedSample.getUuid(), copiedSample.getUuid());
		assertEquals(SampleMaterial.BLOOD, copiedSample.getSampleMaterial());

		List<PathogenTestDto> copiedTests = getPathogenTestFacade().getAllBySample(copiedSample.toReference());
		assertEquals(1, copiedTests.size());
		assertNotEquals(anthraxTest.getUuid(), copiedTests.get(0).getUuid());
		assertEquals(Disease.ANTHRAX, copiedTests.get(0).getTestedDisease());
		assertEquals(PathogenTestResultType.POSITIVE, copiedTests.get(0).getTestResult());

		// the original case keeps all its samples and tests unchanged
		List<SampleDto> originalSamples = getSampleFacade().getByCaseUuids(Collections.singletonList(covidCase.getUuid()));
		assertEquals(3, originalSamples.size());
		assertEquals(2, getPathogenTestFacade().getAllBySample(mixedSample.toReference()).size());
		assertEquals(1, getPathogenTestFacade().getAllBySample(covidOnlySample.toReference()).size());
		assertEquals(Disease.CORONAVIRUS, getCaseFacade().getCaseDataByUuid(covidCase.getUuid()).getDisease());
	}

	@Test
	public void testCloneCaseWithNewDiseaseWithoutMatchingTestsCopiesNoSamples() {

		PersonDto personDto = creator.createPerson();
		CaseDataDto covidCase = creator.createCase(
			nationalUser.toReference(),
			personDto.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.CONFIRMED,
			InvestigationStatus.DONE,
			new Date(),
			rdcf);
		SampleDto covidSample =
			creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.BLOOD, rdcf.facility);
		creator.createPathogenTest(
			covidSample.toReference(),
			PathogenTestType.PCR_RT_PCR,
			Disease.CORONAVIRUS,
			new Date(),
			rdcf.facility,
			nationalUser.toReference(),
			PathogenTestResultType.POSITIVE,
			"",
			true);
		// a sample without any pathogen test is not copied either
		creator.createSample(covidCase.toReference(), new Date(), new Date(), nationalUser.toReference(), SampleMaterial.SERA, rdcf.facility);

		CaseDataDto caseToClone = getCaseFacade().getCaseDataByUuid(covidCase.getUuid());
		caseToClone.setDisease(Disease.DENGUE);
		CaseDataDto dengueCase = getCaseFacade().cloneCase(caseToClone);

		assertEquals(Disease.DENGUE, dengueCase.getDisease());
		assertEquals(0L, getSampleFacade().count(new SampleCriteria().caze(dengueCase.toReference())));
		assertEquals(2, getSampleFacade().getByCaseUuids(Collections.singletonList(covidCase.getUuid())).size());
	}

	@Test
	public void testBulkUpdateBulkEditDiseaseVariant() {
		CaseDataDto case1 =
			creator.createCase(surveillanceSupervisor.toReference(), creator.createPerson().toReference(), rdcf, c -> c.setDisease(Disease.ANTHRAX));
		CaseDataDto case2 =
			creator.createCase(surveillanceSupervisor.toReference(), creator.createPerson().toReference(), rdcf, c -> c.setDisease(Disease.ANTHRAX));

		DiseaseVariant diseaseVariant = creator.createDiseaseVariant("BF.1.2", Disease.CORONAVIRUS);
		Mockito
			.when(
				MockProducer.getCustomizableEnumFacadeForConverter()
					.getEnumValue(CustomizableEnumType.DISEASE_VARIANT, Disease.CORONAVIRUS, diseaseVariant.getValue()))
			.thenReturn(diseaseVariant);

		CaseBulkEditData bulkEditData = new CaseBulkEditData();
		bulkEditData.setDisease(Disease.CORONAVIRUS);
		bulkEditData.setDiseaseVariant(diseaseVariant);
		bulkEditData.setDiseaseVariantDetails("test variant details");

		getCaseFacade().saveBulkCase(Arrays.asList(case1.getUuid(), case2.getUuid()), bulkEditData, true, true, false, false, false, false);

		case1 = getCaseFacade().getCaseDataByUuid(case1.getUuid());
		assertThat(case1.getDisease(), is(Disease.CORONAVIRUS));
		assertThat(case1.getDiseaseVariant(), is(diseaseVariant));
		assertThat(case1.getDiseaseVariantDetails(), is("test variant details"));

		case2 = getCaseFacade().getCaseDataByUuid(case2.getUuid());
		assertThat(case2.getDisease(), is(Disease.CORONAVIRUS));
		assertThat(case2.getDiseaseVariant(), is(diseaseVariant));
		assertThat(case2.getDiseaseVariantDetails(), is("test variant details"));

		// unset variant
		bulkEditData.setDiseaseVariant(null);
		getCaseFacade().saveBulkCase(Collections.singletonList(case1.getUuid()), bulkEditData, true, true, false, false, false, false);
		case1 = getCaseFacade().getCaseDataByUuid(case1.getUuid());
		assertThat(case1.getDisease(), is(Disease.CORONAVIRUS));
		assertThat(case1.getDiseaseVariant(), is(nullValue()));
		assertThat(case1.getDiseaseVariantDetails(), is(nullValue()));
	}

	@Test
	public void testBulkUpdateBulkEditDiseaseClearVariantOfChangedDisease() {
		DiseaseVariant diseaseVariant = creator.createDiseaseVariant("BF.1.2", Disease.CORONAVIRUS);
		Mockito
			.when(
				MockProducer.getCustomizableEnumFacadeForConverter()
					.getEnumValue(CustomizableEnumType.DISEASE_VARIANT, Disease.CORONAVIRUS, diseaseVariant.getValue()))
			.thenReturn(diseaseVariant);
		CaseDataDto caze = creator.createCase(surveillanceSupervisor.toReference(), creator.createPerson().toReference(), rdcf, c -> {
			c.setDisease(Disease.CORONAVIRUS);
			c.setDiseaseVariant(diseaseVariant);
			c.setDiseaseVariantDetails("Variant details");
		});

		CaseBulkEditData bulkEditData = new CaseBulkEditData();
		bulkEditData.setDisease(Disease.ANTHRAX);

		getCaseFacade().saveBulkCase(Collections.singletonList(caze.getUuid()), bulkEditData, true, false, false, false, false, false);
		caze = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertThat(caze.getDisease(), is(Disease.ANTHRAX));
		assertThat(caze.getDiseaseVariant(), is(nullValue()));
		assertThat(caze.getDiseaseVariantDetails(), is(nullValue()));
	}

	@Test
	public void testLabResultsFieldsRoundTrip() {
		// Guards the hand-written CaseFacadeEjb mapper for the lab-results tab header fields (#13948).
		CaseDataDto caze = creator.createCase(
			surveillanceSupervisor.toReference(),
			creator.createPerson("Lab", "Case").toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		// Truncate to day granularity so the round-trip assertion is not brittle to sub-second precision
		// differences in DB/JPA timestamp handling.
		Date dateOther = DateHelper.getStartOfDay(new Date());
		caze.setDateOther(dateOther);
		caze.setDateOtherDetails("Sampling visit");
		caze.setExternalComments("Lab sent confirmation");
		getCaseFacade().save(caze);

		CaseDataDto reloaded = getCaseFacade().getCaseDataByUuid(caze.getUuid());
		assertEquals(dateOther, reloaded.getDateOther());
		assertEquals("Sampling visit", reloaded.getDateOtherDetails());
		assertEquals("Lab sent confirmation", reloaded.getExternalComments());
	}

	@Test
	public void testFilterCasesByTestResultAndSerogroup() {
		// Case A: a POSITIVE sample whose pathogen test has serotype "Serogroup B".
		CaseDataDto caseA = creator.createCase(
			surveillanceSupervisor.toReference(),
			creator.createPerson("Filter", "CaseA").toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		SampleDto sampleA = creator.createSample(
			caseA.toReference(),
			surveillanceSupervisor.toReference(),
			rdcf.facility,
			s -> s.setPathogenTestResult(PathogenTestResultType.POSITIVE));
		creator.createPathogenTest(sampleA.toReference(), surveillanceSupervisor.toReference(), t -> {
			t.setTestedDisease(Disease.EVD);
			t.setLab(rdcf.facility);
			t.setSerotypeText("Serogroup B");
		});

		// Case B: a NEGATIVE sample whose pathogen test has serotype "Type A".
		CaseDataDto caseB = creator.createCase(
			surveillanceSupervisor.toReference(),
			creator.createPerson("Filter", "CaseB").toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		SampleDto sampleB = creator.createSample(
			caseB.toReference(),
			surveillanceSupervisor.toReference(),
			rdcf.facility,
			s -> s.setPathogenTestResult(PathogenTestResultType.NEGATIVE));
		creator.createPathogenTest(sampleB.toReference(), surveillanceSupervisor.toReference(), t -> {
			t.setTestedDisease(Disease.EVD);
			t.setLab(rdcf.facility);
			t.setSerotypeText("Type A");
		});

		// Test-result filter narrows to the matching case only.
		List<CaseIndexDto> positives =
			getCaseFacade().getIndexList(new CaseCriteria().pathogenTestResult(PathogenTestResultType.POSITIVE), 0, 100, null);
		assertEquals(1, positives.size());
		assertEquals(caseA.getUuid(), positives.get(0).getUuid());

		// Serogroup filter is case-insensitive and partial (matches "Serogroup B" via "serogroup").
		List<CaseIndexDto> serogroupMatches = getCaseFacade().getIndexList(new CaseCriteria().serogroup("serogroup"), 0, 100, null);
		assertEquals(1, serogroupMatches.size());
		assertEquals(caseA.getUuid(), serogroupMatches.get(0).getUuid());

		List<CaseIndexDto> typeAMatches = getCaseFacade().getIndexList(new CaseCriteria().serogroup("type a"), 0, 100, null);
		assertEquals(1, typeAMatches.size());
		assertEquals(caseB.getUuid(), typeAMatches.get(0).getUuid());

		// Mismatched combination returns nothing.
		assertEquals(
			0,
			getCaseFacade().getIndexList(new CaseCriteria().pathogenTestResult(PathogenTestResultType.POSITIVE).serogroup("type a"), 0, 100, null)
				.size());

		// Case C: the result and the serotype live on DIFFERENT samples. The two filters are independent
		// EXISTS subqueries (result on any sample, serogroup on any sample's test), so a case matches when
		// each condition is satisfied by a different sample. This documents that intended cross-sample
		// semantics.
		CaseDataDto caseC = creator.createCase(
			surveillanceSupervisor.toReference(),
			creator.createPerson("Filter", "CaseC").toReference(),
			Disease.EVD,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		creator.createSample(
			caseC.toReference(),
			surveillanceSupervisor.toReference(),
			rdcf.facility,
			s -> s.setPathogenTestResult(PathogenTestResultType.POSITIVE));
		SampleDto caseCSecondSample = creator.createSample(
			caseC.toReference(),
			surveillanceSupervisor.toReference(),
			rdcf.facility,
			s -> s.setPathogenTestResult(PathogenTestResultType.NEGATIVE));
		creator.createPathogenTest(caseCSecondSample.toReference(), surveillanceSupervisor.toReference(), t -> {
			t.setTestedDisease(Disease.EVD);
			t.setLab(rdcf.facility);
			t.setSerotypeText("Cross C");
		});

		List<CaseIndexDto> crossSampleMatches =
			getCaseFacade().getIndexList(new CaseCriteria().pathogenTestResult(PathogenTestResultType.POSITIVE).serogroup("cross c"), 0, 100, null);
		assertEquals(1, crossSampleMatches.size());
		assertEquals(caseC.getUuid(), crossSampleMatches.get(0).getUuid());
	}

	@Test
	public void testFilterByHasDoctorDeclaration() {
		PersonDto personDto = creator.createPerson("Case", "Person", Sex.MALE, 1980, 1, 1);
		CaseDataDto caseWithDoctorDeclaration = creator.createCase(
			surveillanceOfficer.toReference(),
			personDto.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		SurveillanceReportDto doctorDeclaration =
			SurveillanceReportDto.build(caseWithDoctorDeclaration.toReference(), surveillanceOfficer.toReference());
		doctorDeclaration.setReportingType(ReportingType.DOCTOR);
		doctorDeclaration.setReportDate(new Date());
		getSurveillanceReportFacade().save(doctorDeclaration);

		final CaseCriteria criteriaWithDoctorDeclaration = new CaseCriteria();
		criteriaWithDoctorDeclaration.setHasDoctorDeclaration(Boolean.TRUE);
		List<CaseIndexDto> casesWithDoctorDeclaration = getCaseFacade().getIndexList(criteriaWithDoctorDeclaration, 0, 100, null);
		assertThat(casesWithDoctorDeclaration, hasSize(1));
		assertEquals(caseWithDoctorDeclaration.getUuid(), casesWithDoctorDeclaration.get(0).getUuid());
	}

	@Test
	public void testFilterByWithoutDoctorDeclaration() {
		// Create a case without doctor declaration
		PersonDto personDto1 = creator.createPerson("Case", "Person1", Sex.MALE, 1980, 1, 1);
		CaseDataDto caseWithoutDoctorDeclaration = creator.createCase(
			surveillanceOfficer.toReference(),
			personDto1.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);

		// Create a case with doctor declaration
		PersonDto personDto2 = creator.createPerson("Case", "Person2", Sex.FEMALE, 1990, 1, 1);
		CaseDataDto caseWithDoctorDeclaration = creator.createCase(
			surveillanceOfficer.toReference(),
			personDto2.toReference(),
			Disease.CORONAVIRUS,
			CaseClassification.PROBABLE,
			InvestigationStatus.PENDING,
			new Date(),
			rdcf);
		SurveillanceReportDto doctorDeclaration =
			SurveillanceReportDto.build(caseWithDoctorDeclaration.toReference(), surveillanceOfficer.toReference());
		doctorDeclaration.setReportingType(ReportingType.DOCTOR);
		doctorDeclaration.setReportDate(new Date());
		getSurveillanceReportFacade().save(doctorDeclaration);

		// Test filter for cases WITHOUT doctor declaration
		final CaseCriteria criteriaWithoutDoctorDeclaration = new CaseCriteria();
		criteriaWithoutDoctorDeclaration.setWithoutDoctorDeclaration(Boolean.TRUE);
		List<CaseIndexDto> casesWithoutDoctorDeclaration = getCaseFacade().getIndexList(criteriaWithoutDoctorDeclaration, 0, 100, null);
		assertThat(casesWithoutDoctorDeclaration, hasSize(1));
		assertEquals(caseWithoutDoctorDeclaration.getUuid(), casesWithoutDoctorDeclaration.get(0).getUuid());

		// Verify that the case WITH doctor declaration is not in the results
		assertThat(
			casesWithoutDoctorDeclaration.stream().map(CaseIndexDto::getUuid).collect(Collectors.toList()),
			not(contains(caseWithDoctorDeclaration.getUuid())));
	}

	private CaseDataDto buildNewCase(Disease disease, CaseClassification classification) {
		loginWith(nationalUser);
		CaseDataDto caze = CaseDataDto.build(creator.createPerson().toReference(), disease);
		caze.setReportDate(new Date());
		caze.setReportingUser(nationalUser.toReference());
		caze.getSymptoms().setOnsetDate(new Date());
		caze.setCaseClassification(classification);
		caze.setResponsibleRegion(rdcf.region);
		caze.setResponsibleDistrict(rdcf.district);
		caze.setResponsibleCommunity(rdcf.community);
		caze.setFacilityType(getFacilityFacade().getByUuid(rdcf.facility.getUuid()).getType());
		caze.setHealthFacility(rdcf.facility);
		return caze;
	}

	@Test
	public void testSaveFromExternalMessageKeepsGonococcalClassification() {
		CaseDataDto probable = getCaseFacade().saveFromExternalMessage(buildNewCase(Disease.GONOCOCCAL_INFECTION, CaseClassification.PROBABLE));
		assertEquals(CaseClassification.PROBABLE, getCaseFacade().getCaseDataByUuid(probable.getUuid()).getCaseClassification());

		CaseDataDto notClassified =
			getCaseFacade().saveFromExternalMessage(buildNewCase(Disease.GONOCOCCAL_INFECTION, CaseClassification.NOT_CLASSIFIED));
		CaseDataDto storedNotClassified = getCaseFacade().getCaseDataByUuid(notClassified.getUuid());
		assertEquals(CaseClassification.NOT_CLASSIFIED, storedNotClassified.getCaseClassification());
		assertNull(storedNotClassified.getClassificationDate());
		assertNull(storedNotClassified.getClassificationUser());
	}

	@Test
	public void testSaveFromExternalMessageOnExistingGonococcalCaseBehavesLikePlainSave() {
		CaseDataDto viaExternalMessage = getCaseFacade().save(buildNewCase(Disease.GONOCOCCAL_INFECTION, CaseClassification.NOT_CLASSIFIED));
		CaseDataDto viaPlainSave = getCaseFacade().save(buildNewCase(Disease.GONOCOCCAL_INFECTION, CaseClassification.NOT_CLASSIFIED));

		viaExternalMessage.setCaseClassification(CaseClassification.NO_CASE);
		viaPlainSave.setCaseClassification(CaseClassification.NO_CASE);
		getCaseFacade().saveFromExternalMessage(viaExternalMessage);
		getCaseFacade().save(viaPlainSave);

		assertEquals(CaseClassification.NO_CASE, getCaseFacade().getCaseDataByUuid(viaExternalMessage.getUuid()).getCaseClassification());
		assertEquals(
			getCaseFacade().getCaseDataByUuid(viaPlainSave.getUuid()).getCaseClassification(),
			getCaseFacade().getCaseDataByUuid(viaExternalMessage.getUuid()).getCaseClassification());
	}

	@Test
	public void testSaveForcesConfirmedOnNewGonococcalCase() {
		CaseDataDto saved = getCaseFacade().save(buildNewCase(Disease.GONOCOCCAL_INFECTION, CaseClassification.PROBABLE));
		assertEquals(CaseClassification.CONFIRMED, getCaseFacade().getCaseDataByUuid(saved.getUuid()).getCaseClassification());
	}

	@Test
	public void testSaveFromExternalMessageKeepsRsvDefault() {
		CaseDataDto saved =
			getCaseFacade().saveFromExternalMessage(buildNewCase(Disease.RESPIRATORY_SYNCYTIAL_VIRUS, CaseClassification.NOT_CLASSIFIED));
		assertEquals(CaseClassification.CONFIRMED, getCaseFacade().getCaseDataByUuid(saved.getUuid()).getCaseClassification());
	}

	private static final String AB = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz ";
	private static final SecureRandom rnd = new SecureRandom();

	private String randomString(int len) {
		StringBuilder sb = new StringBuilder(len);
		for (int i = 0; i < len; i++)
			sb.append(AB.charAt(rnd.nextInt(AB.length())));
		return sb.toString();
	}
}
