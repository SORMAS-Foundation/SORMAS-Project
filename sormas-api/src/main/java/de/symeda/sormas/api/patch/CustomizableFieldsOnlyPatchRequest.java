package de.symeda.sormas.api.patch;

import java.util.List;

import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.caze.CaseDataDto;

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
}
