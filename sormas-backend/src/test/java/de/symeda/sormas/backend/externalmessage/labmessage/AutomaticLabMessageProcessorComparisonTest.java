package de.symeda.sormas.backend.externalmessage.labmessage;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.TestReportDto;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.SampleMaterial;
import de.symeda.sormas.api.sample.SpecimenCondition;
import de.symeda.sormas.api.therapy.TreatmentCriteria;
import de.symeda.sormas.api.therapy.TreatmentIndexDto;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.backend.AbstractBeanTest;
import de.symeda.sormas.backend.TestDataCreator;

/**
 * Meant to compare APIs between new processing for External messages and old ones.
 */
public class AutomaticLabMessageProcessorComparisonTest extends AbstractBeanTest {

	private AutomaticLabMessageProcessor flow;

	private TestDataCreator.RDCF rdcf;
	private UserDto reportingUser;
	private FacilityDto lab;

	@Override
	public void init() {
		super.init();
		flow = getAutomaticLabMessageProcessingFlow();
		rdcf = creator.createRDCF();
		reportingUser = creator.createUser(rdcf, DefaultUserRole.SURVEILLANCE_OFFICER);
		lab = creator.createFacility("Lab", rdcf.region, rdcf.district, f -> {
			f.setType(FacilityType.LABORATORY);
			f.setExternalID("test-facility-ext-id-1");
		});
	}

	@Test
	void compare_automaticProcessing() {
		// PREPARE
		ExternalMessageDto flatExternalMessage = buildFlatExternalMessage();
		ProcessingResult<ExternalMessageProcessingResult> flatResult = runFlow(flatExternalMessage);
		assertTrue(flatResult.getStatus().isDone(), flatResult::toString);
		ExternalMessageDto nestedExternalMessage = buildNestedExternalMessage(flatExternalMessage, flatResult.getData());
		String flatCaseUuid = nestedExternalMessage.getExternalMessageCaseData().getCaseData().getUuid();
		// Exclude the source case from matching so the nested message exercises case creation.
		getCaseFacade().deleteWithContacts(flatCaseUuid, new DeletionDetails(DeletionReason.OTHER_REASON, "Replay the nested message"));

		// EXECUTE
		ProcessingResult<ExternalMessageProcessingResult> nestedResult = runFlow(nestedExternalMessage);

		// CHECK
		assertTrue(nestedResult.getStatus().isDone(), nestedResult::toString);
		assertTrue(nestedResult.getData().getSelectedCase().isNew());
		assertNotEquals(flatCaseUuid, nestedResult.getData().getCase().getUuid());
	}

