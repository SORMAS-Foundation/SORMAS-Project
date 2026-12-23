package de.symeda.sormas.backend.externalmessage.labmessage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import org.apache.commons.lang3.SerializationUtils;
import org.junit.jupiter.api.Test;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageStatus;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.bundle.ExternalMessageSampleBundleDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.TestReportDto;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.sample.SpecimenCondition;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.backend.AbstractBeanTest;

public class AutomaticLabMessageProcessorComparisonTest extends AbstractBeanTest {

	@Test
	void compare_automaticProcessing() throws InterruptedException, ExecutionException {
		// NESTED APPROACH
		// 		PREPARE
		ExternalMessageDto nestedExternalMessage = buildNestedExternalMessage();

		//		EXECUTE
		ExternalMessageProcessingResult nestedResult = processNewCase(SerializationUtils.clone(nestedExternalMessage));

		// 		CHECK
		PersistedResult nestedActual = readPersistedResult(nestedResult);
		assertMatchesInput(nestedExternalMessage.getExternalMessageCaseData(), nestedActual);

		String nestedCaseUuid = nestedResult.getCase().getUuid();
		getCaseFacade().deleteWithContacts(nestedCaseUuid, new DeletionDetails(DeletionReason.OTHER_REASON, "Exercise legacy case creation"));
		// Keep the legacy run from selecting the person created by the nested run.
		PersonDto processedPerson = getPersonFacade().getByUuid(nestedResult.getPerson().getUuid());
		processedPerson.setNationalHealthId(null);
		getPersonFacade().save(processedPerson);

		// FLAT APPROACH
		// 		PREPARE
		ExternalMessageDto flatExternalMesage = buildFlatExternalMessageFrom(nestedExternalMessage);

		//		EXECUTE
		ExternalMessageProcessingResult flatResult = processNewCase(flatExternalMesage);
		assertNotEquals(nestedCaseUuid, flatResult.getCase().getUuid());

		// 		CHECK
		PersistedResult flatActual = readPersistedResult(flatResult);
		assertThat(nestedActual).usingRecursiveComparison()
			.ignoringExpectedNullFields()
			.ignoringFieldsMatchingRegexes(
				"(^|.*\\.)(uuid|associatedCaseUuid|creationDate|changeDate|classificationDate|versionDate|vaccinationStatusLastUpdated)")
			.ignoringFields(
				"samples.reportDateTime",
				"samples.associatedCase.caption",
				"surveillanceReports.caze.caption",
				"pathogenTests.sample.caption")
			.isEqualTo(flatActual);
	}

