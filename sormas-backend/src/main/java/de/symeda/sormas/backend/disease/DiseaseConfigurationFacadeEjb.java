/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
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

package de.symeda.sormas.backend.disease;

import static de.symeda.sormas.backend.util.QueryHelper.getResultList;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.annotation.security.PermitAll;
import javax.ejb.EJB;
import javax.ejb.LocalBean;
import javax.ejb.Lock;
import javax.ejb.LockType;
import javax.ejb.Stateless;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.validation.constraints.NotNull;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.audit.AuditIgnore;
import de.symeda.sormas.api.disease.DiseaseConfigurationCriteria;
import de.symeda.sormas.api.disease.DiseaseConfigurationDto;
import de.symeda.sormas.api.disease.DiseaseConfigurationFacade;
import de.symeda.sormas.api.disease.DiseaseConfigurationIndexDto;
import de.symeda.sormas.api.exposure.ExposureCategory;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.backend.common.ConfigFacadeEjb.ConfigFacadeEjbLocal;
import de.symeda.sormas.backend.common.sort.EntitySortUtils;
import de.symeda.sormas.backend.user.User;
import de.symeda.sormas.backend.user.UserService;
import de.symeda.sormas.backend.util.DtoHelper;
import de.symeda.sormas.backend.util.RightsAllowed;

@Stateless(name = "DiseaseConfigurationFacade")
public class DiseaseConfigurationFacadeEjb implements DiseaseConfigurationFacade {

	public static final Map<String, BiFunction<CriteriaBuilder, Root<DiseaseConfiguration>, Expression<?>>> SORTABLE_FIELDS_DICTIONARY =
		EntitySortUtils.defaultSort(
			DiseaseConfiguration.DISEASE,
			DiseaseConfiguration.ACTIVE,
			DiseaseConfiguration.PRIMARY_DISEASE,
			DiseaseConfiguration.CASE_SURVEILLANCE_ENABLED,
			DiseaseConfiguration.AGGREGATE_REPORTING_ENABLED,
			DiseaseConfiguration.FOLLOW_UP_ENABLED,
			DiseaseConfiguration.FOLLOW_UP_DURATION,
			DiseaseConfiguration.CASE_FOLLOW_UP_DURATION,
			DiseaseConfiguration.EVENT_PARTICIPANT_FOLLOW_UP_DURATION,
			DiseaseConfiguration.EXTENDED_CLASSIFICATION,
			DiseaseConfiguration.EXTENDED_CLASSIFICATION_MULTI,
			DiseaseConfiguration.AUTOMATIC_SAMPLE_ASSIGNMENT_THRESHOLD);

	protected final Logger logger = LoggerFactory.getLogger(getClass());

	@EJB
	private DiseaseConfigurationService service;
	@EJB
	private UserService userService;
	@EJB
	private ConfigFacadeEjbLocal configFacade;

	private static final List<Disease> activeDiseases = new ArrayList<>();
	private static final List<Disease> inactiveDiseases = new ArrayList<>();
	private static final List<Disease> primaryDiseases = new ArrayList<>();
	private static final List<Disease> nonPrimaryDiseases = new ArrayList<>();
	private static final List<Disease> caseSurveillanceDiseases = new ArrayList<>();
	private static final List<Disease> aggregateReportingDiseases = new ArrayList<>();
	private static final List<Disease> followUpEnabledDiseases = new ArrayList<>();
	private static final List<Disease> incubationEnabledDiseases = new ArrayList<>();
	private static final List<Disease> contagiousEnabledDiseases = new ArrayList<>();
	private static final Map<Disease, Set<Integer>> usualRangeExcludedYears = new EnumMap<>(Disease.class);

	private static final Map<Disease, Boolean> extendedClassificationDiseases = new EnumMap<>(Disease.class);
	private static final Map<Disease, Boolean> extendedClassificationMultiDiseases = new EnumMap<>(Disease.class);

