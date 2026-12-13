/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

package de.symeda.sormas.app.backend.epidata;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.epidata.CaseImportedStatus;
import de.symeda.sormas.api.epidata.ClusterType;
import de.symeda.sormas.api.epidata.ProbableRouteOfTransmission;
import de.symeda.sormas.api.epidata.TypeOfClinicalService;
import de.symeda.sormas.api.exposure.InfectionSource;
import de.symeda.sormas.api.exposure.ModeOfTransmission;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.YesNoUnknownOther;
import de.symeda.sormas.app.backend.activityascase.ActivityAsCase;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;
import de.symeda.sormas.app.backend.exposure.Exposure;
import de.symeda.sormas.app.backend.region.Country;

@Entity(name = EpiData.TABLE_NAME)
@DatabaseTable(tableName = EpiData.TABLE_NAME)
@EmbeddedAdo
public class EpiData extends PseudonymizableAdo {

	private static final long serialVersionUID = -8294812479501735785L;

	public static final String TABLE_NAME = "epidata";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";
	public static final String I18N_PREFIX = "EpiData";

	@Enumerated(EnumType.STRING)
	private YesNoUnknown exposureDetailsKnown;

	@DatabaseField(columnName = "additionalFields")
	private String additionalFieldsJson;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown activityAsCaseDetailsKnown;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown contactWithSourceCaseKnown;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown highTransmissionRiskArea;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown largeOutbreaksArea;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown areaInfectedAnimals;

	private List<Exposure> exposures = new ArrayList<>();

	private List<ActivityAsCase> activitiesAsCase = new ArrayList<>();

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

	public List<Exposure> getExposures() {
		return exposures;
	}

	public void setExposures(List<Exposure> exposures) {
		this.exposures = exposures;
	}

	public List<ActivityAsCase> getActivitiesAsCase() {
		return activitiesAsCase;
	}

	public void setActivitiesAsCase(List<ActivityAsCase> activitiesAsCase) {
		this.activitiesAsCase = activitiesAsCase;
	}

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown airportWorker;

	public YesNoUnknown getAirportWorker() {
		return airportWorker;
	}

	public void setAirportWorker(YesNoUnknown airportWorker) {
		this.airportWorker = airportWorker;
	}

	@Enumerated(EnumType.STRING)
	private CaseImportedStatus caseImportedStatus;

	public CaseImportedStatus getCaseImportedStatus() {
		return caseImportedStatus;
	}