	private ExternalMessageDto buildNestedExternalMessage() {
		var rdcf = creator.createRDCF();
		var reportingUser = creator.createUser(rdcf, DefaultUserRole.SURVEILLANCE_OFFICER);
		FacilityDto lab = creator.createFacility("Lab", rdcf.region, rdcf.district, facility -> {
			facility.setType(FacilityType.LABORATORY);
			facility.setExternalID("test-facility-ext-id-1");
		});

		ExternalMessageDto message = ExternalMessageDto.build();
		message.setType(ExternalMessageType.LAB_MESSAGE);
		message.setDisease(Disease.GONOCOCCAL_INFECTION);
		message.setStatus(ExternalMessageStatus.UNPROCESSED);
		message.setMessageDateTime(Date.from(Instant.parse("2026-01-15T12:00:00Z")));
		message.setReportId("LAB-2026-00482");
		message.setReportingUser(reportingUser.toReference());
		message.setReporterName(lab.getName());
		message.setReporterExternalIds(List.of(lab.getExternalID()));
		message.setAutomaticProcessingPossible(true);

		PersonDto person = PersonDto.build();
		person.setFirstName("Claire");
		person.setLastName("Weber");
		person.setExternalId("PAT-00482");
		person.setNationalHealthId("2001051400123");
		person.setSex(Sex.FEMALE);
		person.getAddress().setStreet("Rue de la Gare");
		person.getAddress().setHouseNumber("12");
		person.getAddress().setPostalCode("1210");
		person.getAddress().setCity("Luxembourg");
		person.getAddress().setRegion(rdcf.region);
		person.getAddress().setDistrict(rdcf.district);
		person.getAddress().setFacility(rdcf.facility);
		person.getAddress().setFacilityType(FacilityType.HOSPITAL);

		CaseDataDto caze = CaseDataDto.build(person.toReference(), message.getDisease());
		caze.setCaseClassification(CaseClassification.CONFIRMED);
		caze.setEpidemiologicalConfirmation(YesNoUnknown.UNKNOWN);
		caze.setAdditionalDetails("Patient attended the clinic with dysuria.");
		caze.setResponsibleRegion(rdcf.region);
		caze.setResponsibleDistrict(rdcf.district);
		caze.setHealthFacility(rdcf.facility);
		caze.setFacilityType(FacilityType.HOSPITAL);

		ExternalMessageCaseDataDto caseData = new ExternalMessageCaseDataDto();
		caseData.setPerson(person);
		caseData.setCaseData(caze);

		SurveillanceReportDto report = SurveillanceReportDto.build(caze.toReference(), reportingUser.toReference());
		report.setExternalId("LAB-2026-00482-01");
		report.setFacility(lab.toReference());
		report.setFacilityType(lab.getType());
		report.setFacilityRegion(lab.getRegion());
		report.setFacilityDistrict(lab.getDistrict());
		caseData.setSurveillanceReportDto(report);

		Date collectedAt = Date.from(message.getMessageDateTime().toInstant().minus(2, ChronoUnit.DAYS));
		Date diagnosedAt = Date.from(message.getMessageDateTime().toInstant().minus(1, ChronoUnit.DAYS));
		SampleReportDto sampleReport = SampleReportDto.build();
		sampleReport.setLabSampleId("S-2026-00482");
		sampleReport.setSampleDateTime(collectedAt);
		sampleReport.setSampleReceivedDate(diagnosedAt);
		sampleReport.setSampleMaterial(SampleMaterial.URINE);
		sampleReport.setSpecimenCondition(SpecimenCondition.ADEQUATE);

		TestReportDto testReport = TestReportDto.build();
		testReport.setSampleReport(sampleReport.toReference());
		testReport.setExternalId("PCR-2026-00482");
		testReport.setTestLabName(lab.getName());
		testReport.setTestLabExternalIds(List.of(lab.getExternalID()));
		testReport.setTestDateTime(diagnosedAt);
		testReport.setDateOfResult(diagnosedAt);
		testReport.setTestType(PathogenTestType.PCR_RT_PCR);
		testReport.setTestResult(PathogenTestResultType.POSITIVE);
		testReport.setTestResultVerified(true);
		testReport.setTestResultText("Neisseria gonorrhoeae detected.");
		sampleReport.setTestReports(List.of(testReport));
		sampleReport.setLabMessage(message.toReference());
		ExternalMessageSampleBundleDto bundle = new ExternalMessageSampleBundleDto();
		bundle.setSampleReport(sampleReport);
		caseData.setSampleBundles(List.of(bundle));
		message.setExternalMessageCaseData(caseData);

		return message;
	}

	private ExternalMessageDto buildFlatExternalMessageFrom(ExternalMessageDto source) {
		ExternalMessageDto message = SerializationUtils.clone(source);
		ExternalMessageCaseDataDto caseData = message.getExternalMessageCaseData();
		message.setExternalMessageCaseData(null);
		message.setUuid(DataHelper.createUuid());

		PersonDto person = caseData.getPerson();
		message.setPersonFirstName(person.getFirstName());
		message.setPersonLastName(person.getLastName());
		message.setPersonExternalId(person.getExternalId());
		message.setPersonNationalHealthId(person.getNationalHealthId());
		message.setPersonSex(person.getSex());
		message.setPersonStreet(person.getAddress().getStreet());
		message.setPersonHouseNumber(person.getAddress().getHouseNumber());
		message.setPersonPostalCode(person.getAddress().getPostalCode());
		message.setPersonCity(person.getAddress().getCity());
		message.setPersonFacility(person.getAddress().getFacility());

		CaseDataDto caze = caseData.getCaseData();
		message.setDisease(caze.getDisease());
		message.setCaseClassification(caze.getCaseClassification());
		message.setCaseComments(caze.getAdditionalDetails());
		message.setReportMessageId(caseData.getSurveillanceReportDto().getExternalId());
		message
			.setSampleReports(caseData.getSampleBundles().stream().map(ExternalMessageSampleBundleDto::getSampleReport).collect(Collectors.toList()));
		message.getSampleReports().forEach(report -> {
			report.setUuid(DataHelper.createUuid());
			report.setLabMessage(message.toReference());
			report.getTestReports().forEach(test -> {
				test.setUuid(DataHelper.createUuid());
				test.setSampleReport(report.toReference());
			});
		});
		return message;
	}