	private ExternalMessageDto buildNestedExternalMessage(ExternalMessageDto flatMessage, ExternalMessageProcessingResult flatResult) {
		assertNotNull(flatResult.getCase(), "The flat message must create a case");
		CaseDataDto caze = getCaseFacade().getCaseDataByUuid(flatResult.getCase().getUuid());
		ExternalMessageDto nestedMessage = ExternalMessageDto.build();
		nestedMessage.setType(flatMessage.getType());
		nestedMessage.setMessageDateTime(flatMessage.getMessageDateTime());
		nestedMessage.setReportingUser(flatMessage.getReportingUser());
		nestedMessage.setReporterName(flatMessage.getReporterName());
		nestedMessage.setReporterExternalIds(flatMessage.getReporterExternalIds());
		nestedMessage.setReporterCity(flatMessage.getReporterCity());
		nestedMessage.setReporterPostalCode(flatMessage.getReporterPostalCode());
		nestedMessage.setAutomaticProcessingPossible(flatMessage.isAutomaticProcessingPossible());

		ExternalMessageCaseDataDto caseData = new ExternalMessageCaseDataDto();
		caseData.setCaseData(caze);
		caseData.setPerson(getPersonFacade().getByUuid(flatResult.getPerson().getUuid()));
		if (caze.getNotifier() != null) {
			caseData.setNotifier(getNotifierFacade().getByUuidAndTime(caze.getNotifier().getUuid(), caze.getNotifier().getVersionDate().toInstant()));
		}
		List<String> treatmentUuids = getTreatmentFacade().getIndexList(new TreatmentCriteria().therapy(caze.getTherapy().toReference()))
			.stream()
			.map(TreatmentIndexDto::getUuid)
			.collect(Collectors.toList());
		caseData.setTreatments(treatmentUuids.isEmpty() ? Collections.emptyList() : getTreatmentFacade().getByUuids(treatmentUuids));
		caseData.setSurveillanceReportDto(
			getSurveillanceReportFacade().getByCaseUuids(Collections.singletonList(caze.getUuid()))
				.stream()
				.filter(report -> report.getUuid().equals(flatMessage.getSurveillanceReport().getUuid()))
				.findFirst()
				.orElseThrow());
		caseData.setSampleReports(flatResult.getSamples().stream().map(selection -> {
			SampleReportDto report = org.apache.commons.lang3.SerializationUtils.clone(selection.getSampleReport());
			report.setUuid(de.symeda.sormas.api.utils.DataHelper.createUuid());
			report.setLabMessage(nestedMessage.toReference());
			report.setSample(null);
			for (TestReportDto testReport : report.getTestReports()) {
				testReport.setUuid(de.symeda.sormas.api.utils.DataHelper.createUuid());
				testReport.setSampleReport(report.toReference());
			}
			return report;
		}).collect(Collectors.toList()));
		nestedMessage.setExternalMessageCaseData(caseData);
		return nestedMessage;
	}

