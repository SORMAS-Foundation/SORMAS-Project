package de.symeda.sormas.backend.patch.customizablefield;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.customizablefield.CustomizableFieldContext;
import de.symeda.sormas.api.customizablefield.CustomizableFieldMetadataDto;
import de.symeda.sormas.api.customizablefield.CustomizableFieldValueDto;
import de.symeda.sormas.api.externalmessage.survey.PatchField;
import de.symeda.sormas.api.patch.CustomizableFieldsOnlyPatchRequest;
import de.symeda.sormas.api.patch.DataReplacementStrategy;
import de.symeda.sormas.api.patch.EmptyValueBehavior;
import de.symeda.sormas.api.patch.PlainSinglePatchResult;
import de.symeda.sormas.backend.AbstractUnitTest;
import de.symeda.sormas.backend.customizablefield.CustomizableFieldMetadataFacadeEjb.CustomizableFieldMetadataFacadeEjbLocal;
import de.symeda.sormas.backend.customizablefield.CustomizableFieldValueFacadeEjb.CustomizableFieldValueFacadeEjbLocal;

class CustomizableFieldDataPatcherTest extends AbstractUnitTest {

	@InjectMocks
	private CustomizableFieldDataPatcher victim;

	@Mock
	private CustomizableFieldMetadataFacadeEjbLocal metadataFacade;

	@Mock
	private CustomizableFieldValueFacadeEjbLocal valueFacade;

	@Spy
	private CustomizableFieldHelper helper;

	@ParameterizedTest
	@NullAndEmptySource
	void clearsExistingValueOnlyWhenBothOptionsAllowIt(String input) {
		// PREPARE
		CustomizableFieldMetadataDto metadata = new CustomizableFieldMetadataDto();
		metadata.setName("example");
		CustomizableFieldValueDto stored = new CustomizableFieldValueDto();
		stored.setValue("original");
		when(metadataFacade.getActiveFieldsForContext(CustomizableFieldContext.CASE)).thenReturn(List.of(metadata));
		when(valueFacade.getValuesForEntity("case", CustomizableFieldContext.CASE)).thenReturn(Map.of(metadata, stored));
		CustomizableFieldDataPatchRequest request = new CustomizableFieldDataPatchRequest()
			.setEntityUuidDictionary(Map.of(new CustomizableContextIndexKey().setContext(CustomizableFieldContext.CASE), "case"))
			.setPatchingTuples(List.of(new PlainSinglePatchResult(PatchField.of("Custom.CaseData.example"), input)));

		CustomizableFieldsOnlyPatchRequest options = new CustomizableFieldsOnlyPatchRequest(new CaseDataDto(), request.getPatchingTuples());

		// EXECUTE
		var ignored = victim.patch(request);
		var protectedValue = victim.patch(request.setBaseConfigFields(options.setEmptyValueBehavior(EmptyValueBehavior.REPLACE)));
		String valueBeforeOverwrite = stored.getValue();
		var replaced = victim.patch(request.setBaseConfigFields(options.setReplacementStrategy(DataReplacementStrategy.ALWAYS)));

		// CHECK
		assertTrue(ignored.isEmpty());
		assertNull(protectedValue.get(0).getCustomizableFieldValue());
		assertEquals("original", valueBeforeOverwrite);
		assertSame(stored, replaced.get(0).getCustomizableFieldValue());
		assertNull(stored.getValue());
	}
}
