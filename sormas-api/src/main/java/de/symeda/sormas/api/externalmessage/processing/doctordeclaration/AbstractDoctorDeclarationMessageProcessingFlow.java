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

package de.symeda.sormas.api.externalmessage.processing.doctordeclaration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.activityascase.ActivityAsCaseDto;
import de.symeda.sormas.api.activityascase.ActivityAsCaseType;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseOutcome;
import de.symeda.sormas.api.caze.InvestigationStatus;
import de.symeda.sormas.api.caze.Trimester;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.clinicalcourse.HealthConditionsDto;
import de.symeda.sormas.api.epidata.EpiDataDto;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.exposure.ExposureType;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageStatus;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.processing.AbstractMessageProcessingFlowBase;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageMapper;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingFacade;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.HospitalizationReasonType;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.sample.SampleSimilarityCriteria;
import de.symeda.sormas.api.symptoms.SymptomsComparisonHelper;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.therapy.TreatmentReferenceDto;
import de.symeda.sormas.api.therapy.TreatmentType;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DtoCopyHelper;
import de.symeda.sormas.api.utils.DtoUserDefinedValuesHelper;
import de.symeda.sormas.api.utils.ValueUtils;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.api.utils.dataprocessing.flow.FlowThen;

/**
 * Abstract class defining the flow of processing a lab message allowing to
 * choose between multiple options like create or select a
 * case/contact/event participant and then create or update a sample with
 * pathogen tests
 * The flow is coded in the `run` method.
 */
public abstract class AbstractDoctorDeclarationMessageProcessingFlow extends AbstractMessageProcessingFlowBase {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private enum CaseSyncSection {
		CASE_DATA,
		HEALTH_CONDITIONS,
		SYMPTOMS,
		ACTIVITIES_AS_CASE,
		EXPOSURES,
		HOSPITALIZATION
	}

	private static final List<CaseSyncSection> CASE_SYNC_SECTIONS = List.of(
		CaseSyncSection.CASE_DATA,
		CaseSyncSection.HEALTH_CONDITIONS,
		CaseSyncSection.SYMPTOMS,
		CaseSyncSection.ACTIVITIES_AS_CASE,
		CaseSyncSection.EXPOSURES,
		CaseSyncSection.HOSPITALIZATION);

	protected AbstractDoctorDeclarationMessageProcessingFlow(
		ExternalMessageDto externalMessage,
		UserDto user,
		ExternalMessageMapper mapper,
		ExternalMessageProcessingFacade processingFacade) {
		super(user, externalMessage, mapper, processingFacade);
	}

	@Override
	protected FlowThen<ExternalMessageProcessingResult> doPickOrCreateSamplesFlow(
		Consumer<SampleSimilarityCriteria> addSampleSearchCriteria,
		BiFunction<Integer, ExternalMessageProcessingResult, CompletionStage<ProcessingResult<ExternalMessageProcessingResult>>> createSampleAndPathogenTests,
		FlowThen<ExternalMessageProcessingResult> flow) {

		// We use the non null safe sample reports list in case no samples reports were created following DD parsing
		final List<SampleReportDto> sampleReports = getExternalMessage().getSampleReports();

		if (sampleReports == null || sampleReports.isEmpty()) {
			// Just do nothing
			return flow.then(ProcessingResult::asCompletedFuture);
		}

		// The sample report is not null or empty, we need to check if any tests exists or there are just empty reports
		final boolean hasTests = sampleReports.stream().anyMatch(report -> report.getTestReports() != null && !report.getTestReports().isEmpty());
		if (!hasTests && getExternalMessage().getExternalMessageCaseData() == null) {
			// Just do nothing
			return flow.then(ProcessingResult::asCompletedFuture);
		}

		// Just proceed with the default implementation
		return super.doPickOrCreateSamplesFlow(addSampleSearchCriteria, createSampleAndPathogenTests, flow);
	}

	/**
	 * Marks the external message as processed and updates its status.
	 *
	 * @param externalMessage
	 *            The external message to mark as processed.
	 * @param result
	 *            The processing result.
	 * @param surveillanceReport
	 *            The associated surveillance report, if any.
	 */
	protected void markExternalMessageAsProcessed(
		ExternalMessageDto externalMessage,
		ProcessingResult<ExternalMessageProcessingResult> result,
		SurveillanceReportDto surveillanceReport) {

		if (surveillanceReport != null) {
			externalMessage.setSurveillanceReport(surveillanceReport.toReference());
		}

		final CaseDataDto caze = result.getData() != null ? result.getData().getCase() : null;
		if (caze != null && externalMessage.getExternalMessageCaseData() == null) {
			saveTreatments(caze, externalMessage);
		}

		externalMessage.setStatus(ExternalMessageStatus.PROCESSED);
		externalMessage.setChangeDate(new Date());
		getExternalMessageProcessingFacade().saveExternalMessage(externalMessage);
	}

