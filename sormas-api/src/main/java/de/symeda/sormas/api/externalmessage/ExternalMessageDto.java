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

package de.symeda.sormas.api.externalmessage;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Nullable;
import javax.validation.constraints.Size;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.audit.AuditIncludeProperty;
import de.symeda.sormas.api.audit.AuditedClass;
import de.symeda.sormas.api.caze.CaseClassification;
import de.symeda.sormas.api.caze.RadiographyCompatibility;
import de.symeda.sormas.api.caze.SyphilisPresentation;
import de.symeda.sormas.api.caze.Trimester;
import de.symeda.sormas.api.caze.VaccinationStatus;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportReferenceDto;
import de.symeda.sormas.api.clinicalcourse.ComplianceWithTreatment;
import de.symeda.sormas.api.clinicalcourse.HivStatus;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.epidata.ClusterType;
import de.symeda.sormas.api.epidata.ProbableRouteOfTransmission;
import de.symeda.sormas.api.exposure.InfectionSource;
import de.symeda.sormas.api.exposure.ModeOfTransmission;
import de.symeda.sormas.api.externalmessage.bundle.ExternalMessageSampleBundleDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.survey.ExternalSurveyResponseData;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.person.CauseOfDeath;
import de.symeda.sormas.api.person.PhoneNumberType;
import de.symeda.sormas.api.person.PresentCondition;
import de.symeda.sormas.api.person.Sex;
import de.symeda.sormas.api.sormastosormas.SormasToSormasShareableDto;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.therapy.TreatmentReferenceDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DependingOnFeatureType;
import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.HideForCountriesExcept;
import de.symeda.sormas.api.utils.SensitiveData;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.YesNoUnknownOther;

@AuditedClass
@DependingOnFeatureType(featureType = FeatureType.EXTERNAL_MESSAGES)
public class ExternalMessageDto extends SormasToSormasShareableDto {

	public static final String I18N_PREFIX = "ExternalMessage";