	private static final Map<Disease, Integer> followUpDurations = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> caseFollowUpDurations = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> eventParticipantFollowUpDurations = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> maxIncubationPeriod = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> minIncubationPeriod = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> minContagiousPeriod = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> maxContagiousPeriod = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> automaticSampleAssignmentThresholds = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> vaccinationProtectionStartOffsetDays = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> vaccinationProtectionRequiredDoses = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> vaccinationProtectionDurationDays = new EnumMap<>(Disease.class);
	private static final Map<Disease, Boolean> vaccinationProtectionLifelong = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> recoveryProtectionStartOffsetDays = new EnumMap<>(Disease.class);
	private static final Map<Disease, Integer> recoveryProtectionDurationDays = new EnumMap<>(Disease.class);
	private static final Map<Disease, Boolean> recoveryProtectionLifelong = new EnumMap<>(Disease.class);

	@Override
	@PermitAll
	public List<DiseaseConfigurationDto> getAllAfter(Date date) {
		return service.getAllAfter(date).stream().map(d -> toDto(d)).collect(Collectors.toList());
	}

	@Override
	@PermitAll
	public DiseaseConfigurationDto getByUuid(String uuid) {
		DiseaseConfigurationDto dto = toDto(service.getByUuid(uuid));
		updateDtoNullPropertiesWithDefaultDiseaseEnumProperties(dto);
		return dto;
	}

	@Override
	public List<DiseaseConfigurationDto> getByUuids(List<String> uuids) {
		return service.getByUuids(uuids).stream().map(d -> toDto(d)).collect(Collectors.toList());
	}

	@Override
	public List<String> getAllUuids() {
		return service.getAllUuids();
	}

	@Lock(LockType.READ)
	@Override
	public long count(DiseaseConfigurationCriteria criteria) {
		return service.count((cb, root) -> service.buildCriteriaFilter(criteria, cb, root));
	}

	@Lock(LockType.READ)
	@RightsAllowed(UserRight._DISEASE_MANAGEMENT)
	@Override
	public List<DiseaseConfigurationIndexDto> getIndexList(
		DiseaseConfigurationCriteria criteria,
		Integer first,
		Integer max,
		List<SortProperty> sortProperties) {

		CriteriaBuilder cb = service.getEntityManager().getCriteriaBuilder();
		CriteriaQuery<DiseaseConfiguration> cq = cb.createQuery(DiseaseConfiguration.class);
		Root<DiseaseConfiguration> root = cq.from(DiseaseConfiguration.class);

		Predicate filter = null;
		if (criteria != null) {
			filter = service.buildCriteriaFilter(criteria, cb, root);
		}
		if (filter != null) {
			cq.where(filter);
		}

		if (CollectionUtils.isNotEmpty(sortProperties)) {
			cq.orderBy(sortProperties.stream().map(sortProperty -> {
				String sortPropertyName = sortProperty.propertyName;
				Expression<?> sortExpression = Optional.ofNullable(SORTABLE_FIELDS_DICTIONARY.get(sortPropertyName))
					.map(fct -> fct.apply(cb, root))
					.orElseThrow(
						() -> new IllegalArgumentException(
							String.format(
								"Invalid sort property: [%s] for [%s]. If must be sorted, then must be added into SORTABLE_FIELDS_DICTIONARY ",
								sortPropertyName,
								DiseaseConfiguration.class.getSimpleName())));
				return sortProperty.ascending ? cb.asc(sortExpression) : cb.desc(sortExpression);
			}).collect(Collectors.toList()));
		} else {
			cq.orderBy(cb.asc(root.get(DiseaseConfiguration.DISEASE)), cb.asc(root.get(DiseaseConfiguration.ACTIVE)));
		}

		cq.select(root);

		return getResultList(service.getEntityManager(), cq, first, max, this::toIndexDto);
	}

	public DiseaseConfigurationDto getDiseaseConfiguration(Disease disease) {
		return toDto(service.getDiseaseConfiguration(disease));
	}

