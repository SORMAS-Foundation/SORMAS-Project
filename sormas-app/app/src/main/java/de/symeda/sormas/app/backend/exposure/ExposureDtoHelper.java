package de.symeda.sormas.app.backend.exposure;

import java.util.List;

import de.symeda.sormas.api.PostResponse;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.app.backend.common.AdoDtoHelper;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.contact.Contact;
import de.symeda.sormas.app.backend.contact.ContactDtoHelper;
import de.symeda.sormas.app.backend.location.Location;
import de.symeda.sormas.app.backend.location.LocationDtoHelper;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.backend.user.UserDtoHelper;
import de.symeda.sormas.app.rest.NoConnectionException;
import retrofit2.Call;

public class ExposureDtoHelper extends AdoDtoHelper<Exposure, ExposureDto> {

	private final LocationDtoHelper locationDtoHelper;

	public ExposureDtoHelper() {
		locationDtoHelper = new LocationDtoHelper();
	}

	@Override
	protected Class<Exposure> getAdoClass() {
		return Exposure.class;
	}

	@Override
	protected Class<ExposureDto> getDtoClass() {
		return ExposureDto.class;
	}

	@Override
	protected Call<List<ExposureDto>> pullAllSince(long since, Integer size, String lastSynchronizedUuid)  throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	protected Call<List<ExposureDto>> pullByUuids(List<String> uuids) throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	protected Call<List<PostResponse>> pushAll(List<ExposureDto> exposureDtos) throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	protected void fillInnerFromDto(Exposure target, ExposureDto source) {

		// Info: Epi Data is set by calling method

		target.setAnimalCondition(source.getAnimalCondition());
		target.setTypeOfAnimal(source.getTypeOfAnimal());
		target.setTypeOfAnimalDetails(source.getTypeOfAnimalDetails());
		target.setExposureRole(source.getExposureRole());
		target.setAnimalContactType(source.getAnimalContactType());
		target.setAnimalContactTypeDetails(source.getAnimalContactTypeDetails());
		target.setAnimalMarket(source.getAnimalMarket());
		target.setAnimalVaccinated(source.getAnimalVaccinated());
		target.setContactToBodyFluids(source.getContactToBodyFluids());
		target.setContactToCase(DatabaseHelper.getContactDao().getByReferenceDto(source.getContactToCase()));
		target.setDeceasedPersonIll(source.getDeceasedPersonIll());
		target.setDeceasedPersonName(source.getDeceasedPersonName());
		target.setDeceasedPersonRelation(source.getDeceasedPersonRelation());
		target.setDescription(source.getDescription());
		target.setEatingRawAnimalProducts(source.getEatingRawAnimalProducts());
		target.setEndDate(source.getEndDate());
		target.setAdditionalFieldsJson(source.getAdditionalFieldsJson());
		target.setExposureType(source.getExposureType());
		target.setExposureTypeDetails(source.getExposureTypeDetails());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setGatheringType(source.getGatheringType());
		target.setHabitationDetails(source.getHabitationDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHandlingAnimals(source.getHandlingAnimals());
		target.setHandlingSamples(source.getHandlingSamples());
		target.setIndoors(source.getIndoors());
		target.setLocation(locationDtoHelper.fillOrCreateFromDto(target.getLocation(), source.getLocation()));
		target.setLongFaceToFaceContact(source.getLongFaceToFaceContact());
		target.setOtherProtectiveMeasures(source.getOtherProtectiveMeasures());
		target.setProtectiveMeasuresDetails(source.getProtectiveMeasuresDetails());
		target.setOutdoors(source.getOutdoors());
		target.setPercutaneous(source.getPercutaneous());
		target.setPhysicalContactDuringPreparation(source.getPhysicalContactDuringPreparation());
		target.setPhysicalContactWithBody(source.getPhysicalContactWithBody());
		target.setReportingUser(DatabaseHelper.getUserDao().getByReferenceDto(source.getReportingUser()));
		target.setProbableInfectionEnvironment(source.isProbableInfectionEnvironment());
		target.setShortDistance(source.getShortDistance());
		target.setStartDate(source.getStartDate());
		target.setWearingMask(source.getWearingMask());
		target.setWearingPpe(source.getWearingPpe());
		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());
		target.setBodyOfWater(source.getBodyOfWater());
		target.setWaterSource(source.getWaterSource());
		target.setWaterSourceDetails(source.getWaterSourceDetails());
		target.setProphylaxis(source.getProphylaxis());
		target.setProphylaxisDate(source.getProphylaxisDate());
		target.setRiskArea(source.getRiskArea());
		target.setLargeAttendanceNumber(source.getLargeAttendanceNumber());

		target.setAnimalCategory(source.getAnimalCategory());
		target.setAnimalCategoryDetails(source.getAnimalCategoryDetails());
		target.setAnimalLocation(source.getAnimalLocation());
		target.setAnimalLocationText(source.getAnimalLocationText());
		target.setChildcareFacilityDetails(source.getChildcareFacilityDetails());
		target.setConditionOfAnimal(source.getConditionOfAnimal());
		target.setContactFactorDetails(source.getContactFactorDetails());
		target.setContactFactors(source.getContactFactors());
		target.setDomesticSwimming(source.getDomesticSwimming());
		target.setExposureCategory(source.getExposureCategory());
		target.setExposureComment(source.getExposureComment());
		target.setExposureSetting(source.getExposureSetting());
		target.setExposureSettingDetails(source.getExposureSettingDetails());
		target.setExposureSubSettingDetails(source.getExposureSubSettingDetails());
		target.setFomiteTransmissionLocation(source.getFomiteTransmissionLocation());
		target.setHealthcareAssociatedExposure(source.getHealthcareAssociatedExposure());
		target.setInternationalSwimming(source.getInternationalSwimming());
		target.setLaboratoryAssociatedExposure(source.getLaboratoryAssociatedExposure());
		target.setProphylaxisAdherence(source.getProphylaxisAdherence());
		target.setProphylaxisAdherenceDetails(source.getProphylaxisAdherenceDetails());
		target.setProtectiveMeasureDetails(source.getProtectiveMeasureDetails());
		target.setProtectiveMeasures(source.getProtectiveMeasures());
		target.setRawFoodContact(source.getRawFoodContact());
		target.setRawFoodContactText(source.getRawFoodContactText());
		target.setSexualContact(source.getSexualContact());
		target.setSexualExposureText(source.getSexualExposureText());
		target.setShoppingForFoodDetails(source.getShoppingForFoodDetails());
		target.setSubSettings(source.getSubSettings());
		target.setSwimmingLocation(source.getSwimmingLocation());
		target.setSwimmingLocationType(source.getSwimmingLocationType());
		target.setSymptomaticIndividualText(source.getSymptomaticIndividualText());
		target.setTravelAccommodation(source.getTravelAccommodation());
		target.setTravelAccommodationType(source.getTravelAccommodationType());
		target.setTravelPurpose(source.getTravelPurpose());
		target.setTravelPurposeDetails(source.getTravelPurposeDetails());
		target.setTypeOfChildcareFacility(source.getTypeOfChildcareFacility());
	}

