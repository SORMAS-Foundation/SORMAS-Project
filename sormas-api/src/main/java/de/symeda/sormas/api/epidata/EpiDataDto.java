/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *******************************************************************************/
package de.symeda.sormas.api.epidata;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.validation.Valid;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.ImportIgnore;
import de.symeda.sormas.api.activityascase.ActivityAsCaseDto;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.exposure.InfectionSource;
import de.symeda.sormas.api.exposure.ModeOfTransmission;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DependingOnFeatureType;
import de.symeda.sormas.api.utils.Diseases;
import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.HideForCountriesExcept;
import de.symeda.sormas.api.utils.SensitiveData;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.YesNoUnknownOther;
import de.symeda.sormas.api.utils.pseudonymization.PseudonymizableDto;

@DependingOnFeatureType(featureType = {
	FeatureType.CASE_SURVEILANCE,
	FeatureType.CONTACT_TRACING })
public class EpiDataDto extends PseudonymizableDto {

	private static final long serialVersionUID = 6292411396563549093L;

	public static final String I18N_PREFIX = "EpiData";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";

	public static final String EXPOSURE_DETAILS_KNOWN = "exposureDetailsKnown";
	public static final String ACTIVITY_AS_CASE_DETAILS_KNOWN = "activityAsCaseDetailsKnown";
	public static final String CONTACT_WITH_SOURCE_CASE_KNOWN = "contactWithSourceCaseKnown";
	public static final String EXPOSURES = "exposures";
	public static final String ACTIVITIES_AS_CASE = "activitiesAsCase";
	public static final String AREA_INFECTED_ANIMALS = "areaInfectedAnimals";
	public static final String HIGH_TRANSMISSION_RISK_AREA = "highTransmissionRiskArea";
	public static final String LARGE_OUTBREAKS_AREA = "largeOutbreaksArea";
	public static final String CASE_IMPORTED_STATUS = "caseImportedStatus";
	public static final String CLUSTER_TYPE = "clusterType";
	public static final String CLUSTER_TYPE_TEXT = "clusterTypeText";
	public static final String CLUSTER_RELATED = "clusterRelated";
	public static final String MODE_OF_TRANSMISSION = "modeOfTransmission";
	public static final String MODE_OF_TRANSMISSION_TYPE = "modeOfTransmissionType";
	public static final String INFECTION_SOURCE = "infectionSource";
	public static final String INFECTION_SOURCE_TEXT = "infectionSourceText";
	public static final String IMPORTED_CASE = "importedCase";
	public static final String COUNTRY = "country";
	public static final String OTHER_DETAILS = "otherDetails";
	public static final String AIRPORT_WORKER = "airportWorker";
	public static final String HEALTHCARE_PROFESSIONAL = "healthcareProfessional";
	public static final String PLACE_OF_INFECTION = "placeOfInfection";
	public static final String RESIDENCE_AT_ONSET = "residenceAtOnset";
	public static final String RESIDENCE_AT_ONSET_COUNTRY = "residenceAtOnsetCountry";
	public static final String CLUSTER_IDENTIFIER = "clusterIdentifier";
	public static final String PROBABLE_ROUTE_OF_TRANSMISSION = "probableRouteOfTransmission";
	public static final String PROBABLE_ROUTE_OF_TRANSMISSION_OTHER = "probableRouteOfTransmissionOther";
	public static final String MOTHER_COUNTRY_OF_BIRTH = "motherCountryOfBirth";
	public static final String MOTHER_CITIZENSHIP = "motherCitizenship";
	public static final String SEX_WORKER = "sexWorker";
	public static final String SEX_WORKER_OTHER = "sexWorkerOther";
	public static final String CONTACT_WITH_SEX_WORKER = "contactWithSexWorker";
	public static final String CONTACT_WITH_SEX_WORKER_OTHER = "contactWithSexWorkerOther";
	public static final String TYPE_OF_CLINICAL_SERVICE = "typeOfClinicalService";
	public static final String PATIENT_ILL_LOCATION = "patientIllLocation";

