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

package de.symeda.sormas.backend.disease;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;
import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_TEXT;

import java.util.List;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import org.hibernate.annotations.Type;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.audit.AuditIgnore;
import de.symeda.sormas.api.exposure.ExposureCategory;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.backend.common.AbstractDomainObject;
import de.symeda.sormas.backend.exposure.ExposureCategorySetConverter;

@Entity(name = DiseaseConfiguration.TABLE_NAME)
@AuditIgnore(retainWrites = true)
public class DiseaseConfiguration extends AbstractDomainObject {

	private static final long serialVersionUID = -7653585175036656526L;

	public static final String TABLE_NAME = "diseaseconfiguration";

	public static final String DISEASE = "disease";
	public static final String ACTIVE = "active";
	public static final String PRIMARY_DISEASE = "primaryDisease";
	public static final String CASE_SURVEILLANCE_ENABLED = "caseSurveillanceEnabled";
	public static final String AGGREGATE_REPORTING_ENABLED = "aggregateReportingEnabled";
	public static final String FOLLOW_UP_ENABLED = "followUpEnabled";
	public static final String FOLLOW_UP_DURATION = "followUpDuration";
	public static final String CASE_FOLLOW_UP_DURATION = "caseFollowUpDuration";
	public static final String EVENT_PARTICIPANT_FOLLOW_UP_DURATION = "eventParticipantFollowUpDuration";
	public static final String EXTENDED_CLASSIFICATION = "extendedClassification";
	public static final String EXTENDED_CLASSIFICATION_MULTI = "extendedClassificationMulti";
	public static final String AUTOMATIC_SAMPLE_ASSIGNMENT_THRESHOLD = "automaticSampleAssignmentThreshold";
	public static final String EPIPULSE_SUBJECT_CODE = "epipulseSubjectCode";
	public static final String EPIPULSE_DATASOURCE = "epipulseDatasource";
	public static final String VACCINATION_PROTECTION_START_OFFSET_DAYS = "vaccinationProtectionStartOffsetDays";
	public static final String VACCINATION_PROTECTION_REQUIRED_DOSES = "vaccinationProtectionRequiredDoses";
	public static final String VACCINATION_PROTECTION_DURATION_DAYS = "vaccinationProtectionDurationDays";
	public static final String VACCINATION_PROTECTION_LIFELONG = "vaccinationProtectionLifelong";
	public static final String RECOVERY_PROTECTION_START_OFFSET_DAYS = "recoveryProtectionStartOffsetDays";
	public static final String RECOVERY_PROTECTION_DURATION_DAYS = "recoveryProtectionDurationDays";
	public static final String RECOVERY_PROTECTION_LIFELONG = "recoveryProtectionLifelong";

	private Disease disease;
	private String epipulseSubjectCode;
	private String epipulseDatasource;
	private Boolean active;
	private Boolean primaryDisease;
	private Boolean caseSurveillanceEnabled;
	private Boolean aggregateReportingEnabled;
	private Boolean followUpEnabled;
	private Integer followUpDuration;
	private Integer caseFollowUpDuration;
	private Boolean incubationPeriodEnabled;
	private Integer eventParticipantFollowUpDuration;
	private Integer maxIncubationPeriod;
	private Integer minIncubationPeriod;
	private String caseDefinitionText;
	private Boolean isContagious;
	private Integer minContagiousPeriod;
	private Integer maxContagiousPeriod;
	private Integer vaccinationProtectionStartOffsetDays;
	private Integer vaccinationProtectionRequiredDoses;
	private Integer vaccinationProtectionDurationDays;
	private Boolean vaccinationProtectionLifelong;
	private Integer recoveryProtectionStartOffsetDays;
	private Integer recoveryProtectionDurationDays;
	private Boolean recoveryProtectionLifelong;
	private Boolean extendedClassification;
	private Boolean extendedClassificationMulti;
	private List<String> ageGroups;

	private Integer automaticSampleAssignmentThreshold;

	private Set<ExposureCategory> exposureCategories;
	private Set<ExternalMessageType> allowedForAutomaticProcessing;

	private Set<Integer> usualRangeExcludedYears;

	public static DiseaseConfiguration build(Disease disease) {
		DiseaseConfiguration configuration = new DiseaseConfiguration();
		configuration.setDisease(disease);
		return configuration;
	}

	@Enumerated(EnumType.STRING)
	@Column(unique = true)
	public Disease getDisease() {
		return disease;
	}

	public void setDisease(Disease disease) {
		this.disease = disease;
	}

