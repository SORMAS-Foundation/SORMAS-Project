package de.symeda.sormas.backend.externalmessage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.customizablefield.CustomizableFieldContext;
import de.symeda.sormas.api.customizablefield.CustomizableFieldValueDto;
import de.symeda.sormas.api.epidata.EpiDataDto;
import de.symeda.sormas.api.exposure.ExposureDto;
import de.symeda.sormas.api.exposure.ExposureType;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.survey.PatchField;
import de.symeda.sormas.api.patch.CustomizableFieldsOnlyPatchRequest;
import de.symeda.sormas.api.patch.DataPatchFailure;
import de.symeda.sormas.api.patch.DataPatchResponse;
import de.symeda.sormas.api.patch.DataReplacementStrategy;
import de.symeda.sormas.api.patch.EmptyValueBehavior;
import de.symeda.sormas.api.patch.PlainSinglePatchResult;
import de.symeda.sormas.backend.AbstractUnitTest;
import de.symeda.sormas.backend.json.ObjectMapperProvider;
import de.symeda.sormas.backend.patch.DataPatcherImpl;
import de.symeda.sormas.backend.patch.customizablefield.CustomizableContextIndexKey;
import de.symeda.sormas.backend.patch.customizablefield.CustomizableFieldDataPatchRequest;
import de.symeda.sormas.backend.patch.customizablefield.CustomizableFieldDataPatcher;
import de.symeda.sormas.backend.patch.customizablefield.CustomizableFieldSinglePatchingResult;

class ExternalMessageCustomizableFieldsTest extends AbstractUnitTest {

	@InjectMocks
	private DataPatcherImpl dataPatcher;

	@Mock
	private CustomizableFieldDataPatcher patcher;

	@Test
	void forwardsCallerOptionsAndUsesTheSavedCase() throws Exception {
		String json = "{\"customizableFields\":{\"fields\":[{\"field\":\"Custom.Exposure.name@1\",\"value\":\"test\"}],"
			+ "\"patchedInCaseOfFailures\":true,\"replacementStrategy\":\"ALWAYS\",\"emptyValueBehavior\":\"REPLACE\"}}";
		ExternalMessageCaseDataDto message = ObjectMapperProvider.getInstance().readValue(json, ExternalMessageCaseDataDto.class);
		CaseDataDto savedCase = new CaseDataDto();
		CustomizableFieldsOnlyPatchRequest request = message.getCustomizableFieldsPatchRequest().toPatchRequest(savedCase);

		assertSame(savedCase, request.getCaseData());
		assertEquals(PatchField.of("Custom.Exposure.name", 1), request.getFields().get(0).getField());
		assertEquals("test", request.getFields().get(0).getValue());
		assertTrue(request.isPatchedInCaseOfFailures());
		assertEquals(DataReplacementStrategy.ALWAYS, request.getReplacementStrategy());
		assertEquals(EmptyValueBehavior.REPLACE, request.getEmptyValueBehavior());
	}

	@Test
	void usesDefaultsWhenCallerOmitsOptions() throws Exception {
		ExternalMessageCaseDataDto message =
			ObjectMapperProvider.getInstance().readValue("{\"customizableFields\":{\"fields\":[]}}", ExternalMessageCaseDataDto.class);
		CustomizableFieldsOnlyPatchRequest request = message.getCustomizableFieldsPatchRequest().toPatchRequest(new CaseDataDto());

		assertFalse(request.isPatchedInCaseOfFailures());
		assertEquals(DataReplacementStrategy.IF_NOT_ALREADY_PRESENT, request.getReplacementStrategy());
		assertEquals(EmptyValueBehavior.IGNORE, request.getEmptyValueBehavior());
	}

