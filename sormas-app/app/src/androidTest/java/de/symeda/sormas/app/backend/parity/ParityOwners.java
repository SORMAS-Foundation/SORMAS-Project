package de.symeda.sormas.app.backend.parity;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import de.symeda.sormas.api.EntityDto;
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
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.api.therapy.PrescriptionDto;
import de.symeda.sormas.api.therapy.TherapyDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.api.visit.VisitDto;
import de.symeda.sormas.app.backend.campaign.data.CampaignFormDataDtoHelper;
import de.symeda.sormas.app.backend.caze.CaseDtoHelper;
import de.symeda.sormas.app.backend.clinicalcourse.ClinicalVisitDtoHelper;
import de.symeda.sormas.app.backend.common.AbstractAdoDao;
import de.symeda.sormas.app.backend.common.AbstractDomainObject;
import de.symeda.sormas.app.backend.common.AdoDtoHelper;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.contact.ContactDtoHelper;
import de.symeda.sormas.app.backend.environment.EnvironmentDtoHelper;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSampleDtoHelper;
import de.symeda.sormas.app.backend.event.EventDtoHelper;
import de.symeda.sormas.app.backend.event.EventParticipantDtoHelper;
import de.symeda.sormas.app.backend.immunization.ImmunizationDtoHelper;
import de.symeda.sormas.app.backend.person.PersonDtoHelper;
import de.symeda.sormas.app.backend.report.AggregateReportDtoHelper;
import de.symeda.sormas.app.backend.report.WeeklyReportDtoHelper;
import de.symeda.sormas.app.backend.sample.AdditionalTestDtoHelper;
import de.symeda.sormas.app.backend.sample.DrugSusceptibility;
import de.symeda.sormas.app.backend.sample.DrugSusceptibilityDtoHelper;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.PathogenTestDtoHelper;
import de.symeda.sormas.app.backend.sample.SampleDtoHelper;
import de.symeda.sormas.app.backend.task.TaskDtoHelper;
import de.symeda.sormas.app.backend.therapy.PrescriptionDtoHelper;
import de.symeda.sormas.app.backend.therapy.TreatmentDtoHelper;
import de.symeda.sormas.app.backend.visit.VisitDtoHelper;

final class ParityOwners {

	private static final Map<Class<? extends EntityDto>, AdoDtoHelper<?, ?>> PULLED = new HashMap<>();
	private static final Map<Class<? extends EntityDto>, Route> PARTS = new HashMap<>();
	private static final Map<Class<? extends EntityDto>, Function<AbstractDomainObject, EntityDto>> STORED_PARTS = new HashMap<>();

	static {
		PULLED.put(CaseDataDto.class, new CaseDtoHelper());
		PULLED.put(ContactDto.class, new ContactDtoHelper());
		PULLED.put(PersonDto.class, new PersonDtoHelper());
		PULLED.put(EventDto.class, new EventDtoHelper());
		PULLED.put(EventParticipantDto.class, new EventParticipantDtoHelper());
		PULLED.put(ImmunizationDto.class, new ImmunizationDtoHelper());
		PULLED.put(TaskDto.class, new TaskDtoHelper());
		PULLED.put(SampleDto.class, new SampleDtoHelper());
		PULLED.put(PathogenTestDto.class, new PathogenTestDtoHelper());
		PULLED.put(AdditionalTestDto.class, new AdditionalTestDtoHelper());
		PULLED.put(EnvironmentDto.class, new EnvironmentDtoHelper());
		PULLED.put(EnvironmentSampleDto.class, new EnvironmentSampleDtoHelper());
		PULLED.put(VisitDto.class, new VisitDtoHelper());
		PULLED.put(TreatmentDto.class, new TreatmentDtoHelper());
		PULLED.put(PrescriptionDto.class, new PrescriptionDtoHelper());
		PULLED.put(ClinicalVisitDto.class, new ClinicalVisitDtoHelper());
		PULLED.put(CampaignFormDataDto.class, new CampaignFormDataDtoHelper());
		PULLED.put(WeeklyReportDto.class, new WeeklyReportDtoHelper());
		PULLED.put(AggregateReportDto.class, new AggregateReportDtoHelper());

		PARTS.put(SymptomsDto.class, new Route(CaseDataDto.class, CaseDataDto.SYMPTOMS));
		PARTS.put(HospitalizationDto.class, new Route(CaseDataDto.class, CaseDataDto.HOSPITALIZATION));
		PARTS.put(PreviousHospitalizationDto.class, new Route(CaseDataDto.class, CaseDataDto.HOSPITALIZATION, HospitalizationDto.PREVIOUS_HOSPITALIZATIONS));
		PARTS.put(EpiDataDto.class, new Route(CaseDataDto.class, CaseDataDto.EPI_DATA));
		PARTS.put(ExposureDto.class, new Route(CaseDataDto.class, CaseDataDto.EPI_DATA, EpiDataDto.EXPOSURES));
		PARTS.put(ActivityAsCaseDto.class, new Route(CaseDataDto.class, CaseDataDto.EPI_DATA, EpiDataDto.ACTIVITIES_AS_CASE));
		PARTS.put(HealthConditionsDto.class, new Route(CaseDataDto.class, CaseDataDto.HEALTH_CONDITIONS));
		PARTS.put(TherapyDto.class, new Route(CaseDataDto.class, CaseDataDto.THERAPY));
		PARTS.put(ClinicalCourseDto.class, new Route(CaseDataDto.class, CaseDataDto.CLINICAL_COURSE));
		PARTS.put(MaternalHistoryDto.class, new Route(CaseDataDto.class, CaseDataDto.MATERNAL_HISTORY));
		PARTS.put(PortHealthInfoDto.class, new Route(CaseDataDto.class, CaseDataDto.PORT_HEALTH_INFO));
		PARTS.put(SormasToSormasOriginInfoDto.class, new Route(CaseDataDto.class, CaseDataDto.SORMAS_TO_SORMAS_ORIGIN_INFO));
		PARTS.put(LocationDto.class, new Route(PersonDto.class, PersonDto.ADDRESS));
		PARTS.put(PersonContactDetailDto.class, new Route(PersonDto.class, PersonDto.PERSON_CONTACT_DETAILS));
		PARTS.put(VaccinationDto.class, new Route(ImmunizationDto.class, ImmunizationDto.VACCINATIONS));
		PARTS.put(DrugSusceptibilityDto.class, new Route(PathogenTestDto.class, PathogenTestDto.DRUG_SUSCEPTIBILITY));
		PARTS.put(WeeklyReportEntryDto.class, new Route(WeeklyReportDto.class, WeeklyReportDto.REPORT_ENTRIES));

		// The owner pushes the grid only when changed locally, so read it stored
		STORED_PARTS.put(DrugSusceptibilityDto.class, stored -> {
			DrugSusceptibility grid = ((PathogenTest) stored).getDrugSusceptibility();
			return grid == null
				? null
				: new DrugSusceptibilityDtoHelper().adoToDto(DatabaseHelper.getDrugSusceptibilityDao().queryForId(grid.getId()));
		});
	}