	public void setCaseImportedStatus(CaseImportedStatus caseImportedStatus) {
		this.caseImportedStatus = caseImportedStatus;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String clusterIdentifier;

	public String getClusterIdentifier() {
		return clusterIdentifier;
	}

	public void setClusterIdentifier(String clusterIdentifier) {
		this.clusterIdentifier = clusterIdentifier;
	}

	@DatabaseField
	private boolean clusterRelated;

	public boolean isClusterRelated() {
		return clusterRelated;
	}

	public void setClusterRelated(boolean clusterRelated) {
		this.clusterRelated = clusterRelated;
	}

	@Enumerated(EnumType.STRING)
	private ClusterType clusterType;

	public ClusterType getClusterType() {
		return clusterType;
	}

	public void setClusterType(ClusterType clusterType) {
		this.clusterType = clusterType;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String clusterTypeText;

	public String getClusterTypeText() {
		return clusterTypeText;
	}

	public void setClusterTypeText(String clusterTypeText) {
		this.clusterTypeText = clusterTypeText;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknownOther contactWithSexWorker;

	public YesNoUnknownOther getContactWithSexWorker() {
		return contactWithSexWorker;
	}

	public void setContactWithSexWorker(YesNoUnknownOther contactWithSexWorker) {
		this.contactWithSexWorker = contactWithSexWorker;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String contactWithSexWorkerOther;

	public String getContactWithSexWorkerOther() {
		return contactWithSexWorkerOther;
	}

	public void setContactWithSexWorkerOther(String contactWithSexWorkerOther) {
		this.contactWithSexWorkerOther = contactWithSexWorkerOther;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Country country;

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown healthcareProfessional;

	public YesNoUnknown getHealthcareProfessional() {
		return healthcareProfessional;
	}

	public void setHealthcareProfessional(YesNoUnknown healthcareProfessional) {
		this.healthcareProfessional = healthcareProfessional;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown importedCase;

	public YesNoUnknown getImportedCase() {
		return importedCase;
	}

	public void setImportedCase(YesNoUnknown importedCase) {
		this.importedCase = importedCase;
	}

	@Column(columnDefinition = "text")
	private String infectionSourceJson;
	@Transient
	private Set<InfectionSource> infectionSource;

	public String getInfectionSourceJson() {
		return infectionSourceJson;
	}

	public void setInfectionSourceJson(String infectionSourceJson) {
		this.infectionSourceJson = infectionSourceJson;
		this.infectionSource = null;
	}

	@Transient // Needed for merge logic
	public Set<InfectionSource> getInfectionSource() {
		if (infectionSource == null && infectionSourceJson != null) {
			Type type = new TypeToken<Set<InfectionSource>>() {
			}.getType();
			infectionSource = new Gson().fromJson(infectionSourceJson, type);
		}
		return infectionSource == null ? null : Collections.unmodifiableSet(infectionSource);
	}

	public void setInfectionSource(Set<InfectionSource> infectionSource) {
		if (infectionSource == null) {
			this.infectionSource = null;
			this.infectionSourceJson = null;
		} else {
			this.infectionSource = new HashSet<>(infectionSource);
			this.infectionSourceJson = new Gson().toJson(infectionSource.stream().map(InfectionSource::name).sorted().collect(Collectors.toList()));
		}
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String infectionSourceText;

	public String getInfectionSourceText() {
		return infectionSourceText;
	}

	public void setInfectionSourceText(String infectionSourceText) {
		this.infectionSourceText = infectionSourceText;
	}

	@Enumerated(EnumType.STRING)
	private ModeOfTransmission modeOfTransmission;

	public ModeOfTransmission getModeOfTransmission() {
		return modeOfTransmission;
	}

	public void setModeOfTransmission(ModeOfTransmission modeOfTransmission) {
		this.modeOfTransmission = modeOfTransmission;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String modeOfTransmissionType;

	public String getModeOfTransmissionType() {
		return modeOfTransmissionType;
	}

	public void setModeOfTransmissionType(String modeOfTransmissionType) {
		this.modeOfTransmissionType = modeOfTransmissionType;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Country motherCitizenship;

	public Country getMotherCitizenship() {
		return motherCitizenship;
	}

	public void setMotherCitizenship(Country motherCitizenship) {
		this.motherCitizenship = motherCitizenship;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Country motherCountryOfBirth;

	public Country getMotherCountryOfBirth() {
		return motherCountryOfBirth;
	}

	public void setMotherCountryOfBirth(Country motherCountryOfBirth) {
		this.motherCountryOfBirth = motherCountryOfBirth;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherDetails;

	public String getOtherDetails() {
		return otherDetails;
	}

	public void setOtherDetails(String otherDetails) {
		this.otherDetails = otherDetails;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String patientIllLocation;

	public String getPatientIllLocation() {
		return patientIllLocation;
	}

	public void setPatientIllLocation(String patientIllLocation) {
		this.patientIllLocation = patientIllLocation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String placeOfInfection;

	public String getPlaceOfInfection() {
		return placeOfInfection;
	}

	public void setPlaceOfInfection(String placeOfInfection) {
		this.placeOfInfection = placeOfInfection;
	}

	@Enumerated(EnumType.STRING)
	private ProbableRouteOfTransmission probableRouteOfTransmission;

	public ProbableRouteOfTransmission getProbableRouteOfTransmission() {
		return probableRouteOfTransmission;
	}

	public void setProbableRouteOfTransmission(ProbableRouteOfTransmission probableRouteOfTransmission) {
		this.probableRouteOfTransmission = probableRouteOfTransmission;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String probableRouteOfTransmissionOther;

	public String getProbableRouteOfTransmissionOther() {
		return probableRouteOfTransmissionOther;
	}

	public void setProbableRouteOfTransmissionOther(String probableRouteOfTransmissionOther) {
		this.probableRouteOfTransmissionOther = probableRouteOfTransmissionOther;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String residenceAtOnset;

	public String getResidenceAtOnset() {
		return residenceAtOnset;
	}

	public void setResidenceAtOnset(String residenceAtOnset) {
		this.residenceAtOnset = residenceAtOnset;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Country residenceAtOnsetCountry;

	public Country getResidenceAtOnsetCountry() {
		return residenceAtOnsetCountry;
	}

	public void setResidenceAtOnsetCountry(Country residenceAtOnsetCountry) {
		this.residenceAtOnsetCountry = residenceAtOnsetCountry;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknownOther sexWorker;

	public YesNoUnknownOther getSexWorker() {
		return sexWorker;
	}

	public void setSexWorker(YesNoUnknownOther sexWorker) {
		this.sexWorker = sexWorker;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String sexWorkerOther;

	public String getSexWorkerOther() {
		return sexWorkerOther;
	}

	public void setSexWorkerOther(String sexWorkerOther) {
		this.sexWorkerOther = sexWorkerOther;
	}

	@Enumerated(EnumType.STRING)
	private TypeOfClinicalService typeOfClinicalService;

	public TypeOfClinicalService getTypeOfClinicalService() {
		return typeOfClinicalService;
	}

	public void setTypeOfClinicalService(TypeOfClinicalService typeOfClinicalService) {
		this.typeOfClinicalService = typeOfClinicalService;
	}

	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
