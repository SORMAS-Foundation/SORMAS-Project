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
package de.symeda.sormas.backend.symptoms;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import java.util.Date;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Type;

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
import de.symeda.sormas.backend.common.AbstractDomainObject;

@Entity
public class Symptoms extends AbstractDomainObject {

	private static final long serialVersionUID = 1467852910743225822L;

	public static final String TABLE_NAME = "symptoms";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";

	public static final String ONSET_DATE = "onsetDate";
	public static final String SYMPTOMATIC = "symptomatic";
	public static final String TEMPERATURE = "temperature";
	public static final String TEMPERATURE_SOURCE = "temperatureSource";
	public static final String BLOOD_PRESSURE_SYSTOLIC = "bloodPressureSystolic";
	public static final String BLOOD_PRESSURE_DIASTOLIC = "bloodPressureDiastolic";
	public static final String HEART_RATE = "heartRate";

	private Date onsetDate;

	private String additionalFieldsJson;
	private String onsetSymptom;
	private Boolean symptomatic;
	private String patientIllLocation;

	private Float temperature;
	private TemperatureSource temperatureSource;
	private Integer bloodPressureSystolic;
	private Integer bloodPressureDiastolic;
	private Integer heartRate;
	private Integer respiratoryRate;
	private Integer weight;
	private Integer height;
	private Integer midUpperArmCircumference;
	private Integer glasgowComaScale;

	private SymptomState fever;
	private SymptomState vomiting;
	private SymptomState diarrhea;
	private SymptomState bloodInStool;
	private SymptomState nausea;
	private SymptomState abdominalPain;
	private SymptomState headache;
	private SymptomState musclePain;
	private SymptomState fatigueWeakness;
	private SymptomState unexplainedBleeding;
	private SymptomState gumsBleeding;
	private SymptomState injectionSiteBleeding;
	private SymptomState noseBleeding;
	private SymptomState bloodyBlackStool;
	private SymptomState redBloodVomit;
	private SymptomState digestedBloodVomit;
	private SymptomState coughingBlood;
	private SymptomState bleedingVagina;
	private SymptomState skinBruising;
	private SymptomState bloodUrine;
	private SymptomState otherHemorrhagicSymptoms;
	private String otherHemorrhagicSymptomsText;
	private SymptomState skinRash;
	private Date skinRashOnsetDate;
	private SymptomState neckStiffness;
	private SymptomState soreThroat;
	private SymptomState apnoea;
	private SymptomState cough;
	private SymptomState coughWithSputum;
	// #13399 - deprecated, replaced by coughingBlood
	@Deprecated
	private SymptomState coughWithHeamoptysis;
	private SymptomState coughingBouts;
	private SymptomState coughsProvokeVomiting;
	private SymptomState runnyNose;
	private SymptomState difficultyBreathing;
	private SymptomState chestPain;
	private SymptomState conjunctivitis;
	private SymptomState eyePainLightSensitive;
	private SymptomState kopliksSpots;
	private SymptomState throbocytopenia;
	private SymptomState otitisMedia;
	private SymptomState hearingloss;
	private SymptomState dehydration;
	private SymptomState anorexiaAppetiteLoss;
	private SymptomState refusalFeedorDrink;
	// #13399 - deprecated, replaced by arthralgia
	@Deprecated
	private SymptomState jointPain;
	private SymptomState hiccups;
	private SymptomState otherNonHemorrhagicSymptoms;
	private SymptomState backache;
	private SymptomState eyesBleeding;
	private SymptomState jaundice;
	private YesNoUnknown jaundiceWithin24HoursOfBirth;
	private SymptomState darkUrine;
	private SymptomState stomachBleeding;
	private SymptomState rapidBreathing;
	private SymptomState swollenGlands;
	private SymptomState lesions;
	private SymptomState lesionsSameState;
	private SymptomState lesionsSameSize;
	private SymptomState lesionsDeepProfound;
	private SymptomState lesionsThatItch;
	private Boolean lesionsFace;
	private Boolean lesionsLegs;
	private Boolean lesionsSolesFeet;
	private Boolean lesionsPalmsHands;
	private Boolean lesionsThorax;
	private Boolean lesionsArms;
	private Boolean lesionsGenitals;
	private Boolean lesionsAllOverBody;
	private SymptomState lesionsResembleImg1;
	private SymptomState lesionsResembleImg2;
	private SymptomState lesionsResembleImg3;
	private SymptomState lesionsResembleImg4;
	private Date lesionsOnsetDate;
	private SymptomState lymphadenopathy;
	private SymptomState lymphadenopathyInguinal;
	private SymptomState lymphadenopathyAxillary;
	private SymptomState lymphadenopathyCervical;
	private SymptomState bronchitis;
	private SymptomState myocarditis;
	private SymptomState pericarditis;
	private SymptomState thrombocytopenia;
	private SymptomState lymphadenopathySuboccipital;
	private SymptomState lymphadenopathyRetroauricular;
	private SymptomState stillbornInfant;
	private SymptomState unknownClinicalPresentation;
	private SymptomState neurologicalComplications;
	private SymptomState lowBirthWeight;
	private SymptomState hepatitis;
	private SymptomState thrombocytopenicPurpura;
	private SymptomState rubellaArthritis;
	private SymptomState greggsTriad;
	private SymptomState chillsSweats;
	private SymptomState bedridden;
	private SymptomState oralUlcers;
	private SymptomState painfulLymphadenitis;
	private SymptomState blackeningDeathOfTissue;
	private SymptomState buboesGroinArmpitNeck;
	private SymptomState bulgingFontanelle;
	private SymptomState pharyngealErythema;
	private SymptomState pharyngealExudate;
	private SymptomState oedemaFaceNeck;
	private SymptomState oedemaLowerExtremity;
	private SymptomState lossSkinTurgor;
	// #13399 - deprecated, replaced by hepatomegaly
	@Deprecated
	private SymptomState palpableLiver;
	// #13399 - deprecated, replaced by splenomegaly
	@Deprecated
	private SymptomState palpableSpleen;
	private SymptomState malaise;
	private SymptomState sunkenEyesFontanelle;
	private SymptomState sidePain;
	private SymptomState fluidInLungCavity;
	private SymptomState tremor;
	private SymptomState bilateralCataracts;
	private SymptomState unilateralCataracts;
	private SymptomState congenitalGlaucoma;
	private SymptomState pigmentaryRetinopathy;
	private SymptomState purpuricRash;
	private SymptomState microcephaly;
	private SymptomState developmentalDelay;
	private SymptomState splenomegaly;
	private SymptomState meningoencephalitis;
	private SymptomState radiolucentBoneDisease;
	private SymptomState congenitalHeartDisease;
	private CongenitalHeartDiseaseType congenitalHeartDiseaseType;
	private String congenitalHeartDiseaseDetails;
	private SymptomState hydrophobia;
	private SymptomState opisthotonus;
	private SymptomState anxietyStates;
	private SymptomState delirium;
	private SymptomState uproariousness;
	private SymptomState paresthesiaAroundWound;
	private SymptomState excessSalivation;
	private SymptomState insomnia;
	private SymptomState paralysis;
	private SymptomState excitation;
	private SymptomState dysphagia;
	private SymptomState aerophobia;
	private SymptomState hyperactivity;
	private SymptomState paresis;
	private SymptomState agitation;
	private SymptomState ascendingFlaccidParalysis;
	private SymptomState erraticBehaviour;
	private SymptomState coma;
	private String otherNonHemorrhagicSymptomsText;
	private String symptomsComments;
	// #13399 - deprecated, replaced by seizures
	@Deprecated
	private SymptomState convulsion;
	private SymptomState lossOfTaste;
	private SymptomState lossOfSmell;
	private SymptomState wheezing;
	private SymptomState whoopSound;
	private SymptomState skinUlcers;
	private SymptomState inabilityToWalk;
	private SymptomState inDrawingOfChestWall;
	private SymptomState respiratoryDiseaseVentilation;
	// #13399 - deprecated, replaced by malaise
	@Deprecated
	private SymptomState feelingIll;
	private SymptomState shivering;
	private SymptomState fastHeartRate;
	private SymptomState oxygenSaturationLower94;
	private SymptomState nocturnalCough;

	private SymptomState feverishFeeling;
	private SymptomState weakness;
	private SymptomState fatigue;
	private SymptomState coughWithoutSputum;
	private SymptomState breathlessness;
	private SymptomState chestPressure;
	private SymptomState blueLips;
	private SymptomState bloodCirculationProblems;
	private SymptomState palpitations;
	private SymptomState dizzinessStandingUp;
	private SymptomState highOrLowBloodPressure;
	private SymptomState urinaryRetention;

	// complications
	private SymptomState alteredConsciousness;
	private SymptomState confusedDisoriented;
	private SymptomState hemorrhagicSyndrome;
	private SymptomState hyperglycemia;
	private SymptomState hypoglycemia;
	private SymptomState meningealSigns;
	private SymptomState seizures;
	private SymptomState sepsis;
	private SymptomState shock;
	private SymptomState fluidInLungCavityAuscultation;
	private SymptomState fluidInLungCavityXray;
	private SymptomState abnormalLungXrayFindings;
	// #13399 - deprecated, replaced by conjunctivitis
	@Deprecated
	private SymptomState conjunctivalInjection;
	private SymptomState acuteRespiratoryDistressSyndrome;
	private SymptomState pneumoniaClinicalOrRadiologic;

	private SymptomState otherComplications;
	private String otherComplicationsText;

	// Clinical Presentation
	private SymptomState asymptomatic;
	private SymptomState hemorrhagicRash;
	private SymptomState arthritis;
	private SymptomState meningitis;
	private SymptomState septicaemia;
	private SymptomState otherClinicalPresentation;
	private String otherClinicalPresentationText;

	private DiagnosisType diagnosis;
	private InfectionSite majorSite;
	private String otherMajorSiteDetails;
	private InfectionSite minorSite;
	private String otherMinorSiteDetails;
	private YesNoUnknown dateOfOnsetKnown;
	private ClinicalPresentationStatus clinicalPresentationStatus;
	// Added in case, enrolling person is not known about the symptoms, but sure of
	// the case.
	private SymptomState unknownSymptom;
	// #13399 - deprecated, replaced by encephalitis
	@Deprecated
	private SymptomState acuteEncephalitis;

	// RSV-specific symptoms
	private SymptomState difficultyBreathingDuringMeals;
	private SymptomState paradoxicalBreathing;
	private SymptomState respiratoryFatigue;
	private YesNoUnknown parentTimeOffWork;
	private Float timeOffWorkDays;