	private DiseaseConfigurationIndexDto toIndexDto(DiseaseConfiguration entity) {

		if (entity == null) {
			return null;
		}

		DiseaseConfigurationIndexDto dto = new DiseaseConfigurationIndexDto();
		DtoHelper.fillDto(dto, entity);

		dto.setDisease(entity.getDisease());

		if (entity.getActive() != null) {
			dto.setActive(entity.getActive());
		} else {
			dto.setActive(dto.getDisease().isDefaultActive());
		}

		if (entity.getPrimaryDisease() != null) {
			dto.setPrimaryDisease(entity.getPrimaryDisease());
		} else {
			dto.setPrimaryDisease(dto.getDisease().isDefaultPrimary());
		}

		if (entity.getCaseSurveillanceEnabled() != null) {
			dto.setCaseSurveillanceEnabled(entity.getCaseSurveillanceEnabled());
		} else {
			dto.setCaseSurveillanceEnabled(dto.getDisease().isDefaultCaseSurveillanceEnabled());
		}

		if (entity.getAggregateReportingEnabled() != null) {
			dto.setAggregateReportingEnabled(entity.getAggregateReportingEnabled());
		} else {
			dto.setAggregateReportingEnabled(dto.getDisease().isDefaultAggregateReportingEnabled());
		}

		if (entity.getFollowUpEnabled() != null) {
			dto.setFollowUpEnabled(entity.getFollowUpEnabled());
		} else {
			dto.setFollowUpEnabled(dto.getDisease().isDefaultFollowUpEnabled());
		}

		if (entity.getFollowUpDuration() != null) {
			dto.setFollowUpDuration(entity.getFollowUpDuration());
		} else {
			dto.setFollowUpDuration(dto.getDisease().getDefaultFollowUpDuration());
		}

		dto.setCaseFollowUpDuration(entity.getCaseFollowUpDuration());
		dto.setEventParticipantFollowUpDuration(entity.getEventParticipantFollowUpDuration());
		dto.setIncubationPeriodEnabled(entity.getIncubationPeriodEnabled());
		dto.setMaxIncubationPeriod(entity.getMaxIncubationPeriod());
		dto.setMinIncubationPeriod(entity.getMinIncubationPeriod());
		dto.setCaseDefinitionText(entity.getCaseDefinitionText());
		if (entity.getIsContagious() != null) {
			dto.setIsContagious(entity.getIsContagious());
		} else {
			dto.setIsContagious(dto.getDisease().isContagious());
		}
		dto.setMaxContagiousPeriod(entity.getMaxContagiousPeriod());
		dto.setMinContagiousPeriod(entity.getMinContagiousPeriod());

		if (entity.getExtendedClassification() != null) {
			dto.setExtendedClassification(entity.getExtendedClassification());
		} else {
			dto.setExtendedClassification(dto.getDisease().isDefaultExtendedClassification());
		}

		if (entity.getExtendedClassificationMulti() != null) {
			dto.setExtendedClassificationMulti(entity.getExtendedClassificationMulti());
		} else {
			dto.setExtendedClassificationMulti(dto.getDisease().isDefaultExtendedClassificationMulti());
		}

		dto.setAgeGroups(entity.getAgeGroups());
		dto.setAutomaticSampleAssignmentThreshold(entity.getAutomaticSampleAssignmentThreshold());

		if (entity.getExposureCategories() != null && !entity.getExposureCategories().isEmpty()) {
			dto.setExposureCategoryNames(entity.getExposureCategories().stream().map(ExposureCategory::toString).collect(Collectors.joining(", ")));
		}

		return dto;
	}

	public void updateDtoNullPropertiesWithDefaultDiseaseEnumProperties(DiseaseConfigurationDto dto) {

		if (dto == null) {
			return;
		}

		if (dto.getActive() == null) {
			dto.setActive(dto.getDisease().isDefaultActive());
		}

		if (dto.getPrimaryDisease() == null) {
			dto.setPrimaryDisease(dto.getDisease().isDefaultPrimary());
		}

		if (dto.getCaseSurveillanceEnabled() == null) {
			dto.setCaseSurveillanceEnabled(dto.getDisease().isDefaultCaseSurveillanceEnabled());
		}

		if (dto.getAggregateReportingEnabled() == null) {
			dto.setAggregateReportingEnabled(dto.getDisease().isDefaultAggregateReportingEnabled());
		}

		if (dto.getFollowUpEnabled() == null) {
			dto.setFollowUpEnabled(dto.getDisease().isDefaultFollowUpEnabled());
		}

		if (dto.getFollowUpDuration() == null) {
			dto.setFollowUpDuration(dto.getDisease().getDefaultFollowUpDuration());
		}

		if (dto.getExtendedClassification() == null) {
			dto.setExtendedClassification(dto.getDisease().isDefaultExtendedClassification());
		}

		if (dto.getExtendedClassificationMulti() == null) {
			dto.setExtendedClassificationMulti(dto.getDisease().isDefaultExtendedClassificationMulti());
		}
		if (dto.getIncubationPeriodEnabled() == null) {
			dto.setIncubationPeriodEnabled(dto.getDisease().isDefaultIncubationPeriodEnabled());
		}
		if (dto.getMaxIncubationPeriod() == null) {
			dto.setMaxIncubationPeriod(dto.getDisease().getDefaultMaxIncubationPeriod());
		}
		if (dto.getMinIncubationPeriod() == null) {
			dto.setMinIncubationPeriod(dto.getDisease().getDefaultMinIncubationPeriod());
		}
		if (dto.getIsContagious() == null) {
			dto.setIsContagious(dto.getDisease().isContagious());
		}
		if (dto.getMaxContagiousPeriod() == null) {
			dto.setMaxContagiousPeriod(dto.getDisease().getDefaultMaxContagiousPeriod());
		}
		if (dto.getMinContagiousPeriod() == null) {
			dto.setMinContagiousPeriod(dto.getDisease().getDefaultMinContagiousPeriod());
		}
	}

