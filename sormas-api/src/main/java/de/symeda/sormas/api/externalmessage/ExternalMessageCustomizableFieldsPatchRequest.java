package de.symeda.sormas.api.externalmessage;

import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.patch.CustomizableFieldsOnlyPatchRequest;
import de.symeda.sormas.api.patch.DataReplacementStrategy;
import de.symeda.sormas.api.patch.EmptyValueBehavior;
import de.symeda.sormas.api.patch.PlainSinglePatchResult;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class ExternalMessageCustomizableFieldsPatchRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull
    @Valid
    private List<@NotNull PlainSinglePatchResult> fields;

    private boolean patchedInCaseOfFailures = false;

    @NotNull
    private DataReplacementStrategy replacementStrategy = DataReplacementStrategy.IF_NOT_ALREADY_PRESENT;

    @NotNull
    private EmptyValueBehavior emptyValueBehavior = EmptyValueBehavior.IGNORE;

    public List<PlainSinglePatchResult> getFields() {
        return fields;
    }

    public void setFields(List<PlainSinglePatchResult> fields) {
        this.fields = fields;
    }

    public boolean isPatchedInCaseOfFailures() {
        return patchedInCaseOfFailures;
    }

    public void setPatchedInCaseOfFailures(boolean patchedInCaseOfFailures) {
        this.patchedInCaseOfFailures = patchedInCaseOfFailures;
    }

    public DataReplacementStrategy getReplacementStrategy() {
        return replacementStrategy;
    }

    public void setReplacementStrategy(DataReplacementStrategy replacementStrategy) {
        this.replacementStrategy = replacementStrategy;
    }

    public EmptyValueBehavior getEmptyValueBehavior() {
        return emptyValueBehavior;
    }

    public void setEmptyValueBehavior(EmptyValueBehavior emptyValueBehavior) {
        this.emptyValueBehavior = emptyValueBehavior;
    }

    public CustomizableFieldsOnlyPatchRequest toPatchRequest(CaseDataDto savedCase) {
        return new CustomizableFieldsOnlyPatchRequest(savedCase, fields)
            .setPatchedInCaseOfFailures(patchedInCaseOfFailures)
            .setReplacementStrategy(replacementStrategy)
            .setEmptyValueBehavior(emptyValueBehavior);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ExternalMessageCustomizableFieldsPatchRequest that = (ExternalMessageCustomizableFieldsPatchRequest) o;
        return patchedInCaseOfFailures == that.patchedInCaseOfFailures && Objects.equals(fields, that.fields) && replacementStrategy == that.replacementStrategy && emptyValueBehavior == that.emptyValueBehavior;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fields, patchedInCaseOfFailures, replacementStrategy, emptyValueBehavior);
    }
}