	private @NotNull ExternalMessageDto buildFlatExternalMessage() {
		ExternalMessageDto externalMessageDto = buildCommonExternalMessage();

		Date collectedAt = Date.from(externalMessageDto.getMessageDateTime().toInstant().minus(2, java.time.temporal.ChronoUnit.DAYS));
		Date diagnosedAt = Date.from(externalMessageDto.getMessageDateTime().toInstant().minus(1, java.time.temporal.ChronoUnit.DAYS));
		var country =
			de.symeda.sormas.backend.infrastructure.country.CountryFacadeEjb.toReferenceDto(creator.createCountry("Luxembourg", "LU", "442"));
		var no = de.symeda.sormas.api.utils.YesNoUnknown.NO;
		var yes = de.symeda.sormas.api.utils.YesNoUnknown.YES;

		externalMessageDto.setUuid(de.symeda.sormas.api.utils.DataHelper.createUuid());
		externalMessageDto.setCreationDate(externalMessageDto.getMessageDateTime());
		externalMessageDto.setChangeDate(externalMessageDto.getMessageDateTime());
		externalMessageDto.setStatus(de.symeda.sormas.api.externalmessage.ExternalMessageStatus.UNPROCESSED);
		externalMessageDto.setReportId("LAB-2026-00482");
		externalMessageDto.setReportMessageId("LAB-2026-00482-01");
		externalMessageDto.setReportingUser(reportingUser.toReference());
		externalMessageDto.setAssignee(reportingUser.toReference());
		externalMessageDto.setReporterName(lab.getName());
		externalMessageDto.setReporterExternalIds(Collections.singletonList(lab.getExternalID()));
		externalMessageDto.setReporterCity("Luxembourg");
		externalMessageDto.setReporterPostalCode("1210");
		externalMessageDto.setExternalMessageDetails("Final laboratory report from the outpatient clinic.");
		externalMessageDto.setCaseComments("Patient attended the clinic with dysuria.");

		externalMessageDto.setPersonFirstName("Claire");
		externalMessageDto.setPersonLastName("Weber");
		externalMessageDto.setPersonExternalId("PAT-00482");
		externalMessageDto.setPersonNationalHealthId("2001051400123");
		externalMessageDto.setPersonSex(de.symeda.sormas.api.person.Sex.FEMALE);
		externalMessageDto.setPersonPresentCondition(de.symeda.sormas.api.person.PresentCondition.DEAD);
		externalMessageDto.setPersonBirthDateDD(14);
		externalMessageDto.setPersonBirthDateMM(5);
		externalMessageDto.setPersonBirthDateYYYY(2001);
		externalMessageDto.setPersonBirthCountry(country);
		externalMessageDto.setPersonCitizenship(country);
		externalMessageDto.setPersonCountry(country);
		externalMessageDto.setPersonFacility(rdcf.facility);
		externalMessageDto.setPersonCity("Luxembourg");
		externalMessageDto.setPersonPostalCode("1210");
		externalMessageDto.setPersonStreet("Rue de la Gare");
		externalMessageDto.setPersonHouseNumber("12");
		externalMessageDto.setPersonPhone("+352621000482");
		externalMessageDto.setPersonPhoneNumberType(de.symeda.sormas.api.person.PhoneNumberType.MOBILE);
		externalMessageDto.setPersonEmail("claire.weber@example.test");
		externalMessageDto.setPersonGuardianFirstName("Marie");
		externalMessageDto.setPersonGuardianLastName("Weber");
		externalMessageDto.setPersonGuardianRelationship("Mother");
		externalMessageDto.setPersonGuardianPhone("+352621000483");
		externalMessageDto.setPersonGuardianEmail("marie.weber@example.test");
		externalMessageDto.setPersonOccupation("Library assistant");
		externalMessageDto.setPersonAdditionalDetails("Prefers contact by phone.");
		externalMessageDto
			.setAdditionalPersonContactDetails("[{\"personContactDetailType\":\"EMAIL\",\"contactInformation\":\"claire.secondary@example.test\"}]");
		externalMessageDto
			.setAdditionalPersonAddresses("[{\"street\":\"Rue des Fleurs\",\"houseNumber\":\"8\",\"postalCode\":\"1210\",\"city\":\"Luxembourg\"}]");
		externalMessageDto.setDeceasedDate(externalMessageDto.getMessageDateTime());
		externalMessageDto.setCauseOfDeath(de.symeda.sormas.api.person.CauseOfDeath.OTHER_CAUSE);
		externalMessageDto.setCauseOfDeathDisease(Disease.GONOCOCCAL_INFECTION);
		externalMessageDto.setCauseOfDeathDetails("Injuries following a road traffic collision.");

		var symptoms = de.symeda.sormas.api.symptoms.SymptomsDto.build();
		symptoms.setDysuria(de.symeda.sormas.api.symptoms.SymptomState.YES);
		externalMessageDto.setCaseSymptoms(symptoms);
		externalMessageDto.setCaseClassification(de.symeda.sormas.api.caze.CaseClassification.CONFIRMED);
		externalMessageDto.setCaseReportDate(externalMessageDto.getMessageDateTime());
		externalMessageDto.setDiagnosticDate(diagnosedAt);
		var variant = new de.symeda.sormas.api.disease.DiseaseVariant();
		variant.setValue("ST-1901");
		variant.setCaption("Sequence type ST-1901");
		externalMessageDto.setDiseaseVariant(variant);
		externalMessageDto.setDiseaseVariantDetails("Isolate sequence type ST-1901.");
		externalMessageDto.setSyphilisPresentation(de.symeda.sormas.api.caze.SyphilisPresentation.ACQUIRED);
		externalMessageDto.setStiProphylaxis(no);
		externalMessageDto.setCasePregnant(yes);
		externalMessageDto.setCaseTrimester(de.symeda.sormas.api.caze.Trimester.SECOND);
		externalMessageDto.setVaccinationStatus(de.symeda.sormas.api.caze.VaccinationStatus.UNKNOWN);
		externalMessageDto.setTreatmentStarted(yes);
		externalMessageDto.setTreatmentNotApplicable(false);
		externalMessageDto.setTreatmentStartedDate(diagnosedAt);
		externalMessageDto.setAdmittedToHealthFacility(yes);
		externalMessageDto.setHospitalizationFacilityName("Central Hospital");
		externalMessageDto.setHospitalizationFacilityExternalId("HOSP-001");
		externalMessageDto.setHospitalizationFacilityDepartment("Emergency medicine");
		externalMessageDto.setHospitalizationAdmissionDate(collectedAt);
		externalMessageDto.setHospitalizationDischargeDate(diagnosedAt);
		externalMessageDto.setRadiographyCompatibility(de.symeda.sormas.api.caze.RadiographyCompatibility.NOT_COMPATIBLE_WITH_TB);
		externalMessageDto.setOtherDiagnosticCriteria("Positive PCR result.");

		externalMessageDto.setNotifierFirstName("Anne");
		externalMessageDto.setNotifierLastName("Muller");
		externalMessageDto.setNotifierRegistrationNumber("MED-01842");
		externalMessageDto.setNotifierAddress("24 Rue de la Gare, L-1210 Luxembourg");
		externalMessageDto.setNotifierEmail("anne.muller@example.test");
		externalMessageDto.setNotifierPhone("+35227001842");
		externalMessageDto.setActivitiesAsCase("[{\"activityAsCaseType\":\"WORK\",\"description\":\"Worked a shift at the library\"}]");
		externalMessageDto.setExposures("[{\"exposureType\":\"SEXUAL_CONTACT\",\"description\":\"Contact with a regular partner\"}]");
		externalMessageDto
			.setTreatments("[{\"treatmentType\":\"DRUG_INTAKE\",\"treatmentDetails\":\"Antibiotic treatment documented by the clinic\"}]");
		externalMessageDto.setSurveillanceReport(
			new de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportReferenceDto(de.symeda.sormas.api.utils.DataHelper.createUuid()));
		externalMessageDto.setTreatment(
			new de.symeda.sormas.api.therapy.TreatmentReferenceDto(de.symeda.sormas.api.utils.DataHelper.createUuid(), "Antibiotic treatment"));

		externalMessageDto.setTuberculosis(yes);
		externalMessageDto.setTuberculosisInfectionYear(2015);
		externalMessageDto.setPreviousTuberculosisTreatment(yes);
		externalMessageDto.setComplianceWithTreatment(de.symeda.sormas.api.clinicalcourse.ComplianceWithTreatment.TREATMENT_COMPLETED);
		externalMessageDto.setTuberculosisDirectlyObservedTreatment(false);
		externalMessageDto.setTuberculosisMdrXdrTuberculosis(false);
		externalMessageDto.setTuberculosisBeijingLineage(false);
		externalMessageDto.setMalaria(yes);
		externalMessageDto.setMalariaInfectedYear(2019);
		externalMessageDto.setHiv(yes);
		externalMessageDto.setHivArt(yes);
		externalMessageDto.setHivStatus(de.symeda.sormas.api.clinicalcourse.HivStatus.POSITIVE);
		externalMessageDto.setAirportWorker(no);
		externalMessageDto.setHealthcareProfessional(no);
		externalMessageDto.setModeOfTransmission(de.symeda.sormas.api.exposure.ModeOfTransmission.SEXUAL);
		externalMessageDto.setModeOfTransmissionType("Intimate contact with a regular partner");
		externalMessageDto.setProbableRouteOfTransmission(de.symeda.sormas.api.epidata.ProbableRouteOfTransmission.HETEROSEXUAL_CONTACT);
		externalMessageDto.setProbableRouteOfTransmissionOther("Partner exposure reported during interview");
		externalMessageDto.setContactWithSexWorker(de.symeda.sormas.api.utils.YesNoUnknownOther.NO);
		externalMessageDto.setContactWithSexWorkerOther("Partner occupation could not be verified");
		externalMessageDto.setSexWorker(de.symeda.sormas.api.utils.YesNoUnknownOther.NO);
		externalMessageDto.setSexWorkerOther("Occasional work reported during interview");
		externalMessageDto.setMotherCountryOfBirth(country);
		externalMessageDto.setMotherCitizenship(country);
		externalMessageDto.setClusterIdentifier("STI-2026-014");
		externalMessageDto.setClusterType(de.symeda.sormas.api.epidata.ClusterType.OTHER);
		externalMessageDto.setClusterTypeText("Linked cases identified through partner notification");
		externalMessageDto.setClusterRelated(true);
		externalMessageDto.setInfectionSource(Collections.singleton(de.symeda.sormas.api.exposure.InfectionSource.OTHER));
		externalMessageDto.setInfectionSourceText("Known infected partner");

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
		testReport.setTestLabExternalIds(Collections.singletonList(lab.getExternalID()));
		testReport.setTestDateTime(diagnosedAt);
		testReport.setDateOfResult(diagnosedAt);
		testReport.setTestType(PathogenTestType.PCR_RT_PCR);
		testReport.setTestResult(PathogenTestResultType.POSITIVE);
		testReport.setTestResultVerified(true);
		testReport.setTestResultText("Neisseria gonorrhoeae detected.");
		sampleReport.setTestReports(Collections.singletonList(testReport));
		externalMessageDto.setSampleReports(Collections.singletonList(sampleReport));
		var surveyRequest =
			new de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseRequest().setExternalSurveyId("FOLLOW-UP-2026")
				.setExternalRespondentId("PAT-00482")
				.setResponseReceivedDate(diagnosedAt);
		var surveyResponse = new de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseWrapper().setRequest(surveyRequest);
		externalMessageDto
			.setSurveyResponseData(new de.symeda.sormas.api.externalmessage.survey.ExternalSurveyResponseData().setOriginal(surveyResponse));

		// This one can stay empty
		externalMessageDto.setExternalMessageCaseData(null);

		return externalMessageDto;
	}

