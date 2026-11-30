package de.symeda.sormas.app.backend.parity;

import static de.symeda.sormas.app.backend.parity.ParityArea.PARENT_LINK_SET_BY_OWNER;
import static de.symeda.sormas.app.backend.parity.ParityArea.SERVER_IGNORES_IT;
import static de.symeda.sormas.app.backend.parity.ParityArea.area;

import java.util.Arrays;
import java.util.List;

import de.symeda.sormas.api.activityascase.ActivityAsCaseDto;
import de.symeda.sormas.api.campaign.data.CampaignFormDataDto;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.maternalhistory.MaternalHistoryDto;
import de.symeda.sormas.api.caze.porthealthinfo.PortHealthInfoDto;
import de.symeda.sormas.api.clinicalcourse.ClinicalCourseDto;
import de.symeda.sormas.api.clinicalcourse.ClinicalVisitDto;
import de.symeda.sormas.api.clinicalcourse.HealthConditionsDto;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.environment.EnvironmentDto;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleDto;
import de.symeda.sormas.api.epidata.EpiDataDto;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.hospitalization.HospitalizationDto;
import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.immunization.ImmunizationDto;
import de.symeda.sormas.api.location.LocationDto;
import de.symeda.sormas.api.person.PersonContactDetailDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.report.AggregateReportDto;
import de.symeda.sormas.api.report.WeeklyReportDto;
import de.symeda.sormas.api.report.WeeklyReportEntryDto;
import de.symeda.sormas.api.sample.AdditionalTestDto;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sormastosormas.SormasToSormasOriginInfoDto;
import de.symeda.sormas.api.symptoms.SymptomsDto;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TherapyDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.api.visit.VisitDto;
import de.symeda.sormas.app.backend.activityascase.ActivityAsCase;
import de.symeda.sormas.app.backend.campaign.data.CampaignFormData;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.caze.maternalhistory.MaternalHistory;
import de.symeda.sormas.app.backend.caze.porthealthinfo.PortHealthInfo;
import de.symeda.sormas.app.backend.clinicalcourse.ClinicalCourse;
import de.symeda.sormas.app.backend.clinicalcourse.ClinicalVisit;
import de.symeda.sormas.app.backend.clinicalcourse.HealthConditions;
import de.symeda.sormas.app.backend.contact.Contact;
import de.symeda.sormas.app.backend.environment.Environment;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSample;
import de.symeda.sormas.app.backend.epidata.EpiData;
import de.symeda.sormas.app.backend.event.Event;
import de.symeda.sormas.app.backend.event.EventParticipant;
import de.symeda.sormas.app.backend.exposure.Exposure;
import de.symeda.sormas.app.backend.hospitalization.Hospitalization;
import de.symeda.sormas.app.backend.hospitalization.PreviousHospitalization;
import de.symeda.sormas.app.backend.immunization.Immunization;
import de.symeda.sormas.app.backend.location.Location;
import de.symeda.sormas.app.backend.person.Person;
import de.symeda.sormas.app.backend.person.PersonContactDetail;
import de.symeda.sormas.app.backend.report.AggregateReport;
import de.symeda.sormas.app.backend.report.WeeklyReport;
import de.symeda.sormas.app.backend.report.WeeklyReportEntry;
import de.symeda.sormas.app.backend.sample.AdditionalTest;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.Sample;
import de.symeda.sormas.app.backend.sormastosormas.SormasToSormasOriginInfo;
import de.symeda.sormas.app.backend.symptoms.Symptoms;
import de.symeda.sormas.app.backend.task.Task;
import de.symeda.sormas.app.backend.therapy.Prescription;
import de.symeda.sormas.app.backend.therapy.Therapy;
import de.symeda.sormas.app.backend.therapy.Treatment;
import de.symeda.sormas.app.backend.vaccination.Vaccination;
import de.symeda.sormas.app.backend.visit.Visit;

public final class ParityAreas {

