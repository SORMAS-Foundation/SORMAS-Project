package de.symeda.sormas.app.backend.exposure;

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

import de.symeda.sormas.api.epidata.AnimalCondition;
import de.symeda.sormas.api.epidata.WaterSource;
import de.symeda.sormas.api.event.MeansOfTransport;
import de.symeda.sormas.api.event.TypeOfPlace;
import de.symeda.sormas.api.exposure.AnimalCategory;
import de.symeda.sormas.api.exposure.AnimalContactType;
import de.symeda.sormas.api.exposure.AnimalLocation;
import de.symeda.sormas.api.exposure.ExposureCategory;
import de.symeda.sormas.api.exposure.ExposureContactFactor;
import de.symeda.sormas.api.exposure.ExposureProtectiveMeasure;
import de.symeda.sormas.api.exposure.ExposureRole;
import de.symeda.sormas.api.exposure.ExposureSetting;
import de.symeda.sormas.api.exposure.ExposureSubSetting;
import de.symeda.sormas.api.exposure.ExposureType;
import de.symeda.sormas.api.exposure.FomiteTransmissionLocation;
import de.symeda.sormas.api.exposure.GatheringType;
import de.symeda.sormas.api.exposure.HabitationType;
import de.symeda.sormas.api.exposure.ProphylaxisAdherence;
import de.symeda.sormas.api.exposure.SexualContact;
import de.symeda.sormas.api.exposure.SwimmingLocation;
import de.symeda.sormas.api.exposure.TravelAccommodation;
import de.symeda.sormas.api.exposure.TravelPurpose;
import de.symeda.sormas.api.exposure.TypeOfAnimal;
import de.symeda.sormas.api.exposure.TypeOfChildcareFacility;
import de.symeda.sormas.api.exposure.WorkEnvironment;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;
import de.symeda.sormas.app.backend.contact.Contact;
import de.symeda.sormas.app.backend.epidata.EpiData;
import de.symeda.sormas.app.backend.location.Location;
import de.symeda.sormas.app.backend.user.User;

@Entity(name = Exposure.TABLE_NAME)
@DatabaseTable(tableName = Exposure.TABLE_NAME)
@EmbeddedAdo(parentAccessor = Exposure.EPI_DATA)
public class Exposure extends PseudonymizableAdo {

	private static final long serialVersionUID = -5570515874416024604L;

	public static final String TABLE_NAME = "exposures";
	public static final String ADDITIONAL_FIELDS_JSON = "additionalFieldsJson";
	public static final String I18N_PREFIX = "Exposure";

	public static final String EPI_DATA = "epiData";
	public static final String LOCATION = "location";
	public static final String HANDLING_SAMPLES = "handlingSamples";
	public static final String PERCUTANEOUS = "percutaneous";
	public static final String PHYSICAL_CONTACT_WITH_BODY = "physicalContactWithBody";
	public static final String ANIMAL_CONDITION = "animalCondition";
	public static final String EATING_RAW_ANIMAL_PRODUCTS = "eatingRawAnimalProducts";
	public static final String TYPE_OF_ANIMAL = "typeOfAnimal";
	public static final String BODY_OF_WATER = "bodyOfWater";
	public static final String HABITATION_TYPE = "habitationType";
	public static final String ANIMAL_MARKET = "animalMarket";
	public static final String RISK_AREA = "riskArea";
	public static final String ANIMAL_CONTACT_TYPE = "animalContactType";

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private EpiData epiData;

	@DatabaseField(columnName = "additionalFields")
	private String additionalFieldsJson;
	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User reportingUser;
	@DatabaseField
	private boolean probableInfectionEnvironment;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date startDate;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date endDate;
	@Column(columnDefinition = "text")
	private String description;
	@Enumerated(EnumType.STRING)
	private ExposureType exposureType;
	@Column(columnDefinition = "text")
	private String exposureTypeDetails;
	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Location location;
	@Enumerated(EnumType.STRING)
	private ExposureRole exposureRole;

