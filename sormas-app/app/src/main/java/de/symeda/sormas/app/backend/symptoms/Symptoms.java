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

package de.symeda.sormas.app.backend.symptoms;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.symptoms.ClinicalManifestation;
import de.symeda.sormas.api.symptoms.ClinicalPresentationStatus;
import de.symeda.sormas.api.symptoms.CongenitalHeartDiseaseType;
import de.symeda.sormas.api.symptoms.DiagnosisType;
import de.symeda.sormas.api.symptoms.InfectionSite;
import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.api.symptoms.TemperatureSource;
import de.symeda.sormas.api.symptoms.syphilis.SyphilisInfectionSite;
import de.symeda.sormas.api.symptoms.syphilis.SyphilisInfectiousness;
import de.symeda.sormas.api.symptoms.syphilis.SyphilisStage;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;

@Entity(name = Symptoms.TABLE_NAME)
@DatabaseTable(tableName = Symptoms.TABLE_NAME)
@EmbeddedAdo
public class Symptoms extends PseudonymizableAdo {

	private static final long serialVersionUID = 392886645668778670L;

	public static final String TABLE_NAME = "symptoms";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";
	public static final String I18N_PREFIX = "Symptoms";

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date onsetDate;

	@DatabaseField(columnName = "additionalFields")
	private String additionalFieldsJson;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String onsetSymptom;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String symptomsComments;
	@DatabaseField
	private Boolean symptomatic;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String patientIllLocation;

	@Deprecated
	@DatabaseField(columnName = "illLocation_id")
	private Long illLocationId;
	@Deprecated
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date illLocationFrom;
	@Deprecated
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date illLocationTo;

	@Column(columnDefinition = "float8")
	private Float temperature;
	@Enumerated(EnumType.STRING)
	private TemperatureSource temperatureSource;
	@Column
	private Integer bloodPressureSystolic;
	@Column
	private Integer bloodPressureDiastolic;
	@Column
	private Integer heartRate;
	@Column
	private Integer respiratoryRate;
	@Column
	private Integer weight;
	@Column
	private Integer height;
	@Column
	private Integer midUpperArmCircumference;
	@Column
	private Integer glasgowComaScale;

	@Enumerated(EnumType.STRING)
	private SymptomState apnoea;
	@Enumerated(EnumType.STRING)
	private SymptomState arthritis;
	@Enumerated(EnumType.STRING)
	private SymptomState asymptomatic;

	@Enumerated(EnumType.STRING)
	private SymptomState coughingBouts;
	@Enumerated(EnumType.STRING)
	private SymptomState coughsProvokeVomiting;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown dateOfOnsetKnown;
	@Enumerated(EnumType.STRING)
	private DiagnosisType diagnosis;
	@Enumerated(EnumType.STRING)
	private SymptomState hemorrhagicRash;
	@Enumerated(EnumType.STRING)
	private InfectionSite majorSite;
	@Enumerated(EnumType.STRING)
	private SymptomState meningitis;
	@Enumerated(EnumType.STRING)
	private InfectionSite minorSite;
	@Enumerated(EnumType.STRING)
	private SymptomState nocturnalCough;
	@Enumerated(EnumType.STRING)
	private SymptomState otherClinicalPresentation;
	@Enumerated(EnumType.STRING)
	private SymptomState septicaemia;
	@Enumerated(EnumType.STRING)
	private SymptomState whoopSound;

	@Column
	private String otherClinicalPresentationText;

	@Column
	private String otherMajorSiteDetails;

	@Column
	private String otherMinorSiteDetails;



	@Enumerated(EnumType.STRING)
	private SymptomState fever;
	@Enumerated(EnumType.STRING)
	private SymptomState vomiting;
	@Enumerated(EnumType.STRING)
	private SymptomState diarrhea;
	@Enumerated(EnumType.STRING)
	private SymptomState bloodInStool;
	@Enumerated(EnumType.STRING)
	private SymptomState nausea;
	@Enumerated(EnumType.STRING)
	private SymptomState abdominalPain;
	@Enumerated(EnumType.STRING)
	private SymptomState headache;
	@Enumerated(EnumType.STRING)
	private SymptomState musclePain;
	@Enumerated(EnumType.STRING)
	private SymptomState fatigueWeakness;
	@Enumerated(EnumType.STRING)
	private SymptomState unexplainedBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState gumsBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState injectionSiteBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState noseBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState bloodyBlackStool;
	@Enumerated(EnumType.STRING)
	private SymptomState redBloodVomit;
	@Enumerated(EnumType.STRING)
	private SymptomState digestedBloodVomit;
	@Enumerated(EnumType.STRING)
	private SymptomState coughingBlood;
	@Enumerated(EnumType.STRING)
	private SymptomState bleedingVagina;
	@Enumerated(EnumType.STRING)
	private SymptomState skinBruising;
	@Enumerated(EnumType.STRING)
	private SymptomState bloodUrine;
	@Enumerated(EnumType.STRING)
	private SymptomState skinRash;
	@Enumerated(EnumType.STRING)
	private SymptomState neckStiffness;
	@Enumerated(EnumType.STRING)
	private SymptomState soreThroat;
	@Enumerated(EnumType.STRING)
	private SymptomState cough;
	@Enumerated(EnumType.STRING)
	private SymptomState coughWithSputum;
	// #13399 - deprecated, replaced by coughingBlood
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState coughWithHeamoptysis;
	@Enumerated(EnumType.STRING)
	private SymptomState runnyNose;
	@Enumerated(EnumType.STRING)
	private SymptomState difficultyBreathing;
	@Enumerated(EnumType.STRING)
	private SymptomState chestPain;
	@Enumerated(EnumType.STRING)
	private SymptomState conjunctivitis;
	@Enumerated(EnumType.STRING)
	private SymptomState eyePainLightSensitive;
	@Enumerated(EnumType.STRING)
	private SymptomState kopliksSpots;
	@Enumerated(EnumType.STRING)
	private SymptomState throbocytopenia;
	@Enumerated(EnumType.STRING)
	private SymptomState otitisMedia;
	@Enumerated(EnumType.STRING)
	private SymptomState hearingloss;
	@Enumerated(EnumType.STRING)
	private SymptomState dehydration;
	@Enumerated(EnumType.STRING)
	private SymptomState anorexiaAppetiteLoss;
	@Enumerated(EnumType.STRING)
	private SymptomState refusalFeedorDrink;
	// #13399 - deprecated, replaced by arthralgia
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState jointPain;
	// #13399 - replaces jointPain
	@Enumerated(EnumType.STRING)
	private SymptomState arthralgia;
	@Enumerated(EnumType.STRING)
	private SymptomState hiccups;
	@Enumerated(EnumType.STRING)
	private SymptomState backache;
	@Enumerated(EnumType.STRING)
	private SymptomState eyesBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState jaundice;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown jaundiceWithin24HoursOfBirth;
	@Enumerated(EnumType.STRING)
	private SymptomState darkUrine;
	@Enumerated(EnumType.STRING)
	private SymptomState stomachBleeding;
	@Enumerated(EnumType.STRING)
	private SymptomState rapidBreathing;
	@Enumerated(EnumType.STRING)
	private SymptomState swollenGlands;
	@Column
	@Deprecated
	private SymptomState cutaneousEruption;
	@Enumerated(EnumType.STRING)
	private SymptomState lesions;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsThatItch;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsSameState;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsSameSize;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsDeepProfound;
	@DatabaseField
	private Boolean lesionsFace;
	@DatabaseField
	private Boolean lesionsLegs;
	@DatabaseField
	private Boolean lesionsSolesFeet;
	@DatabaseField
	private Boolean lesionsPalmsHands;
	@DatabaseField
	private Boolean lesionsThorax;
	@DatabaseField
	private Boolean lesionsArms;
	@DatabaseField
	private Boolean lesionsGenitals;
	@DatabaseField
	private Boolean lesionsAllOverBody;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsResembleImg1;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsResembleImg2;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsResembleImg3;
	@Enumerated(EnumType.STRING)
	private SymptomState lesionsResembleImg4;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date lesionsOnsetDate;
	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathy;
	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathyInguinal;
	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathyAxillary;
	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathyCervical;
	@Enumerated(EnumType.STRING)
	private SymptomState chillsSweats;
	@Enumerated(EnumType.STRING)
	private SymptomState bedridden;
	@Enumerated(EnumType.STRING)
	private SymptomState oralUlcers;
	@Enumerated(EnumType.STRING)
	private SymptomState painfulLymphadenitis;
	@Enumerated(EnumType.STRING)
	private SymptomState buboesGroinArmpitNeck;
	@Enumerated(EnumType.STRING)
	private SymptomState blackeningDeathOfTissue;
	@Enumerated(EnumType.STRING)
	private SymptomState bulgingFontanelle;
	@Enumerated(EnumType.STRING)
	private SymptomState pharyngealErythema;
	@Enumerated(EnumType.STRING)
	private SymptomState pharyngealExudate;
	@Enumerated(EnumType.STRING)
	private SymptomState oedemaFaceNeck;
	@Enumerated(EnumType.STRING)
	private SymptomState oedemaLowerExtremity;
	@Enumerated(EnumType.STRING)
	private SymptomState lossSkinTurgor;
	// #13399 - deprecated, replaced by hepatomegaly
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState palpableLiver;
	// #13399 - replaces palpableLiver
	@Enumerated(EnumType.STRING)
	private SymptomState hepatomegaly;
	// #13399 - deprecated, replaced by splenomegaly
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState palpableSpleen;
	@Enumerated(EnumType.STRING)
	private SymptomState malaise;
	@Enumerated(EnumType.STRING)
	private SymptomState sunkenEyesFontanelle;
	@Enumerated(EnumType.STRING)
	private SymptomState sidePain;
	@Enumerated(EnumType.STRING)
	private SymptomState fluidInLungCavity;
	@Enumerated(EnumType.STRING)
	private SymptomState tremor;

	@Enumerated(EnumType.STRING)
	private SymptomState hydrophobia;
	@Enumerated(EnumType.STRING)
	private SymptomState opisthotonus;
	@Enumerated(EnumType.STRING)
	private SymptomState anxietyStates;
	@Enumerated(EnumType.STRING)
	private SymptomState delirium;
	@Enumerated(EnumType.STRING)
	private SymptomState uproariousness;
	@Enumerated(EnumType.STRING)
	private SymptomState paresthesiaAroundWound;
	@Enumerated(EnumType.STRING)
	private SymptomState excessSalivation;
	@Enumerated(EnumType.STRING)
	private SymptomState insomnia;
	@Enumerated(EnumType.STRING)
	private SymptomState paralysis;
	@Enumerated(EnumType.STRING)
	private SymptomState excitation;
	@Enumerated(EnumType.STRING)
	private SymptomState dysphagia;
	@Enumerated(EnumType.STRING)
	private SymptomState aerophobia;
	@Enumerated(EnumType.STRING)
	private SymptomState hyperactivity;
	@Enumerated(EnumType.STRING)
	private SymptomState paresis;
	@Enumerated(EnumType.STRING)
	private SymptomState agitation;
	@Enumerated(EnumType.STRING)
	private SymptomState ascendingFlaccidParalysis;
	@Enumerated(EnumType.STRING)
	private SymptomState erraticBehaviour;
	@Enumerated(EnumType.STRING)
	private SymptomState coma;
	@Enumerated(EnumType.STRING)
	private SymptomState respiratoryDiseaseVentilation;
	@DatabaseField(dataType = DataType.ENUM_STRING, columnName = "generalSignsOfDisease")
	// #13399 - deprecated, replaced by malaise
	@Deprecated
	private SymptomState feelingIll;
	@Enumerated(EnumType.STRING)
	private SymptomState fastHeartRate;
	@Enumerated(EnumType.STRING)
	private SymptomState oxygenSaturationLower94;

	// #13399 - deprecated, replaced by seizures
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState convulsion;
	@Enumerated(EnumType.STRING)
	private SymptomState otherHemorrhagicSymptoms;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherHemorrhagicSymptomsText;
	@Enumerated(EnumType.STRING)
	private SymptomState otherNonHemorrhagicSymptoms;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherNonHemorrhagicSymptomsText;

