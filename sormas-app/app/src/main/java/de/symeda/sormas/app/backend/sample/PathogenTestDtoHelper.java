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

import java.util.List;

import de.symeda.sormas.api.PostResponse;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.app.backend.common.AdoDtoHelper;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSample;
import de.symeda.sormas.app.backend.environment.environmentsample.EnvironmentSampleDtoHelper;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.facility.FacilityDtoHelper;
import de.symeda.sormas.app.backend.region.CountryDtoHelper;
import de.symeda.sormas.app.backend.user.User;
import de.symeda.sormas.app.backend.user.UserDtoHelper;
import de.symeda.sormas.app.rest.NoConnectionException;
import de.symeda.sormas.app.rest.RetroProvider;
import retrofit2.Call;

public class PathogenTestDtoHelper extends AdoDtoHelper<PathogenTest, PathogenTestDto> {

	private final DrugSusceptibilityDtoHelper drugSusceptibilityDtoHelper = new DrugSusceptibilityDtoHelper();

	@Override
	protected Class<PathogenTest> getAdoClass() {
		return PathogenTest.class;
	}

	@Override
	protected Class<PathogenTestDto> getDtoClass() {
		return PathogenTestDto.class;
	}

	@Override
	protected Call<List<PathogenTestDto>> pullAllSince(long since, Integer size, String lastSynchronizedUuid) throws NoConnectionException {
		return RetroProvider.getSampleTestFacade().pullAllSince(since, size, lastSynchronizedUuid);
	}

	@Override
	protected Call<List<PathogenTestDto>> pullByUuids(List<String> uuids) throws NoConnectionException {
		return RetroProvider.getSampleTestFacade().pullByUuids(uuids);
	}

	@Override
	protected Call<List<PostResponse>> pushAll(List<PathogenTestDto> pathogenTestDtos) throws NoConnectionException {
		return RetroProvider.getSampleTestFacade().pushAll(pathogenTestDtos);
	}