	private ParityOwners() {
	}

	static Class<? extends EntityDto> ownerOf(Class<? extends EntityDto> dto) {
		return PULLED.containsKey(dto) ? dto : route(dto).owner;
	}

	static List<String> pathTo(Class<? extends EntityDto> dto) {
		return PULLED.containsKey(dto) ? Collections.emptyList() : route(dto).path;
	}

	static boolean isRoutedThrough(Class<? extends EntityDto> child, String listProperty) {
		Route route = PARTS.get(child);
		return route != null && route.path.get(route.path.size() - 1).equals(listProperty);
	}

	private static Route route(Class<? extends EntityDto> dto) {
		Route route = PARTS.get(dto);
		if (route == null) {
			throw new IllegalStateException("No owner known for " + dto.getSimpleName());
		}
		return route;
	}

	static EntityDto partAt(EntityDto owner, List<String> path) {
		Object current = owner;
		for (String property : path) {
			current = read(current, property);
			if (current instanceof List) {
				current = ((List<?>) current).get(0);
			}
		}
		return (EntityDto) current;
	}

	static void placeAt(EntityDto owner, List<String> path, EntityDto part) {
		Object parent = owner;
		for (String property : path.subList(0, path.size() - 1)) {
			Object child = read(parent, property);
			if (child == null) {
				child = ParityValues.newDto(setter(parent, property).getParameterTypes()[0].asSubclass(EntityDto.class));
				write(parent, property, child);
			}
			parent = child;
		}
		String property = path.get(path.size() - 1);
		boolean list = List.class.isAssignableFrom(setter(parent, property).getParameterTypes()[0]);
		write(parent, property, list ? new ArrayList<>(Collections.singletonList(part)) : part);
	}

	private static Method setter(Object bean, String property) {
		return ParityProperties.writableDtoProperties(bean.getClass()).get(property);
	}

	private static void write(Object bean, String property, Object value) {
		try {
			setter(bean, property).invoke(bean, value);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(property, e);
		}
	}

	@SuppressWarnings({
		"unchecked",
		"rawtypes" })
	static EntityDto pullAndReadPart(EntityDto owner, Class<? extends EntityDto> part, List<String> path) throws Exception {
		AdoDtoHelper helper = PULLED.get(owner.getClass());
		Class<? extends AbstractDomainObject> entity = ParityAreas.find(owner.getClass()).entity;
		AbstractAdoDao dao = DatabaseHelper.getAdoDao(entity);
		helper.handlePulledList(dao, Collections.singletonList(owner));
		AbstractDomainObject stored = dao.queryUuid(owner.getUuid());
		if (stored == null) {
			throw new AssertionError("Pulled " + owner.getClass().getSimpleName() + " was not stored");
		}
		Function<AbstractDomainObject, EntityDto> storedPart = STORED_PARTS.get(part);
		return storedPart != null ? storedPart.apply(stored) : partAt(helper.adoToDto(stored), path);
	}

	static Object read(Object bean, String property) {
		try {
			return ParityProperties.getter(bean.getClass(), property).invoke(bean);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(property, e);
		}
	}

	private static final class Route {

		private final Class<? extends EntityDto> owner;
		private final List<String> path;

		private Route(Class<? extends EntityDto> owner, String... path) {
			this.owner = owner;
			this.path = Arrays.asList(path);
		}
	}
}