	/**
	 * EpiPulse subject code of the disease (column {@code epipulsesubjectcode}), entered by an admin in the disease
	 * configuration, e.g. {@code "MEAS"} for measles. {@code null} when no code has been entered; the EpiPulse export of the
	 * disease then fails.
	 */
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getEpipulseSubjectCode() {
		return epipulseSubjectCode;
	}

	public void setEpipulseSubjectCode(String epipulseSubjectCode) {
		this.epipulseSubjectCode = epipulseSubjectCode;
	}

	/**
	 * EpiPulse data source of the disease's exports, e.g. {@code "LU-TUBE-REG"} for a tuberculosis register.
	 * {@code null} when not entered; the export then uses the system configuration value {@code EPIPULSE_DATASOURCE}, e.g.
	 * {@code "LU-SYSTEM1"}, entered by an admin. When both are empty, the export of the disease fails.
	 */
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getEpipulseDatasource() {
		return epipulseDatasource;
	}

	public void setEpipulseDatasource(String epipulseDatasource) {
		this.epipulseDatasource = epipulseDatasource;
	}

	@Column
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Column
	public Boolean getPrimaryDisease() {
		return primaryDisease;
	}

	public void setPrimaryDisease(Boolean primaryDisease) {
		this.primaryDisease = primaryDisease;
	}

	@Column
	public Boolean getCaseSurveillanceEnabled() {
		return caseSurveillanceEnabled;
	}

	public void setCaseSurveillanceEnabled(Boolean caseBased) {
		this.caseSurveillanceEnabled = caseBased;
	}

	@Column
	public Boolean getAggregateReportingEnabled() {
		return aggregateReportingEnabled;
	}

	public void setAggregateReportingEnabled(Boolean aggregateReportingEnabled) {
		this.aggregateReportingEnabled = aggregateReportingEnabled;
	}

	@Column
	public Boolean getFollowUpEnabled() {
		return followUpEnabled;
	}

	public void setFollowUpEnabled(Boolean followUpEnabled) {
		this.followUpEnabled = followUpEnabled;
	}

	@Column
	public Integer getFollowUpDuration() {
		return followUpDuration;
	}

	public void setFollowUpDuration(Integer followUpDuration) {
		this.followUpDuration = followUpDuration;
	}

	@Column
	public Integer getCaseFollowUpDuration() {
		return caseFollowUpDuration;
	}

	public void setCaseFollowUpDuration(Integer caseFollowUpDuration) {
		this.caseFollowUpDuration = caseFollowUpDuration;
	}

	@Column
	public Integer getEventParticipantFollowUpDuration() {
		return eventParticipantFollowUpDuration;
	}

	public void setEventParticipantFollowUpDuration(Integer eventParticipantFollowUpDuration) {
		this.eventParticipantFollowUpDuration = eventParticipantFollowUpDuration;
	}

	@Column
	public Boolean getIncubationPeriodEnabled() {
		return incubationPeriodEnabled;
	}

	public void setIncubationPeriodEnabled(Boolean incubationPeriodEnabled) {
		this.incubationPeriodEnabled = incubationPeriodEnabled;
	}

	@Column
	public Integer getMaxIncubationPeriod() {
		return maxIncubationPeriod;
	}

	public void setMaxIncubationPeriod(Integer maxIncubationPeriod) {
		this.maxIncubationPeriod = maxIncubationPeriod;
	}

	@Column
	public Integer getMinIncubationPeriod() {
		return minIncubationPeriod;
	}

	public void setMinIncubationPeriod(Integer minIncubationPeriod) {
		this.minIncubationPeriod = minIncubationPeriod;
	}

	@Column(length = CHARACTER_LIMIT_TEXT)
	public String getCaseDefinitionText() {
		return caseDefinitionText;
	}

	public void setCaseDefinitionText(String caseDefinitionText) {
		this.caseDefinitionText = caseDefinitionText;
	}

	@Column
	public Boolean getIsContagious() {
		return isContagious;
	}

	public void setIsContagious(Boolean isContagious) {
		this.isContagious = isContagious;
	}

	@Column
	public Integer getMinContagiousPeriod() {
		return minContagiousPeriod;
	}

	public void setMinContagiousPeriod(Integer minContagiousPeriod) {
		this.minContagiousPeriod = minContagiousPeriod;
	}

	@Column
	public Integer getMaxContagiousPeriod() {
		return maxContagiousPeriod;
	}

	public void setMaxContagiousPeriod(Integer maxContagiousPeriod) {
		this.maxContagiousPeriod = maxContagiousPeriod;
	}