	@Override
	public boolean isActiveDisease(Disease disease) {
		return activeDiseases.contains(disease);
	}

	@Override
	@AuditIgnore
	public List<Disease> getAllDiseases(Boolean active, Boolean primary, boolean caseSurveillance) {
		return getAllDiseases(active, primary, caseSurveillance, false);
	}

	@Override
	public List<Disease> getAllDiseases(Boolean active, Boolean primary, boolean caseSurveillance, boolean aggregateReporting) {

		User currentUser = userService.getCurrentUser();

		Set<Disease> diseases = EnumSet.noneOf(Disease.class);

		if (caseSurveillance) {
			if (CollectionUtils.isNotEmpty(currentUser.getLimitedDiseases())) {
				diseases.addAll(currentUser.getLimitedDiseases());
			} else {
				diseases.addAll(caseSurveillanceDiseases);
			}

			if (isTrue(primary)) {
				diseases.retainAll(primaryDiseases);
			} else if (isFalse(primary)) {
				diseases.retainAll(nonPrimaryDiseases);
			}
		}

		if (aggregateReporting) {
			diseases.addAll(aggregateReportingDiseases);
		}

		if (isTrue(active)) {
			diseases.retainAll(activeDiseases);
		} else if (isFalse(active)) {
			diseases.retainAll(inactiveDiseases);
		}

		return diseases.stream().sorted(Comparator.comparing(Disease::toString)).collect(Collectors.toList());
	}

	private static boolean isFalse(Boolean value) {
		return Boolean.FALSE.equals(value);
	}

	private static boolean isTrue(Boolean value) {
		return Boolean.TRUE.equals(value);
	}

	@Override
	public List<Disease> getAllDiseasesWithFollowUp(Boolean active, Boolean primary, boolean caseBased) {
		return getAllDiseases(active, primary, caseBased).stream().filter(d -> followUpEnabledDiseases.contains(d)).collect(Collectors.toList());
	}

	@Override
	public boolean usesExtendedClassification(Disease disease) {
		return extendedClassificationDiseases.get(disease);
	}

	@Override
	public boolean usesExtendedClassificationMulti(Disease disease) {
		return extendedClassificationMultiDiseases.get(disease);
	}

	@Override
	@PermitAll
	public boolean isCaseSurveillanceEnabled(Disease disease) {
		return caseSurveillanceDiseases.contains(disease);
	}

	@Override
	@PermitAll
	public Set<Integer> getUsualRangeExcludedYears(Disease disease) {
		return usualRangeExcludedYears.getOrDefault(disease, Collections.emptySet());
	}

	@Override
	public List<Disease> getAllActiveDiseases() {
		return activeDiseases;
	}

	@Override
	public boolean isPrimaryDisease(Disease disease) {
		return primaryDiseases.contains(disease);
	}

	@Override
	public boolean hasFollowUp(Disease disease) {
		return followUpEnabledDiseases.contains(disease);
	}

	@Override
	public List<Disease> getAllDiseasesWithFollowUp() {

		User currentUser = userService.getCurrentUser();
		if (CollectionUtils.isNotEmpty(currentUser.getLimitedDiseases())) {
			return followUpEnabledDiseases.stream().filter(currentUser.getLimitedDiseases()::contains).collect(Collectors.toList());
		} else {
			return followUpEnabledDiseases;
		}
	}