	public static final List<ParityArea> ALL = Arrays.asList(
		area(SymptomsDto.class, Symptoms.class)
			.gaps(
				"Task 5",
				"acuteBleeding", "acuteKidneyFailure", "acuteSalpingitis", "alteredLevelOfConsciousness", "anemia", "bloodyDiarrhea",
				"bonyAbnormalities", "bronchitis", "cardiacDisorder", "centralNervousSystemDamage", "cerebralMalaria", "cervicitis",
				"chancre", "clammySkin", "clinicalCriteriaMet", "clinicalManifestation", "clinicalManifestationText", "coldSkin",
				"concurrentStiChlamydia", "concurrentStiGenitalHerpes", "concurrentStiGenitalWarts", "concurrentStiInfectiousSyphilis",
				"concurrentStiLgv", "concurrentStiMycoplasmaGenitalium", "concurrentStiOther", "concurrentStiOtherText",
				"concurrentStiTrichomonasVaginalis", "concurrentStiUnknown", "condylomaLata", "condylomaVenereum", "confusion",
				"conjunctivalPresentation", "constipation", "cutaneousPresentation", "disseminatedIntraVascularCoagulation", "dysuria",
				"epididymitis", "erythemaNodosum", "eyeIrritation", "fatalRisk", "generalizedLymphadenopathy", "genitalPresentation",
				"gonococcalInfectionSiteAnorectal", "gonococcalInfectionSiteBlood", "gonococcalInfectionSiteCerebrospinalFluid",
				"gonococcalInfectionSiteEye", "gonococcalInfectionSiteGenital", "gonococcalInfectionSiteJointFluid",
				"gonococcalInfectionSiteOther", "gonococcalInfectionSiteOtherText", "gonococcalInfectionSitePharyngeal",
				"gonococcalInfectionSiteUnknown", "greggsTriad", "guillainBarreSyndrome", "haemolyticUremicSyndrome", "hepatitis",
				"hepatosplenomegaly", "lethargy", "lowBirthWeight", "lowGradeFever", "lymphadenopathyRetroauricular",
				"lymphadenopathySuboccipital", "maculopapularRash", "malnutrition", "metabolicAcidosis", "mucocutaneousLesion",
				"mucousPatches", "myocarditis", "nasalDischargeClearToBloody", "necrotizingEnterocolitis", "nephroticSyndrome",
				"neurologicalAndCardiacDisorder", "neurologicalComplicationDiagnosis", "neurologicalComplications",
				"neurologicalManifestations", "newbornConjunctivitis", "noComplicationDiagnosis", "noComplications", "noConcurrentSti",
				"ocularManifestations", "offsetDate", "orchitis", "otherClinicalCriteria", "otherClinicalCriteriaText",
				"otherClinicalPresentationText", "otherComplicationDiagnosis", "otherComplicationDiagnosisText", "otherGeneralSymptoms",
				"otherGeneralSymptomsText", "otherMajorSiteDetails", "otherMinorSiteDetails", "otherNeurologicalSymptoms",
				"otherNeurologicalSymptomsText", "pancreatitis", "patchyAlopecia", "pelvicInflammatoryDisease", "pericarditis",
				"persistentVomiting", "plasmaLeakageSign", "polydipsia", "proctitis", "pseudoAppendicularSyndrome", "pseudoparalysis",
				"reactiveArthritis", "refractoryRhinitis", "respiratoryAndCutaneousPresentation", "respiratoryWithMembrane",
				"respiratoryWithoutMembrane", "restlessness", "rubellaArthritis", "salivarySwelling", "scantHemorrhage", "severeAnemia",
				"severeOrganImpairment", "stillbornInfant", "symptomEndDate", "syndromicFlu", "syphilisInfectionSiteOther",
				"syphilisInfectionSites", "syphilisInfectiousness", "syphilisStage", "tenesmus", "thrombocytopenia",
				"thrombocytopenicPurpura", "unknownClinicalCriteria", "unknownClinicalPresentation", "unknownComplicationDiagnosis",
				"unknownComplications", "urethritis", "wateryDiarrhea")
			.roundTripGap("apnoea", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("arthritis", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("clinicalPresentationStatus", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("coughingBouts", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("coughsProvokeVomiting", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("dateOfOnsetKnown", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("diagnosis", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("difficultyBreathingDuringMeals", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("hemorrhagicRash", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("majorSite", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("meningitis", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("minorSite", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("nocturnalCough", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("otherClinicalPresentation", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("septicaemia", "column exists, SymptomsDtoHelper never maps it")
			.roundTripGap("whoopSound", "column exists, SymptomsDtoHelper never maps it")
			.build(),
		area(ExposureDto.class, Exposure.class)
			.gaps(
				"Task 6",
				"animalCategory", "animalCategoryDetails", "animalLocation", "animalLocationText", "childcareFacilityDetails",
				"conditionOfAnimal", "contactFactorDetails", "contactFactors", "domesticSwimming", "exposureCategory", "exposureComment",
				"exposureSetting", "exposureSettingDetails", "exposureSubSettingDetails", "fomiteTransmissionLocation",
				"healthcareAssociatedExposure", "internationalSwimming", "laboratoryAssociatedExposure", "prophylaxisAdherence",
				"prophylaxisAdherenceDetails", "protectiveMeasureDetails", "protectiveMeasures", "rawFoodContact", "rawFoodContactText",
				"sexualContact", "sexualExposureText", "shoppingForFoodDetails", "subSettings", "swimmingLocation", "swimmingLocationType",
				"symptomaticIndividualText", "travelAccommodation", "travelAccommodationType", "travelPurpose", "travelPurposeDetails",
				"typeOfChildcareFacility")
			.build(),
		area(EpiDataDto.class, EpiData.class)
			.gaps(
				"Task 6",
				"airportWorker", "caseImportedStatus", "clusterIdentifier", "clusterRelated", "clusterType", "clusterTypeText",
				"contactWithSexWorker", "contactWithSexWorkerOther", "country", "healthcareProfessional", "importedCase",
				"infectionSource", "infectionSourceText", "modeOfTransmission", "modeOfTransmissionType", "motherCitizenship",
				"motherCountryOfBirth", "otherDetails", "patientIllLocation", "placeOfInfection", "probableRouteOfTransmission",
				"probableRouteOfTransmissionOther", "residenceAtOnset", "residenceAtOnsetCountry", "sexWorker", "sexWorkerOther",
				"typeOfClinicalService")
			.build(),
		area(PathogenTestDto.class, PathogenTest.class)
			.gaps(
				"Task 7",
				"accessionNumber", "antibodyTitre", "avidityIndex", "avidityInterpretation", "avidityPerformed", "biotype", "biotypeText",
				"cgMlstCluster", "ctValueE", "ctValueN", "ctValueOrf1", "ctValueRdrp", "ctValueRdrpS", "ctValueS", "deleted",
				"deletionReason", "drugSusceptibility", "externalId", "externalOrderId", "genoType", "genoTypeText", "genogroup",
				"isoniazidResistant", "mlstSequenceType", "otherDeletionReason", "patternProfile", "performedByReferenceLaboratory",
				"porBAllele", "preliminary", "prescriberAddress", "prescriberCity", "prescriberCountry", "prescriberFirstName",
				"prescriberLastName", "prescriberPhoneNumber", "prescriberPhysicianCode", "prescriberPostalCode", "quantitativeBoolean",
				"quantitativeUnit", "quantitativeValue", "retestRequested", "rifampicinResistant", "rsvSubtype",
				"sequenceDataUploadedToPublicRepository", "sequenceId", "sequenceType", "seroConversion", "seroGroupSpecification",
				"seroGroupSpecificationText", "seroTypingMethod", "seroTypingMethodText", "serotypeText", "smearGrade", "specie",
				"specieText", "sraRunId", "strainCallStatus", "syphilisSerologyMethod", "syphilisSerologyMethodText", "targetTest",
				"targetTestText", "tbpBAllele", "testRunStatus", "testScale", "tubeAgTb1", "tubeAgTb1GT10", "tubeAgTb2", "tubeAgTb2GT10",
				"tubeMitogene", "tubeMitogeneGT10", "tubeNil", "tubeNilGT10", "virulenceGenesDetected", "westernBlotInterpretation",
				"wgsClusterId", "wgsPerformed")
			.build(),
		area(CaseDataDto.class, Case.class)
			.gaps(
				"Task 8",
				"caseReferenceDefinition", "caseReferenceNumber", "dateOther", "dateOtherDetails", "deleted", "deletionReason",
				"department", "diseaseSpecies", "dontShareWithReportingTool", "excludeFromReporting", "externalComments", "externalData",
				"followUpComment", "followUpStatus", "followUpUntil", "informationReliability", "nationalLevelDate", "notifier",
				"numberOfDoses", "otherDeletionReason", "otherDiagnosticCriteria", "overwriteFollowUpUntil", "postMortem",
				"previousQuarantineTo", "quarantineChangeComment", "radiographyCompatibility", "regionLevelDate", "reinfectionDetails",
				"reinfectionStatus", "sharedToCountry", "syphilisPresentation", "treatmentNotApplicable", "treatmentStartDate",
				"treatmentStarted", "vaccinationStatusDetails", "vaccinationStatusLastUpdated")
			.roundTripGap("caseOfficer", "column exists, CaseDtoHelper never maps it")
			.build(),
		area(ContactDto.class, Contact.class)
			.storedAs("caze", "caseUuid")
			.storedAs("resultingCase", "resultingCaseUuid")
			.exclude("ownershipHandedOver", SERVER_IGNORES_IT)
			.gaps(
				"Task 8",
				"caseReferenceNumber", "deleted", "deletionReason", "diseaseVariant", "immuneGlobulinProposed", "informationReliability",
				"numberOfDoses", "otherDeletionReason", "overwriteFollowUpUntil", "postpartum", "pregnant", "prescribedDrug",
				"prescribedDrugText", "previousQuarantineTo", "prophylaxisPrescribed", "quarantineChangeComment", "trimester",
				"vaccinationDoseOneDate", "vaccinationDoseTwoDate", "vaccinationProposed", "vaccinationStatusDetails",
				"vaccinationStatusLastUpdated")
			.roundTripGap("resultingCaseUser", "column exists, ContactDtoHelper never maps it")
			.build(),
		area(EventParticipantDto.class, EventParticipant.class)
			.storedAs("district", "responsibleDistrict")
			.storedAs("region", "responsibleRegion")
			.storedAs("resultingCase", "resultingCaseUuid")
			.exclude("ownershipHandedOver", SERVER_IGNORES_IT)
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "informationReliability", "numberOfDoses", "otherDeletionReason", "vaccinationStatusDetails",
				"vaccinationStatusLastUpdated")
			.build(),
		area(ImmunizationDto.class, Immunization.class)
			.exclude("ownershipHandedOver", SERVER_IGNORES_IT)
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "injectionFacility", "numberOfDosesDetails", "otherDeletionReason", "vaccinationInfoSource")
			.build(),
		area(HealthConditionsDto.class, HealthConditions.class)
			.gaps(
				"Task 8",
				"chronicDisease", "chronicDiseaseDetails", "complianceWithTreatment", "exposedToMosquitoBorneViruses",
				"exposedToMosquitoBorneVirusesText", "highIronLevel", "hivPrep", "hivStatus", "immunodeficiencyOtherThanHivText",
				"malaria", "malariaInfectedYear", "medicationDetails", "mentalHealthDisorder", "onMedication", "previousGonorrhoea",
				"previousTuberculosisTreatment", "recurrentBronchiolitis", "stiProphylaxis", "substanceUseDisorder",
				"substanceUseDisorderDetails", "syphilisDateOfFirstDose", "syphilisDrugUsed", "syphilisNumberOfDoses",
				"syphilisOrOtherStis", "treatedForSyphilis", "tuberculosisInfectionYear", "vaccinatedAgainstMosquitoBorneViruses")
			.build(),
		area(PersonDto.class, Person.class)
			.gaps(
				"Task 8",
				"birthWeightCategory", "covidCodeDelivered", "emailAddress", "emancipated", "entryDate", "gestationalAgeCategory",
				"hasCovidApp", "incapacitated", "livingStatus", "multipleBirth", "phone", "phoneNumberType", "symptomJournalStatus",
				"workPlace", "workPlaceText")
			.build(),
		area(EventDto.class, Event.class)
			.storedAs("superordinateEvent", "superordinateEventUuid")
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "environmentReferenceDtos", "epidemiologicalEvidence", "epidemiologicalEvidenceDetails",
				"laboratoryDiagnosticEvidence", "laboratoryDiagnosticEvidenceDetails", "multiDayEvent", "otherDeletionReason")
			.build(),
		area(HospitalizationDto.class, Hospitalization.class)
			.gaps(
				"Task 8",
				"currentlyHospitalized", "durationOfHospitalization", "icuLengthOfStay", "oxygenPrescribed", "stillHospitalized")
			.build(),
		area(PreviousHospitalizationDto.class, PreviousHospitalization.class)
			.gaps(
				"Task 8",
				"healthFacilityDepartment", "icuLengthOfStay", "oxygenPrescribed", "stillHospitalized")
			.build(),
		area(TherapyDto.class, Therapy.class)
			.gaps(
				"Task 8",
				"beijingLineage", "directlyObservedTreatment", "mdrXdrTuberculosis")
			.build(),
		area(TaskDto.class, Task.class)
			.gaps(
				"Task 8",
				"observerUsers", "travelEntry")
			.build(),
		area(SampleDto.class, Sample.class)
			.storedAs("referredTo", "referredToUuid")
			.exclude("ownershipHandedOver", SERVER_IGNORES_IT)
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "otherDeletionReason")
			.roundTripGap("associatedContact", "column exists, SampleDtoHelper never maps it")
			.roundTripGap("associatedEventParticipant", "column exists, SampleDtoHelper never maps it")
			.build(),
		area(EnvironmentDto.class, Environment.class)
			.storedAs("waterUse", "wateruse")
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "eventReferenceDtos", "otherDeletionReason", "vectorType")
			.build(),
		area(EnvironmentSampleDto.class, EnvironmentSample.class)
			.gaps(
				"Task 8",
				"deleted", "deletionReason", "otherDeletionReason", "vectorType")
			.build(),
		area(PersonContactDetailDto.class, PersonContactDetail.class)
			.exclude("person", PARENT_LINK_SET_BY_OWNER)
			.build(),
		area(ActivityAsCaseDto.class, ActivityAsCase.class)
			.build(),
		area(AdditionalTestDto.class, AdditionalTest.class)
			.storedAs("arterialVenousGasPH", "arterialVenousGasPh")
			.build(),
		area(CampaignFormDataDto.class, CampaignFormData.class)
			.build(),
		area(ClinicalCourseDto.class, ClinicalCourse.class)
			.build(),
		area(ClinicalVisitDto.class, ClinicalVisit.class)
			.build(),
		area(LocationDto.class, Location.class)
			.build(),
		area(MaternalHistoryDto.class, MaternalHistory.class)
			.build(),
		area(PortHealthInfoDto.class, PortHealthInfo.class)
			.build(),
		area(PrescriptionDto.class, Prescription.class)
			.build(),
		area(TreatmentDto.class, Treatment.class)
			.roundTripGap("prescription", "read back by the therapy id instead of the prescription id")
			.build(),
		area(VaccinationDto.class, Vaccination.class)
			.exclude("immunization", PARENT_LINK_SET_BY_OWNER)
			.build(),
		area(VisitDto.class, Visit.class)
			.build(),
		area(WeeklyReportDto.class, WeeklyReport.class)
			.build(),
		area(WeeklyReportEntryDto.class, WeeklyReportEntry.class)
			.build(),
		area(AggregateReportDto.class, AggregateReport.class)
			.exclude("duplicate", SERVER_IGNORES_IT)
			.exclude("expiredAgeGroup", SERVER_IGNORES_IT)
			.build(),
		area(SormasToSormasOriginInfoDto.class, SormasToSormasOriginInfo.class)
			.exclude("pseudonymizedData", SERVER_IGNORES_IT)
			.exclude("withImmunizations", SERVER_IGNORES_IT)
			.exclude("withSurveillanceReports", SERVER_IGNORES_IT)
			.build());

	private ParityAreas() {
	}

	public static ParityArea find(Class<?> dto) {
		for (ParityArea area : ALL) {
			if (area.dto == dto) {
				return area;
			}
		}
		return null;
	}
}