	@Test
	void mapsNestedUuidsAndSavesOnlySuccessfulValues() {
		CaseDataDto caze = new CaseDataDto();
		caze.setUuid("case");
		EpiDataDto epiData = EpiDataDto.build();
		caze.setEpiData(epiData);
		ExposureDto first = ExposureDto.build(ExposureType.OTHER);
		ExposureDto second = ExposureDto.build(ExposureType.OTHER);
		epiData.setExposures(List.of(first, second));
		List<PlainSinglePatchResult> fields = List.of(
			new PlainSinglePatchResult(PatchField.of("Custom.Exposure.name", 1), "test"),
			new PlainSinglePatchResult(PatchField.of("Custom.CaseData.unknown"), "ignored"));
		CustomizableFieldValueDto value = new CustomizableFieldValueDto();
		DataPatchFailure failure = new DataPatchFailure();
		when(patcher.patch(any(), any(), any())).thenReturn(
			List.of(
				new CustomizableFieldSinglePatchingResult().setField(fields.get(0).getField()).setValue("test").setCustomizableFieldValue(value),
				new CustomizableFieldSinglePatchingResult().setField(fields.get(1).getField()).setValue("ignored").setFailure(failure)));
		doCallRealMethod().when(patcher).saveFieldsIfAppropriate(anyList());

		DataPatchResponse response =
			dataPatcher.patchCustomizableFields(new CustomizableFieldsOnlyPatchRequest(caze, fields).setPatchedInCaseOfFailures(true));

		assertTrue(response.isApplied());
		assertEquals(Map.of(fields.get(0).getField(), "test"), response.getValidPatchDictionary().getDictionary());
		assertEquals(Map.of(fields.get(1).getField(), failure), response.getFailures());
		ArgumentCaptor<CustomizableFieldDataPatchRequest> captor = ArgumentCaptor.forClass(CustomizableFieldDataPatchRequest.class);
		verify(patcher).patch(captor.capture(), eq(DataReplacementStrategy.IF_NOT_ALREADY_PRESENT), eq(EmptyValueBehavior.IGNORE));
		CustomizableFieldDataPatchRequest request = captor.getValue();
		assertSame(fields, request.getPatchingTuples());
		assertNull(request.getCaseDataDto());
		assertNull(request.getCaseDataPatchRequest());
		assertEquals(
			Map.of(
				new CustomizableContextIndexKey().setContext(CustomizableFieldContext.CASE),
				caze.getUuid(),
				new CustomizableContextIndexKey().setContext(CustomizableFieldContext.EPIDATA),
				epiData.getUuid(),
				new CustomizableContextIndexKey().setContext(CustomizableFieldContext.EXPOSURE).setGroupIndex(0),
				first.getUuid(),
				new CustomizableContextIndexKey().setContext(CustomizableFieldContext.EXPOSURE).setGroupIndex(1),
				second.getUuid()),
			request.getEntityUuidDictionary());
		verify(patcher).save(List.of(value));
	}

	@Test
	void skipsSavingOnFailureByDefault() {
		PatchField field = PatchField.of("Custom.CaseData.unknown");
		DataPatchFailure failure = new DataPatchFailure();
		when(patcher.patch(any(), eq(DataReplacementStrategy.ALWAYS), eq(EmptyValueBehavior.REPLACE)))
			.thenReturn(List.of(new CustomizableFieldSinglePatchingResult().setField(field).setFailure(failure)));

		DataPatchResponse response = dataPatcher.patchCustomizableFields(
			new CustomizableFieldsOnlyPatchRequest(new CaseDataDto(), List.of(new PlainSinglePatchResult(field, "")))
				.setReplacementStrategy(DataReplacementStrategy.ALWAYS)
				.setEmptyValueBehavior(EmptyValueBehavior.REPLACE));

		assertFalse(response.isApplied());
		assertEquals(Map.of(field, failure), response.getFailures());
		assertTrue(response.getValidPatchDictionary().isEmpty());
		verify(patcher, never()).saveFieldsIfAppropriate(anyList());
	}

	@Test
	void reportsAnExplicitClearAsAnAppliedNullValue() {
		PatchField field = PatchField.of("Custom.CaseData.example");
		when(patcher.patch(any(), any(), any())).thenReturn(
			List.of(new CustomizableFieldSinglePatchingResult().setField(field).setCustomizableFieldValue(new CustomizableFieldValueDto())));

		DataPatchResponse response = dataPatcher.patchCustomizableFields(
			new CustomizableFieldsOnlyPatchRequest(new CaseDataDto(), List.of(new PlainSinglePatchResult(field, null)))
				.setReplacementStrategy(DataReplacementStrategy.ALWAYS)
				.setEmptyValueBehavior(EmptyValueBehavior.REPLACE));

		assertTrue(response.isApplied());
		assertFalse(response.hasFailures());
		assertTrue(response.getValidPatchDictionary().getDictionary().containsKey(field));
		assertNull(response.getValidPatchDictionary().getDictionary().get(field));
	}
}