	// complications
	@Enumerated(EnumType.STRING)
	private SymptomState alteredConsciousness;
	@Enumerated(EnumType.STRING)
	private SymptomState confusedDisoriented;
	@Enumerated(EnumType.STRING)
	private SymptomState hemorrhagicSyndrome;
	@Enumerated(EnumType.STRING)
	private SymptomState hyperglycemia;
	@Enumerated(EnumType.STRING)
	private SymptomState hypoglycemia;
	@Enumerated(EnumType.STRING)
	private SymptomState meningealSigns;
	@Enumerated(EnumType.STRING)
	private SymptomState seizures;
	@Enumerated(EnumType.STRING)
	private SymptomState sepsis;
	@Enumerated(EnumType.STRING)
	private SymptomState shock;
	@Enumerated(EnumType.STRING)
	private SymptomState bilateralCataracts;
	@Enumerated(EnumType.STRING)
	private SymptomState unilateralCataracts;
	@Enumerated(EnumType.STRING)
	private SymptomState congenitalGlaucoma;
	@Enumerated(EnumType.STRING)
	private SymptomState pigmentaryRetinopathy;
	@Enumerated(EnumType.STRING)
	private SymptomState purpuricRash;
	@Enumerated(EnumType.STRING)
	private SymptomState microcephaly;
	@Enumerated(EnumType.STRING)
	private SymptomState developmentalDelay;
	@Enumerated(EnumType.STRING)
	private SymptomState splenomegaly;
	@Enumerated(EnumType.STRING)
	private SymptomState meningoencephalitis;
	@Enumerated(EnumType.STRING)
	private SymptomState radiolucentBoneDisease;
	@Enumerated(EnumType.STRING)
	private SymptomState congenitalHeartDisease;
	@Enumerated(EnumType.STRING)
	private CongenitalHeartDiseaseType congenitalHeartDiseaseType;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String congenitalHeartDiseaseDetails;
	@Enumerated(EnumType.STRING)
	private SymptomState fluidInLungCavityAuscultation;
	@Enumerated(EnumType.STRING)
	private SymptomState fluidInLungCavityXray;
	@Enumerated(EnumType.STRING)
	private SymptomState abnormalLungXrayFindings;
	// #13399 - deprecated, replaced by conjunctivitis
	@Deprecated
	@Enumerated(EnumType.STRING)
	private SymptomState conjunctivalInjection;
	@Enumerated(EnumType.STRING)
	private SymptomState acuteRespiratoryDistressSyndrome;
	@Enumerated(EnumType.STRING)
	private SymptomState pneumoniaClinicalOrRadiologic;
	@Enumerated(EnumType.STRING)
	private SymptomState lossOfTaste;
	@Enumerated(EnumType.STRING)
	private SymptomState lossOfSmell;
	@Enumerated(EnumType.STRING)
	private SymptomState wheezing;
	@Enumerated(EnumType.STRING)
	private SymptomState skinUlcers;
	@Enumerated(EnumType.STRING)
	private SymptomState inabilityToWalk;
	@Enumerated(EnumType.STRING)
	private SymptomState inDrawingOfChestWall;
	@Enumerated(EnumType.STRING)
	private SymptomState otherComplications;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherComplicationsText;

	@Enumerated(EnumType.STRING)
	private SymptomState feverishFeeling;
	@Enumerated(EnumType.STRING)
	private SymptomState weakness;
	@Enumerated(EnumType.STRING)
	private SymptomState fatigue;
	@Enumerated(EnumType.STRING)
	private SymptomState coughWithoutSputum;
	@Enumerated(EnumType.STRING)
	private SymptomState breathlessness;
	@Enumerated(EnumType.STRING)
	private SymptomState chestPressure;
	@Enumerated(EnumType.STRING)
	private SymptomState blueLips;
	@Enumerated(EnumType.STRING)
	private SymptomState bloodCirculationProblems;
	@Enumerated(EnumType.STRING)
	private SymptomState palpitations;
	@Enumerated(EnumType.STRING)
	private SymptomState dizzinessStandingUp;
	@Enumerated(EnumType.STRING)
	private SymptomState highOrLowBloodPressure;
	@Enumerated(EnumType.STRING)
	private SymptomState urinaryRetention;
	@Enumerated(EnumType.STRING)
	private SymptomState shivering;
	@Enumerated(EnumType.STRING)
	private ClinicalPresentationStatus clinicalPresentationStatus;
    // #13399 - deprecated, replaced by encephalitis
    @Deprecated
    @Enumerated(EnumType.STRING)
    private SymptomState acuteEncephalitis;
    // #13399 - replaces acuteEncephalitis
    @Enumerated(EnumType.STRING)
    private SymptomState encephalitis;
    @Enumerated(EnumType.STRING)
    private SymptomState eggyBurps;
    @Enumerated(EnumType.STRING)
    private SymptomState weightLoss;
    @Column
    private Float weightLossAmount;
    @Enumerated(EnumType.STRING)
    private SymptomState reoccurrence;
    @Enumerated(EnumType.STRING)
    private SymptomState symptomCurrentStatus;
    @Column
    private Integer durationOfSymptoms;
    @Enumerated(EnumType.STRING)
    private SymptomState overnightStayRequired;
    @Enumerated(EnumType.STRING)
    private SymptomState bloating;

    @Enumerated(EnumType.STRING)
    private SymptomState difficultyBreathingDuringMeals;
    @Enumerated(EnumType.STRING)
    private SymptomState paradoxicalBreathing;
    @Enumerated(EnumType.STRING)
    private SymptomState respiratoryFatigue;
    @Enumerated(EnumType.STRING)
    private YesNoUnknown parentTimeOffWork;
    @Column
    private Float timeOffWorkDays;
    @Enumerated(EnumType.STRING)
    private SymptomState unknownSymptom;
    @DatabaseField(dataType = DataType.DATE_LONG)
    private Date skinRashOnsetDate;



	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	public Date getOnsetDate() {
		return onsetDate;
	}

	public void setOnsetDate(Date onsetDate) {
		this.onsetDate = onsetDate;
	}

	public Float getTemperature() {
		return temperature;
	}

	public void setTemperature(Float temperature) {
		this.temperature = temperature;
	}

	public TemperatureSource getTemperatureSource() {
		return temperatureSource;
	}

	public void setTemperatureSource(TemperatureSource temperatureSource) {
		this.temperatureSource = temperatureSource;
	}

	public Integer getBloodPressureSystolic() {
		return bloodPressureSystolic;
	}

	public void setBloodPressureSystolic(Integer bloodPressureSystolic) {
		this.bloodPressureSystolic = bloodPressureSystolic;
	}

	public Integer getBloodPressureDiastolic() {
		return bloodPressureDiastolic;
	}

	public void setBloodPressureDiastolic(Integer bloodPressureDiastolic) {
		this.bloodPressureDiastolic = bloodPressureDiastolic;
	}

	public Integer getHeartRate() {
		return heartRate;
	}

	public void setHeartRate(Integer heartRate) {
		this.heartRate = heartRate;
	}

	public SymptomState getApnoea() { 
		return apnoea; 
	}
	
	public void setApnoea(SymptomState apnoea) { 
		this.apnoea = apnoea; 
	}

	public SymptomState getArthritis() { 
		return arthritis; 
	}

	public void setArthritis(SymptomState arthritis) { 
		this.arthritis = arthritis; 
	}

	public SymptomState getAsymptomatic() { 
		return asymptomatic; 
	}

	public void setAsymptomatic(SymptomState asymptomatic) { 
		this.asymptomatic = asymptomatic; 
	}

	public SymptomState getCoughingBouts() {
		return coughingBouts;
	}
	public void setCoughingBouts(SymptomState coughingBouts) {
		this.coughingBouts = coughingBouts;
	}

	public SymptomState getCoughsProvokeVomiting() {
		return coughsProvokeVomiting;
	}

	public void setCoughsProvokeVomiting(SymptomState coughsProvokeVomiting) {
		this.coughsProvokeVomiting = coughsProvokeVomiting;
	}

	public YesNoUnknown getDateOfOnsetKnown() {
		return dateOfOnsetKnown;
	}

	public void setDateOfOnsetKnown(YesNoUnknown dateOfOnsetKnown) {
		this.dateOfOnsetKnown = dateOfOnsetKnown;
	}

	public DiagnosisType getDiagnosis() {
		return diagnosis;
	}

	public void setDiagnosis(DiagnosisType diagnosis) {
		this.diagnosis = diagnosis;
	}

	public SymptomState getHemorrhagicRash() {
		return hemorrhagicRash;
	}

	public void setHemorrhagicRash(SymptomState hemorrhagicRash) {
		this.hemorrhagicRash = hemorrhagicRash;
	}

	public InfectionSite getMajorSite() {
		return majorSite;
	}

	public void setMajorSite(InfectionSite majorSite) {
		this.majorSite = majorSite;
	}

	public SymptomState getMeningitis() {
		return meningitis;
	}

	public void setMeningitis(SymptomState meningitis) {
		this.meningitis = meningitis;
	}

	public InfectionSite getMinorSite() {
		return minorSite;
	}

	public void setMinorSite(InfectionSite minorSite) {
		this.minorSite = minorSite;
	}

	public void getNocturnalCough(SymptomState nocturnalCough) {
		this.nocturnalCough = nocturnalCough;
	}

	public SymptomState getNocturnalCough() {
		return nocturnalCough;
	}

	public SymptomState getOtherClinicalPresentation() {
		return otherClinicalPresentation;
	}

	public void setOtherClinicalPresentation(SymptomState otherClinicalPresentation) {
		this.otherClinicalPresentation = otherClinicalPresentation;
	}

	public SymptomState getSepticaemia() {
		return septicaemia;
	}

	public void setSepticaemia(SymptomState septicaemia) {
		this.septicaemia = septicaemia;
	}

	public SymptomState getWhoopSound() {
		return whoopSound;
	}

	public void setWhoopSound(SymptomState whoopSound) {
		this.whoopSound = whoopSound;
	}

	public SymptomState getFever() {
		return fever;
	}

	public void setFever(SymptomState fever) {
		this.fever = fever;
	}

	public SymptomState getDiarrhea() {
		return diarrhea;
	}

	public void setDiarrhea(SymptomState diarrhea) {
		this.diarrhea = diarrhea;
	}

	public SymptomState getAnorexiaAppetiteLoss() {
		return anorexiaAppetiteLoss;
	}

	public void setAnorexiaAppetiteLoss(SymptomState anorexiaAppetiteLoss) {
		this.anorexiaAppetiteLoss = anorexiaAppetiteLoss;
	}

	public SymptomState getAbdominalPain() {
		return abdominalPain;
	}

	public void setAbdominalPain(SymptomState abdominalPain) {
		this.abdominalPain = abdominalPain;
	}

	public SymptomState getChestPain() {
		return chestPain;
	}

	public void setChestPain(SymptomState chestPain) {
		this.chestPain = chestPain;
	}

	public SymptomState getMusclePain() {
		return musclePain;
	}

	public void setMusclePain(SymptomState musclePain) {
		this.musclePain = musclePain;
	}

	// #13399 - deprecated, replaced by arthralgia
	@Deprecated
	public SymptomState getJointPain() {
		return jointPain;
	}

	@Deprecated
	public void setJointPain(SymptomState jointPain) {
		this.jointPain = jointPain;
	}

	public SymptomState getArthralgia() {
		return arthralgia;
	}

	public void setArthralgia(SymptomState arthralgia) {
		this.arthralgia = arthralgia;
	}

	public SymptomState getHeadache() {
		return headache;
	}

	public void setHeadache(SymptomState headache) {
		this.headache = headache;
	}

	public SymptomState getCough() {
		return cough;
	}

	public void setCough(SymptomState cough) {
		this.cough = cough;
	}

	public SymptomState getDifficultyBreathing() {
		return difficultyBreathing;
	}

	public void setDifficultyBreathing(SymptomState difficultyBreathing) {
		this.difficultyBreathing = difficultyBreathing;
	}

	public SymptomState getSoreThroat() {
		return soreThroat;
	}

	public void setSoreThroat(SymptomState soreThroat) {
		this.soreThroat = soreThroat;
	}

	public SymptomState getConjunctivitis() {
		return conjunctivitis;
	}

	public void setConjunctivitis(SymptomState conjunctivitis) {
		this.conjunctivitis = conjunctivitis;
	}

	public SymptomState getSkinRash() {
		return skinRash;
	}

	public void setSkinRash(SymptomState skinRash) {
		this.skinRash = skinRash;
	}

	public SymptomState getHiccups() {
		return hiccups;
	}

	public void setHiccups(SymptomState hiccups) {
		this.hiccups = hiccups;
	}

	public SymptomState getEyePainLightSensitive() {
		return eyePainLightSensitive;
	}

