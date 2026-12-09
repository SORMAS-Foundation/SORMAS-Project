package de.symeda.sormas.backend.externalmessage.labmessage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import de.symeda.sormas.backend.json.ObjectMapperProvider;
import org.apache.commons.lang3.SerializationUtils;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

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
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.TestReportDto;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.sample.SpecimenCondition;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.backend.AbstractBeanTest;

public class AutomaticLabMessageProcessorComparisonTest extends AbstractBeanTest {

	private static final ObjectMapper MAPPER = ObjectMapperProvider.getInstance();
	private static final Set<String> GENERATED_FIELDS = Set.of(
		"uuid", "associatedCaseUuid", "creationDate", "changeDate", "classificationDate", "versionDate",
		"vaccinationStatusLastUpdated");

	@Test
	void compare_automaticProcessing() throws InterruptedException, ExecutionException {
		ExternalMessageDto nestedExternalMessage = buildNestedExternalMessage();
		ExternalMessageProcessingResult nestedResult = processNewCase(SerializationUtils.clone(nestedExternalMessage));
		JsonNode nestedActual = readPersistedResult(nestedResult);

		JsonNode expected = MAPPER.valueToTree(Map.of(
			"person", Map.of(
				"firstName", "Claire",
				"lastName", "Weber",
				"externalId", "PAT-00482",
				"nationalHealthId", "2001051400123",
				"sex", Sex.FEMALE,
				"address", Map.of("street", "Rue de la Gare", "houseNumber", "12", "postalCode", "1210", "city", "Luxembourg")),
			"case", Map.of(
				"disease", Disease.GONOCOCCAL_INFECTION,
				"caseClassification", CaseClassification.CONFIRMED,
				"epidemiologicalConfirmation", YesNoUnknown.UNKNOWN,
				"additionalDetails", "Patient attended the clinic with dysuria."),
			"surveillanceReports", List.of(Map.of("externalId", "LAB-2026-00482-01", "facilityType", FacilityType.LABORATORY)),
			"samples", List.of(Map.of("labSampleID", "S-2026-00482", "sampleMaterial", SampleMaterial.URINE, "specimenCondition", SpecimenCondition.ADEQUATE)),
			"pathogenTests", List.of(Map.of(
				"externalId", "PCR-2026-00482",
				"testType", PathogenTestType.PCR_RT_PCR,
				"testResult", PathogenTestResultType.POSITIVE,
				"testResultVerified", true,
				"testResultText", "Neisseria gonorrhoeae detected.",
				"viaLims", true))));
		assertExpectedFields(expected, nestedActual, "result");

		String nestedCaseUuid = nestedResult.getCase().getUuid();
		getCaseFacade().deleteWithContacts(nestedCaseUuid, new DeletionDetails(DeletionReason.OTHER_REASON, "Exercise legacy case creation"));
		// Keep the legacy run from selecting the person created by the nested run.
		PersonDto processedPerson = getPersonFacade().getByUuid(nestedResult.getPerson().getUuid());
		processedPerson.setNationalHealthId(null);
		getPersonFacade().save(processedPerson);

		ExternalMessageProcessingResult flatResult = processNewCase(buildFlatExternalMessageFrom(nestedExternalMessage));
		assertNotEquals(nestedCaseUuid, flatResult.getCase().getUuid());
		assertEquals(nestedActual, readPersistedResult(flatResult));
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

		CaseDataDto caze = CaseDataDto.build(person.toReference(), Disease.GONOCOCCAL_INFECTION);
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
		caseData.setSampleReports(List.of(sampleReport));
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
		message.setSampleReports(caseData.getSampleReports());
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
		assertTrue(result.getStatus().isDone(), result::toString);
		assertTrue(result.getData().getSelectedCase().isNew());
		assertTrue(result.getData().getSelectedPerson().isNew());
		return result.getData();
	}

	private JsonNode readPersistedResult(ExternalMessageProcessingResult result) {
		String caseUuid = result.getCase().getUuid();
		ObjectNode actual = MAPPER.createObjectNode();
		actual.set("person", MAPPER.valueToTree(getPersonFacade().getByUuid(result.getPerson().getUuid())));
		actual.set("case", MAPPER.valueToTree(getCaseFacade().getCaseDataByUuid(caseUuid)));
		actual.set("surveillanceReports", MAPPER.valueToTree(getSurveillanceReportFacade().getByCaseUuids(List.of(caseUuid))));
		var samples = result.getSamples().stream()
			.map(selection -> getSampleFacade().getSampleByUuid(selection.getEntity().getUuid()))
			.collect(Collectors.toList());
		actual.set("samples", MAPPER.valueToTree(samples));
		actual.set("pathogenTests", MAPPER.valueToTree(samples.stream()
			.flatMap(sample -> getPathogenTestFacade().getAllBySample(sample.toReference()).stream())
			.collect(Collectors.toList())));
		// Sample report time is assigned at import. The specimen dates come from the fixture.
		actual.path("samples").forEach(sample -> ((ObjectNode) sample).remove("reportDateTime"));
		removeGeneratedFields(actual, caseUuid.split("-")[0]);
		return actual;
	}

	private static void removeGeneratedFields(JsonNode node, String caseIdPrefix) {
		if (node.isObject()) {
			ObjectNode object = (ObjectNode) node;
			object.remove(GENERATED_FIELDS);
			// Case and sample reference captions embed the generated case ID.
			if (object.path("caption").isTextual()) {
				object.put("caption", object.get("caption").asText().replace("(" + caseIdPrefix + ")", "(case)"));
			}
		}
		node.forEach(child -> removeGeneratedFields(child, caseIdPrefix));
	}

	private static void assertExpectedFields(JsonNode expected, JsonNode actual, String path) {
		if (expected.isObject()) {
			assertTrue(actual.isObject(), path);
			expected.fields().forEachRemaining(field -> assertExpectedFields(field.getValue(), actual.path(field.getKey()), path + "." + field.getKey()));
		} else if (expected.isArray()) {
			assertTrue(actual.isArray(), path);
			assertEquals(expected.size(), actual.size(), path);
			for (int i = 0; i < expected.size(); i++) {
				assertExpectedFields(expected.get(i), actual.get(i), path + "[" + i + "]");
			}
		} else {
			assertEquals(expected, actual, path);
		}
	}
}
