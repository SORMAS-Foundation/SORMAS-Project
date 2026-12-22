/*
 * SORMAS(R) - Surveillance Outbreak Response Management & Analysis System
 * Copyright (C) 2016-2026 SORMAS Foundation gGmbH
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.backend.externalmessage.doctordeclaration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import javax.persistence.EntityManager;

import org.apache.commons.lang3.SerializationUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseSelectionDto;
import de.symeda.sormas.api.caze.surveillancereport.ReportingType;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.contact.SimilarContactDto;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.event.SimilarEventParticipantDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageStatus;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageMapper;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingFacade;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.externalmessage.processing.PickOrCreateEventResult;
import de.symeda.sormas.api.externalmessage.processing.PickOrCreateSampleResult;
import de.symeda.sormas.api.externalmessage.processing.doctordeclaration.AbstractDoctorDeclarationMessageProcessingFlow;
import de.symeda.sormas.api.externalmessage.processing.labmessage.SampleAndPathogenTests;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.person.notifier.NotifierDto;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.task.TaskContext;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.task.TaskType;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.dataprocessing.EntitySelection;
import de.symeda.sormas.api.utils.dataprocessing.HandlerCallback;
import de.symeda.sormas.api.utils.dataprocessing.PickOrCreateEntryResult;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.TestDataCreator;

class DoctorDeclarationMessageProcessingFlowComparisonTest extends AbstractBeanTest {

	public static final String FIELDS_TO_IGNORE_REGEX =
		"(^|.*\\.)(uuid|creationDate|changeDate|classificationDate|versionDate|vaccinationStatusLastUpdated|caption|inJurisdiction)";
	private PersistingDoctorDeclarationFlow victim;

	private TestDataCreator.RDCF rdcf;
	private UserDto user;

	@Override
	public void init() {
		super.init();
		rdcf = creator.createRDCF();
		user = creator.createUser(rdcf, creator.getUserRoleReference(DefaultUserRole.SURVEILLANCE_OFFICER));
		loginWith(user);
		executeInTransaction(DoctorDeclarationMessageProcessingFlowComparisonTest::createNotifierHistoryTable);
	}

	private static void createNotifierHistoryTable(EntityManager em) {
		em.createNativeQuery(
			"CREATE TABLE IF NOT EXISTS notifier_history (" + "id BIGINT," + "uuid VARCHAR(255)," + "changedate TIMESTAMP,"
				+ "registrationnumber VARCHAR(255)," + "firstname VARCHAR(255)," + "lastname VARCHAR(255)," + "address VARCHAR(2048),"
				+ "email VARCHAR(255)," + "phone VARCHAR(255)," + "agentfirstname VARCHAR(255)," + "agentlastname VARCHAR(255))")
			.executeUpdate();
	}

	@Test
	void nestedAndFlatDeclarationsPersistEquivalentCaseData() throws Exception {
		// PREPARE
		ExternalMessageDto nestedMessage = createDoctorDeclarationMessage(m -> m.setExternalMessageCaseData(buildNestedCaseData()));
		ExternalMessageDto flatMessage = buildFlatExternalMessageFrom(nestedMessage);
		ExternalMessageCaseDataDto expected = SerializationUtils.clone(nestedMessage.getExternalMessageCaseData());

		// EXECUTE
		ExternalMessageCaseDataDto nestedActual = processNewCase(nestedMessage);
		ExternalMessageCaseDataDto flatActual = processNewCase(flatMessage);

		// CHECK
		Assertions.assertAll(
			() -> assertMatchesInput(expected, nestedActual),
			() -> assertNotEquals(nestedActual.getCaseData().getUuid(), flatActual.getCaseData().getUuid()),
			() -> assertNotEquals(nestedActual.getPerson().getUuid(), flatActual.getPerson().getUuid()),
			() -> assertThat(nestedActual).usingRecursiveComparison()
				.ignoringFieldsMatchingRegexes(FIELDS_TO_IGNORE_REGEX)
				.ignoringFields("caseData.epidNumber", "surveillanceReportDto.caze.caption", "surveillanceReportDto.externalId")
				.withComparatorForType(Comparator.comparingLong(Date::getTime), Date.class)
				.isEqualTo(flatActual));

	}

	@Test
	void nestedDeclarationSavesTaskForNewCaseWithoutTreatments() throws Exception {
		// PREPARE
		ExternalMessageCaseDataDto caseData = buildNestedCaseData();
		TaskDto task = TaskDto.build(TaskContext.CASE, caseData.getCaseData().toReference());
		task.setTaskType(TaskType.CASE_MANAGEMENT);
		task.setCreatorUser(user.toReference());
		task.setAssigneeUser(user.toReference());
		caseData.setTasks(List.of(task));
		ExternalMessageDto message = createDoctorDeclarationMessage(m -> m.setExternalMessageCaseData(caseData));

		// EXECUTE
		CaseDataDto caze = processNewCase(message).getCaseData();

		// CHECK
		assertThat(getTaskFacade().getAllActiveTasksAfter(new Date(0)))
			.filteredOn(saved -> saved.getTaskType() == TaskType.CASE_MANAGEMENT && caze.toReference().equals(saved.getCaze()))
			.singleElement()
			.satisfies(saved -> assertNotEquals(task.getUuid(), saved.getUuid()));
	}

	private ExternalMessageDto buildFlatExternalMessageFrom(ExternalMessageDto source) {
		ExternalMessageCaseDataDto caseData = source.getExternalMessageCaseData();
		PersonDto person = caseData.getPerson();
		CaseDataDto caze = caseData.getCaseData();
		NotifierDto notifier = caseData.getNotifier();

		return createDoctorDeclarationMessage(message -> {
			message.setMessageDateTime(caseData.getSurveillanceReportDto().getReportDate());
			message.setDisease(caze.getDisease());
			message.setPersonFirstName(person.getFirstName());
			message.setPersonLastName(person.getLastName());
			message.setPersonSex(person.getSex());
			message.setPersonStreet(person.getAddress().getStreet());
			message.setPersonFacility(person.getAddress().getFacility());
			message.setCaseClassification(caze.getCaseClassification());
			message.setCaseComments(caze.getAdditionalDetails());
			message.setCaseSymptoms(caze.getSymptoms());
			message.setTreatmentStarted(caze.getTreatmentStarted());
			message.setDiagnosticDate(caseData.getSurveillanceReportDto().getDateOfDiagnosis());
			message.setNotifierRegistrationNumber(notifier.getRegistrationNumber());
			message.setNotifierFirstName(notifier.getFirstName());
			message.setNotifierLastName(notifier.getLastName());
		});
	}

	private ExternalMessageCaseDataDto buildNestedCaseData() {
		PersonDto person = PersonDto.build();
		person.setFirstName("Claire");
		person.setLastName("Weber");
		person.setSex(Sex.FEMALE);
		person.getAddress().setStreet("Rue de la Gare");
		person.getAddress().setRegion(rdcf.region);
		person.getAddress().setDistrict(rdcf.district);
		person.getAddress().setFacility(rdcf.facility);
		person.getAddress().setFacilityType(FacilityType.HOSPITAL);

		CaseDataDto caze = CaseDataDto.build(person.toReference(), Disease.CORONAVIRUS);
		caze.setCaseClassification(CaseClassification.CONFIRMED);
		caze.setAdditionalDetails("Patient presented with fever.");
		caze.getSymptoms().setFever(SymptomState.YES);
		caze.setTreatmentStarted(YesNoUnknown.YES);
		caze.setResponsibleRegion(rdcf.region);
		caze.setResponsibleDistrict(rdcf.district);
		caze.setHealthFacility(rdcf.facility);
		caze.setFacilityType(FacilityType.HOSPITAL);

		SurveillanceReportDto report = SurveillanceReportDto.build(caze.toReference(), user.toReference());
		report.setReportingType(ReportingType.DOCTOR);
		report.setDateOfDiagnosis(Date.from(Instant.parse("2026-01-14T12:00:00Z")));
		report.setReportDate(Date.from(Instant.parse("2026-01-13T12:00:00Z")));
		report.setTreatmentStarted(caze.getTreatmentStarted());

		NotifierDto notifier = new NotifierDto();
		notifier.setRegistrationNumber("REG-482");
		notifier.setFirstName("Anne");
		notifier.setLastName("Muller");

		ExternalMessageCaseDataDto caseData = new ExternalMessageCaseDataDto();
		caseData.setPerson(person);
		caseData.setCaseData(caze);
		caseData.setSurveillanceReportDto(report);
		caseData.setNotifier(notifier);
		return caseData;
	}

	private static void assertMatchesInput(ExternalMessageCaseDataDto expected, ExternalMessageCaseDataDto actual) {
		assertThat(actual).usingRecursiveComparison().withComparatorForType((o1, o2) -> {
			if (o1 == null && o2 == null) {
				return 0;
			}

			if (o1 == null) {
				return -1;
			}

			if (o2 == null) {
				return 1;
			}

			return Long.compare(o1.getTime(), o2.getTime());
		}, Date.class)

			.ignoringExpectedNullFields()
			.ignoringFieldsMatchingRegexes(FIELDS_TO_IGNORE_REGEX)
			.ignoringFields("caseData.followUpStatus")
			.isEqualTo(expected);
	}

	private ExternalMessageCaseDataDto processNewCase(ExternalMessageDto message) throws Exception {
		victim = createFlow(message);
		ProcessingResult<ExternalMessageProcessingResult> result = victim.run().toCompletableFuture().get();
		assertTrue(result.getStatus().isDone(), result::toString);
		assertTrue(result.getData().getSelectedCase().isNew());
		assertTrue(result.getData().getSelectedPerson().isNew());

		CaseDataDto caze = getCaseFacade().getByUuid(result.getData().getCase().getUuid());
		PersonDto person = getPersonFacade().getByUuid(caze.getPerson().getUuid());
		assertEquals(result.getData().getPerson().getUuid(), person.getUuid());
		assertNotNull(caze.getNotifier());
		NotifierDto notifier = getNotifierFacade().getByUuidAndTime(caze.getNotifier().getUuid(), caze.getNotifier().getVersionDate().toInstant());

		List<SurveillanceReportDto> reports = getSurveillanceReportFacade().getByCaseUuids(List.of(caze.getUuid()));
		assertEquals(1, reports.size());
		SurveillanceReportDto report = reports.get(0);
		assertEquals(message.getReportMessageId(), report.getExternalId());

		ExternalMessageDto processedMessage = getExternalMessageFacade().getByUuid(message.getUuid());
		assertEquals(ExternalMessageStatus.PROCESSED, processedMessage.getStatus());
		assertEquals(report.toReference(), processedMessage.getSurveillanceReport());

		ExternalMessageCaseDataDto persisted = new ExternalMessageCaseDataDto();
		persisted.setPerson(person);
		persisted.setCaseData(caze);
		persisted.setNotifier(notifier);
		persisted.setSurveillanceReportDto(report);
		return persisted;
	}

	private PersistingDoctorDeclarationFlow createFlow(ExternalMessageDto message) {
		ExternalMessageProcessingFacade processingFacade = getExternalMessageProcessingFacade();
		ExternalMessageMapper mapper = new ExternalMessageMapper(message, processingFacade, getCustomizableEnumFacade());
		return new PersistingDoctorDeclarationFlow(message, mapper, processingFacade);
	}

	private ExternalMessageDto createDoctorDeclarationMessage(Consumer<ExternalMessageDto> configure) {
		ExternalMessageDto savedMessage = creator.createExternalMessage(message -> {
			message.setType(ExternalMessageType.PHYSICIANS_REPORT);
			message.setDisease(Disease.CORONAVIRUS);
			message.setStatus(ExternalMessageStatus.UNPROCESSED);
			message.setReportId(DataHelper.createUuid());
			message.setReportMessageId(DataHelper.createUuid());
			message.setMessageDateTime(Date.from(Instant.parse("2026-01-13T12:00:00Z")));
			configure.accept(message);
		});
		return getExternalMessageFacade().getByUuid(savedMessage.getUuid());
	}

	private class PersistingDoctorDeclarationFlow extends AbstractDoctorDeclarationMessageProcessingFlow {

		private PersistingDoctorDeclarationFlow(
			ExternalMessageDto message,
			ExternalMessageMapper mapper,
			ExternalMessageProcessingFacade processingFacade) {
			super(message, DoctorDeclarationMessageProcessingFlowComparisonTest.this.user, mapper, processingFacade);
		}

		@Override
		protected void handleCreateCase(
			CaseDataDto caze,
			PersonDto person,
			ExternalMessageDto externalMessage,
			HandlerCallback<CaseDataDto> callback) {
			PersonDto savedPerson = getPersonFacade().save(person);
			caze.setPerson(savedPerson.toReference());
			CaseDataDto savedCase = getCaseFacade().save(caze);
			if (externalMessage.getExternalMessageCaseData() == null) {
				getMapper().mergePersonAddress(savedPerson);
				getMapper().mergePersonContactDetails(savedPerson);
				getMapper().mergePersonAdditionalInformation(savedPerson);
				getMapper().mapGuardianData(savedPerson);
				getMapper().mapOccupationData(savedPerson);
				getExternalMessageProcessingFacade().updatePerson(savedPerson);
				NotifierDto notifier = new NotifierDto();
				notifier.setRegistrationNumber(externalMessage.getNotifierRegistrationNumber());
				notifier.setFirstName(externalMessage.getNotifierFirstName());
				notifier.setLastName(externalMessage.getNotifierLastName());
				getExternalMessageProcessingFacade().updateAndSetCaseNotifier(savedCase.getUuid(), notifier);
			}
			callback.done(savedCase);
		}

		@Override
		protected void handlePickOrCreatePerson(PersonDto person, HandlerCallback<EntitySelection<PersonDto>> callback) {
			callback.done(new EntitySelection<>(person, true));
		}

		@Override
		protected void handlePickOrCreateEntry(
			List<CaseSelectionDto> similarCases,
			List<SimilarContactDto> similarContacts,
			List<SimilarEventParticipantDto> similarEventParticipants,
			ExternalMessageDto externalMessage,
			HandlerCallback<PickOrCreateEntryResult> callback) {
			PickOrCreateEntryResult result = new PickOrCreateEntryResult();
			result.setNewCase(true);
			callback.done(result);
		}

		@Override
		protected CompletionStage<Boolean> handleMissingDisease() {
			return CompletableFuture.completedFuture(true);
		}

		@Override
		protected CompletionStage<Boolean> handleRelatedForwardedMessages() {
			return CompletableFuture.completedFuture(true);
		}

		@Override
		protected void handleCreateContact(
			ContactDto contact,
			PersonDto person,
			ExternalMessageDto externalMessage,
			HandlerCallback<ContactDto> callback) {
			callback.done(contact);
		}

		@Override
		protected void handlePickOrCreateEvent(ExternalMessageDto externalMessage, HandlerCallback<PickOrCreateEventResult> callback) {
			callback.cancel();
		}

		@Override
		protected void handleCreateEvent(EventDto event, HandlerCallback<EventDto> callback) {
			callback.done(event);
		}

		@Override
		protected void handleCreateEventParticipant(
			EventParticipantDto eventParticipant,
			EventDto event,
			ExternalMessageDto externalMessage,
			HandlerCallback<EventParticipantDto> callback) {
			callback.done(eventParticipant);
		}

		@Override
		protected void handlePickOrCreateSample(
			List<SampleDto> similarSamples,
			List<SampleDto> otherSamples,
			ExternalMessageDto labMessage,
			int sampleReportIndex,
			HandlerCallback<PickOrCreateSampleResult> callback) {
			callback.cancel();
		}

		@Override
		protected void handleEditSample(
			SampleDto sample,
			List<PathogenTestDto> newPathogenTests,
			ExternalMessageDto labMessage,
			ExternalMessageMapper mapper,
			boolean lastSample,
			HandlerCallback<SampleAndPathogenTests> callback) {
			callback.cancel();
		}

		@Override
		public CompletionStage<Boolean> handleMultipleSampleConfirmation() {
			return CompletableFuture.completedFuture(true);
		}

		@Override
		protected void handleCreateSampleAndPathogenTests(
			SampleDto sample,
			List<PathogenTestDto> pathogenTests,
			Disease disease,
			ExternalMessageDto labMessage,
			boolean entityCreated,
			boolean lastSample,
			HandlerCallback<SampleAndPathogenTests> callback) {
			callback.done(new SampleAndPathogenTests(sample, pathogenTests));
		}

		@Override
		protected CompletionStage<Boolean> confirmPickExistingEventParticipant() {
			return CompletableFuture.completedFuture(true);
		}

		@Override
		protected CompletionStage<Void> notifyCorrectionsSaved() {
			return CompletableFuture.completedFuture(null);
		}
	}
}