	private ProcessingResult<ExternalMessageProcessingResult> runFlow(ExternalMessageDto labMessage) {
		try {
			return flow.processLabMessage(labMessage);
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException(e);
		}
	}

	private ExternalMessageDto buildCommonExternalMessage() {
		ExternalMessageDto externalMessage = new ExternalMessageDto();

		externalMessage.setType(ExternalMessageType.LAB_MESSAGE);
		externalMessage.setMessageDateTime(new Date());
		externalMessage.setDisease(Disease.GONOCOCCAL_INFECTION);

		externalMessage.setAutomaticProcessingPossible(true);

		return externalMessage;
	}

	private ExternalMessageDto createLegacyExternalMessage(Consumer<ExternalMessageDto> extraConfig) {
		return creator.createExternalMessage(externalMessage -> {
			externalMessage.setType(ExternalMessageType.LAB_MESSAGE);
			externalMessage.setMessageDateTime(new Date());
			externalMessage.setDisease(Disease.CORONAVIRUS);
			externalMessage.setReporterExternalIds(Collections.singletonList(lab.getExternalID()));

			SampleReportDto sampleReport = new SampleReportDto();
			sampleReport.setSampleDateTime(new Date());
			sampleReport.setSpecimenCondition(SpecimenCondition.ADEQUATE);
			sampleReport.setSampleMaterial(SampleMaterial.CRUST);

			TestReportDto testReport = new TestReportDto();
			testReport.setTestResult(PathogenTestResultType.PENDING);
			testReport.setTestDateTime(new Date());
			testReport.setTestType(PathogenTestType.PCR_RT_PCR);

			sampleReport.setTestReports(Collections.singletonList(testReport));
			externalMessage.setSampleReports(Collections.singletonList(sampleReport));

			externalMessage.setAutomaticProcessingPossible(true);

			if (extraConfig != null) {
				extraConfig.accept(externalMessage);
			}
		});
	}

}
