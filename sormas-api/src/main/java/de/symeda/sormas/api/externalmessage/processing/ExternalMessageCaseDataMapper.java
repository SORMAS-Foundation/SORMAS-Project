package de.symeda.sormas.api.externalmessage.processing;

import org.apache.commons.lang3.SerializationUtils;

import de.symeda.sormas.api.EntityDto;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.utils.DataHelper;

/**
 * 'Nested' ExternalMessages use {@link ExternalMessageCaseDataDto} containing {@link EntityDto}s which must be reset and interconnected.
 */
final class ExternalMessageCaseDataMapper {

	private ExternalMessageCaseDataMapper() {
	}

	static PersonDto buildPerson(ExternalMessageCaseDataDto source) {
		PersonDto person = copyForCreation(source.getPerson());
		if (person.getAddress() == null) {
			person.setAddress(PersonDto.build().getAddress());
		} else {
			resetIdentity(person.getAddress());
		}
		person.getAddresses().forEach(ExternalMessageCaseDataMapper::resetIdentity);
		person.getPersonContactDetails().forEach(contact -> {
			resetIdentity(contact);
			contact.setPerson(person.toReference());
		});
		return person;
	}

	static CaseDataDto buildCase(ExternalMessageCaseDataDto source, PersonDto person) {
		CaseDataDto caze = copyForCreation(source.getCaseData());
		caze.setPerson(person.toReference());
		CaseDataDto defaults = CaseDataDto.build(caze.getPerson(), caze.getDisease());
		caze.setHospitalization(prepareChild(caze.getHospitalization(), defaults.getHospitalization()));
		caze.setEpiData(prepareChild(caze.getEpiData(), defaults.getEpiData()));
		caze.setSymptoms(prepareChild(caze.getSymptoms(), defaults.getSymptoms()));
		caze.setTherapy(prepareChild(caze.getTherapy(), defaults.getTherapy()));
		caze.setHealthConditions(prepareChild(caze.getHealthConditions(), defaults.getHealthConditions()));
		caze.setClinicalCourse(prepareChild(caze.getClinicalCourse(), defaults.getClinicalCourse()));
		caze.setMaternalHistory(prepareChild(caze.getMaternalHistory(), defaults.getMaternalHistory()));
		caze.setPortHealthInfo(prepareChild(caze.getPortHealthInfo(), defaults.getPortHealthInfo()));
		caze.getHospitalization().getPreviousHospitalizations().forEach(ExternalMessageCaseDataMapper::resetIdentity);
		caze.getEpiData().getActivitiesAsCase().forEach(activity -> {
			resetIdentity(activity);
			resetIdentity(activity.getLocation());
		});
		caze.getEpiData().getExposures().forEach(exposure -> {
			resetIdentity(exposure);
			resetIdentity(exposure.getLocation());
		});
		if (source.getNotifier() != null) {
			caze.setNotifier(null);
		}
		if (caze.getInvestigationStatus() == null) {
			caze.setInvestigationStatus(defaults.getInvestigationStatus());
		}
		if (caze.getCaseClassification() == null) {
			caze.setCaseClassification(defaults.getCaseClassification());
		}
		if (caze.getOutcome() == null) {
			caze.setOutcome(defaults.getOutcome());
		}
		if (caze.getCaseOrigin() == null) {
			caze.setCaseOrigin(defaults.getCaseOrigin());
		}
		if (caze.getFollowUpStatus() == null) {
			caze.setFollowUpStatus(defaults.getFollowUpStatus());
		}
		return caze;
	}

	static <T extends EntityDto> T copyForCreation(T source) {
		T copy = SerializationUtils.clone(source);
		resetIdentity(copy);
		return copy;
	}

	private static <T extends EntityDto> T prepareChild(T child, T defaultChild) {
		if (child == null) {
			return defaultChild;
		}
		resetIdentity(child);
		return child;
	}

	private static void resetIdentity(EntityDto dto) {
		if (dto == null) {
			return;
		}
		dto.setUuid(DataHelper.createUuid());
		dto.setCreationDate(null);
		dto.setChangeDate(null);
	}
}
