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

package de.symeda.sormas.backend.externalmessage;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.naming.CannotProceedException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Tuple;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Selection;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.api.ReferenceDto;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportReferenceDto;
import de.symeda.sormas.api.common.Page;
import de.symeda.sormas.api.common.progress.ProcessedEntity;
import de.symeda.sormas.api.common.progress.ProcessedEntityStatus;
import de.symeda.sormas.api.contact.ContactReferenceDto;
import de.symeda.sormas.api.customizableenum.CustomEnumNotFoundException;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.event.EventParticipantReferenceDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageAdapterFacade;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCriteria;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageFacade;
import de.symeda.sormas.api.externalmessage.ExternalMessageFetchResult;
import de.symeda.sormas.api.externalmessage.ExternalMessageIndexDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageReferenceDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageResult;
import de.symeda.sormas.api.externalmessage.ExternalMessageStatus;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.NewMessagesState;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.processing.ExternalMessageProcessingResult;
import de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseRequest;
import de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseWrapper;
import de.symeda.sormas.api.externalmessage.survey.ExternalSurveyResponseData;
import de.symeda.sormas.api.externalmessage.survey.PatchDictionary;
import de.symeda.sormas.api.externalmessage.survey.PatchField;
import de.symeda.sormas.api.externalmessage.survey.SurveyAsExternalMessageAdapterFacade;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.feature.FeatureTypeProperty;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.patch.DataReplacementStrategy;
import de.symeda.sormas.api.patch.partial_retrieval.DisplayablePartialRetrievalResponse;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueFacade;
import de.symeda.sormas.api.systemevents.SystemEventDto;
import de.symeda.sormas.api.systemevents.SystemEventType;
import de.symeda.sormas.api.therapy.TreatmentReferenceDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.DateHelper;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResult;
import de.symeda.sormas.api.utils.dataprocessing.ProcessingResultStatus;
import de.symeda.sormas.backend.caze.surveillancereport.SurveillanceReport;
import de.symeda.sormas.backend.caze.surveillancereport.SurveillanceReportFacadeEjb;
import de.symeda.sormas.backend.caze.surveillancereport.SurveillanceReportService;
import de.symeda.sormas.backend.common.ConfigFacadeEjb;
import de.symeda.sormas.backend.common.CriteriaBuilderHelper;
import de.symeda.sormas.backend.customizableenum.CustomizableEnumFacadeEjb;
import de.symeda.sormas.backend.externalmessage.labmessage.AutomaticLabMessageProcessor;
import de.symeda.sormas.backend.externalmessage.labmessage.SampleReport;
import de.symeda.sormas.backend.externalmessage.labmessage.SampleReportFacadeEjb;
import de.symeda.sormas.backend.externalmessage.labmessage.TestReport;
import de.symeda.sormas.backend.externalmessage.survey.AutomaticSurveyResponseProcessor;
import de.symeda.sormas.backend.externalmessage.survey.SurveyResponseProcessingResult;
import de.symeda.sormas.backend.feature.FeatureConfigurationFacadeEjb.FeatureConfigurationFacadeEjbLocal;
import de.symeda.sormas.backend.infrastructure.country.CountryFacadeEjb;
import de.symeda.sormas.backend.infrastructure.country.CountryService;
import de.symeda.sormas.backend.infrastructure.facility.FacilityFacadeEjb;
import de.symeda.sormas.backend.infrastructure.facility.FacilityService;
import de.symeda.sormas.backend.json.ObjectMapperProvider;
import de.symeda.sormas.backend.sample.SampleService;
import de.symeda.sormas.backend.symptoms.SymptomsFacadeEjb;
import de.symeda.sormas.backend.systemevent.sync.SyncFacadeEjb;
import de.symeda.sormas.backend.therapy.TreatmentService;
import de.symeda.sormas.backend.user.User;
import de.symeda.sormas.backend.user.UserService;
import de.symeda.sormas.backend.util.DtoHelper;
import de.symeda.sormas.backend.util.IterableHelper;
import de.symeda.sormas.backend.util.ModelConstants;
import de.symeda.sormas.backend.util.QueryHelper;
import de.symeda.sormas.backend.util.RightsAllowed;

@Stateless(name = "ExternalMessageFacade")
@RightsAllowed({
	UserRight._EXTERNAL_MESSAGE_ACCESS,
	UserRight._EXTERNAL_MESSAGE_LABORATORY_VIEW,
	UserRight._EXTERNAL_MESSAGE_DOCTOR_DECLARATION_VIEW,
	UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_VIEW })
public class ExternalMessageFacadeEjb implements ExternalMessageFacade {