	// Type of Place
	@Enumerated(EnumType.STRING)
	private TypeOfPlace typeOfPlace;
	@Column(columnDefinition = "text")
	private String typeOfPlaceDetails;
	@Enumerated(EnumType.STRING)
	private MeansOfTransport meansOfTransport;
	@Column(columnDefinition = "text")
	private String meansOfTransportDetails;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String connectionNumber;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String seatNumber;

	@Enumerated(EnumType.STRING)
	private WorkEnvironment workEnvironment;

	// Details
	@Enumerated(EnumType.STRING)
	private YesNoUnknown indoors;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown outdoors;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown wearingMask;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown wearingPpe;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown otherProtectiveMeasures;
	@Column(columnDefinition = "text")
	private String protectiveMeasuresDetails;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown shortDistance;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown longFaceToFaceContact;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown animalMarket;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown percutaneous;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown contactToBodyFluids;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown handlingSamples;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown eatingRawAnimalProducts;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown handlingAnimals;
	@Enumerated(EnumType.STRING)
	private AnimalCondition animalCondition;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown animalVaccinated;
	@Enumerated(EnumType.STRING)
	private AnimalContactType animalContactType;
	@Column(columnDefinition = "text")
	private String animalContactTypeDetails;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown bodyOfWater;
	@Enumerated(EnumType.STRING)
	private WaterSource waterSource;
	@Column(columnDefinition = "text")
	private String waterSourceDetails;
	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Contact contactToCase;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown prophylaxis;
	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date prophylaxisDate;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown riskArea;

	// Exposure sub-types
	@Enumerated(EnumType.STRING)
	private GatheringType gatheringType;
	@Column(columnDefinition = "text")
	private String gatheringDetails;
	@Enumerated(EnumType.STRING)
	private HabitationType habitationType;
	@Column(columnDefinition = "text")
	private String habitationDetails;
	@Enumerated(EnumType.STRING)
	private TypeOfAnimal typeOfAnimal;
	@Column(columnDefinition = "text")
	private String typeOfAnimalDetails;

	// Fields specific to ExposureType.BURIAL
	@Enumerated(EnumType.STRING)
	private YesNoUnknown physicalContactDuringPreparation;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown physicalContactWithBody;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown deceasedPersonIll;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String deceasedPersonName;
	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String deceasedPersonRelation;
	@Enumerated(EnumType.STRING)
	private YesNoUnknown largeAttendanceNumber;

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	public EpiData getEpiData() {
		return epiData;
	}

	public void setEpiData(EpiData epiData) {
		this.epiData = epiData;
	}

	public User getReportingUser() {
		return reportingUser;
	}

	public void setReportingUser(User reportingUser) {
		this.reportingUser = reportingUser;
	}

	public boolean isProbableInfectionEnvironment() {
		return probableInfectionEnvironment;
	}

	public void setProbableInfectionEnvironment(boolean probableInfectionEnvironment) {
		this.probableInfectionEnvironment = probableInfectionEnvironment;
	}

	public Date getStartDate() {
		return startDate;
	}

	public void setStartDate(Date startDate) {
		this.startDate = startDate;
	}

	public Date getEndDate() {
		return endDate;
	}

	public void setEndDate(Date endDate) {
		this.endDate = endDate;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public ExposureType getExposureType() {
		return exposureType;
	}

	public void setExposureType(ExposureType exposureType) {
		this.exposureType = exposureType;
	}

	public String getExposureTypeDetails() {
		return exposureTypeDetails;
	}

	public void setExposureTypeDetails(String exposureTypeDetails) {
		this.exposureTypeDetails = exposureTypeDetails;
	}

	public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
	}

	public ExposureRole getExposureRole() {
		return exposureRole;
	}

	public void setExposureRole(ExposureRole exposureRole) {
		this.exposureRole = exposureRole;
	}

