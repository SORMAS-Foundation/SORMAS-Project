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
package de.symeda.sormas.api.sample;

import java.util.Date;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.ImportIgnore;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleDto;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleReferenceDto;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.sormastosormas.S2SIgnoreProperty;
import de.symeda.sormas.api.sormastosormas.SormasToSormasConfig;
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.DateFormatHelper;
import de.symeda.sormas.api.utils.DependantOn;
import de.symeda.sormas.api.utils.DependingOnFeatureType;
import de.symeda.sormas.api.utils.Diseases;
import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.HideForCountriesExcept;
import de.symeda.sormas.api.utils.SensitiveData;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.utils.pseudonymization.PseudonymizableDto;

@DependingOnFeatureType(featureType = FeatureType.SAMPLES_LAB)
public class PathogenTestDto extends PseudonymizableDto {

	private static final long serialVersionUID = -5213210080802372054L;

	public static final long APPROXIMATE_JSON_SIZE_IN_BYTES = 3391;

	public static final String I18N_PREFIX = "PathogenTest";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";

	public static final String SAMPLE = "sample";
	public static final String TESTED_DISEASE = "testedDisease";
	public static final String TESTED_DISEASE_VARIANT = "testedDiseaseVariant";
	public static final String TESTED_DISEASE_VARIANT_DETAILS = "testedDiseaseVariantDetails";
	public static final String TESTED_PATHOGEN = "testedPathogen";
	public static final String TESTED_PATHOGEN_DETAILS = "testedPathogenDetails";
	public static final String TYPING_ID = "typingId";
	public static final String TEST_TYPE = "testType";
	public static final String PCR_TEST_SPECIFICATION = "pcrTestSpecification";
	public static final String TESTED_DISEASE_DETAILS = "testedDiseaseDetails";
	public static final String TEST_TYPE_TEXT = "testTypeText";
	public static final String TEST_DATE_TIME = "testDateTime";
	public static final String LAB = "lab";
	public static final String LAB_DETAILS = "labDetails";
	public static final String LAB_USER = "labUser";
	public static final String TEST_RESULT = "testResult";
	public static final String TEST_RESULT_TEXT = "testResultText";
	public static final String TEST_RESULT_VERIFIED = "testResultVerified";
	public static final String FOUR_FOLD_INCREASE_ANTIBODY_TITER = "fourFoldIncreaseAntibodyTiter";
	public static final String SEROTYPE = "serotype";
	public static final String SEROTYPE_TEXT = "serotypeText";
	public static final String BIOTYPE = "biotype";
	public static final String BIOTYPE_TEXT = "biotypeText";
	public static final String WGS_PERFORMED = "wgsPerformed";
	public static final String WGS_CLUSTER_ID = "wgsClusterId";
	public static final String VIRULENCE_GENES_DETECTED = "virulenceGenesDetected";
	public static final String CQ_VALUE = "cqValue";
	public static final String CT_VALUE_E = "ctValueE";
	public static final String CT_VALUE_N = "ctValueN";
	public static final String CT_VALUE_RDRP = "ctValueRdrp";
	public static final String CT_VALUE_S = "ctValueS";
	public static final String CT_VALUE_ORF_1 = "ctValueOrf1";
	public static final String CT_VALUE_RDRP_S = "ctValueRdrpS";
	public static final String REPORT_DATE = "reportDate";
	public static final String VIA_LIMS = "viaLims";
	public static final String EXTERNAL_ID = "externalId";
	public static final String EXTERNAL_ORDER_ID = "externalOrderId";
	public static final String PRELIMINARY = "preliminary";
	public static final String DELETION_REASON = "deletionReason";
	public static final String OTHER_DELETION_REASON = "otherDeletionReason";
	public static final String PRESCRIBER_PHYSICIAN_CODE = "prescriberPhysicianCode";
	public static final String PRESCRIBER_FIRST_NAME = "prescriberFirstName";
	public static final String PRESCRIBER_LAST_NAME = "prescriberLastName";
	public static final String PRESCRIBER_PHONE_NUMBER = "prescriberPhoneNumber";
	public static final String PRESCRIBER_ADDRESS = "prescriberAddress";
	public static final String PRESCRIBER_POSTAL_CODE = "prescriberPostalCode";
	public static final String PRESCRIBER_CITY = "prescriberCity";
	public static final String PRESCRIBER_COUNTRY = "prescriberCountry";
	public static final String ENVIRONMENT_SAMPLE = "environmentSample";
	public static final String RIFAMPICIN_RESISTANT = "rifampicinResistant";
	public static final String ISONIAZID_RESISTANT = "isoniazidResistant";
	public static final String SPECIE = "specie";
	public static final String SPECIE_TEXT = "specieText";
	public static final String PATTERN_PROFILE = "patternProfile";
	public static final String STRAIN_CALL_STATUS = "strainCallStatus";
	public static final String TEST_SCALE = "testScale";
	public static final String DRUG_SUSCEPTIBILITY = "drugSusceptibility";
	public static final String SEROTYPING_METHOD = "seroTypingMethod";
	public static final String SERO_TYPING_METHOD_TEXT = "seroTypingMethodText";
	public static final String SYPHILIS_SEROLOGY_METHOD = "syphilisSerologyMethod";
	public static final String SYPHILIS_SEROLOGY_METHOD_TEXT = "syphilisSerologyMethodText";
	public static final String SERO_GROUP_SPECIFICATION = "seroGroupSpecification";
	public static final String SERO_GROUP_SPECIFICATION_TEXT = "seroGroupSpecificationText";
	public static final String GENOTYPE = "genoType";
	public static final String GENOTYPE_TEXT = "genoTypeText";
	public static final String POR_B_ALLELE = "porBAllele";
	public static final String TBP_B_ALLELE = "tbpBAllele";
	public static final String SEQUENCE_TYPE = "sequenceType";
	public static final String GENOGROUP = "genogroup";
	public static final String RSV_SUBTYPE = "rsvSubtype";
	public static final String TUBE_NIL = "tubeNil";
	public static final String TUBE_NIL_GT10 = "tubeNilGT10";
	public static final String TUBE_AG_TB1 = "tubeAgTb1";
	public static final String TUBE_AG_TB1_GT10 = "tubeAgTb1GT10";
	public static final String TUBE_AG_TB2 = "tubeAgTb2";
	public static final String TUBE_AG_TB2_GT10 = "tubeAgTb2GT10";
	public static final String TUBE_MITOGENE = "tubeMitogene";
	public static final String TUBE_MITOGENE_GT10 = "tubeMitogeneGT10";
	public static final String ANTIBODY_TITRE = "antibodyTitre";
	public static final String PERFORMED_BY_REFERENCE_LABORATORY = "performedByReferenceLaboratory";
	public static final String RETEST_REQUESTED = "retestRequested";
	public static final String QUANTITATIVE_VALUE = "quantitativeValue";
	public static final String QUANTITATIVE_UNIT = "quantitativeUnit";
	public static final String QUANTITATIVE_BOOLEAN = "quantitativeBoolean";
	public static final String SMEAR_GRADE = "smearGrade";
	public static final String WESTERN_BLOT_INTERPRETATION = "westernBlotInterpretation";
	public static final String SEQUENCE_ID = "sequenceId";
	public static final String SERO_CONVERSION = "seroConversion";
	public static final String AVIDITY_PERFORMED = "avidityPerformed";
	public static final String AVIDITY_INDEX = "avidityIndex";
	public static final String AVIDITY_INTERPRETATION = "avidityInterpretation";
	public static final String TARGET_TEST = "targetTest";
	public static final String TARGET_TEST_TEXT = "targetTestText";
	public static final String TEST_RUN_STATUS = "testRunStatus";
	public static final String SEQUENCE_DATA_UPLOADED_TO_PUBLIC_REPOSITORY = "sequenceDataUploadedToPublicRepository";
	public static final String SRA_RUN_ID = "sraRunId";
	public static final String ACCESSION_NUMBER = "accessionNumber";
	public static final String MLST_SEQUENCE_TYPE = "mlstSequenceType";
	public static final String CG_MLST_CLUSTER = "cgMlstCluster";