	// Giardia & Cryptosporidiosis-specific symptoms
	private SymptomState eggyBurps;
	private SymptomState weightLoss;
	private Float weightLossAmount;
	private SymptomState symptomCurrentStatus;
	private Integer durationOfSymptoms;
	private SymptomState reoccurrence;
	private SymptomState overnightStayRequired;
	private SymptomState bloating;
	// Malaria and Dengue-specific symptoms
	private SymptomState clammySkin;
	private SymptomState coldSkin;
	private SymptomState encephalitis;
	private SymptomState guillainBarreSyndrome;
	private SymptomState lethargy;
	// #13399 - deprecated, replaced by confusedDisoriented
	@Deprecated
	private SymptomState confusion;
	private SymptomState persistentVomiting;
	private SymptomState restlessness;
	private SymptomState acuteBleeding;
	private SymptomState severeOrganImpairment;
	private SymptomState plasmaLeakageSign;
	private SymptomState polydipsia;
	private SymptomState syndromicFlu;
	private SymptomState anemia;
	// #13399 - deprecated, replaced by alteredConsciousness
	@Deprecated
	private SymptomState alteredLevelOfConsciousness;
	private SymptomState severeAnemia;
	private SymptomState metabolicAcidosis;
	private SymptomState acuteKidneyFailure;
	private ClinicalManifestation clinicalManifestation;
	private String clinicalManifestationText;
	private SymptomState cerebralMalaria;
	private SymptomState scantHemorrhage;
	private YesNoUnknown otherNeurologicalSymptoms;
	private String otherNeurologicalSymptomsText;
	private SymptomState disseminatedIntraVascularCoagulation;
	private SymptomState fatalRisk;
	private SymptomState constipation;
	private SymptomState dysuria;
	private SymptomState eyeIrritation;
	private SymptomState tenesmus;
	private SymptomState haemolyticUremicSyndrome;
	private SymptomState bloodyDiarrhea;
	private SymptomState wateryDiarrhea;
	// Unilateral or bilateral swelling of the parotid gland or other salivary glands
	private SymptomState salivarySwelling;
	private SymptomState orchitis;
	private SymptomState pancreatitis;
	private YesNoUnknown noComplications;
	private YesNoUnknown unknownComplications;
	/**
	 * Replaced by otherClinicalPresentation.
	 * 
	 * @deprecated replaced by otherClinicalPresentation
	 */
	@Deprecated(forRemoval = true)
	private YesNoUnknown otherGeneralSymptoms;

	/**
	 * Replaced by otherClinicalPresentationText.
	 * 
	 * @deprecated replaced by otherClinicalPresentationText
	 */
	@Deprecated(forRemoval = true)
	private String otherGeneralSymptomsText;

	// Diphtheria clinical criteria
	private SymptomState conjunctivalPresentation;
	private SymptomState cutaneousPresentation;
	private SymptomState genitalPresentation;
	private SymptomState nasalDischargeClearToBloody;
	private SymptomState otherClinicalCriteria;
	private String otherClinicalCriteriaText;
	private SymptomState respiratoryAndCutaneousPresentation;
	private SymptomState respiratoryWithMembrane;
	private SymptomState respiratoryWithoutMembrane;
	private SymptomState unknownClinicalCriteria;

	// Diphtheria complication diagnosis
	private SymptomState noComplicationDiagnosis;
	private SymptomState cardiacDisorder;
	private SymptomState neurologicalComplicationDiagnosis;
	private SymptomState neurologicalAndCardiacDisorder;
	private SymptomState otherComplicationDiagnosis;
	private String otherComplicationDiagnosisText;
	private SymptomState unknownComplicationDiagnosis;

	// Syphilis-specific symptoms
	private SymptomState patchyAlopecia;
	private SymptomState chancre;
	private SymptomState condylomaVenereum;
	private SymptomState mucousPatches;
	private SymptomState generalizedLymphadenopathy;
	private SymptomState ocularManifestations;
	private SymptomState neurologicalManifestations;
	private SymptomState condylomaLata;
	private SymptomState bonyAbnormalities;
	private SymptomState pseudoparalysis;
	private SymptomState refractoryRhinitis;
	private SymptomState centralNervousSystemDamage;
	private SymptomState malnutrition;
	private SymptomState nephroticSyndrome;
	private SymptomState arthralgia;
	private SymptomState hepatomegaly;
	private SymptomState hepatosplenomegaly;
	private SymptomState lowGradeFever;
	private SymptomState mucocutaneousLesion;
	// #13399 - deprecated, replaced by skinRash
	@Deprecated
	private SymptomState maculopapularRash;
	private Set<SyphilisInfectionSite> syphilisInfectionSites;
	private String syphilisInfectionSiteOther;
	private SyphilisStage syphilisStage;
	private SyphilisInfectiousness syphilisInfectiousness;
	private YesNoUnknown clinicalCriteriaMet;
	private SymptomState cervicitis;
	private SymptomState newbornConjunctivitis;
	private SymptomState epididymitis;
	private SymptomState pelvicInflammatoryDisease;
	private SymptomState proctitis;
	private SymptomState acuteSalpingitis;
	private SymptomState urethritis;
	private SymptomState gonococcalInfectionSiteAnorectal;
	private SymptomState gonococcalInfectionSiteBlood;
	private SymptomState gonococcalInfectionSiteCerebrospinalFluid;
	private SymptomState gonococcalInfectionSiteEye;
	private SymptomState gonococcalInfectionSiteGenital;
	private SymptomState gonococcalInfectionSiteJointFluid;
	private SymptomState gonococcalInfectionSitePharyngeal;
	private SymptomState gonococcalInfectionSiteUnknown;
	private SymptomState gonococcalInfectionSiteOther;
	private String gonococcalInfectionSiteOtherText;
	private SymptomState noConcurrentSti;
	private SymptomState concurrentStiChlamydia;
	private SymptomState concurrentStiGenitalHerpes;
	private SymptomState concurrentStiLgv;
	private SymptomState concurrentStiMycoplasmaGenitalium;
	private SymptomState concurrentStiInfectiousSyphilis;
	private SymptomState concurrentStiTrichomonasVaginalis;
	private SymptomState concurrentStiGenitalWarts;
	private SymptomState concurrentStiOther;
	private String concurrentStiOtherText;
	private SymptomState concurrentStiUnknown;

	// Yersiniosis-specific symptoms
	private SymptomState pseudoAppendicularSyndrome;
	private SymptomState necrotizingEnterocolitis;
	private SymptomState reactiveArthritis;
	private SymptomState erythemaNodosum;
	private Date symptomEndDate;

	// when adding new fields make sure to extend toHumanString

	@Temporal(TemporalType.TIMESTAMP)
	public Date getOnsetDate() {
		return onsetDate;
	}

