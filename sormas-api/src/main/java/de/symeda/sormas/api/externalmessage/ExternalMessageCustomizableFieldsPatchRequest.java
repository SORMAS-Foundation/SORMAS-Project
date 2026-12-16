package de.symeda.sormas.api.externalmessage;

import java.util.List;
import java.util.Objects;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.patch.BasePatchRequest;
import de.symeda.sormas.api.patch.CustomizableFieldsOnlyPatchRequest;
import de.symeda.sormas.api.patch.DataReplacementStrategy;
import de.symeda.sormas.api.patch.EmptyValueBehavior;
import de.symeda.sormas.api.patch.PlainSinglePatchResult;

public class ExternalMessageCustomizableFieldsPatchRequest extends BasePatchRequest {

	private static final long serialVersionUID = 1L;

	@NotNull
	@Valid
	private List<@NotNull PlainSinglePatchResult> fields;

	public List<PlainSinglePatchResult> getFields() {
		return fields;
	}

	public void setFields(List<PlainSinglePatchResult> fields) {
		this.fields = fields;
	}

	public void setPatchedInCaseOfFailures(boolean patchedInCaseOfFailures) {
		this.patchedInCaseOfFailures = patchedInCaseOfFailures;
	}

	public void setReplacementStrategy(DataReplacementStrategy replacementStrategy) {
		this.replacementStrategy = replacementStrategy;
	}

	public void setEmptyValueBehavior(EmptyValueBehavior emptyValueBehavior) {
		this.emptyValueBehavior = emptyValueBehavior;
	}

	public CustomizableFieldsOnlyPatchRequest toPatchRequest(CaseDataDto savedCase) {
		CustomizableFieldsOnlyPatchRequest request = new CustomizableFieldsOnlyPatchRequest(savedCase, fields);
		request.setBaseConfigFields(this);
		return request;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		ExternalMessageCustomizableFieldsPatchRequest that = (ExternalMessageCustomizableFieldsPatchRequest) o;
		return patchedInCaseOfFailures == that.patchedInCaseOfFailures
			&& Objects.equals(fields, that.fields)
			&& replacementStrategy == that.replacementStrategy
			&& emptyValueBehavior == that.emptyValueBehavior;
	}

	@Override
	public int hashCode() {
		return Objects.hash(fields, patchedInCaseOfFailures, replacementStrategy, emptyValueBehavior);
	}
}