	public void setEyePainLightSensitive(SymptomState eyePainLightSensitive) {
		this.eyePainLightSensitive = eyePainLightSensitive;
	}

	public SymptomState getConfusedDisoriented() {
		return confusedDisoriented;
	}

	public void setConfusedDisoriented(SymptomState confusedDisoriented) {
		this.confusedDisoriented = confusedDisoriented;
	}

	public SymptomState getUnexplainedBleeding() {
		return unexplainedBleeding;
	}

	public void setUnexplainedBleeding(SymptomState unexplainedBleeding) {
		this.unexplainedBleeding = unexplainedBleeding;
	}

	public SymptomState getGumsBleeding() {
		return gumsBleeding;
	}

	public void setGumsBleeding(SymptomState gumsBleeding) {
		this.gumsBleeding = gumsBleeding;
	}

	public SymptomState getInjectionSiteBleeding() {
		return injectionSiteBleeding;
	}

	public void setInjectionSiteBleeding(SymptomState injectionSiteBleeding) {
		this.injectionSiteBleeding = injectionSiteBleeding;
	}

	public SymptomState getDigestedBloodVomit() {
		return digestedBloodVomit;
	}

	public void setDigestedBloodVomit(SymptomState digestedBloodVomit) {
		this.digestedBloodVomit = digestedBloodVomit;
	}

	public SymptomState getBleedingVagina() {
		return bleedingVagina;
	}

	public void setBleedingVagina(SymptomState bleedingVagina) {
		this.bleedingVagina = bleedingVagina;
	}

	public SymptomState getDehydration() {
		return dehydration;
	}

	public void setDehydration(SymptomState dehydration) {
		this.dehydration = dehydration;
	}

	public SymptomState getFatigueWeakness() {
		return fatigueWeakness;
	}

	public void setFatigueWeakness(SymptomState fatigueWeakness) {
		this.fatigueWeakness = fatigueWeakness;
	}

	public SymptomState getKopliksSpots() {
		return kopliksSpots;
	}

	public void setKopliksSpots(SymptomState kopliksSpots) {
		this.kopliksSpots = kopliksSpots;
	}

	public SymptomState getNausea() {
		return nausea;
	}

	public void setNausea(SymptomState nausea) {
		this.nausea = nausea;
	}

	public SymptomState getNeckStiffness() {
		return neckStiffness;
	}

	public void setNeckStiffness(SymptomState neckStiffness) {
		this.neckStiffness = neckStiffness;
	}

	public String getOnsetSymptom() {
		return onsetSymptom;
	}

	public void setOnsetSymptom(String onsetSymptom) {
		this.onsetSymptom = onsetSymptom;
	}

	public SymptomState getOtitisMedia() {
		return otitisMedia;
	}

	public void setOtitisMedia(SymptomState otitisMedia) {
		this.otitisMedia = otitisMedia;
	}

	public SymptomState getRefusalFeedorDrink() {
		return refusalFeedorDrink;
	}

	public void setRefusalFeedorDrink(SymptomState refusalFeedorDrink) {
		this.refusalFeedorDrink = refusalFeedorDrink;
	}

	public SymptomState getRunnyNose() {
		return runnyNose;
	}

	public void setRunnyNose(SymptomState runnyNose) {
		this.runnyNose = runnyNose;
	}

	public Boolean getSymptomatic() {
		return symptomatic;
	}

	public void setSymptomatic(Boolean symptomatic) {
		this.symptomatic = symptomatic;
	}

	public SymptomState getVomiting() {
		return vomiting;
	}

	public void setVomiting(SymptomState vomiting) {
		this.vomiting = vomiting;
	}

	public SymptomState getOtherHemorrhagicSymptoms() {
		return otherHemorrhagicSymptoms;
	}

	public void setOtherHemorrhagicSymptoms(SymptomState otherHemorrhagicSymptoms) {
		this.otherHemorrhagicSymptoms = otherHemorrhagicSymptoms;
	}

	public String getOtherHemorrhagicSymptomsText() {
		return otherHemorrhagicSymptomsText;
	}

	public void setOtherHemorrhagicSymptomsText(String otherHemorrhagicSymptomsText) {
		this.otherHemorrhagicSymptomsText = otherHemorrhagicSymptomsText;
	}

	public SymptomState getOtherNonHemorrhagicSymptoms() {
		return otherNonHemorrhagicSymptoms;
	}

	public void setOtherNonHemorrhagicSymptoms(SymptomState otherNonHemorrhagicSymptoms) {
		this.otherNonHemorrhagicSymptoms = otherNonHemorrhagicSymptoms;
	}

	public String getOtherNonHemorrhagicSymptomsText() {
		return otherNonHemorrhagicSymptomsText;
	}

	public void setOtherNonHemorrhagicSymptomsText(String otherNonHemorrhagicSymptomsText) {
		this.otherNonHemorrhagicSymptomsText = otherNonHemorrhagicSymptomsText;
	}

	public String getSymptomsComments() {
		return symptomsComments;
	}

	public void setSymptomsComments(String symptomsComments) {
		this.symptomsComments = symptomsComments;
	}

	public SymptomState getBloodInStool() {
		return bloodInStool;
	}

	public void setBloodInStool(SymptomState bloodInStool) {
		this.bloodInStool = bloodInStool;
	}

	public SymptomState getNoseBleeding() {
		return noseBleeding;
	}

	public void setNoseBleeding(SymptomState noseBleeding) {
		this.noseBleeding = noseBleeding;
	}

	public SymptomState getBloodyBlackStool() {
		return bloodyBlackStool;
	}

	public void setBloodyBlackStool(SymptomState bloodyBlackStool) {
		this.bloodyBlackStool = bloodyBlackStool;
	}

	public SymptomState getRedBloodVomit() {
		return redBloodVomit;
	}

	public void setRedBloodVomit(SymptomState redBloodVomit) {
		this.redBloodVomit = redBloodVomit;
	}

	public SymptomState getCoughingBlood() {
		return coughingBlood;
	}

	public void setCoughingBlood(SymptomState coughingBlood) {
		this.coughingBlood = coughingBlood;
	}

	public SymptomState getSkinBruising() {
		return skinBruising;
	}

	public void setSkinBruising(SymptomState skinBruising) {
		this.skinBruising = skinBruising;
	}

	public SymptomState getBloodUrine() {
		return bloodUrine;
	}

	public void setBloodUrine(SymptomState bloodUrine) {
		this.bloodUrine = bloodUrine;
	}

	public SymptomState getThrobocytopenia() {
		return throbocytopenia;
	}

	public void setThrobocytopenia(SymptomState throbocytopenia) {
		this.throbocytopenia = throbocytopenia;
	}

	public SymptomState getHearingloss() {
		return hearingloss;
	}

	public void setHearingloss(SymptomState hearingloss) {
		this.hearingloss = hearingloss;
	}

	public SymptomState getShock() {
		return shock;
	}

	public void setShock(SymptomState shock) {
		this.shock = shock;
	}

	public SymptomState getSeizures() {
		return seizures;
	}

	public void setSeizures(SymptomState seizures) {
		this.seizures = seizures;
	}

	public SymptomState getAlteredConsciousness() {
		return alteredConsciousness;
	}

	public void setAlteredConsciousness(SymptomState alteredConsciousness) {
		this.alteredConsciousness = alteredConsciousness;
	}

	public SymptomState getBackache() {
		return backache;
	}

	public void setBackache(SymptomState backache) {
		this.backache = backache;
	}

	public SymptomState getEyesBleeding() {
		return eyesBleeding;
	}

	public void setEyesBleeding(SymptomState eyesBleeding) {
		this.eyesBleeding = eyesBleeding;
	}

	public SymptomState getJaundice() {
		return jaundice;
	}

	public void setJaundice(SymptomState jaundice) {
		this.jaundice = jaundice;
	}

	public SymptomState getDarkUrine() {
		return darkUrine;
	}

	public void setDarkUrine(SymptomState darkUrine) {
		this.darkUrine = darkUrine;
	}

	public SymptomState getStomachBleeding() {
		return stomachBleeding;
	}

	public void setStomachBleeding(SymptomState stomachBleeding) {
		this.stomachBleeding = stomachBleeding;
	}

	public SymptomState getRapidBreathing() {
		return rapidBreathing;
	}

	public void setRapidBreathing(SymptomState rapidBreathing) {
		this.rapidBreathing = rapidBreathing;
	}

	public SymptomState getSwollenGlands() {
		return swollenGlands;
	}

	public void setSwollenGlands(SymptomState swollenGlands) {
		this.swollenGlands = swollenGlands;
	}

	public SymptomState getLesions() {
		return lesions;
	}

	public void setLesions(SymptomState lesions) {
		this.lesions = lesions;
	}

	public SymptomState getLesionsThatItch() {
		return lesionsThatItch;
	}

	public void setLesionsThatItch(SymptomState lesionsThatItch) {
		this.lesionsThatItch = lesionsThatItch;
	}

	public SymptomState getLesionsSameState() {
		return lesionsSameState;
	}

	public void setLesionsSameState(SymptomState lesionsSameState) {
		this.lesionsSameState = lesionsSameState;
	}

	public SymptomState getLesionsSameSize() {
		return lesionsSameSize;
	}

	public void setLesionsSameSize(SymptomState lesionsSameSize) {
		this.lesionsSameSize = lesionsSameSize;
	}

	public SymptomState getLesionsDeepProfound() {
		return lesionsDeepProfound;
	}

	public void setLesionsDeepProfound(SymptomState lesionsDeepProfound) {
		this.lesionsDeepProfound = lesionsDeepProfound;
	}

	public Boolean getLesionsFace() {
		return lesionsFace;
	}

	public void setLesionsFace(Boolean lesionsFace) {
		this.lesionsFace = lesionsFace;
	}

	public Boolean getLesionsLegs() {
		return lesionsLegs;
	}

	public void setLesionsLegs(Boolean lesionsLegs) {
		this.lesionsLegs = lesionsLegs;
	}

	public Boolean getLesionsSolesFeet() {
		return lesionsSolesFeet;
	}

	public void setLesionsSolesFeet(Boolean lesionsSolesFeet) {
		this.lesionsSolesFeet = lesionsSolesFeet;
	}

	public Boolean getLesionsPalmsHands() {
		return lesionsPalmsHands;
	}

	public void setLesionsPalmsHands(Boolean lesionsPalmsHands) {
		this.lesionsPalmsHands = lesionsPalmsHands;
	}

	public Boolean getLesionsThorax() {
		return lesionsThorax;
	}

	public void setLesionsThorax(Boolean lesionsThorax) {
		this.lesionsThorax = lesionsThorax;
	}

	public Boolean getLesionsArms() {
		return lesionsArms;
	}

	public void setLesionsArms(Boolean lesionsArms) {
		this.lesionsArms = lesionsArms;
	}

	public Boolean getLesionsGenitals() {
		return lesionsGenitals;
	}

	public void setLesionsGenitals(Boolean lesionsGenitals) {
		this.lesionsGenitals = lesionsGenitals;
	}

	public Boolean getLesionsAllOverBody() {
		return lesionsAllOverBody;
	}

	public void setLesionsAllOverBody(Boolean lesionsAllOverBody) {
		this.lesionsAllOverBody = lesionsAllOverBody;
	}

	public SymptomState getLesionsResembleImg1() {
		return lesionsResembleImg1;
	}

	public void setLesionsResembleImg1(SymptomState lesionsResembleImg1) {
		this.lesionsResembleImg1 = lesionsResembleImg1;
	}

	public SymptomState getLesionsResembleImg2() {
		return lesionsResembleImg2;
	}

	public void setLesionsResembleImg2(SymptomState lesionsResembleImg2) {
		this.lesionsResembleImg2 = lesionsResembleImg2;
	}

	public SymptomState getLesionsResembleImg3() {
		return lesionsResembleImg3;
	}

	public void setLesionsResembleImg3(SymptomState lesionsResembleImg3) {
		this.lesionsResembleImg3 = lesionsResembleImg3;
	}

	public SymptomState getLesionsResembleImg4() {
		return lesionsResembleImg4;
	}

	public void setLesionsResembleImg4(SymptomState lesionsResembleImg4) {
		this.lesionsResembleImg4 = lesionsResembleImg4;
	}

	public Date getLesionsOnsetDate() {
		return lesionsOnsetDate;
	}

	public void setLesionsOnsetDate(Date lesionsOnsetDate) {
		this.lesionsOnsetDate = lesionsOnsetDate;
	}

