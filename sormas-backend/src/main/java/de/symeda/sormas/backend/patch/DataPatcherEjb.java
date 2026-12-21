package de.symeda.sormas.backend.patch;

import javax.ejb.Remote;
import javax.ejb.Stateless;
import javax.enterprise.inject.Typed;
import javax.inject.Inject;

import de.symeda.sormas.api.patch.CaseDataPatchRequest;
import de.symeda.sormas.api.patch.CustomizableFieldsOnlyPatchRequest;
import de.symeda.sormas.api.patch.DataPatchResponse;
import de.symeda.sormas.api.patch.DataPatcher;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.backend.util.RightsAllowed;

/**
 * Exposes the application-scoped patcher to remote FacadeProvider callers.
 */
@Stateless(name = "DataPatcher")
@Remote(DataPatcher.class)
@Typed // Keep DataPatcherImpl as the sole CDI candidate for DataPatcher.
@RightsAllowed(UserRight._CASE_EDIT)
public class DataPatcherEjb implements DataPatcher {

	@Inject
	private DataPatcherImpl dataPatcher;

	@Override
	public DataPatchResponse patch(CaseDataPatchRequest request) {
		return dataPatcher.patch(request);
	}

	@Override
	public DataPatchResponse patchCustomizableFields(CustomizableFieldsOnlyPatchRequest request) {
		return dataPatcher.patchCustomizableFields(request);
	}
}