	private ExternalMessageProcessingResult processNewCase(ExternalMessageDto message) throws InterruptedException, ExecutionException {
		ProcessingResult<ExternalMessageProcessingResult> result = getAutomaticLabMessageProcessingFlow().processLabMessage(message);
		assertTrue(result.getStatus().isDone(), () -> result.getStatus().toString());
		assertTrue(result.getData().getSelectedCase().isNew());
		assertTrue(result.getData().getSelectedPerson().isNew());
		return result.getData();
	}

	private static void assertMatchesInput(ExternalMessageCaseDataDto input, PersistedResult actual) {
		assertThat(actual.person).usingRecursiveComparison()
			.comparingOnlyFields("firstName", "lastName", "externalId", "nationalHealthId", "sex", "address")
			.ignoringFields("address.uuid", "address.creationDate", "address.changeDate", "address.inJurisdiction")
			.isEqualTo(input.getPerson());
		assertThat(actual.caze).usingRecursiveComparison()
			.comparingOnlyFields(
				"disease",
				"caseClassification",
				"epidemiologicalConfirmation",
				"additionalDetails",
				"responsibleRegion",
				"responsibleDistrict",
				"healthFacility",
				"facilityType")
			.isEqualTo(input.getCaseData());
		assertThat(actual.surveillanceReports).singleElement()
			.satisfies(
				report -> assertThat(report).usingRecursiveComparison()
					.comparingOnlyFields("externalId", "facilityType", "facility", "facilityRegion", "facilityDistrict")
					.isEqualTo(input.getSurveillanceReportDto()));

		assertThat(actual.samples).hasSameSizeAs(input.getSampleBundles());
		for (int i = 0; i < actual.samples.size(); i++) {
			SampleReportDto sampleReport = input.getSampleBundles().get(i).getSampleReport();
			SampleDto sample = actual.samples.get(i);
			assertThat(sample).usingRecursiveComparison()
				.comparingOnlyFields("sampleDateTime", "sampleMaterial", "specimenCondition")
				.withComparatorForType(Comparator.comparingLong(Date::getTime), Date.class)
				.isEqualTo(sampleReport);
			assertThat(sample.getLabSampleID()).isEqualTo(sampleReport.getLabSampleId());
			assertThat(sample.getReceivedDate()).usingComparator(Comparator.comparingLong(Date::getTime))
				.isEqualTo(sampleReport.getSampleReceivedDate());
		}

		List<TestReportDto> testReports =
			input.getSampleBundles().stream().flatMap(bundle -> bundle.getSampleReport().getTestReports().stream()).collect(Collectors.toList());
		assertThat(actual.pathogenTests).hasSameSizeAs(testReports);
		for (int i = 0; i < actual.pathogenTests.size(); i++) {
			PathogenTestDto test = actual.pathogenTests.get(i);
			assertThat(test).usingRecursiveComparison()
				.comparingOnlyFields("externalId", "testType", "testDateTime", "testResult", "testResultVerified", "testResultText")
				.withComparatorForType(Comparator.comparingLong(Date::getTime), Date.class)
				.isEqualTo(testReports.get(i));
			assertThat(test.isViaLims()).isTrue();
		}
	}

	private PersistedResult readPersistedResult(ExternalMessageProcessingResult result) {
		String caseUuid = result.getCase().getUuid();
		List<SampleDto> samples = result.getSamples()
			.stream()
			.map(selection -> getSampleFacade().getSampleByUuid(selection.getEntity().getUuid()))
			.collect(Collectors.toList());
		List<PathogenTestDto> pathogenTests =
			samples.stream().flatMap(sample -> getPathogenTestFacade().getAllBySample(sample.toReference()).stream()).collect(Collectors.toList());

		return new PersistedResult(
			getPersonFacade().getByUuid(result.getPerson().getUuid()),
			getCaseFacade().getCaseDataByUuid(caseUuid),
			getSurveillanceReportFacade().getByCaseUuids(List.of(caseUuid)),
			samples,
			pathogenTests);
	}

	private static class PersistedResult {

		private final PersonDto person;
		private final CaseDataDto caze;
		private final List<SurveillanceReportDto> surveillanceReports;
		private final List<SampleDto> samples;
		private final List<PathogenTestDto> pathogenTests;

		private PersistedResult(
			PersonDto person,
			CaseDataDto caze,
			List<SurveillanceReportDto> surveillanceReports,
			List<SampleDto> samples,
			List<PathogenTestDto> pathogenTests) {
			this.person = person;
			this.caze = caze;
			this.surveillanceReports = surveillanceReports;
			this.samples = samples;
			this.pathogenTests = pathogenTests;
		}
	}
}