	public SymptomState getLymphadenopathyInguinal() {
		return lymphadenopathyInguinal;
	}

	public void setLymphadenopathyInguinal(SymptomState lymphadenopathyInguinal) {
		this.lymphadenopathyInguinal = lymphadenopathyInguinal;
	}

	public SymptomState getLymphadenopathyAxillary() {
		return lymphadenopathyAxillary;
	}

	public void setLymphadenopathyAxillary(SymptomState lymphadenopathyAxillary) {
		this.lymphadenopathyAxillary = lymphadenopathyAxillary;
	}

	public SymptomState getLymphadenopathyCervical() {
		return lymphadenopathyCervical;
	}

	public void setLymphadenopathyCervical(SymptomState lymphadenopathyCervical) {
		this.lymphadenopathyCervical = lymphadenopathyCervical;
	}

	public SymptomState getChillsSweats() {
		return chillsSweats;
	}

	public void setChillsSweats(SymptomState chillsSweats) {
		this.chillsSweats = chillsSweats;
	}

	public SymptomState getBedridden() {
		return bedridden;
	}

	public void setBedridden(SymptomState bedridden) {
		this.bedridden = bedridden;
	}

	public SymptomState getOralUlcers() {
		return oralUlcers;
	}

	public void setOralUlcers(SymptomState oralUlcers) {
		this.oralUlcers = oralUlcers;
	}

	public SymptomState getPainfulLymphadenitis() {
		return painfulLymphadenitis;
	}

	public void setPainfulLymphadenitis(SymptomState painfulLymphadenitis) {
		this.painfulLymphadenitis = painfulLymphadenitis;
	}

	public SymptomState getBuboesGroinArmpitNeck() {
		return buboesGroinArmpitNeck;
	}

	public void setBuboesGroinArmpitNeck(SymptomState buboesGroinArmpitNeck) {
		this.buboesGroinArmpitNeck = buboesGroinArmpitNeck;
	}

	public SymptomState getBlackeningDeathOfTissue() {
		return blackeningDeathOfTissue;
	}

	public void setBlackeningDeathOfTissue(SymptomState blackeningDeathOfTissue) {
		this.blackeningDeathOfTissue = blackeningDeathOfTissue;
	}

	public SymptomState getBulgingFontanelle() {
		return bulgingFontanelle;
	}

	public void setBulgingFontanelle(SymptomState bulgingFontanelle) {
		this.bulgingFontanelle = bulgingFontanelle;
	}

	public SymptomState getPharyngealErythema() {
		return pharyngealErythema;
	}

	public void setPharyngealErythema(SymptomState pharyngealErythema) {
		this.pharyngealErythema = pharyngealErythema;
	}

	public SymptomState getPharyngealExudate() {
		return pharyngealExudate;
	}

	public void setPharyngealExudate(SymptomState pharyngealExudate) {
		this.pharyngealExudate = pharyngealExudate;
	}

	public SymptomState getOedemaFaceNeck() {
		return oedemaFaceNeck;
	}

	public void setOedemaFaceNeck(SymptomState oedemaFaceNeck) {
		this.oedemaFaceNeck = oedemaFaceNeck;
	}

	public SymptomState getOedemaLowerExtremity() {
		return oedemaLowerExtremity;
	}

	public void setOedemaLowerExtremity(SymptomState oedemaLowerExtremity) {
		this.oedemaLowerExtremity = oedemaLowerExtremity;
	}

	public SymptomState getLossSkinTurgor() {
		return lossSkinTurgor;
	}

	public void setLossSkinTurgor(SymptomState lossSkinTurgor) {
		this.lossSkinTurgor = lossSkinTurgor;
	}

	// #13399 - deprecated, replaced by hepatomegaly
	@Deprecated
	public SymptomState getPalpableLiver() {
		return palpableLiver;
	}

	@Deprecated
	public void setPalpableLiver(SymptomState palpableLiver) {
		this.palpableLiver = palpableLiver;
	}

	public SymptomState getHepatomegaly() {
		return hepatomegaly;
	}

	public void setHepatomegaly(SymptomState hepatomegaly) {
		this.hepatomegaly = hepatomegaly;
	}

	// #13399 - deprecated, replaced by splenomegaly
	@Deprecated
	public SymptomState getPalpableSpleen() {
		return palpableSpleen;
	}

	@Deprecated
	public void setPalpableSpleen(SymptomState palpableSpleen) {
		this.palpableSpleen = palpableSpleen;
	}

	public SymptomState getMalaise() {
		return malaise;
	}

	public void setMalaise(SymptomState malaise) {
		this.malaise = malaise;
	}

	public SymptomState getSunkenEyesFontanelle() {
		return sunkenEyesFontanelle;
	}

	public void setSunkenEyesFontanelle(SymptomState sunkenEyesFontanelle) {
		this.sunkenEyesFontanelle = sunkenEyesFontanelle;
	}

	public SymptomState getSidePain() {
		return sidePain;
	}

	public void setSidePain(SymptomState sidePain) {
		this.sidePain = sidePain;
	}

	public SymptomState getFluidInLungCavity() {
		return fluidInLungCavity;
	}

	public void setFluidInLungCavity(SymptomState fluidInLungCavity) {
		this.fluidInLungCavity = fluidInLungCavity;
	}

	public SymptomState getTremor() {
		return tremor;
	}

	public void setTremor(SymptomState tremor) {
		this.tremor = tremor;
	}

	public SymptomState getHydrophobia() {
		return hydrophobia;
	}

	public void setHydrophobia(SymptomState hydrophobia) {
		this.hydrophobia = hydrophobia;
	}

	public SymptomState getOpisthotonus() {
		return opisthotonus;
	}

	public void setOpisthotonus(SymptomState opisthotonus) {
		this.opisthotonus = opisthotonus;
	}

	public SymptomState getAnxietyStates() {
		return anxietyStates;
	}

	public void setAnxietyStates(SymptomState anxietyStates) {
		this.anxietyStates = anxietyStates;
	}

	public SymptomState getDelirium() {
		return delirium;
	}

	public void setDelirium(SymptomState delirium) {
		this.delirium = delirium;
	}

	public SymptomState getUproariousness() {
		return uproariousness;
	}

	public void setUproariousness(SymptomState uproariousness) {
		this.uproariousness = uproariousness;
	}

	public SymptomState getParesthesiaAroundWound() {
		return paresthesiaAroundWound;
	}

	public void setParesthesiaAroundWound(SymptomState paresthesiaAroundWound) {
		this.paresthesiaAroundWound = paresthesiaAroundWound;
	}

	public SymptomState getExcessSalivation() {
		return excessSalivation;
	}

	public void setExcessSalivation(SymptomState excessSalivation) {
		this.excessSalivation = excessSalivation;
	}

	public SymptomState getInsomnia() {
		return insomnia;
	}

	public void setInsomnia(SymptomState insomnia) {
		this.insomnia = insomnia;
	}

	public SymptomState getParalysis() {
		return paralysis;
	}

	public void setParalysis(SymptomState paralysis) {
		this.paralysis = paralysis;
	}

	public SymptomState getExcitation() {
		return excitation;
	}

	public void setExcitation(SymptomState excitation) {
		this.excitation = excitation;
	}

	public SymptomState getDysphagia() {
		return dysphagia;
	}

	public void setDysphagia(SymptomState dysphagia) {
		this.dysphagia = dysphagia;
	}

	public SymptomState getAerophobia() {
		return aerophobia;
	}

	public void setAerophobia(SymptomState aerophobia) {
		this.aerophobia = aerophobia;
	}

	public SymptomState getHyperactivity() {
		return hyperactivity;
	}

	public void setHyperactivity(SymptomState hyperactivity) {
		this.hyperactivity = hyperactivity;
	}

	public SymptomState getParesis() {
		return paresis;
	}

	public void setParesis(SymptomState paresis) {
		this.paresis = paresis;
	}

	public SymptomState getAgitation() {
		return agitation;
	}

	public void setAgitation(SymptomState agitation) {
		this.agitation = agitation;
	}

	public SymptomState getAscendingFlaccidParalysis() {
		return ascendingFlaccidParalysis;
	}

	public void setAscendingFlaccidParalysis(SymptomState ascendingFlaccidParalysis) {
		this.ascendingFlaccidParalysis = ascendingFlaccidParalysis;
	}

	public SymptomState getErraticBehaviour() {
		return erraticBehaviour;
	}

	public void setErraticBehaviour(SymptomState erraticBehaviour) {
		this.erraticBehaviour = erraticBehaviour;
	}

	public SymptomState getComa() {
		return coma;
	}

	public void setComa(SymptomState coma) {
		this.coma = coma;
	}

	// #13399 - deprecated, replaced by seizures
	@Deprecated
	public SymptomState getConvulsion() {
		return convulsion;
	}

	@Deprecated
	public void setConvulsion(SymptomState convulsion) {
		this.convulsion = convulsion;
	}

	public String getPatientIllLocation() {
		return patientIllLocation;
	}

	public void setPatientIllLocation(String patientIllLocation) {
		this.patientIllLocation = patientIllLocation;
	}

	public SymptomState getMeningealSigns() {
		return meningealSigns;
	}

	public void setMeningealSigns(SymptomState meningealSigns) {
		this.meningealSigns = meningealSigns;
	}

	public Integer getRespiratoryRate() {
		return respiratoryRate;
	}

	public void setRespiratoryRate(Integer respiratoryRate) {
		this.respiratoryRate = respiratoryRate;
	}

	public Integer getWeight() {
		return weight;
	}

	public void setWeight(Integer weight) {
		this.weight = weight;
	}

	public Integer getHeight() {
		return height;
	}

	public void setHeight(Integer height) {
		this.height = height;
	}

	public Integer getMidUpperArmCircumference() {
		return midUpperArmCircumference;
	}

	public void setMidUpperArmCircumference(Integer midUpperArmCircumference) {
		this.midUpperArmCircumference = midUpperArmCircumference;
	}

	public Integer getGlasgowComaScale() {
		return glasgowComaScale;
	}

	public void setGlasgowComaScale(Integer glasgowComaScale) {
		this.glasgowComaScale = glasgowComaScale;
	}

	public SymptomState getHemorrhagicSyndrome() {
		return hemorrhagicSyndrome;
	}

	public void setHemorrhagicSyndrome(SymptomState hemorrhagicSyndrome) {
		this.hemorrhagicSyndrome = hemorrhagicSyndrome;
	}

	public SymptomState getHyperglycemia() {
		return hyperglycemia;
	}

	public void setHyperglycemia(SymptomState hyperglycemia) {
		this.hyperglycemia = hyperglycemia;
	}

	public SymptomState getHypoglycemia() {
		return hypoglycemia;
	}

	public void setHypoglycemia(SymptomState hypoglycemia) {
		this.hypoglycemia = hypoglycemia;
	}

	public SymptomState getSepsis() {
		return sepsis;
	}

	public void setSepsis(SymptomState sepsis) {
		this.sepsis = sepsis;
	}

	public YesNoUnknown getJaundiceWithin24HoursOfBirth() {
		return jaundiceWithin24HoursOfBirth;
	}

	public void setJaundiceWithin24HoursOfBirth(YesNoUnknown jaundiceWithin24HoursOfBirth) {
		this.jaundiceWithin24HoursOfBirth = jaundiceWithin24HoursOfBirth;
	}

	public SymptomState getBilateralCataracts() {
		return bilateralCataracts;
	}

	public void setBilateralCataracts(SymptomState bilateralCataracts) {
		this.bilateralCataracts = bilateralCataracts;
	}

	public SymptomState getUnilateralCataracts() {
		return unilateralCataracts;
	}

	public void setUnilateralCataracts(SymptomState unilateralCataracts) {
		this.unilateralCataracts = unilateralCataracts;
	}

	public SymptomState getCongenitalGlaucoma() {
		return congenitalGlaucoma;
	}

	public void setCongenitalGlaucoma(SymptomState congenitalGlaucoma) {
		this.congenitalGlaucoma = congenitalGlaucoma;
	}

	public SymptomState getPigmentaryRetinopathy() {
		return pigmentaryRetinopathy;
	}

	public void setPigmentaryRetinopathy(SymptomState pigmentaryRetinopathy) {
		this.pigmentaryRetinopathy = pigmentaryRetinopathy;
	}

	public SymptomState getPurpuricRash() {
		return purpuricRash;
	}

	public void setPurpuricRash(SymptomState purpuricRash) {
		this.purpuricRash = purpuricRash;
	}