	public static final String TYPE = "type";
	public static final String DISEASE = "disease";
	public static final String DISEASE_VARIANT = "diseaseVariant";
	public static final String DISEASE_DETAILS = "diseaseDetails";
	public static final String DISEASE_VARIANT_DETAILS = "diseaseVariantDetails";
	public static final String MESSAGE_DATE_TIME = "messageDateTime";
	public static final String CASE_CLASSIFICATION = "caseClassification";
	public static final String CASE_REPORT_DATE = "caseReportDate";
	public static final String CASE_SYMPTOMS = "caseSymptoms";
	public static final String REPORTER_NAME = "reporterName";
	public static final String REPORTER_EXTERNAL_ID = "reporterExternalId";
	public static final String REPORTER_POSTAL_CODE = "reporterPostalCode";
	public static final String REPORTER_CITY = "reporterCity";
	public static final String PERSON_EXTERNAL_ID = "personExternalId";
	public static final String PERSON_NATIONAL_HEALTH_ID = "personNationalHealthId";
	public static final String PERSON_FIRST_NAME = "personFirstName";
	public static final String PERSON_LAST_NAME = "personLastName";
	public static final String PERSON_SEX = "personSex";
	public static final String PERSON_BIRTH_DATE_DD = "personBirthDateDD";
	public static final String PERSON_BIRTH_DATE_MM = "personBirthDateMM";
	public static final String PERSON_BIRTH_DATE_YYYY = "personBirthDateYYYY";
	public static final String PERSON_BIRTH_COUNTRY = "personBirthCountry";
	public static final String PERSON_CITIZENSHIP = "personCitizenship";
	public static final String SYPHILIS_PRESENTATION = "syphilisPresentation";
	public static final String STI_PROPHYLAXIS = "stiProphylaxis";
	public static final String CASE_PREGNANT = "casePregnant";
	public static final String CASE_TRIMESTER = "caseTrimester";
	public static final String PERSON_POSTAL_CODE = "personPostalCode";
	public static final String PERSON_CITY = "personCity";
	public static final String PERSON_PHONE = "personPhone";
	public static final String PERSON_PHONE_NUMBER_TYPE = "personPhoneNumberType";
	public static final String PERSON_EMAIL = "personEmail";
	public static final String PERSON_STREET = "personStreet";
	public static final String PERSON_HOUSE_NUMBER = "personHouseNumber";
	public static final String PERSON_COUNTRY = "personCountry";
	public static final String PERSON_FACILITY = "personFacility";
	public static final String PERSON_GUARDIAN_FIRST_NAME = "personGuardianFirstName";
	public static final String PERSON_GUARDIAN_LAST_NAME = "personGuardianLastName";
	public static final String PERSON_GUARDIAN_RELATIONSHIP = "personGuardianRelationship";
	public static final String PERSON_GUARDIAN_PHONE = "personGuardianPhone";
	public static final String PERSON_GUARDIAN_EMAIL = "personGuardianEmail";
	public static final String PERSON_OCCUPATION = "personOccupation";
	public static final String EXTERNAL_MESSAGE_DETAILS = "externalMessageDetails";
	public static final String PROCESSED = "processed";
	public static final String REPORT_ID = "reportId";
	public static final String REPORT_MESSAGE_ID = "reportMessageId";
	public static final String STATUS = "status";
	public static final String ASSIGNEE = "assignee";
	public static final String SURVEILLANCE_REPORT = "surveillanceReport";
	public static final String AUTOMATIC_PROCESSING_POSSIBLE = "automaticProcessingPossible";
	public static final String NOTIFIER_FIRST_NAME = "notifierFirstName";
	public static final String NOTIFIER_LAST_NAME = "notifierLastName";
	public static final String NOTIFIER_REGISTRATION_NUMBER = "notifierRegistrationNumber";
	public static final String NOTIFIER_ADDRESS = "notifierAddress";
	public static final String NOTIFIER_EMAIL = "notifierEmail";
	public static final String NOTIFIER_PHONE = "notifierPhone";
	public static final String TREATMENT_STARTED = "treatmentStarted";
	public static final String TREATMENT_NOT_APPLICABLE = "treatmentNotApplicable";
	public static final String TREATMENT_STARTED_DATE = "treatmentStartedDate";
	public static final String DIAGNOSTIC_DATE = "diagnosticDate";
	public static final String ACTIVITIES_AS_CASE = "activitiesAsCase";
	public static final String EXPOSURES = "exposures";
	public static final String TREATMENTS = "treatments";
	public static final String TREATMENT = "treatment";
	public static final String ADDITIONAL_PERSON_CONTACT_DETAILS = "additionalPersonContactDetails";
	public static final String ADDITIONAL_PERSON_ADDRESSES = "additionalPersonAddresses";
	public static final String RADIOGRAPHY_COMPATIBILITY = "radiographyCompatibility";
	public static final String OTHER_DIAGNOSTIC_CRITERIA = "otherDiagnosticCriteria";
	public static final String TUBERCULOSIS = "tuberculosis";
	public static final String HIV = "hiv";
	public static final String HIV_ART = "hivArt";
	public static final String TUBERCULOSIS_INFECTION_YEAR = "tuberculosisInfectionYear";
	public static final String PREVIOUS_TUBERCULOSIS_TREATMENT = "previousTuberculosisTreatment";
	public static final String COMPLIANCE_WITH_TREATMENT = "complianceWithTreatment";
	public static final String MALARIA = "malaria";
	public static final String MALARIA_INFECTED_YEAR = "malariaInfectedYear";
	public static final String AIRPORT_WORKER = "airportWorker";
	public static final String HEALTHCARE_PROFESSIONAL = "healthcareProfessional";
	public static final String HIV_STATUS = "hivStatus";
	public static final String PROBABLE_ROUTE_OF_TRANSMISSION = "probableRouteOfTransmission";
	public static final String PROBABLE_ROUTE_OF_TRANSMISSION_OTHER = "probableRouteOfTransmissionOther";
	public static final String SEX_WORKER = "sexWorker";
	public static final String SEX_WORKER_OTHER = "sexWorkerOther";
	public static final String CONTACT_WITH_SEX_WORKER = "contactWithSexWorker";
	public static final String CONTACT_WITH_SEX_WORKER_OTHER = "contactWithSexWorkerOther";
	public static final String MOTHER_COUNTRY_OF_BIRTH = "motherCountryOfBirth";
	public static final String MOTHER_CITIZENSHIP = "motherCitizenship";

	@AuditIncludeProperty
	private ExternalMessageType type;
	private Disease disease;
	private DiseaseVariant diseaseVariant;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String diseaseDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String diseaseVariantDetails;
	@AuditIncludeProperty
	private Date messageDateTime;

	private CaseClassification caseClassification;
	private Date caseReportDate;
	private SymptomsDto caseSymptoms;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String reporterName;
	private List<String> reporterExternalIds;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String reporterPostalCode;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String reporterCity;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personFirstName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personLastName;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String personExternalId;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personNationalHealthId;
	private Sex personSex;
	private PresentCondition personPresentCondition;
	private Integer personBirthDateDD;
	private Integer personBirthDateMM;
	private Integer personBirthDateYYYY;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private CountryReferenceDto personBirthCountry;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private CountryReferenceDto personCitizenship;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private SyphilisPresentation syphilisPresentation;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private YesNoUnknown stiProphylaxis;
	/**
	 * Whether the case person is pregnant. It is copied to {@link de.symeda.sormas.api.caze.CaseDataDto#getPregnant()} when the message
	 * is processed.
	 */
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private YesNoUnknown casePregnant;
	/**
	 * The pregnancy trimester of the case person. It is copied to {@link de.symeda.sormas.api.caze.CaseDataDto#getTrimester()} when the
	 * message is processed.
	 */
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Trimester caseTrimester;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personPostalCode;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personCity;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personStreet;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personHouseNumber;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private CountryReferenceDto personCountry;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private FacilityReferenceDto personFacility;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personPhone;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private PhoneNumberType personPhoneNumberType;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personEmail;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personGuardianFirstName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personGuardianLastName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personGuardianRelationship;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personGuardianPhone;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String personGuardianEmail;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String personOccupation;
	private YesNoUnknown treatmentStarted;
	private Boolean treatmentNotApplicable;
	private Date treatmentStartedDate;
	private Date diagnosticDate;
	private Date deceasedDate;
	private CauseOfDeath causeOfDeath;
	private Disease causeOfDeathDisease;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String causeOfDeathDetails;