	public YesNoUnknown getIndoors() {
		return indoors;
	}

	public void setIndoors(YesNoUnknown indoors) {
		this.indoors = indoors;
	}

	public YesNoUnknown getOutdoors() {
		return outdoors;
	}

	public void setOutdoors(YesNoUnknown outdoors) {
		this.outdoors = outdoors;
	}

	public YesNoUnknown getWearingMask() {
		return wearingMask;
	}

	public void setWearingMask(YesNoUnknown wearingMask) {
		this.wearingMask = wearingMask;
	}

	public YesNoUnknown getWearingPpe() {
		return wearingPpe;
	}

	public void setWearingPpe(YesNoUnknown wearingPpe) {
		this.wearingPpe = wearingPpe;
	}

	public YesNoUnknown getOtherProtectiveMeasures() {
		return otherProtectiveMeasures;
	}

	public void setOtherProtectiveMeasures(YesNoUnknown otherProtectiveMeasures) {
		this.otherProtectiveMeasures = otherProtectiveMeasures;
	}

	public String getProtectiveMeasuresDetails() {
		return protectiveMeasuresDetails;
	}

	public void setProtectiveMeasuresDetails(String protectiveMeasuresDetails) {
		this.protectiveMeasuresDetails = protectiveMeasuresDetails;
	}

	public YesNoUnknown getShortDistance() {
		return shortDistance;
	}

	public void setShortDistance(YesNoUnknown shortDistance) {
		this.shortDistance = shortDistance;
	}

	public YesNoUnknown getLongFaceToFaceContact() {
		return longFaceToFaceContact;
	}

	public void setLongFaceToFaceContact(YesNoUnknown longFaceToFaceContact) {
		this.longFaceToFaceContact = longFaceToFaceContact;
	}

	public YesNoUnknown getAnimalMarket() {
		return animalMarket;
	}

	public void setAnimalMarket(YesNoUnknown animalMarket) {
		this.animalMarket = animalMarket;
	}

	public YesNoUnknown getPercutaneous() {
		return percutaneous;
	}

	public void setPercutaneous(YesNoUnknown percutaneous) {
		this.percutaneous = percutaneous;
	}

	public YesNoUnknown getContactToBodyFluids() {
		return contactToBodyFluids;
	}

	public void setContactToBodyFluids(YesNoUnknown contactToBodyFluids) {
		this.contactToBodyFluids = contactToBodyFluids;
	}

	public YesNoUnknown getHandlingSamples() {
		return handlingSamples;
	}

	public void setHandlingSamples(YesNoUnknown handlingSamples) {
		this.handlingSamples = handlingSamples;
	}

	public YesNoUnknown getEatingRawAnimalProducts() {
		return eatingRawAnimalProducts;
	}

	public void setEatingRawAnimalProducts(YesNoUnknown eatingRawAnimalProducts) {
		this.eatingRawAnimalProducts = eatingRawAnimalProducts;
	}

	public YesNoUnknown getHandlingAnimals() {
		return handlingAnimals;
	}

	public void setHandlingAnimals(YesNoUnknown handlingAnimals) {
		this.handlingAnimals = handlingAnimals;
	}

	public AnimalCondition getAnimalCondition() {
		return animalCondition;
	}

	public void setAnimalCondition(AnimalCondition animalCondition) {
		this.animalCondition = animalCondition;
	}

	public YesNoUnknown getAnimalVaccinated() {
		return animalVaccinated;
	}

	public void setAnimalVaccinated(YesNoUnknown animalVaccinated) {
		this.animalVaccinated = animalVaccinated;
	}

	public AnimalContactType getAnimalContactType() {
		return animalContactType;
	}

	public void setAnimalContactType(AnimalContactType animalContactType) {
		this.animalContactType = animalContactType;
	}

	public String getAnimalContactTypeDetails() {
		return animalContactTypeDetails;
	}