	public SymptomState getMicrocephaly() {
		return microcephaly;
	}

	public void setMicrocephaly(SymptomState microcephaly) {
		this.microcephaly = microcephaly;
	}

	public SymptomState getDevelopmentalDelay() {
		return developmentalDelay;
	}

	public void setDevelopmentalDelay(SymptomState developmentalDelay) {
		this.developmentalDelay = developmentalDelay;
	}

	public SymptomState getSplenomegaly() {
		return splenomegaly;
	}

	public void setSplenomegaly(SymptomState splenomegaly) {
		this.splenomegaly = splenomegaly;
	}

	public SymptomState getMeningoencephalitis() {
		return meningoencephalitis;
	}

	public void setMeningoencephalitis(SymptomState meningoencephalitis) {
		this.meningoencephalitis = meningoencephalitis;
	}

	public SymptomState getRadiolucentBoneDisease() {
		return radiolucentBoneDisease;
	}

	public void setRadiolucentBoneDisease(SymptomState radiolucentBoneDisease) {
		this.radiolucentBoneDisease = radiolucentBoneDisease;
	}

	public SymptomState getCongenitalHeartDisease() {
		return congenitalHeartDisease;
	}

	public void setCongenitalHeartDisease(SymptomState congenitalHeartDisease) {
		this.congenitalHeartDisease = congenitalHeartDisease;
	}

	public CongenitalHeartDiseaseType getCongenitalHeartDiseaseType() {
		return congenitalHeartDiseaseType;
	}

	public void setCongenitalHeartDiseaseType(CongenitalHeartDiseaseType congenitalHeartDiseaseType) {
		this.congenitalHeartDiseaseType = congenitalHeartDiseaseType;
	}

	public String getCongenitalHeartDiseaseDetails() {
		return congenitalHeartDiseaseDetails;
	}

	public void setCongenitalHeartDiseaseDetails(String congenitalHeartDiseaseDetails) {
		this.congenitalHeartDiseaseDetails = congenitalHeartDiseaseDetails;
	}

	public SymptomState getFluidInLungCavityAuscultation() {
		return fluidInLungCavityAuscultation;
	}

	public void setFluidInLungCavityAuscultation(SymptomState fluidInLungCavityAuscultation) {
		this.fluidInLungCavityAuscultation = fluidInLungCavityAuscultation;
	}

	public SymptomState getFluidInLungCavityXray() {
		return fluidInLungCavityXray;
	}

	public void setFluidInLungCavityXray(SymptomState fluidInLungCavityXray) {
		this.fluidInLungCavityXray = fluidInLungCavityXray;
	}

	public SymptomState getAbnormalLungXrayFindings() {
		return abnormalLungXrayFindings;
	}

	public void setAbnormalLungXrayFindings(SymptomState abnormalLungXrayFindings) {
		this.abnormalLungXrayFindings = abnormalLungXrayFindings;
	}

	// #13399 - deprecated, replaced by conjunctivitis
	@Deprecated
	public SymptomState getConjunctivalInjection() {
		return conjunctivalInjection;
	}

	@Deprecated
	public void setConjunctivalInjection(SymptomState conjunctivalInjection) {
		this.conjunctivalInjection = conjunctivalInjection;
	}

	public SymptomState getAcuteRespiratoryDistressSyndrome() {
		return acuteRespiratoryDistressSyndrome;
	}

	public void setAcuteRespiratoryDistressSyndrome(SymptomState acuteRespiratoryDistressSyndrome) {
		this.acuteRespiratoryDistressSyndrome = acuteRespiratoryDistressSyndrome;
	}

	public SymptomState getPneumoniaClinicalOrRadiologic() {
		return pneumoniaClinicalOrRadiologic;
	}

	public void setPneumoniaClinicalOrRadiologic(SymptomState pneumoniaClinicalOrRadiologic) {
		this.pneumoniaClinicalOrRadiologic = pneumoniaClinicalOrRadiologic;
	}

	public SymptomState getLossOfTaste() {
		return lossOfTaste;
	}

	public void setLossOfTaste(SymptomState lossOfTaste) {
		this.lossOfTaste = lossOfTaste;
	}

	public SymptomState getLossOfSmell() {
		return lossOfSmell;
	}

	public void setLossOfSmell(SymptomState lossOfSmell) {
		this.lossOfSmell = lossOfSmell;
	}

	public SymptomState getCoughWithSputum() {
		return coughWithSputum;
	}

	public void setCoughWithSputum(SymptomState coughWithSputum) {
		this.coughWithSputum = coughWithSputum;
	}

	// #13399 - deprecated, replaced by coughingBlood
	@Deprecated
	public SymptomState getCoughWithHeamoptysis() {
		return coughWithHeamoptysis;
	}

	@Deprecated
	public void setCoughWithHeamoptysis(SymptomState coughWithHeamoptysis) {
		this.coughWithHeamoptysis = coughWithHeamoptysis;
	}

	public SymptomState getLymphadenopathy() {
		return lymphadenopathy;
	}

	public void setLymphadenopathy(SymptomState lymphadenopathy) {
		this.lymphadenopathy = lymphadenopathy;
	}

	public SymptomState getWheezing() {
		return wheezing;
	}

	public void setWheezing(SymptomState wheezing) {
		this.wheezing = wheezing;
	}

	public SymptomState getSkinUlcers() {
		return skinUlcers;
	}

	public void setSkinUlcers(SymptomState skinUlcers) {
		this.skinUlcers = skinUlcers;
	}

	public SymptomState getInabilityToWalk() {
		return inabilityToWalk;
	}

	public void setInabilityToWalk(SymptomState inabilityToWalk) {
		this.inabilityToWalk = inabilityToWalk;
	}

	public SymptomState getInDrawingOfChestWall() {
		return inDrawingOfChestWall;
	}

	public void setInDrawingOfChestWall(SymptomState inDrawingOfChestWall) {
		this.inDrawingOfChestWall = inDrawingOfChestWall;
	}

	public SymptomState getOtherComplications() {
		return otherComplications;
	}

	public void setOtherComplications(SymptomState otherComplications) {
		this.otherComplications = otherComplications;
	}

	public String getOtherComplicationsText() {
		return otherComplicationsText;
	}

	public void setOtherComplicationsText(String otherComplicationsText) {
		this.otherComplicationsText = otherComplicationsText;
	}

	public SymptomState getRespiratoryDiseaseVentilation() {
		return respiratoryDiseaseVentilation;
	}

	public void setRespiratoryDiseaseVentilation(SymptomState respiratoryDiseaseVentilation) {
		this.respiratoryDiseaseVentilation = respiratoryDiseaseVentilation;
	}

	// #13399 - deprecated, replaced by malaise
	@Deprecated
	public SymptomState getFeelingIll() {
		return feelingIll;
	}

	@Deprecated
	public void setFeelingIll(SymptomState feelingIll) {
		this.feelingIll = feelingIll;
	}

	public SymptomState getFastHeartRate() {
		return fastHeartRate;
	}

	public void setFastHeartRate(SymptomState fastHeartRate) {
		this.fastHeartRate = fastHeartRate;
	}

	public SymptomState getOxygenSaturationLower94() {
		return oxygenSaturationLower94;
	}

	public void setOxygenSaturationLower94(SymptomState oxygenSaturationLower94) {
		this.oxygenSaturationLower94 = oxygenSaturationLower94;
	}

	public SymptomState getFeverishFeeling() {
		return feverishFeeling;
	}

	public void setFeverishFeeling(SymptomState feverishFeeling) {
		this.feverishFeeling = feverishFeeling;
	}

	public SymptomState getWeakness() {
		return weakness;
	}

	public void setWeakness(SymptomState weakness) {
		this.weakness = weakness;
	}

	public SymptomState getFatigue() {
		return fatigue;
	}

	public void setFatigue(SymptomState fatigue) {
		this.fatigue = fatigue;
	}

	public SymptomState getCoughWithoutSputum() {
		return coughWithoutSputum;
	}

	public void setCoughWithoutSputum(SymptomState coughWithoutSputum) {
		this.coughWithoutSputum = coughWithoutSputum;
	}

	public SymptomState getBreathlessness() {
		return breathlessness;
	}

	public void setBreathlessness(SymptomState breathlessness) {
		this.breathlessness = breathlessness;
	}

	public SymptomState getChestPressure() {
		return chestPressure;
	}

	public void setChestPressure(SymptomState chestPressure) {
		this.chestPressure = chestPressure;
	}

	public SymptomState getBlueLips() {
		return blueLips;
	}

	public void setBlueLips(SymptomState blueLips) {
		this.blueLips = blueLips;
	}

	public SymptomState getBloodCirculationProblems() {
		return bloodCirculationProblems;
	}

	public void setBloodCirculationProblems(SymptomState bloodCirculationProblems) {
		this.bloodCirculationProblems = bloodCirculationProblems;
	}

	public SymptomState getPalpitations() {
		return palpitations;
	}

	public void setPalpitations(SymptomState palpitations) {
		this.palpitations = palpitations;
	}

	public SymptomState getDizzinessStandingUp() {
		return dizzinessStandingUp;
	}

	public void setDizzinessStandingUp(SymptomState dizzinessStandingUp) {
		this.dizzinessStandingUp = dizzinessStandingUp;
	}

	public SymptomState getHighOrLowBloodPressure() {
		return highOrLowBloodPressure;
	}

	public void setHighOrLowBloodPressure(SymptomState highOrLowBloodPressure) {
		this.highOrLowBloodPressure = highOrLowBloodPressure;
	}

	public SymptomState getUrinaryRetention() {
		return urinaryRetention;
	}

	public void setUrinaryRetention(SymptomState urinaryRetention) {
		this.urinaryRetention = urinaryRetention;
	}

	public SymptomState getShivering() {
		return shivering;
	}

	public void setShivering(SymptomState shivering) {
		this.shivering = shivering;
	}

	public ClinicalPresentationStatus getClinicalPresentationStatus() {
		return clinicalPresentationStatus;
	}

	public void setClinicalPresentationStatus(ClinicalPresentationStatus clinicalPresentationStatus) {
		this.clinicalPresentationStatus = clinicalPresentationStatus;
	}

    public SymptomState getBloating() {
        return bloating;
    }

    public void setBloating(SymptomState bloating) {
        this.bloating = bloating;
    }

    public SymptomState getOvernightStayRequired() {
        return overnightStayRequired;
    }

    public void setOvernightStayRequired(SymptomState overnightStayRequired) {
        this.overnightStayRequired = overnightStayRequired;
    }

    public Integer getDurationOfSymptoms() {
        return durationOfSymptoms;
    }

    public void setDurationOfSymptoms(Integer durationOfSymptoms) {
        this.durationOfSymptoms = durationOfSymptoms;
    }

    public SymptomState getSymptomCurrentStatus() {
        return symptomCurrentStatus;
    }

    public void setSymptomCurrentStatus(SymptomState symptomCurrentStatus) {
        this.symptomCurrentStatus = symptomCurrentStatus;
    }

    public SymptomState getReoccurrence() {
        return reoccurrence;
    }

    public void setReoccurrence(SymptomState reoccurrence) {
        this.reoccurrence = reoccurrence;
    }

    public Float getWeightLossAmount() {
        return weightLossAmount;
    }

    public void setWeightLossAmount(Float weightLossAmount) {
        this.weightLossAmount = weightLossAmount;
    }

    public SymptomState getWeightLoss() {
        return weightLoss;
    }

    public void setWeightLoss(SymptomState weightLoss) {
        this.weightLoss = weightLoss;
    }

    public SymptomState getEggyBurps() {
        return eggyBurps;
    }

    public void setEggyBurps(SymptomState eggyBurps) {
        this.eggyBurps = eggyBurps;
    }

    // #13399 - deprecated, replaced by encephalitis
    @Deprecated
    public SymptomState getAcuteEncephalitis() {
        return acuteEncephalitis;
    }

    @Deprecated
    public void setAcuteEncephalitis(SymptomState acuteEncephalitis) {
        this.acuteEncephalitis = acuteEncephalitis;
    }

    public SymptomState getEncephalitis() {
        return encephalitis;
    }

    public void setEncephalitis(SymptomState encephalitis) {
        this.encephalitis = encephalitis;
    }

    public Float getTimeOffWorkDays() {
        return timeOffWorkDays;
    }

    public void setTimeOffWorkDays(Float timeOffWorkDays) {
        this.timeOffWorkDays = timeOffWorkDays;
    }

