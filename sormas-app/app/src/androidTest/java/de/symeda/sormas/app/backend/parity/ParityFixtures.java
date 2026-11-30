package de.symeda.sormas.app.backend.parity;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.symeda.sormas.api.campaign.CampaignReferenceDto;
import de.symeda.sormas.api.campaign.data.CampaignFormDataDto;
import de.symeda.sormas.api.campaign.form.CampaignFormMetaReferenceDto;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleReferenceDto;
import de.symeda.sormas.api.immunization.ImmunizationReferenceDto;
import de.symeda.sormas.api.infrastructure.area.AreaReferenceDto;
import de.symeda.sormas.api.infrastructure.continent.ContinentReferenceDto;
import de.symeda.sormas.api.infrastructure.pointofentry.PointOfEntryReferenceDto;
import de.symeda.sormas.api.infrastructure.pointofentry.PointOfEntryType;
import de.symeda.sormas.api.infrastructure.subcontinent.SubcontinentReferenceDto;
import de.symeda.sormas.api.therapy.PrescriptionReferenceDto;
import de.symeda.sormas.app.backend.campaign.Campaign;
import de.symeda.sormas.app.backend.campaign.form.CampaignFormMeta;
import de.symeda.sormas.app.backend.common.AbstractDomainObject;
import de.symeda.sormas.app.backend.pointofentry.PointOfEntry;
import de.symeda.sormas.app.backend.region.Area;
import de.symeda.sormas.app.backend.region.Continent;
import de.symeda.sormas.app.backend.region.Subcontinent;
import de.symeda.sormas.app.backend.therapy.Prescription;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.clinicalcourse.ClinicalCourseReferenceDto;
import de.symeda.sormas.api.contact.ContactDto;
import de.symeda.sormas.api.contact.ContactReferenceDto;
import de.symeda.sormas.api.customizableenum.CustomizableEnumType;
import de.symeda.sormas.api.environment.EnvironmentReferenceDto;
import de.symeda.sormas.api.environment.environmentsample.EnvironmentSampleDto;
import de.symeda.sormas.api.event.EventParticipantDto;
import de.symeda.sormas.api.event.EventParticipantReferenceDto;
import de.symeda.sormas.api.event.EventReferenceDto;
import de.symeda.sormas.api.immunization.ImmunizationDto;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.country.CountryReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.infrastructure.region.RegionReferenceDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.PersonReferenceDto;
import de.symeda.sormas.api.report.WeeklyReportDto;
import de.symeda.sormas.api.sample.AdditionalTestDto;
import de.symeda.sormas.api.sample.PathogenTestReferenceDto;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TherapyReferenceDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.travelentry.TravelEntryReferenceDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.visit.VisitDto;
import de.symeda.sormas.app.TestEntityCreator;
import de.symeda.sormas.app.TestHelper;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.customizableenum.CustomizableEnumValue;
import de.symeda.sormas.app.backend.environment.Environment;
import de.symeda.sormas.app.backend.event.Event;
import de.symeda.sormas.app.backend.event.EventParticipant;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.Sample;

final class ParityFixtures {

	private static final Map<Class<?>, List<String>> REQUIRED = new HashMap<>();

	static {
		REQUIRED.put(CaseDataDto.class, Arrays.asList(CaseDataDto.PERSON, CaseDataDto.CASE_CLASSIFICATION, CaseDataDto.INVESTIGATION_STATUS));
		REQUIRED.put(ContactDto.class, Collections.singletonList(ContactDto.PERSON));
		// The server copies the values on save and fails on none
		REQUIRED.put(CampaignFormDataDto.class, Collections.singletonList("formValues"));
		REQUIRED.put(PersonDto.class, Arrays.asList(PersonDto.FIRST_NAME, PersonDto.LAST_NAME, PersonDto.ADDRESS));
		REQUIRED.put(
			EnvironmentSampleDto.class,
			Arrays.asList(EnvironmentSampleDto.ENVIRONMENT, EnvironmentSampleDto.REPORTING_USER, EnvironmentSampleDto.LABORATORY, EnvironmentSampleDto.LOCATION));
		REQUIRED.put(EventParticipantDto.class, Arrays.asList(EventParticipantDto.EVENT, EventParticipantDto.PERSON));
		REQUIRED.put(ImmunizationDto.class, Collections.singletonList(ImmunizationDto.PERSON));
		REQUIRED.put(AdditionalTestDto.class, Collections.singletonList(AdditionalTestDto.SAMPLE));
		REQUIRED.put(PrescriptionDto.class, Collections.singletonList("therapy"));
		REQUIRED.put(TreatmentDto.class, Collections.singletonList("therapy"));
		REQUIRED.put(VisitDto.class, Arrays.asList(VisitDto.PERSON, VisitDto.VISIT_DATE_TIME));
		REQUIRED.put(WeeklyReportDto.class, Arrays.asList(WeeklyReportDto.TOTAL_NUMBER_OF_CASES, WeeklyReportDto.YEAR, WeeklyReportDto.EPI_WEEK));
	}

