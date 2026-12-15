package de.symeda.sormas.backend.patch.customizablefield;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;
import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.patch.BasePatchRequest;
import de.symeda.sormas.api.patch.CaseDataPatchRequest;
import de.symeda.sormas.api.patch.PlainSinglePatchResult;

public final class CustomizableFieldDataPatchRequest extends BasePatchRequest {

	@Nullable
	private CaseDataPatchRequest caseDataPatchRequest;

	@NotNull
	private List<PlainSinglePatchResult> patchingTuples;

	@Nullable
	private CaseDataDto caseDataDto;

	@NotNull
	private Map<CustomizableContextIndexKey, String> entityUuidDictionary;

	public CaseDataPatchRequest getCaseDataPatchRequest() {
		return caseDataPatchRequest;
	}

	public CustomizableFieldDataPatchRequest setCaseDataPatchRequest(CaseDataPatchRequest caseDataPatchRequest) {
		this.caseDataPatchRequest = caseDataPatchRequest;
		return this;
	}

	public List<PlainSinglePatchResult> getPatchingTuples() {
		return patchingTuples;
	}

	public CustomizableFieldDataPatchRequest setPatchingTuples(List<PlainSinglePatchResult> patchingTuples) {
		this.patchingTuples = patchingTuples;
		return this;
	}

	public CaseDataDto getCaseDataDto() {
		return caseDataDto;
	}

	public CustomizableFieldDataPatchRequest setCaseDataDto(CaseDataDto caseDataDto) {
		this.caseDataDto = caseDataDto;
		return this;
	}

	public Map<CustomizableContextIndexKey, String> getEntityUuidDictionary() {
		return entityUuidDictionary;
	}

	public CustomizableFieldDataPatchRequest setEntityUuidDictionary(Map<CustomizableContextIndexKey, String> entityUuidDictionary) {
		this.entityUuidDictionary = entityUuidDictionary;
		return this;
	}

	@Override
	public CustomizableFieldDataPatchRequest setBaseConfigFields(BasePatchRequest request) {
		super.setBaseConfigFields(request);
		return this;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		CustomizableFieldDataPatchRequest that = (CustomizableFieldDataPatchRequest) o;
		return Objects.equals(caseDataPatchRequest, that.caseDataPatchRequest)
			&& Objects.equals(patchingTuples, that.patchingTuples)
			&& Objects.equals(caseDataDto, that.caseDataDto)
			&& Objects.equals(entityUuidDictionary, that.entityUuidDictionary);
	}

	@Override
	public int hashCode() {
		return Objects.hash(caseDataPatchRequest, patchingTuples, caseDataDto, entityUuidDictionary);
	}

	@Override
	public String toString() {
		return "CustomizableFieldDataPatchRequest{" + "caseDataPatchRequest=" + caseDataPatchRequest + ", patchingTuples=" + patchingTuples
			+ ", caseDataDto=" + caseDataDto + ", entityUuidDictionary=" + entityUuidDictionary + '}';
	}
}