	private YesNoUnknown exposureDetailsKnown;

	private String additionalFieldsJson;
	private YesNoUnknown activityAsCaseDetailsKnown;
	private YesNoUnknown contactWithSourceCaseKnown;
	@Diseases(value = Disease.GONOCOCCAL_INFECTION, hide = true)
	private YesNoUnknown highTransmissionRiskArea;
	@Diseases(value = Disease.GONOCOCCAL_INFECTION, hide = true)
	private YesNoUnknown largeOutbreaksArea;
	@Diseases({
		Disease.MEASLES,
		Disease.DIPHTHERIA })
	private CaseImportedStatus caseImportedStatus;

	@Diseases({
		Disease.CRYPTOSPORIDIOSIS,
		Disease.GIARDIASIS,
		Disease.SALMONELLOSIS,
		Disease.SHIGELLOSIS,
		Disease.MUMPS,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	private YesNoUnknown importedCase;

	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	@Diseases({
		Disease.MEASLES,
		Disease.MUMPS,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	private ClusterType clusterType;

	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	@Diseases({
		Disease.MEASLES,
		Disease.MUMPS,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	private boolean clusterRelated;

	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	@Diseases({
		Disease.MEASLES,
		Disease.MUMPS,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	private String clusterTypeText;

	// lab message(MEAS-1 & MUMP-1) has been mapped to this identifier
	@Diseases({
		Disease.MUMPS,
		Disease.MEASLES,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String clusterIdentifier;

	@Diseases({
		Disease.AFP,
		Disease.GUINEA_WORM,
		Disease.NEW_INFLUENZA,
		Disease.ANTHRAX,
		Disease.POLIO,
		Disease.UNDEFINED,
		Disease.OTHER })
	private YesNoUnknown areaInfectedAnimals;

	@Diseases({
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.MALARIA,
		Disease.SHIGELLOSIS })
	private ModeOfTransmission modeOfTransmission;

	@Diseases({
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.MALARIA,
		Disease.SHIGELLOSIS })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String modeOfTransmissionType;

	@Diseases({
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.SHIGELLOSIS,
		Disease.DIPHTHERIA })
	@JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
	private Set<InfectionSource> infectionSource;

	@Diseases({
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.SHIGELLOSIS,
		Disease.DIPHTHERIA })
	private String infectionSourceText;

	@Diseases({
		Disease.CRYPTOSPORIDIOSIS,
		Disease.GIARDIASIS,
		Disease.SALMONELLOSIS,
		Disease.SHIGELLOSIS,
		Disease.MUMPS,
		Disease.DIPHTHERIA,
		Disease.RUBELLA })
	private CountryReferenceDto country;

	@Valid
	private List<ExposureDto> exposures = new ArrayList<>();

	@Valid
	private List<ActivityAsCaseDto> activitiesAsCase = new ArrayList<>();

	private String otherDetails;
	// airport worker should be applicable for all countries and diseases.
	@Diseases(value = Disease.GONOCOCCAL_INFECTION, hide = true)
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_GERMANY,
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	private YesNoUnknown airportWorker;
	@Diseases({
		Disease.MALARIA })
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	private YesNoUnknown healthcareProfessional;

	@Diseases({
		Disease.DENGUE,
		Disease.SYPHILIS,
		Disease.SHIGELLOSIS })
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	@Size(max = 255, message = Validations.textTooLong)
	private String placeOfInfection;

	@Diseases({
		Disease.DENGUE,
		Disease.SHIGELLOSIS,
		Disease.RUBELLA })
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	@SensitiveData
	@Size(max = 255, message = Validations.textTooLong)
	private String residenceAtOnset;

	@Diseases({
		Disease.DENGUE,
		Disease.SHIGELLOSIS,
		Disease.RUBELLA })
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	private CountryReferenceDto residenceAtOnsetCountry;

	/**
	 * #13399 - the place where the patient became ill, moved here from {@code SymptomsDto.patientIllLocation}. Free text,
	 * shown for cases only (the epi data form hides it for contacts).
	 * <p>
	 * Example: an AFP case with "Village school, Kano" keeps this value in its epi data instead of its symptoms.
	 */
	@Diseases({
		Disease.AFP,
		Disease.GUINEA_WORM,
		Disease.MONKEYPOX,
		Disease.POLIO,
		Disease.UNDEFINED,
		Disease.OTHER })
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String patientIllLocation;

	@Diseases({
		Disease.SYPHILIS,
		Disease.GONOCOCCAL_INFECTION })
	private ProbableRouteOfTransmission probableRouteOfTransmission;

	@Diseases({
		Disease.SYPHILIS,
		Disease.GONOCOCCAL_INFECTION })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String probableRouteOfTransmissionOther;

	@Diseases({
		Disease.SYPHILIS })
	private CountryReferenceDto motherCountryOfBirth;

	@Diseases({
		Disease.SYPHILIS })
	private CountryReferenceDto motherCitizenship;

	@Diseases({
		Disease.SYPHILIS })
	private YesNoUnknownOther sexWorker;

	@Diseases({
		Disease.SYPHILIS })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String sexWorkerOther;

	@Diseases({
		Disease.SYPHILIS,
		Disease.GONOCOCCAL_INFECTION })
	private YesNoUnknownOther contactWithSexWorker;

	@Diseases({
		Disease.SYPHILIS,
		Disease.GONOCOCCAL_INFECTION })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String contactWithSexWorkerOther;

	@Diseases({
		Disease.SYPHILIS })
	private TypeOfClinicalService typeOfClinicalService;

	public YesNoUnknown getExposureDetailsKnown() {
		return exposureDetailsKnown;
	}

	public void setExposureDetailsKnown(YesNoUnknown exposureDetailsKnown) {
		this.exposureDetailsKnown = exposureDetailsKnown;
	}

	public YesNoUnknown getActivityAsCaseDetailsKnown() {
		return activityAsCaseDetailsKnown;
	}

	public void setActivityAsCaseDetailsKnown(YesNoUnknown activityAsCaseDetailsKnown) {
		this.activityAsCaseDetailsKnown = activityAsCaseDetailsKnown;
	}

	@ImportIgnore
	public List<ExposureDto> getExposures() {
		return exposures;
	}

	public void setExposures(List<ExposureDto> exposures) {
		this.exposures = exposures;
	}

	@ImportIgnore
	public List<ActivityAsCaseDto> getActivitiesAsCase() {
		return activitiesAsCase;
	}

	public void setActivitiesAsCase(List<ActivityAsCaseDto> activitiesAsCase) {
		this.activitiesAsCase = activitiesAsCase;
	}

	public YesNoUnknown getContactWithSourceCaseKnown() {
		return contactWithSourceCaseKnown;
	}

	public void setContactWithSourceCaseKnown(YesNoUnknown contactWithSourceCaseKnown) {
		this.contactWithSourceCaseKnown = contactWithSourceCaseKnown;
	}

	public YesNoUnknown getHighTransmissionRiskArea() {
		return highTransmissionRiskArea;
	}

	public void setHighTransmissionRiskArea(YesNoUnknown highTransmissionRiskArea) {
		this.highTransmissionRiskArea = highTransmissionRiskArea;
	}

	public YesNoUnknown getLargeOutbreaksArea() {
		return largeOutbreaksArea;
	}

	public void setLargeOutbreaksArea(YesNoUnknown largeOutbreaksArea) {
		this.largeOutbreaksArea = largeOutbreaksArea;
	}

	public YesNoUnknown getAreaInfectedAnimals() {
		return areaInfectedAnimals;
	}

	public void setAreaInfectedAnimals(YesNoUnknown areaInfectedAnimals) {
		this.areaInfectedAnimals = areaInfectedAnimals;
	}

	public static EpiDataDto build() {

		EpiDataDto epiData = new EpiDataDto();
		epiData.setUuid(DataHelper.createUuid());
		return epiData;
	}

	public CaseImportedStatus getCaseImportedStatus() {
		return caseImportedStatus;
	}

	public void setCaseImportedStatus(CaseImportedStatus caseImportedStatus) {
		this.caseImportedStatus = caseImportedStatus;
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

	public boolean isClusterRelated() {
		return clusterRelated;
	}

	public void setClusterRelated(boolean clusterRelated) {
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

	public YesNoUnknown getImportedCase() {
		return importedCase;
	}

	public void setImportedCase(YesNoUnknown importedCase) {
		this.importedCase = importedCase;
	}

	public CountryReferenceDto getCountry() {
		return country;
	}

	public void setCountry(CountryReferenceDto country) {
		this.country = country;
	}

	public String getOtherDetails() {
		return otherDetails;
	}

	public void setOtherDetails(String otherDetails) {
		this.otherDetails = otherDetails;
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

	public String getPlaceOfInfection() {
		return placeOfInfection;
	}

	public void setPlaceOfInfection(String placeOfInfection) {
		this.placeOfInfection = placeOfInfection;
	}

	public String getResidenceAtOnset() {
		return residenceAtOnset;
	}

	public void setResidenceAtOnset(String residenceAtOnset) {
		this.residenceAtOnset = residenceAtOnset;
	}

	public CountryReferenceDto getResidenceAtOnsetCountry() {
		return residenceAtOnsetCountry;
	}

	public void setResidenceAtOnsetCountry(CountryReferenceDto residenceAtOnsetCountry) {
		this.residenceAtOnsetCountry = residenceAtOnsetCountry;
	}

	public String getPatientIllLocation() {
		return patientIllLocation;
	}

	public void setPatientIllLocation(String patientIllLocation) {
		this.patientIllLocation = patientIllLocation;
	}

	public TypeOfClinicalService getTypeOfClinicalService() {
		return typeOfClinicalService;
	}

	public void setTypeOfClinicalService(TypeOfClinicalService typeOfClinicalService) {
		this.typeOfClinicalService = typeOfClinicalService;
	}

	public ProbableRouteOfTransmission getProbableRouteOfTransmission() {
		return probableRouteOfTransmission;
	}

	public void setProbableRouteOfTransmission(ProbableRouteOfTransmission probableRouteOfTransmission) {
		this.probableRouteOfTransmission = probableRouteOfTransmission;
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

	public YesNoUnknownOther getSexWorker() {
		return sexWorker;
	}

	public void setSexWorker(YesNoUnknownOther sexWorker) {
		this.sexWorker = sexWorker;
	}

	public YesNoUnknownOther getContactWithSexWorker() {
		return contactWithSexWorker;
	}

	public void setContactWithSexWorker(YesNoUnknownOther contactWithSexWorker) {
		this.contactWithSexWorker = contactWithSexWorker;
	}

	public String getClusterIdentifier() {
		return clusterIdentifier;
	}

	public void setClusterIdentifier(String clusterIdentifier) {
		this.clusterIdentifier = clusterIdentifier;
	}

	private static void validateDateRange(Date from, Date to, String fromName, String toName) {
		if (from != null && to != null && from.after(to)) {
			throw new IllegalArgumentException(fromName + " must be before or equal to " + toName);
		}
	}

	@Override
	public EpiDataDto clone() throws CloneNotSupportedException {
		EpiDataDto clone = (EpiDataDto) super.clone();
		List<ActivityAsCaseDto> activityAsCaseDtos = new ArrayList<>();
		for (ActivityAsCaseDto activityAsCase : getActivitiesAsCase()) {
			activityAsCaseDtos.add(activityAsCase.clone());
		}
		clone.getActivitiesAsCase().clear();
		clone.getActivitiesAsCase().addAll(activityAsCaseDtos);

		List<ExposureDto> exposureDtos = new ArrayList<>();
		for (ExposureDto exposure : getExposures()) {
			exposureDtos.add(exposure.clone());
		}
		clone.getExposures().clear();
		clone.getExposures().addAll(exposureDtos);

		return clone;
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

	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