	private ParityFixtures() {
	}

	static List<String> requiredProperties(Class<?> ownerDto) {
		return REQUIRED.getOrDefault(ownerDto, Collections.emptyList());
	}

	static Map<Class<?>, String> createReferencedRows() throws SQLException {
		Map<Class<?>, String> uuids = new HashMap<>();
		uuids.put(CountryReferenceDto.class, TestHelper.COUNTRY_UUID);
		uuids.put(RegionReferenceDto.class, TestHelper.REGION_UUID);
		uuids.put(DistrictReferenceDto.class, TestHelper.DISTRICT_UUID);
		uuids.put(CommunityReferenceDto.class, TestHelper.COMMUNITY_UUID);
		uuids.put(FacilityReferenceDto.class, TestHelper.FACILITY_UUID);
		uuids.put(UserReferenceDto.class, TestHelper.USER_UUID);
		// No travel entry table in the app: tasks only carry the uuid
		uuids.put(TravelEntryReferenceDto.class, DataHelper.createUuid());

		Case caze = TestEntityCreator.createCase();
		uuids.put(PersonReferenceDto.class, caze.getPerson().getUuid());
		uuids.put(PersonDto.class, caze.getPerson().getUuid());
		uuids.put(CaseReferenceDto.class, caze.getUuid());
		uuids.put(TherapyReferenceDto.class, caze.getTherapy().getUuid());
		uuids.put(ClinicalCourseReferenceDto.class, caze.getClinicalCourse().getUuid());
		uuids.put(ContactReferenceDto.class, TestEntityCreator.createContact(caze).getUuid());

		Event event = TestEntityCreator.createEvent();
		uuids.put(EventReferenceDto.class, event.getUuid());
		EventParticipant eventParticipant = TestEntityCreator.createEventParticipant(event);
		uuids.put(EventParticipantReferenceDto.class, eventParticipant.getUuid());

		Sample sample = TestEntityCreator.createSample(caze);
		uuids.put(SampleReferenceDto.class, sample.getUuid());
		PathogenTest pathogenTest = TestEntityCreator.createSampleTest(sample);
		uuids.put(PathogenTestReferenceDto.class, pathogenTest.getUuid());

		Environment environment = TestEntityCreator.createEnvironment();
		uuids.put(EnvironmentReferenceDto.class, environment.getUuid());

		uuids.put(EnvironmentSampleReferenceDto.class, TestEntityCreator.createEnvironmentSample().getUuid());

		Prescription prescription = DatabaseHelper.getPrescriptionDao().build(caze);
		uuids.put(PrescriptionReferenceDto.class, insert(prescription));
		uuids.put(ImmunizationReferenceDto.class, insert(DatabaseHelper.getImmunizationDao().build(caze.getPerson())));

		Continent continent = new Continent();
		continent.setDefaultName("Continent");
		uuids.put(ContinentReferenceDto.class, insert(continent));
		Subcontinent subcontinent = new Subcontinent();
		subcontinent.setDefaultName("Subcontinent");
		subcontinent.setContinent(continent);
		uuids.put(SubcontinentReferenceDto.class, insert(subcontinent));
		Area area = new Area();
		area.setName("Area");
		uuids.put(AreaReferenceDto.class, insert(area));

		PointOfEntry pointOfEntry = new PointOfEntry();
		pointOfEntry.setName("Point of entry");
		pointOfEntry.setPointOfEntryType(PointOfEntryType.AIRPORT);
		pointOfEntry.setActive(true);
		uuids.put(PointOfEntryReferenceDto.class, insert(pointOfEntry));

		Campaign campaign = new Campaign();
		campaign.setName("Campaign");
		uuids.put(CampaignReferenceDto.class, insert(campaign));
		CampaignFormMeta campaignFormMeta = new CampaignFormMeta();
		campaignFormMeta.setFormName("Form");
		uuids.put(CampaignFormMetaReferenceDto.class, insert(campaignFormMeta));

		createCustomizableEnumValues();
		return uuids;
	}

	@SuppressWarnings("unchecked")
	private static <T extends AbstractDomainObject> String insert(T row) throws SQLException {
		if (row.getUuid() == null) {
			row.setUuid(DataHelper.createUuid());
		}
		row.setCreationDate(new Date());
		row.setChangeDate(new Date());
		DatabaseHelper.getAdoDao((Class<T>) row.getClass()).create(row);
		return row.getUuid();
	}

	private static void createCustomizableEnumValues() throws SQLException {
		for (CustomizableEnumType type : CustomizableEnumType.values()) {
			CustomizableEnumValue value = new CustomizableEnumValue();
			value.setDataType(type);
			value.setValue(ParityValues.CUSTOMIZABLE_ENUM_VALUE);
			value.setCaption(ParityValues.CUSTOMIZABLE_ENUM_VALUE);
			value.setActive(true);
			insert(value);
		}
		DatabaseHelper.getCustomizableEnumValueDao().clearCache();
	}
}