	@Override
	protected void fillInnerFromDto(PathogenTest target, PathogenTestDto source) {

		target.setSample(DatabaseHelper.getSampleDao().getByReferenceDto(source.getSample()));
		target.setEnvironmentSample(DatabaseHelper.getEnvironmentSampleDao().getByReferenceDto(source.getEnvironmentSample()));
		target.setTestDateTime(source.getTestDateTime());
		target.setTestResult(source.getTestResult());
		target.setTestType(source.getTestType());
		target.setPcrTestSpecification(source.getPcrTestSpecification());
		target.setTestTypeText(source.getTestTypeText());
		target.setTestedDisease(source.getTestedDisease());
		target.setTestedDiseaseVariant(source.getTestedDiseaseVariant());
		target.setTestedDiseaseDetails(source.getTestedDiseaseDetails());
		target.setTestedDiseaseVariantDetails(source.getTestedDiseaseVariantDetails());
		target.setTestedPathogen(source.getTestedPathogen());
		target.setTestedPathogenDetails(source.getTestedPathogenDetails());
		target.setTypingId(source.getTypingId());
		target.setTestResultVerified(source.getTestResultVerified());
		target.setTestResultText(source.getTestResultText());
		target.setFourFoldIncreaseAntibodyTiter(source.isFourFoldIncreaseAntibodyTiter());
		target.setSerotype(source.getSerotype());
		target.setCqValue(source.getCqValue());
		target.setReportDate(source.getReportDate());
		target.setViaLims(source.isViaLims());
		target.setLab(DatabaseHelper.getFacilityDao().getByReferenceDto(source.getLab()));
		target.setLabDetails(source.getLabDetails());
		target.setLabUser(DatabaseHelper.getUserDao().getByReferenceDto(source.getLabUser()));

		target.setAccessionNumber(source.getAccessionNumber());
		target.setAntibodyTitre(source.getAntibodyTitre());
		target.setAvidityIndex(source.getAvidityIndex());
		target.setAvidityInterpretation(source.getAvidityInterpretation());
		target.setAvidityPerformed(source.getAvidityPerformed());
		target.setBiotype(source.getBiotype());
		target.setBiotypeText(source.getBiotypeText());
		target.setCgMlstCluster(source.getCgMlstCluster());
		target.setCtValueE(source.getCtValueE());
		target.setCtValueN(source.getCtValueN());
		target.setCtValueOrf1(source.getCtValueOrf1());
		target.setCtValueRdrp(source.getCtValueRdrp());
		target.setCtValueRdrpS(source.getCtValueRdrpS());
		target.setCtValueS(source.getCtValueS());
		target.setDeleted(source.isDeleted());
		target.setDeletionReason(source.getDeletionReason());
		target.setExternalId(source.getExternalId());
		target.setExternalOrderId(source.getExternalOrderId());
		target.setGenoType(source.getGenoType());
		target.setGenoTypeText(source.getGenoTypeText());
		target.setGenogroup(source.getGenogroup());
		target.setIsoniazidResistant(source.getIsoniazidResistant());
		target.setMlstSequenceType(source.getMlstSequenceType());
		target.setOtherDeletionReason(source.getOtherDeletionReason());
		target.setPatternProfile(source.getPatternProfile());
		target.setPerformedByReferenceLaboratory(source.getPerformedByReferenceLaboratory());
		target.setPorBAllele(source.getPorBAllele());
		target.setPreliminary(source.getPreliminary());
		target.setPrescriberAddress(source.getPrescriberAddress());
		target.setPrescriberCity(source.getPrescriberCity());
		target.setPrescriberFirstName(source.getPrescriberFirstName());
		target.setPrescriberLastName(source.getPrescriberLastName());
		target.setPrescriberPhoneNumber(source.getPrescriberPhoneNumber());
		target.setPrescriberPhysicianCode(source.getPrescriberPhysicianCode());
		target.setPrescriberPostalCode(source.getPrescriberPostalCode());
		target.setQuantitativeBoolean(source.getQuantitativeBoolean());
		target.setQuantitativeUnit(source.getQuantitativeUnit());
		target.setQuantitativeValue(source.getQuantitativeValue());
		target.setRetestRequested(source.getRetestRequested());
		target.setRifampicinResistant(source.getRifampicinResistant());
		target.setRsvSubtype(source.getRsvSubtype());
		target.setSequenceDataUploadedToPublicRepository(source.getSequenceDataUploadedToPublicRepository());
		target.setSequenceId(source.getSequenceId());
		target.setSequenceType(source.getSequenceType());
		target.setSeroConversion(source.getSeroConversion());
		target.setSeroGroupSpecification(source.getSeroGroupSpecification());
		target.setSeroGroupSpecificationText(source.getSeroGroupSpecificationText());
		target.setSeroTypingMethod(source.getSeroTypingMethod());
		target.setSeroTypingMethodText(source.getSeroTypingMethodText());
		target.setSerotypeText(source.getSerotypeText());
		target.setSmearGrade(source.getSmearGrade());
		target.setSpecie(source.getSpecie());
		target.setSpecieText(source.getSpecieText());
		target.setSraRunId(source.getSraRunId());
		target.setStrainCallStatus(source.getStrainCallStatus());
		target.setSyphilisSerologyMethod(source.getSyphilisSerologyMethod());
		target.setSyphilisSerologyMethodText(source.getSyphilisSerologyMethodText());
		target.setTargetTest(source.getTargetTest());
		target.setTargetTestText(source.getTargetTestText());
		target.setTbpBAllele(source.getTbpBAllele());
		target.setTestRunStatus(source.getTestRunStatus());
		target.setTestScale(source.getTestScale());
		target.setTubeAgTb1(source.getTubeAgTb1());
		target.setTubeAgTb1GT10(source.getTubeAgTb1GT10());
		target.setTubeAgTb2(source.getTubeAgTb2());
		target.setTubeAgTb2GT10(source.getTubeAgTb2GT10());
		target.setTubeMitogene(source.getTubeMitogene());
		target.setTubeMitogeneGT10(source.getTubeMitogeneGT10());
		target.setTubeNil(source.getTubeNil());
		target.setTubeNilGT10(source.getTubeNilGT10());
		target.setVirulenceGenesDetected(source.getVirulenceGenesDetected());
		target.setWesternBlotInterpretation(source.getWesternBlotInterpretation());
		target.setWgsClusterId(source.getWgsClusterId());
		target.setWgsPerformed(source.getWgsPerformed());
		target.setPrescriberCountry(DatabaseHelper.getCountryDao().getByReferenceDto(source.getPrescriberCountry()));
		if (DrugSusceptibilityDtoHelper.hasData(source.getDrugSusceptibility())) {
			target.setDrugSusceptibility(
				drugSusceptibilityDtoHelper.fillOrCreateFromDto(target.getDrugSusceptibility(), source.getDrugSusceptibility()));
		}

		target.setPseudonymized(source.isPseudonymized());
	}