	@AuditIncludeProperty
	private List<SampleReportDto> sampleReports;
	@AuditIncludeProperty
	private SurveillanceReportReferenceDto surveillanceReport;
	/**
	 * The treatment created on the case therapy when the message was processed.
	 */
	private TreatmentReferenceDto treatment;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String externalMessageDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String caseComments;

	/**
	 * Used as deduplication key for {@link ExternalMessageType#SURVEY_RESPONSE}.
	 */
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String reportId;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String reportMessageId;
	@AuditIncludeProperty
	private ExternalMessageStatus status = ExternalMessageStatus.UNPROCESSED;

	private UserReferenceDto assignee;
	/**
	 * Used in S2S context
	 */
	private UserReferenceDto reportingUser;

	private boolean automaticProcessingPossible;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String personAdditionalDetails;

	private VaccinationStatus vaccinationStatus;

	private YesNoUnknown admittedToHealthFacility;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String hospitalizationFacilityName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String hospitalizationFacilityExternalId;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String hospitalizationFacilityDepartment;
	private Date hospitalizationAdmissionDate;
	private Date hospitalizationDischargeDate;

	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String notifierFirstName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String notifierLastName;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String notifierRegistrationNumber;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String notifierAddress;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String notifierEmail;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String notifierPhone;

	private String activitiesAsCase;
	private String exposures;
	/**
	 * JSON list of {@link de.symeda.sormas.api.therapy.TreatmentDto} without therapy. They are saved on the case therapy when the
	 * message is processed.
	 */
	private String treatments;
	private String additionalPersonContactDetails;
	private String additionalPersonAddresses;

	private RadiographyCompatibility radiographyCompatibility;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String otherDiagnosticCriteria;

	private YesNoUnknown tuberculosis;
	private YesNoUnknown hiv;
	private YesNoUnknown hivArt;

	private Integer tuberculosisInfectionYear;
	private YesNoUnknown previousTuberculosisTreatment;
	private ComplianceWithTreatment complianceWithTreatment;
	private Boolean tuberculosisDirectlyObservedTreatment;
	private Boolean tuberculosisMdrXdrTuberculosis;
	private Boolean tuberculosisBeijingLineage;

	// Malaria and Dengue changes
	private YesNoUnknown malaria;
	private Integer malariaInfectedYear;
	private YesNoUnknown airportWorker;
	private YesNoUnknown healthcareProfessional;
	private ModeOfTransmission modeOfTransmission;
	private String modeOfTransmissionType;

	// MUMPS changes - Cluster changes
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String clusterIdentifier;
	private ClusterType clusterType;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String clusterTypeText;
	private Boolean clusterRelated;

	// Diphtheria changes - suspected vehicle of infection
	private Set<InfectionSource> infectionSource;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String infectionSourceText;

	private HivStatus hivStatus;
	private ProbableRouteOfTransmission probableRouteOfTransmission;
	private YesNoUnknownOther sexWorker;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String contactWithSexWorkerOther;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String sexWorkerOther;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String probableRouteOfTransmissionOther;
	private YesNoUnknownOther contactWithSexWorker;
	private CountryReferenceDto motherCountryOfBirth;
	private CountryReferenceDto motherCitizenship;

	/**
	 * Will only be present for: {@link ExternalMessageType#SURVEY_RESPONSE} to represent the pair.
	 */
	@Nullable
	private ExternalSurveyResponseData surveyResponseData;

	@Nullable
	private ExternalMessageCaseDataDto externalMessageCaseData;

	public ExternalMessageType getType() {
		return type;
	}

	public void setType(ExternalMessageType type) {
		this.type = type;
	}

	public Disease getDisease() {
		return disease;
	}

	public void setDisease(Disease disease) {
		this.disease = disease;
	}

	public DiseaseVariant getDiseaseVariant() {
		return diseaseVariant;
	}

	public void setDiseaseVariant(DiseaseVariant diseaseVariant) {
		this.diseaseVariant = diseaseVariant;
	}

	public String getDiseaseDetails() {
		return diseaseDetails;
	}

	public void setDiseaseDetails(String diseaseDetails) {
		this.diseaseDetails = diseaseDetails;
	}

	public String resolveDiseaseDetails() {
		if (externalMessageCaseData != null && externalMessageCaseData.getCaseData() != null) {
			return StringUtils.defaultIfBlank(externalMessageCaseData.getCaseData().getDiseaseDetails(), diseaseDetails);
		}
		return diseaseDetails;
	}

	public String getDiseaseVariantDetails() {
		return diseaseVariantDetails;
	}

	public void setDiseaseVariantDetails(String diseaseVariantDetails) {
		this.diseaseVariantDetails = diseaseVariantDetails;
	}

	public Date getMessageDateTime() {
		return messageDateTime;
	}

	public void setMessageDateTime(Date messageDateTime) {
		this.messageDateTime = messageDateTime;
	}

	public CaseClassification getCaseClassification() {
		return caseClassification;
	}

	public void setCaseClassification(CaseClassification caseClassification) {
		this.caseClassification = caseClassification;
	}

