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

package de.symeda.sormas.app.backend.sample;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_BIG;
import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import org.apache.commons.lang3.StringUtils;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.common.DeletionReason;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.disease.DiseaseVariant;
import de.symeda.sormas.api.environment.environmentsample.Pathogen;
import de.symeda.sormas.api.sample.AvidityInterpretation;
import de.symeda.sormas.api.sample.Biotype;
import de.symeda.sormas.api.sample.GenoType;
import de.symeda.sormas.api.sample.PCRTestSpecification;
import de.symeda.sormas.api.sample.PathogenSpecie;
import de.symeda.sormas.api.sample.PathogenStrainCallStatus;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestScale;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.RsvSubtype;
import de.symeda.sormas.api.sample.SeroGroupSpecification;
import de.symeda.sormas.api.sample.Serotype;
import de.symeda.sormas.api.sample.SerotypingMethod;
import de.symeda.sormas.api.sample.SmearGrade;
import de.symeda.sormas.api.sample.SyphilisSerologyMethod;
import de.symeda.sormas.api.sample.TargetTest;
import de.symeda.sormas.api.sample.TestRunStatus;
import de.symeda.sormas.api.sample.WesternBlotInterpretation;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSample;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.region.Country;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.util.DateFormatHelper;

@Entity(name = PathogenTest.TABLE_NAME)
@DatabaseTable(tableName = PathogenTest.TABLE_NAME)
public class PathogenTest extends PseudonymizableAdo {

	private static final long serialVersionUID = 2290351143518627813L;

	public static final String TABLE_NAME = "pathogenTest";
	public static final String I18N_PREFIX = "PathogenTest";

	public static final String TEST_DATE_TIME = "testDateTime";
	public static final String SAMPLE = "sample";
	public static final String ENVIRONMENT_SAMPLE = "environmentSample";

	public static final String TEST_RESULT = "testResult";

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Sample sample;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private EnvironmentSample environmentSample;

	@Enumerated(EnumType.STRING)
	private PathogenTestType testType;

	@Enumerated(EnumType.STRING)
	private PCRTestSpecification pcrTestSpecification;

	@Column
	private String testTypeText;

	@Enumerated(EnumType.STRING)
	private Disease testedDisease;

	@Column(name = "testedDiseaseVariant")
	private String testedDiseaseVariantString;
	private DiseaseVariant testedDiseaseVariant;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedDiseaseDetails;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedDiseaseVariantDetails;

	@Column(name = "testedPathogen", length = CHARACTER_LIMIT_DEFAULT)
	private String testedPathogenString;

	private Pathogen testedPathogen;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String testedPathogenDetails;

	@Column
	private String typingId;

	@Enumerated(EnumType.STRING)
	@Column
	private PathogenTestResultType testResult;

	@Column
	private Boolean testResultVerified;

	@Column(length = CHARACTER_LIMIT_BIG)
	private String testResultText;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date testDateTime;

	@Column
	private boolean fourFoldIncreaseAntibodyTiter;

	@Column
	@Enumerated(EnumType.STRING)
	private Serotype serotype;

	@DatabaseField
	private Float cqValue;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date reportDate;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private Facility lab;

	@Column
	private String labDetails;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User labUser;

	@Column
	private boolean viaLims;

	public Sample getSample() {
		return sample;
	}

	public void setSample(Sample sample) {
		this.sample = sample;
	}

	public EnvironmentSample getEnvironmentSample() {
		return environmentSample;
	}

