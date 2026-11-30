package de.symeda.sormas.app.symptoms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import de.symeda.sormas.api.symptoms.SymptomState;
import de.symeda.sormas.app.backend.symptoms.Symptoms;

public class SymptomStateReaderTest {

	// Server symptoms the app cannot store yet. Shrink this list, never grow it.
	private static final List<String> KNOWN_MISSING_IN_APP = Arrays.asList(
		"acuteBleeding", "acuteKidneyFailure", "acuteSalpingitis", "alteredLevelOfConsciousness", "anemia", "bloodyDiarrhea",
		"bonyAbnormalities", "bronchitis", "cardiacDisorder", "centralNervousSystemDamage", "cerebralMalaria", "cervicitis",
		"chancre", "clammySkin", "coldSkin", "concurrentStiChlamydia", "concurrentStiGenitalHerpes",
		"concurrentStiGenitalWarts", "concurrentStiInfectiousSyphilis", "concurrentStiLgv",
		"concurrentStiMycoplasmaGenitalium", "concurrentStiOther", "concurrentStiTrichomonasVaginalis",
		"concurrentStiUnknown", "condylomaLata", "condylomaVenereum", "confusion", "conjunctivalPresentation",
		"constipation", "cutaneousPresentation", "disseminatedIntraVascularCoagulation", "dysuria", "epididymitis",
		"erythemaNodosum", "eyeIrritation", "fatalRisk", "generalizedLymphadenopathy", "genitalPresentation",
		"gonococcalInfectionSiteAnorectal", "gonococcalInfectionSiteBlood", "gonococcalInfectionSiteCerebrospinalFluid",
		"gonococcalInfectionSiteEye", "gonococcalInfectionSiteGenital", "gonococcalInfectionSiteJointFluid",
		"gonococcalInfectionSiteOther", "gonococcalInfectionSitePharyngeal", "gonococcalInfectionSiteUnknown", "greggsTriad",
		"guillainBarreSyndrome", "haemolyticUremicSyndrome", "hepatitis", "hepatosplenomegaly", "lethargy", "lowBirthWeight",
		"lowGradeFever", "lymphadenopathyRetroauricular", "lymphadenopathySuboccipital", "maculopapularRash", "malnutrition",
		"metabolicAcidosis", "mucocutaneousLesion", "mucousPatches", "myocarditis", "nasalDischargeClearToBloody",
		"necrotizingEnterocolitis", "nephroticSyndrome", "neurologicalAndCardiacDisorder",
		"neurologicalComplicationDiagnosis", "neurologicalComplications", "neurologicalManifestations",
		"newbornConjunctivitis", "noComplicationDiagnosis", "noConcurrentSti", "ocularManifestations", "orchitis",
		"otherClinicalCriteria", "otherComplicationDiagnosis", "pancreatitis", "patchyAlopecia", "pelvicInflammatoryDisease",
		"pericarditis", "persistentVomiting", "plasmaLeakageSign", "polydipsia", "proctitis", "pseudoAppendicularSyndrome",
		"pseudoparalysis", "reactiveArthritis", "refractoryRhinitis", "respiratoryAndCutaneousPresentation",
		"respiratoryWithMembrane", "respiratoryWithoutMembrane", "restlessness", "rubellaArthritis", "salivarySwelling",
		"scantHemorrhage", "severeAnemia", "severeOrganImpairment", "stillbornInfant", "syndromicFlu", "tenesmus",
		"thrombocytopenia", "thrombocytopenicPurpura", "unknownClinicalCriteria", "unknownClinicalPresentation",
		"unknownComplicationDiagnosis", "urethritis", "wateryDiarrhea");

	@Test
	public void readsASymptomTheAppStores() {
		Symptoms symptoms = new Symptoms();
		symptoms.setFever(SymptomState.YES);

		assertEquals(SymptomState.YES, SymptomStateReader.read(symptoms, "fever"));
	}

	@Test
	public void returnsNothingForAServerSymptomTheAppDoesNotStore() {
		assertNull(SymptomStateReader.read(new Symptoms(), "acuteBleeding"));
	}

	@Test
	public void noNewServerSymptomIsMissingInTheApp() {
		assertEquals(KNOWN_MISSING_IN_APP, SymptomStateReader.propertyIdsMissingInApp());
	}
}