	@Override
	public int getFollowUpDuration(Disease disease) {
		return followUpDurations.get(disease);
	}

	public static DiseaseConfigurationDto toDto(DiseaseConfiguration source) {

		if (source == null) {
			return null;
		}

		DiseaseConfigurationDto target = new DiseaseConfigurationDto();
		DtoHelper.fillDto(target, source);

		target.setDisease(source.getDisease());
		target.setActive(source.getActive());
		target.setPrimaryDisease(source.getPrimaryDisease());
		target.setCaseSurveillanceEnabled(source.getCaseSurveillanceEnabled());
		target.setAggregateReportingEnabled(source.getAggregateReportingEnabled());
		target.setFollowUpEnabled(source.getFollowUpEnabled());
		target.setFollowUpDuration(source.getFollowUpDuration());
		target.setCaseFollowUpDuration(source.getCaseFollowUpDuration());
		target.setEventParticipantFollowUpDuration(source.getEventParticipantFollowUpDuration());
		target.setIncubationPeriodEnabled(source.getIncubationPeriodEnabled());
		target.setMaxIncubationPeriod(source.getMaxIncubationPeriod());
		target.setMinIncubationPeriod(source.getMinIncubationPeriod());
		target.setCaseDefinitionText(source.getCaseDefinitionText());
		target.setEpipulseSubjectCode(source.getEpipulseSubjectCode());
		target.setEpipulseDatasource(source.getEpipulseDatasource());
		target.setMaxContagiousPeriod(source.getMaxContagiousPeriod());
		target.setMinContagiousPeriod(source.getMinContagiousPeriod());
		target.setIsContagious(source.getIsContagious());
		target.setVaccinationProtectionStartOffsetDays(source.getVaccinationProtectionStartOffsetDays());
		target.setVaccinationProtectionRequiredDoses(source.getVaccinationProtectionRequiredDoses());
		target.setVaccinationProtectionDurationDays(source.getVaccinationProtectionDurationDays());
		target.setVaccinationProtectionLifelong(source.getVaccinationProtectionLifelong());
		target.setRecoveryProtectionStartOffsetDays(source.getRecoveryProtectionStartOffsetDays());
		target.setRecoveryProtectionDurationDays(source.getRecoveryProtectionDurationDays());
		target.setRecoveryProtectionLifelong(source.getRecoveryProtectionLifelong());
		target.setExtendedClassification(source.getExtendedClassification());
		target.setExtendedClassificationMulti(source.getExtendedClassificationMulti());
		target.setAgeGroups(source.getAgeGroups());
		target.setAutomaticSampleAssignmentThreshold(source.getAutomaticSampleAssignmentThreshold());
		target.setExposureCategories(source.getExposureCategories());
		target.setAllowedForAutomaticProcessing(source.getAllowedForAutomaticProcessing());
		target.setUsualRangeExcludedYears(source.getUsualRangeExcludedYears());

		return target;
	}

	@Override
	public int getCaseFollowUpDuration(Disease disease) {
		return caseFollowUpDurations.get(disease);
	}

	@Override
	public int getEventParticipantFollowUpDuration(Disease disease) {
		return eventParticipantFollowUpDurations.get(disease);
	}

	public boolean isIncubationPeriodEnabled(Disease disease) {
		return incubationEnabledDiseases.contains(disease);
	}

	@Override
	public int getMaxIncubationPeriod(Disease disease) {
		return maxIncubationPeriod.get(disease);
	}

	@Override
	public int getMinIncubationPeriod(Disease disease) {
		return minIncubationPeriod.get(disease);
	}

	public String getCaseDefinitionText(Disease disease) {
		return service.getDiseaseConfiguration(disease) == null ? null : service.getDiseaseConfiguration(disease).getCaseDefinitionText();
	}

	@Override
	public Integer getAutomaticSampleAssignmentThreshold(Disease disease) {
		return automaticSampleAssignmentThresholds.get(disease);
	}

	@Override
	public Integer getVaccinationProtectionStartOffsetDays(Disease disease) {
		return vaccinationProtectionStartOffsetDays.get(disease);
	}

