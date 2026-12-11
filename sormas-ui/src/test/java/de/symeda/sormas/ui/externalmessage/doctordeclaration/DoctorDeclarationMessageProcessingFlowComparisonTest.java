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

package de.symeda.sormas.ui.externalmessage.doctordeclaration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.surveillancereport.ReportingType;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageStatus;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageMapper;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingFacade;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.person.notifier.NotifierDto;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.task.TaskContext;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.task.TaskType;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.dataprocessing.HandlerCallback;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.backend.TestDataCreator;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.externalmessage.doctordeclaration.DoctorDeclarationMessageProcessingFlowTest.TestDoctorDeclarationFlow;

class DoctorDeclarationMessageProcessingFlowComparisonTest extends AbstractUiBeanTest {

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
		executeInTransaction(DoctorDeclarationMessageProcessingFlowTest::createNotifierHistoryTable);
	}

	@Test
	void nestedAndFlatDeclarationsPersistEquivalentCaseData() throws Exception {
		// PREPARE
		ExternalMessageDto nestedMessage = createDoctorDeclarationMessage(m -> m.setExternalMessageCaseData(buildNestedCaseData()));
		ExternalMessageDto flatMessage = buildFlatExternalMessageFrom(nestedMessage);

		// EXECUTE
		ExternalMessageCaseDataDto nestedActual = processNewCase(nestedMessage);
		ExternalMessageCaseDataDto flatActual = processNewCase(flatMessage);

		// CHECK
		Assertions.assertAll(
			() -> assertMatchesInput(nestedMessage.getExternalMessageCaseData(), nestedActual),
			() -> assertNotEquals(nestedActual.getCaseData().getUuid(), flatActual.getCaseData().getUuid()),
			() -> assertNotEquals(nestedActual.getPerson().getUuid(), flatActual.getPerson().getUuid()),
			() -> assertThat(nestedActual).usingRecursiveComparison()
				.ignoringFieldsMatchingRegexes(FIELDS_TO_IGNORE_REGEX)
				// empty sampleReports is added for some (currently) unknown reason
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

		return createDoctorDeclarationMessage(m -> {
			m.setMessageDateTime(caseData.getSurveillanceReportDto().getReportDate());
			m.setDisease(caze.getDisease());
			m.setPersonFirstName(person.getFirstName());
			m.setPersonLastName(person.getLastName());
			m.setPersonSex(person.getSex());
			m.setPersonStreet(person.getAddress().getStreet());
			m.setPersonFacility(person.getAddress().getFacility());
			m.setCaseClassification(caze.getCaseClassification());
			m.setCaseComments(caze.getAdditionalDetails());
			m.setCaseSymptoms(caze.getSymptoms());
			m.setTreatmentStarted(caze.getTreatmentStarted());
			m.setDiagnosticDate(caseData.getSurveillanceReportDto().getDateOfDiagnosis());
			m.setNotifierRegistrationNumber(notifier.getRegistrationNumber());
			m.setNotifierFirstName(notifier.getFirstName());
			m.setNotifierLastName(notifier.getLastName());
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
			.ignoringFields("caseData.followUpStatus", "sampleReports")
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
		ExternalMessageMapper mapper = new ExternalMessageMapper(message, processingFacade, FacadeProvider.getCustomizableEnumFacade());
		try (MockedStatic<UiUtil> uiUtilMock = Mockito.mockStatic(UiUtil.class)) {
			uiUtilMock.when(UiUtil::getUser).thenReturn(user);
			return new PersistingDoctorDeclarationFlow(message, mapper, processingFacade);
		}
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

	private static class PersistingDoctorDeclarationFlow extends TestDoctorDeclarationFlow {

		private PersistingDoctorDeclarationFlow(
			ExternalMessageDto message,
			ExternalMessageMapper mapper,
			ExternalMessageProcessingFacade processingFacade) {
			super(message, mapper, processingFacade);
		}

		@Override
		protected void handleCreateCase(
			CaseDataDto caze,
			PersonDto person,
			ExternalMessageDto externalMessage,
			HandlerCallback<CaseDataDto> callback) {
			PersonDto savedPerson = FacadeProvider.getPersonFacade().save(person);
			caze.setPerson(savedPerson.toReference());
			callback.done(FacadeProvider.getCaseFacade().save(caze));
		}
	}
}