	public void setAnimalContactTypeDetails(String animalContactTypeDetails) {
		this.animalContactTypeDetails = animalContactTypeDetails;
	}

	public YesNoUnknown getBodyOfWater() {
		return bodyOfWater;
	}

	public void setBodyOfWater(YesNoUnknown bodyOfWater) {
		this.bodyOfWater = bodyOfWater;
	}

	public WaterSource getWaterSource() {
		return waterSource;
	}

	public void setWaterSource(WaterSource waterSource) {
		this.waterSource = waterSource;
	}

	public String getWaterSourceDetails() {
		return waterSourceDetails;
	}

	public void setWaterSourceDetails(String waterSourceDetails) {
		this.waterSourceDetails = waterSourceDetails;
	}

	public Contact getContactToCase() {
		return contactToCase;
	}

	public void setContactToCase(Contact contactToCase) {
		this.contactToCase = contactToCase;
	}

	public GatheringType getGatheringType() {
		return gatheringType;
	}

	public void setGatheringType(GatheringType gatheringType) {
		this.gatheringType = gatheringType;
	}

	public String getGatheringDetails() {
		return gatheringDetails;
	}

	public void setGatheringDetails(String gatheringDetails) {
		this.gatheringDetails = gatheringDetails;
	}

	public HabitationType getHabitationType() {
		return habitationType;
	}

	public void setHabitationType(HabitationType habitationType) {
		this.habitationType = habitationType;
	}

	public String getHabitationDetails() {
		return habitationDetails;
	}

	public void setHabitationDetails(String habitationDetails) {
		this.habitationDetails = habitationDetails;
	}

	public TypeOfAnimal getTypeOfAnimal() {
		return typeOfAnimal;
	}

	public void setTypeOfAnimal(TypeOfAnimal typeOfAnimal) {
		this.typeOfAnimal = typeOfAnimal;
	}

	public String getTypeOfAnimalDetails() {
		return typeOfAnimalDetails;
	}

	public void setTypeOfAnimalDetails(String typeOfAnimalDetails) {
		this.typeOfAnimalDetails = typeOfAnimalDetails;
	}

	public YesNoUnknown getPhysicalContactDuringPreparation() {
		return physicalContactDuringPreparation;
	}

	public void setPhysicalContactDuringPreparation(YesNoUnknown physicalContactDuringPreparation) {
		this.physicalContactDuringPreparation = physicalContactDuringPreparation;
	}

	public YesNoUnknown getPhysicalContactWithBody() {
		return physicalContactWithBody;
	}

	public void setPhysicalContactWithBody(YesNoUnknown physicalContactWithBody) {
		this.physicalContactWithBody = physicalContactWithBody;
	}

	public YesNoUnknown getDeceasedPersonIll() {
		return deceasedPersonIll;
	}

	public void setDeceasedPersonIll(YesNoUnknown deceasedPersonIll) {
		this.deceasedPersonIll = deceasedPersonIll;
	}

	public String getDeceasedPersonName() {
		return deceasedPersonName;
	}

	public void setDeceasedPersonName(String deceasedPersonName) {
		this.deceasedPersonName = deceasedPersonName;
	}

	public String getDeceasedPersonRelation() {
		return deceasedPersonRelation;
	}

	public void setDeceasedPersonRelation(String deceasedPersonRelation) {
		this.deceasedPersonRelation = deceasedPersonRelation;
	}

	public TypeOfPlace getTypeOfPlace() {
		return typeOfPlace;
	}

	public void setTypeOfPlace(TypeOfPlace typeOfPlace) {
		this.typeOfPlace = typeOfPlace;
	}

	public String getTypeOfPlaceDetails() {
		return typeOfPlaceDetails;
	}

	public void setTypeOfPlaceDetails(String typeOfPlaceDetails) {
		this.typeOfPlaceDetails = typeOfPlaceDetails;
	}