	public Date getCaseReportDate() {
		return caseReportDate;
	}

	public void setCaseReportDate(Date caseReportDate) {
		this.caseReportDate = caseReportDate;
	}

	public void setCaseSymptoms(SymptomsDto caseSymptoms) {
		this.caseSymptoms = caseSymptoms;
	}

	public SymptomsDto getCaseSymptoms() {
		return caseSymptoms;
	}

	public String getReporterName() {
		return reporterName;
	}

	public void setReporterName(String reporterName) {
		this.reporterName = reporterName;
	}

	public List<String> getReporterExternalIds() {
		return reporterExternalIds;
	}

	public void setReporterExternalIds(List<String> reporterExternalIds) {
		this.reporterExternalIds = reporterExternalIds;
	}

	public String getReporterPostalCode() {
		return reporterPostalCode;
	}

	public void setReporterPostalCode(String reporterPostalCode) {
		this.reporterPostalCode = reporterPostalCode;
	}

	public String getReporterCity() {
		return reporterCity;
	}

	public void setReporterCity(String reporterCity) {
		this.reporterCity = reporterCity;
	}

	public String getPersonExternalId() {
		return personExternalId;
	}

	public void setPersonExternalId(String personExternalId) {
		this.personExternalId = personExternalId;
	}

	public String getPersonNationalHealthId() {
		return personNationalHealthId;
	}

	public void setPersonNationalHealthId(String personNationalHealthId) {
		this.personNationalHealthId = personNationalHealthId;
	}

	public String getPersonFirstName() {
		return personFirstName;
	}

	public void setPersonFirstName(String personFirstName) {
		this.personFirstName = personFirstName;
	}

	public String getPersonLastName() {
		return personLastName;
	}

	public void setPersonLastName(String personLastName) {
		this.personLastName = personLastName;
	}

	public Sex getPersonSex() {
		return personSex;
	}

	public void setPersonSex(Sex personSex) {
		this.personSex = personSex;
	}

	public PresentCondition getPersonPresentCondition() {
		return personPresentCondition;
	}

	public void setPersonPresentCondition(PresentCondition personPresentCondition) {
		this.personPresentCondition = personPresentCondition;
	}

	public Integer getPersonBirthDateDD() {
		return personBirthDateDD;
	}

	public void setPersonBirthDateDD(Integer personBirthDateDD) {
		this.personBirthDateDD = personBirthDateDD;
	}

	public Integer getPersonBirthDateMM() {
		return personBirthDateMM;
	}

	public void setPersonBirthDateMM(Integer personBirthDateMM) {
		this.personBirthDateMM = personBirthDateMM;
	}

	public Integer getPersonBirthDateYYYY() {
		return personBirthDateYYYY;
	}

	public void setPersonBirthDateYYYY(Integer personBirthDateYYYY) {
		this.personBirthDateYYYY = personBirthDateYYYY;
	}

	public String getPersonPostalCode() {
		return personPostalCode;
	}

	public void setPersonPostalCode(String personPostalCode) {
		this.personPostalCode = personPostalCode;
	}

	public String getPersonCity() {
		return personCity;
	}

	public void setPersonCity(String personCity) {
		this.personCity = personCity;
	}

	public String getPersonStreet() {
		return personStreet;
	}

	public void setPersonStreet(String personStreet) {
		this.personStreet = personStreet;
	}

	public String getPersonHouseNumber() {
		return personHouseNumber;
	}

	public void setPersonHouseNumber(String personHouseNumber) {
		this.personHouseNumber = personHouseNumber;
	}

	public CountryReferenceDto getPersonCountry() {
		return personCountry;
	}

	public void setPersonCountry(CountryReferenceDto personCountry) {
		this.personCountry = personCountry;
	}

	public CountryReferenceDto getPersonBirthCountry() {
		return personBirthCountry;
	}

	public void setPersonBirthCountry(CountryReferenceDto personBirthCountry) {
		this.personBirthCountry = personBirthCountry;
	}

	public CountryReferenceDto getPersonCitizenship() {
		return personCitizenship;
	}

	public void setPersonCitizenship(CountryReferenceDto personCitizenship) {
		this.personCitizenship = personCitizenship;
	}

	public SyphilisPresentation getSyphilisPresentation() {
		return syphilisPresentation;
	}

	public void setSyphilisPresentation(SyphilisPresentation syphilisPresentation) {
		this.syphilisPresentation = syphilisPresentation;
	}

	public YesNoUnknown getStiProphylaxis() {
		return stiProphylaxis;
	}

	public void setStiProphylaxis(YesNoUnknown stiProphylaxis) {
		this.stiProphylaxis = stiProphylaxis;
	}

	public YesNoUnknown getCasePregnant() {
		return casePregnant;
	}

	public void setCasePregnant(YesNoUnknown casePregnant) {
		this.casePregnant = casePregnant;
	}

	public Trimester getCaseTrimester() {
		return caseTrimester;
	}

	public void setCaseTrimester(Trimester caseTrimester) {
		this.caseTrimester = caseTrimester;
	}

	public FacilityReferenceDto getPersonFacility() {
		return personFacility;
	}

	public void setPersonFacility(FacilityReferenceDto personFacility) {
		this.personFacility = personFacility;
	}