    public YesNoUnknown getParentTimeOffWork() {
        return parentTimeOffWork;
    }

    public void setParentTimeOffWork(YesNoUnknown parentTimeOffWork) {
        this.parentTimeOffWork = parentTimeOffWork;
    }

    public SymptomState getRespiratoryFatigue() {
        return respiratoryFatigue;
    }

    public void setRespiratoryFatigue(SymptomState respiratoryFatigue) {
        this.respiratoryFatigue = respiratoryFatigue;
    }

    public SymptomState getParadoxicalBreathing() {
        return paradoxicalBreathing;
    }

    public void setParadoxicalBreathing(SymptomState paradoxicalBreathing) {
        this.paradoxicalBreathing = paradoxicalBreathing;
    }

    public SymptomState getDifficultyBreathingDuringMeals() {
        return difficultyBreathingDuringMeals;
    }

    public void setDifficultyBreathingDuringMeals(SymptomState difficultyBreathingDuringMeals) {
        this.difficultyBreathingDuringMeals = difficultyBreathingDuringMeals;
    }

    public void setNocturnalCough(SymptomState nocturnalCough) {
        this.nocturnalCough = nocturnalCough;
    }

    public Date getSkinRashOnsetDate() {
        return skinRashOnsetDate;
    }

    public void setSkinRashOnsetDate(Date skinRashOnsetDate) {
        this.skinRashOnsetDate = skinRashOnsetDate;
    }

    public SymptomState getUnknownSymptom() {
        return unknownSymptom;
    }

    public void setUnknownSymptom(SymptomState unknownSymptom) {
        this.unknownSymptom = unknownSymptom;
    }

	@Enumerated(EnumType.STRING)
	private SymptomState acuteBleeding;

	public SymptomState getAcuteBleeding() {
		return acuteBleeding;
	}