	@Override
	public Integer getVaccinationProtectionRequiredDoses(Disease disease) {
		return vaccinationProtectionRequiredDoses.get(disease);
	}

	@Override
	public Integer getVaccinationProtectionDurationDays(Disease disease) {
		return vaccinationProtectionDurationDays.get(disease);
	}

	@Override
	public boolean isVaccinationProtectionLifelong(Disease disease) {
		return Boolean.TRUE.equals(vaccinationProtectionLifelong.get(disease));
	}

	@Override
	public Integer getRecoveryProtectionStartOffsetDays(Disease disease) {
		return recoveryProtectionStartOffsetDays.get(disease);
	}

	@Override
	public Integer getRecoveryProtectionDurationDays(Disease disease) {
		return recoveryProtectionDurationDays.get(disease);
	}

	@Override
	public boolean isRecoveryProtectionLifelong(Disease disease) {
		return Boolean.TRUE.equals(recoveryProtectionLifelong.get(disease));
	}

	@Override
	public void saveDiseaseConfiguration(DiseaseConfigurationDto configuration) {
		DiseaseConfiguration existingDiseaseConfiguration = service.getByUuid(configuration.getUuid());
		service.ensurePersisted(fillOrBuildEntity(configuration, existingDiseaseConfiguration, true));
	}

	@Override
	public Disease getDefaultDisease() {

		List<Disease> diseases =
			getAllDiseases(true, true, true).stream().filter(d -> d != Disease.OTHER && d != Disease.UNDEFINED).collect(Collectors.toList());

		if (diseases.size() == 1) {
			return diseases.get(0);
		}

		return null;
	}

	@Override
	public List<String> getAgeGroups(Disease disease) {
		return service.getDiseaseConfiguration(disease).getAgeGroups();
	}

	@Override
	public String getFirstAgeGroup(Disease disease) {
		return getAgeGroups(disease) != null ? getAgeGroups(disease).get(0) : null;
	}

	public DiseaseConfiguration fillOrBuildEntity(@NotNull DiseaseConfigurationDto source, DiseaseConfiguration target, boolean checkChangeDate) {
		if (source == null) {
			return null;
		}

		target = DtoHelper.fillOrBuildEntity(source, target, DiseaseConfiguration::new, checkChangeDate);

		target.setDisease(source.getDisease());
		target.setActive(source.getActive());
		target.setPrimaryDisease(source.getPrimaryDisease());
		target.setCaseSurveillanceEnabled(source.getCaseSurveillanceEnabled());
		target.setAggregateReportingEnabled(source.getAggregateReportingEnabled());
		target.setFollowUpEnabled(source.getFollowUpEnabled());
		target.setFollowUpDuration(source.getFollowUpDuration());
		target.setCaseFollowUpDuration(source.getCaseFollowUpDuration());
		target.setEventParticipantFollowUpDuration(source.getEventParticipantFollowUpDuration());
		target.setExtendedClassification(source.getExtendedClassification());
		target.setExtendedClassificationMulti(source.getExtendedClassificationMulti());
		target.setAgeGroups(source.getAgeGroups());
		target.setAutomaticSampleAssignmentThreshold(source.getAutomaticSampleAssignmentThreshold());
		target.setMaxIncubationPeriod(source.getMaxIncubationPeriod());
		target.setMinIncubationPeriod(source.getMinIncubationPeriod());
		target.setIncubationPeriodEnabled(source.getIncubationPeriodEnabled());
		target.setCaseDefinitionText(source.getCaseDefinitionText());
		target.setEpipulseSubjectCode(StringUtils.trimToNull(source.getEpipulseSubjectCode()));
		target.setEpipulseDatasource(StringUtils.trimToNull(source.getEpipulseDatasource()));
		target.setExposureCategories(source.getExposureCategories());
		target.setAllowedForAutomaticProcessing(source.getAllowedForAutomaticProcessing());
		target.setIsContagious(source.getIsContagious());
		target.setMaxContagiousPeriod(source.getMaxContagiousPeriod());
		target.setMinContagiousPeriod(source.getMinContagiousPeriod());
		target.setUsualRangeExcludedYears(source.getUsualRangeExcludedYears());
		target.setVaccinationProtectionStartOffsetDays(source.getVaccinationProtectionStartOffsetDays());
		target.setVaccinationProtectionRequiredDoses(source.getVaccinationProtectionRequiredDoses());
		target.setVaccinationProtectionDurationDays(source.getVaccinationProtectionDurationDays());
		target.setVaccinationProtectionLifelong(source.getVaccinationProtectionLifelong());
		target.setRecoveryProtectionStartOffsetDays(source.getRecoveryProtectionStartOffsetDays());
		target.setRecoveryProtectionDurationDays(source.getRecoveryProtectionDurationDays());
		target.setRecoveryProtectionLifelong(source.getRecoveryProtectionLifelong());

		//update changedate: required for mobile app to be aware of changes
		target.setChangeDate(new Timestamp((new Date()).getTime()));

		return target;
	}