	public String getPersonPhone() {
		return personPhone;
	}

	public void setPersonPhone(String personPhone) {
		this.personPhone = personPhone;
	}

	public PhoneNumberType getPersonPhoneNumberType() {
		return personPhoneNumberType;
	}

	public void setPersonPhoneNumberType(PhoneNumberType personPhoneNumberType) {
		this.personPhoneNumberType = personPhoneNumberType;
	}

	public String getPersonEmail() {
		return personEmail;
	}

	public void setPersonEmail(String personEmail) {
		this.personEmail = personEmail;
	}

	public String getPersonGuardianFirstName() {
		return personGuardianFirstName;
	}

	public void setPersonGuardianFirstName(String personGuardianFirstName) {
		this.personGuardianFirstName = personGuardianFirstName;
	}

	public String getPersonGuardianLastName() {
		return personGuardianLastName;
	}

	public void setPersonGuardianLastName(String personGuardianLastName) {
		this.personGuardianLastName = personGuardianLastName;
	}

	public String getPersonGuardianRelationship() {
		return personGuardianRelationship;
	}

	public void setPersonGuardianRelationship(String personGuardianRelationship) {
		this.personGuardianRelationship = personGuardianRelationship;
	}

	public String getPersonGuardianPhone() {
		return personGuardianPhone;
	}

	public void setPersonGuardianPhone(String personGuardianPhone) {
		this.personGuardianPhone = personGuardianPhone;
	}

	public String getPersonGuardianEmail() {
		return personGuardianEmail;
	}

	public void setPersonGuardianEmail(String personGuardianEmail) {
		this.personGuardianEmail = personGuardianEmail;
	}

	public String getPersonOccupation() {
		return personOccupation;
	}

	public void setPersonOccupation(String personOccupation) {
		this.personOccupation = personOccupation;
	}

	public String getExternalMessageDetails() {
		return externalMessageDetails;
	}

	public void setExternalMessageDetails(String externalMessageDetails) {
		this.externalMessageDetails = externalMessageDetails;
	}

	public String getCaseComments() {
		return caseComments;
	}

	public void setCaseComments(String caseComments) {
		this.caseComments = caseComments;
	}

	public ExternalMessageStatus getStatus() {
		return status;
	}

	public void setStatus(ExternalMessageStatus status) {
		this.status = status;
	}

	public String getReportId() {
		return reportId;
	}

	public void setReportId(String reportId) {
		this.reportId = reportId;
	}

	public String getReportMessageId() {
		return reportMessageId;
	}

	public void setReportMessageId(String reportMessageId) {
		this.reportMessageId = reportMessageId;
	}

	public UserReferenceDto getAssignee() {
		return assignee;
	}

	public void setAssignee(UserReferenceDto assignee) {
		this.assignee = assignee;
	}

	public SurveillanceReportReferenceDto getSurveillanceReport() {
		return surveillanceReport;
	}

	public void setSurveillanceReport(SurveillanceReportReferenceDto surveillanceReport) {
		this.surveillanceReport = surveillanceReport;
	}

	public VaccinationStatus getVaccinationStatus() {
		return vaccinationStatus;
	}

	public void setVaccinationStatus(VaccinationStatus vaccinationStatus) {
		this.vaccinationStatus = vaccinationStatus;
	}

	public YesNoUnknown getAdmittedToHealthFacility() {
		return admittedToHealthFacility;
	}

	public void setAdmittedToHealthFacility(YesNoUnknown admittedToHealthFacility) {
		this.admittedToHealthFacility = admittedToHealthFacility;
	}

	public String getHospitalizationFacilityName() {
		return hospitalizationFacilityName;
	}

	public void setHospitalizationFacilityName(String hospitalizationFacilityName) {
		this.hospitalizationFacilityName = hospitalizationFacilityName;
	}

	public String getHospitalizationFacilityExternalId() {
		return hospitalizationFacilityExternalId;
	}

	public void setHospitalizationFacilityExternalId(String hospitalizationFacilityExternalId) {
		this.hospitalizationFacilityExternalId = hospitalizationFacilityExternalId;
	}

	public String getHospitalizationFacilityDepartment() {
		return hospitalizationFacilityDepartment;
	}

	public void setHospitalizationFacilityDepartment(String hospitalizationFacilityDepartment) {
		this.hospitalizationFacilityDepartment = hospitalizationFacilityDepartment;
	}

	public Date getHospitalizationAdmissionDate() {
		return hospitalizationAdmissionDate;
	}

	public void setHospitalizationAdmissionDate(Date hospitalizationAdmissionDate) {
		this.hospitalizationAdmissionDate = hospitalizationAdmissionDate;
	}

	public Date getHospitalizationDischargeDate() {
		return hospitalizationDischargeDate;
	}

	public void setHospitalizationDischargeDate(Date hospitalizationDischargeDate) {
		this.hospitalizationDischargeDate = hospitalizationDischargeDate;
	}

	public String getNotifierFirstName() {
		return notifierFirstName;
	}

	public void setNotifierFirstName(String notifierFirstName) {
		this.notifierFirstName = notifierFirstName;
	}