	@Column
	public Integer getVaccinationProtectionStartOffsetDays() {
		return vaccinationProtectionStartOffsetDays;
	}

	public void setVaccinationProtectionStartOffsetDays(Integer vaccinationProtectionStartOffsetDays) {
		this.vaccinationProtectionStartOffsetDays = vaccinationProtectionStartOffsetDays;
	}

	@Column
	public Integer getVaccinationProtectionRequiredDoses() {
		return vaccinationProtectionRequiredDoses;
	}

	public void setVaccinationProtectionRequiredDoses(Integer vaccinationProtectionRequiredDoses) {
		this.vaccinationProtectionRequiredDoses = vaccinationProtectionRequiredDoses;
	}

	@Column
	public Integer getVaccinationProtectionDurationDays() {
		return vaccinationProtectionDurationDays;
	}

	public void setVaccinationProtectionDurationDays(Integer vaccinationProtectionDurationDays) {
		this.vaccinationProtectionDurationDays = vaccinationProtectionDurationDays;
	}

	@Column
	public Boolean getVaccinationProtectionLifelong() {
		return vaccinationProtectionLifelong;
	}

	public void setVaccinationProtectionLifelong(Boolean vaccinationProtectionLifelong) {
		this.vaccinationProtectionLifelong = vaccinationProtectionLifelong;
	}

	@Column
	public Integer getRecoveryProtectionStartOffsetDays() {
		return recoveryProtectionStartOffsetDays;
	}

	public void setRecoveryProtectionStartOffsetDays(Integer recoveryProtectionStartOffsetDays) {
		this.recoveryProtectionStartOffsetDays = recoveryProtectionStartOffsetDays;
	}

	@Column
	public Integer getRecoveryProtectionDurationDays() {
		return recoveryProtectionDurationDays;
	}

	public void setRecoveryProtectionDurationDays(Integer recoveryProtectionDurationDays) {
		this.recoveryProtectionDurationDays = recoveryProtectionDurationDays;
	}

	@Column
	public Boolean getRecoveryProtectionLifelong() {
		return recoveryProtectionLifelong;
	}

	public void setRecoveryProtectionLifelong(Boolean recoveryProtectionLifelong) {
		this.recoveryProtectionLifelong = recoveryProtectionLifelong;
	}

	@Column
	public Boolean getExtendedClassification() {
		return extendedClassification;
	}

	public void setExtendedClassification(Boolean extendedClassification) {
		this.extendedClassification = extendedClassification;
	}

	@Column
	public Boolean getExtendedClassificationMulti() {
		return extendedClassificationMulti;
	}

	public void setExtendedClassificationMulti(Boolean extendedClassificationMulti) {
		this.extendedClassificationMulti = extendedClassificationMulti;
	}

	@Column(length = CHARACTER_LIMIT_TEXT)
	@Convert(converter = AgeGroupsConverter.class)
	public List<String> getAgeGroups() {
		return ageGroups;
	}

	public void setAgeGroups(List<String> ageGroups) {
		this.ageGroups = ageGroups;
	}

	@Column
	public Integer getAutomaticSampleAssignmentThreshold() {
		return automaticSampleAssignmentThreshold;
	}

	public void setAutomaticSampleAssignmentThreshold(Integer automaticSampleAssignmentThreshold) {
		this.automaticSampleAssignmentThreshold = automaticSampleAssignmentThreshold;
	}

	@Type(type = "json")
	@Column(columnDefinition = "json")
	public Set<ExternalMessageType> getAllowedForAutomaticProcessing() {
		return allowedForAutomaticProcessing;
	}

	public void setAllowedForAutomaticProcessing(Set<ExternalMessageType> allowedForAutomaticProcessing) {
		this.allowedForAutomaticProcessing = allowedForAutomaticProcessing;
	}

	@Column
	@Convert(converter = ExposureCategorySetConverter.class)
	public Set<ExposureCategory> getExposureCategories() {
		return exposureCategories;
	}

	public void setExposureCategories(Set<ExposureCategory> exposureCategories) {
		this.exposureCategories = exposureCategories;
	}

	/**
	 * Epidemic years left out of the case usual range on the Climate dashboard.
	 */
	@Column(length = CHARACTER_LIMIT_TEXT)
	@Convert(converter = YearSetConverter.class)
	public Set<Integer> getUsualRangeExcludedYears() {
		return usualRangeExcludedYears;
	}

	public void setUsualRangeExcludedYears(Set<Integer> usualRangeExcludedYears) {
		this.usualRangeExcludedYears = usualRangeExcludedYears;
	}
}