	public void setOnsetDate(Date onsetDate) {
		this.onsetDate = onsetDate;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getPatientIllLocation() {
		return patientIllLocation;
	}

	public void setPatientIllLocation(String patientIllLocation) {
		this.patientIllLocation = patientIllLocation;
	}

	@Column(columnDefinition = "float4")
	public Float getTemperature() {
		return temperature;
	}

	public void setTemperature(Float temperature) {
		this.temperature = temperature;
	}

	@Enumerated(EnumType.STRING)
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

	@Enumerated(EnumType.STRING)
	public SymptomState getFever() {
		return fever;
	}

	public void setFever(SymptomState fever) {
		this.fever = fever;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDiarrhea() {
		return diarrhea;
	}

	public void setDiarrhea(SymptomState diarrhea) {
		this.diarrhea = diarrhea;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAnorexiaAppetiteLoss() {
		return anorexiaAppetiteLoss;
	}

	public void setAnorexiaAppetiteLoss(SymptomState anorexiaAppetiteLoss) {
		this.anorexiaAppetiteLoss = anorexiaAppetiteLoss;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAbdominalPain() {
		return abdominalPain;
	}

	public void setAbdominalPain(SymptomState abdominalPain) {
		this.abdominalPain = abdominalPain;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getChestPain() {
		return chestPain;
	}

	public void setChestPain(SymptomState chestPain) {
		this.chestPain = chestPain;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMusclePain() {
		return musclePain;
	}

	public void setMusclePain(SymptomState musclePain) {
		this.musclePain = musclePain;
	}

	// #13399 - deprecated, replaced by arthralgia
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getJointPain() {
		return jointPain;
	}

	@Deprecated
	public void setJointPain(SymptomState jointPain) {
		this.jointPain = jointPain;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHeadache() {
		return headache;
	}

	public void setHeadache(SymptomState headache) {
		this.headache = headache;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCough() {
		return cough;
	}

	public void setCough(SymptomState cough) {
		this.cough = cough;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDifficultyBreathing() {
		return difficultyBreathing;
	}

	public void setDifficultyBreathing(SymptomState difficultyBreathing) {
		this.difficultyBreathing = difficultyBreathing;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSoreThroat() {
		return soreThroat;
	}

	public void setSoreThroat(SymptomState soreThroat) {
		this.soreThroat = soreThroat;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConjunctivitis() {
		return conjunctivitis;
	}

	public void setConjunctivitis(SymptomState conjunctivitis) {
		this.conjunctivitis = conjunctivitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSkinRash() {
		return skinRash;
	}

	public void setSkinRash(SymptomState skinRash) {
		this.skinRash = skinRash;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHiccups() {
		return hiccups;
	}

	public void setHiccups(SymptomState hiccups) {
		this.hiccups = hiccups;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEyePainLightSensitive() {
		return eyePainLightSensitive;
	}

	public void setEyePainLightSensitive(SymptomState eyePainLightSensitive) {
		this.eyePainLightSensitive = eyePainLightSensitive;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConfusedDisoriented() {
		return confusedDisoriented;
	}

	public void setConfusedDisoriented(SymptomState confusedDisoriented) {
		this.confusedDisoriented = confusedDisoriented;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnexplainedBleeding() {
		return unexplainedBleeding;
	}

	public void setUnexplainedBleeding(SymptomState unexplainedBleeding) {
		this.unexplainedBleeding = unexplainedBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGumsBleeding() {
		return gumsBleeding;
	}

	public void setGumsBleeding(SymptomState gumsBleeding) {
		this.gumsBleeding = gumsBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getInjectionSiteBleeding() {
		return injectionSiteBleeding;
	}

	public void setInjectionSiteBleeding(SymptomState injectionSiteBleeding) {
		this.injectionSiteBleeding = injectionSiteBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDigestedBloodVomit() {
		return digestedBloodVomit;
	}

	public void setDigestedBloodVomit(SymptomState digestedBloodVomit) {
		this.digestedBloodVomit = digestedBloodVomit;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBleedingVagina() {
		return bleedingVagina;
	}

	public void setBleedingVagina(SymptomState bleedingVagina) {
		this.bleedingVagina = bleedingVagina;
	}

	public void setDehydration(SymptomState dehydration) {
		this.dehydration = dehydration;
	}

	public void setFatigueWeakness(SymptomState fatigueWeakness) {
		this.fatigueWeakness = fatigueWeakness;
	}

	public void setKopliksSpots(SymptomState kopliksSpots) {
		this.kopliksSpots = kopliksSpots;
	}

	public void setNausea(SymptomState nausea) {
		this.nausea = nausea;
	}

	public void setNeckStiffness(SymptomState neckStiffness) {
		this.neckStiffness = neckStiffness;
	}

	public void setOnsetSymptom(String onsetSymptom) {
		this.onsetSymptom = onsetSymptom;
	}

	public void setOtitisMedia(SymptomState otitisMedia) {
		this.otitisMedia = otitisMedia;
	}

	public void setRefusalFeedorDrink(SymptomState refusalFeedorDrink) {
		this.refusalFeedorDrink = refusalFeedorDrink;
	}

	public void setRunnyNose(SymptomState runnyNose) {
		this.runnyNose = runnyNose;
	}

	public void setSeizures(SymptomState seizures) {
		this.seizures = seizures;
	}

	public void setSymptomatic(Boolean symptomatic) {
		this.symptomatic = symptomatic;
	}

	public void setVomiting(SymptomState vomiting) {
		this.vomiting = vomiting;
	}

	public void setOtherHemorrhagicSymptoms(SymptomState otherHemorrhagicSymptoms) {
		this.otherHemorrhagicSymptoms = otherHemorrhagicSymptoms;
	}

	public void setOtherHemorrhagicSymptomsText(String otherHemorrhagicSymptomsText) {
		this.otherHemorrhagicSymptomsText = otherHemorrhagicSymptomsText;
	}

	public void setOtherNonHemorrhagicSymptoms(SymptomState otherNonHemorrhagicSymptoms) {
		this.otherNonHemorrhagicSymptoms = otherNonHemorrhagicSymptoms;
	}

	public void setOtherNonHemorrhagicSymptomsText(String otherNonHemorrhagicSymptomsText) {
		this.otherNonHemorrhagicSymptomsText = otherNonHemorrhagicSymptomsText;
	}

	public void setBloodInStool(SymptomState bloodInStool) {
		this.bloodInStool = bloodInStool;
	}

	public void setNoseBleeding(SymptomState noseBleeding) {
		this.noseBleeding = noseBleeding;
	}

	public void setBloodyBlackStool(SymptomState bloodyBlackStool) {
		this.bloodyBlackStool = bloodyBlackStool;
	}

	public void setRedBloodVomit(SymptomState redBloodVomit) {
		this.redBloodVomit = redBloodVomit;
	}

	public void setCoughingBlood(SymptomState coughingBlood) {
		this.coughingBlood = coughingBlood;
	}

	public void setSkinBruising(SymptomState skinBruising) {
		this.skinBruising = skinBruising;
	}

	public void setBloodUrine(SymptomState bloodUrine) {
		this.bloodUrine = bloodUrine;
	}

	public void setAlteredConsciousness(SymptomState alteredConsciousness) {
		this.alteredConsciousness = alteredConsciousness;
	}

	public void setThrobocytopenia(SymptomState throbocytopenia) {
		this.throbocytopenia = throbocytopenia;
	}

	public void setHearingloss(SymptomState hearingloss) {
		this.hearingloss = hearingloss;
	}

	public void setShock(SymptomState shock) {
		this.shock = shock;
	}

	public void setSymptomsComments(String symptomsComments) {
		this.symptomsComments = symptomsComments;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDehydration() {
		return dehydration;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFatigueWeakness() {
		return fatigueWeakness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getKopliksSpots() {
		return kopliksSpots;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNausea() {
		return nausea;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNeckStiffness() {
		return neckStiffness;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOnsetSymptom() {
		return onsetSymptom;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtitisMedia() {
		return otitisMedia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRefusalFeedorDrink() {
		return refusalFeedorDrink;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRunnyNose() {
		return runnyNose;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSeizures() {
		return seizures;
	}

	public Boolean getSymptomatic() {
		return symptomatic;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getVomiting() {
		return vomiting;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherHemorrhagicSymptoms() {
		return otherHemorrhagicSymptoms;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherHemorrhagicSymptomsText() {
		return otherHemorrhagicSymptomsText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherNonHemorrhagicSymptoms() {
		return otherNonHemorrhagicSymptoms;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherNonHemorrhagicSymptomsText() {
		return otherNonHemorrhagicSymptomsText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloodInStool() {
		return bloodInStool;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNoseBleeding() {
		return noseBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloodyBlackStool() {
		return bloodyBlackStool;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRedBloodVomit() {
		return redBloodVomit;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCoughingBlood() {
		return coughingBlood;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSkinBruising() {
		return skinBruising;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloodUrine() {
		return bloodUrine;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAlteredConsciousness() {
		return alteredConsciousness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getThrobocytopenia() {
		return throbocytopenia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHearingloss() {
		return hearingloss;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getShock() {
		return shock;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBackache() {
		return backache;
	}

	public void setBackache(SymptomState backache) {
		this.backache = backache;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEyesBleeding() {
		return eyesBleeding;
	}

	public void setEyesBleeding(SymptomState eyesBleeding) {
		this.eyesBleeding = eyesBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getJaundice() {
		return jaundice;
	}

	public void setJaundice(SymptomState jaundice) {
		this.jaundice = jaundice;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDarkUrine() {
		return darkUrine;
	}

	public void setDarkUrine(SymptomState darkUrine) {
		this.darkUrine = darkUrine;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getStomachBleeding() {
		return stomachBleeding;
	}

	public void setStomachBleeding(SymptomState stomachBleeding) {
		this.stomachBleeding = stomachBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRapidBreathing() {
		return rapidBreathing;
	}

	public void setRapidBreathing(SymptomState rapidBreathing) {
		this.rapidBreathing = rapidBreathing;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSwollenGlands() {
		return swollenGlands;
	}

	public void setSwollenGlands(SymptomState swollenGlands) {
		this.swollenGlands = swollenGlands;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesions() {
		return lesions;
	}

	public void setLesions(SymptomState lesions) {
		this.lesions = lesions;
	}

	public Boolean getLesionsFace() {
		return lesionsFace;
	}

	public Boolean getLesionsLegs() {
		return lesionsLegs;
	}

	public Boolean getLesionsSolesFeet() {
		return lesionsSolesFeet;
	}

	public Boolean getLesionsPalmsHands() {
		return lesionsPalmsHands;
	}

	public Boolean getLesionsThorax() {
		return lesionsThorax;
	}

	public Boolean getLesionsArms() {
		return lesionsArms;
	}

	public Boolean getLesionsGenitals() {
		return lesionsGenitals;
	}

	public Boolean getLesionsAllOverBody() {
		return lesionsAllOverBody;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsSameState() {
		return lesionsSameState;
	}

	public void setLesionsSameState(SymptomState lesionsSameState) {
		this.lesionsSameState = lesionsSameState;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsSameSize() {
		return lesionsSameSize;
	}

	public void setLesionsSameSize(SymptomState lesionsSameSize) {
		this.lesionsSameSize = lesionsSameSize;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsDeepProfound() {
		return lesionsDeepProfound;
	}

	public void setLesionsDeepProfound(SymptomState lesionsDeepProfound) {
		this.lesionsDeepProfound = lesionsDeepProfound;
	}

	public void setLesionsFace(Boolean lesionsFace) {
		this.lesionsFace = lesionsFace;
	}

	public void setLesionsLegs(Boolean lesionsLegs) {
		this.lesionsLegs = lesionsLegs;
	}

	public void setLesionsSolesFeet(Boolean lesionsSolesFeet) {
		this.lesionsSolesFeet = lesionsSolesFeet;
	}

	public void setLesionsPalmsHands(Boolean lesionsPalmsHands) {
		this.lesionsPalmsHands = lesionsPalmsHands;
	}

	public void setLesionsThorax(Boolean lesionsThorax) {
		this.lesionsThorax = lesionsThorax;
	}

	public void setLesionsArms(Boolean lesionsArms) {
		this.lesionsArms = lesionsArms;
	}

	public void setLesionsGenitals(Boolean lesionsGenitals) {
		this.lesionsGenitals = lesionsGenitals;
	}

	public void setLesionsAllOverBody(Boolean lesionsAllOverBody) {
		this.lesionsAllOverBody = lesionsAllOverBody;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsResembleImg1() {
		return lesionsResembleImg1;
	}

	public void setLesionsResembleImg1(SymptomState lesionsResembleImg1) {
		this.lesionsResembleImg1 = lesionsResembleImg1;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsResembleImg2() {
		return lesionsResembleImg2;
	}

	public void setLesionsResembleImg2(SymptomState lesionsResembleImg2) {
		this.lesionsResembleImg2 = lesionsResembleImg2;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsResembleImg3() {
		return lesionsResembleImg3;
	}

	public void setLesionsResembleImg3(SymptomState lesionsResembleImg3) {
		this.lesionsResembleImg3 = lesionsResembleImg3;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsResembleImg4() {
		return lesionsResembleImg4;
	}

	public void setLesionsResembleImg4(SymptomState lesionsResembleImg4) {
		this.lesionsResembleImg4 = lesionsResembleImg4;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getLesionsOnsetDate() {
		return lesionsOnsetDate;
	}

	public void setLesionsOnsetDate(Date lesionsOnsetDate) {
		this.lesionsOnsetDate = lesionsOnsetDate;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathyInguinal() {
		return lymphadenopathyInguinal;
	}

	public void setLymphadenopathyInguinal(SymptomState lymphadenopathyInguinal) {
		this.lymphadenopathyInguinal = lymphadenopathyInguinal;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathyAxillary() {
		return lymphadenopathyAxillary;
	}

	public void setLymphadenopathyAxillary(SymptomState lymphadenopathyAxillary) {
		this.lymphadenopathyAxillary = lymphadenopathyAxillary;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathyCervical() {
		return lymphadenopathyCervical;
	}

	public void setLymphadenopathyCervical(SymptomState lymphadenopathyCervical) {
		this.lymphadenopathyCervical = lymphadenopathyCervical;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBronchitis() {
		return bronchitis;
	}

	public void setBronchitis(SymptomState bronchitis) {
		this.bronchitis = bronchitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMyocarditis() {
		return myocarditis;
	}

	public void setMyocarditis(SymptomState myocarditis) {
		this.myocarditis = myocarditis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPericarditis() {
		return pericarditis;
	}

	public void setPericarditis(SymptomState pericarditis) {
		this.pericarditis = pericarditis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getThrombocytopenia() {
		return thrombocytopenia;
	}

	public void setThrombocytopenia(SymptomState thrombocytopenia) {
		this.thrombocytopenia = thrombocytopenia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathySuboccipital() {
		return lymphadenopathySuboccipital;
	}

	public void setLymphadenopathySuboccipital(SymptomState lymphadenopathySuboccipital) {
		this.lymphadenopathySuboccipital = lymphadenopathySuboccipital;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathyRetroauricular() {
		return lymphadenopathyRetroauricular;
	}

	public void setLymphadenopathyRetroauricular(SymptomState lymphadenopathyRetroauricular) {
		this.lymphadenopathyRetroauricular = lymphadenopathyRetroauricular;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getStillbornInfant() {
		return stillbornInfant;
	}

	public void setStillbornInfant(SymptomState stillbornInfant) {
		this.stillbornInfant = stillbornInfant;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnknownClinicalPresentation() {
		return unknownClinicalPresentation;
	}

	public void setUnknownClinicalPresentation(SymptomState unknownClinicalPresentation) {
		this.unknownClinicalPresentation = unknownClinicalPresentation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNeurologicalComplications() {
		return neurologicalComplications;
	}

	public void setNeurologicalComplications(SymptomState neurologicalComplications) {
		this.neurologicalComplications = neurologicalComplications;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLowBirthWeight() {
		return lowBirthWeight;
	}

	public void setLowBirthWeight(SymptomState lowBirthWeight) {
		this.lowBirthWeight = lowBirthWeight;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHepatitis() {
		return hepatitis;
	}

	public void setHepatitis(SymptomState hepatitis) {
		this.hepatitis = hepatitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getThrombocytopenicPurpura() {
		return thrombocytopenicPurpura;
	}

	public void setThrombocytopenicPurpura(SymptomState thrombocytopenicPurpura) {
		this.thrombocytopenicPurpura = thrombocytopenicPurpura;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRubellaArthritis() {
		return rubellaArthritis;
	}

	public void setRubellaArthritis(SymptomState rubellaArthritis) {
		this.rubellaArthritis = rubellaArthritis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGreggsTriad() {
		return greggsTriad;
	}

	public void setGreggsTriad(SymptomState greggsTriad) {
		this.greggsTriad = greggsTriad;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMeningealSigns() {
		return meningealSigns;
	}

	public void setMeningealSigns(SymptomState meningealSigns) {
		this.meningealSigns = meningealSigns;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getChillsSweats() {
		return chillsSweats;
	}

	public void setChillsSweats(SymptomState chillsSweats) {
		this.chillsSweats = chillsSweats;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLesionsThatItch() {
		return lesionsThatItch;
	}

	public void setLesionsThatItch(SymptomState lesionsThatItch) {
		this.lesionsThatItch = lesionsThatItch;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBedridden() {
		return bedridden;
	}

	public void setBedridden(SymptomState bedridden) {
		this.bedridden = bedridden;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOralUlcers() {
		return oralUlcers;
	}

	public void setOralUlcers(SymptomState oralUlcers) {
		this.oralUlcers = oralUlcers;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPainfulLymphadenitis() {
		return painfulLymphadenitis;
	}

	public void setPainfulLymphadenitis(SymptomState painfulLymphadenitis) {
		this.painfulLymphadenitis = painfulLymphadenitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBlackeningDeathOfTissue() {
		return blackeningDeathOfTissue;
	}

	public void setBlackeningDeathOfTissue(SymptomState blackeningDeathOfTissue) {
		this.blackeningDeathOfTissue = blackeningDeathOfTissue;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBuboesGroinArmpitNeck() {
		return buboesGroinArmpitNeck;
	}

	public void setBuboesGroinArmpitNeck(SymptomState buboesGroinArmpitNeck) {
		this.buboesGroinArmpitNeck = buboesGroinArmpitNeck;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBulgingFontanelle() {
		return bulgingFontanelle;
	}

	public void setBulgingFontanelle(SymptomState bulgingFontanelle) {
		this.bulgingFontanelle = bulgingFontanelle;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPharyngealErythema() {
		return pharyngealErythema;
	}

	public void setPharyngealErythema(SymptomState pharyngealErythema) {
		this.pharyngealErythema = pharyngealErythema;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPharyngealExudate() {
		return pharyngealExudate;
	}

	public void setPharyngealExudate(SymptomState pharyngealExudate) {
		this.pharyngealExudate = pharyngealExudate;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOedemaFaceNeck() {
		return oedemaFaceNeck;
	}

	public void setOedemaFaceNeck(SymptomState oedemaFaceNeck) {
		this.oedemaFaceNeck = oedemaFaceNeck;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOedemaLowerExtremity() {
		return oedemaLowerExtremity;
	}

	public void setOedemaLowerExtremity(SymptomState oedemaLowerExtremity) {
		this.oedemaLowerExtremity = oedemaLowerExtremity;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLossSkinTurgor() {
		return lossSkinTurgor;
	}

	public void setLossSkinTurgor(SymptomState lossSkinTurgor) {
		this.lossSkinTurgor = lossSkinTurgor;
	}

	// #13399 - deprecated, replaced by hepatomegaly
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getPalpableLiver() {
		return palpableLiver;
	}

	@Deprecated
	public void setPalpableLiver(SymptomState palpableLiver) {
		this.palpableLiver = palpableLiver;
	}

	// #13399 - deprecated, replaced by splenomegaly
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getPalpableSpleen() {
		return palpableSpleen;
	}

	@Deprecated
	public void setPalpableSpleen(SymptomState palpableSpleen) {
		this.palpableSpleen = palpableSpleen;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMalaise() {
		return malaise;
	}

	public void setMalaise(SymptomState malaise) {
		this.malaise = malaise;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSunkenEyesFontanelle() {
		return sunkenEyesFontanelle;
	}

	public void setSunkenEyesFontanelle(SymptomState sunkenEyesFontanelle) {
		this.sunkenEyesFontanelle = sunkenEyesFontanelle;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSidePain() {
		return sidePain;
	}

	public void setSidePain(SymptomState sidePain) {
		this.sidePain = sidePain;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFluidInLungCavity() {
		return fluidInLungCavity;
	}

	public void setFluidInLungCavity(SymptomState fluidInLungCavity) {
		this.fluidInLungCavity = fluidInLungCavity;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getTremor() {
		return tremor;
	}

	public void setTremor(SymptomState tremor) {
		this.tremor = tremor;
	}

	public Integer getMidUpperArmCircumference() {
		return midUpperArmCircumference;
	}

	public void setMidUpperArmCircumference(Integer midUpperArmCircumference) {
		this.midUpperArmCircumference = midUpperArmCircumference;
	}

	// #13399 - deprecated, replaced by seizures
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getConvulsion() {
		return convulsion;
	}

	@Deprecated
	public void setConvulsion(SymptomState convulsion) {
		this.convulsion = convulsion;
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

	public Integer getGlasgowComaScale() {
		return glasgowComaScale;
	}

	public void setGlasgowComaScale(Integer glasgowComaScale) {
		this.glasgowComaScale = glasgowComaScale;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHemorrhagicSyndrome() {
		return hemorrhagicSyndrome;
	}

	public void setHemorrhagicSyndrome(SymptomState hemorrhagicSyndrome) {
		this.hemorrhagicSyndrome = hemorrhagicSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHyperglycemia() {
		return hyperglycemia;
	}

	public void setHyperglycemia(SymptomState hyperglycemia) {
		this.hyperglycemia = hyperglycemia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHypoglycemia() {
		return hypoglycemia;
	}

	public void setHypoglycemia(SymptomState hypoglycemia) {
		this.hypoglycemia = hypoglycemia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSepsis() {
		return sepsis;
	}

	public void setSepsis(SymptomState sepsis) {
		this.sepsis = sepsis;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getJaundiceWithin24HoursOfBirth() {
		return jaundiceWithin24HoursOfBirth;
	}

	public void setJaundiceWithin24HoursOfBirth(YesNoUnknown jaundiceWithin24HoursOfBirth) {
		this.jaundiceWithin24HoursOfBirth = jaundiceWithin24HoursOfBirth;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBilateralCataracts() {
		return bilateralCataracts;
	}

	public void setBilateralCataracts(SymptomState bilateralCataracts) {
		this.bilateralCataracts = bilateralCataracts;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnilateralCataracts() {
		return unilateralCataracts;
	}

	public void setUnilateralCataracts(SymptomState unilateralCataracts) {
		this.unilateralCataracts = unilateralCataracts;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCongenitalGlaucoma() {
		return congenitalGlaucoma;
	}

	public void setCongenitalGlaucoma(SymptomState congenitalGlaucoma) {
		this.congenitalGlaucoma = congenitalGlaucoma;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPigmentaryRetinopathy() {
		return pigmentaryRetinopathy;
	}

	public void setPigmentaryRetinopathy(SymptomState pigmentaryRetinopathy) {
		this.pigmentaryRetinopathy = pigmentaryRetinopathy;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPurpuricRash() {
		return purpuricRash;
	}

	public void setPurpuricRash(SymptomState purpuricRash) {
		this.purpuricRash = purpuricRash;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMicrocephaly() {
		return microcephaly;
	}

	public void setMicrocephaly(SymptomState microcephaly) {
		this.microcephaly = microcephaly;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDevelopmentalDelay() {
		return developmentalDelay;
	}

	public void setDevelopmentalDelay(SymptomState developmentalDelay) {
		this.developmentalDelay = developmentalDelay;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSplenomegaly() {
		return splenomegaly;
	}

	public void setSplenomegaly(SymptomState splenomegaly) {
		this.splenomegaly = splenomegaly;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMeningoencephalitis() {
		return meningoencephalitis;
	}

	public void setMeningoencephalitis(SymptomState meningoencephalitis) {
		this.meningoencephalitis = meningoencephalitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRadiolucentBoneDisease() {
		return radiolucentBoneDisease;
	}

	public void setRadiolucentBoneDisease(SymptomState radiolucentBoneDisease) {
		this.radiolucentBoneDisease = radiolucentBoneDisease;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCongenitalHeartDisease() {
		return congenitalHeartDisease;
	}

	public void setCongenitalHeartDisease(SymptomState congenitalHeartDisease) {
		this.congenitalHeartDisease = congenitalHeartDisease;
	}

	@Enumerated(EnumType.STRING)
	public CongenitalHeartDiseaseType getCongenitalHeartDiseaseType() {
		return congenitalHeartDiseaseType;
	}

	public void setCongenitalHeartDiseaseType(CongenitalHeartDiseaseType congenitalHeartDiseaseType) {
		this.congenitalHeartDiseaseType = congenitalHeartDiseaseType;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getCongenitalHeartDiseaseDetails() {
		return congenitalHeartDiseaseDetails;
	}

	public void setCongenitalHeartDiseaseDetails(String congenitalHeartDiseaseDetails) {
		this.congenitalHeartDiseaseDetails = congenitalHeartDiseaseDetails;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHydrophobia() {
		return hydrophobia;
	}

	public void setHydrophobia(SymptomState hydrophobia) {
		this.hydrophobia = hydrophobia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOpisthotonus() {
		return opisthotonus;
	}

	public void setOpisthotonus(SymptomState opisthotonus) {
		this.opisthotonus = opisthotonus;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAnxietyStates() {
		return anxietyStates;
	}

	public void setAnxietyStates(SymptomState anxietyStates) {
		this.anxietyStates = anxietyStates;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDelirium() {
		return delirium;
	}

	public void setDelirium(SymptomState delirium) {
		this.delirium = delirium;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUproariousness() {
		return uproariousness;
	}

	public void setUproariousness(SymptomState uproariousness) {
		this.uproariousness = uproariousness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getParesthesiaAroundWound() {
		return paresthesiaAroundWound;
	}

	public void setParesthesiaAroundWound(SymptomState paresthesiaAroundWound) {
		this.paresthesiaAroundWound = paresthesiaAroundWound;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getExcessSalivation() {
		return excessSalivation;
	}

	public void setExcessSalivation(SymptomState excessSalivation) {
		this.excessSalivation = excessSalivation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getInsomnia() {
		return insomnia;
	}

	public void setInsomnia(SymptomState insomnia) {
		this.insomnia = insomnia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getParalysis() {
		return paralysis;
	}

	public void setParalysis(SymptomState paralysis) {
		this.paralysis = paralysis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getExcitation() {
		return excitation;
	}

	public void setExcitation(SymptomState excitation) {
		this.excitation = excitation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDysphagia() {
		return dysphagia;
	}

	public void setDysphagia(SymptomState dysphagia) {
		this.dysphagia = dysphagia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAerophobia() {
		return aerophobia;
	}

	public void setAerophobia(SymptomState aerophobia) {
		this.aerophobia = aerophobia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHyperactivity() {
		return hyperactivity;
	}

	public void setHyperactivity(SymptomState hyperactivity) {
		this.hyperactivity = hyperactivity;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getParesis() {
		return paresis;
	}

	public void setParesis(SymptomState paresis) {
		this.paresis = paresis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAgitation() {
		return agitation;
	}

	public void setAgitation(SymptomState agitation) {
		this.agitation = agitation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAscendingFlaccidParalysis() {
		return ascendingFlaccidParalysis;
	}

	public void setAscendingFlaccidParalysis(SymptomState ascendingFlaccidParalysis) {
		this.ascendingFlaccidParalysis = ascendingFlaccidParalysis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getErraticBehaviour() {
		return erraticBehaviour;
	}

	public void setErraticBehaviour(SymptomState erraticBehaviour) {
		this.erraticBehaviour = erraticBehaviour;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getComa() {
		return coma;
	}

	public void setComa(SymptomState coma) {
		this.coma = coma;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFluidInLungCavityAuscultation() {
		return fluidInLungCavityAuscultation;
	}

	public void setFluidInLungCavityAuscultation(SymptomState fluidInLungCavityAuscultation) {
		this.fluidInLungCavityAuscultation = fluidInLungCavityAuscultation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFluidInLungCavityXray() {
		return fluidInLungCavityXray;
	}

	public void setFluidInLungCavityXray(SymptomState fluidInLungCavityXray) {
		this.fluidInLungCavityXray = fluidInLungCavityXray;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAbnormalLungXrayFindings() {
		return abnormalLungXrayFindings;
	}

	public void setAbnormalLungXrayFindings(SymptomState abnormalLungXrayFindings) {
		this.abnormalLungXrayFindings = abnormalLungXrayFindings;
	}

	// #13399 - deprecated, replaced by conjunctivitis
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getConjunctivalInjection() {
		return conjunctivalInjection;
	}

	@Deprecated
	public void setConjunctivalInjection(SymptomState conjunctivalInjection) {
		this.conjunctivalInjection = conjunctivalInjection;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAcuteRespiratoryDistressSyndrome() {
		return acuteRespiratoryDistressSyndrome;
	}

	public void setAcuteRespiratoryDistressSyndrome(SymptomState acuteRespiratoryDistressSyndrome) {
		this.acuteRespiratoryDistressSyndrome = acuteRespiratoryDistressSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPneumoniaClinicalOrRadiologic() {
		return pneumoniaClinicalOrRadiologic;
	}

	public void setPneumoniaClinicalOrRadiologic(SymptomState pneumoniaClinicalOrRadiologic) {
		this.pneumoniaClinicalOrRadiologic = pneumoniaClinicalOrRadiologic;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getSymptomsComments() {
		return symptomsComments;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLossOfTaste() {
		return lossOfTaste;
	}

	public void setLossOfTaste(SymptomState lossOfTaste) {
		this.lossOfTaste = lossOfTaste;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLossOfSmell() {
		return lossOfSmell;
	}

	public void setLossOfSmell(SymptomState lossOfSmell) {
		this.lossOfSmell = lossOfSmell;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLymphadenopathy() {
		return lymphadenopathy;
	}

	public void setLymphadenopathy(SymptomState lymphadenopathy) {
		this.lymphadenopathy = lymphadenopathy;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getWheezing() {
		return wheezing;
	}

	public void setWheezing(SymptomState wheezing) {
		this.wheezing = wheezing;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSkinUlcers() {
		return skinUlcers;
	}

	public void setSkinUlcers(SymptomState skinUlcers) {
		this.skinUlcers = skinUlcers;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getInabilityToWalk() {
		return inabilityToWalk;
	}

	public void setInabilityToWalk(SymptomState inabilityToWalk) {
		this.inabilityToWalk = inabilityToWalk;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getInDrawingOfChestWall() {
		return inDrawingOfChestWall;
	}

	public void setInDrawingOfChestWall(SymptomState inDrawingOfChestWall) {
		this.inDrawingOfChestWall = inDrawingOfChestWall;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCoughWithSputum() {
		return coughWithSputum;
	}

	public void setCoughWithSputum(SymptomState coughWithSputum) {
		this.coughWithSputum = coughWithSputum;
	}

	// #13399 - deprecated, replaced by coughingBlood
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getCoughWithHeamoptysis() {
		return coughWithHeamoptysis;
	}

	@Deprecated
	public void setCoughWithHeamoptysis(SymptomState coughWithHeamoptysis) {
		this.coughWithHeamoptysis = coughWithHeamoptysis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRespiratoryDiseaseVentilation() {
		return respiratoryDiseaseVentilation;
	}

	public void setRespiratoryDiseaseVentilation(SymptomState respiratoryDiseaseVentilation) {
		this.respiratoryDiseaseVentilation = respiratoryDiseaseVentilation;
	}

	// #13399 - deprecated, replaced by malaise
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getFeelingIll() {
		return feelingIll;
	}

	@Deprecated
	public void setFeelingIll(SymptomState feelingIll) {
		this.feelingIll = feelingIll;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getShivering() {
		return shivering;
	}

	public void setShivering(SymptomState shivering) {
		this.shivering = shivering;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFastHeartRate() {
		return fastHeartRate;
	}

	public void setFastHeartRate(SymptomState fastHeartRate) {
		this.fastHeartRate = fastHeartRate;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOxygenSaturationLower94() {
		return oxygenSaturationLower94;
	}

	public void setOxygenSaturationLower94(SymptomState oxygenSaturationLower94) {
		this.oxygenSaturationLower94 = oxygenSaturationLower94;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFeverishFeeling() {
		return feverishFeeling;
	}

	public void setFeverishFeeling(SymptomState feverishFeeling) {
		this.feverishFeeling = feverishFeeling;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getWeakness() {
		return weakness;
	}

	public void setWeakness(SymptomState weakness) {
		this.weakness = weakness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFatigue() {
		return fatigue;
	}

	public void setFatigue(SymptomState fatigue) {
		this.fatigue = fatigue;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCoughWithoutSputum() {
		return coughWithoutSputum;
	}

	public void setCoughWithoutSputum(SymptomState coughWithoutSputum) {
		this.coughWithoutSputum = coughWithoutSputum;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBreathlessness() {
		return breathlessness;
	}

	public void setBreathlessness(SymptomState breathlessness) {
		this.breathlessness = breathlessness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getChestPressure() {
		return chestPressure;
	}

	public void setChestPressure(SymptomState chestPressure) {
		this.chestPressure = chestPressure;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBlueLips() {
		return blueLips;
	}

	public void setBlueLips(SymptomState blueLips) {
		this.blueLips = blueLips;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloodCirculationProblems() {
		return bloodCirculationProblems;
	}

	public void setBloodCirculationProblems(SymptomState bloodCirculationProblems) {
		this.bloodCirculationProblems = bloodCirculationProblems;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPalpitations() {
		return palpitations;
	}

	public void setPalpitations(SymptomState palpitations) {
		this.palpitations = palpitations;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDizzinessStandingUp() {
		return dizzinessStandingUp;
	}

	public void setDizzinessStandingUp(SymptomState dizzinessStandingUp) {
		this.dizzinessStandingUp = dizzinessStandingUp;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHighOrLowBloodPressure() {
		return highOrLowBloodPressure;
	}

	public void setHighOrLowBloodPressure(SymptomState highOrLowBloodPressure) {
		this.highOrLowBloodPressure = highOrLowBloodPressure;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUrinaryRetention() {
		return urinaryRetention;
	}

	public void setUrinaryRetention(SymptomState urinaryRetention) {
		this.urinaryRetention = urinaryRetention;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherComplications() {
		return otherComplications;
	}

	public void setOtherComplications(SymptomState otherComplications) {
		this.otherComplications = otherComplications;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherComplicationsText() {
		return otherComplicationsText;
	}

	public void setOtherComplicationsText(String otherComplicationsText) {
		this.otherComplicationsText = otherComplicationsText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAsymptomatic() {
		return asymptomatic;
	}

	public void setAsymptomatic(SymptomState asymptomatic) {
		this.asymptomatic = asymptomatic;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHemorrhagicRash() {
		return hemorrhagicRash;
	}

	public void setHemorrhagicRash(SymptomState hemorrhagicRash) {
		this.hemorrhagicRash = hemorrhagicRash;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getArthritis() {
		return arthritis;
	}

	public void setArthritis(SymptomState arthritis) {
		this.arthritis = arthritis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMeningitis() {
		return meningitis;
	}

	public void setMeningitis(SymptomState meningitis) {
		this.meningitis = meningitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherClinicalPresentation() {
		return otherClinicalPresentation;
	}

	public void setOtherClinicalPresentation(SymptomState otherClinicalPresentation) {
		this.otherClinicalPresentation = otherClinicalPresentation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherClinicalPresentationText() {
		return otherClinicalPresentationText;
	}

	public void setOtherClinicalPresentationText(String otherClinicalPresentationText) {
		this.otherClinicalPresentationText = otherClinicalPresentationText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSepticaemia() {
		return septicaemia;
	}

	public void setSepticaemia(SymptomState septicaemia) {
		this.septicaemia = septicaemia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getApnoea() {
		return apnoea;
	}

	public void setApnoea(SymptomState apnoea) {
		this.apnoea = apnoea;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getWhoopSound() {
		return whoopSound;
	}

	public void setWhoopSound(SymptomState whoopSound) {
		this.whoopSound = whoopSound;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCoughingBouts() {
		return coughingBouts;
	}

	public void setCoughingBouts(SymptomState coughingBouts) {
		this.coughingBouts = coughingBouts;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCoughsProvokeVomiting() {
		return coughsProvokeVomiting;
	}

	public void setCoughsProvokeVomiting(SymptomState coughsProvokeVomiting) {
		this.coughsProvokeVomiting = coughsProvokeVomiting;
	}

	@Enumerated(EnumType.STRING)
	public DiagnosisType getDiagnosis() {
		return diagnosis;
	}

	public void setDiagnosis(DiagnosisType diagnosis) {
		this.diagnosis = diagnosis;
	}

	@Enumerated(EnumType.STRING)
	public InfectionSite getMajorSite() {
		return majorSite;
	}

	public void setMajorSite(InfectionSite majorSite) {
		this.majorSite = majorSite;
	}

	public String getOtherMajorSiteDetails() {
		return otherMajorSiteDetails;
	}

	public void setOtherMajorSiteDetails(String otherMajorSiteDetails) {
		this.otherMajorSiteDetails = otherMajorSiteDetails;
	}

	@Enumerated(EnumType.STRING)
	public InfectionSite getMinorSite() {
		return minorSite;
	}

	public void setMinorSite(InfectionSite minorSite) {
		this.minorSite = minorSite;
	}

	public String getOtherMinorSiteDetails() {
		return otherMinorSiteDetails;
	}

	public void setOtherMinorSiteDetails(String otherMinorSiteDetails) {
		this.otherMinorSiteDetails = otherMinorSiteDetails;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getDateOfOnsetKnown() {
		return dateOfOnsetKnown;
	}

	public void setDateOfOnsetKnown(YesNoUnknown dateOfOnsetKnown) {
		this.dateOfOnsetKnown = dateOfOnsetKnown;
	}

	@Enumerated(EnumType.STRING)
	public ClinicalPresentationStatus getClinicalPresentationStatus() {
		return clinicalPresentationStatus;
	}

	public void setClinicalPresentationStatus(ClinicalPresentationStatus clinicalPresentationStatus) {
		this.clinicalPresentationStatus = clinicalPresentationStatus;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNocturnalCough() {
		return nocturnalCough;
	}

	public void setNocturnalCough(SymptomState nocturnalCough) {
		this.nocturnalCough = nocturnalCough;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnknownSymptom() {
		return unknownSymptom;
	}

	public void setUnknownSymptom(SymptomState unknownSymptom) {
		this.unknownSymptom = unknownSymptom;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDifficultyBreathingDuringMeals() {
		return difficultyBreathingDuringMeals;
	}

	public void setDifficultyBreathingDuringMeals(SymptomState difficultyBreathingDuringMeals) {
		this.difficultyBreathingDuringMeals = difficultyBreathingDuringMeals;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getParadoxicalBreathing() {
		return paradoxicalBreathing;
	}

	public void setParadoxicalBreathing(SymptomState paradoxicalBreathing) {
		this.paradoxicalBreathing = paradoxicalBreathing;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRespiratoryFatigue() {
		return respiratoryFatigue;
	}

	public void setRespiratoryFatigue(SymptomState respiratoryFatigue) {
		this.respiratoryFatigue = respiratoryFatigue;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getParentTimeOffWork() {
		return parentTimeOffWork;
	}

	public void setParentTimeOffWork(YesNoUnknown parentTimeOffWork) {
		this.parentTimeOffWork = parentTimeOffWork;
	}

	public Float getTimeOffWorkDays() {
		return timeOffWorkDays;
	}

	public void setTimeOffWorkDays(Float timeOffWorkDays) {
		this.timeOffWorkDays = timeOffWorkDays;
	}

	public Date getSkinRashOnsetDate() {
		return skinRashOnsetDate;
	}

	public void setSkinRashOnsetDate(Date skinRashOnsetDate) {
		this.skinRashOnsetDate = skinRashOnsetDate;
	}

	// #13399 - deprecated, replaced by encephalitis
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getAcuteEncephalitis() {
		return acuteEncephalitis;
	}

	@Deprecated
	public void setAcuteEncephalitis(SymptomState acuteEncephalitis) {
		this.acuteEncephalitis = acuteEncephalitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEggyBurps() {
		return eggyBurps;
	}

	public void setEggyBurps(SymptomState eggyBurps) {
		this.eggyBurps = eggyBurps;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getWeightLoss() {
		return weightLoss;
	}

	public void setWeightLoss(SymptomState weightLoss) {
		this.weightLoss = weightLoss;
	}

	public Float getWeightLossAmount() {
		return weightLossAmount;
	}

	public void setWeightLossAmount(Float weightLossAmount) {
		this.weightLossAmount = weightLossAmount;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSymptomCurrentStatus() {
		return symptomCurrentStatus;
	}

	public void setSymptomCurrentStatus(SymptomState symptomCurrentStatus) {
		this.symptomCurrentStatus = symptomCurrentStatus;
	}

	public Integer getDurationOfSymptoms() {
		return durationOfSymptoms;
	}

	public void setDurationOfSymptoms(Integer durationOfSymptoms) {
		this.durationOfSymptoms = durationOfSymptoms;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getReoccurrence() {
		return reoccurrence;
	}

	public void setReoccurrence(SymptomState reoccurrence) {
		this.reoccurrence = reoccurrence;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOvernightStayRequired() {
		return overnightStayRequired;
	}

	public void setOvernightStayRequired(SymptomState overnightStayRequired) {
		this.overnightStayRequired = overnightStayRequired;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloating() {
		return bloating;
	}

	public void setBloating(SymptomState bloating) {
		this.bloating = bloating;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getClammySkin() {
		return clammySkin;
	}

	public void setClammySkin(SymptomState clammySkin) {
		this.clammySkin = clammySkin;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getColdSkin() {
		return coldSkin;
	}

	public void setColdSkin(SymptomState coldSkin) {
		this.coldSkin = coldSkin;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEncephalitis() {
		return encephalitis;
	}

	public void setEncephalitis(SymptomState encephalitis) {
		this.encephalitis = encephalitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGuillainBarreSyndrome() {
		return guillainBarreSyndrome;
	}

	public void setGuillainBarreSyndrome(SymptomState guillainBarreSyndrome) {
		this.guillainBarreSyndrome = guillainBarreSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLethargy() {
		return lethargy;
	}

	public void setLethargy(SymptomState lethargy) {
		this.lethargy = lethargy;
	}

	// #13399 - deprecated, replaced by confusedDisoriented
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getConfusion() {
		return confusion;
	}

	@Deprecated
	public void setConfusion(SymptomState confusion) {
		this.confusion = confusion;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPersistentVomiting() {
		return persistentVomiting;
	}

	public void setPersistentVomiting(SymptomState persistentVomiting) {
		this.persistentVomiting = persistentVomiting;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRestlessness() {
		return restlessness;
	}

	public void setRestlessness(SymptomState restlessness) {
		this.restlessness = restlessness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAcuteBleeding() {
		return acuteBleeding;
	}

	public void setAcuteBleeding(SymptomState acuteBleeding) {
		this.acuteBleeding = acuteBleeding;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSevereOrganImpairment() {
		return severeOrganImpairment;
	}

	public void setSevereOrganImpairment(SymptomState severeOrganImpairment) {
		this.severeOrganImpairment = severeOrganImpairment;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPlasmaLeakageSign() {
		return plasmaLeakageSign;
	}

	public void setPlasmaLeakageSign(SymptomState plasmaLeakageSign) {
		this.plasmaLeakageSign = plasmaLeakageSign;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPolydipsia() {
		return polydipsia;
	}

	public void setPolydipsia(SymptomState polydipsia) {
		this.polydipsia = polydipsia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSyndromicFlu() {
		return syndromicFlu;
	}

	public void setSyndromicFlu(SymptomState syndromicFlu) {
		this.syndromicFlu = syndromicFlu;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAnemia() {
		return anemia;
	}

	public void setAnemia(SymptomState anemia) {
		this.anemia = anemia;
	}

	// #13399 - deprecated, replaced by alteredConsciousness
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getAlteredLevelOfConsciousness() {
		return alteredLevelOfConsciousness;
	}

	@Deprecated
	public void setAlteredLevelOfConsciousness(SymptomState alteredLevelOfConsciousness) {
		this.alteredLevelOfConsciousness = alteredLevelOfConsciousness;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSevereAnemia() {
		return severeAnemia;
	}

	public void setSevereAnemia(SymptomState severeAnemia) {
		this.severeAnemia = severeAnemia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMetabolicAcidosis() {
		return metabolicAcidosis;
	}

	public void setMetabolicAcidosis(SymptomState metabolicAcidosis) {
		this.metabolicAcidosis = metabolicAcidosis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAcuteKidneyFailure() {
		return acuteKidneyFailure;
	}

	public void setAcuteKidneyFailure(SymptomState acuteKidneyFailure) {
		this.acuteKidneyFailure = acuteKidneyFailure;
	}

	@Enumerated(EnumType.STRING)
	public ClinicalManifestation getClinicalManifestation() {
		return clinicalManifestation;
	}

	public void setClinicalManifestation(ClinicalManifestation clinicalManifestation) {
		this.clinicalManifestation = clinicalManifestation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getClinicalManifestationText() {
		return clinicalManifestationText;
	}

	public void setClinicalManifestationText(String clinicalManifestationText) {
		this.clinicalManifestationText = clinicalManifestationText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCerebralMalaria() {
		return cerebralMalaria;
	}

	public void setCerebralMalaria(SymptomState cerebralMalaria) {
		this.cerebralMalaria = cerebralMalaria;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getScantHemorrhage() {
		return scantHemorrhage;
	}

	public void setScantHemorrhage(SymptomState scantHemorrhage) {
		this.scantHemorrhage = scantHemorrhage;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getOtherNeurologicalSymptoms() {
		return otherNeurologicalSymptoms;
	}

	public void setOtherNeurologicalSymptoms(YesNoUnknown otherNeurologicalSymptoms) {
		this.otherNeurologicalSymptoms = otherNeurologicalSymptoms;
	}

	public String getOtherNeurologicalSymptomsText() {
		return otherNeurologicalSymptomsText;
	}

	public void setOtherNeurologicalSymptomsText(String otherNeurologicalSymptomsText) {
		this.otherNeurologicalSymptomsText = otherNeurologicalSymptomsText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDisseminatedIntraVascularCoagulation() {
		return disseminatedIntraVascularCoagulation;
	}

	public void setDisseminatedIntraVascularCoagulation(SymptomState disseminatedIntraVascularCoagulation) {
		this.disseminatedIntraVascularCoagulation = disseminatedIntraVascularCoagulation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConstipation() {
		return constipation;
	}

	public void setConstipation(SymptomState constipation) {
		this.constipation = constipation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getDysuria() {
		return dysuria;
	}

	public void setDysuria(SymptomState dysuria) {
		this.dysuria = dysuria;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEyeIrritation() {
		return eyeIrritation;
	}

	public void setEyeIrritation(SymptomState eyeIrritation) {
		this.eyeIrritation = eyeIrritation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getFatalRisk() {
		return fatalRisk;
	}

	public void setFatalRisk(SymptomState fatalRisk) {
		this.fatalRisk = fatalRisk;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getTenesmus() {
		return tenesmus;
	}

	public void setTenesmus(SymptomState tenesmus) {
		this.tenesmus = tenesmus;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHaemolyticUremicSyndrome() {
		return haemolyticUremicSyndrome;
	}

	public void setHaemolyticUremicSyndrome(SymptomState haemolyticUremicSyndrome) {
		this.haemolyticUremicSyndrome = haemolyticUremicSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBloodyDiarrhea() {
		return bloodyDiarrhea;
	}

	public void setBloodyDiarrhea(SymptomState bloodyDiarrhea) {
		this.bloodyDiarrhea = bloodyDiarrhea;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getWateryDiarrhea() {
		return wateryDiarrhea;
	}

	public void setWateryDiarrhea(SymptomState wateryDiarrhea) {
		this.wateryDiarrhea = wateryDiarrhea;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPatchyAlopecia() {
		return patchyAlopecia;
	}

	public void setPatchyAlopecia(SymptomState patchyAlopecia) {
		this.patchyAlopecia = patchyAlopecia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getChancre() {
		return chancre;
	}

	public void setChancre(SymptomState chancre) {
		this.chancre = chancre;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCondylomaVenereum() {
		return condylomaVenereum;
	}

	public void setCondylomaVenereum(SymptomState condylomaVenereum) {
		this.condylomaVenereum = condylomaVenereum;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMucousPatches() {
		return mucousPatches;
	}

	public void setMucousPatches(SymptomState mucousPatches) {
		this.mucousPatches = mucousPatches;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGeneralizedLymphadenopathy() {
		return generalizedLymphadenopathy;
	}

	public void setGeneralizedLymphadenopathy(SymptomState generalizedLymphadenopathy) {
		this.generalizedLymphadenopathy = generalizedLymphadenopathy;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOcularManifestations() {
		return ocularManifestations;
	}

	public void setOcularManifestations(SymptomState ocularManifestations) {
		this.ocularManifestations = ocularManifestations;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNeurologicalManifestations() {
		return neurologicalManifestations;
	}

	public void setNeurologicalManifestations(SymptomState neurologicalManifestations) {
		this.neurologicalManifestations = neurologicalManifestations;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCondylomaLata() {
		return condylomaLata;
	}

	public void setCondylomaLata(SymptomState condylomaLata) {
		this.condylomaLata = condylomaLata;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getBonyAbnormalities() {
		return bonyAbnormalities;
	}

	public void setBonyAbnormalities(SymptomState bonyAbnormalities) {
		this.bonyAbnormalities = bonyAbnormalities;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPseudoparalysis() {
		return pseudoparalysis;
	}

	public void setPseudoparalysis(SymptomState pseudoparalysis) {
		this.pseudoparalysis = pseudoparalysis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRefractoryRhinitis() {
		return refractoryRhinitis;
	}

	public void setRefractoryRhinitis(SymptomState refractoryRhinitis) {
		this.refractoryRhinitis = refractoryRhinitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCentralNervousSystemDamage() {
		return centralNervousSystemDamage;
	}

	public void setCentralNervousSystemDamage(SymptomState centralNervousSystemDamage) {
		this.centralNervousSystemDamage = centralNervousSystemDamage;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMalnutrition() {
		return malnutrition;
	}

	public void setMalnutrition(SymptomState malnutrition) {
		this.malnutrition = malnutrition;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNephroticSyndrome() {
		return nephroticSyndrome;
	}

	public void setNephroticSyndrome(SymptomState nephroticSyndrome) {
		this.nephroticSyndrome = nephroticSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getArthralgia() {
		return arthralgia;
	}

	public void setArthralgia(SymptomState arthralgia) {
		this.arthralgia = arthralgia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHepatomegaly() {
		return hepatomegaly;
	}

	public void setHepatomegaly(SymptomState hepatomegaly) {
		this.hepatomegaly = hepatomegaly;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getHepatosplenomegaly() {
		return hepatosplenomegaly;
	}

	public void setHepatosplenomegaly(SymptomState hepatosplenomegaly) {
		this.hepatosplenomegaly = hepatosplenomegaly;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getLowGradeFever() {
		return lowGradeFever;
	}

	public void setLowGradeFever(SymptomState lowGradeFever) {
		this.lowGradeFever = lowGradeFever;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getMucocutaneousLesion() {
		return mucocutaneousLesion;
	}

	public void setMucocutaneousLesion(SymptomState mucocutaneousLesion) {
		this.mucocutaneousLesion = mucocutaneousLesion;
	}

	// #13399 - deprecated, replaced by skinRash
	@Deprecated
	@Enumerated(EnumType.STRING)
	public SymptomState getMaculopapularRash() {
		return maculopapularRash;
	}

	@Deprecated
	public void setMaculopapularRash(SymptomState maculopapularRash) {
		this.maculopapularRash = maculopapularRash;
	}

	@Convert(converter = SyphilisInfectionSiteSetConverter.class)
	public Set<SyphilisInfectionSite> getSyphilisInfectionSites() {
		return syphilisInfectionSites;
	}

	public void setSyphilisInfectionSites(Set<SyphilisInfectionSite> syphilisInfectionSites) {
		this.syphilisInfectionSites = syphilisInfectionSites;
	}

	@Enumerated(EnumType.STRING)
	public SyphilisStage getSyphilisStage() {
		return syphilisStage;
	}

	public void setSyphilisStage(SyphilisStage syphilisStage) {
		this.syphilisStage = syphilisStage;
	}

	@Enumerated(EnumType.STRING)
	public SyphilisInfectiousness getSyphilisInfectiousness() {
		return syphilisInfectiousness;
	}

	public void setSyphilisInfectiousness(SyphilisInfectiousness syphilisInfectiousness) {
		this.syphilisInfectiousness = syphilisInfectiousness;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getClinicalCriteriaMet() {
		return clinicalCriteriaMet;
	}

	public void setClinicalCriteriaMet(YesNoUnknown clinicalCriteriaMet) {
		this.clinicalCriteriaMet = clinicalCriteriaMet;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPseudoAppendicularSyndrome() {
		return pseudoAppendicularSyndrome;
	}

	public void setPseudoAppendicularSyndrome(SymptomState pseudoAppendicularSyndrome) {
		this.pseudoAppendicularSyndrome = pseudoAppendicularSyndrome;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNecrotizingEnterocolitis() {
		return necrotizingEnterocolitis;
	}

	public void setNecrotizingEnterocolitis(SymptomState necrotizingEnterocolitis) {
		this.necrotizingEnterocolitis = necrotizingEnterocolitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getReactiveArthritis() {
		return reactiveArthritis;
	}

	public void setReactiveArthritis(SymptomState reactiveArthritis) {
		this.reactiveArthritis = reactiveArthritis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getErythemaNodosum() {
		return erythemaNodosum;
	}

	public void setErythemaNodosum(SymptomState erythemaNodosum) {
		this.erythemaNodosum = erythemaNodosum;
	}

	@Temporal(TemporalType.TIMESTAMP)
	public Date getSymptomEndDate() {
		return symptomEndDate;
	}

	public void setSymptomEndDate(Date symptomEndDate) {
		this.symptomEndDate = symptomEndDate;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getSalivarySwelling() {
		return salivarySwelling;
	}

	public void setSalivarySwelling(SymptomState salivarySwelling) {
		this.salivarySwelling = salivarySwelling;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOrchitis() {
		return orchitis;
	}

	public void setOrchitis(SymptomState orchitis) {
		this.orchitis = orchitis;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getNoComplications() {
		return noComplications;
	}

	public void setNoComplications(YesNoUnknown noComplications) {
		this.noComplications = noComplications;
	}

	@Enumerated(EnumType.STRING)
	public YesNoUnknown getUnknownComplications() {
		return unknownComplications;
	}

	public void setUnknownComplications(YesNoUnknown unknownComplications) {
		this.unknownComplications = unknownComplications;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPancreatitis() {
		return pancreatitis;
	}

	public void setPancreatitis(SymptomState pancreatitis) {
		this.pancreatitis = pancreatitis;
	}

	/**
	 * Replaced by getOtherClinicalPresentation.
	 * 
	 * @deprecated replaced by getOtherClinicalPresentation
	 */
	@Deprecated(forRemoval = true)
	@Enumerated(EnumType.STRING)
	public YesNoUnknown getOtherGeneralSymptoms() {
		return otherGeneralSymptoms;
	}

	/**
	 * Replaced by setOtherClinicalPresentation.
	 * 
	 * @deprecated replaced by setOtherClinicalPresentation
	 */
	@Deprecated(forRemoval = true)
	public void setOtherGeneralSymptoms(YesNoUnknown otherGeneralSymptoms) {
		this.otherGeneralSymptoms = otherGeneralSymptoms;
	}

	/**
	 * Replaced by getOtherClinicalPresentationText.
	 * 
	 * @deprecated replaced by getOtherClinicalPresentationText
	 */
	@Deprecated(forRemoval = true)
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherGeneralSymptomsText() {
		return otherGeneralSymptomsText;
	}

	/**
	 * Replaced by setOtherClinicalPresentationText.
	 * 
	 * @deprecated replaced by setOtherClinicalPresentationText
	 */
	@Deprecated(forRemoval = true)

	public void setOtherGeneralSymptomsText(String otherGeneralSymptomsText) {
		this.otherGeneralSymptomsText = otherGeneralSymptomsText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConjunctivalPresentation() {
		return conjunctivalPresentation;
	}

	public void setConjunctivalPresentation(SymptomState conjunctivalPresentation) {
		this.conjunctivalPresentation = conjunctivalPresentation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCutaneousPresentation() {
		return cutaneousPresentation;
	}

	public void setCutaneousPresentation(SymptomState cutaneousPresentation) {
		this.cutaneousPresentation = cutaneousPresentation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGenitalPresentation() {
		return genitalPresentation;
	}

	public void setGenitalPresentation(SymptomState genitalPresentation) {
		this.genitalPresentation = genitalPresentation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNasalDischargeClearToBloody() {
		return nasalDischargeClearToBloody;
	}

	public void setNasalDischargeClearToBloody(SymptomState nasalDischargeClearToBloody) {
		this.nasalDischargeClearToBloody = nasalDischargeClearToBloody;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherClinicalCriteria() {
		return otherClinicalCriteria;
	}

	public void setOtherClinicalCriteria(SymptomState otherClinicalCriteria) {
		this.otherClinicalCriteria = otherClinicalCriteria;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherClinicalCriteriaText() {
		return otherClinicalCriteriaText;
	}

	public void setOtherClinicalCriteriaText(String otherClinicalCriteriaText) {
		this.otherClinicalCriteriaText = otherClinicalCriteriaText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRespiratoryAndCutaneousPresentation() {
		return respiratoryAndCutaneousPresentation;
	}

	public void setRespiratoryAndCutaneousPresentation(SymptomState respiratoryAndCutaneousPresentation) {
		this.respiratoryAndCutaneousPresentation = respiratoryAndCutaneousPresentation;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRespiratoryWithMembrane() {
		return respiratoryWithMembrane;
	}

	public void setRespiratoryWithMembrane(SymptomState respiratoryWithMembrane) {
		this.respiratoryWithMembrane = respiratoryWithMembrane;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getRespiratoryWithoutMembrane() {
		return respiratoryWithoutMembrane;
	}

	public void setRespiratoryWithoutMembrane(SymptomState respiratoryWithoutMembrane) {
		this.respiratoryWithoutMembrane = respiratoryWithoutMembrane;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnknownClinicalCriteria() {
		return unknownClinicalCriteria;
	}

	public void setUnknownClinicalCriteria(SymptomState unknownClinicalCriteria) {
		this.unknownClinicalCriteria = unknownClinicalCriteria;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNoComplicationDiagnosis() {
		return noComplicationDiagnosis;
	}

	public void setNoComplicationDiagnosis(SymptomState noComplicationDiagnosis) {
		this.noComplicationDiagnosis = noComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCardiacDisorder() {
		return cardiacDisorder;
	}

	public void setCardiacDisorder(SymptomState cardiacDisorder) {
		this.cardiacDisorder = cardiacDisorder;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNeurologicalComplicationDiagnosis() {
		return neurologicalComplicationDiagnosis;
	}

	public void setNeurologicalComplicationDiagnosis(SymptomState neurologicalComplicationDiagnosis) {
		this.neurologicalComplicationDiagnosis = neurologicalComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNeurologicalAndCardiacDisorder() {
		return neurologicalAndCardiacDisorder;
	}

	public void setNeurologicalAndCardiacDisorder(SymptomState neurologicalAndCardiacDisorder) {
		this.neurologicalAndCardiacDisorder = neurologicalAndCardiacDisorder;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getOtherComplicationDiagnosis() {
		return otherComplicationDiagnosis;
	}

	public void setOtherComplicationDiagnosis(SymptomState otherComplicationDiagnosis) {
		this.otherComplicationDiagnosis = otherComplicationDiagnosis;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getOtherComplicationDiagnosisText() {
		return otherComplicationDiagnosisText;
	}

	public void setOtherComplicationDiagnosisText(String otherComplicationDiagnosisText) {
		this.otherComplicationDiagnosisText = otherComplicationDiagnosisText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUnknownComplicationDiagnosis() {
		return unknownComplicationDiagnosis;
	}

	public void setUnknownComplicationDiagnosis(SymptomState unknownComplicationDiagnosis) {
		this.unknownComplicationDiagnosis = unknownComplicationDiagnosis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getCervicitis() {
		return cervicitis;
	}

	public void setCervicitis(SymptomState cervicitis) {
		this.cervicitis = cervicitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNewbornConjunctivitis() {
		return newbornConjunctivitis;
	}

	public void setNewbornConjunctivitis(SymptomState newbornConjunctivitis) {
		this.newbornConjunctivitis = newbornConjunctivitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getEpididymitis() {
		return epididymitis;
	}

	public void setEpididymitis(SymptomState epididymitis) {
		this.epididymitis = epididymitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getPelvicInflammatoryDisease() {
		return pelvicInflammatoryDisease;
	}

	public void setPelvicInflammatoryDisease(SymptomState pelvicInflammatoryDisease) {
		this.pelvicInflammatoryDisease = pelvicInflammatoryDisease;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getProctitis() {
		return proctitis;
	}

	public void setProctitis(SymptomState proctitis) {
		this.proctitis = proctitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getAcuteSalpingitis() {
		return acuteSalpingitis;
	}

	public void setAcuteSalpingitis(SymptomState acuteSalpingitis) {
		this.acuteSalpingitis = acuteSalpingitis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getUrethritis() {
		return urethritis;
	}

	public void setUrethritis(SymptomState urethritis) {
		this.urethritis = urethritis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteAnorectal() {
		return gonococcalInfectionSiteAnorectal;
	}

	public void setGonococcalInfectionSiteAnorectal(SymptomState gonococcalInfectionSiteAnorectal) {
		this.gonococcalInfectionSiteAnorectal = gonococcalInfectionSiteAnorectal;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteBlood() {
		return gonococcalInfectionSiteBlood;
	}

	public void setGonococcalInfectionSiteBlood(SymptomState gonococcalInfectionSiteBlood) {
		this.gonococcalInfectionSiteBlood = gonococcalInfectionSiteBlood;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteCerebrospinalFluid() {
		return gonococcalInfectionSiteCerebrospinalFluid;
	}

	public void setGonococcalInfectionSiteCerebrospinalFluid(SymptomState gonococcalInfectionSiteCerebrospinalFluid) {
		this.gonococcalInfectionSiteCerebrospinalFluid = gonococcalInfectionSiteCerebrospinalFluid;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteEye() {
		return gonococcalInfectionSiteEye;
	}

	public void setGonococcalInfectionSiteEye(SymptomState gonococcalInfectionSiteEye) {
		this.gonococcalInfectionSiteEye = gonococcalInfectionSiteEye;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteGenital() {
		return gonococcalInfectionSiteGenital;
	}

	public void setGonococcalInfectionSiteGenital(SymptomState gonococcalInfectionSiteGenital) {
		this.gonococcalInfectionSiteGenital = gonococcalInfectionSiteGenital;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteJointFluid() {
		return gonococcalInfectionSiteJointFluid;
	}

	public void setGonococcalInfectionSiteJointFluid(SymptomState gonococcalInfectionSiteJointFluid) {
		this.gonococcalInfectionSiteJointFluid = gonococcalInfectionSiteJointFluid;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSitePharyngeal() {
		return gonococcalInfectionSitePharyngeal;
	}

	public void setGonococcalInfectionSitePharyngeal(SymptomState gonococcalInfectionSitePharyngeal) {
		this.gonococcalInfectionSitePharyngeal = gonococcalInfectionSitePharyngeal;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteUnknown() {
		return gonococcalInfectionSiteUnknown;
	}

	public void setGonococcalInfectionSiteUnknown(SymptomState gonococcalInfectionSiteUnknown) {
		this.gonococcalInfectionSiteUnknown = gonococcalInfectionSiteUnknown;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getGonococcalInfectionSiteOther() {
		return gonococcalInfectionSiteOther;
	}

	public void setGonococcalInfectionSiteOther(SymptomState gonococcalInfectionSiteOther) {
		this.gonococcalInfectionSiteOther = gonococcalInfectionSiteOther;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getGonococcalInfectionSiteOtherText() {
		return gonococcalInfectionSiteOtherText;
	}

	public void setGonococcalInfectionSiteOtherText(String gonococcalInfectionSiteOtherText) {
		this.gonococcalInfectionSiteOtherText = gonococcalInfectionSiteOtherText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getNoConcurrentSti() {
		return noConcurrentSti;
	}

	public void setNoConcurrentSti(SymptomState noConcurrentSti) {
		this.noConcurrentSti = noConcurrentSti;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiChlamydia() {
		return concurrentStiChlamydia;
	}

	public void setConcurrentStiChlamydia(SymptomState concurrentStiChlamydia) {
		this.concurrentStiChlamydia = concurrentStiChlamydia;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiGenitalHerpes() {
		return concurrentStiGenitalHerpes;
	}

	public void setConcurrentStiGenitalHerpes(SymptomState concurrentStiGenitalHerpes) {
		this.concurrentStiGenitalHerpes = concurrentStiGenitalHerpes;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiLgv() {
		return concurrentStiLgv;
	}

	public void setConcurrentStiLgv(SymptomState concurrentStiLgv) {
		this.concurrentStiLgv = concurrentStiLgv;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiMycoplasmaGenitalium() {
		return concurrentStiMycoplasmaGenitalium;
	}

	public void setConcurrentStiMycoplasmaGenitalium(SymptomState concurrentStiMycoplasmaGenitalium) {
		this.concurrentStiMycoplasmaGenitalium = concurrentStiMycoplasmaGenitalium;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiInfectiousSyphilis() {
		return concurrentStiInfectiousSyphilis;
	}

	public void setConcurrentStiInfectiousSyphilis(SymptomState concurrentStiInfectiousSyphilis) {
		this.concurrentStiInfectiousSyphilis = concurrentStiInfectiousSyphilis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiTrichomonasVaginalis() {
		return concurrentStiTrichomonasVaginalis;
	}

	public void setConcurrentStiTrichomonasVaginalis(SymptomState concurrentStiTrichomonasVaginalis) {
		this.concurrentStiTrichomonasVaginalis = concurrentStiTrichomonasVaginalis;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiGenitalWarts() {
		return concurrentStiGenitalWarts;
	}

	public void setConcurrentStiGenitalWarts(SymptomState concurrentStiGenitalWarts) {
		this.concurrentStiGenitalWarts = concurrentStiGenitalWarts;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiOther() {
		return concurrentStiOther;
	}

	public void setConcurrentStiOther(SymptomState concurrentStiOther) {
		this.concurrentStiOther = concurrentStiOther;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getConcurrentStiOtherText() {
		return concurrentStiOtherText;
	}

	public void setConcurrentStiOtherText(String concurrentStiOtherText) {
		this.concurrentStiOtherText = concurrentStiOtherText;
	}

	@Enumerated(EnumType.STRING)
	public SymptomState getConcurrentStiUnknown() {
		return concurrentStiUnknown;
	}

	public void setConcurrentStiUnknown(SymptomState concurrentStiUnknown) {
		this.concurrentStiUnknown = concurrentStiUnknown;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	public String getSyphilisInfectionSiteOther() {
		return syphilisInfectionSiteOther;
	}

	public void setSyphilisInfectionSiteOther(String syphilisInfectionSiteOther) {
		this.syphilisInfectionSiteOther = syphilisInfectionSiteOther;
	}

	@Column(name = "additionalFields", columnDefinition = "jsonb")
	@Type(type = "jsonb")
	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