	public String getNotifierLastName() {
		return notifierLastName;
	}

	public void setNotifierLastName(String notifierLastName) {
		this.notifierLastName = notifierLastName;
	}

	public String getNotifierRegistrationNumber() {
		return notifierRegistrationNumber;
	}

	public void setNotifierRegistrationNumber(String notifierRegistrationNumber) {
		this.notifierRegistrationNumber = notifierRegistrationNumber;
	}

	public String getNotifierAddress() {
		return notifierAddress;
	}

	public void setNotifierAddress(String notifierAddress) {
		this.notifierAddress = notifierAddress;
	}

	public String getNotifierEmail() {
		return notifierEmail;
	}

	public void setNotifierEmail(String notifierEmail) {
		this.notifierEmail = notifierEmail;
	}

	public String getNotifierPhone() {
		return notifierPhone;
	}

	public void setNotifierPhone(String notifierPhone) {
		this.notifierPhone = notifierPhone;
	}

	public YesNoUnknown getTreatmentStarted() {
		return treatmentStarted;
	}

	public void setTreatmentStarted(YesNoUnknown treatmentStarted) {
		this.treatmentStarted = treatmentStarted;
	}

	public Boolean getTreatmentNotApplicable() {
		return treatmentNotApplicable;
	}

	public void setTreatmentNotApplicable(Boolean treatmentNotApplicable) {
		this.treatmentNotApplicable = treatmentNotApplicable;
	}

	public Date getTreatmentStartedDate() {
		return treatmentStartedDate;
	}

	public void setTreatmentStartedDate(Date treatmentStartedDate) {
		this.treatmentStartedDate = treatmentStartedDate;
	}

	public Date getDiagnosticDate() {
		return diagnosticDate;
	}

	public void setDiagnosticDate(Date diagnosticDate) {
		this.diagnosticDate = diagnosticDate;
	}

	public static ExternalMessageDto build() {

		ExternalMessageDto message = new ExternalMessageDto();
		message.setUuid(DataHelper.createUuid());
		return message;
	}

	public ExternalMessageReferenceDto toReference() {
		return new ExternalMessageReferenceDto(getUuid());
	}

	/**
	 * This method does never return null. When there are no sample reports, a new sample report is built and returned (in a list).
	 * Alternatively, {@link ExternalMessageDto#getSampleReports()} can be used.
	 * <p>
	 * WHY: we are assuming that this was done to have a link between an external message and a case. Because there is no other hard link
	 * between both.
	 * 
	 * @return List containing related sample reports or a newly built sample report
	 */
	@JsonIgnore
	public List<SampleReportDto> getSampleReportsNullSafe() {
		if (externalMessageCaseData != null) {
			if (externalMessageCaseData.getSampleBundles().isEmpty()) {
				addSampleReport(SampleReportDto.build());
			}
			return getSampleReports();
		}
		if (sampleReports == null) {
			sampleReports = new ArrayList<>();
		}
		if (sampleReports.isEmpty()) {
			SampleReportDto sampleReport = SampleReportDto.build();
			sampleReport.setLabMessage(this.toReference());
			sampleReports.add(sampleReport);
		}
		return sampleReports;
	}

	/**
	 * Please note that this method may return null as a valid behaviour.
	 * Alternatively {@link ExternalMessageDto#getSampleReportsNullSafe()} can be used.
	 * 
	 * @return List of related sample reports (if any)
	 */
	public List<SampleReportDto> getSampleReports() {
		return externalMessageCaseData == null
			? sampleReports
			: externalMessageCaseData.getSampleBundles().stream().map(ExternalMessageSampleBundleDto::getSampleReport).collect(Collectors.toList());
	}

	/**
	 * Use this method only if you want to discard already added sample reports. In that case, remember to set the according reference in
	 * the sample report ({@link SampleReportDto#setLabMessage(ExternalMessageReferenceDto)}).
	 * Otherwise, use the {@link ExternalMessageDto#addSampleReport(SampleReportDto)}.
	 *
	 */
	public void setSampleReports(List<SampleReportDto> sampleReports) {
		this.sampleReports = new ArrayList<>(sampleReports);
	}

	public void addSampleReport(SampleReportDto sampleReport) {

		sampleReport.setLabMessage(this.toReference());
		if (externalMessageCaseData != null) {
			ExternalMessageSampleBundleDto bundle = new ExternalMessageSampleBundleDto();
			bundle.setSampleReport(sampleReport);
			externalMessageCaseData.getSampleBundles().add(bundle);
			return;
		}
		if (sampleReports == null) {
			sampleReports = new ArrayList<>();
		}
		sampleReports.add(sampleReport);

	}

	@Override
	public UserReferenceDto getReportingUser() {
		return reportingUser;
	}

	@Override
	public void setReportingUser(UserReferenceDto reportingUser) {
		this.reportingUser = reportingUser;
	}

	public boolean isAutomaticProcessingPossible() {
		return automaticProcessingPossible;
	}

	public void setAutomaticProcessingPossible(boolean automaticProcessingPossible) {
		this.automaticProcessingPossible = automaticProcessingPossible;
	}

	public String getPersonAdditionalDetails() {
		return personAdditionalDetails;
	}