	/**
	 * Saves the treatments of the external message on the therapy of the case and links the first one to the external message.
	 * A treatment needs the case therapy, so it can only be created once the case exists.
	 *
	 * @param caze
	 *            The case the external message was processed into.
	 * @param externalMessage
	 *            The external message containing the treatments as JSON.
	 */
	protected void saveTreatments(CaseDataDto caze, ExternalMessageDto externalMessage) {

		if (isEmptyJson(externalMessage.getTreatments()) || externalMessage.getTreatment() != null) {
			return;
		}

		if (caze.getTherapy() == null) {
			logger.warn("[SAVE TREATMENTS] Case with UUID {} has no therapy, treatments are not saved.", caze.getUuid());
			return;
		}

		if (!getExternalMessageProcessingFacade().hasAllUserRights(UserRight.TREATMENT_CREATE)) {
			logger
				.warn("[SAVE TREATMENTS] User is not allowed to create treatments, treatments are not saved for case with UUID {}.", caze.getUuid());
			return;
		}

		for (TreatmentDto treatment : readTreatments(externalMessage, caze)) {
			final TreatmentDto newTreatment = TreatmentDto.build(caze.getTherapy().toReference());
			newTreatment.setTreatmentType(treatment.getTreatmentType());
			newTreatment.setTreatmentDetails(treatment.getTreatmentDetails());
			newTreatment.setTypeOfDrug(treatment.getTypeOfDrug());
			newTreatment.setDose(treatment.getDose());
			newTreatment.setRoute(treatment.getRoute());
			newTreatment.setRouteDetails(treatment.getRouteDetails());
			newTreatment.setExecutingClinician(treatment.getExecutingClinician());
			newTreatment.setAdditionalNotes(treatment.getAdditionalNotes());
			if (treatment.getTreatmentDateTime() != null) {
				newTreatment.setTreatmentDateTime(treatment.getTreatmentDateTime());
			}

			final TreatmentDto savedTreatment = getExternalMessageProcessingFacade().saveTreatment(newTreatment);
			if (externalMessage.getTreatment() == null) {
				externalMessage.setTreatment(new TreatmentReferenceDto(savedTreatment.getUuid()));
			}
		}
	}

	/**
	 * Additional logic for updating the surveillance report in case of a doctor declaration.
	 * Updates the date of diagnosis and treatment fields.
	 * 
	 * @param surveillanceReport
	 *            The surveillance report to update.
	 * @param externalMessage
	 *            The external message containing the additional data.
	 * @param caze
	 *            The case containing the additional data.
	 */
	@Override
	protected void updateSurveillanceReportAdditionalData(
		SurveillanceReportDto surveillanceReport,
		ExternalMessageDto externalMessage,
		CaseDataDto caze) {
		super.updateSurveillanceReportAdditionalData(surveillanceReport, externalMessage, caze);

		// Make sure we update the date of diagnosis which is relevant for doctor declarations
		surveillanceReport.setDateOfDiagnosis(externalMessage.getDiagnosticDate());

		// Make sure we update the treatment fields which is relevant for doctor declarations
		surveillanceReport.setTreatmentStarted(externalMessage.getTreatmentStarted());
		surveillanceReport.setTreatmentStartDate(externalMessage.getTreatmentStartedDate());
		surveillanceReport.setTreatmentNotApplicable(Boolean.TRUE.equals(externalMessage.getTreatmentNotApplicable()));

		readTreatments(externalMessage, caze).stream()
			.filter(treatment -> TreatmentType.DRUG_INTAKE == treatment.getTreatmentType())
			.findFirst()
			.ifPresent(treatment -> {
				surveillanceReport.setTreatment(treatment.getTreatmentDetails());
				surveillanceReport.setNumberOfDoses(treatment.getDose());
				surveillanceReport.setFirstDoseDate(treatment.getTreatmentDateTime());
			});
	}

	private List<TreatmentDto> readTreatments(ExternalMessageDto externalMessage, CaseDataDto caze) {
		if (isEmptyJson(externalMessage.getTreatments())) {
			return List.of();
		}
		try {
			return deserializeEmbeddedList(externalMessage.getTreatments(), new TypeReference<List<TreatmentDto>>() {
			});
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Failed to process treatments for case with UUID " + caze.getUuid(), e);
		}
	}