	public void presetLuxembourgRubellaConfiguration() {
		if (!configFacade.isConfiguredCountry(CountryHelper.COUNTRY_CODE_LUXEMBOURG)) {
			return;
		}

		DiseaseConfiguration rubella =
			Optional.ofNullable(service.getDiseaseConfiguration(Disease.RUBELLA)).orElseGet(() -> DiseaseConfiguration.build(Disease.RUBELLA));
		rubella.setActive(true);
		rubella.setPrimaryDisease(true);
		rubella.setCaseSurveillanceEnabled(true);
		rubella.setExposureCategories(withRespiratoryAndVerticalPathways(rubella.getExposureCategories()));
		rubella.setChangeDate(new Timestamp(new Date().getTime()));
		service.ensurePersisted(rubella);

		loadData();
	}

	private static Set<ExposureCategory> withRespiratoryAndVerticalPathways(Set<ExposureCategory> exposureCategories) {
		Set<ExposureCategory> pathways = EnumSet.noneOf(ExposureCategory.class);
		if (exposureCategories != null) {
			pathways.addAll(exposureCategories);
		}
		pathways.remove(ExposureCategory.AIR_BORNE);
		pathways.add(ExposureCategory.RESPIRATORY);
		pathways.add(ExposureCategory.VERTICAL_TRANSMISSION);
		return pathways;
	}