	public void setPersonAdditionalDetails(String personAdditionalDetails) {
		this.personAdditionalDetails = personAdditionalDetails;
	}

	public String getActivitiesAsCase() {
		return activitiesAsCase;
	}

	public void setActivitiesAsCase(String activitiesAsCase) {
		this.activitiesAsCase = activitiesAsCase;
	}

	public String getAdditionalPersonContactDetails() {
		return additionalPersonContactDetails;
	}

	public void setAdditionalPersonContactDetails(String additionalPersonContactDetails) {
		this.additionalPersonContactDetails = additionalPersonContactDetails;
	}

	public String getAdditionalPersonAddresses() {
		return additionalPersonAddresses;
	}

	public void setAdditionalPersonAddresses(String additionalPersonAddresses) {
		this.additionalPersonAddresses = additionalPersonAddresses;
	}

	public String getExposures() {
		return exposures;
	}

	public void setExposures(String exposures) {
		this.exposures = exposures;
	}

	public String getTreatments() {
		return treatments;
	}

	public void setTreatments(String treatments) {
		this.treatments = treatments;
	}

	public TreatmentReferenceDto getTreatment() {
		return treatment;
	}

	public void setTreatment(TreatmentReferenceDto treatment) {
		this.treatment = treatment;
	}

	public Date getDeceasedDate() {
		return deceasedDate;
	}

	public void setDeceasedDate(Date deceasedDate) {
		this.deceasedDate = deceasedDate;
	}

	public CauseOfDeath getCauseOfDeath() {
		return causeOfDeath;
	}

	public void setCauseOfDeath(CauseOfDeath causeOfDeath) {
		this.causeOfDeath = causeOfDeath;
	}

	public String getCauseOfDeathDetails() {
		return causeOfDeathDetails;
	}

	public void setCauseOfDeathDetails(String causeOfDeathDetails) {
		this.causeOfDeathDetails = causeOfDeathDetails;
	}

	public Disease getCauseOfDeathDisease() {
		return causeOfDeathDisease;
	}

	public void setCauseOfDeathDisease(Disease causeOfDeathDisease) {
		this.causeOfDeathDisease = causeOfDeathDisease;
	}

	public RadiographyCompatibility getRadiographyCompatibility() {
		return radiographyCompatibility;
	}

	public void setRadiographyCompatibility(RadiographyCompatibility radiographyCompatibility) {
		this.radiographyCompatibility = radiographyCompatibility;
	}

	public String getOtherDiagnosticCriteria() {
		return otherDiagnosticCriteria;
	}

	public void setOtherDiagnosticCriteria(String otherDiagnosticCriteria) {
		this.otherDiagnosticCriteria = otherDiagnosticCriteria;
	}

	public YesNoUnknown getTuberculosis() {
		return tuberculosis;
	}

	public void setTuberculosis(YesNoUnknown tuberculosis) {
		this.tuberculosis = tuberculosis;
	}

	public YesNoUnknown getHiv() {
		return hiv;
	}

	public void setHiv(YesNoUnknown hiv) {
		this.hiv = hiv;
	}

	public YesNoUnknown getHivArt() {
		return hivArt;
	}

	public void setHivArt(YesNoUnknown hivArt) {
		this.hivArt = hivArt;
	}

	public Integer getTuberculosisInfectionYear() {
		return tuberculosisInfectionYear;
	}

	public void setTuberculosisInfectionYear(Integer tuberculosisInfectionYear) {
		this.tuberculosisInfectionYear = tuberculosisInfectionYear;
	}

	public YesNoUnknown getPreviousTuberculosisTreatment() {
		return previousTuberculosisTreatment;
	}

	public void setPreviousTuberculosisTreatment(YesNoUnknown previousTuberculosisTreatment) {
		this.previousTuberculosisTreatment = previousTuberculosisTreatment;
	}

	public ComplianceWithTreatment getComplianceWithTreatment() {
		return complianceWithTreatment;
	}

	public void setComplianceWithTreatment(ComplianceWithTreatment complianceWithTreatment) {
		this.complianceWithTreatment = complianceWithTreatment;
	}

	public Boolean getTuberculosisDirectlyObservedTreatment() {
		return tuberculosisDirectlyObservedTreatment;
	}

	public void setTuberculosisDirectlyObservedTreatment(Boolean tuberculosisDirectlyObservedTreatment) {
		this.tuberculosisDirectlyObservedTreatment = tuberculosisDirectlyObservedTreatment;
	}

	public Boolean getTuberculosisMdrXdrTuberculosis() {
		return tuberculosisMdrXdrTuberculosis;
	}

	public void setTuberculosisMdrXdrTuberculosis(Boolean tuberculosisMdrXdrTuberculosis) {
		this.tuberculosisMdrXdrTuberculosis = tuberculosisMdrXdrTuberculosis;
	}

	public Boolean getTuberculosisBeijingLineage() {
		return tuberculosisBeijingLineage;
	}

	public void setTuberculosisBeijingLineage(Boolean tuberculosisBeijingLineage) {
		this.tuberculosisBeijingLineage = tuberculosisBeijingLineage;
	}

	public YesNoUnknown getMalaria() {
		return malaria;
	}

