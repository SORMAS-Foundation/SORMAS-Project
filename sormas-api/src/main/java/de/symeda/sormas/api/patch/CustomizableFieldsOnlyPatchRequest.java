package de.symeda.sormas.api.patch;

import java.util.List;
import java.util.Objects;

import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.audit.AuditedClass;
import de.symeda.sormas.api.caze.CaseDataDto;

@AuditedClass
public final class CustomizableFieldsOnlyPatchRequest {

	@NotNull
	private final CaseDataDto caseData;

	@NotNull
	private final List<PlainSinglePatchResult> fields;

	private boolean patchedInCaseOfFailures = false;

	@NotNull
	private DataReplacementStrategy replacementStrategy = DataReplacementStrategy.IF_NOT_ALREADY_PRESENT;

	@NotNull
	private EmptyValueBehavior emptyValueBehavior = EmptyValueBehavior.IGNORE;

	public CustomizableFieldsOnlyPatchRequest(CaseDataDto caseData, List<PlainSinglePatchResult> fields) {
		this.caseData = caseData;
		this.fields = fields;
	}

	public CaseDataDto getCaseData() {
		return caseData;
	}

	public List<PlainSinglePatchResult> getFields() {
		return fields;
	}

	public boolean isPatchedInCaseOfFailures() {
		return patchedInCaseOfFailures;
	}

	public CustomizableFieldsOnlyPatchRequest setPatchedInCaseOfFailures(boolean patchedInCaseOfFailures) {
		this.patchedInCaseOfFailures = patchedInCaseOfFailures;
		return this;
	}

	public DataReplacementStrategy getReplacementStrategy() {
		return replacementStrategy;
	}

	public CustomizableFieldsOnlyPatchRequest setReplacementStrategy(DataReplacementStrategy replacementStrategy) {
		this.replacementStrategy = replacementStrategy;
		return this;
	}

	public EmptyValueBehavior getEmptyValueBehavior() {
		return emptyValueBehavior;
	}

	public CustomizableFieldsOnlyPatchRequest setEmptyValueBehavior(EmptyValueBehavior emptyValueBehavior) {
		this.emptyValueBehavior = emptyValueBehavior;
		return this;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass()) return false;
		CustomizableFieldsOnlyPatchRequest that = (CustomizableFieldsOnlyPatchRequest) o;
		return patchedInCaseOfFailures == that.patchedInCaseOfFailures && Objects.equals(caseData, that.caseData) && Objects.equals(fields, that.fields) && replacementStrategy == that.replacementStrategy && emptyValueBehavior == that.emptyValueBehavior;
	}

	@Override
	public int hashCode() {
		return Objects.hash(caseData, fields, patchedInCaseOfFailures, replacementStrategy, emptyValueBehavior);
	}
}