	private SampleReferenceDto sample;
	private EnvironmentSampleReferenceDto environmentSample;
	private Disease testedDisease;
	private DiseaseVariant testedDiseaseVariant;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedDiseaseDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedDiseaseVariantDetails;
	private Pathogen testedPathogen;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testedPathogenDetails;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String typingId;
	@NotNull(message = Validations.requiredField)
	private PathogenTestType testType;
	private PCRTestSpecification pcrTestSpecification;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String testTypeText;
	private Date testDateTime;
	@NotNull(message = Validations.requiredField)
	private FacilityReferenceDto lab;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String labDetails;
	@SensitiveData
	private UserReferenceDto labUser;
	@NotNull(message = Validations.requiredField)
	private PathogenTestResultType testResult;
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_BIG, message = Validations.textTooLong)
	private String testResultText;
	private String additionalFieldsJson;
	private Boolean testResultVerified;
	private boolean fourFoldIncreaseAntibodyTiter;
	@SensitiveData
	private Serotype serotype;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String serotypeText;
	@Diseases(value = {
		Disease.YERSINIOSIS,
		Disease.DIPHTHERIA })
	private Biotype biotype;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	private String biotypeText;

	@Diseases(value = {
		Disease.YERSINIOSIS })
	private YesNoUnknown wgsPerformed;
	@Diseases(value = {
		Disease.YERSINIOSIS })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String wgsClusterId;
	@Diseases(value = {
		Disease.YERSINIOSIS })
	private Boolean virulenceGenesDetected;
	private Float cqValue;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueE;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueN;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueRdrp;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueS;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueOrf1;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private Float ctValueRdrpS;
	@HideForCountriesExcept(countries = {
		CountryHelper.COUNTRY_CODE_GERMANY,
		CountryHelper.COUNTRY_CODE_LUXEMBOURG })
	private Date reportDate;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	private boolean viaLims;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	@S2SIgnoreProperty(configProperty = SormasToSormasConfig.SORMAS2SORMAS_IGNORE_EXTERNAL_ID)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String externalId;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_GERMANY)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String externalOrderId;
	private Boolean preliminary;
	private boolean deleted;
	private DeletionReason deletionReason;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String otherDeletionReason;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPhysicianCode;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberFirstName;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberLastName;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPhoneNumber;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberAddress;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberPostalCode;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@SensitiveData
	@Size(max = FieldConstraints.CHARACTER_LIMIT_TEXT, message = Validations.textTooLong)
	private String prescriberCity;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	private CountryReferenceDto prescriberCountry;
	private YesNoUnknown rifampicinResistant;
	private YesNoUnknown isoniazidResistant;
	private PathogenSpecie specie;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String specieText;
	private String patternProfile;
	private PathogenStrainCallStatus strainCallStatus;
	private PathogenTestScale testScale;
	private DrugSusceptibilityDto drugSusceptibility;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.SHIGELLOSIS })
	private String seroTypingMethodText;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.SHIGELLOSIS })
	private SerotypingMethod seroTypingMethod;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.MEASLES,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.MUMPS,
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	private GenoType genoType;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.MEASLES,
		Disease.CRYPTOSPORIDIOSIS,
		Disease.MUMPS,
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	private String genoTypeText;

	@SensitiveData
	@Diseases(Disease.GONOCOCCAL_INFECTION)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String porBAllele;
	@SensitiveData
	@Diseases(Disease.GONOCOCCAL_INFECTION)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String tbpBAllele;
	@SensitiveData
	@Diseases(Disease.GONOCOCCAL_INFECTION)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String sequenceType;
	@SensitiveData
	@Diseases(Disease.GONOCOCCAL_INFECTION)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String genogroup;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION })
	private SeroGroupSpecification seroGroupSpecification;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION })
	private String seroGroupSpecificationText;
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS })
	private RsvSubtype rsvSubtype;
	@Diseases(value = {
		Disease.SYPHILIS })
	private SyphilisSerologyMethod syphilisSerologyMethod;
	@Diseases(value = {
		Disease.SYPHILIS })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String syphilisSerologyMethodText;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeNil;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeNilGT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeAgTb1;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeAgTb1GT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeAgTb2;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeAgTb2GT10;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Float tubeMitogene;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.LATENT_TUBERCULOSIS })
	private Boolean tubeMitogeneGT10;
	// Antibody titre of Dengue, Malaria and neutralization tests
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String antibodyTitre;
	private Boolean performedByReferenceLaboratory;
	// defaulting this test to false.
	private Boolean retestRequested = false;

	// Generic quantitative result fields, shown per the test method's ResultValueType (issue #13952).
	private Float quantitativeValue;
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String quantitativeUnit;
	private YesNoUnknown quantitativeBoolean;
	private SmearGrade smearGrade;
	private WesternBlotInterpretation westernBlotInterpretation;
	// Sequencing ID/reference text
	@Size(max = FieldConstraints.CHARACTER_LIMIT_SMALL, message = Validations.textTooLong)
	private String sequenceId;
	private Boolean seroConversion;
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	private Boolean avidityPerformed;
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	private Float avidityIndex;
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	private AvidityInterpretation avidityInterpretation;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	private TargetTest targetTest;
	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	@DependantOn(TARGET_TEST)
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String targetTestText;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	private TestRunStatus testRunStatus;
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	private YesNoUnknown sequenceDataUploadedToPublicRepository;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String sraRunId;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String accessionNumber;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String mlstSequenceType;

	@SensitiveData
	@HideForCountriesExcept(countries = CountryHelper.COUNTRY_CODE_LUXEMBOURG)
	@Diseases(value = {
		Disease.DIPHTHERIA })
	@Size(max = FieldConstraints.CHARACTER_LIMIT_DEFAULT, message = Validations.textTooLong)
	private String cgMlstCluster;

	public static PathogenTestDto build(SampleDto sample, UserDto currentUser) {

		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setSample(sample.toReference());
		if (sample.getSamplePurpose() == SamplePurpose.INTERNAL) {
			pathogenTest.setTestResultVerified(true);
		}
		pathogenTest.setLab(currentUser.getLaboratory());
		if (pathogenTest.getLab() == null) {
			pathogenTest.setLab(sample.getLab());
			pathogenTest.setLabDetails(sample.getLabDetails());
		}
		pathogenTest.setLabUser(currentUser.toReference());
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		return pathogenTest;
	}

	public static PathogenTestDto build(SampleReferenceDto sample, UserReferenceDto currentUser) {

		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setSample(sample);
		pathogenTest.setLabUser(currentUser);
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		return pathogenTest;
	}

	public static PathogenTestDto build(EnvironmentSampleDto environmentSample, UserDto currentUser) {
		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setEnvironmentSample(environmentSample.toReference());
		// Initialize with an empty drug susceptibility to avoid multiple unnecessary conditional addFields ana checks of the drug susceptibility field in the form
		pathogenTest.setDrugSusceptibility(DrugSusceptibilityDto.build());
		pathogenTest.setLab(currentUser.getLaboratory());
		if (pathogenTest.getLab() == null) {
			pathogenTest.setLab(environmentSample.getLaboratory());
			pathogenTest.setLabDetails(environmentSample.getLaboratoryDetails());
		}
		pathogenTest.setLabUser(currentUser.toReference());
		return pathogenTest;
	}

	public static PathogenTestDto build(EnvironmentSampleReferenceDto environmentSample, UserReferenceDto currentUser) {
		PathogenTestDto pathogenTest = new PathogenTestDto();
		pathogenTest.setUuid(DataHelper.createUuid());
		pathogenTest.setEnvironmentSample(environmentSample);
		pathogenTest.setLabUser(currentUser);
		return pathogenTest;
	}

	@ImportIgnore
	public SampleReferenceDto getSample() {
		return sample;
	}

	public void setSample(SampleReferenceDto sample) {
		this.sample = sample;
	}

	@ImportIgnore
	public EnvironmentSampleReferenceDto getEnvironmentSample() {
		return environmentSample;
	}

	public void setEnvironmentSample(EnvironmentSampleReferenceDto environmentSample) {
		this.environmentSample = environmentSample;
	}

	public Disease getTestedDisease() {
		return testedDisease;
	}

	public void setTestedDisease(Disease testedDisease) {
		this.testedDisease = testedDisease;
	}

	public DiseaseVariant getTestedDiseaseVariant() {
		return testedDiseaseVariant;
	}

	public void setTestedDiseaseVariant(DiseaseVariant testedDiseaseVariant) {
		this.testedDiseaseVariant = testedDiseaseVariant;
	}

	public String getTestedDiseaseDetails() {
		return testedDiseaseDetails;
	}

	public void setTestedDiseaseDetails(String testedDiseaseDetails) {
		this.testedDiseaseDetails = testedDiseaseDetails;
	}

	public String getTestedDiseaseVariantDetails() {
		return testedDiseaseVariantDetails;
	}

	public void setTestedDiseaseVariantDetails(String testedDiseaseVariantDetails) {
		this.testedDiseaseVariantDetails = testedDiseaseVariantDetails;
	}

	public Pathogen getTestedPathogen() {
		return testedPathogen;
	}

	public void setTestedPathogen(Pathogen testedPathogen) {
		this.testedPathogen = testedPathogen;
	}

	public String getTestedPathogenDetails() {
		return testedPathogenDetails;
	}

	public void setTestedPathogenDetails(String testedPathogenDetails) {
		this.testedPathogenDetails = testedPathogenDetails;
	}

	public String getTypingId() {
		return typingId;
	}

	public void setTypingId(String typingId) {
		this.typingId = typingId;
	}

	public PathogenTestType getTestType() {
		return testType;
	}

	public void setTestType(PathogenTestType testType) {
		this.testType = testType;
	}

	public PCRTestSpecification getPcrTestSpecification() {
		return pcrTestSpecification;
	}

	public void setPcrTestSpecification(PCRTestSpecification pcrTestSpecification) {
		this.pcrTestSpecification = pcrTestSpecification;
	}

	public String getTestTypeText() {
		return testTypeText;
	}

	public void setTestTypeText(String testTypeText) {
		this.testTypeText = testTypeText;
	}

	public Date getTestDateTime() {
		return testDateTime;
	}

	public void setTestDateTime(Date testDateTime) {
		this.testDateTime = testDateTime;
	}

	public FacilityReferenceDto getLab() {
		return lab;
	}

	public void setLab(FacilityReferenceDto lab) {
		this.lab = lab;
	}

	public String getLabDetails() {
		return labDetails;
	}

	public void setLabDetails(String labDetails) {
		this.labDetails = labDetails;
	}

	public UserReferenceDto getLabUser() {
		return labUser;
	}

	public void setLabUser(UserReferenceDto labUser) {
		this.labUser = labUser;
	}

	public PathogenTestResultType getTestResult() {
		return testResult;
	}

	public void setTestResult(PathogenTestResultType testResult) {
		this.testResult = testResult;
	}

	public String getTestResultText() {
		return testResultText;
	}

	public void setTestResultText(String testResultText) {
		this.testResultText = testResultText;
	}

	public Boolean getTestResultVerified() {
		return testResultVerified;
	}

	public void setTestResultVerified(Boolean testResultVerified) {
		this.testResultVerified = testResultVerified;
	}

	public boolean isFourFoldIncreaseAntibodyTiter() {
		return fourFoldIncreaseAntibodyTiter;
	}

	public void setFourFoldIncreaseAntibodyTiter(boolean fourFoldIncreaseAntibodyTiter) {
		this.fourFoldIncreaseAntibodyTiter = fourFoldIncreaseAntibodyTiter;
	}

	public PathogenTestReferenceDto toReference() {
		return new PathogenTestReferenceDto(getUuid());
	}

	public Serotype getSerotype() {
		return serotype;
	}

	public void setSerotype(Serotype serotype) {
		this.serotype = serotype;
	}

	public Float getCqValue() {
		return cqValue;
	}

	public void setCqValue(Float cqValue) {
		this.cqValue = cqValue;
	}

	public Float getCtValueE() {
		return ctValueE;
	}

	public void setCtValueE(Float ctValueE) {
		this.ctValueE = ctValueE;
	}

	public Float getCtValueN() {
		return ctValueN;
	}

	public void setCtValueN(Float ctValueN) {
		this.ctValueN = ctValueN;
	}

	public Float getCtValueRdrp() {
		return ctValueRdrp;
	}

	public void setCtValueRdrp(Float ctValueRdrp) {
		this.ctValueRdrp = ctValueRdrp;
	}

	public Float getCtValueS() {
		return ctValueS;
	}

	public void setCtValueS(Float ctValueS) {
		this.ctValueS = ctValueS;
	}

	public Float getCtValueOrf1() {
		return ctValueOrf1;
	}

	public void setCtValueOrf1(Float ctValueOrf1) {
		this.ctValueOrf1 = ctValueOrf1;
	}

	public Float getCtValueRdrpS() {
		return ctValueRdrpS;
	}

	public void setCtValueRdrpS(Float ctValueRdrpS) {
		this.ctValueRdrpS = ctValueRdrpS;
	}

	@Override
	public String buildCaption() {
		return DateFormatHelper.formatLocalDateTime(testDateTime) + " - " + testType + " (" + testedDisease + "): " + testResult;
	}

	@JsonIgnore
	public String i18nPrefix() {
		return I18N_PREFIX;
	}

	public Date getReportDate() {
		return reportDate;
	}

	public void setReportDate(Date reportDate) {
		this.reportDate = reportDate;
	}

	public boolean isViaLims() {
		return viaLims;
	}

	public void setViaLims(boolean viaLims) {
		this.viaLims = viaLims;
	}

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	public String getExternalOrderId() {
		return externalOrderId;
	}

	public void setExternalOrderId(String externalOrderId) {
		this.externalOrderId = externalOrderId;
	}

	public Boolean getPreliminary() {
		return preliminary;
	}

	public void setPreliminary(Boolean preliminary) {
		this.preliminary = preliminary;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public DeletionReason getDeletionReason() {
		return deletionReason;
	}

	public void setDeletionReason(DeletionReason deletionReason) {
		this.deletionReason = deletionReason;
	}

	public String getOtherDeletionReason() {
		return otherDeletionReason;
	}

	public void setOtherDeletionReason(String otherDeletionReason) {
		this.otherDeletionReason = otherDeletionReason;
	}

	public String getPrescriberPhysicianCode() {
		return prescriberPhysicianCode;
	}

	public void setPrescriberPhysicianCode(String prescriberPhysicianCode) {
		this.prescriberPhysicianCode = prescriberPhysicianCode;
	}

	public String getPrescriberFirstName() {
		return prescriberFirstName;
	}

	public void setPrescriberFirstName(String prescriberFirstName) {
		this.prescriberFirstName = prescriberFirstName;
	}

	public String getPrescriberLastName() {
		return prescriberLastName;
	}

	public void setPrescriberLastName(String prescriberLastName) {
		this.prescriberLastName = prescriberLastName;
	}

	public String getPrescriberPhoneNumber() {
		return prescriberPhoneNumber;
	}

	public void setPrescriberPhoneNumber(String prescriberPhoneNumber) {
		this.prescriberPhoneNumber = prescriberPhoneNumber;
	}

	public String getPrescriberAddress() {
		return prescriberAddress;
	}

	public void setPrescriberAddress(String prescriberAddress) {
		this.prescriberAddress = prescriberAddress;
	}

	public String getPrescriberPostalCode() {
		return prescriberPostalCode;
	}

	public void setPrescriberPostalCode(String prescriberPostalCode) {
		this.prescriberPostalCode = prescriberPostalCode;
	}

	public String getPrescriberCity() {
		return prescriberCity;
	}

	public void setPrescriberCity(String prescriberCity) {
		this.prescriberCity = prescriberCity;
	}

	public CountryReferenceDto getPrescriberCountry() {
		return prescriberCountry;
	}

	public void setPrescriberCountry(CountryReferenceDto prescriberCountry) {
		this.prescriberCountry = prescriberCountry;
	}

	public YesNoUnknown getRifampicinResistant() {
		return rifampicinResistant;
	}

	public void setRifampicinResistant(YesNoUnknown rifampicinResistant) {
		this.rifampicinResistant = rifampicinResistant;
	}

	public YesNoUnknown getIsoniazidResistant() {
		return isoniazidResistant;
	}

	public void setIsoniazidResistant(YesNoUnknown isoniazidResistant) {
		this.isoniazidResistant = isoniazidResistant;
	}

	public PathogenSpecie getSpecie() {
		return specie;
	}

	public void setSpecie(PathogenSpecie specie) {
		this.specie = specie;
	}

	public String getPatternProfile() {
		return patternProfile;
	}

	public void setPatternProfile(String patternProfile) {
		this.patternProfile = patternProfile;
	}

	public PathogenStrainCallStatus getStrainCallStatus() {
		return strainCallStatus;
	}

	public void setStrainCallStatus(PathogenStrainCallStatus strainCallStatus) {
		this.strainCallStatus = strainCallStatus;
	}

	public PathogenTestScale getTestScale() {
		return testScale;
	}

	public void setTestScale(PathogenTestScale testScale) {
		this.testScale = testScale;
	}

	public DrugSusceptibilityDto getDrugSusceptibility() {
		return drugSusceptibility;
	}

	public void setDrugSusceptibility(DrugSusceptibilityDto drugSusceptibility) {
		this.drugSusceptibility = drugSusceptibility;
	}

	public SerotypingMethod getSeroTypingMethod() {
		return seroTypingMethod;
	}

	public void setSeroTypingMethod(SerotypingMethod seroTypingMethod) {
		this.seroTypingMethod = seroTypingMethod;
	}

	@JsonAlias("genoTypeResult")
	public GenoType getGenoType() {
		return genoType;
	}

	public void setGenoType(GenoType genoType) {
		this.genoType = genoType;
	}

	@JsonAlias("genoTypeResultText")
	public String getGenoTypeText() {
		return genoTypeText;
	}

	public void setGenoTypeText(String genoTypeText) {
		this.genoTypeText = genoTypeText;
	}

	public String getPorBAllele() {
		return porBAllele;
	}

	public void setPorBAllele(String value) {
		this.porBAllele = value;
	}

	public String getTbpBAllele() {
		return tbpBAllele;
	}

	public void setTbpBAllele(String value) {
		this.tbpBAllele = value;
	}

	public String getSequenceType() {
		return sequenceType;
	}

	public void setSequenceType(String value) {
		this.sequenceType = value;
	}

	public String getGenogroup() {
		return genogroup;
	}

	public void setGenogroup(String value) {
		this.genogroup = value;
	}

	public String getSeroTypingMethodText() {
		return seroTypingMethodText;
	}

	public void setSeroTypingMethodText(String seroTypingMethodText) {
		this.seroTypingMethodText = seroTypingMethodText;
	}

	public SeroGroupSpecification getSeroGroupSpecification() {
		return seroGroupSpecification;
	}

	public void setSeroGroupSpecification(SeroGroupSpecification seroGroupSpecification) {
		this.seroGroupSpecification = seroGroupSpecification;
	}

	public String getSeroGroupSpecificationText() {
		return seroGroupSpecificationText;
	}

	public void setSeroGroupSpecificationText(String seroGroupSpecificationText) {
		this.seroGroupSpecificationText = seroGroupSpecificationText;
	}

	public RsvSubtype getRsvSubtype() {
		return rsvSubtype;
	}

	public void setRsvSubtype(RsvSubtype rsvSubtype) {
		this.rsvSubtype = rsvSubtype;
	}

	public SyphilisSerologyMethod getSyphilisSerologyMethod() {
		return syphilisSerologyMethod;
	}

	public void setSyphilisSerologyMethod(SyphilisSerologyMethod syphilisSerologyMethod) {
		this.syphilisSerologyMethod = syphilisSerologyMethod;
	}

	public String getSyphilisSerologyMethodText() {
		return syphilisSerologyMethodText;
	}

	public void setSyphilisSerologyMethodText(String syphilisSerologyMethodText) {
		this.syphilisSerologyMethodText = syphilisSerologyMethodText;
	}

	public Float getTubeNil() {
		return tubeNil;
	}

	public void setTubeNil(Float tubeNil) {
		this.tubeNil = tubeNil;
	}

	public Boolean getTubeNilGT10() {
		return tubeNilGT10;
	}

	public void setTubeNilGT10(Boolean tubeNilGT10) {
		this.tubeNilGT10 = tubeNilGT10;
	}

	public Float getTubeAgTb1() {
		return tubeAgTb1;
	}

	public void setTubeAgTb1(Float tubeAgTb1) {
		this.tubeAgTb1 = tubeAgTb1;
	}

	public Boolean getTubeAgTb1GT10() {
		return tubeAgTb1GT10;
	}

	public void setTubeAgTb1GT10(Boolean tubeAgTb1GT10) {
		this.tubeAgTb1GT10 = tubeAgTb1GT10;
	}

	public Float getTubeAgTb2() {
		return tubeAgTb2;
	}

	public void setTubeAgTb2(Float tubeAgTb2) {
		this.tubeAgTb2 = tubeAgTb2;
	}

	public Boolean getTubeAgTb2GT10() {
		return tubeAgTb2GT10;
	}

	public void setTubeAgTb2GT10(Boolean tubeAgTb2GT10) {
		this.tubeAgTb2GT10 = tubeAgTb2GT10;
	}

	public Float getTubeMitogene() {
		return tubeMitogene;
	}

	public void setTubeMitogene(Float tubeMitogene) {
		this.tubeMitogene = tubeMitogene;
	}

	public Boolean getTubeMitogeneGT10() {
		return tubeMitogeneGT10;
	}

	public void setTubeMitogeneGT10(Boolean tubeMitogeneGT10) {
		this.tubeMitogeneGT10 = tubeMitogeneGT10;
	}

	public String getAntibodyTitre() {
		return antibodyTitre;
	}

	public void setAntibodyTitre(String antibodyTitre) {
		this.antibodyTitre = antibodyTitre;
	}

	public Boolean getPerformedByReferenceLaboratory() {
		return performedByReferenceLaboratory;
	}

	public void setPerformedByReferenceLaboratory(Boolean performedByReferenceLaboratory) {
		this.performedByReferenceLaboratory = performedByReferenceLaboratory;
	}

	public Boolean getRetestRequested() {
		return retestRequested;
	}

	public void setRetestRequested(Boolean retestRequested) {
		this.retestRequested = retestRequested;
	}

	public String getSerotypeText() {
		return serotypeText;
	}

	public void setSerotypeText(String serotypeText) {
		this.serotypeText = serotypeText;
	}

	public Biotype getBiotype() {
		return biotype;
	}

	public void setBiotype(Biotype biotype) {
		this.biotype = biotype;
	}

	public String getBiotypeText() {
		return biotypeText;
	}

	public void setBiotypeText(String biotypeText) {
		this.biotypeText = biotypeText;
	}

	public YesNoUnknown getWgsPerformed() {
		return wgsPerformed;
	}

	public void setWgsPerformed(YesNoUnknown wgsPerformed) {
		this.wgsPerformed = wgsPerformed;
	}

	public String getWgsClusterId() {
		return wgsClusterId;
	}

	public void setWgsClusterId(String wgsClusterId) {
		this.wgsClusterId = wgsClusterId;
	}

	public Boolean getVirulenceGenesDetected() {
		return virulenceGenesDetected;
	}

	public void setVirulenceGenesDetected(Boolean virulenceGenesDetected) {
		this.virulenceGenesDetected = virulenceGenesDetected;
	}

	public String getSpecieText() {
		return specieText;
	}

	public void setSpecieText(String specieText) {
		this.specieText = specieText;
	}

	public Float getQuantitativeValue() {
		return quantitativeValue;
	}

	public void setQuantitativeValue(Float quantitativeValue) {
		this.quantitativeValue = quantitativeValue;
	}

	public String getQuantitativeUnit() {
		return quantitativeUnit;
	}

	public void setQuantitativeUnit(String quantitativeUnit) {
		this.quantitativeUnit = quantitativeUnit;
	}

	public YesNoUnknown getQuantitativeBoolean() {
		return quantitativeBoolean;
	}

	public void setQuantitativeBoolean(YesNoUnknown quantitativeBoolean) {
		this.quantitativeBoolean = quantitativeBoolean;
	}

	public SmearGrade getSmearGrade() {
		return smearGrade;
	}

	public void setSmearGrade(SmearGrade smearGrade) {
		this.smearGrade = smearGrade;
	}

	public WesternBlotInterpretation getWesternBlotInterpretation() {
		return westernBlotInterpretation;
	}

	public void setWesternBlotInterpretation(WesternBlotInterpretation westernBlotInterpretation) {
		this.westernBlotInterpretation = westernBlotInterpretation;
	}

	public String getSequenceId() {
		return sequenceId;
	}

	public void setSequenceId(String sequenceId) {
		this.sequenceId = sequenceId;
	}

	public Boolean getSeroConversion() {
		return seroConversion;
	}

	public void setSeroConversion(Boolean seroConversion) {
		this.seroConversion = seroConversion;
	}

	public Boolean getAvidityPerformed() {
		return avidityPerformed;
	}

	public void setAvidityPerformed(Boolean avidityPerformed) {
		this.avidityPerformed = avidityPerformed;
	}

	public Float getAvidityIndex() {
		return avidityIndex;
	}

	public void setAvidityIndex(Float avidityIndex) {
		this.avidityIndex = avidityIndex;
	}

	public AvidityInterpretation getAvidityInterpretation() {
		return avidityInterpretation;
	}

	public void setAvidityInterpretation(AvidityInterpretation avidityInterpretation) {
		this.avidityInterpretation = avidityInterpretation;
	}

	public TargetTest getTargetTest() {
		return targetTest;
	}

	public void setTargetTest(TargetTest targetTest) {
		this.targetTest = targetTest;
	}

	public String getTargetTestText() {
		return targetTestText;
	}

	public void setTargetTestText(String targetTestText) {
		this.targetTestText = targetTestText;
	}

	public TestRunStatus getTestRunStatus() {
		return testRunStatus;
	}

	public void setTestRunStatus(TestRunStatus testRunStatus) {
		this.testRunStatus = testRunStatus;
	}

	public YesNoUnknown getSequenceDataUploadedToPublicRepository() {
		return sequenceDataUploadedToPublicRepository;
	}

	public void setSequenceDataUploadedToPublicRepository(YesNoUnknown sequenceDataUploadedToPublicRepository) {
		this.sequenceDataUploadedToPublicRepository = sequenceDataUploadedToPublicRepository;
	}

	public String getSraRunId() {
		return sraRunId;
	}

	public void setSraRunId(String sraRunId) {
		this.sraRunId = sraRunId;
	}

	public String getAccessionNumber() {
		return accessionNumber;
	}

	public void setAccessionNumber(String accessionNumber) {
		this.accessionNumber = accessionNumber;
	}

	public String getMlstSequenceType() {
		return mlstSequenceType;
	}

	public void setMlstSequenceType(String mlstSequenceType) {
		this.mlstSequenceType = mlstSequenceType;
	}

	public String getCgMlstCluster() {
		return cgMlstCluster;
	}

	public void setCgMlstCluster(String cgMlstCluster) {
		this.cgMlstCluster = cgMlstCluster;
	}

	@Override
	public PathogenTestDto clone() throws CloneNotSupportedException {
		return (PathogenTestDto) super.clone();
	}

	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