	@Override
	protected void fillInnerFromAdo(ExposureDto target, Exposure source) {

		if (source.getLocation() != null) {
			Location location = DatabaseHelper.getLocationDao().queryForId(source.getLocation().getId());
			target.setLocation(locationDtoHelper.adoToDto(location));
		} else {
			target.setLocation(null);
		}

		if (source.getContactToCase() != null) {
			Contact contactToCase = DatabaseHelper.getContactDao().queryForId(source.getContactToCase().getId());
			target.setContactToCase(ContactDtoHelper.toReferenceDto(contactToCase));
		} else {
			target.setContactToCase(null);
		}

		if (source.getReportingUser() != null) {
			User reportingUser = DatabaseHelper.getUserDao().queryForId(source.getReportingUser().getId());
			target.setReportingUser(UserDtoHelper.toReferenceDto(reportingUser));
		} else {
			target.setReportingUser(null);
		}

		target.setAnimalCondition(source.getAnimalCondition());
		target.setTypeOfAnimal(source.getTypeOfAnimal());
		target.setTypeOfAnimalDetails(source.getTypeOfAnimalDetails());
		target.setExposureRole(source.getExposureRole());
		target.setAnimalContactType(source.getAnimalContactType());
		target.setAnimalContactTypeDetails(source.getAnimalContactTypeDetails());
		target.setAnimalMarket(source.getAnimalMarket());
		target.setAnimalVaccinated(source.getAnimalVaccinated());
		target.setContactToBodyFluids(source.getContactToBodyFluids());
		target.setDeceasedPersonIll(source.getDeceasedPersonIll());
		target.setDeceasedPersonName(source.getDeceasedPersonName());
		target.setDeceasedPersonRelation(source.getDeceasedPersonRelation());
		target.setDescription(source.getDescription());
		target.setEatingRawAnimalProducts(source.getEatingRawAnimalProducts());
		target.setEndDate(source.getEndDate());
		target.setAdditionalFieldsJson(source.getAdditionalFieldsJson());
		target.setExposureType(source.getExposureType());
		target.setExposureTypeDetails(source.getExposureTypeDetails());
		target.setGatheringDetails(source.getGatheringDetails());
		target.setGatheringType(source.getGatheringType());
		target.setHabitationDetails(source.getHabitationDetails());
		target.setHabitationType(source.getHabitationType());
		target.setHandlingAnimals(source.getHandlingAnimals());
		target.setHandlingSamples(source.getHandlingSamples());
		target.setIndoors(source.getIndoors());
		target.setLongFaceToFaceContact(source.getLongFaceToFaceContact());
		target.setOtherProtectiveMeasures(source.getOtherProtectiveMeasures());
		target.setProtectiveMeasuresDetails(source.getProtectiveMeasuresDetails());
		target.setOutdoors(source.getOutdoors());
		target.setPercutaneous(source.getPercutaneous());
		target.setPhysicalContactDuringPreparation(source.getPhysicalContactDuringPreparation());
		target.setPhysicalContactWithBody(source.getPhysicalContactWithBody());
		target.setShortDistance(source.getShortDistance());
		target.setProbableInfectionEnvironment(source.isProbableInfectionEnvironment());
		target.setStartDate(source.getStartDate());
		target.setWearingMask(source.getWearingMask());
		target.setWearingPpe(source.getWearingPpe());
		target.setTypeOfPlace(source.getTypeOfPlace());
		target.setTypeOfPlaceDetails(source.getTypeOfPlaceDetails());
		target.setMeansOfTransport(source.getMeansOfTransport());
		target.setMeansOfTransportDetails(source.getMeansOfTransportDetails());
		target.setConnectionNumber(source.getConnectionNumber());
		target.setSeatNumber(source.getSeatNumber());
		target.setWorkEnvironment(source.getWorkEnvironment());
		target.setBodyOfWater(source.getBodyOfWater());
		target.setWaterSource(source.getWaterSource());
		target.setWaterSourceDetails(source.getWaterSourceDetails());
		target.setProphylaxis(source.getProphylaxis());
		target.setProphylaxisDate(source.getProphylaxisDate());
		target.setRiskArea(source.getRiskArea());
		target.setLargeAttendanceNumber(source.getLargeAttendanceNumber());

		target.setAnimalCategory(source.getAnimalCategory());
		target.setAnimalCategoryDetails(source.getAnimalCategoryDetails());
		target.setAnimalLocation(source.getAnimalLocation());
		target.setAnimalLocationText(source.getAnimalLocationText());
		target.setChildcareFacilityDetails(source.getChildcareFacilityDetails());
		target.setConditionOfAnimal(source.getConditionOfAnimal());
		target.setContactFactorDetails(source.getContactFactorDetails());
		target.setContactFactors(source.getContactFactors());
		target.setDomesticSwimming(source.getDomesticSwimming());
		target.setExposureCategory(source.getExposureCategory());
		target.setExposureComment(source.getExposureComment());
		target.setExposureSetting(source.getExposureSetting());
		target.setExposureSettingDetails(source.getExposureSettingDetails());
		target.setExposureSubSettingDetails(source.getExposureSubSettingDetails());
		target.setFomiteTransmissionLocation(source.getFomiteTransmissionLocation());
		target.setHealthcareAssociatedExposure(source.getHealthcareAssociatedExposure());
		target.setInternationalSwimming(source.getInternationalSwimming());
		target.setLaboratoryAssociatedExposure(source.getLaboratoryAssociatedExposure());
		target.setProphylaxisAdherence(source.getProphylaxisAdherence());
		target.setProphylaxisAdherenceDetails(source.getProphylaxisAdherenceDetails());
		target.setProtectiveMeasureDetails(source.getProtectiveMeasureDetails());
		target.setProtectiveMeasures(source.getProtectiveMeasures());
		target.setRawFoodContact(source.getRawFoodContact());
		target.setRawFoodContactText(source.getRawFoodContactText());
		target.setSexualContact(source.getSexualContact());
		target.setSexualExposureText(source.getSexualExposureText());
		target.setShoppingForFoodDetails(source.getShoppingForFoodDetails());
		target.setSubSettings(source.getSubSettings());
		target.setSwimmingLocation(source.getSwimmingLocation());
		target.setSwimmingLocationType(source.getSwimmingLocationType());
		target.setSymptomaticIndividualText(source.getSymptomaticIndividualText());
		target.setTravelAccommodation(source.getTravelAccommodation());
		target.setTravelAccommodationType(source.getTravelAccommodationType());
		target.setTravelPurpose(source.getTravelPurpose());
		target.setTravelPurposeDetails(source.getTravelPurposeDetails());
		target.setTypeOfChildcareFacility(source.getTypeOfChildcareFacility());
	}

    @Override
    protected long getApproximateJsonSizeInBytes() {
        return 0;
    }
}