	/**
	 * Custom logic to execute after building a case.
	 *
	 * @param caseDto
	 *            The case data transfer object.
	 * @param externalMessageDto
	 *            The external message data transfer object.
	 */
	@Override
	protected void postBuildCase(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {

		logger.debug("[POST BUILD CASE] Processing case with UUID: {}", caseDto.getUuid());

		for (CaseSyncSection section : CASE_SYNC_SECTIONS) {
			applyCaseSection(caseDto, externalMessageDto, section, false);
		}

		caseDto.setInvestigationStatus(InvestigationStatus.PENDING);
		caseDto.setOutcome(CaseOutcome.NO_OUTCOME);
	}

	/**
	 * Sets radiography compatibility and other diagnostic criteria for the case from the external message.
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing diagnostic data.
	 */
	protected void postBuildCaseData(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {

		caseDto.setCaseClassification(
			externalMessageDto.getCaseClassification() != null ? externalMessageDto.getCaseClassification() : caseDto.getCaseClassification());
		caseDto.setRadiographyCompatibility(externalMessageDto.getRadiographyCompatibility());
		caseDto.setOtherDiagnosticCriteria(externalMessageDto.getOtherDiagnosticCriteria());

		caseDto.setTreatmentStarted(externalMessageDto.getTreatmentStarted());
		caseDto.setTreatmentStartDate(externalMessageDto.getTreatmentStartedDate());
		caseDto.setTreatmentNotApplicable(Boolean.TRUE.equals(externalMessageDto.getTreatmentNotApplicable()));

		if (externalMessageDto.getCasePregnant() != null) {
			caseDto.setPregnant(externalMessageDto.getCasePregnant());
		}
		if (externalMessageDto.getCaseTrimester() != null) {
			caseDto.setTrimester(externalMessageDto.getCaseTrimester());
		}

	}

	/**
	 * Sets health conditions for the case from the external message.
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing health condition data.
	 */
	protected void postBuildHealthConditions(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {
		final HealthConditionsDto healthConditionsDto =
			caseDto.getHealthConditions() != null ? caseDto.getHealthConditions() : HealthConditionsDto.build();

		if (Disease.TUBERCULOSIS.equals(externalMessageDto.getDisease())) {
			postBuildTuberculosisHealthConditions(healthConditionsDto, externalMessageDto);
		} else if (Disease.MALARIA.equals(externalMessageDto.getDisease())) {
			postBuildMalariaHealthConditions(healthConditionsDto, externalMessageDto);
		} else if (Disease.SYPHILIS.equals(externalMessageDto.getDisease())) {
			postBuildSyphilisHealthConditions(healthConditionsDto, externalMessageDto);
		} else {
			logger.debug("[POST BUILD HEALTH CONDITIONS] Health conditions not set for case. Disease: {}", externalMessageDto.getDisease());
		}

		// we need to set it in case it is newly created
		caseDto.setHealthConditions(healthConditionsDto);
	}

	private void postBuildSyphilisHealthConditions(HealthConditionsDto healthConditionsDto, ExternalMessageDto externalMessageDto) {
		healthConditionsDto.setHivStatus(externalMessageDto.getHivStatus());
		healthConditionsDto.setStiProphylaxis(externalMessageDto.getStiProphylaxis());
	}

	/**
	 * Sets malaria-specific health conditions for the case from the external message.
	 * 
	 * @param healthConditionsDto
	 * 
	 * @param externalMessageDto
	 */
	private void postBuildMalariaHealthConditions(HealthConditionsDto healthConditionsDto, ExternalMessageDto externalMessageDto) {
		healthConditionsDto.setMalaria(externalMessageDto.getMalaria());
		healthConditionsDto.setMalariaInfectedYear(externalMessageDto.getMalariaInfectedYear());
		logger.debug(
			"[POST BUILD HEALTH CONDITIONS] Malaria health conditions set for case. Malaria: {}, Malaria Infected Year: {}",
			externalMessageDto.getMalaria(),
			externalMessageDto.getMalariaInfectedYear());
	}

	/**
	 * Sets tuberculosis-specific health conditions for the case from the external message.
	 *
	 * @param healthConditionsDto
	 *            The health conditions data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing tuberculosis health condition data.
	 */
	protected void postBuildTuberculosisHealthConditions(HealthConditionsDto healthConditionsDto, ExternalMessageDto externalMessageDto) {
		healthConditionsDto.setTuberculosis(externalMessageDto.getTuberculosis());
		healthConditionsDto.setHiv(externalMessageDto.getHiv());
		healthConditionsDto.setHivArt(externalMessageDto.getHivArt());
		healthConditionsDto.setTuberculosisInfectionYear(externalMessageDto.getTuberculosisInfectionYear());
		healthConditionsDto.setPreviousTuberculosisTreatment(externalMessageDto.getPreviousTuberculosisTreatment());
		healthConditionsDto.setComplianceWithTreatment(externalMessageDto.getComplianceWithTreatment());

		logger.debug(
			"[POST BUILD HEALTH CONDITIONS] Tuberculosis health conditions set for case. Tuberculosis: {}, HIV: {}, HIV ART: {}, Infection Year: {}, Previous Treatment: {}, Compliance: {}",
			externalMessageDto.getTuberculosis(),
			externalMessageDto.getHiv(),
			externalMessageDto.getHivArt(),
			externalMessageDto.getTuberculosisInfectionYear(),
			externalMessageDto.getPreviousTuberculosisTreatment(),
			externalMessageDto.getComplianceWithTreatment());
	}

	/**
	 * Sets the symptoms for the case from the external message, if present.
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing symptom data.
	 */
	protected void postBuildCaseSymptoms(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {
		applyCaseSymptoms(caseDto, externalMessageDto);
		logger.debug("[POST BUILD CASE] Symptoms set for case with UUID: {}", caseDto.getUuid());
	}

	@Override
	protected CaseDataDto prepareSelectedCase(CaseDataDto caze, ExternalMessageDto externalMessage) {
		List<CaseSyncSection> sectionsToSync = new ArrayList<>();

		for (CaseSyncSection section : CASE_SYNC_SECTIONS) {
			if (hasExternalCaseSectionData(section, externalMessage) && !hasAnyUserDefinedCaseSectionValues(section, caze, externalMessage)) {
				sectionsToSync.add(section);
			}

		}

		for (CaseSyncSection section : sectionsToSync) {
			applyCaseSection(caze, externalMessage, section, true);
		}

		boolean diseaseDetailsAdded = fillMissingDiseaseDetails(caze, externalMessage);
		return diseaseDetailsAdded || !sectionsToSync.isEmpty() ? getExternalMessageProcessingFacade().saveCase(caze) : caze;
	}

	private void applyCaseSection(CaseDataDto caseDto, ExternalMessageDto externalMessageDto, CaseSyncSection section, boolean selectedCase) {
		switch (section) {
		case CASE_DATA:
			postBuildCaseData(caseDto, externalMessageDto);
			break;
		case HEALTH_CONDITIONS:
			postBuildHealthConditions(caseDto, externalMessageDto);
			break;
		case SYMPTOMS:
			postBuildCaseSymptoms(caseDto, externalMessageDto);
			break;
		case ACTIVITIES_AS_CASE:
			postBuildActivitiesAsCase(caseDto, externalMessageDto);
			break;
		case EXPOSURES:
			postBuildExposure(caseDto, externalMessageDto);
			break;
		case HOSPITALIZATION:
			postBuildHospitalization(caseDto, externalMessageDto);
			break;
		default:
			throw new IllegalStateException("Unhandled case sync section: " + section);
		}
	}

	private void applyCaseSymptoms(CaseDataDto caze, ExternalMessageDto externalMessage) {
		SymptomsDto caseSymptoms = caze.getSymptoms();
		if (caseSymptoms == null) {
			caseSymptoms = SymptomsDto.build();
			caze.setSymptoms(caseSymptoms);
		}

		if (externalMessage.getCaseSymptoms() == null) {
			return;
		}

		DtoCopyHelper.copyDtoValues(caseSymptoms, externalMessage.getCaseSymptoms(), true, "uuid");
	}

	private boolean hasExternalCaseSectionData(CaseSyncSection section, ExternalMessageDto externalMessage) {
		switch (section) {
		case CASE_DATA:
			return hasExternalCaseData(externalMessage);
		case HEALTH_CONDITIONS:
			return hasExternalHealthConditionsData(externalMessage);
		case SYMPTOMS:
			return hasExternalSymptomsData(externalMessage);
		case ACTIVITIES_AS_CASE:
			return hasExternalActivitiesAsCaseData(externalMessage);
		case EXPOSURES:
			return hasExternalExposureData(externalMessage);
		case HOSPITALIZATION:
			return hasExternalHospitalizationData(externalMessage);
		default:
			throw new IllegalStateException("Unhandled case sync section: " + section);
		}
	}

	private boolean hasAnyUserDefinedCaseSectionValues(CaseSyncSection section, CaseDataDto caze, ExternalMessageDto externalMessage) {
		switch (section) {
		case CASE_DATA:
			return hasAnyUserDefinedCaseDataValues(caze);
		case HEALTH_CONDITIONS:
			return hasAnyUserDefinedCaseHealthConditionsValues(caze, externalMessage);
		case SYMPTOMS:
			return hasAnyUserDefinedCaseSymptomsValues(caze);
		case ACTIVITIES_AS_CASE:
			return hasAnyUserDefinedCaseActivitiesAsCaseValues(caze);
		case EXPOSURES:
			return hasAnyUserDefinedCaseExposureValues(caze);
		case HOSPITALIZATION:
			return hasAnyUserDefinedCaseHospitalizationValues(caze);
		default:
			throw new IllegalStateException("Unhandled case sync section: " + section);
		}
	}

	private boolean hasExternalSymptomsData(ExternalMessageDto externalMessage) {
		return externalMessage.getCaseSymptoms() != null && SymptomsComparisonHelper.hasAnyUserDefinedSymptoms(externalMessage.getCaseSymptoms());
	}

	private boolean hasExternalCaseData(ExternalMessageDto externalMessage) {
		return externalMessage.getCaseClassification() != null
			|| externalMessage.getRadiographyCompatibility() != null
			|| StringUtils.isNotBlank(externalMessage.getOtherDiagnosticCriteria())
			|| externalMessage.getTreatmentStarted() != null
			|| externalMessage.getTreatmentStartedDate() != null
			|| externalMessage.getTreatmentNotApplicable() != null
			|| externalMessage.getCasePregnant() != null
			|| externalMessage.getCaseTrimester() != null;
	}

	private boolean hasExternalHealthConditionsData(ExternalMessageDto externalMessage) {
		Disease currentDisease = externalMessage.getDisease();
		if (Disease.TUBERCULOSIS.equals(currentDisease)) {
			return externalMessage.getTuberculosis() != null
				|| externalMessage.getHiv() != null
				|| externalMessage.getHivArt() != null
				|| externalMessage.getTuberculosisInfectionYear() != null
				|| externalMessage.getPreviousTuberculosisTreatment() != null
				|| externalMessage.getComplianceWithTreatment() != null;
		}

		if (Disease.MALARIA.equals(currentDisease)) {
			return externalMessage.getMalaria() != null || externalMessage.getMalariaInfectedYear() != null;
		}

		if (Disease.SYPHILIS.equals(currentDisease)) {
			return ObjectUtils.anyNotNull(externalMessage.getHivStatus(), externalMessage.getStiProphylaxis());
		}

		return false;
	}

	private boolean hasExternalHospitalizationData(ExternalMessageDto externalMessage) {
		return StringUtils.isNotBlank(externalMessage.getHospitalizationFacilityName())
			|| StringUtils.isNotBlank(externalMessage.getHospitalizationFacilityExternalId())
			|| StringUtils.isNotBlank(externalMessage.getHospitalizationFacilityDepartment())
			|| externalMessage.getAdmittedToHealthFacility() != null
			|| externalMessage.getHospitalizationAdmissionDate() != null
			|| externalMessage.getHospitalizationDischargeDate() != null;
	}

	protected boolean hasExternalExposureData(ExternalMessageDto externalMessage) {
		boolean hasAirportWorker = externalMessage.getAirportWorker() != null;
		boolean hasHealthCareProfessional = externalMessage.getHealthcareProfessional() != null;
		boolean hasModeOfTransmission = externalMessage.getModeOfTransmission() != null;
		boolean hasModeOfTransmissionType = StringUtils.isNotBlank(externalMessage.getModeOfTransmissionType());
		return !isEmptyJson(externalMessage.getExposures())
			|| hasAirportWorker
			|| hasHealthCareProfessional
			|| hasModeOfTransmission
			|| hasModeOfTransmissionType
			|| externalMessage.getProbableRouteOfTransmission() != null
			|| StringUtils.isNotBlank(externalMessage.getProbableRouteOfTransmissionOther())
			|| externalMessage.getSexWorker() != null
			|| StringUtils.isNotBlank(externalMessage.getSexWorkerOther())
			|| externalMessage.getContactWithSexWorker() != null
			|| StringUtils.isNotBlank(externalMessage.getContactWithSexWorkerOther())
			|| ValueUtils.anyNonNullOrStringNotEmpty(
				externalMessage.getProbableRouteOfTransmission(),
				externalMessage.getMotherCitizenship(),
				externalMessage.getMotherCountryOfBirth());
	}

	protected boolean hasExternalActivitiesAsCaseData(ExternalMessageDto externalMessage) {
		return !isEmptyJson(externalMessage.getActivitiesAsCase());
	}

	private boolean hasAnyUserDefinedCaseSymptomsValues(CaseDataDto caze) {
		return SymptomsComparisonHelper.hasAnyUserDefinedSymptoms(caze.getSymptoms());
	}

	private boolean hasAnyUserDefinedCaseDataValues(CaseDataDto caze) {
		return (caze.getCaseClassification() != null && !CaseClassification.NOT_CLASSIFIED.equals(caze.getCaseClassification()))
			|| caze.getRadiographyCompatibility() != null
			|| StringUtils.isNotBlank(caze.getOtherDiagnosticCriteria())
			|| (caze.getTreatmentStarted() != null && caze.getTreatmentStarted() != YesNoUnknown.UNKNOWN)
			|| caze.getTreatmentStartDate() != null
			|| caze.isTreatmentNotApplicable()
			|| (caze.getPregnant() != null && caze.getPregnant() != YesNoUnknown.UNKNOWN)
			|| (caze.getTrimester() != null && caze.getTrimester() != Trimester.UNKNOWN);
	}

	private boolean hasAnyUserDefinedCaseHealthConditionsValues(CaseDataDto caze, ExternalMessageDto externalMessage) {
		HealthConditionsDto healthConditions = caze.getHealthConditions();
		if (healthConditions == null) {
			return false;
		}

		if (Disease.TUBERCULOSIS.equals(externalMessage.getDisease())) {
			return healthConditions.getTuberculosis() != null
				|| healthConditions.getHiv() != null
				|| healthConditions.getHivArt() != null
				|| healthConditions.getTuberculosisInfectionYear() != null
				|| healthConditions.getPreviousTuberculosisTreatment() != null
				|| healthConditions.getComplianceWithTreatment() != null;
		}

		if (Disease.MALARIA.equals(externalMessage.getDisease())) {
			return healthConditions.getMalaria() != null || healthConditions.getMalariaInfectedYear() != null;
		}

		return false;
	}

	private boolean hasAnyUserDefinedCaseHospitalizationValues(CaseDataDto caze) {
		return DtoUserDefinedValuesHelper.hasAnyUserDefinedValuesIgnoringUnknown(caze.getHospitalization(), HospitalizationDto.class)
			|| (caze.getHealthFacility() != null && !FacilityDto.NONE_FACILITY_UUID.equals(caze.getHealthFacility().getUuid()))
			|| StringUtils.isNotBlank(caze.getDepartment());
	}

	private boolean hasAnyUserDefinedCaseExposureValues(CaseDataDto caze) {
		return DtoUserDefinedValuesHelper.hasAnyUserDefinedValuesIgnoringUnknown(
			caze.getEpiData(),
			EpiDataDto.class,
			List.of(EpiDataDto.ACTIVITY_AS_CASE_DETAILS_KNOWN, EpiDataDto.ACTIVITIES_AS_CASE));
	}

	private boolean hasAnyUserDefinedCaseActivitiesAsCaseValues(CaseDataDto caze) {
		EpiDataDto epiData = caze.getEpiData();
		if (epiData == null) {
			return false;
		}

		// we only test for activityAsCaseDetailsKnown because activities as case list is only reachable if it is set to yes/no
		return epiData.getActivityAsCaseDetailsKnown() != null && !YesNoUnknown.UNKNOWN.equals(epiData.getActivityAsCaseDetailsKnown());
	}

	@Override
	protected boolean hasCaseDataMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.CASE_DATA, caze, externalMessage);
	}

	@Override
	protected boolean hasCaseHealthConditionsMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.HEALTH_CONDITIONS, caze, externalMessage);
	}