	@PostConstruct
	public void loadData() {
		activeDiseases.clear();
		inactiveDiseases.clear();
		primaryDiseases.clear();
		nonPrimaryDiseases.clear();
		caseSurveillanceDiseases.clear();
		aggregateReportingDiseases.clear();
		followUpEnabledDiseases.clear();
		followUpDurations.clear();
		extendedClassificationDiseases.clear();
		extendedClassificationMultiDiseases.clear();
		caseFollowUpDurations.clear();
		eventParticipantFollowUpDurations.clear();
		incubationEnabledDiseases.clear();
		maxIncubationPeriod.clear();
		minIncubationPeriod.clear();
		contagiousEnabledDiseases.clear();
		minContagiousPeriod.clear();
		maxContagiousPeriod.clear();
		automaticSampleAssignmentThresholds.clear();
		usualRangeExcludedYears.clear();
		vaccinationProtectionStartOffsetDays.clear();
		vaccinationProtectionRequiredDoses.clear();
		vaccinationProtectionDurationDays.clear();
		vaccinationProtectionLifelong.clear();
		recoveryProtectionStartOffsetDays.clear();
		recoveryProtectionDurationDays.clear();
		recoveryProtectionLifelong.clear();

		for (DiseaseConfiguration configuration : service.getAll()) {
			Disease disease = configuration.getDisease();

			if (configuration.getUsualRangeExcludedYears() != null && !configuration.getUsualRangeExcludedYears().isEmpty()) {
				usualRangeExcludedYears.put(disease, Collections.unmodifiableSet(new TreeSet<>(configuration.getUsualRangeExcludedYears())));
			}

			if (enabled(configuration.getActive(), disease.isDefaultActive())) {
				activeDiseases.add(disease);
			} else {
				inactiveDiseases.add(disease);
			}
			if (enabled(configuration.getPrimaryDisease(), disease.isDefaultPrimary())) {
				primaryDiseases.add(disease);
			} else {
				nonPrimaryDiseases.add(disease);
			}
			if (enabled(configuration.getCaseSurveillanceEnabled(), disease.isDefaultCaseSurveillanceEnabled())) {
				caseSurveillanceDiseases.add(disease);
			}
			if (enabled(configuration.getAggregateReportingEnabled(), disease.isDefaultAggregateReportingEnabled())) {
				aggregateReportingDiseases.add(disease);
			}
			if (Boolean.TRUE.equals(configuration.getFollowUpEnabled())
				|| (configuration.getFollowUpEnabled() == null && disease.isDefaultFollowUpEnabled())) {
				followUpEnabledDiseases.add(disease);
			}

			if (configuration.getExtendedClassification() == null) {
				extendedClassificationDiseases.put(disease, disease.isDefaultExtendedClassification());
			} else {
				extendedClassificationDiseases.put(disease, configuration.getExtendedClassification());
			}

			if (configuration.getExtendedClassificationMulti() == null) {
				extendedClassificationMultiDiseases.put(disease, disease.isDefaultExtendedClassificationMulti());
			} else {
				extendedClassificationMultiDiseases.put(disease, configuration.getExtendedClassificationMulti());
			}

			if (configuration.getFollowUpDuration() != null) {
				followUpDurations.put(disease, configuration.getFollowUpDuration());
			} else {
				followUpDurations.put(disease, disease.getDefaultFollowUpDuration());
			}
			if (configuration.getCaseFollowUpDuration() != null) {
				caseFollowUpDurations.put(disease, configuration.getCaseFollowUpDuration());
			} else {
				caseFollowUpDurations.put(disease, followUpDurations.get(disease));
			}
			if (configuration.getFollowUpDuration() != null) {
				eventParticipantFollowUpDurations.put(disease, configuration.getFollowUpDuration());
			} else {
				eventParticipantFollowUpDurations.put(disease, followUpDurations.get(disease));
			}

			if (enabled(configuration.getIncubationPeriodEnabled(), disease.isDefaultIncubationPeriodEnabled())) {
				incubationEnabledDiseases.add(disease);
			}

			if (configuration.getMaxIncubationPeriod() != null) {
				maxIncubationPeriod.put(disease, configuration.getMaxIncubationPeriod());
			} else {
				maxIncubationPeriod.put(disease, disease.getDefaultMaxIncubationPeriod());
			}
			if (configuration.getMinIncubationPeriod() != null) {
				minIncubationPeriod.put(disease, configuration.getMinIncubationPeriod());
			} else {
				minIncubationPeriod.put(disease, disease.getDefaultMinIncubationPeriod());
			}

			if (enabled(configuration.getIsContagious(), disease.isContagious())) {
				contagiousEnabledDiseases.add(disease);
			}

			if (configuration.getMaxContagiousPeriod() != null) {
				maxContagiousPeriod.put(disease, configuration.getMaxContagiousPeriod());
			} else {
				maxContagiousPeriod.put(disease, disease.getDefaultMaxContagiousPeriod());
			}
			if (configuration.getMinContagiousPeriod() != null) {
				minContagiousPeriod.put(disease, configuration.getMinContagiousPeriod());
			} else {
				minContagiousPeriod.put(disease, disease.getDefaultMinContagiousPeriod());
			}

			if (configuration.getAutomaticSampleAssignmentThreshold() != null) {
				automaticSampleAssignmentThresholds.put(disease, configuration.getAutomaticSampleAssignmentThreshold());
			}

			vaccinationProtectionStartOffsetDays.put(disease, configuration.getVaccinationProtectionStartOffsetDays());
			vaccinationProtectionRequiredDoses.put(disease, configuration.getVaccinationProtectionRequiredDoses());
			vaccinationProtectionDurationDays.put(disease, configuration.getVaccinationProtectionDurationDays());
			vaccinationProtectionLifelong.put(disease, configuration.getVaccinationProtectionLifelong());
			recoveryProtectionStartOffsetDays.put(disease, configuration.getRecoveryProtectionStartOffsetDays());
			recoveryProtectionDurationDays.put(disease, configuration.getRecoveryProtectionDurationDays());
			recoveryProtectionLifelong.put(disease, configuration.getRecoveryProtectionLifelong());
		}
	}

	private boolean enabled(Boolean configValue, boolean defaultValue) {
		return isTrue(configValue) || (configValue == null && defaultValue);
	}

	@LocalBean
	@Stateless
	public static class DiseaseConfigurationFacadeEjbLocal extends DiseaseConfigurationFacadeEjb {

	}
}