	private static final String SURVEY_PERIOD_INTERVAL_DAYS_CONFIG_KEY = "SURVEY_PERIOD_INTERVAL_DAYS";
	private static final String SURVEY_AS_EXTERNAL_MESSAGE_ADAPTER_JNDI_CONFIG_KEY = "SURVEY_AS_EXTERNAL_MESSAGE_ADAPTER_JNDI_KEY";
	public static final String DEFAULT_SURVEY_PERIOD_INTERVAL_DAYS = "5";

	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = ModelConstants.PERSISTENCE_UNIT_NAME)
	private EntityManager em;

	@EJB
	private ExternalMessageService externalMessageService;

	@EJB
	private ConfigFacadeEjb.ConfigFacadeEjbLocal configFacade;
	@EJB
	private SyncFacadeEjb.SyncFacadeEjbLocal syncFacadeEjb;
	@EJB
	private SampleReportFacadeEjb.SampleReportFacadeEjbLocal sampleReportFacade;
	@EJB
	private SurveillanceReportService surveillanceReportService;
	@EJB
	private TreatmentService treatmentService;
	@EJB
	private SampleService sampleService;
	@EJB
	private SymptomsFacadeEjb.SymptomsFacadeEjbLocal symptomsFacadeEjb;
	@EJB
	private UserService userService;
	@EJB
	private CountryService countryService;
	@EJB
	private FacilityService facilityService;
	@EJB
	private CustomizableEnumFacadeEjb.CustomizableEnumFacadeEjbLocal customizableEnumFacade;
	@EJB
	private AutomaticLabMessageProcessor automaticLabMessageProcessor;
	@EJB
	private FeatureConfigurationFacadeEjbLocal featureConfigurationFacade;
	@Inject
	private AutomaticSurveyResponseProcessor automaticSurveyResponseProcessor;
	@Inject
	private de.symeda.sormas.backend.patch.partial_retrieval.PartialRetrieverImpl partialRetriever;
	@EJB
	private SystemConfigurationValueFacade systemConfigurationValueFacade;

	ExternalMessage fillOrBuildEntity(@NotNull ExternalMessageDto source, ExternalMessage target, boolean checkChangeDate) {

		target = DtoHelper.fillOrBuildEntity(source, target, ExternalMessage::new, checkChangeDate);
		ExternalMessageCaseDataDto caseData = source.getExternalMessageCaseData();

		target.setType(source.getType());
		target.setExternalMessageDetails(source.getExternalMessageDetails());
		target.setCaseComments(source.getCaseComments());
		target.setDisease(source.getDisease());
		target.setDiseaseDetails(source.resolveDiseaseDetails());
		target.setDiseaseVariant(source.getDiseaseVariant());
		target.setDiseaseVariantDetails(source.getDiseaseVariantDetails());
		target.setMessageDateTime(source.getMessageDateTime());
		target.setCaseClassification(source.getCaseClassification());
		target.setCaseReportDate(source.getCaseReportDate());
		target.setCaseSymptoms(symptomsFacadeEjb.fillOrBuildEntity(source.getCaseSymptoms(), target.getCaseSymptoms(), checkChangeDate));
		target.setPersonBirthDateDD(source.getPersonBirthDateDD());
		target.setPersonBirthDateMM(source.getPersonBirthDateMM());
		target.setPersonBirthDateYYYY(source.getPersonBirthDateYYYY());
		target.setPersonBirthCountry(countryService.getByReferenceDto(source.getPersonBirthCountry()));
		target.setPersonCitizenship(countryService.getByReferenceDto(source.getPersonCitizenship()));
		target.setSyphilisPresentation(source.getSyphilisPresentation());
		target.setStiProphylaxis(source.getStiProphylaxis());
		target.setCasePregnant(source.getCasePregnant());
		target.setCaseTrimester(source.getCaseTrimester());
		target.setPersonCity(source.getPersonCity());
		target.setPersonExternalId(source.getPersonExternalId());
		target.setPersonNationalHealthId(source.getPersonNationalHealthId());
		target.setPersonFirstName(source.getPersonFirstName());
		target.setPersonHouseNumber(source.getPersonHouseNumber());
		target.setPersonLastName(source.getPersonLastName());
		target.setPersonPostalCode(source.getPersonPostalCode());
		target.setPersonCountry(countryService.getByReferenceDto(source.getPersonCountry()));
		target.setPersonFacility(facilityService.getByReferenceDto(source.getPersonFacility()));
		target.setPersonSex(source.getPersonSex());
		target.setPersonPresentCondition(source.getPersonPresentCondition());
		target.setPersonStreet(source.getPersonStreet());
		target.setStatus(source.getStatus());
		target.setPersonPhone(source.getPersonPhone());
		target.setPersonPhoneNumberType(source.getPersonPhoneNumberType());
		target.setPersonEmail(source.getPersonEmail());
		target.setReporterCity(source.getReporterCity());
		target.setReporterExternalIds(source.getReporterExternalIds());
		target.setReporterName(source.getReporterName());
		target.setReporterPostalCode(source.getReporterPostalCode());
		target.setReportMessageId(source.getReportMessageId());
		target.setPersonAdditionalDetails(source.getPersonAdditionalDetails());
		target.setPersonGuardianFirstName(source.getPersonGuardianFirstName());
		target.setPersonGuardianLastName(source.getPersonGuardianLastName());
		target.setPersonGuardianRelationship(source.getPersonGuardianRelationship());
		target.setPersonGuardianPhone(source.getPersonGuardianPhone());
		target.setPersonGuardianEmail(source.getPersonGuardianEmail());
		target.setPersonOccupation(source.getPersonOccupation());

		target.setNotifierFirstName(source.getNotifierFirstName());
		target.setNotifierLastName(source.getNotifierLastName());
		target.setNotifierRegistrationNumber(source.getNotifierRegistrationNumber());
		target.setNotifierAddress(source.getNotifierAddress());
		target.setNotifierEmail(source.getNotifierEmail());
		target.setNotifierPhone(source.getNotifierPhone());
		target.setTreatmentStarted(source.getTreatmentStarted());
		target.setTreatmentNotApplicable(source.getTreatmentNotApplicable());
		target.setTreatmentStartedDate(source.getTreatmentStartedDate());
		target.setDiagnosticDate(source.getDiagnosticDate());
		target.setActivitiesAsCase(source.getActivitiesAsCase());
		target.setExposures(source.getExposures());
		target.setTreatments(source.getTreatments());
		target.setAdditionalPersonContactDetails(source.getAdditionalPersonContactDetails());
		target.setAdditionalPersonAddresses(source.getAdditionalPersonAddresses());
		target.setDeceasedDate(source.getDeceasedDate());
		target.setCauseOfDeath(source.getCauseOfDeath());
		target.setCauseOfDeathDetails(source.getCauseOfDeathDetails());
		target.setCauseOfDeathDisease(source.getCauseOfDeathDisease());

		target.setReportId(source.getReportId());
		if (source.getAssignee() != null) {
			target.setAssignee(userService.getByReferenceDto(source.getAssignee()));
		} else {
			target.setAssignee(null);
		}
		if (source.getSampleReports() != null) {
			List<SampleReport> sampleReports = new ArrayList<>();
			for (SampleReportDto s : source.getSampleReports()) {
				SampleReport sampleReport = sampleReportFacade.fromDto(s, target, false);
				sampleReports.add(sampleReport);
			}
			target.setSampleReports(sampleReports);
		}
		target.setSurveillanceReport(surveillanceReportService.getByReferenceDto(source.getSurveillanceReport()));
		target.setTreatment(treatmentService.getByReferenceDto(source.getTreatment()));
		target.setVaccinationStatus(source.getVaccinationStatus());
		target.setAdmittedToHealthFacility(source.getAdmittedToHealthFacility());
		target.setHospitalizationFacilityName(source.getHospitalizationFacilityName());
		target.setHospitalizationFacilityExternalId(source.getHospitalizationFacilityExternalId());
		target.setHospitalizationFacilityDepartment(source.getHospitalizationFacilityDepartment());
		target.setHospitalizationAdmissionDate(source.getHospitalizationAdmissionDate());
		target.setHospitalizationDischargeDate(source.getHospitalizationDischargeDate());

		target.setRadiographyCompatibility(source.getRadiographyCompatibility());
		target.setOtherDiagnosticCriteria(source.getOtherDiagnosticCriteria());

		target.setTuberculosis(source.getTuberculosis());
		target.setHiv(source.getHiv());
		target.setHivArt(source.getHivArt());
		target.setTuberculosisInfectionYear(source.getTuberculosisInfectionYear());
		target.setPreviousTuberculosisTreatment(source.getPreviousTuberculosisTreatment());
		target.setComplianceWithTreatment(source.getComplianceWithTreatment());
		target.setTuberculosisDirectlyObservedTreatment(source.getTuberculosisDirectlyObservedTreatment());
		target.setTuberculosisMdrXdrTuberculosis(source.getTuberculosisMdrXdrTuberculosis());
		target.setTuberculosisBeijingLineage(source.getTuberculosisBeijingLineage());
		target.setMalaria(source.getMalaria());
		target.setMalariaInfectedYear(source.getMalariaInfectedYear());
		target.setAirportWorker(source.getAirportWorker());
		target.setHealthcareProfessional(source.getHealthcareProfessional());
		target.setModeOfTransmission(source.getModeOfTransmission());
		target.setModeOfTransmissionType(source.getModeOfTransmissionType());
		target.setHivStatus(source.getHivStatus());
		target.setProbableRouteOfTransmission(source.getProbableRouteOfTransmission());
		target.setContactWithSexWorkerOther(source.getContactWithSexWorkerOther());
		target.setSexWorkerOther(source.getSexWorkerOther());
		target.setProbableRouteOfTransmissionOther(source.getProbableRouteOfTransmissionOther());
		target.setContactWithSexWorker(source.getContactWithSexWorker());
		target.setSexWorker(source.getSexWorker());
		target.setMotherCountryOfBirth(countryService.getByReferenceDto(source.getMotherCountryOfBirth()));
		target.setMotherCitizenship(countryService.getByReferenceDto(source.getMotherCitizenship()));
		target.setClusterIdentifier(source.getClusterIdentifier());
		target.setClusterType(source.getClusterType());
		target.setClusterTypeText(source.getClusterTypeText());
		target.setClusterRelated(source.getClusterRelated());
		target.setInfectionSource(source.getInfectionSource());
		target.setInfectionSourceText(source.getInfectionSourceText());

		ExternalSurveyResponseData surveyResponseData = source.getSurveyResponseData();

		if (surveyResponseData != null) {
			target.setAdditionalDataType(ExternalMessageAdditionalDataType.SURVEY_RESPONSE_DATA);

			String additionalData = ObjectMapperProvider.writeValueAsStringFailSafe(surveyResponseData);

			target.setAdditionalDataJson(additionalData);
		} else if (caseData != null) {
			applyCaseDataIndexFields(target, caseData);

			target.setAdditionalDataType(ExternalMessageAdditionalDataType.NESTED_EXTERNAL_MESSAGE_DATA);

			String additionalData = ObjectMapperProvider.writeValueAsStringFailSafe(caseData);

			target.setAdditionalDataJson(additionalData);
		}

		return target;
	}

	/**
	 * Fields must be set to avoid breaking searches.
	 * 
	 * @param target
	 *            entity
	 * @param caseData
	 *            source nested DTO
	 */
	private void applyCaseDataIndexFields(ExternalMessage target, ExternalMessageCaseDataDto caseData) {
		CaseDataDto caze = caseData.getCaseData();
		target.setDiseaseVariant(caze.getDiseaseVariant());
		target.setDiseaseVariantDetails(caze.getDiseaseVariantDetails());
		target.setCaseClassification(caze.getCaseClassification());
		target.setCaseReportDate(caze.getReportDate());

		PersonDto person = caseData.getPerson();
		target.setPersonFirstName(person.getFirstName());
		target.setPersonLastName(person.getLastName());
		target.setPersonBirthDateDD(person.getBirthdateDD());
		target.setPersonBirthDateMM(person.getBirthdateMM());
		target.setPersonBirthDateYYYY(person.getBirthdateYYYY());
		target.setPersonPostalCode(person.getAddress() == null ? null : person.getAddress().getPostalCode());
	}

	private ExternalMessageDto saveWithFallback(ExternalMessageDto dto) {
		try {
			return save(dto, true, true);
		} catch (Exception e) {
			logger.error(
				String.format(
					"Could not save full external message with UUID %s, falling back to saving minimal version. Underlying error: %s",
					dto.getUuid(),
					e.getMessage()));
			ExternalMessageDto minimalMessage = ExternalMessageDto.build();
			minimalMessage.setUuid(dto.getUuid());
			minimalMessage.setExternalMessageDetails(dto.getExternalMessageDetails());
			minimalMessage.setStatus(dto.getStatus());
			minimalMessage.setType(dto.getType());
			minimalMessage.setMessageDateTime(dto.getMessageDateTime());

			return save(minimalMessage);
		}
	}

	@Override
	@RightsAllowed({
		UserRight._SYSTEM,
		UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_PROCESS })
	public List<ExternalMessageDto> saveAndProcessSurveyResponses() {
		return saveAndProcessSurveyResponses(null);
	}

	@Override
	@RightsAllowed(UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_PROCESS)
	public List<ExternalMessageDto> saveAndProcessSurveyResponses(Date since) {

		if (since == null) {
			int dateRange = Integer.parseInt(
				Optional.ofNullable(systemConfigurationValueFacade.getValue(SURVEY_PERIOD_INTERVAL_DAYS_CONFIG_KEY))
					.orElse(DEFAULT_SURVEY_PERIOD_INTERVAL_DAYS));

			since = DateHelper.addDays(new Date(), -dateRange);
		}

		logger.debug("Since date: [{}] to fetch external survey responses", since);

		ExternalMessageAdapterFacade externalLabResultsFacade = getExternalSurveyProviderFacade();
		ExternalMessageResult<List<ExternalMessageDto>> externalMessagesResult = externalLabResultsFacade.getExternalMessages(since);

		List<ExternalMessageDto> filteredSurveyResponses = externalMessagesResult.getValue().stream().filter(Objects::nonNull).collect(toList());
		List<String> reportIds = filteredSurveyResponses.stream().map(ExternalMessageDto::getReportId).filter(Objects::nonNull).collect(toList());

		if (CollectionUtils.isEmpty(reportIds)) {
			logger.info("No reportIds found, this means there is no new external survey responses. Stopping processing");
			return List.of();
		}

		logger.debug("ReportIds that will be processed: [{}]", reportIds);
		Map<String, de.symeda.sormas.api.utils.Tuple<ExternalMessageStatus, String>> statusUuidTuplesByReportId =
			externalMessageService.getUuidsByReportIds(reportIds);

		Set<String> unProcessedMessagesReportIds = statusUuidTuplesByReportId.entrySet()
			.stream()
			.filter(tuple -> tuple.getValue().getFirst() == ExternalMessageStatus.UNPROCESSED)
			.map(Map.Entry::getKey)
			.collect(Collectors.toSet());

		Set<String> alreadyPresentReportIds = statusUuidTuplesByReportId.keySet();

		// to replace existing messages and NOT creating new ones for same survey responses
		filteredSurveyResponses.forEach(dto -> {
			de.symeda.sormas.api.utils.Tuple<ExternalMessageStatus, String> tuple = statusUuidTuplesByReportId.get(dto.getReportId());
			if (tuple != null && tuple.getFirst() == ExternalMessageStatus.UNPROCESSED) {
				dto.setUuid(tuple.getSecond());
			}
		});

		filteredSurveyResponses = filteredSurveyResponses.stream()
			.filter(
				externalMessage -> !alreadyPresentReportIds.contains(externalMessage.getReportId())
					|| unProcessedMessagesReportIds.contains(externalMessage.getReportId()))
			.collect(toList());

		if (logger.isTraceEnabled()) {
			logger.trace("Computed survey responses: \n{}", ObjectMapperProvider.writeValueAsStringFailSafe(filteredSurveyResponses));
		}

		List<ExternalMessageDto> savedDtos;
		try {
			List<SurveyResponseProcessingResult> processingResults = automaticSurveyResponseProcessor.processSurveyResponses(filteredSurveyResponses);

			processingResults.forEach(wrapper -> {
				ProcessingResultStatus result = wrapper.getResultStatus();
				if (result == null || result.isCanceled()) {
					logger.error(
						"Processing of surveyResponse with UUID {} has been canceled, result: [{}]",
						wrapper.getExternalMessage().getUuid(),
						wrapper);
				}
			});
		} catch (InterruptedException e) {
			logger.error("Could not process survey responses with UUID [{}]", extractUuids(filteredSurveyResponses), e);
			Thread.currentThread().interrupt();
		} catch (ExecutionException e) {
			logger.error("Could not process survey responses with UUID [{}]", extractUuids(filteredSurveyResponses), e);
		} finally {
			savedDtos = filteredSurveyResponses.stream()
				.peek(externalMessageDto -> externalMessageDto.setChangeDate(new Date()))
				.map(this::save)
				.collect(toList());
		}

		if (logger.isTraceEnabled()) {
			logger.trace("Saved survey responses external messages: \n{}", ObjectMapperProvider.writeValueAsStringFailSafe(savedDtos));
		}

		return savedDtos;
	}

	@Override
	public ExternalMessageDto save(@Valid ExternalMessageDto dto) {
		return save(dto, true, false);
	}

	@Override
	public ExternalMessageDto saveAndProcessLabmessage(@Valid ExternalMessageDto labMessage) {
		if (!labMessage.isAutomaticProcessingPossible() || !checkAutomaticProcessingAllowed()) {
			return save(labMessage);
		}

		try {
			ProcessingResult<ExternalMessageProcessingResult> result = automaticLabMessageProcessor.processLabMessage(labMessage);

			if (result.getStatus().isCanceled()) {
				logger.error("Processing of lab message with UUID {} has been canceled", labMessage.getUuid());
			}
		} catch (ExecutionException e) {
			logger.error("Could not process lab message with UUID " + labMessage.getUuid(), e);
		} catch (InterruptedException e) {
			logger.error("Could not process lab message with UUID " + labMessage.getUuid(), e);
			Thread.currentThread().interrupt();
		} finally {
			save(labMessage);
		}

		return getByUuid(labMessage.getUuid());
	}

	private List<String> extractUuids(List<ExternalMessageDto> dtos) {
		return dtos.stream().map(EntityDto::getUuid).filter(Objects::nonNull).collect(toList());
	}

	private boolean checkAutomaticProcessingAllowed() {
		return featureConfigurationFacade.isPropertyValueTrue(FeatureType.EXTERNAL_MESSAGES, FeatureTypeProperty.FORCE_AUTOMATIC_PROCESSING)
			|| !featureConfigurationFacade.isAnyFeatureEnabled(FeatureType.CONTACT_TRACING, FeatureType.EVENT_SURVEILLANCE);
	}

	public ExternalMessageDto save(@Valid ExternalMessageDto dto, boolean checkChangeDate, boolean newTransaction) {
		ExternalMessage externalMessage = externalMessageService.getByUuid(dto.getUuid());

		validate(dto);

		externalMessage = fillOrBuildEntity(dto, externalMessage, checkChangeDate);

		// If it is a LabMessage and it has not set a DiseaseVariant, an attempt is made to determine this from the attached TestReports.
		if (ExternalMessageType.LAB_MESSAGE.equals(externalMessage.getType())
			&& externalMessage.getDiseaseVariant() == null
			&& CollectionUtils.isNotEmpty(externalMessage.getSampleReports())) {
			Set<TestReport> positiveTestReportsWithDiseaseVariant = externalMessage.getSampleReports()
				.stream()
				.flatMap(sampleReport -> sampleReport.getTestReports().stream())
				.filter(
					testReportDto -> PathogenTestResultType.POSITIVE.equals(testReportDto.getTestResult())
						&& testReportDto.getTestedDiseaseVariant() != null)
				.collect(Collectors.toSet());
			Set<String> diseaseVariants =
				positiveTestReportsWithDiseaseVariant.stream().map(TestReport::getTestedDiseaseVariant).collect(Collectors.toSet());
			// If we can't determine exactly one DiseaseVariant then we don't need to continue because we can only set one "main" DiseaseVariant
			if (diseaseVariants.size() == 1) {
				Set<String> diseaseVariantDetails =
					positiveTestReportsWithDiseaseVariant.stream().map(TestReport::getTestedDiseaseVariantDetails).collect(Collectors.toSet());
				// If we can't determine exact disease variant details then we don't need to continue because we can only set one "main" disease variant details
				if (diseaseVariantDetails.size() == 1) {
					String diseaseVariant = diseaseVariants.stream().findFirst().get();
					try {
						externalMessage.setDiseaseVariant(
							customizableEnumFacade.getEnumValue(CustomizableEnumType.DISEASE_VARIANT, diseaseVariant, externalMessage.getDisease()));
						if (diseaseVariantDetails.stream().allMatch(Objects::nonNull)) {
							externalMessage.setDiseaseVariantDetails(diseaseVariantDetails.stream().findFirst().get());
						}
					} catch (CustomEnumNotFoundException e) {
						throw new RuntimeException("Could not find DiseaseVariant " + diseaseVariant, e);
					}
				}
			}
		}

		if (newTransaction) {
			externalMessageService.ensurePersistedInNewTransaction(externalMessage);
		} else {
			externalMessageService.ensurePersisted(externalMessage);
		}
		return toDto(externalMessage);
	}

	@Override
	public void validate(ExternalMessageDto externalMessageDto) {
		validateDiseaseDetails(externalMessageDto);
		if (externalMessageDto.getSurveillanceReport() != null) {
			SurveillanceReport surveillanceReport = surveillanceReportService.getByReferenceDto(externalMessageDto.getSurveillanceReport());
			if (externalMessageDto.getSampleReportsNullSafe()
				.stream()
				.map(sampleRep -> sampleRep.getSample())
				.map(sampleRef -> sampleService.getByReferenceDto(sampleRef))
				.anyMatch(
					sample -> sample != null
						&& (sample.getAssociatedContact() != null
							|| sample.getAssociatedEventParticipant() != null
							|| (sample.getAssociatedCase() != null
								&& !sample.getAssociatedCase().getUuid().equals(surveillanceReport.getCaze().getUuid()))))) {
				throw new ValidationRuntimeException(I18nProperties.getValidationError(Validations.externalMessageRefersToMultipleEntities));
			}
		}
	}

	private static void validateDiseaseDetails(ExternalMessageDto message) {
		ExternalMessageCaseDataDto nested = message.getExternalMessageCaseData();
		if ((message.getDisease() == Disease.OTHER
			|| (nested != null && nested.getCaseData() != null && nested.getCaseData().getDisease() == Disease.OTHER))
			&& StringUtils.isBlank(message.resolveDiseaseDetails())) {
			throw new ValidationRuntimeException(
				I18nProperties
					.getValidationError(Validations.required, I18nProperties.getPrefixCaption(CaseDataDto.I18N_PREFIX, CaseDataDto.DISEASE_DETAILS)));
		}
	}

	public ExternalMessageDto toDto(ExternalMessage source) {

		if (source == null) {
			return null;
		}
		ExternalMessageDto target = new ExternalMessageDto();
		DtoHelper.fillDto(target, source);

		target.setType(source.getType());
		target.setExternalMessageDetails(source.getExternalMessageDetails());
		target.setCaseComments(source.getCaseComments());
		target.setDisease(source.getDisease());
		target.setDiseaseDetails(source.getDiseaseDetails());
		target.setDiseaseVariant(source.getDiseaseVariant());
		target.setDiseaseVariantDetails(source.getDiseaseVariantDetails());
		target.setMessageDateTime(source.getMessageDateTime());
		target.setCaseClassification(source.getCaseClassification());
		target.setCaseReportDate(source.getCaseReportDate());
		target.setCaseSymptoms(SymptomsFacadeEjb.toSymptomsDto(source.getCaseSymptoms()));
		target.setPersonBirthDateDD(source.getPersonBirthDateDD());
		target.setPersonBirthDateMM(source.getPersonBirthDateMM());
		target.setPersonBirthDateYYYY(source.getPersonBirthDateYYYY());
		target.setPersonBirthCountry(CountryFacadeEjb.toReferenceDto(source.getPersonBirthCountry()));
		target.setPersonCitizenship(CountryFacadeEjb.toReferenceDto(source.getPersonCitizenship()));
		target.setSyphilisPresentation(source.getSyphilisPresentation());
		target.setStiProphylaxis(source.getStiProphylaxis());
		target.setCasePregnant(source.getCasePregnant());
		target.setCaseTrimester(source.getCaseTrimester());
		target.setPersonCity(source.getPersonCity());
		target.setPersonExternalId(source.getPersonExternalId());
		target.setPersonNationalHealthId(source.getPersonNationalHealthId());
		target.setPersonFirstName(source.getPersonFirstName());
		target.setPersonHouseNumber(source.getPersonHouseNumber());
		target.setPersonLastName(source.getPersonLastName());
		target.setPersonPostalCode(source.getPersonPostalCode());
		target.setPersonCountry(CountryFacadeEjb.toReferenceDto(source.getPersonCountry()));
		target.setPersonFacility(FacilityFacadeEjb.toReferenceDto(source.getPersonFacility()));
		target.setPersonSex(source.getPersonSex());
		target.setPersonPresentCondition(source.getPersonPresentCondition());
		target.setPersonStreet(source.getPersonStreet());
		target.setPersonPhone(source.getPersonPhone());
		target.setPersonPhoneNumberType(source.getPersonPhoneNumberType());
		target.setPersonEmail(source.getPersonEmail());
		target.setReporterCity(source.getReporterCity());
		target.setReporterExternalIds(source.getReporterExternalIds());
		target.setReporterName(source.getReporterName());
		target.setReporterPostalCode(source.getReporterPostalCode());
		target.setStatus(source.getStatus());
		target.setReportMessageId(source.getReportMessageId());
		target.setPersonAdditionalDetails(source.getPersonAdditionalDetails());
		target.setPersonGuardianFirstName(source.getPersonGuardianFirstName());
		target.setPersonGuardianLastName(source.getPersonGuardianLastName());
		target.setPersonGuardianRelationship(source.getPersonGuardianRelationship());
		target.setPersonGuardianPhone(source.getPersonGuardianPhone());
		target.setPersonGuardianEmail(source.getPersonGuardianEmail());
		target.setPersonOccupation(source.getPersonOccupation());

		target.setNotifierFirstName(source.getNotifierFirstName());
		target.setNotifierLastName(source.getNotifierLastName());
		target.setNotifierRegistrationNumber(source.getNotifierRegistrationNumber());
		target.setNotifierAddress(source.getNotifierAddress());
		target.setNotifierEmail(source.getNotifierEmail());
		target.setNotifierPhone(source.getNotifierPhone());
		target.setTreatmentStarted(source.getTreatmentStarted());
		target.setTreatmentNotApplicable(source.getTreatmentNotApplicable());
		target.setTreatmentStartedDate(source.getTreatmentStartedDate());
		target.setDiagnosticDate(source.getDiagnosticDate());
		target.setActivitiesAsCase(source.getActivitiesAsCase());
		target.setExposures(source.getExposures());
		target.setTreatments(source.getTreatments());
		target.setAdditionalPersonContactDetails(source.getAdditionalPersonContactDetails());
		target.setAdditionalPersonAddresses(source.getAdditionalPersonAddresses());
		target.setDeceasedDate(source.getDeceasedDate());
		target.setCauseOfDeath(source.getCauseOfDeath());
		target.setCauseOfDeathDetails(source.getCauseOfDeathDetails());
		target.setCauseOfDeathDisease(source.getCauseOfDeathDisease());

		target.setReportId(source.getReportId());
		if (source.getSampleReports() != null) {
			target.setSampleReports(source.getSampleReports().stream().map(sampleReportFacade::toDto).collect(toList()));
		}
		if (source.getSurveillanceReport() != null) {
			target.setSurveillanceReport(SurveillanceReportFacadeEjb.toReferenceDto(source.getSurveillanceReport()));
		}
		if (source.getTreatment() != null) {
			target.setTreatment(new TreatmentReferenceDto(source.getTreatment().getUuid()));
		}
		if (source.getAssignee() != null) {
			target.setAssignee(source.getAssignee().toReference());
		}

		target.setVaccinationStatus(source.getVaccinationStatus());
		target.setAdmittedToHealthFacility(source.getAdmittedToHealthFacility());
		target.setHospitalizationFacilityName(source.getHospitalizationFacilityName());
		target.setHospitalizationFacilityExternalId(source.getHospitalizationFacilityExternalId());
		target.setHospitalizationFacilityDepartment(source.getHospitalizationFacilityDepartment());
		target.setHospitalizationAdmissionDate(source.getHospitalizationAdmissionDate());
		target.setHospitalizationDischargeDate(source.getHospitalizationDischargeDate());

		target.setRadiographyCompatibility(source.getRadiographyCompatibility());
		target.setOtherDiagnosticCriteria(source.getOtherDiagnosticCriteria());

		target.setTuberculosis(source.getTuberculosis());
		target.setHiv(source.getHiv());
		target.setHivArt(source.getHivArt());
		target.setTuberculosisInfectionYear(source.getTuberculosisInfectionYear());
		target.setPreviousTuberculosisTreatment(source.getPreviousTuberculosisTreatment());
		target.setComplianceWithTreatment(source.getComplianceWithTreatment());
		target.setTuberculosisDirectlyObservedTreatment(source.getTuberculosisDirectlyObservedTreatment());
		target.setTuberculosisMdrXdrTuberculosis(source.getTuberculosisMdrXdrTuberculosis());
		target.setTuberculosisBeijingLineage(source.getTuberculosisBeijingLineage());
		target.setMalaria(source.getMalaria());
		target.setMalariaInfectedYear(source.getMalariaInfectedYear());
		target.setAirportWorker(source.getAirportWorker());
		target.setHealthcareProfessional(source.getHealthcareProfessional());
		target.setModeOfTransmission(source.getModeOfTransmission());
		target.setModeOfTransmissionType(source.getModeOfTransmissionType());
		target.setClusterIdentifier(source.getClusterIdentifier());
		target.setClusterType(source.getClusterType());
		target.setClusterTypeText(source.getClusterTypeText());
		target.setClusterRelated(source.getClusterRelated());
		target.setInfectionSource(source.getInfectionSource());
		target.setInfectionSourceText(source.getInfectionSourceText());
		target.setHivStatus(source.getHivStatus());
		target.setProbableRouteOfTransmission(source.getProbableRouteOfTransmission());
		target.setContactWithSexWorkerOther(source.getContactWithSexWorkerOther());
		target.setSexWorkerOther(source.getSexWorkerOther());
		target.setProbableRouteOfTransmissionOther(source.getProbableRouteOfTransmissionOther());
		target.setContactWithSexWorker(source.getContactWithSexWorker());
		target.setSexWorker(source.getSexWorker());
		target.setMotherCountryOfBirth(CountryFacadeEjb.toReferenceDto(source.getMotherCountryOfBirth()));
		target.setMotherCitizenship(CountryFacadeEjb.toReferenceDto(source.getMotherCitizenship()));

		ExternalMessageAdditionalDataType additionalDataType = source.getAdditionalDataType();
		String additionalDataJson = source.getAdditionalDataJson();
		if (additionalDataType != null && additionalDataJson != null) {
			try {
				Object additionalDataInstance = ObjectMapperProvider.getInstance().readValue(additionalDataJson, additionalDataType.getDataClass());
				if (additionalDataInstance instanceof ExternalSurveyResponseData) {
					target.setSurveyResponseData((ExternalSurveyResponseData) additionalDataInstance);
				} else if (additionalDataInstance instanceof ExternalMessageCaseDataDto) {
					ExternalMessageCaseDataDto caseData = (ExternalMessageCaseDataDto) additionalDataInstance;
					if (CollectionUtils.isNotEmpty(target.getSampleReports())) {
						Map<String, SampleReportDto> reportsByUuid =
							target.getSampleReports().stream().collect(Collectors.toMap(SampleReportDto::getUuid, report -> report));
						caseData.getSampleBundles().forEach(bundle -> {
							SampleReportDto report = bundle.getSampleReport();
							bundle.setSampleReport(reportsByUuid.getOrDefault(report.getUuid(), report));
						});
					}
					target.setExternalMessageCaseData(caseData);
				} else {
					throw new IllegalStateException(
						String.format(
							"Unexpected additionalDataType: [%s], cannot be mapped into the DTO",
							additionalDataInstance.getClass().getName()));
				}
			} catch (JsonProcessingException e) {
				throw new RuntimeException("Couldn't read additionalData into: ExternalSurveyResponseData", e);
			}
		}

		return target;
	}

	@Override
	public ExternalMessageDto getByUuid(String uuid) {
		return toDto(externalMessageService.getByUuid(uuid));
	}

	@Override
	@RightsAllowed({
		UserRight._EXTERNAL_MESSAGE_LABORATORY_DELETE,
		UserRight._EXTERNAL_MESSAGE_DOCTOR_DECLARATION_DELETE,
		UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_DELETE })
	public void delete(String uuid) {
		externalMessageService.deletePermanent(externalMessageService.getByUuid(uuid));
	}

	@Override
	@RightsAllowed({
		UserRight._EXTERNAL_MESSAGE_LABORATORY_DELETE,
		UserRight._EXTERNAL_MESSAGE_DOCTOR_DECLARATION_DELETE,
		UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_DELETE, })
	public List<ProcessedEntity> delete(List<String> uuids) {
		List<ProcessedEntity> processedExternalMessages = new ArrayList<>();
		List<ExternalMessage> externalMessagesToBeDeleted = externalMessageService.getByUuids(uuids);

		if (externalMessagesToBeDeleted != null) {
			externalMessagesToBeDeleted.forEach(externalMessageToBeDeleted -> {

				try {
					if (externalMessageToBeDeleted.getStatus() != ExternalMessageStatus.PROCESSED) {
						externalMessageService.deletePermanent(externalMessageToBeDeleted);
						processedExternalMessages.add(new ProcessedEntity(externalMessageToBeDeleted.getUuid(), ProcessedEntityStatus.SUCCESS));
					} else {
						processedExternalMessages.add(new ProcessedEntity(externalMessageToBeDeleted.getUuid(), ProcessedEntityStatus.NOT_ELIGIBLE));
					}
				} catch (Exception e) {
					processedExternalMessages.add(new ProcessedEntity(externalMessageToBeDeleted.getUuid(), ProcessedEntityStatus.INTERNAL_FAILURE));
					logger
						.error("The external message with uuid {} could not be deleted due to an Exception", externalMessageToBeDeleted.getUuid(), e);
				}
			});
		}

		return processedExternalMessages;
	}

	@Override
	@RightsAllowed(UserRight._PERFORM_BULK_OPERATIONS)
	public void bulkAssignExternalMessages(List<String> uuids, UserReferenceDto userRef) {
		List<ExternalMessage> externalMessages = externalMessageService.getByUuids(uuids);
		User user = userService.getByReferenceDto(userRef);
		for (ExternalMessage externalMessage : externalMessages) {
			externalMessage.setAssignee(user);
			externalMessageService.ensurePersisted(externalMessage);
		}
	}

	@Override
	public List<ExternalMessageDto> getForSample(SampleReferenceDto sample) {
		return externalMessageService.getForSample(sample).stream().map(this::toDto).collect(Collectors.toList());
	}

	@Override
	public boolean isProcessed(String uuid) {

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Boolean> cq = cb.createQuery(Boolean.class);
		Root<ExternalMessage> from = cq.from(ExternalMessage.class);

		Predicate filter = cb.and(cb.equal(from.get(ExternalMessage.UUID), uuid));

		cq.where(filter);
		cq.select(cb.equal(from.get(ExternalMessage.STATUS), ExternalMessageStatus.PROCESSED));

		return BooleanUtils.isTrue(QueryHelper.getSingleResult(em, cq));
	}

	@Override
	public long count(ExternalMessageCriteria criteria) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Long> cq = cb.createQuery(Long.class);
		Root<ExternalMessage> externalMessage = cq.from(ExternalMessage.class);

		Predicate filter = externalMessageService.createDefaultFilter(cb, externalMessage);
		if (criteria != null) {
			filter = CriteriaBuilderHelper.and(cb, filter, externalMessageService.buildCriteriaFilter(cb, externalMessage, criteria));
		}
		if (filter != null) {
			cq.where(filter);
		}

		cq.select(cb.countDistinct(externalMessage));
		return em.createQuery(cq).getSingleResult();
	}

	@Override
	public List<ExternalMessageIndexDto> getIndexList(
		ExternalMessageCriteria criteria,
		Integer first,
		Integer max,
		List<SortProperty> sortProperties) {
		List<Long> indexListIds = getIndexListIds(criteria, first, max, sortProperties);

		List<ExternalMessageIndexDto> messages = new ArrayList<>();

		IterableHelper.executeBatched(indexListIds, ModelConstants.PARAMETER_LIMIT, batchedIds -> {
			CriteriaBuilder cb = em.getCriteriaBuilder();
			CriteriaQuery<Tuple> cq = cb.createQuery(Tuple.class);
			Root<ExternalMessage> externalMessage = cq.from(ExternalMessage.class);
			Join<ExternalMessage, User> userJoin = externalMessage.join(ExternalMessage.ASSIGNEE, JoinType.LEFT);

			List<Order> orderList = getOrderList(sortProperties, cb, externalMessage);

			cq.multiselect(
				Stream
					.concat(
						Stream.of(
							externalMessage.get(ExternalMessage.UUID),
							externalMessage.get(ExternalMessage.TYPE),
							externalMessage.get(ExternalMessage.MESSAGE_DATE_TIME),
							externalMessage.get(ExternalMessage.REPORTER_NAME),
							externalMessage.get(ExternalMessage.REPORTER_POSTAL_CODE),
							externalMessage.get(ExternalMessage.DISEASE),
							externalMessage.get(ExternalMessage.DISEASE_VARIANT_VALUE),
							externalMessage.get(ExternalMessage.PERSON_FIRST_NAME),
							externalMessage.get(ExternalMessage.PERSON_LAST_NAME),
							externalMessage.get(ExternalMessage.PERSON_BIRTH_DATE_YYYY),
							externalMessage.get(ExternalMessage.PERSON_BIRTH_DATE_MM),
							externalMessage.get(ExternalMessage.PERSON_BIRTH_DATE_DD),
							externalMessage.get(ExternalMessage.PERSON_POSTAL_CODE),
							externalMessage.get(ExternalMessage.STATUS),
							userJoin.get(User.UUID),
							userJoin.get(User.FIRST_NAME),
							userJoin.get(User.LAST_NAME)),
						orderList.stream().map(Order::getExpression))
					.collect(toList()));

			cq.where(externalMessage.get(ExternalMessage.ID).in(batchedIds));
			cq.orderBy(orderList);
			cq.distinct(true);

			messages.addAll(QueryHelper.getResultList(em, cq, new ExternalMessageIndexDtoResultTransformer(), null, null));
		});

		return messages;
	}

	public List<Long> getIndexListIds(ExternalMessageCriteria criteria, Integer first, Integer max, List<SortProperty> sortProperties) {
		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<Tuple> cq = cb.createTupleQuery();
		Root<ExternalMessage> externalMessage = cq.from(ExternalMessage.class);

		List<Selection<?>> selections = new ArrayList<>();
		selections.add(externalMessage.get(ExternalMessage.ID));

		List<Order> orderList = getOrderList(sortProperties, cb, externalMessage);
		List<Expression<?>> sortColumns = orderList.stream().map(Order::getExpression).collect(Collectors.toList());
		selections.addAll(sortColumns);

		cq.multiselect(selections);

		Predicate filter = externalMessageService.createDefaultFilter(cb, externalMessage);

		if (criteria != null) {
			filter = CriteriaBuilderHelper.and(cb, filter, externalMessageService.buildCriteriaFilter(cb, externalMessage, criteria));
		}

		if (filter != null) {
			cq.where(filter);
		}

		// Distinct is necessary here to avoid duplicate results due to the user role join in taskService.createAssigneeFilter
		cq.distinct(true);
		cq.orderBy(orderList);

		return QueryHelper.getResultList(em, cq, first, max).stream().map(t -> t.get(0, Long.class)).collect(Collectors.toList());
	}

	private List<Order> getOrderList(List<SortProperty> sortProperties, CriteriaBuilder cb, Root<ExternalMessage> externalMessageRoot) {
		List<Order> order = new ArrayList<>();

		if (!CollectionUtils.isEmpty(sortProperties)) {
			for (SortProperty sortProperty : sortProperties) {
				CriteriaBuilderHelper.OrderBuilder orderBuilder = CriteriaBuilderHelper.createOrderBuilder(cb, sortProperty.ascending);
				switch (sortProperty.propertyName) {
				case ExternalMessageIndexDto.PERSON_BIRTH_DATE:
					order.addAll(
						orderBuilder.build(
							externalMessageRoot.get(ExternalMessage.PERSON_BIRTH_DATE_YYYY),
							externalMessageRoot.get(ExternalMessage.PERSON_BIRTH_DATE_MM),
							externalMessageRoot.get(ExternalMessage.PERSON_BIRTH_DATE_DD)));
					break;
				case ExternalMessageIndexDto.ASSIGNEE:
					Join<ExternalMessage, User> userJoin = externalMessageRoot.join(ExternalMessage.ASSIGNEE, JoinType.LEFT);
					order.addAll(orderBuilder.build(cb.lower(userJoin.get(User.FIRST_NAME)), cb.lower(userJoin.get(User.LAST_NAME))));
					break;
				case ExternalMessageIndexDto.UUID:
				case ExternalMessageIndexDto.TYPE:
				case ExternalMessageIndexDto.MESSAGE_DATE_TIME:
				case ExternalMessageIndexDto.STATUS:
				case ExternalMessageIndexDto.DISEASE:
					order.addAll(orderBuilder.build(externalMessageRoot.get(sortProperty.propertyName)));
					break;
				case ExternalMessageIndexDto.DISEASE_VARIANT:
					order.addAll(orderBuilder.build(externalMessageRoot.get(ExternalMessage.DISEASE_VARIANT_VALUE)));
					break;
				case ExternalMessageIndexDto.PERSON_FIRST_NAME:
				case ExternalMessageIndexDto.PERSON_LAST_NAME:
				case ExternalMessageIndexDto.PERSON_POSTAL_CODE:
				case ExternalMessageIndexDto.REPORTER_NAME:
				case ExternalMessageIndexDto.REPORTER_POSTAL_CODE:
					order.addAll(orderBuilder.build(cb.lower(externalMessageRoot.get(sortProperty.propertyName))));
					break;
				default:
					throw new IllegalArgumentException("Unknown sort property: " + sortProperty.propertyName);
				}
			}
		}

		order.add(cb.desc(externalMessageRoot.get(ExternalMessage.MESSAGE_DATE_TIME)));

		return order;
	}

	public Page<ExternalMessageIndexDto> getIndexPage(
		ExternalMessageCriteria criteria,
		Integer offset,
		Integer size,
		List<SortProperty> sortProperties) {
		List<ExternalMessageIndexDto> labMessageIndexList = getIndexList(criteria, offset, size, sortProperties);
		long totalElementCount = count(criteria);
		return new Page<>(labMessageIndexList, offset, size, totalElementCount);
	}

	/**
	 * This method marks the previously unfinished system events as UNCLEAR(if any exists) and creates a new event with status STARTED.
	 * If the fetching succeeds, the status of the currentSync is changed to SUCCESS.
	 * In case of any Exception, the status of the currentSync is changed to ERROR.
	 *
	 * @return An indication whether the fetching of new labMessage was successful. If it was not, an error message meant for UI users.
	 */
	@Override
	@RightsAllowed({
		UserRight._SYSTEM,
		UserRight._EXTERNAL_MESSAGE_ACCESS,
		UserRight._EXTERNAL_MESSAGE_LABORATORY_VIEW,
		UserRight._EXTERNAL_MESSAGE_DOCTOR_DECLARATION_VIEW })
	public ExternalMessageFetchResult fetchAndSaveExternalMessages(Date since) {

		SystemEventDto currentSync = syncFacadeEjb.startSyncFor(SystemEventType.FETCH_EXTERNAL_MESSAGES);

		try {
			return fetchAndSaveExternalMessages(currentSync, since);
		} catch (CannotProceedException e) {
			syncFacadeEjb.reportSyncErrorWithTimestamp(currentSync, e.getMessage());
			return new ExternalMessageFetchResult(false, NewMessagesState.UNCLEAR, e.getMessage());
		} catch (NamingException e) {
			syncFacadeEjb.reportSyncErrorWithTimestamp(currentSync, e.getMessage());
			return new ExternalMessageFetchResult(false, NewMessagesState.UNCLEAR, I18nProperties.getString(Strings.errorLabResultsAdapterNotFound));
		} catch (Exception t) {
			syncFacadeEjb.reportSyncErrorWithTimestamp(currentSync, t.getMessage());
			throw t;
		}
	}

	protected ExternalMessageFetchResult fetchAndSaveExternalMessages(SystemEventDto currentSync, Date since) throws NamingException {
		if (since == null) {
			since = syncFacadeEjb.findLastSyncDateFor(SystemEventType.FETCH_EXTERNAL_MESSAGES);
		}
		ExternalMessageResult<List<ExternalMessageDto>> externalMessageResult = fetchExternalMessages(since);
		if (externalMessageResult.isSuccess()) {
			externalMessageResult.getValue().forEach(this::saveWithFallback);
			// we have successfully completed our synchronization
			syncFacadeEjb.reportSuccessfulSyncWithTimestamp(currentSync, externalMessageResult.getSynchronizationDate());

			return getSuccessfulFetchResult(externalMessageResult);
		} else {
			throw new CannotProceedException(externalMessageResult.getError());
		}
	}

	protected ExternalMessageResult<List<ExternalMessageDto>> fetchExternalMessages(Date since) throws NamingException {
		ExternalMessageAdapterFacade labResultsFacade = getExternalLabResultsFacade();
		return labResultsFacade.getExternalMessages(since);
	}

	private ExternalMessageAdapterFacade getExternalLabResultsFacade() throws NamingException {
		InitialContext ic = new InitialContext();
		String jndiName = configFacade.getExternalMessageAdapterJndiName();

		if (jndiName == null) {
			throw new CannotProceedException(I18nProperties.getValidationError(Validations.externalMessageConfigError));
		}

		return (ExternalMessageAdapterFacade) ic.lookup(jndiName);
	}

	private ExternalMessageAdapterFacade getSurveyExternalMessageFacade() {
		try {
			InitialContext ic = new InitialContext();
			String jndiName = configFacade.getExternalMessageAdapterJndiName();

			if (jndiName == null) {
				throw new CannotProceedException(I18nProperties.getValidationError(Validations.externalMessageConfigError));
			}

			return (ExternalMessageAdapterFacade) ic.lookup(jndiName);
		} catch (NamingException e) {
			throw new RuntimeException("Could not create of instance of SurveyExternalMessageFacade", e);
		}
	}

	private SurveyAsExternalMessageAdapterFacade getExternalSurveyProviderFacade() {
		String jndiName =
			Optional.ofNullable(systemConfigurationValueFacade.getValue(SURVEY_AS_EXTERNAL_MESSAGE_ADAPTER_JNDI_CONFIG_KEY)).orElseGet(() -> {
				String defaultName = "java:global/sormas-esante-adapter/SurveyExternalMessageAdapterFacadeEjb";
				logger.debug("External Survey Provider JNDI Key not found, using default: [{}]", defaultName);
				return defaultName;
			});
		try {
			return (SurveyAsExternalMessageAdapterFacade) new InitialContext().lookup(jndiName);
		} catch (NamingException e) {
			throw new RuntimeException("Could not look up SurveyAsExternalMessageAdapterFacade via JNDI: " + jndiName, e);
		}
	}

	@Override
	@PermitAll
	public String getExternalMessagesAdapterVersion() throws NamingException {
		ExternalMessageAdapterFacade labResultsFacade = getExternalLabResultsFacade();
		String version = I18nProperties.getCaption(Captions.versionIsMissing);
		try {
			version = labResultsFacade.getVersion();
		} catch (Exception e) {
		}
		return version;
	}

	private ExternalMessageFetchResult getSuccessfulFetchResult(ExternalMessageResult<List<ExternalMessageDto>> externalMessageResult) {
		if (isEmptyResult(externalMessageResult)) {
			return new ExternalMessageFetchResult(true, NewMessagesState.NO_NEW_MESSAGES, null);
		} else {
			return new ExternalMessageFetchResult(true, NewMessagesState.NEW_MESSAGES, null);
		}
	}

	private boolean isEmptyResult(ExternalMessageResult<List<ExternalMessageDto>> externalMessageResult) {
		return externalMessageResult.getValue() == null || externalMessageResult.getValue().isEmpty();
	}

	@Override
	public boolean exists(String uuid) {
		return externalMessageService.exists(uuid);
	}

	@Override
	public boolean existsExternalMessageForEntity(ReferenceDto entityRef) {
		if (CaseReferenceDto.class.equals(entityRef.getClass())) {
			return externalMessageService.countForCase(entityRef.getUuid()) > 0;
		} else if (ContactReferenceDto.class.equals(entityRef.getClass())) {
			return externalMessageService.countForContact(entityRef.getUuid()) > 0;
		} else if (EventParticipantReferenceDto.class.equals(entityRef.getClass())) {
			return externalMessageService.countForEventParticipant(entityRef.getUuid()) > 0;
		} else {
			throw new UnsupportedOperationException("Reference class" + entityRef.getClass() + " is not supported.");
		}
	}

	@Override
	public List<ExternalMessageDto> getByReportId(String reportId) {

		if (reportId == null) {
			return Collections.emptyList();
		}

		CriteriaBuilder cb = em.getCriteriaBuilder();
		CriteriaQuery<ExternalMessage> cq = cb.createQuery(ExternalMessage.class);
		Root<ExternalMessage> from = cq.from(ExternalMessage.class);

		cq.where(cb.equal(from.get(ExternalMessage.REPORT_ID), reportId));

		return em.createQuery(cq).getResultList().stream().map(this::toDto).collect(toList());
	}

	@Override
	public boolean existsForwardedExternalMessageWith(String reportId) {

		List<ExternalMessageDto> relatedLabMessages = getByReportId(reportId);

		for (ExternalMessageDto labMessage : relatedLabMessages) {
			if (ExternalMessageStatus.FORWARDED.equals(labMessage.getStatus())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public ExternalMessageDto getForSurveillanceReport(SurveillanceReportReferenceDto surveillanceReport) {
		return toDto(externalMessageService.getForSurveillanceReport(surveillanceReport));
	}

	@Override
	@RightsAllowed(UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_PROCESS)
	public ExternalMessageDto executeSurveyProcessing(String uuid) {
		logger.debug("reAttemptSurveyProcessing: [{}]", uuid);
		return overwriteSurveyResponse(uuid, null);
	}

	@Override
	@RightsAllowed(UserRight._EXTERNAL_MESSAGE_SURVEY_RESPONSE_PROCESS)
	public ExternalMessageDto overwriteSurveyResponse(String uuid, @Nullable PatchDictionary correctedDictionary) {
		logger.debug("overwriteSurveyResponse: [{}],[{}]", uuid, correctedDictionary);
		ExternalMessageDto externalMessage = getByUuid(uuid);
		ExternalSurveyResponseData surveyResponseData = externalMessage.getSurveyResponseData();

		if (surveyResponseData == null) {
			throw new IllegalStateException(String.format("Missing surveyResponseData for external message: [%s]", uuid));
		}

		ExternalMessageSurveyResponseRequest latestRequest = surveyResponseData.getLatest().getRequest();

		logger.info("On reprocessing replacement strategy is set to ALWAYS to allow override values, enable debug to see request");
		logger.debug("Request before transformation: [{}]", latestRequest);

		ExternalMessageSurveyResponseRequest correctedRequest = new ExternalMessageSurveyResponseRequest().setToken(latestRequest.getToken())
			.setExternalSurveyId(latestRequest.getExternalSurveyId())
			.setExternalRespondentId(latestRequest.getExternalRespondentId())
			.setResponseReceivedDate(latestRequest.getResponseReceivedDate())
			.setReplacementStrategy(DataReplacementStrategy.ALWAYS)
			.setEmptyValueBehavior(latestRequest.getEmptyValueBehavior())
			.setOrigin(latestRequest.getOrigin())
			.setInputLanguages(latestRequest.getInputLanguages())
			.setAllowFallbackValues(latestRequest.isAllowFallbackValues())
			.setSkipIfAlreadyProcessed(latestRequest.isSkipIfAlreadyProcessed())
			.setPatchedInCaseOfFailures(latestRequest.isPatchedInCaseOfFailures())
			.setPatchDictionary(correctedDictionary != null ? correctedDictionary : latestRequest.getPatchDictionary())
			.setExcludedPatchDictionary(latestRequest.getExcludedPatchDictionary());

		logger.debug("Request after transformation: [{}]", correctedRequest);

		ExternalMessageSurveyResponseWrapper updatedWrapper = new ExternalMessageSurveyResponseWrapper().setRequest(correctedRequest);
		surveyResponseData.setUpdated(updatedWrapper);
		externalMessage.setChangeDate(new Date());

		ExternalMessageDto result;
		try {
			automaticSurveyResponseProcessor.processSurveyResponses(List.of(externalMessage));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new RuntimeException("Interrupted while reprocessing survey response", e);
		} catch (java.util.concurrent.ExecutionException e) {
			throw new RuntimeException("Error while reprocessing survey response", e);
		} finally {
			result = save(externalMessage);
		}

		return result;
	}

	@Override
	public de.symeda.sormas.api.patch.partial_retrieval.DisplayablePartialRetrievalResponse fetchSurveyResponseFieldsForDisplay(
		String externalMessageUuid) {

		ExternalMessageDto externalMessage = getByUuid(externalMessageUuid);
		de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseWrapper latest = externalMessage.getSurveyResponseData().getLatest();
		de.symeda.sormas.api.externalmessage.survey.ExternalMessageSurveyResponseResult result = latest.getResult();

		if (result == null || result.getCaseUuid() == null) {
			logger.warn("Result was null or not link to a caseUuid, this should not occur. [{}],[{}]", externalMessage, latest);
			return new de.symeda.sormas.api.patch.partial_retrieval.DisplayablePartialRetrievalResponse();
		}

		PatchDictionary patchDictionaryWrapper = latest.getRequest().getPatchDictionary();
		LinkedHashMap<PatchField, Object> patchDictionary = patchDictionaryWrapper.getDictionary();
		if (patchDictionary == null || patchDictionary.isEmpty()) {
			logger.warn("patchDictionary was null or emtpy, this should not occur. [{}],[{}]", externalMessage, latest);
			return new de.symeda.sormas.api.patch.partial_retrieval.DisplayablePartialRetrievalResponse();
		}

		java.util.Set<String> fieldPaths = patchDictionary.keySet().stream().map(PatchField::getField).collect(Collectors.toSet());

		de.symeda.sormas.api.patch.partial_retrieval.PartialRetrievalRequest request =
			new de.symeda.sormas.api.patch.partial_retrieval.PartialRetrievalRequest().setCaseUuid(result.getCaseUuid())
				.setFieldsToRetrieve(fieldPaths);

		DisplayablePartialRetrievalResponse response = partialRetriever.retrievePartialForDisplay(request);
		logger.debug("retrieveSurveyResponseFieldsForDisplay: [{}]", response);

		return response;
	}

	public static ExternalMessageReferenceDto toReferenceDto(ExternalMessage entity) {

		if (entity == null) {
			return null;
		}

		return new ExternalMessageReferenceDto(entity.getUuid(), entity.toString());
	}

	@LocalBean
	@Stateless
	public static class ExternalMessageFacadeEjbLocal extends ExternalMessageFacadeEjb {

	}
}
