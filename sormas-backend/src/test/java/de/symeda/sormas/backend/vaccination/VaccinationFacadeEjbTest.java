package de.symeda.sormas.backend.vaccination;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.clinicalcourse.HealthConditionsDto;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.immunization.ImmunizationDto;
import de.symeda.sormas.api.immunization.ImmunizationManagementStatus;
import de.symeda.sormas.api.immunization.ImmunizationReferenceDto;
import de.symeda.sormas.api.immunization.ImmunizationStatus;
import de.symeda.sormas.api.immunization.MeansOfImmunization;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.UtilDate;
import de.symeda.sormas.api.vaccination.VaccinationCriteria;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.api.vaccination.VaccinationListEntryDto;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.TestDataCreator;

public class VaccinationFacadeEjbTest extends AbstractBeanTest {

	private TestDataCreator.RDCF rdcf;
	private UserDto nationalUser;

	@Override
	public void init() {
		super.init();
		nationalUser = useNationalUserLogin();
		rdcf = creator.createRDCF("Region 1", "District 1", "Community 1", "Facility 1", "Point of entry 1");
	}

	@Test
	public void testSave() {

		PersonDto person = creator.createPerson("John", "Doe");
		ImmunizationDto immunizationDto = creator.createImmunization(
			Disease.CORONAVIRUS,
			person.toReference(),
			nationalUser.toReference(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf);

		HealthConditionsDto healthConditions = new HealthConditionsDto();
		healthConditions.setOtherConditions("PEBMAC");

		VaccinationDto vaccinationDto = creator.createVaccination(
			nationalUser.toReference(),
			new ImmunizationReferenceDto(immunizationDto.getUuid(), immunizationDto.buildCaption(), immunizationDto.getExternalId()),
			healthConditions);

		Vaccination actualVaccination = getVaccinationService().getByUuid(vaccinationDto.getUuid());
		assertThat(actualVaccination.getUuid(), equalTo(vaccinationDto.getUuid()));
		assertThat(vaccinationDto.getHealthConditions().getOtherConditions(), equalTo("PEBMAC"));

		ImmunizationDto actualImmunization = getImmunizationFacade().getByUuid(immunizationDto.getUuid());
		assertThat(actualImmunization.getVaccinations(), hasSize(1));
		assertThat(actualImmunization.getVaccinations().get(0).getUuid(), equalTo(vaccinationDto.getUuid()));
	}

	@Test
	public void testCreate() {

		PersonDto person1 = creator.createPerson("John", "Doe");
		PersonDto person2 = creator.createPerson("Jane", "Doe");
		Disease disease1 = Disease.CORONAVIRUS;
		Disease disease2 = Disease.CHOLERA;

		// Immunization association case 1 covered
		VaccinationDto vaccination11 = VaccinationDto.build(nationalUser.toReference());
		vaccination11 = getVaccinationFacade().createWithImmunization(vaccination11, rdcf.region, rdcf.district, person1.toReference(), disease1);
		ImmunizationReferenceDto immunization11 = vaccination11.getImmunization();
		assertNotNull(immunization11);

		VaccinationDto vaccination12 = VaccinationDto.build(nationalUser.toReference());
		vaccination12 = getVaccinationFacade().createWithImmunization(vaccination12, rdcf.region, rdcf.district, person1.toReference(), disease1);
		ImmunizationReferenceDto immunization12 = vaccination12.getImmunization();
		assertEquals(immunization11, immunization12);

		VaccinationDto vaccination13 = VaccinationDto.build(nationalUser.toReference());
		vaccination13 = getVaccinationFacade().createWithImmunization(vaccination13, rdcf.region, rdcf.district, person1.toReference(), disease2);
		ImmunizationReferenceDto immunization13 = vaccination13.getImmunization();
		assertNotEquals(immunization11, immunization13);

		VaccinationDto vaccination21 = VaccinationDto.build(nationalUser.toReference());
		vaccination21 = getVaccinationFacade().createWithImmunization(vaccination21, rdcf.region, rdcf.district, person2.toReference(), disease1);
		ImmunizationReferenceDto immunization21 = vaccination21.getImmunization();
		assertNotEquals(immunization11, immunization21);

		VaccinationDto vaccination22 = VaccinationDto.build(nationalUser.toReference());
		vaccination22 = getVaccinationFacade().createWithImmunization(vaccination22, rdcf.region, rdcf.district, person2.toReference(), disease2);
		ImmunizationReferenceDto immunization22 = vaccination22.getImmunization();
		assertNotEquals(immunization21, immunization22);

		// Test correct association based on dates
		PersonDto person3 = creator.createPerson("James", "Doe");
		Date referenceDate = new Date();
		ImmunizationDto immunizationStartEnd = creator.createImmunization(disease1, person3.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setStartDate(DateHelper.subtractDays(referenceDate, 400));
			i.setEndDate(DateHelper.subtractDays(referenceDate, 380));
		});
		ImmunizationDto immunizationStart = creator.createImmunization(disease1, person3.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setStartDate(DateHelper.subtractDays(referenceDate, 420));
		});
		creator.createImmunization(disease1, person3.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setEndDate(DateHelper.subtractDays(referenceDate, 390));
		});
		ImmunizationDto immunizationReport = creator.createImmunization(disease1, person3.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunizationReport2 = creator.createImmunization(disease2, person3.toReference(), nationalUser.toReference(), rdcf);

		// Immunization association case 2 covered
		VaccinationDto vaccination31 = VaccinationDto.build(nationalUser.toReference());
		vaccination31.setVaccinationDate(DateHelper.subtractDays(referenceDate, 390));
		vaccination31 = getVaccinationFacade().createWithImmunization(vaccination31, rdcf.region, rdcf.district, person3.toReference(), disease1);
		assertEquals(vaccination31.getImmunization(), immunizationStartEnd.toReference());

		// Immunization association case 3 covered
		VaccinationDto vaccination32 = VaccinationDto.build(nationalUser.toReference());
		vaccination32.setVaccinationDate(DateHelper.subtractDays(referenceDate, 415));
		vaccination32 = getVaccinationFacade().createWithImmunization(vaccination32, rdcf.region, rdcf.district, person3.toReference(), disease1);
		assertEquals(vaccination32.getImmunization(), immunizationStart.toReference());

		// Immunization association case 3 covered
		VaccinationDto vaccination33 = VaccinationDto.build(nationalUser.toReference());
		vaccination33.setVaccinationDate(DateHelper.subtractDays(referenceDate, 0));
		vaccination33 = getVaccinationFacade().createWithImmunization(vaccination33, rdcf.region, rdcf.district, person3.toReference(), disease1);
		assertEquals(vaccination33.getImmunization(), immunizationStartEnd.toReference());

		// Immunization association case 4 covered
		VaccinationDto vaccination34 = VaccinationDto.build(nationalUser.toReference());
		vaccination34.setVaccinationDate(DateHelper.subtractDays(referenceDate, 100));
		vaccination34 = getVaccinationFacade().createWithImmunization(vaccination34, rdcf.region, rdcf.district, person3.toReference(), disease2);
		assertEquals(vaccination34.getImmunization(), immunizationReport2.toReference());

		// Immunization association case 4 covered
		VaccinationDto vaccination35 = VaccinationDto.build(nationalUser.toReference());
		vaccination35 = getVaccinationFacade().createWithImmunization(vaccination35, rdcf.region, rdcf.district, person3.toReference(), disease1);
		assertThat(vaccination35.getImmunization(), anyOf(is(immunizationReport.toReference()), is(immunizationReport2.toReference())));

		// Ignore immunizations with a means of immunization that does not include vaccination
		PersonDto person4 = creator.createPerson("Johanna", "Doe");
		ImmunizationDto recoveryImmunization = creator.createImmunization(
			disease1,
			person4.toReference(),
			nationalUser.toReference(),
			rdcf,
			i -> i.setMeansOfImmunization(MeansOfImmunization.RECOVERY));
		VaccinationDto vaccination41 = VaccinationDto.build(nationalUser.toReference());
		vaccination41 = getVaccinationFacade().createWithImmunization(vaccination41, rdcf.region, rdcf.district, person4.toReference(), disease1);
		assertNotEquals(vaccination41.getImmunization(), recoveryImmunization.toReference());
	}

	@Test
	public void testCreateAssociatesByValidityPeriodWithoutStartAndEndDate() {

		Disease disease = Disease.CORONAVIRUS;
		Date referenceDate = new Date();

		// Immunization association case 2: vaccination date within the validity period
		PersonDto person1 = creator.createPerson("James", "Doe");
		ImmunizationDto immunizationOld = creator.createImmunization(disease, person1.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setValidFrom(DateHelper.subtractDays(referenceDate, 400));
			i.setValidUntil(DateHelper.subtractDays(referenceDate, 380));
		});
		ImmunizationDto immunizationRecent = creator.createImmunization(disease, person1.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setValidFrom(DateHelper.subtractDays(referenceDate, 100));
			i.setValidUntil(DateHelper.subtractDays(referenceDate, 50));
		});

		VaccinationDto vaccination11 = VaccinationDto.build(nationalUser.toReference());
		vaccination11.setVaccinationDate(DateHelper.subtractDays(referenceDate, 390));
		vaccination11 = getVaccinationFacade().createWithImmunization(vaccination11, rdcf.region, rdcf.district, person1.toReference(), disease);
		assertEquals(immunizationOld.toReference(), vaccination11.getImmunization());

		VaccinationDto vaccination12 = VaccinationDto.build(nationalUser.toReference());
		vaccination12.setVaccinationDate(DateHelper.subtractDays(referenceDate, 75));
		vaccination12 = getVaccinationFacade().createWithImmunization(vaccination12, rdcf.region, rdcf.district, person1.toReference(), disease);
		assertEquals(immunizationRecent.toReference(), vaccination12.getImmunization());

		// Legacy immunizations keep using start and end date, even if a validity period is set
		PersonDto person2 = creator.createPerson("Jane", "Doe");
		creator.createImmunization(disease, person2.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setStartDate(DateHelper.subtractDays(referenceDate, 400));
			i.setEndDate(DateHelper.subtractDays(referenceDate, 380));
			i.setValidFrom(DateHelper.subtractDays(referenceDate, 100));
			i.setValidUntil(DateHelper.subtractDays(referenceDate, 50));
		});
		ImmunizationDto immunizationValidity = creator.createImmunization(disease, person2.toReference(), nationalUser.toReference(), rdcf, i -> {
			i.setValidFrom(DateHelper.subtractDays(referenceDate, 200));
			i.setValidUntil(DateHelper.subtractDays(referenceDate, 150));
		});

		// Case 3: nearest period end is valid until -150 (legacy end -380 is further away)
		VaccinationDto vaccination21 = VaccinationDto.build(nationalUser.toReference());
		vaccination21.setVaccinationDate(DateHelper.subtractDays(referenceDate, 75));
		vaccination21 = getVaccinationFacade().createWithImmunization(vaccination21, rdcf.region, rdcf.district, person2.toReference(), disease);
		assertEquals(immunizationValidity.toReference(), vaccination21.getImmunization());
	}

	@Test
	public void testGetAllVaccinations() {

		PersonDto person1 = creator.createPerson("John", "Doe");
		PersonDto person2 = creator.createPerson("Jane", "Doe");
		Disease disease1 = Disease.CORONAVIRUS;
		Disease disease2 = Disease.CHOLERA;

		ImmunizationDto immunization11 = creator.createImmunization(disease1, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization12 = creator.createImmunization(disease1, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization13 = creator.createImmunization(disease2, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization21 = creator.createImmunization(disease1, person2.toReference(), nationalUser.toReference(), rdcf);
		creator.createImmunization(disease2, person2.toReference(), nationalUser.toReference(), rdcf);

		VaccinationDto vaccination111 = creator.createVaccination(nationalUser.toReference(), immunization11.toReference());
		VaccinationDto vaccination112 = creator.createVaccination(nationalUser.toReference(), immunization11.toReference());
		VaccinationDto vaccination121 = creator.createVaccination(nationalUser.toReference(), immunization12.toReference());
		VaccinationDto vaccination131 = creator.createVaccination(nationalUser.toReference(), immunization13.toReference());
		VaccinationDto vaccination211 = creator.createVaccination(nationalUser.toReference(), immunization21.toReference());
		VaccinationDto vaccination212 = creator.createVaccination(nationalUser.toReference(), immunization21.toReference());

		List<VaccinationDto> vaccinations = getVaccinationFacade().getAllVaccinations(person1.getUuid(), disease1);
		assertThat(vaccinations, hasSize(3));
		assertThat(vaccinations, contains(vaccination111, vaccination112, vaccination121));
		vaccinations = getVaccinationFacade().getAllVaccinations(person1.getUuid(), disease2);
		assertThat(vaccinations, hasSize(1));
		assertThat(vaccinations, contains(vaccination131));
		vaccinations = getVaccinationFacade().getAllVaccinations(person2.getUuid(), disease1);
		assertThat(vaccinations, hasSize(2));
		assertThat(vaccinations, contains(vaccination211, vaccination212));
		vaccinations = getVaccinationFacade().getAllVaccinations(person2.getUuid(), disease2);
		assertThat(vaccinations, hasSize(0));
	}

	@Test
	public void testGetEntriesList() {

		PersonDto person1 = creator.createPerson("John", "Doe");
		PersonDto person2 = creator.createPerson("Jane", "Doe");
		Disease disease1 = Disease.CORONAVIRUS;
		Disease disease2 = Disease.CHOLERA;

		ImmunizationDto immunization11 = creator.createImmunization(disease1, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization12 = creator.createImmunization(disease1, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization13 = creator.createImmunization(disease2, person1.toReference(), nationalUser.toReference(), rdcf);
		ImmunizationDto immunization21 = creator.createImmunization(disease1, person2.toReference(), nationalUser.toReference(), rdcf);
		creator.createImmunization(disease2, person2.toReference(), nationalUser.toReference(), rdcf);

		VaccinationDto vaccination111 = creator.createVaccination(nationalUser.toReference(), immunization11.toReference());
		VaccinationDto vaccination112 = creator.createVaccination(nationalUser.toReference(), immunization11.toReference());
		VaccinationDto vaccination121 = creator.createVaccination(nationalUser.toReference(), immunization12.toReference());
		VaccinationDto vaccination131 = creator.createVaccination(nationalUser.toReference(), immunization13.toReference());
		VaccinationDto vaccination211 = creator.createVaccination(nationalUser.toReference(), immunization21.toReference());
		VaccinationDto vaccination212 = creator.createVaccination(nationalUser.toReference(), immunization21.toReference());

		List<VaccinationListEntryDto> vaccinations = getVaccinationFacade()
			.getEntriesList(new VaccinationCriteria.Builder(person1.toReference()).withDisease(disease1).build(), null, null, null);
		assertThat(vaccinations, hasSize(3));
		assertThat(
			vaccinations,
			hasItems(
				hasProperty(EntityDto.UUID, is(vaccination111.getUuid())),
				hasProperty(EntityDto.UUID, is(vaccination112.getUuid())),
				hasProperty(EntityDto.UUID, is(vaccination121.getUuid()))));
		vaccinations = getVaccinationFacade()
			.getEntriesList(new VaccinationCriteria.Builder(person1.toReference()).withDisease(disease2).build(), null, null, null);
		assertThat(vaccinations, hasSize(1));
		assertThat(vaccinations, hasItem(hasProperty(EntityDto.UUID, is(vaccination131.getUuid()))));
		vaccinations = getVaccinationFacade()
			.getEntriesList(new VaccinationCriteria.Builder(person2.toReference()).withDisease(disease1).build(), null, null, null);
		assertThat(vaccinations, hasSize(2));
		assertThat(
			vaccinations,
			hasItems(hasProperty(EntityDto.UUID, is(vaccination211.getUuid())), hasProperty(EntityDto.UUID, is(vaccination212.getUuid()))));
		vaccinations = getVaccinationFacade()
			.getEntriesList(new VaccinationCriteria.Builder(person2.toReference()).withDisease(disease2).build(), null, null, null);
		assertThat(vaccinations, hasSize(0));
	}

	@Test
	public void testExistingCaseSaveRecalculatesVaccinationStatusWhenReportDateChanges() {
		Date beforeWindow = DateHelper.subtractDays(new Date(), 10);
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("Case", "VaccinationRecalc");
		CaseDataDto caze = creator.createCase(nationalUser.toReference(), person.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.setReportDate(beforeWindow);
		});
		createVaccinatingImmunization(person, Disease.EVD, matchingDate);

		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(caze.getUuid()).getVaccinationStatus());

		caze = getCaseFacade().getByUuid(caze.getUuid());
		caze.setReportDate(matchingDate);
		caze = getCaseFacade().save(caze);

		assertEquals(VaccinationStatus.VACCINATED, caze.getVaccinationStatus());
	}

	@Test
	public void testExistingContactSaveRecalculatesVaccinationStatusWhenReferenceDatesChange() {
		Date beforeWindow = DateHelper.subtractDays(new Date(), 10);
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("Contact", "VaccinationRecalc");
		ContactDto contact = creator.createContact(nationalUser.toReference(), person.toReference(), Disease.EVD, c -> {
			c.setFirstContactDate(beforeWindow);
			c.setLastContactDate(beforeWindow);
			c.setReportDateTime(beforeWindow);
		});
		createVaccinatingImmunization(person, Disease.EVD, matchingDate);

		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact.getUuid()).getVaccinationStatus());

		contact = getContactFacade().getByUuid(contact.getUuid());
		contact.setFirstContactDate(matchingDate);
		contact.setLastContactDate(matchingDate);
		contact.setReportDateTime(matchingDate);
		contact = getContactFacade().save(contact);

		assertEquals(VaccinationStatus.VACCINATED, contact.getVaccinationStatus());
	}

	@Test
	public void testImmunizationSavePersistsContactVaccinationStatusDetailsDuringBatchRecalculation() {
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("Contact", "VaccinationDetails");
		ContactDto contact = creator.createContact(nationalUser.toReference(), person.toReference(), Disease.EVD, c -> {
			c.setFirstContactDate(matchingDate);
			c.setLastContactDate(matchingDate);
			c.setReportDateTime(matchingDate);
		});

		ImmunizationDto immunization = creator.createImmunization(
			Disease.EVD,
			person.toReference(),
			nationalUser.toReference(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.OTHER,
			ImmunizationManagementStatus.COMPLETED,
			rdcf);
		immunization.setValidFrom(DateHelper.subtractDays(matchingDate, 2));
		immunization.setValidUntil(DateHelper.addDays(matchingDate, 30));
		immunization.setMeansOfImmunizationDetails("Initial other details");
		immunization = getImmunizationFacade().save(immunization);

		contact = getContactFacade().getByUuid(contact.getUuid());
		assertEquals(VaccinationStatus.OTHER, contact.getVaccinationStatus());
		assertEquals("Initial other details", contact.getVaccinationStatusDetails());

		immunization = getImmunizationFacade().getByUuid(immunization.getUuid());
		immunization.setMeansOfImmunizationDetails("Updated other details");
		getImmunizationFacade().save(immunization);

		contact = getContactFacade().getByUuid(contact.getUuid());
		assertEquals(VaccinationStatus.OTHER, contact.getVaccinationStatus());
		assertEquals("Updated other details", contact.getVaccinationStatusDetails());
	}

	@Test
	public void testExistingEventParticipantSaveRecalculatesVaccinationStatusWhenEventChanges() {
		Date beforeWindow = DateHelper.subtractDays(new Date(), 10);
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("EventParticipant", "VaccinationRecalc");
		EventDto nonMatchingEvent = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setStartDate(beforeWindow);
			e.setEndDate(beforeWindow);
		});
		EventDto matchingEvent = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setStartDate(matchingDate);
			e.setEndDate(matchingDate);
		});
		createVaccinatingImmunization(person, Disease.EVD, matchingDate);

		EventParticipantDto eventParticipant = creator.createEventParticipant(nonMatchingEvent.toReference(), person, nationalUser.toReference());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(eventParticipant.getUuid()).getVaccinationStatus());

		eventParticipant = getEventParticipantFacade().getByUuid(eventParticipant.getUuid());
		eventParticipant.setEvent(matchingEvent.toReference());
		eventParticipant = getEventParticipantFacade().save(eventParticipant);

		assertEquals(VaccinationStatus.VACCINATED, eventParticipant.getVaccinationStatus());
	}

	@Test
	public void testImmunizationSavePersistsEventParticipantVaccinationStatusDetailsDuringBatchRecalculation() {
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("EventParticipant", "VaccinationDetails");
		EventDto event = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setStartDate(matchingDate);
			e.setEndDate(matchingDate);
		});
		EventParticipantDto eventParticipant = creator.createEventParticipant(event.toReference(), person, nationalUser.toReference());

		ImmunizationDto immunization = creator.createImmunization(
			Disease.EVD,
			person.toReference(),
			nationalUser.toReference(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.OTHER,
			ImmunizationManagementStatus.COMPLETED,
			rdcf);
		immunization.setValidFrom(DateHelper.subtractDays(matchingDate, 2));
		immunization.setValidUntil(DateHelper.addDays(matchingDate, 30));
		immunization.setMeansOfImmunizationDetails("Initial event participant details");
		immunization = getImmunizationFacade().save(immunization);

		eventParticipant = getEventParticipantFacade().getByUuid(eventParticipant.getUuid());
		assertEquals(VaccinationStatus.OTHER, eventParticipant.getVaccinationStatus());
		assertEquals("Initial event participant details", eventParticipant.getVaccinationStatusDetails());

		immunization = getImmunizationFacade().getByUuid(immunization.getUuid());
		immunization.setMeansOfImmunizationDetails("Updated event participant details");
		getImmunizationFacade().save(immunization);

		eventParticipant = getEventParticipantFacade().getByUuid(eventParticipant.getUuid());
		assertEquals(VaccinationStatus.OTHER, eventParticipant.getVaccinationStatus());
		assertEquals("Updated event participant details", eventParticipant.getVaccinationStatusDetails());
	}

	@Test
	public void testEventSaveRecalculatesParticipantVaccinationStatusWhenDatesChange() {
		Date beforeWindow = DateHelper.subtractDays(new Date(), 10);
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("Event", "VaccinationRecalc");
		createVaccinatingImmunization(person, Disease.EVD, matchingDate);

		EventDto event = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setStartDate(beforeWindow);
			e.setEndDate(beforeWindow);
		});
		EventParticipantDto eventParticipant = creator.createEventParticipant(event.toReference(), person, nationalUser.toReference());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(eventParticipant.getUuid()).getVaccinationStatus());

		event = getEventFacade().getEventByUuid(event.getUuid(), false);
		event.setStartDate(matchingDate);
		event.setEndDate(matchingDate);
		getEventFacade().save(event);

		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(eventParticipant.getUuid()).getVaccinationStatus());
	}

	@Test
	public void testDeleteVaccinationRecalculatesDependentVaccinationStatuses() {
		Date matchingDate = new Date();

		PersonDto person = creator.createPerson("Delete", "Vaccination");
		CaseDataDto caze = creator.createCase(nationalUser.toReference(), person.toReference(), rdcf, c -> {
			c.setDisease(Disease.EVD);
			c.setReportDate(matchingDate);
		});
		ContactDto contact = creator.createContact(nationalUser.toReference(), person.toReference(), Disease.EVD, c -> {
			c.setFirstContactDate(matchingDate);
			c.setLastContactDate(matchingDate);
			c.setReportDateTime(matchingDate);
		});
		EventDto event = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setStartDate(matchingDate);
			e.setEndDate(matchingDate);
		});
		EventParticipantDto eventParticipant = creator.createEventParticipant(event.toReference(), person, nationalUser.toReference());

		ImmunizationDto immunization = createVaccinatingImmunization(person, Disease.EVD, matchingDate);
		immunization.setNumberOfDoses(2);
		immunization = getImmunizationFacade().save(immunization);
		VaccinationDto vaccination1 = creator.createVaccination(nationalUser.toReference(), immunization.toReference());
		creator.createVaccination(nationalUser.toReference(), immunization.toReference());

		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(caze.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getContactFacade().getByUuid(contact.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(eventParticipant.getUuid()).getVaccinationStatus());

		getVaccinationFacade().deleteWithImmunization(vaccination1.getUuid(), new DeletionDetails());

		assertEquals(ImmunizationStatus.PENDING, getImmunizationFacade().getByUuid(immunization.getUuid()).getImmunizationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(caze.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(eventParticipant.getUuid()).getVaccinationStatus());
	}

	// This is currently not executed because modifying immunizations leads to the entity not being attached to the persistence context anymore.
	// This problem does not seem to occur on an actual server. See #6694
	@Test
	public void testUpdateVaccinationStatuses() {
		// This test is known to be flacky, in case of failure, reattempts the test
		try {
			checkVaccinationStatusUpdates();
		} catch (AssertionError | RuntimeException firstFailure) {
			logger.warn("Retrying testUpdateVaccinationStatuses after the first attempt failed", firstFailure);
			try {
				checkVaccinationStatusUpdates();
			} catch (AssertionError | RuntimeException secondFailure) {
				secondFailure.addSuppressed(firstFailure);
				throw secondFailure;
			}
		}
	}

	private void checkVaccinationStatusUpdates() {

		Date today = UtilDate.from(LocalDate.now().atTime(12, 0));
		PersonDto person1 = creator.createPerson("John", "Doe");
		PersonDto person2 = creator.createPerson("Jane", "Doe");

		CaseDataDto case11 = creator.createCase(
			nationalUser.toReference(),
			person1.toReference(),
			rdcf,
			c -> c.getSymptoms().setOnsetDate(DateHelper.subtractDays(today, 10)));
		CaseDataDto case12 = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf);
		CaseDataDto case2 = creator.createCase(nationalUser.toReference(), person1.toReference(), rdcf, c -> c.setDisease(Disease.CORONAVIRUS));
		CaseDataDto case3 = creator.createCase(nationalUser.toReference(), person2.toReference(), rdcf);
		ContactDto contact11 = creator.createContact(
			nationalUser.toReference(),
			person1.toReference(),
			Disease.EVD,
			c -> c.setLastContactDate(DateHelper.subtractDays(today, 10)));
		ContactDto contact12 = creator.createContact(nationalUser.toReference(), person1.toReference(), Disease.EVD);
		ContactDto contact2 = creator.createContact(nationalUser.toReference(), person1.toReference(), Disease.CORONAVIRUS);
		ContactDto contact3 = creator.createContact(nationalUser.toReference(), person2.toReference(), Disease.EVD);
		EventDto event11 = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> {
			e.setEndDate(DateHelper.subtractDays(today, 8));
			e.setStartDate(DateHelper.subtractDays(today, 12));
		});
		EventDto event12 = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> e.setEndDate(DateHelper.subtractDays(today, 8)));
		EventDto event13 = creator.createEvent(nationalUser.toReference(), Disease.EVD, e -> e.setStartDate(DateHelper.subtractDays(today, 8)));
		EventDto event14 = creator.createEvent(nationalUser.toReference(), Disease.EVD);
		EventDto event2 = creator.createEvent(nationalUser.toReference(), Disease.CORONAVIRUS);
		EventParticipantDto ep111 = creator.createEventParticipant(event11.toReference(), person1, nationalUser.toReference());
		EventParticipantDto ep112 = creator.createEventParticipant(event11.toReference(), person2, nationalUser.toReference());
		EventParticipantDto ep121 = creator.createEventParticipant(event12.toReference(), person1, nationalUser.toReference());
		EventParticipantDto ep131 = creator.createEventParticipant(event13.toReference(), person1, nationalUser.toReference());
		EventParticipantDto ep141 = creator.createEventParticipant(event14.toReference(), person1, nationalUser.toReference());
		EventParticipantDto ep21 = creator.createEventParticipant(event2.toReference(), person1, nationalUser.toReference());

		// Create a vaccination with vaccination date = today
		VaccinationDto vaccination1 = VaccinationDto.build(nationalUser.toReference());
		vaccination1.setVaccinationDate(UtilDate.from(LocalDate.now().atTime(6, 0)));
		getVaccinationFacade().createWithImmunization(vaccination1, rdcf.region, rdcf.district, person1.toReference(), Disease.EVD);

		// Expected after the first EVD vaccination:
		// - case11: vaccinated because the first vaccination creates the immunization window, case status is derived from case reportDate,
		//   and this case still reports today even though its onset date is 10 days earlier.
		// - case12: vaccinated for the same reason; person and disease match and its reportDate is also today.
		// - case2: unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - case3: unvaccinated because the immunization belongs to person1, not person2.
		// - contact11: unvaccinated because this single-day contact only has a last-contact date and does not provide a covered
		//   first-contact reference for the EVD immunization window.
		// - contact12: unvaccinated because it does not provide a contact interval that can be matched to the new immunization window.
		// - contact2: unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - contact3: unvaccinated because the immunization belongs to person1, not person2.
		// - ep111: unvaccinated because event11 starts 12 days ago, before the immunization window that starts with vaccination1.
		// - ep112: unvaccinated because it is on the same event window as ep111 and also belongs to person2.
		// - ep121: vaccinated because event12 has no start date, so the event-participant logic falls back to the event report date
		//   (today), which is inside the immunization window, while the lifelong validUntil also covers the explicit end date.
		// - ep131: unvaccinated because event13 uses its explicit start date from 8 days ago as the reference date, which is before
		//   the immunization window.
		// - ep141: vaccinated because event14 has neither start nor end date, so both checks fall back to the event report date
		//   (today), which is covered by the immunization.
		// - ep21: unvaccinated because the event disease is CORONAVIRUS instead of EVD.
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep111.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep112.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep121.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep131.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep141.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep21.getUuid()).getVaccinationStatus());

		// Create a vaccination with vaccination date = yesterday
		VaccinationDto vaccination2 = VaccinationDto.build(nationalUser.toReference());
		vaccination2.setVaccinationDate(DateHelper.subtractDays(today, 1));
		getVaccinationFacade().createWithImmunization(vaccination2, rdcf.region, rdcf.district, person1.toReference(), Disease.EVD);

		// Expected after adding a second dose dated yesterday:
		// - vaccination 2 is attached to the existing immunization, but the immunization keeps the validFrom set by vaccination1
		//   because validFrom is only backfilled from vaccination dates while it is still null.
		// - case11: still vaccinated because its reportDate is still inside that existing EVD immunization window.
		// - case12: still vaccinated for the same reason.
		// - contact11: still unvaccinated because its single-day contact data still does not provide a covered first-contact start date.
		// - contact12: still unvaccinated because it still has no contact interval that matches the immunization window.
		// - ep111: still unvaccinated because event11 still starts before the unchanged immunization window.
		// - ep121: still vaccinated because the fallback start date is still the event report date (today), which is covered.
		// - ep131: still unvaccinated because its explicit start date is still before the unchanged window start.
		// - ep141: still vaccinated because its fallback event date is still today and therefore covered.
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep111.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep121.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep131.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep141.getUuid()).getVaccinationStatus());

		// Create a vaccination with vaccination date = today - 11 days
		VaccinationDto vaccination3 = VaccinationDto.build(nationalUser.toReference());
		vaccination3.setVaccinationDate(DateHelper.subtractDays(today, 11));
		getVaccinationFacade().createWithImmunization(vaccination3, rdcf.region, rdcf.district, person1.toReference(), Disease.EVD);

		// Expected after adding an older dose from 11 days ago:
		// - vaccination 3 still attaches to the same immunization, and the already-initialized validFrom is not moved backwards.
		// - case11: still vaccinated because the case report date is today and remains inside the unchanged immunization window.
		// - contact11: still unvaccinated because the contact still lacks a covered first-contact start date.
		// - ep111: still unvaccinated because event11 starts 12 days ago, which is still before the unchanged window start.
		// - ep121: still vaccinated because its fallback start date is today and its explicit end date is still covered.
		// - ep131: still unvaccinated because its only reference date remains the explicit start date from 8 days ago, which is still
		//   before the unchanged window start.
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep111.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep121.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep131.getUuid()).getVaccinationStatus());

		// reset entries
		case11.setVaccinationStatus(null);
		case11.setChangeDate(new Date());
		getCaseFacade().save(case11);
		case12.setVaccinationStatus(null);
		case12.setChangeDate(new Date());
		getCaseFacade().save(case12);

		contact11.setVaccinationStatus(null);
		contact11.setChangeDate(new Date());
		getContactFacade().save(contact11);
		contact12.setVaccinationStatus(null);
		contact12.setChangeDate(new Date());
		getContactFacade().save(contact12);

		ep111.setVaccinationStatus(null);
		ep111.setChangeDate(new Date());
		getEventParticipantFacade().saveEventParticipant(ep111, false, true);
		ep121.setVaccinationStatus(null);
		ep121.setChangeDate(new Date());
		getEventParticipantFacade().saveEventParticipant(ep121, false, true);
		ep131.setVaccinationStatus(null);
		ep131.setChangeDate(new Date());
		getEventParticipantFacade().saveEventParticipant(ep131, false, true);
		ep141.setVaccinationStatus(null);
		ep141.setChangeDate(new Date());
		getEventParticipantFacade().saveEventParticipant(ep141, false, true);

		// Create a vaccination with no vaccination date and no relevant report date
		VaccinationDto vaccination4 = VaccinationDto.build(nationalUser.toReference());
		vaccination4.setReportDate(DateHelper.addDays(today, 15));
		getVaccinationFacade().createWithImmunization(vaccination4, rdcf.region, rdcf.district, person1.toReference(), Disease.EVD);

		// Expected after resetting selected statuses and then adding a vaccination without vaccinationDate and with a reportDate 15 days
		// in the future:
		// - vaccination 4 is added to the existing immunization, but for cases its relevant date is reportDate minus 14 days, which is
		//   still in the future relative to today's cases, so the manually reset case statuses are not recalculated yet.
		// - case11: stays null because it was manually reset and the future-dated vaccination does not revisit it.
		// - case12: stays null for the same reason.
		// - case2: stays unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - case3: stays unvaccinated because the immunization belongs to person1, not person2.
		// - contact11: stays unvaccinated because its contact data still does not provide a covered first-contact start date.
		// - contact12: stays unvaccinated because it still has no covered contact interval.
		// - contact2: stays unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - contact3: stays unvaccinated because the immunization belongs to person1, not person2.
		// - ep111: stays unvaccinated because event11 still starts before the unchanged immunization window.
		// - ep112: stays unvaccinated because it belongs to person2 and never matches person1's immunization.
		// - ep121: becomes vaccinated again because event participants are recalculated from the existing immunization window, and its
		//   fallback start date is the event report date (today), which is covered.
		// - ep131: stays unvaccinated because its explicit start date from 8 days ago is still before the unchanged window start.
		// - ep141: becomes vaccinated again because both event date checks fall back to the event report date (today), which is covered.
		// - ep21: stays unvaccinated because the event disease is CORONAVIRUS instead of EVD.
		assertNull(getCaseFacade().getByUuid(case11.getUuid()).getVaccinationStatus());
		assertNull(getCaseFacade().getByUuid(case12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep111.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep112.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep121.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep131.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep141.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep21.getUuid()).getVaccinationStatus());

		// Create a vaccination with no vaccination date, but current report date
		VaccinationDto vaccination5 = VaccinationDto.build(nationalUser.toReference());
		getVaccinationFacade().createWithImmunization(vaccination5, rdcf.region, rdcf.district, person1.toReference(), Disease.EVD);

		// Expected after adding a vaccination without vaccinationDate but with the default current reportDate:
		// - vaccination 5's relevant date becomes reportDate minus 14 days, so the case-specific update runs again for the current EVD
		//   cases; the underlying immunization window is still the one created by vaccination1.
		// - case11: becomes vaccinated again because it is revisited and its reportDate today lies inside that existing window.
		// - case12: becomes vaccinated again for the same reason.
		// - case2: stays unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - case3: stays unvaccinated because the immunization belongs to person1, not person2.
		// - contact11: stays unvaccinated because its contact data still does not provide a covered first-contact start date.
		// - contact12: stays unvaccinated because it still has no covered contact interval.
		// - contact2: stays unvaccinated because it belongs to CORONAVIRUS instead of EVD.
		// - contact3: stays unvaccinated because the immunization belongs to person1, not person2.
		// - ep111: stays unvaccinated because event11 still starts before the unchanged immunization window.
		// - ep112: stays unvaccinated because it belongs to person2 and never matches person1's immunization.
		// - ep131: stays unvaccinated because its explicit start date from 8 days ago is still before the unchanged window start.
		// - ep141: stays vaccinated because its fallback event date is today and therefore still covered by the immunization.
		// - ep21: stays unvaccinated because the event disease is CORONAVIRUS instead of EVD.
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getCaseFacade().getByUuid(case12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getCaseFacade().getByUuid(case3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact11.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact12.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact2.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getContactFacade().getByUuid(contact3.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep111.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep112.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep131.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.VACCINATED, getEventParticipantFacade().getByUuid(ep141.getUuid()).getVaccinationStatus());
		assertEquals(VaccinationStatus.UNVACCINATED, getEventParticipantFacade().getByUuid(ep21.getUuid()).getVaccinationStatus());
	}

	private ImmunizationDto createVaccinatingImmunization(PersonDto person, Disease disease, Date referenceDate) {
		ImmunizationDto immunization = creator.createImmunization(
			disease,
			person.toReference(),
			nationalUser.toReference(),
			ImmunizationStatus.ACQUIRED,
			MeansOfImmunization.VACCINATION,
			ImmunizationManagementStatus.COMPLETED,
			rdcf);
		immunization.setValidFrom(DateHelper.subtractDays(referenceDate, 2));
		immunization.setValidUntil(DateHelper.addDays(referenceDate, 30));
		return getImmunizationFacade().save(immunization);
	}
}