	public MeansOfTransport getMeansOfTransport() {
		return meansOfTransport;
	}

	public void setMeansOfTransport(MeansOfTransport meansOfTransport) {
		this.meansOfTransport = meansOfTransport;
	}

	public String getMeansOfTransportDetails() {
		return meansOfTransportDetails;
	}

	public void setMeansOfTransportDetails(String meansOfTransportDetails) {
		this.meansOfTransportDetails = meansOfTransportDetails;
	}

	public String getConnectionNumber() {
		return connectionNumber;
	}

	public void setConnectionNumber(String connectionNumber) {
		this.connectionNumber = connectionNumber;
	}

	public String getSeatNumber() {
		return seatNumber;
	}

	public void setSeatNumber(String seatNumber) {
		this.seatNumber = seatNumber;
	}

	public WorkEnvironment getWorkEnvironment() {
		return workEnvironment;
	}

	public void setWorkEnvironment(WorkEnvironment workEnvironment) {
		this.workEnvironment = workEnvironment;
	}

	public YesNoUnknown getProphylaxis() {
		return prophylaxis;
	}

	public void setProphylaxis(YesNoUnknown prophylaxis) {
		this.prophylaxis = prophylaxis;
	}

	public Date getProphylaxisDate() {
		return prophylaxisDate;
	}

	public void setProphylaxisDate(Date prophylaxisDate) {
		this.prophylaxisDate = prophylaxisDate;
	}

	public YesNoUnknown getRiskArea() {
		return riskArea;
	}

	public void setRiskArea(YesNoUnknown riskArea) {
		this.riskArea = riskArea;
	}

	public YesNoUnknown getLargeAttendanceNumber() {
		return largeAttendanceNumber;
	}

	public void setLargeAttendanceNumber(YesNoUnknown largeAttendanceNumber) {
		this.largeAttendanceNumber = largeAttendanceNumber;
	}

	@Enumerated(EnumType.STRING)
	private AnimalCategory animalCategory;

	public AnimalCategory getAnimalCategory() {
		return animalCategory;
	}