	public void setAcuteBleeding(SymptomState acuteBleeding) {
		this.acuteBleeding = acuteBleeding;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState acuteKidneyFailure;

	public SymptomState getAcuteKidneyFailure() {
		return acuteKidneyFailure;
	}

	public void setAcuteKidneyFailure(SymptomState acuteKidneyFailure) {
		this.acuteKidneyFailure = acuteKidneyFailure;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState acuteSalpingitis;

	public SymptomState getAcuteSalpingitis() {
		return acuteSalpingitis;
	}

	public void setAcuteSalpingitis(SymptomState acuteSalpingitis) {
		this.acuteSalpingitis = acuteSalpingitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState alteredLevelOfConsciousness;

	public SymptomState getAlteredLevelOfConsciousness() {
		return alteredLevelOfConsciousness;
	}

	public void setAlteredLevelOfConsciousness(SymptomState alteredLevelOfConsciousness) {
		this.alteredLevelOfConsciousness = alteredLevelOfConsciousness;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState anemia;

	public SymptomState getAnemia() {
		return anemia;
	}

	public void setAnemia(SymptomState anemia) {
		this.anemia = anemia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState bloodyDiarrhea;

	public SymptomState getBloodyDiarrhea() {
		return bloodyDiarrhea;
	}

	public void setBloodyDiarrhea(SymptomState bloodyDiarrhea) {
		this.bloodyDiarrhea = bloodyDiarrhea;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState bonyAbnormalities;

	public SymptomState getBonyAbnormalities() {
		return bonyAbnormalities;
	}

	public void setBonyAbnormalities(SymptomState bonyAbnormalities) {
		this.bonyAbnormalities = bonyAbnormalities;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState bronchitis;

	public SymptomState getBronchitis() {
		return bronchitis;
	}

	public void setBronchitis(SymptomState bronchitis) {
		this.bronchitis = bronchitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState cardiacDisorder;

	public SymptomState getCardiacDisorder() {
		return cardiacDisorder;
	}

	public void setCardiacDisorder(SymptomState cardiacDisorder) {
		this.cardiacDisorder = cardiacDisorder;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState centralNervousSystemDamage;

	public SymptomState getCentralNervousSystemDamage() {
		return centralNervousSystemDamage;
	}

	public void setCentralNervousSystemDamage(SymptomState centralNervousSystemDamage) {
		this.centralNervousSystemDamage = centralNervousSystemDamage;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState cerebralMalaria;

	public SymptomState getCerebralMalaria() {
		return cerebralMalaria;
	}

	public void setCerebralMalaria(SymptomState cerebralMalaria) {
		this.cerebralMalaria = cerebralMalaria;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState cervicitis;

	public SymptomState getCervicitis() {
		return cervicitis;
	}

	public void setCervicitis(SymptomState cervicitis) {
		this.cervicitis = cervicitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState chancre;

	public SymptomState getChancre() {
		return chancre;
	}

	public void setChancre(SymptomState chancre) {
		this.chancre = chancre;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState clammySkin;

	public SymptomState getClammySkin() {
		return clammySkin;
	}

	public void setClammySkin(SymptomState clammySkin) {
		this.clammySkin = clammySkin;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown clinicalCriteriaMet;

	public YesNoUnknown getClinicalCriteriaMet() {
		return clinicalCriteriaMet;
	}

	public void setClinicalCriteriaMet(YesNoUnknown clinicalCriteriaMet) {
		this.clinicalCriteriaMet = clinicalCriteriaMet;
	}

	@Enumerated(EnumType.STRING)
	private ClinicalManifestation clinicalManifestation;

	public ClinicalManifestation getClinicalManifestation() {
		return clinicalManifestation;
	}

	public void setClinicalManifestation(ClinicalManifestation clinicalManifestation) {
		this.clinicalManifestation = clinicalManifestation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String clinicalManifestationText;

	public String getClinicalManifestationText() {
		return clinicalManifestationText;
	}

	public void setClinicalManifestationText(String clinicalManifestationText) {
		this.clinicalManifestationText = clinicalManifestationText;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState coldSkin;

	public SymptomState getColdSkin() {
		return coldSkin;
	}

	public void setColdSkin(SymptomState coldSkin) {
		this.coldSkin = coldSkin;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiChlamydia;

	public SymptomState getConcurrentStiChlamydia() {
		return concurrentStiChlamydia;
	}

	public void setConcurrentStiChlamydia(SymptomState concurrentStiChlamydia) {
		this.concurrentStiChlamydia = concurrentStiChlamydia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiGenitalHerpes;

	public SymptomState getConcurrentStiGenitalHerpes() {
		return concurrentStiGenitalHerpes;
	}

	public void setConcurrentStiGenitalHerpes(SymptomState concurrentStiGenitalHerpes) {
		this.concurrentStiGenitalHerpes = concurrentStiGenitalHerpes;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiGenitalWarts;

	public SymptomState getConcurrentStiGenitalWarts() {
		return concurrentStiGenitalWarts;
	}

	public void setConcurrentStiGenitalWarts(SymptomState concurrentStiGenitalWarts) {
		this.concurrentStiGenitalWarts = concurrentStiGenitalWarts;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiInfectiousSyphilis;

	public SymptomState getConcurrentStiInfectiousSyphilis() {
		return concurrentStiInfectiousSyphilis;
	}

	public void setConcurrentStiInfectiousSyphilis(SymptomState concurrentStiInfectiousSyphilis) {
		this.concurrentStiInfectiousSyphilis = concurrentStiInfectiousSyphilis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiLgv;

	public SymptomState getConcurrentStiLgv() {
		return concurrentStiLgv;
	}

	public void setConcurrentStiLgv(SymptomState concurrentStiLgv) {
		this.concurrentStiLgv = concurrentStiLgv;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiMycoplasmaGenitalium;

	public SymptomState getConcurrentStiMycoplasmaGenitalium() {
		return concurrentStiMycoplasmaGenitalium;
	}

	public void setConcurrentStiMycoplasmaGenitalium(SymptomState concurrentStiMycoplasmaGenitalium) {
		this.concurrentStiMycoplasmaGenitalium = concurrentStiMycoplasmaGenitalium;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiOther;

	public SymptomState getConcurrentStiOther() {
		return concurrentStiOther;
	}

	public void setConcurrentStiOther(SymptomState concurrentStiOther) {
		this.concurrentStiOther = concurrentStiOther;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String concurrentStiOtherText;

	public String getConcurrentStiOtherText() {
		return concurrentStiOtherText;
	}

	public void setConcurrentStiOtherText(String concurrentStiOtherText) {
		this.concurrentStiOtherText = concurrentStiOtherText;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiTrichomonasVaginalis;

	public SymptomState getConcurrentStiTrichomonasVaginalis() {
		return concurrentStiTrichomonasVaginalis;
	}

	public void setConcurrentStiTrichomonasVaginalis(SymptomState concurrentStiTrichomonasVaginalis) {
		this.concurrentStiTrichomonasVaginalis = concurrentStiTrichomonasVaginalis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState concurrentStiUnknown;

	public SymptomState getConcurrentStiUnknown() {
		return concurrentStiUnknown;
	}

	public void setConcurrentStiUnknown(SymptomState concurrentStiUnknown) {
		this.concurrentStiUnknown = concurrentStiUnknown;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState condylomaLata;

	public SymptomState getCondylomaLata() {
		return condylomaLata;
	}

	public void setCondylomaLata(SymptomState condylomaLata) {
		this.condylomaLata = condylomaLata;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState condylomaVenereum;

	public SymptomState getCondylomaVenereum() {
		return condylomaVenereum;
	}

	public void setCondylomaVenereum(SymptomState condylomaVenereum) {
		this.condylomaVenereum = condylomaVenereum;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState confusion;

	public SymptomState getConfusion() {
		return confusion;
	}

	public void setConfusion(SymptomState confusion) {
		this.confusion = confusion;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState conjunctivalPresentation;

	public SymptomState getConjunctivalPresentation() {
		return conjunctivalPresentation;
	}

	public void setConjunctivalPresentation(SymptomState conjunctivalPresentation) {
		this.conjunctivalPresentation = conjunctivalPresentation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState constipation;

	public SymptomState getConstipation() {
		return constipation;
	}

	public void setConstipation(SymptomState constipation) {
		this.constipation = constipation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState cutaneousPresentation;

	public SymptomState getCutaneousPresentation() {
		return cutaneousPresentation;
	}

	public void setCutaneousPresentation(SymptomState cutaneousPresentation) {
		this.cutaneousPresentation = cutaneousPresentation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState disseminatedIntraVascularCoagulation;

	public SymptomState getDisseminatedIntraVascularCoagulation() {
		return disseminatedIntraVascularCoagulation;
	}

	public void setDisseminatedIntraVascularCoagulation(SymptomState disseminatedIntraVascularCoagulation) {
		this.disseminatedIntraVascularCoagulation = disseminatedIntraVascularCoagulation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState dysuria;

	public SymptomState getDysuria() {
		return dysuria;
	}

	public void setDysuria(SymptomState dysuria) {
		this.dysuria = dysuria;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState epididymitis;

	public SymptomState getEpididymitis() {
		return epididymitis;
	}

	public void setEpididymitis(SymptomState epididymitis) {
		this.epididymitis = epididymitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState erythemaNodosum;

	public SymptomState getErythemaNodosum() {
		return erythemaNodosum;
	}

	public void setErythemaNodosum(SymptomState erythemaNodosum) {
		this.erythemaNodosum = erythemaNodosum;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState eyeIrritation;

	public SymptomState getEyeIrritation() {
		return eyeIrritation;
	}

	public void setEyeIrritation(SymptomState eyeIrritation) {
		this.eyeIrritation = eyeIrritation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState fatalRisk;

	public SymptomState getFatalRisk() {
		return fatalRisk;
	}

	public void setFatalRisk(SymptomState fatalRisk) {
		this.fatalRisk = fatalRisk;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState generalizedLymphadenopathy;

	public SymptomState getGeneralizedLymphadenopathy() {
		return generalizedLymphadenopathy;
	}

	public void setGeneralizedLymphadenopathy(SymptomState generalizedLymphadenopathy) {
		this.generalizedLymphadenopathy = generalizedLymphadenopathy;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState genitalPresentation;

	public SymptomState getGenitalPresentation() {
		return genitalPresentation;
	}

	public void setGenitalPresentation(SymptomState genitalPresentation) {
		this.genitalPresentation = genitalPresentation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteAnorectal;

	public SymptomState getGonococcalInfectionSiteAnorectal() {
		return gonococcalInfectionSiteAnorectal;
	}

	public void setGonococcalInfectionSiteAnorectal(SymptomState gonococcalInfectionSiteAnorectal) {
		this.gonococcalInfectionSiteAnorectal = gonococcalInfectionSiteAnorectal;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteBlood;

	public SymptomState getGonococcalInfectionSiteBlood() {
		return gonococcalInfectionSiteBlood;
	}

	public void setGonococcalInfectionSiteBlood(SymptomState gonococcalInfectionSiteBlood) {
		this.gonococcalInfectionSiteBlood = gonococcalInfectionSiteBlood;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteCerebrospinalFluid;

	public SymptomState getGonococcalInfectionSiteCerebrospinalFluid() {
		return gonococcalInfectionSiteCerebrospinalFluid;
	}

	public void setGonococcalInfectionSiteCerebrospinalFluid(SymptomState gonococcalInfectionSiteCerebrospinalFluid) {
		this.gonococcalInfectionSiteCerebrospinalFluid = gonococcalInfectionSiteCerebrospinalFluid;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteEye;

	public SymptomState getGonococcalInfectionSiteEye() {
		return gonococcalInfectionSiteEye;
	}

	public void setGonococcalInfectionSiteEye(SymptomState gonococcalInfectionSiteEye) {
		this.gonococcalInfectionSiteEye = gonococcalInfectionSiteEye;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteGenital;

	public SymptomState getGonococcalInfectionSiteGenital() {
		return gonococcalInfectionSiteGenital;
	}

	public void setGonococcalInfectionSiteGenital(SymptomState gonococcalInfectionSiteGenital) {
		this.gonococcalInfectionSiteGenital = gonococcalInfectionSiteGenital;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteJointFluid;

	public SymptomState getGonococcalInfectionSiteJointFluid() {
		return gonococcalInfectionSiteJointFluid;
	}

	public void setGonococcalInfectionSiteJointFluid(SymptomState gonococcalInfectionSiteJointFluid) {
		this.gonococcalInfectionSiteJointFluid = gonococcalInfectionSiteJointFluid;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteOther;

	public SymptomState getGonococcalInfectionSiteOther() {
		return gonococcalInfectionSiteOther;
	}

	public void setGonococcalInfectionSiteOther(SymptomState gonococcalInfectionSiteOther) {
		this.gonococcalInfectionSiteOther = gonococcalInfectionSiteOther;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String gonococcalInfectionSiteOtherText;

	public String getGonococcalInfectionSiteOtherText() {
		return gonococcalInfectionSiteOtherText;
	}

	public void setGonococcalInfectionSiteOtherText(String gonococcalInfectionSiteOtherText) {
		this.gonococcalInfectionSiteOtherText = gonococcalInfectionSiteOtherText;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSitePharyngeal;

	public SymptomState getGonococcalInfectionSitePharyngeal() {
		return gonococcalInfectionSitePharyngeal;
	}

	public void setGonococcalInfectionSitePharyngeal(SymptomState gonococcalInfectionSitePharyngeal) {
		this.gonococcalInfectionSitePharyngeal = gonococcalInfectionSitePharyngeal;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState gonococcalInfectionSiteUnknown;

	public SymptomState getGonococcalInfectionSiteUnknown() {
		return gonococcalInfectionSiteUnknown;
	}

	public void setGonococcalInfectionSiteUnknown(SymptomState gonococcalInfectionSiteUnknown) {
		this.gonococcalInfectionSiteUnknown = gonococcalInfectionSiteUnknown;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState greggsTriad;

	public SymptomState getGreggsTriad() {
		return greggsTriad;
	}

	public void setGreggsTriad(SymptomState greggsTriad) {
		this.greggsTriad = greggsTriad;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState guillainBarreSyndrome;

	public SymptomState getGuillainBarreSyndrome() {
		return guillainBarreSyndrome;
	}

	public void setGuillainBarreSyndrome(SymptomState guillainBarreSyndrome) {
		this.guillainBarreSyndrome = guillainBarreSyndrome;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState haemolyticUremicSyndrome;

	public SymptomState getHaemolyticUremicSyndrome() {
		return haemolyticUremicSyndrome;
	}

	public void setHaemolyticUremicSyndrome(SymptomState haemolyticUremicSyndrome) {
		this.haemolyticUremicSyndrome = haemolyticUremicSyndrome;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState hepatitis;

	public SymptomState getHepatitis() {
		return hepatitis;
	}

	public void setHepatitis(SymptomState hepatitis) {
		this.hepatitis = hepatitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState hepatosplenomegaly;

	public SymptomState getHepatosplenomegaly() {
		return hepatosplenomegaly;
	}

	public void setHepatosplenomegaly(SymptomState hepatosplenomegaly) {
		this.hepatosplenomegaly = hepatosplenomegaly;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState lethargy;

	public SymptomState getLethargy() {
		return lethargy;
	}

	public void setLethargy(SymptomState lethargy) {
		this.lethargy = lethargy;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState lowBirthWeight;

	public SymptomState getLowBirthWeight() {
		return lowBirthWeight;
	}

	public void setLowBirthWeight(SymptomState lowBirthWeight) {
		this.lowBirthWeight = lowBirthWeight;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState lowGradeFever;

	public SymptomState getLowGradeFever() {
		return lowGradeFever;
	}

	public void setLowGradeFever(SymptomState lowGradeFever) {
		this.lowGradeFever = lowGradeFever;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathyRetroauricular;

	public SymptomState getLymphadenopathyRetroauricular() {
		return lymphadenopathyRetroauricular;
	}

	public void setLymphadenopathyRetroauricular(SymptomState lymphadenopathyRetroauricular) {
		this.lymphadenopathyRetroauricular = lymphadenopathyRetroauricular;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState lymphadenopathySuboccipital;

	public SymptomState getLymphadenopathySuboccipital() {
		return lymphadenopathySuboccipital;
	}

	public void setLymphadenopathySuboccipital(SymptomState lymphadenopathySuboccipital) {
		this.lymphadenopathySuboccipital = lymphadenopathySuboccipital;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState maculopapularRash;

	public SymptomState getMaculopapularRash() {
		return maculopapularRash;
	}

	public void setMaculopapularRash(SymptomState maculopapularRash) {
		this.maculopapularRash = maculopapularRash;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState malnutrition;

	public SymptomState getMalnutrition() {
		return malnutrition;
	}

	public void setMalnutrition(SymptomState malnutrition) {
		this.malnutrition = malnutrition;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState metabolicAcidosis;

	public SymptomState getMetabolicAcidosis() {
		return metabolicAcidosis;
	}

	public void setMetabolicAcidosis(SymptomState metabolicAcidosis) {
		this.metabolicAcidosis = metabolicAcidosis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState mucocutaneousLesion;

	public SymptomState getMucocutaneousLesion() {
		return mucocutaneousLesion;
	}

	public void setMucocutaneousLesion(SymptomState mucocutaneousLesion) {
		this.mucocutaneousLesion = mucocutaneousLesion;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState mucousPatches;

	public SymptomState getMucousPatches() {
		return mucousPatches;
	}

	public void setMucousPatches(SymptomState mucousPatches) {
		this.mucousPatches = mucousPatches;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState myocarditis;

	public SymptomState getMyocarditis() {
		return myocarditis;
	}

	public void setMyocarditis(SymptomState myocarditis) {
		this.myocarditis = myocarditis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState nasalDischargeClearToBloody;

	public SymptomState getNasalDischargeClearToBloody() {
		return nasalDischargeClearToBloody;
	}

	public void setNasalDischargeClearToBloody(SymptomState nasalDischargeClearToBloody) {
		this.nasalDischargeClearToBloody = nasalDischargeClearToBloody;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState necrotizingEnterocolitis;

	public SymptomState getNecrotizingEnterocolitis() {
		return necrotizingEnterocolitis;
	}

	public void setNecrotizingEnterocolitis(SymptomState necrotizingEnterocolitis) {
		this.necrotizingEnterocolitis = necrotizingEnterocolitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState nephroticSyndrome;

	public SymptomState getNephroticSyndrome() {
		return nephroticSyndrome;
	}

	public void setNephroticSyndrome(SymptomState nephroticSyndrome) {
		this.nephroticSyndrome = nephroticSyndrome;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState neurologicalAndCardiacDisorder;

	public SymptomState getNeurologicalAndCardiacDisorder() {
		return neurologicalAndCardiacDisorder;
	}

	public void setNeurologicalAndCardiacDisorder(SymptomState neurologicalAndCardiacDisorder) {
		this.neurologicalAndCardiacDisorder = neurologicalAndCardiacDisorder;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState neurologicalComplicationDiagnosis;

	public SymptomState getNeurologicalComplicationDiagnosis() {
		return neurologicalComplicationDiagnosis;
	}

	public void setNeurologicalComplicationDiagnosis(SymptomState neurologicalComplicationDiagnosis) {
		this.neurologicalComplicationDiagnosis = neurologicalComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState neurologicalComplications;

	public SymptomState getNeurologicalComplications() {
		return neurologicalComplications;
	}

	public void setNeurologicalComplications(SymptomState neurologicalComplications) {
		this.neurologicalComplications = neurologicalComplications;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState neurologicalManifestations;

	public SymptomState getNeurologicalManifestations() {
		return neurologicalManifestations;
	}

	public void setNeurologicalManifestations(SymptomState neurologicalManifestations) {
		this.neurologicalManifestations = neurologicalManifestations;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState newbornConjunctivitis;

	public SymptomState getNewbornConjunctivitis() {
		return newbornConjunctivitis;
	}

	public void setNewbornConjunctivitis(SymptomState newbornConjunctivitis) {
		this.newbornConjunctivitis = newbornConjunctivitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState noComplicationDiagnosis;

	public SymptomState getNoComplicationDiagnosis() {
		return noComplicationDiagnosis;
	}

	public void setNoComplicationDiagnosis(SymptomState noComplicationDiagnosis) {
		this.noComplicationDiagnosis = noComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown noComplications;

	public YesNoUnknown getNoComplications() {
		return noComplications;
	}

	public void setNoComplications(YesNoUnknown noComplications) {
		this.noComplications = noComplications;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState noConcurrentSti;

	public SymptomState getNoConcurrentSti() {
		return noConcurrentSti;
	}

	public void setNoConcurrentSti(SymptomState noConcurrentSti) {
		this.noConcurrentSti = noConcurrentSti;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState ocularManifestations;

	public SymptomState getOcularManifestations() {
		return ocularManifestations;
	}

	public void setOcularManifestations(SymptomState ocularManifestations) {
		this.ocularManifestations = ocularManifestations;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState orchitis;

	public SymptomState getOrchitis() {
		return orchitis;
	}

	public void setOrchitis(SymptomState orchitis) {
		this.orchitis = orchitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState otherClinicalCriteria;

	public SymptomState getOtherClinicalCriteria() {
		return otherClinicalCriteria;
	}

	public void setOtherClinicalCriteria(SymptomState otherClinicalCriteria) {
		this.otherClinicalCriteria = otherClinicalCriteria;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherClinicalCriteriaText;

	public String getOtherClinicalCriteriaText() {
		return otherClinicalCriteriaText;
	}

	public void setOtherClinicalCriteriaText(String otherClinicalCriteriaText) {
		this.otherClinicalCriteriaText = otherClinicalCriteriaText;
	}

	public String getOtherClinicalPresentationText() {
		return otherClinicalPresentationText;
	}

	public void setOtherClinicalPresentationText(String otherClinicalPresentationText) {
		this.otherClinicalPresentationText = otherClinicalPresentationText;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState otherComplicationDiagnosis;

	public SymptomState getOtherComplicationDiagnosis() {
		return otherComplicationDiagnosis;
	}

	public void setOtherComplicationDiagnosis(SymptomState otherComplicationDiagnosis) {
		this.otherComplicationDiagnosis = otherComplicationDiagnosis;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherComplicationDiagnosisText;

	public String getOtherComplicationDiagnosisText() {
		return otherComplicationDiagnosisText;
	}

	public void setOtherComplicationDiagnosisText(String otherComplicationDiagnosisText) {
		this.otherComplicationDiagnosisText = otherComplicationDiagnosisText;
	}

	/**
	 * Replaced by otherClinicalPresentation.
	 * 
	 * @deprecated replaced by otherClinicalPresentation
	 */
	@Deprecated(forRemoval = true)
	@Enumerated(EnumType.STRING)
	private YesNoUnknown otherGeneralSymptoms;

	public YesNoUnknown getOtherGeneralSymptoms() {
		return otherGeneralSymptoms;
	}

	public void setOtherGeneralSymptoms(YesNoUnknown otherGeneralSymptoms) {
		this.otherGeneralSymptoms = otherGeneralSymptoms;
	}

	/**
	 * Replaced by otherClinicalPresentationText.
	 * 
	 * @deprecated replaced by otherClinicalPresentationText
	 */
	@Deprecated(forRemoval = true)
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherGeneralSymptomsText;

	public String getOtherGeneralSymptomsText() {
		return otherGeneralSymptomsText;
	}

	public void setOtherGeneralSymptomsText(String otherGeneralSymptomsText) {
		this.otherGeneralSymptomsText = otherGeneralSymptomsText;
	}

	public String getOtherMajorSiteDetails() {
		return otherMajorSiteDetails;
	}

	public void setOtherMajorSiteDetails(String otherMajorSiteDetails) {
		this.otherMajorSiteDetails = otherMajorSiteDetails;
	}

	public String getOtherMinorSiteDetails() {
		return otherMinorSiteDetails;
	}

	public void setOtherMinorSiteDetails(String otherMinorSiteDetails) {
		this.otherMinorSiteDetails = otherMinorSiteDetails;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown otherNeurologicalSymptoms;

	public YesNoUnknown getOtherNeurologicalSymptoms() {
		return otherNeurologicalSymptoms;
	}

	public void setOtherNeurologicalSymptoms(YesNoUnknown otherNeurologicalSymptoms) {
		this.otherNeurologicalSymptoms = otherNeurologicalSymptoms;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String otherNeurologicalSymptomsText;

	public String getOtherNeurologicalSymptomsText() {
		return otherNeurologicalSymptomsText;
	}

	public void setOtherNeurologicalSymptomsText(String otherNeurologicalSymptomsText) {
		this.otherNeurologicalSymptomsText = otherNeurologicalSymptomsText;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState pancreatitis;

	public SymptomState getPancreatitis() {
		return pancreatitis;
	}

	public void setPancreatitis(SymptomState pancreatitis) {
		this.pancreatitis = pancreatitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState patchyAlopecia;

	public SymptomState getPatchyAlopecia() {
		return patchyAlopecia;
	}

	public void setPatchyAlopecia(SymptomState patchyAlopecia) {
		this.patchyAlopecia = patchyAlopecia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState pelvicInflammatoryDisease;

	public SymptomState getPelvicInflammatoryDisease() {
		return pelvicInflammatoryDisease;
	}

	public void setPelvicInflammatoryDisease(SymptomState pelvicInflammatoryDisease) {
		this.pelvicInflammatoryDisease = pelvicInflammatoryDisease;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState pericarditis;

	public SymptomState getPericarditis() {
		return pericarditis;
	}

	public void setPericarditis(SymptomState pericarditis) {
		this.pericarditis = pericarditis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState persistentVomiting;

	public SymptomState getPersistentVomiting() {
		return persistentVomiting;
	}

	public void setPersistentVomiting(SymptomState persistentVomiting) {
		this.persistentVomiting = persistentVomiting;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState plasmaLeakageSign;

	public SymptomState getPlasmaLeakageSign() {
		return plasmaLeakageSign;
	}

	public void setPlasmaLeakageSign(SymptomState plasmaLeakageSign) {
		this.plasmaLeakageSign = plasmaLeakageSign;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState polydipsia;

	public SymptomState getPolydipsia() {
		return polydipsia;
	}

	public void setPolydipsia(SymptomState polydipsia) {
		this.polydipsia = polydipsia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState proctitis;

	public SymptomState getProctitis() {
		return proctitis;
	}

	public void setProctitis(SymptomState proctitis) {
		this.proctitis = proctitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState pseudoAppendicularSyndrome;

	public SymptomState getPseudoAppendicularSyndrome() {
		return pseudoAppendicularSyndrome;
	}

	public void setPseudoAppendicularSyndrome(SymptomState pseudoAppendicularSyndrome) {
		this.pseudoAppendicularSyndrome = pseudoAppendicularSyndrome;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState pseudoparalysis;

	public SymptomState getPseudoparalysis() {
		return pseudoparalysis;
	}

	public void setPseudoparalysis(SymptomState pseudoparalysis) {
		this.pseudoparalysis = pseudoparalysis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState reactiveArthritis;

	public SymptomState getReactiveArthritis() {
		return reactiveArthritis;
	}

	public void setReactiveArthritis(SymptomState reactiveArthritis) {
		this.reactiveArthritis = reactiveArthritis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState refractoryRhinitis;

	public SymptomState getRefractoryRhinitis() {
		return refractoryRhinitis;
	}

	public void setRefractoryRhinitis(SymptomState refractoryRhinitis) {
		this.refractoryRhinitis = refractoryRhinitis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState respiratoryAndCutaneousPresentation;

	public SymptomState getRespiratoryAndCutaneousPresentation() {
		return respiratoryAndCutaneousPresentation;
	}

	public void setRespiratoryAndCutaneousPresentation(SymptomState respiratoryAndCutaneousPresentation) {
		this.respiratoryAndCutaneousPresentation = respiratoryAndCutaneousPresentation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState respiratoryWithMembrane;

	public SymptomState getRespiratoryWithMembrane() {
		return respiratoryWithMembrane;
	}

	public void setRespiratoryWithMembrane(SymptomState respiratoryWithMembrane) {
		this.respiratoryWithMembrane = respiratoryWithMembrane;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState respiratoryWithoutMembrane;

	public SymptomState getRespiratoryWithoutMembrane() {
		return respiratoryWithoutMembrane;
	}

	public void setRespiratoryWithoutMembrane(SymptomState respiratoryWithoutMembrane) {
		this.respiratoryWithoutMembrane = respiratoryWithoutMembrane;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState restlessness;

	public SymptomState getRestlessness() {
		return restlessness;
	}

	public void setRestlessness(SymptomState restlessness) {
		this.restlessness = restlessness;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState rubellaArthritis;

	public SymptomState getRubellaArthritis() {
		return rubellaArthritis;
	}

	public void setRubellaArthritis(SymptomState rubellaArthritis) {
		this.rubellaArthritis = rubellaArthritis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState salivarySwelling;

	public SymptomState getSalivarySwelling() {
		return salivarySwelling;
	}

	public void setSalivarySwelling(SymptomState salivarySwelling) {
		this.salivarySwelling = salivarySwelling;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState scantHemorrhage;

	public SymptomState getScantHemorrhage() {
		return scantHemorrhage;
	}

	public void setScantHemorrhage(SymptomState scantHemorrhage) {
		this.scantHemorrhage = scantHemorrhage;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState severeAnemia;

	public SymptomState getSevereAnemia() {
		return severeAnemia;
	}

	public void setSevereAnemia(SymptomState severeAnemia) {
		this.severeAnemia = severeAnemia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState severeOrganImpairment;

	public SymptomState getSevereOrganImpairment() {
		return severeOrganImpairment;
	}

	public void setSevereOrganImpairment(SymptomState severeOrganImpairment) {
		this.severeOrganImpairment = severeOrganImpairment;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState stillbornInfant;

	public SymptomState getStillbornInfant() {
		return stillbornInfant;
	}

	public void setStillbornInfant(SymptomState stillbornInfant) {
		this.stillbornInfant = stillbornInfant;
	}

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date symptomEndDate;

	public Date getSymptomEndDate() {
		return symptomEndDate;
	}

	public void setSymptomEndDate(Date symptomEndDate) {
		this.symptomEndDate = symptomEndDate;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState syndromicFlu;

	public SymptomState getSyndromicFlu() {
		return syndromicFlu;
	}

	public void setSyndromicFlu(SymptomState syndromicFlu) {
		this.syndromicFlu = syndromicFlu;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String syphilisInfectionSiteOther;

	public String getSyphilisInfectionSiteOther() {
		return syphilisInfectionSiteOther;
	}

	public void setSyphilisInfectionSiteOther(String syphilisInfectionSiteOther) {
		this.syphilisInfectionSiteOther = syphilisInfectionSiteOther;
	}

	@Column(columnDefinition = "text")
	private String syphilisInfectionSitesJson;
	@Transient
	private Set<SyphilisInfectionSite> syphilisInfectionSites;

	public String getSyphilisInfectionSitesJson() {
		return syphilisInfectionSitesJson;
	}

	public void setSyphilisInfectionSitesJson(String syphilisInfectionSitesJson) {
		this.syphilisInfectionSitesJson = syphilisInfectionSitesJson;
		this.syphilisInfectionSites = null;
	}

	@Transient // Needed for merge logic
	public Set<SyphilisInfectionSite> getSyphilisInfectionSites() {
		if (syphilisInfectionSites == null && syphilisInfectionSitesJson != null) {
			Type type = new TypeToken<Set<SyphilisInfectionSite>>() {
			}.getType();
			syphilisInfectionSites = new Gson().fromJson(syphilisInfectionSitesJson, type);
		}
		return syphilisInfectionSites == null ? null : Collections.unmodifiableSet(syphilisInfectionSites);
	}

	public void setSyphilisInfectionSites(Set<SyphilisInfectionSite> syphilisInfectionSites) {
		if (syphilisInfectionSites == null) {
			this.syphilisInfectionSites = null;
			this.syphilisInfectionSitesJson = null;
		} else {
			this.syphilisInfectionSites = new HashSet<>(syphilisInfectionSites);
			this.syphilisInfectionSitesJson = new Gson().toJson(syphilisInfectionSites.stream().map(SyphilisInfectionSite::name).sorted().collect(Collectors.toList()));
		}
	}

	@Enumerated(EnumType.STRING)
	private SyphilisInfectiousness syphilisInfectiousness;

	public SyphilisInfectiousness getSyphilisInfectiousness() {
		return syphilisInfectiousness;
	}

	public void setSyphilisInfectiousness(SyphilisInfectiousness syphilisInfectiousness) {
		this.syphilisInfectiousness = syphilisInfectiousness;
	}

	@Enumerated(EnumType.STRING)
	private SyphilisStage syphilisStage;

	public SyphilisStage getSyphilisStage() {
		return syphilisStage;
	}

	public void setSyphilisStage(SyphilisStage syphilisStage) {
		this.syphilisStage = syphilisStage;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState tenesmus;

	public SymptomState getTenesmus() {
		return tenesmus;
	}

	public void setTenesmus(SymptomState tenesmus) {
		this.tenesmus = tenesmus;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState thrombocytopenia;

	public SymptomState getThrombocytopenia() {
		return thrombocytopenia;
	}

	public void setThrombocytopenia(SymptomState thrombocytopenia) {
		this.thrombocytopenia = thrombocytopenia;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState thrombocytopenicPurpura;

	public SymptomState getThrombocytopenicPurpura() {
		return thrombocytopenicPurpura;
	}

	public void setThrombocytopenicPurpura(SymptomState thrombocytopenicPurpura) {
		this.thrombocytopenicPurpura = thrombocytopenicPurpura;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState unknownClinicalCriteria;

	public SymptomState getUnknownClinicalCriteria() {
		return unknownClinicalCriteria;
	}

	public void setUnknownClinicalCriteria(SymptomState unknownClinicalCriteria) {
		this.unknownClinicalCriteria = unknownClinicalCriteria;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState unknownClinicalPresentation;

	public SymptomState getUnknownClinicalPresentation() {
		return unknownClinicalPresentation;
	}

	public void setUnknownClinicalPresentation(SymptomState unknownClinicalPresentation) {
		this.unknownClinicalPresentation = unknownClinicalPresentation;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState unknownComplicationDiagnosis;

	public SymptomState getUnknownComplicationDiagnosis() {
		return unknownComplicationDiagnosis;
	}

	public void setUnknownComplicationDiagnosis(SymptomState unknownComplicationDiagnosis) {
		this.unknownComplicationDiagnosis = unknownComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown unknownComplications;

	public YesNoUnknown getUnknownComplications() {
		return unknownComplications;
	}

	public void setUnknownComplications(YesNoUnknown unknownComplications) {
		this.unknownComplications = unknownComplications;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState urethritis;

	public SymptomState getUrethritis() {
		return urethritis;
	}

	public void setUrethritis(SymptomState urethritis) {
		this.urethritis = urethritis;
	}

	@Enumerated(EnumType.STRING)
	private SymptomState wateryDiarrhea;

	public SymptomState getWateryDiarrhea() {
		return wateryDiarrhea;
	}

	public void setWateryDiarrhea(SymptomState wateryDiarrhea) {
		this.wateryDiarrhea = wateryDiarrhea;
	}

	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