	@Override
	protected void fillInnerFromAdo(PathogenTestDto target, PathogenTest source) {
		if (source.getSample() != null) {
			Sample sample = DatabaseHelper.getSampleDao().queryForId(source.getSample().getId());
			target.setSample(SampleDtoHelper.toReferenceDto(sample));
		} else {
			target.setSample(null);
		}
		if (source.getEnvironmentSample() != null) {
			EnvironmentSample environmentSample = DatabaseHelper.getEnvironmentSampleDao().queryForId(source.getEnvironmentSample().getId());
			target.setEnvironmentSample(EnvironmentSampleDtoHelper.toReferenceDto(environmentSample));
		} else {
			target.setEnvironmentSample(null);
		}
		target.setTestDateTime(source.getTestDateTime());
		target.setTestResult(source.getTestResult());
		target.setTestType(source.getTestType());
		target.setPcrTestSpecification(source.getPcrTestSpecification());
		target.setTestTypeText(source.getTestTypeText());
		target.setTestedDisease(source.getTestedDisease());
		target.setTestedDiseaseVariant(source.getTestedDiseaseVariant());
		target.setTestedDiseaseDetails(source.getTestedDiseaseDetails());
		target.setTestedDiseaseVariantDetails(source.getTestedDiseaseVariantDetails());
		target.setTestedPathogen(source.getTestedPathogen());
		target.setTestedPathogenDetails(source.getTestedPathogenDetails());
		target.setTypingId(source.getTypingId());

		if (source.getLab() != null) {
			Facility lab = DatabaseHelper.getFacilityDao().queryForId(source.getLab().getId());
			target.setLab(FacilityDtoHelper.toReferenceDto(lab));
		} else {
			target.setLab(null);
		}
		target.setLabDetails(source.getLabDetails());

		target.setTestResultVerified(source.getTestResultVerified());
		target.setTestResultText(source.getTestResultText());
		target.setFourFoldIncreaseAntibodyTiter(source.isFourFoldIncreaseAntibodyTiter());
		target.setSerotype(source.getSerotype());
		target.setCqValue(source.getCqValue());
		target.setReportDate(source.getReportDate());
		target.setViaLims(source.isViaLims());

		if (source.getLabUser() != null) {
			User user = DatabaseHelper.getUserDao().queryForId(source.getLabUser().getId());
			target.setLabUser(UserDtoHelper.toReferenceDto(user));
		} else {
			target.setLabUser(null);
		}

		target.setAccessionNumber(source.getAccessionNumber());
		target.setAntibodyTitre(source.getAntibodyTitre());
		target.setAvidityIndex(source.getAvidityIndex());
		target.setAvidityInterpretation(source.getAvidityInterpretation());
		target.setAvidityPerformed(source.getAvidityPerformed());
		target.setBiotype(source.getBiotype());
		target.setBiotypeText(source.getBiotypeText());
		target.setCgMlstCluster(source.getCgMlstCluster());
		target.setCtValueE(source.getCtValueE());
		target.setCtValueN(source.getCtValueN());
		target.setCtValueOrf1(source.getCtValueOrf1());
		target.setCtValueRdrp(source.getCtValueRdrp());
		target.setCtValueRdrpS(source.getCtValueRdrpS());
		target.setCtValueS(source.getCtValueS());
		target.setDeleted(source.isDeleted());
		target.setDeletionReason(source.getDeletionReason());
		target.setExternalId(source.getExternalId());
		target.setExternalOrderId(source.getExternalOrderId());
		target.setGenoType(source.getGenoType());
		target.setGenoTypeText(source.getGenoTypeText());
		target.setGenogroup(source.getGenogroup());
		target.setIsoniazidResistant(source.getIsoniazidResistant());
		target.setMlstSequenceType(source.getMlstSequenceType());
		target.setOtherDeletionReason(source.getOtherDeletionReason());
		target.setPatternProfile(source.getPatternProfile());
		target.setPerformedByReferenceLaboratory(source.getPerformedByReferenceLaboratory());
		target.setPorBAllele(source.getPorBAllele());
		target.setPreliminary(source.getPreliminary());
		target.setPrescriberAddress(source.getPrescriberAddress());
		target.setPrescriberCity(source.getPrescriberCity());
		target.setPrescriberFirstName(source.getPrescriberFirstName());
		target.setPrescriberLastName(source.getPrescriberLastName());
		target.setPrescriberPhoneNumber(source.getPrescriberPhoneNumber());
		target.setPrescriberPhysicianCode(source.getPrescriberPhysicianCode());
		target.setPrescriberPostalCode(source.getPrescriberPostalCode());
		target.setQuantitativeBoolean(source.getQuantitativeBoolean());
		target.setQuantitativeUnit(source.getQuantitativeUnit());
		target.setQuantitativeValue(source.getQuantitativeValue());
		target.setRetestRequested(source.getRetestRequested());
		target.setRifampicinResistant(source.getRifampicinResistant());
		target.setRsvSubtype(source.getRsvSubtype());
		target.setSequenceDataUploadedToPublicRepository(source.getSequenceDataUploadedToPublicRepository());
		target.setSequenceId(source.getSequenceId());
		target.setSequenceType(source.getSequenceType());
		target.setSeroConversion(source.getSeroConversion());
		target.setSeroGroupSpecification(source.getSeroGroupSpecification());
		target.setSeroGroupSpecificationText(source.getSeroGroupSpecificationText());
		target.setSeroTypingMethod(source.getSeroTypingMethod());
		target.setSeroTypingMethodText(source.getSeroTypingMethodText());
		target.setSerotypeText(source.getSerotypeText());
		target.setSmearGrade(source.getSmearGrade());
		target.setSpecie(source.getSpecie());
		target.setSpecieText(source.getSpecieText());
		target.setSraRunId(source.getSraRunId());
		target.setStrainCallStatus(source.getStrainCallStatus());
		target.setSyphilisSerologyMethod(source.getSyphilisSerologyMethod());
		target.setSyphilisSerologyMethodText(source.getSyphilisSerologyMethodText());
		target.setTargetTest(source.getTargetTest());
		target.setTargetTestText(source.getTargetTestText());
		target.setTbpBAllele(source.getTbpBAllele());
		target.setTestRunStatus(source.getTestRunStatus());
		target.setTestScale(source.getTestScale());
		target.setTubeAgTb1(source.getTubeAgTb1());
		target.setTubeAgTb1GT10(source.getTubeAgTb1GT10());
		target.setTubeAgTb2(source.getTubeAgTb2());
		target.setTubeAgTb2GT10(source.getTubeAgTb2GT10());
		target.setTubeMitogene(source.getTubeMitogene());
		target.setTubeMitogeneGT10(source.getTubeMitogeneGT10());
		target.setTubeNil(source.getTubeNil());
		target.setTubeNilGT10(source.getTubeNilGT10());
		target.setVirulenceGenesDetected(source.getVirulenceGenesDetected());
		target.setWesternBlotInterpretation(source.getWesternBlotInterpretation());
		target.setWgsClusterId(source.getWgsClusterId());
		target.setWgsPerformed(source.getWgsPerformed());
		target.setPrescriberCountry(
			source.getPrescriberCountry() != null
				? CountryDtoHelper.toReferenceDto(DatabaseHelper.getCountryDao().queryForId(source.getPrescriberCountry().getId()))
				: null);
		target.setDrugSusceptibility(null);
		if (source.getDrugSusceptibility() != null) {
			DrugSusceptibility drugSusceptibility = DatabaseHelper.getDrugSusceptibilityDao().queryForId(source.getDrugSusceptibility().getId());
			// An unchanged grid may be stale; the server keeps its own when sent null
			if (drugSusceptibility != null && drugSusceptibility.isModified()) {
				DrugSusceptibilityDto drugSusceptibilityDto = drugSusceptibilityDtoHelper.adoToDto(drugSusceptibility);
				if (DrugSusceptibilityDtoHelper.hasData(drugSusceptibilityDto)) {
					target.setDrugSusceptibility(drugSusceptibilityDto);
				}
			}
		}

		target.setPseudonymized(source.isPseudonymized());
	}

	@Override
	protected long getApproximateJsonSizeInBytes() {
		return PathogenTestDto.APPROXIMATE_JSON_SIZE_IN_BYTES;
	}
}