	public void setAnimalCategory(AnimalCategory animalCategory) {
		this.animalCategory = animalCategory;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String animalCategoryDetails;

	public String getAnimalCategoryDetails() {
		return animalCategoryDetails;
	}

	public void setAnimalCategoryDetails(String animalCategoryDetails) {
		this.animalCategoryDetails = animalCategoryDetails;
	}

	@Enumerated(EnumType.STRING)
	private AnimalLocation animalLocation;

	public AnimalLocation getAnimalLocation() {
		return animalLocation;
	}

	public void setAnimalLocation(AnimalLocation animalLocation) {
		this.animalLocation = animalLocation;
	}

	@Column(columnDefinition = "text")
	private String animalLocationText;

	public String getAnimalLocationText() {
		return animalLocationText;
	}

	public void setAnimalLocationText(String animalLocationText) {
		this.animalLocationText = animalLocationText;
	}

	@Column(columnDefinition = "text")
	private String childcareFacilityDetails;

	public String getChildcareFacilityDetails() {
		return childcareFacilityDetails;
	}

	public void setChildcareFacilityDetails(String childcareFacilityDetails) {
		this.childcareFacilityDetails = childcareFacilityDetails;
	}

	@Enumerated(EnumType.STRING)
	private AnimalCondition conditionOfAnimal;

	public AnimalCondition getConditionOfAnimal() {
		return conditionOfAnimal;
	}

	public void setConditionOfAnimal(AnimalCondition conditionOfAnimal) {
		this.conditionOfAnimal = conditionOfAnimal;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String contactFactorDetails;

	public String getContactFactorDetails() {
		return contactFactorDetails;
	}

	public void setContactFactorDetails(String contactFactorDetails) {
		this.contactFactorDetails = contactFactorDetails;
	}

	@Column(columnDefinition = "text")
	private String contactFactorsJson;
	@Transient
	private Set<ExposureContactFactor> contactFactors;

	public String getContactFactorsJson() {
		return contactFactorsJson;
	}

	public void setContactFactorsJson(String contactFactorsJson) {
		this.contactFactorsJson = contactFactorsJson;
		this.contactFactors = null;
	}

	@Transient // Needed for merge logic
	public Set<ExposureContactFactor> getContactFactors() {
		if (contactFactors == null && contactFactorsJson != null) {
			Type type = new TypeToken<Set<ExposureContactFactor>>() {
			}.getType();
			contactFactors = new Gson().fromJson(contactFactorsJson, type);
		}
		return contactFactors == null ? null : Collections.unmodifiableSet(contactFactors);
	}

	public void setContactFactors(Set<ExposureContactFactor> contactFactors) {
		if (contactFactors == null) {
			this.contactFactors = null;
			this.contactFactorsJson = null;
		} else {
			this.contactFactors = new HashSet<>(contactFactors);
			this.contactFactorsJson = new Gson().toJson(contactFactors.stream().map(ExposureContactFactor::name).sorted().collect(Collectors.toList()));
		}
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown domesticSwimming;

	public YesNoUnknown getDomesticSwimming() {
		return domesticSwimming;
	}

	public void setDomesticSwimming(YesNoUnknown domesticSwimming) {
		this.domesticSwimming = domesticSwimming;
	}

	@Enumerated(EnumType.STRING)
	private ExposureCategory exposureCategory;

	public ExposureCategory getExposureCategory() {
		return exposureCategory;
	}

	public void setExposureCategory(ExposureCategory exposureCategory) {
		this.exposureCategory = exposureCategory;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String exposureComment;

	public String getExposureComment() {
		return exposureComment;
	}

	public void setExposureComment(String exposureComment) {
		this.exposureComment = exposureComment;
	}

	@Enumerated(EnumType.STRING)
	private ExposureSetting exposureSetting;

	public ExposureSetting getExposureSetting() {
		return exposureSetting;
	}

	public void setExposureSetting(ExposureSetting exposureSetting) {
		this.exposureSetting = exposureSetting;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String exposureSettingDetails;

	public String getExposureSettingDetails() {
		return exposureSettingDetails;
	}

	public void setExposureSettingDetails(String exposureSettingDetails) {
		this.exposureSettingDetails = exposureSettingDetails;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String exposureSubSettingDetails;

	public String getExposureSubSettingDetails() {
		return exposureSubSettingDetails;
	}

	public void setExposureSubSettingDetails(String exposureSubSettingDetails) {
		this.exposureSubSettingDetails = exposureSubSettingDetails;
	}

	@Enumerated(EnumType.STRING)
	private FomiteTransmissionLocation fomiteTransmissionLocation;

	public FomiteTransmissionLocation getFomiteTransmissionLocation() {
		return fomiteTransmissionLocation;
	}

	public void setFomiteTransmissionLocation(FomiteTransmissionLocation fomiteTransmissionLocation) {
		this.fomiteTransmissionLocation = fomiteTransmissionLocation;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown healthcareAssociatedExposure;

	public YesNoUnknown getHealthcareAssociatedExposure() {
		return healthcareAssociatedExposure;
	}

	public void setHealthcareAssociatedExposure(YesNoUnknown healthcareAssociatedExposure) {
		this.healthcareAssociatedExposure = healthcareAssociatedExposure;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown internationalSwimming;

	public YesNoUnknown getInternationalSwimming() {
		return internationalSwimming;
	}

	public void setInternationalSwimming(YesNoUnknown internationalSwimming) {
		this.internationalSwimming = internationalSwimming;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown laboratoryAssociatedExposure;

	public YesNoUnknown getLaboratoryAssociatedExposure() {
		return laboratoryAssociatedExposure;
	}

	public void setLaboratoryAssociatedExposure(YesNoUnknown laboratoryAssociatedExposure) {
		this.laboratoryAssociatedExposure = laboratoryAssociatedExposure;
	}

	@Enumerated(EnumType.STRING)
	private ProphylaxisAdherence prophylaxisAdherence;

	public ProphylaxisAdherence getProphylaxisAdherence() {
		return prophylaxisAdherence;
	}

	public void setProphylaxisAdherence(ProphylaxisAdherence prophylaxisAdherence) {
		this.prophylaxisAdherence = prophylaxisAdherence;
	}

	@Column(columnDefinition = "text")
	private String prophylaxisAdherenceDetails;

	public String getProphylaxisAdherenceDetails() {
		return prophylaxisAdherenceDetails;
	}

	public void setProphylaxisAdherenceDetails(String prophylaxisAdherenceDetails) {
		this.prophylaxisAdherenceDetails = prophylaxisAdherenceDetails;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String protectiveMeasureDetails;

	public String getProtectiveMeasureDetails() {
		return protectiveMeasureDetails;
	}

	public void setProtectiveMeasureDetails(String protectiveMeasureDetails) {
		this.protectiveMeasureDetails = protectiveMeasureDetails;
	}

	@Column(columnDefinition = "text")
	private String protectiveMeasuresJson;
	@Transient
	private Set<ExposureProtectiveMeasure> protectiveMeasures;

	public String getProtectiveMeasuresJson() {
		return protectiveMeasuresJson;
	}

	public void setProtectiveMeasuresJson(String protectiveMeasuresJson) {
		this.protectiveMeasuresJson = protectiveMeasuresJson;
		this.protectiveMeasures = null;
	}

	@Transient // Needed for merge logic
	public Set<ExposureProtectiveMeasure> getProtectiveMeasures() {
		if (protectiveMeasures == null && protectiveMeasuresJson != null) {
			Type type = new TypeToken<Set<ExposureProtectiveMeasure>>() {
			}.getType();
			protectiveMeasures = new Gson().fromJson(protectiveMeasuresJson, type);
		}
		return protectiveMeasures == null ? null : Collections.unmodifiableSet(protectiveMeasures);
	}

	public void setProtectiveMeasures(Set<ExposureProtectiveMeasure> protectiveMeasures) {
		if (protectiveMeasures == null) {
			this.protectiveMeasures = null;
			this.protectiveMeasuresJson = null;
		} else {
			this.protectiveMeasures = new HashSet<>(protectiveMeasures);
			this.protectiveMeasuresJson = new Gson().toJson(protectiveMeasures.stream().map(ExposureProtectiveMeasure::name).sorted().collect(Collectors.toList()));
		}
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown rawFoodContact;

	public YesNoUnknown getRawFoodContact() {
		return rawFoodContact;
	}

	public void setRawFoodContact(YesNoUnknown rawFoodContact) {
		this.rawFoodContact = rawFoodContact;
	}

	@Column(columnDefinition = "text")
	private String rawFoodContactText;

	public String getRawFoodContactText() {
		return rawFoodContactText;
	}

	public void setRawFoodContactText(String rawFoodContactText) {
		this.rawFoodContactText = rawFoodContactText;
	}

	@Enumerated(EnumType.STRING)
	private SexualContact sexualContact;

	public SexualContact getSexualContact() {
		return sexualContact;
	}

	public void setSexualContact(SexualContact sexualContact) {
		this.sexualContact = sexualContact;
	}

	@Column(columnDefinition = "text")
	private String sexualExposureText;

	public String getSexualExposureText() {
		return sexualExposureText;
	}

	public void setSexualExposureText(String sexualExposureText) {
		this.sexualExposureText = sexualExposureText;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String shoppingForFoodDetails;

	public String getShoppingForFoodDetails() {
		return shoppingForFoodDetails;
	}

	public void setShoppingForFoodDetails(String shoppingForFoodDetails) {
		this.shoppingForFoodDetails = shoppingForFoodDetails;
	}

	@Column(columnDefinition = "text")
	private String subSettingsJson;
	@Transient
	private Set<ExposureSubSetting> subSettings;

	public String getSubSettingsJson() {
		return subSettingsJson;
	}

	public void setSubSettingsJson(String subSettingsJson) {
		this.subSettingsJson = subSettingsJson;
		this.subSettings = null;
	}

	@Transient // Needed for merge logic
	public Set<ExposureSubSetting> getSubSettings() {
		if (subSettings == null && subSettingsJson != null) {
			Type type = new TypeToken<Set<ExposureSubSetting>>() {
			}.getType();
			subSettings = new Gson().fromJson(subSettingsJson, type);
		}
		return subSettings == null ? null : Collections.unmodifiableSet(subSettings);
	}

	public void setSubSettings(Set<ExposureSubSetting> subSettings) {
		if (subSettings == null) {
			this.subSettings = null;
			this.subSettingsJson = null;
		} else {
			this.subSettings = new HashSet<>(subSettings);
			this.subSettingsJson = new Gson().toJson(subSettings.stream().map(ExposureSubSetting::name).sorted().collect(Collectors.toList()));
		}
	}

	@Enumerated(EnumType.STRING)
	private SwimmingLocation swimmingLocation;

	public SwimmingLocation getSwimmingLocation() {
		return swimmingLocation;
	}

	public void setSwimmingLocation(SwimmingLocation swimmingLocation) {
		this.swimmingLocation = swimmingLocation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String swimmingLocationType;

	public String getSwimmingLocationType() {
		return swimmingLocationType;
	}

	public void setSwimmingLocationType(String swimmingLocationType) {
		this.swimmingLocationType = swimmingLocationType;
	}

	@Column(columnDefinition = "text")
	private String symptomaticIndividualText;

	public String getSymptomaticIndividualText() {
		return symptomaticIndividualText;
	}

	public void setSymptomaticIndividualText(String symptomaticIndividualText) {
		this.symptomaticIndividualText = symptomaticIndividualText;
	}

	@Enumerated(EnumType.STRING)
	private TravelAccommodation travelAccommodation;

	public TravelAccommodation getTravelAccommodation() {
		return travelAccommodation;
	}

	public void setTravelAccommodation(TravelAccommodation travelAccommodation) {
		this.travelAccommodation = travelAccommodation;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String travelAccommodationType;

	public String getTravelAccommodationType() {
		return travelAccommodationType;
	}

	public void setTravelAccommodationType(String travelAccommodationType) {
		this.travelAccommodationType = travelAccommodationType;
	}

	@Enumerated(EnumType.STRING)
	private TravelPurpose travelPurpose;

	public TravelPurpose getTravelPurpose() {
		return travelPurpose;
	}

	public void setTravelPurpose(TravelPurpose travelPurpose) {
		this.travelPurpose = travelPurpose;
	}

	@Column(columnDefinition = "text")
	private String travelPurposeDetails;

	public String getTravelPurposeDetails() {
		return travelPurposeDetails;
	}

	public void setTravelPurposeDetails(String travelPurposeDetails) {
		this.travelPurposeDetails = travelPurposeDetails;
	}

	@Enumerated(EnumType.STRING)
	private TypeOfChildcareFacility typeOfChildcareFacility;

	public TypeOfChildcareFacility getTypeOfChildcareFacility() {
		return typeOfChildcareFacility;
	}

	public void setTypeOfChildcareFacility(TypeOfChildcareFacility typeOfChildcareFacility) {
		this.typeOfChildcareFacility = typeOfChildcareFacility;
	}

	public String getAdditionalFieldsJson() {
		return additionalFieldsJson;
	}

	public void setAdditionalFieldsJson(String additionalFieldsJson) {
		this.additionalFieldsJson = additionalFieldsJson;
	}
}