	public void setMalaria(YesNoUnknown malaria) {
		this.malaria = malaria;
	}

	public Integer getMalariaInfectedYear() {
		return malariaInfectedYear;
	}

	public void setMalariaInfectedYear(Integer malariaInfectedYear) {
		this.malariaInfectedYear = malariaInfectedYear;
	}

	public YesNoUnknown getAirportWorker() {
		return airportWorker;
	}

	public void setAirportWorker(YesNoUnknown airportWorker) {
		this.airportWorker = airportWorker;
	}

	public YesNoUnknown getHealthcareProfessional() {
		return healthcareProfessional;
	}

	public void setHealthcareProfessional(YesNoUnknown healthcareProfessional) {
		this.healthcareProfessional = healthcareProfessional;
	}

	public ModeOfTransmission getModeOfTransmission() {
		return modeOfTransmission;
	}

	public void setModeOfTransmission(ModeOfTransmission modeOfTransmission) {
		this.modeOfTransmission = modeOfTransmission;
	}

	public String getModeOfTransmissionType() {
		return modeOfTransmissionType;
	}

	public void setModeOfTransmissionType(String modeOfTransmissionType) {
		this.modeOfTransmissionType = modeOfTransmissionType;
	}

	public HivStatus getHivStatus() {
		return hivStatus;
	}

	public void setHivStatus(HivStatus hivStatus) {
		this.hivStatus = hivStatus;
	}

	public ProbableRouteOfTransmission getProbableRouteOfTransmission() {
		return probableRouteOfTransmission;
	}

	public void setProbableRouteOfTransmission(ProbableRouteOfTransmission probableRouteOfTransmission) {
		this.probableRouteOfTransmission = probableRouteOfTransmission;
	}

	public YesNoUnknownOther getContactWithSexWorker() {
		return contactWithSexWorker;
	}

	public void setContactWithSexWorker(YesNoUnknownOther contactWithSexWorker) {
		this.contactWithSexWorker = contactWithSexWorker;
	}

	public CountryReferenceDto getMotherCountryOfBirth() {
		return motherCountryOfBirth;
	}

	public void setMotherCountryOfBirth(CountryReferenceDto motherCountryOfBirth) {
		this.motherCountryOfBirth = motherCountryOfBirth;
	}

	public CountryReferenceDto getMotherCitizenship() {
		return motherCitizenship;
	}

	public void setMotherCitizenship(CountryReferenceDto motherCitizenship) {
		this.motherCitizenship = motherCitizenship;
	}

	@Nullable
	public ExternalSurveyResponseData getSurveyResponseData() {
		return surveyResponseData;
	}

	public ExternalMessageDto setSurveyResponseData(@Nullable ExternalSurveyResponseData surveyResponseData) {
		this.surveyResponseData = surveyResponseData;
		return this;
	}

	public String getClusterIdentifier() {
		return clusterIdentifier;
	}

	public void setClusterIdentifier(String clusterIdentifier) {
		this.clusterIdentifier = clusterIdentifier;
	}

	public ClusterType getClusterType() {
		return clusterType;
	}

	public void setClusterType(ClusterType clusterType) {
		this.clusterType = clusterType;
	}

	public String getClusterTypeText() {
		return clusterTypeText;
	}

	public void setClusterTypeText(String clusterTypeText) {
		this.clusterTypeText = clusterTypeText;
	}

	public Boolean getClusterRelated() {
		return clusterRelated;
	}

	public void setClusterRelated(Boolean clusterRelated) {
		this.clusterRelated = clusterRelated;
	}

	public Set<InfectionSource> getInfectionSource() {
		return infectionSource;
	}

	public void setInfectionSource(Set<InfectionSource> infectionSource) {
		this.infectionSource = infectionSource;
	}

	public String getInfectionSourceText() {
		return infectionSourceText;
	}

	public void setInfectionSourceText(String infectionSourceText) {
		this.infectionSourceText = infectionSourceText;
	}

	public String getProbableRouteOfTransmissionOther() {
		return probableRouteOfTransmissionOther;
	}

	public void setProbableRouteOfTransmissionOther(String probableRouteOfTransmissionOther) {
		this.probableRouteOfTransmissionOther = probableRouteOfTransmissionOther;
	}

	public String getSexWorkerOther() {
		return sexWorkerOther;
	}

	public void setSexWorkerOther(String sexWorkerOther) {
		this.sexWorkerOther = sexWorkerOther;
	}

	public String getContactWithSexWorkerOther() {
		return contactWithSexWorkerOther;
	}

	public void setContactWithSexWorkerOther(String contactWithSexWorkerOther) {
		this.contactWithSexWorkerOther = contactWithSexWorkerOther;
	}

	public YesNoUnknownOther getSexWorker() {
		return sexWorker;
	}

	public void setSexWorker(YesNoUnknownOther sexWorker) {
		this.sexWorker = sexWorker;
	}

	@Nullable
	public ExternalMessageCaseDataDto getExternalMessageCaseData() {
		return externalMessageCaseData;
	}

	public void setExternalMessageCaseData(@Nullable ExternalMessageCaseDataDto externalMessageCaseDataDto) {
		this.externalMessageCaseData = externalMessageCaseDataDto;
	}
}