	public void setEnvironmentSample(EnvironmentSample environmentSample) {
		this.environmentSample = environmentSample;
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

	public Disease getTestedDisease() {
		return testedDisease;
	}

	public void setTestedDisease(Disease testedDisease) {
		this.testedDisease = testedDisease;
	}

	public String getTestedDiseaseVariantString() {
		return testedDiseaseVariantString;
	}

	public void setTestedDiseaseVariantString(String testedDiseaseVariantString) {
		this.testedDiseaseVariantString = testedDiseaseVariantString;
	}

	@Transient
	public DiseaseVariant getTestedDiseaseVariant() {
		if (StringUtils.isBlank(testedDiseaseVariantString)) {
			return null;
		} else {
			return DatabaseHelper.getCustomizableEnumValueDao().getEnumValue(CustomizableEnumType.DISEASE_VARIANT, testedDiseaseVariantString);
		}
	}

	public void setTestedDiseaseVariant(DiseaseVariant testedDiseaseVariant) {
		this.testedDiseaseVariant = testedDiseaseVariant;
		if (testedDiseaseVariant == null) {
			testedDiseaseVariantString = null;
		} else {
			testedDiseaseVariantString = testedDiseaseVariant.getValue();
		}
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

	public String getTestedPathogenString() {
		return testedPathogenString;
	}

	public void setTestedPathogenString(String testedPathogenString) {
		this.testedPathogenString = testedPathogenString;
	}

	@Transient
	public Pathogen getTestedPathogen() {
		if (StringUtils.isBlank(testedPathogenString)) {
			return null;
		} else {
			return DatabaseHelper.getCustomizableEnumValueDao().getEnumValue(CustomizableEnumType.PATHOGEN, testedPathogenString);
		}
	}

	public void setTestedPathogen(Pathogen testedPathogen) {
		this.testedPathogen = testedPathogen;
		if (testedPathogen == null) {
			testedPathogenString = null;
		} else {
			testedPathogenString = testedPathogen.getValue();
		}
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

	public PathogenTestResultType getTestResult() {
		return testResult;
	}

	public Boolean getTestResultVerified() {
		return testResultVerified;
	}

	public void setTestResultVerified(Boolean testResultVerified) {
		this.testResultVerified = testResultVerified;
	}

	public String getTestResultText() {
		return testResultText;
	}

	public void setTestResultText(String testResultText) {
		this.testResultText = testResultText;
	}

	public Facility getLab() {
		return lab;
	}

	public void setLab(Facility lab) {
		this.lab = lab;
	}

	public void setTestResult(PathogenTestResultType testResult) {
		this.testResult = testResult;
	}

	public User getLabUser() {
		return labUser;
	}

	public void setLabUser(User labUser) {
		this.labUser = labUser;
	}

	public Date getTestDateTime() {
		return testDateTime;
	}

	public void setTestDateTime(Date testDateTime) {
		this.testDateTime = testDateTime;
	}

	public String getLabDetails() {
		return labDetails;
	}

	public void setLabDetails(String labDetails) {
		this.labDetails = labDetails;
	}

	public boolean isFourFoldIncreaseAntibodyTiter() {
		return fourFoldIncreaseAntibodyTiter;
	}

	public void setFourFoldIncreaseAntibodyTiter(boolean fourFoldIncreaseAntibodyTiter) {
		this.fourFoldIncreaseAntibodyTiter = fourFoldIncreaseAntibodyTiter;
	}

	public String getTestTypeText() {
		return testTypeText;
	}

	public void setTestTypeText(String testTypeText) {
		this.testTypeText = testTypeText;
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

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String accessionNumber;

	public String getAccessionNumber() {
		return accessionNumber;
	}

	public void setAccessionNumber(String accessionNumber) {
		this.accessionNumber = accessionNumber;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String antibodyTitre;

	public String getAntibodyTitre() {
		return antibodyTitre;
	}

	public void setAntibodyTitre(String antibodyTitre) {
		this.antibodyTitre = antibodyTitre;
	}

	@Column(columnDefinition = "float8")
	private Float avidityIndex;

	public Float getAvidityIndex() {
		return avidityIndex;
	}

	public void setAvidityIndex(Float avidityIndex) {
		this.avidityIndex = avidityIndex;
	}

	@Enumerated(EnumType.STRING)
	private AvidityInterpretation avidityInterpretation;

	public AvidityInterpretation getAvidityInterpretation() {
		return avidityInterpretation;
	}

	public void setAvidityInterpretation(AvidityInterpretation avidityInterpretation) {
		this.avidityInterpretation = avidityInterpretation;
	}

	@DatabaseField
	private Boolean avidityPerformed;

	public Boolean getAvidityPerformed() {
		return avidityPerformed;
	}

	public void setAvidityPerformed(Boolean avidityPerformed) {
		this.avidityPerformed = avidityPerformed;
	}

	@Enumerated(EnumType.STRING)
	private Biotype biotype;

	public Biotype getBiotype() {
		return biotype;
	}

	public void setBiotype(Biotype biotype) {
		this.biotype = biotype;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String biotypeText;

	public String getBiotypeText() {
		return biotypeText;
	}

	public void setBiotypeText(String biotypeText) {
		this.biotypeText = biotypeText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String cgMlstCluster;

	public String getCgMlstCluster() {
		return cgMlstCluster;
	}

	public void setCgMlstCluster(String cgMlstCluster) {
		this.cgMlstCluster = cgMlstCluster;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueE;

	public Float getCtValueE() {
		return ctValueE;
	}

	public void setCtValueE(Float ctValueE) {
		this.ctValueE = ctValueE;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueN;

	public Float getCtValueN() {
		return ctValueN;
	}

	public void setCtValueN(Float ctValueN) {
		this.ctValueN = ctValueN;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueOrf1;

	public Float getCtValueOrf1() {
		return ctValueOrf1;
	}

	public void setCtValueOrf1(Float ctValueOrf1) {
		this.ctValueOrf1 = ctValueOrf1;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueRdrp;

	public Float getCtValueRdrp() {
		return ctValueRdrp;
	}

	public void setCtValueRdrp(Float ctValueRdrp) {
		this.ctValueRdrp = ctValueRdrp;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueRdrpS;

	public Float getCtValueRdrpS() {
		return ctValueRdrpS;
	}

	public void setCtValueRdrpS(Float ctValueRdrpS) {
		this.ctValueRdrpS = ctValueRdrpS;
	}

	@Column(columnDefinition = "float8")
	private Float ctValueS;

	public Float getCtValueS() {
		return ctValueS;
	}

	public void setCtValueS(Float ctValueS) {
		this.ctValueS = ctValueS;
	}

	@DatabaseField
	private boolean deleted;

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	@Enumerated(EnumType.STRING)
	private DeletionReason deletionReason;

	public DeletionReason getDeletionReason() {
		return deletionReason;
	}

	public void setDeletionReason(DeletionReason deletionReason) {
		this.deletionReason = deletionReason;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private DrugSusceptibility drugSusceptibility;

	public DrugSusceptibility getDrugSusceptibility() {
		return drugSusceptibility;
	}

	public void setDrugSusceptibility(DrugSusceptibility drugSusceptibility) {
		this.drugSusceptibility = drugSusceptibility;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String externalId;

	public String getExternalId() {
		return externalId;
	}

	public void setExternalId(String externalId) {
		this.externalId = externalId;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String externalOrderId;

	public String getExternalOrderId() {
		return externalOrderId;
	}

	public void setExternalOrderId(String externalOrderId) {
		this.externalOrderId = externalOrderId;
	}

	@Enumerated(EnumType.STRING)
	private GenoType genoType;

	public GenoType getGenoType() {
		return genoType;
	}

	public void setGenoType(GenoType genoType) {
		this.genoType = genoType;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String genoTypeText;

	public String getGenoTypeText() {
		return genoTypeText;
	}

	public void setGenoTypeText(String genoTypeText) {
		this.genoTypeText = genoTypeText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String genogroup;

	public String getGenogroup() {
		return genogroup;
	}

	public void setGenogroup(String genogroup) {
		this.genogroup = genogroup;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown isoniazidResistant;

	public YesNoUnknown getIsoniazidResistant() {
		return isoniazidResistant;
	}

	public void setIsoniazidResistant(YesNoUnknown isoniazidResistant) {
		this.isoniazidResistant = isoniazidResistant;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String mlstSequenceType;

	public String getMlstSequenceType() {
		return mlstSequenceType;
	}

	public void setMlstSequenceType(String mlstSequenceType) {
		this.mlstSequenceType = mlstSequenceType;
	}

	@Column(columnDefinition = "text")
	private String otherDeletionReason;

	public String getOtherDeletionReason() {
		return otherDeletionReason;
	}

	public void setOtherDeletionReason(String otherDeletionReason) {
		this.otherDeletionReason = otherDeletionReason;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String patternProfile;

	public String getPatternProfile() {
		return patternProfile;
	}

	public void setPatternProfile(String patternProfile) {
		this.patternProfile = patternProfile;
	}

	@DatabaseField
	private Boolean performedByReferenceLaboratory;

	public Boolean getPerformedByReferenceLaboratory() {
		return performedByReferenceLaboratory;
	}

	public void setPerformedByReferenceLaboratory(Boolean performedByReferenceLaboratory) {
		this.performedByReferenceLaboratory = performedByReferenceLaboratory;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String porBAllele;

	public String getPorBAllele() {
		return porBAllele;
	}

	public void setPorBAllele(String porBAllele) {
		this.porBAllele = porBAllele;
	}

	@DatabaseField
	private Boolean preliminary;

	public Boolean getPreliminary() {
		return preliminary;
	}

	public void setPreliminary(Boolean preliminary) {
		this.preliminary = preliminary;
	}

	@Column(columnDefinition = "text")
	private String prescriberAddress;

	public String getPrescriberAddress() {
		return prescriberAddress;
	}

	public void setPrescriberAddress(String prescriberAddress) {
		this.prescriberAddress = prescriberAddress;
	}

	@Column(columnDefinition = "text")
	private String prescriberCity;

	public String getPrescriberCity() {
		return prescriberCity;
	}

	public void setPrescriberCity(String prescriberCity) {
		this.prescriberCity = prescriberCity;
	}

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Country prescriberCountry;

	public Country getPrescriberCountry() {
		return prescriberCountry;
	}

	public void setPrescriberCountry(Country prescriberCountry) {
		this.prescriberCountry = prescriberCountry;
	}

	@Column(columnDefinition = "text")
	private String prescriberFirstName;

	public String getPrescriberFirstName() {
		return prescriberFirstName;
	}

	public void setPrescriberFirstName(String prescriberFirstName) {
		this.prescriberFirstName = prescriberFirstName;
	}

	@Column(columnDefinition = "text")
	private String prescriberLastName;

	public String getPrescriberLastName() {
		return prescriberLastName;
	}

	public void setPrescriberLastName(String prescriberLastName) {
		this.prescriberLastName = prescriberLastName;
	}

	@Column(columnDefinition = "text")
	private String prescriberPhoneNumber;

	public String getPrescriberPhoneNumber() {
		return prescriberPhoneNumber;
	}

	public void setPrescriberPhoneNumber(String prescriberPhoneNumber) {
		this.prescriberPhoneNumber = prescriberPhoneNumber;
	}

	@Column(columnDefinition = "text")
	private String prescriberPhysicianCode;

	public String getPrescriberPhysicianCode() {
		return prescriberPhysicianCode;
	}

	public void setPrescriberPhysicianCode(String prescriberPhysicianCode) {
		this.prescriberPhysicianCode = prescriberPhysicianCode;
	}

	@Column(columnDefinition = "text")
	private String prescriberPostalCode;

	public String getPrescriberPostalCode() {
		return prescriberPostalCode;
	}

	public void setPrescriberPostalCode(String prescriberPostalCode) {
		this.prescriberPostalCode = prescriberPostalCode;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown quantitativeBoolean;

	public YesNoUnknown getQuantitativeBoolean() {
		return quantitativeBoolean;
	}

	public void setQuantitativeBoolean(YesNoUnknown quantitativeBoolean) {
		this.quantitativeBoolean = quantitativeBoolean;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String quantitativeUnit;

	public String getQuantitativeUnit() {
		return quantitativeUnit;
	}

	public void setQuantitativeUnit(String quantitativeUnit) {
		this.quantitativeUnit = quantitativeUnit;
	}

	@Column(columnDefinition = "float8")
	private Float quantitativeValue;

	public Float getQuantitativeValue() {
		return quantitativeValue;
	}

	public void setQuantitativeValue(Float quantitativeValue) {
		this.quantitativeValue = quantitativeValue;
	}

	@DatabaseField
	private Boolean retestRequested;

	public Boolean getRetestRequested() {
		return retestRequested;
	}

	public void setRetestRequested(Boolean retestRequested) {
		this.retestRequested = retestRequested;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown rifampicinResistant;

	public YesNoUnknown getRifampicinResistant() {
		return rifampicinResistant;
	}

	public void setRifampicinResistant(YesNoUnknown rifampicinResistant) {
		this.rifampicinResistant = rifampicinResistant;
	}

	@Enumerated(EnumType.STRING)
	private RsvSubtype rsvSubtype;

	public RsvSubtype getRsvSubtype() {
		return rsvSubtype;
	}

	public void setRsvSubtype(RsvSubtype rsvSubtype) {
		this.rsvSubtype = rsvSubtype;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown sequenceDataUploadedToPublicRepository;

	public YesNoUnknown getSequenceDataUploadedToPublicRepository() {
		return sequenceDataUploadedToPublicRepository;
	}

	public void setSequenceDataUploadedToPublicRepository(YesNoUnknown sequenceDataUploadedToPublicRepository) {
		this.sequenceDataUploadedToPublicRepository = sequenceDataUploadedToPublicRepository;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String sequenceId;

	public String getSequenceId() {
		return sequenceId;
	}

	public void setSequenceId(String sequenceId) {
		this.sequenceId = sequenceId;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String sequenceType;

	public String getSequenceType() {
		return sequenceType;
	}

	public void setSequenceType(String sequenceType) {
		this.sequenceType = sequenceType;
	}

	@DatabaseField
	private Boolean seroConversion;

	public Boolean getSeroConversion() {
		return seroConversion;
	}

	public void setSeroConversion(Boolean seroConversion) {
		this.seroConversion = seroConversion;
	}

	@Enumerated(EnumType.STRING)
	private SeroGroupSpecification seroGroupSpecification;

	public SeroGroupSpecification getSeroGroupSpecification() {
		return seroGroupSpecification;
	}

	public void setSeroGroupSpecification(SeroGroupSpecification seroGroupSpecification) {
		this.seroGroupSpecification = seroGroupSpecification;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String seroGroupSpecificationText;

	public String getSeroGroupSpecificationText() {
		return seroGroupSpecificationText;
	}

	public void setSeroGroupSpecificationText(String seroGroupSpecificationText) {
		this.seroGroupSpecificationText = seroGroupSpecificationText;
	}

	@Enumerated(EnumType.STRING)
	private SerotypingMethod seroTypingMethod;

	public SerotypingMethod getSeroTypingMethod() {
		return seroTypingMethod;
	}

	public void setSeroTypingMethod(SerotypingMethod seroTypingMethod) {
		this.seroTypingMethod = seroTypingMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String seroTypingMethodText;

	public String getSeroTypingMethodText() {
		return seroTypingMethodText;
	}

	public void setSeroTypingMethodText(String seroTypingMethodText) {
		this.seroTypingMethodText = seroTypingMethodText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String serotypeText;

	public String getSerotypeText() {
		return serotypeText;
	}

	public void setSerotypeText(String serotypeText) {
		this.serotypeText = serotypeText;
	}

	@Enumerated(EnumType.STRING)
	private SmearGrade smearGrade;

	public SmearGrade getSmearGrade() {
		return smearGrade;
	}

	public void setSmearGrade(SmearGrade smearGrade) {
		this.smearGrade = smearGrade;
	}

	@Enumerated(EnumType.STRING)
	private PathogenSpecie specie;

	public PathogenSpecie getSpecie() {
		return specie;
	}

	public void setSpecie(PathogenSpecie specie) {
		this.specie = specie;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String specieText;

	public String getSpecieText() {
		return specieText;
	}

	public void setSpecieText(String specieText) {
		this.specieText = specieText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String sraRunId;

	public String getSraRunId() {
		return sraRunId;
	}

	public void setSraRunId(String sraRunId) {
		this.sraRunId = sraRunId;
	}

	@Enumerated(EnumType.STRING)
	private PathogenStrainCallStatus strainCallStatus;

	public PathogenStrainCallStatus getStrainCallStatus() {
		return strainCallStatus;
	}

	public void setStrainCallStatus(PathogenStrainCallStatus strainCallStatus) {
		this.strainCallStatus = strainCallStatus;
	}

	@Enumerated(EnumType.STRING)
	private SyphilisSerologyMethod syphilisSerologyMethod;

	public SyphilisSerologyMethod getSyphilisSerologyMethod() {
		return syphilisSerologyMethod;
	}

	public void setSyphilisSerologyMethod(SyphilisSerologyMethod syphilisSerologyMethod) {
		this.syphilisSerologyMethod = syphilisSerologyMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String syphilisSerologyMethodText;

	public String getSyphilisSerologyMethodText() {
		return syphilisSerologyMethodText;
	}

	public void setSyphilisSerologyMethodText(String syphilisSerologyMethodText) {
		this.syphilisSerologyMethodText = syphilisSerologyMethodText;
	}

	@Enumerated(EnumType.STRING)
	private TargetTest targetTest;

	public TargetTest getTargetTest() {
		return targetTest;
	}

	public void setTargetTest(TargetTest targetTest) {
		this.targetTest = targetTest;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String targetTestText;

	public String getTargetTestText() {
		return targetTestText;
	}

	public void setTargetTestText(String targetTestText) {
		this.targetTestText = targetTestText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String tbpBAllele;

	public String getTbpBAllele() {
		return tbpBAllele;
	}

	public void setTbpBAllele(String tbpBAllele) {
		this.tbpBAllele = tbpBAllele;
	}

	@Enumerated(EnumType.STRING)
	private TestRunStatus testRunStatus;

	public TestRunStatus getTestRunStatus() {
		return testRunStatus;
	}

	public void setTestRunStatus(TestRunStatus testRunStatus) {
		this.testRunStatus = testRunStatus;
	}

	@Enumerated(EnumType.STRING)
	private PathogenTestScale testScale;

	public PathogenTestScale getTestScale() {
		return testScale;
	}

	public void setTestScale(PathogenTestScale testScale) {
		this.testScale = testScale;
	}

	@Column(columnDefinition = "float8")
	private Float tubeAgTb1;

	public Float getTubeAgTb1() {
		return tubeAgTb1;
	}

	public void setTubeAgTb1(Float tubeAgTb1) {
		this.tubeAgTb1 = tubeAgTb1;
	}

	@DatabaseField
	private Boolean tubeAgTb1GT10;

	public Boolean getTubeAgTb1GT10() {
		return tubeAgTb1GT10;
	}

	public void setTubeAgTb1GT10(Boolean tubeAgTb1GT10) {
		this.tubeAgTb1GT10 = tubeAgTb1GT10;
	}

	@Column(columnDefinition = "float8")
	private Float tubeAgTb2;

	public Float getTubeAgTb2() {
		return tubeAgTb2;
	}

	public void setTubeAgTb2(Float tubeAgTb2) {
		this.tubeAgTb2 = tubeAgTb2;
	}

	@DatabaseField
	private Boolean tubeAgTb2GT10;

	public Boolean getTubeAgTb2GT10() {
		return tubeAgTb2GT10;
	}

	public void setTubeAgTb2GT10(Boolean tubeAgTb2GT10) {
		this.tubeAgTb2GT10 = tubeAgTb2GT10;
	}

	@Column(columnDefinition = "float8")
	private Float tubeMitogene;

	public Float getTubeMitogene() {
		return tubeMitogene;
	}

	public void setTubeMitogene(Float tubeMitogene) {
		this.tubeMitogene = tubeMitogene;
	}

	@DatabaseField
	private Boolean tubeMitogeneGT10;

	public Boolean getTubeMitogeneGT10() {
		return tubeMitogeneGT10;
	}

	public void setTubeMitogeneGT10(Boolean tubeMitogeneGT10) {
		this.tubeMitogeneGT10 = tubeMitogeneGT10;
	}

	@Column(columnDefinition = "float8")
	private Float tubeNil;

	public Float getTubeNil() {
		return tubeNil;
	}

	public void setTubeNil(Float tubeNil) {
		this.tubeNil = tubeNil;
	}

	@DatabaseField
	private Boolean tubeNilGT10;

	public Boolean getTubeNilGT10() {
		return tubeNilGT10;
	}

	public void setTubeNilGT10(Boolean tubeNilGT10) {
		this.tubeNilGT10 = tubeNilGT10;
	}

	@DatabaseField
	private Boolean virulenceGenesDetected;

	public Boolean getVirulenceGenesDetected() {
		return virulenceGenesDetected;
	}

	public void setVirulenceGenesDetected(Boolean virulenceGenesDetected) {
		this.virulenceGenesDetected = virulenceGenesDetected;
	}

	@Enumerated(EnumType.STRING)
	private WesternBlotInterpretation westernBlotInterpretation;

	public WesternBlotInterpretation getWesternBlotInterpretation() {
		return westernBlotInterpretation;
	}

	public void setWesternBlotInterpretation(WesternBlotInterpretation westernBlotInterpretation) {
		this.westernBlotInterpretation = westernBlotInterpretation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String wgsClusterId;

	public String getWgsClusterId() {
		return wgsClusterId;
	}

	public void setWgsClusterId(String wgsClusterId) {
		this.wgsClusterId = wgsClusterId;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown wgsPerformed;

	public YesNoUnknown getWgsPerformed() {
		return wgsPerformed;
	}

	public void setWgsPerformed(YesNoUnknown wgsPerformed) {
		this.wgsPerformed = wgsPerformed;
	}

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@Override
	public String buildCaption() {
		return super.buildCaption() + DateFormatHelper.formatLocalDate(getTestDateTime());
	}
}