	@Override
	protected boolean hasCaseSymptomsMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.SYMPTOMS, caze, externalMessage);
	}

	@Override
	protected boolean hasCaseHospitalizationMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.HOSPITALIZATION, caze, externalMessage);
	}

	@Override
	protected boolean hasCaseExposuresMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.EXPOSURES, caze, externalMessage);
	}

	@Override
	protected boolean hasCaseActivitiesAsCaseMismatch(CaseDataDto caze, ExternalMessageDto externalMessage) {
		return hasCaseSectionMismatch(CaseSyncSection.ACTIVITIES_AS_CASE, caze, externalMessage);
	}

	private boolean hasCaseSectionMismatch(CaseSyncSection section, CaseDataDto caze, ExternalMessageDto externalMessage) {
		boolean mismatch = hasExternalCaseSectionData(section, externalMessage) && hasAnyUserDefinedCaseSectionValues(section, caze, externalMessage);

		if (mismatch) {
			logger.debug("[MESSAGE PROCESSING] {} mismatch detected for existing case with UUID: {}", section, caze.getUuid());
		}

		return mismatch;
	}

	/**
	 * Sets the activities as case for the case from the external message, if present.
	 * <p>
	 * This method deserializes the activities as case from a JSON string in the external message
	 * into a list of {@link ActivityAsCaseDto} objects. Each activity is built and copied, and if
	 * the activity type is missing, it is set to {@link ActivityAsCaseType#UNKNOWN}.
	 * If there are activities, the {@code activityAsCaseDetailsKnown} field is set to {@link YesNoUnknown#YES}.
	 * </p>
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing activities as case data in JSON format.
	 */
	protected void postBuildActivitiesAsCase(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {

		if (externalMessageDto.getActivitiesAsCase() != null && !externalMessageDto.getActivitiesAsCase().isEmpty()) {
			final ArrayList<ActivityAsCaseDto> activitiesAsCase = new ArrayList<>();
			final List<ActivityAsCaseDto> deserialActivityAsCaseDtos;

			try {
				deserialActivityAsCaseDtos =
					deserializeEmbeddedList(externalMessageDto.getActivitiesAsCase(), new TypeReference<List<ActivityAsCaseDto>>() {
					});
			} catch (JsonProcessingException e) {
				throw new IllegalStateException("Failed to process activities as case for case with UUID " + caseDto.getUuid(), e);
			}

			for (ActivityAsCaseDto activityAsCaseDto : deserialActivityAsCaseDtos) {
				ActivityAsCaseDto newActivityAsCase = ActivityAsCaseDto.build(activityAsCaseDto.getActivityAsCaseType());
				if (newActivityAsCase.getActivityAsCaseType() == null) {
					newActivityAsCase.setActivityAsCaseType(ActivityAsCaseType.UNKNOWN);
				}
				DtoCopyHelper.copyDtoValues(newActivityAsCase, activityAsCaseDto, true, "uuid");
				activitiesAsCase.add(newActivityAsCase);
			}

			if (!activitiesAsCase.isEmpty()) {
				EpiDataDto epiData = caseDto.getEpiData();
				if (epiData == null) {
					epiData = EpiDataDto.build();
					caseDto.setEpiData(epiData);
				}

				epiData.setActivityAsCaseDetailsKnown(YesNoUnknown.YES);
				epiData.setActivitiesAsCase(activitiesAsCase);
			}

		} else {
			logger.debug("[POST BUILD CASE] No activities to set for case with UUID: {}", caseDto.getUuid());
		}
	}

	/**
	 * Sets the exposure information for the case from the external message, if present.
	 * <p>
	 * This method deserializes the exposures from a JSON string in the external message
	 * into a list of {@link ExposureDto} objects. Each exposure is built and copied, and if
	 * the exposure type is missing, it is set to {@link ExposureType#UNKNOWN}.
	 * If there are exposures, the {@code exposureDetailsKnown} field is set to {@link YesNoUnknown#YES}.
	 * </p>
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing exposure data in JSON format.
	 */
	protected void postBuildExposure(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {
		EpiDataDto epiData = caseDto.getEpiData();
		if (epiData == null) {
			epiData = EpiDataDto.build();
			caseDto.setEpiData(epiData);
		}

		epiData.setAirportWorker(externalMessageDto.getAirportWorker());
		epiData.setHealthcareProfessional(externalMessageDto.getHealthcareProfessional());
		epiData.setModeOfTransmission(externalMessageDto.getModeOfTransmission());
		epiData.setModeOfTransmissionType(externalMessageDto.getModeOfTransmissionType());
		epiData.setProbableRouteOfTransmission(externalMessageDto.getProbableRouteOfTransmission());
		epiData.setContactWithSexWorker(externalMessageDto.getContactWithSexWorker());
		epiData.setContactWithSexWorkerOther(externalMessageDto.getContactWithSexWorkerOther());
		epiData.setSexWorkerOther(externalMessageDto.getSexWorkerOther());
		epiData.setSexWorker(externalMessageDto.getSexWorker());
		epiData.setProbableRouteOfTransmissionOther(externalMessageDto.getProbableRouteOfTransmissionOther());
		epiData.setMotherCitizenship(externalMessageDto.getMotherCitizenship());
		epiData.setMotherCountryOfBirth(externalMessageDto.getMotherCountryOfBirth());
		epiData.setInfectionSource(externalMessageDto.getInfectionSource());
		epiData.setInfectionSourceText(externalMessageDto.getInfectionSourceText());

		if (externalMessageDto.getExposures() != null && !externalMessageDto.getExposures().isEmpty()) {
			final ArrayList<ExposureDto> exposures = new ArrayList<>();
			final List<ExposureDto> deserialExposureDtos;

			try {
				deserialExposureDtos = deserializeEmbeddedList(externalMessageDto.getExposures(), new TypeReference<List<ExposureDto>>() {
				});
			} catch (JsonProcessingException e) {
				throw new IllegalStateException("Failed to process exposures for case with UUID " + caseDto.getUuid(), e);
			}

			for (ExposureDto exposureDto : deserialExposureDtos) {
				ExposureDto newExposure = ExposureDto.build(exposureDto.getExposureType());
				if (newExposure.getExposureType() == null) {
					newExposure.setExposureType(ExposureType.UNKNOWN);
				}
				DtoCopyHelper.copyDtoValues(newExposure, exposureDto, true, "uuid");
				exposures.add(newExposure);
			}

			if (!exposures.isEmpty()) {
				epiData.setExposureDetailsKnown(YesNoUnknown.YES);
				epiData.setExposures(exposures);
			}
		} else {
			logger.debug("[POST BUILD CASE] No exposures to set for case with UUID: {}", caseDto.getUuid());
		}
	}

	/**
	 * Sets the hospitalization information for the case from the external message, if present.
	 *
	 * @param caseDto
	 *            The case data transfer object to update.
	 * @param externalMessageDto
	 *            The external message containing hospitalization data.
	 */
	protected void postBuildHospitalization(CaseDataDto caseDto, ExternalMessageDto externalMessageDto) {

		final FacilityReferenceDto hospitalFacilityReference = getHospitalFacilityReference(externalMessageDto);

		if (!hasExternalHospitalizationData(externalMessageDto)) {
			logger.info("[POST BUILD HOSPITALIZATION] No hospitalization information found for case with UUID: {}.", caseDto.getUuid());
			return;
		}

		HospitalizationDto hospitalizationDto = caseDto.getHospitalization();
		if (hospitalizationDto == null) {
			hospitalizationDto = HospitalizationDto.build();
			caseDto.setHospitalization(hospitalizationDto);
			logger.debug("[POST BUILD HOSPITALIZATION] Hospitalization initialized for case with UUID: {}", caseDto.getUuid());
		}

		final FacilityDto hospitalFacility =
			hospitalFacilityReference != null ? getExternalMessageProcessingFacade().getFacilityByUuid(hospitalFacilityReference.getUuid()) : null;

		// In case the patient is admitted to a health facility, we need to set the case hospitalization details and quit early
		if (YesNoUnknown.YES.equals(externalMessageDto.getAdmittedToHealthFacility())) {
			hospitalizationDto.setAdmissionDate(externalMessageDto.getHospitalizationAdmissionDate());
			hospitalizationDto.setDischargeDate(externalMessageDto.getHospitalizationDischargeDate());
			hospitalizationDto.setAdmittedToHealthFacility(externalMessageDto.getAdmittedToHealthFacility());
			// we presume that the doctor declaration only reports hospitalizations relevant to the declared disease
			hospitalizationDto.setHospitalizationReason(HospitalizationReasonType.REPORTED_DISEASE);

			// we need to do a sanity check on discharge date
			// if the discharge date is before today's date, we need to handle it
			if (hospitalizationDto.getDischargeDate() != null && hospitalizationDto.getDischargeDate().before(new Date())) {
				hospitalizationDto.setCurrentlyHospitalized(YesNoUnknown.NO);
			} else {
				// the date is either null or in the future so we consider the patient currently hospitalized
				hospitalizationDto.setCurrentlyHospitalized(YesNoUnknown.YES);
			}

			caseDto.setDepartment(externalMessageDto.getHospitalizationFacilityDepartment());
			caseDto.setFacilityType(FacilityType.HOSPITAL);

			// if for whatever reason the hospital facility is not found, we quit early
			if (hospitalFacility == null) {
				logger.warn(
					"[POST BUILD HOSPITALIZATION] Hospital facility not found for case with UUID: {}. Hospitalization details will not be set.",
					caseDto.getUuid());
				return;
			}

			// we have a facility, so we set the responsible region, district and community
			caseDto.setResponsibleRegion(hospitalFacility.getRegion());
			caseDto.setResponsibleDistrict(hospitalFacility.getDistrict());
			caseDto.setResponsibleCommunity(hospitalFacility.getCommunity());
			caseDto.setHealthFacility(hospitalFacilityReference);

			return;
		}

		// the patient is not admitted to a health facility, so we create a previous hospitalization entry
		final PreviousHospitalizationDto previousHospitalization = new PreviousHospitalizationDto();
		previousHospitalization.setUuid(DataHelper.createUuid());

		// Here we set the admitted to health facility to yes, because currently he is not admitted to a health facility thus meaning that this is a previous hospitalization
		previousHospitalization.setAdmittedToHealthFacility(YesNoUnknown.YES);
		previousHospitalization.setAdmissionDate(externalMessageDto.getHospitalizationAdmissionDate());
		previousHospitalization.setDischargeDate(externalMessageDto.getHospitalizationDischargeDate());
		// we presume that the doctor declaration only reports hospitalizations relevant to the declared disease
		previousHospitalization.setHospitalizationReason(HospitalizationReasonType.REPORTED_DISEASE);

		if (hospitalFacility != null) {
			previousHospitalization.setRegion(hospitalFacility.getRegion());
			previousHospitalization.setDistrict(hospitalFacility.getDistrict());
			previousHospitalization.setCommunity(hospitalFacility.getCommunity());
			previousHospitalization.setHealthFacility(hospitalFacilityReference);
		}

		previousHospitalization.setHealthFacilityDepartment(externalMessageDto.getHospitalizationFacilityDepartment());

		if (hospitalizationDto.getPreviousHospitalizations() == null) {
			hospitalizationDto.setPreviousHospitalizations(List.of(previousHospitalization));
			return;
		}
		hospitalizationDto.getPreviousHospitalizations().add(previousHospitalization);
	}

	/**
	 * Custom logic to execute after building a person.
	 *
	 * @param personDto
	 *            The person data transfer object.
	 * @param externalMessageDto
	 *            The external message data transfer object.
	 */
	@Override
	protected void postBuildPerson(PersonDto personDto, ExternalMessageDto externalMessageDto) {
		// No additional actions needed for person data
	}

	/**
	 * Retrieves the hospital facility reference based on the external message data.
	 * It first tries to find the facility by external ID and then by name containing external ID.
	 *
	 * @param externalMessageDto
	 *            The external message containing hospitalization facility information.
	 * @return The facility reference DTO for the hospital, or null if not found.
	 */
	protected FacilityReferenceDto getHospitalFacilityReference(ExternalMessageDto externalMessageDto) {
		final String hospitalName =
			StringUtils.isNotBlank(externalMessageDto.getHospitalizationFacilityName()) ? externalMessageDto.getHospitalizationFacilityName() : "";

		final String hospitalExternalId = StringUtils.isNotBlank(externalMessageDto.getHospitalizationFacilityExternalId())
			? externalMessageDto.getHospitalizationFacilityExternalId()
			: "";

		FacilityReferenceDto hospitalFacilityReference = StringUtils.isNotBlank(hospitalExternalId)
			? getExternalMessageProcessingFacade().getHospitalFacilityReferenceByExternalId(hospitalExternalId)
			: null;

		// Search for a hospital facility containing the external ID in name if not found by external ID
		if (hospitalFacilityReference == null && StringUtils.isNotBlank(hospitalExternalId)) {
			final Pattern hospitalIdInNamePattern = Pattern.compile(
				"^(\\b" + Pattern.quote(hospitalExternalId) + "\\b)?.*?(\\b" + Pattern.quote(hospitalExternalId) + "\\b).*?$",
				Pattern.CASE_INSENSITIVE);
			hospitalFacilityReference = getExternalMessageProcessingFacade().getHospitalFacilityReferenceNameMatching(hospitalIdInNamePattern)
				.stream()
				.findFirst()
				.orElse(null);
		}

		// Search for a hospital facility containing the given name if not found by external ID
		if (hospitalFacilityReference == null && StringUtils.isNotBlank(hospitalName)) {
			final Pattern hospitalNamePattern = Pattern.compile(Pattern.quote(hospitalName), Pattern.CASE_INSENSITIVE);
			hospitalFacilityReference =
				getExternalMessageProcessingFacade().getHospitalFacilityReferenceNameMatching(hospitalNamePattern).stream().findFirst().orElse(null);
		}

		return hospitalFacilityReference;
	}

	public boolean isEmptyJson(String json) {
		if (StringUtils.isBlank(json)) {
			return true;
		}

		try {
			JsonNode node = OBJECT_MAPPER.readTree(json);
			return node.isNull() || ((node.isArray() || node.isObject()) && node.isEmpty());
		} catch (JsonProcessingException e) {
			return false; // Not valid JSON
		}
	}

	public <T> List<T> deserializeEmbeddedList(String jsonString, TypeReference<List<T>> typeReference) throws JsonProcessingException {
		if (StringUtils.isBlank(jsonString)) {
			return Collections.emptyList();
		}
		final List<T> list = OBJECT_MAPPER.readValue(jsonString, typeReference);
		if (list == null) {
			return Collections.emptyList();
		}
		return list;
	}

}
