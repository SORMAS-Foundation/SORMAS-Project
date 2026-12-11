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

package de.symeda.sormas.ui.docgeneration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vaadin.ui.UI;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateDto;
import de.symeda.sormas.api.docgeneneration.DocumentWorkflow;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UserProvider;

/**
 * The "also upload" checkbox in the document creation windows: its text (#14513) — a window for one record said "the
 * selected entities" whenever its page had no document list — and that it is only offered with the documents feature
 * switched on (#14511). None of the windows below has a document list.
 */
class DocgenerationUploadTextTest extends AbstractUiBeanTest {

	private static final String ONE_RECORD = "Also upload the generated document to this entity";
	private static final String SEVERAL_RECORDS = "Also upload the generated documents to the selected entities";

	@BeforeEach
	void permitDocumentUpload() {

		// the checkbox is only shown to users who may upload documents, and only with the documents feature switched on
		UserProvider userProvider = mock(UserProvider.class);
		when(userProvider.hasUserRight(any(UserRight.class))).thenReturn(true);
		UI ui = mock(UI.class, withSettings().extraInterfaces(UserProvider.HasUserProvider.class));
		when(((UserProvider.HasUserProvider) ui).getUserProvider()).thenReturn(userProvider);
		UI.setCurrent(ui);
		getFeatureConfigurationFacade().setServerFeatureEnabled(FeatureType.DOCUMENTS, true);
	}

	/**
	 * #14511: with the documents feature switched off there is no Documents card, so the windows of a single record must
	 * not offer to upload the generated document there.
	 */
	@Test
	void shouldNotOfferUploadInTheWindowsOfASingleRecordWhenDocumentsAreSwitchedOff() {

		getFeatureConfigurationFacade().setServerFeatureEnabled(FeatureType.DOCUMENTS, false);

		QuarantineOrderLayout quarantineOrderWindow = quarantineOrderWindow(false);
		assertNull(quarantineOrderWindow.checkBoxUploadGeneratedDoc);
		assertFalse(quarantineOrderWindow.shouldUploadGeneratedDocument());

		EventDocumentLayout eventWindow = eventWindow(false);
		assertNull(eventWindow.checkBoxUploadGeneratedDoc);
		assertFalse(eventWindow.shouldUploadGeneratedDocument());
	}

	/**
	 * #14511: the bulk actions use the same windows and must not offer the upload either.
	 */
	@Test
	void shouldNotOfferUploadInTheWindowsOfSeveralRecordsWhenDocumentsAreSwitchedOff() {

		getFeatureConfigurationFacade().setServerFeatureEnabled(FeatureType.DOCUMENTS, false);

		assertNull(quarantineOrderWindow(true).checkBoxUploadGeneratedDoc);
		assertNull(eventWindow(true).checkBoxUploadGeneratedDoc);
	}

	/**
	 * #14511: the bulk email form ticked the checkbox in its constructor. Without the checkbox it must still open, and
	 * the generated documents are only attached to the emails, not uploaded.
	 */
	@Test
	void shouldOpenTheBulkEmailTemplatePartWithoutUploadWhenDocumentsAreSwitchedOff() {

		getFeatureConfigurationFacade().setServerFeatureEnabled(FeatureType.DOCUMENTS, false);

		QuarantineOrderLayout bulkEmailPart = assertDoesNotThrow(() -> bulkEmailTemplatePart());
		assertNull(bulkEmailPart.checkBoxUploadGeneratedDoc);
		assertEquals(Boolean.FALSE, bulkEmailPart.getFieldValues().getShouldUploadGeneratedDoc());
	}

	@Test
	void shouldTickTheUploadInTheBulkEmailTemplatePartWhenDocumentsAreSwitchedOn() {

		QuarantineOrderLayout bulkEmailPart = bulkEmailTemplatePart();
		assertNotNull(bulkEmailPart.checkBoxUploadGeneratedDoc);
		assertEquals(Boolean.TRUE, bulkEmailPart.getFieldValues().getShouldUploadGeneratedDoc());
	}

	@Test
	void shouldNameOneEntityInTheWindowOfASingleEvent() {
		assertEquals(ONE_RECORD, eventWindow(false).checkBoxUploadGeneratedDoc.getCaption());
	}

	@Test
	void shouldNameTheSelectedEntitiesInTheWindowOfSeveralEvents() {
		assertEquals(SEVERAL_RECORDS, eventWindow(true).checkBoxUploadGeneratedDoc.getCaption());
	}

	@Test
	void shouldNameOneEntityInTheQuarantineOrderWindowOfASingleRecord() {
		assertEquals(ONE_RECORD, quarantineOrderWindow(false).checkBoxUploadGeneratedDoc.getCaption());
	}

	@Test
	void shouldNameTheSelectedEntitiesInTheQuarantineOrderWindowOfSeveralRecords() {
		assertEquals(SEVERAL_RECORDS, quarantineOrderWindow(true).checkBoxUploadGeneratedDoc.getCaption());
	}

	private static EventDocumentLayout eventWindow(boolean severalEvents) {

		return new EventDocumentLayout(
			Disease.CORONAVIRUS,
			null,
			template -> "handout.html",
			(template, properties, upload) -> null,
			severalEvents) {

			@Override
			protected List<DocumentTemplateDto> getAvailableTemplates(Disease disease) {
				return Collections.emptyList();
			}
		};
	}

	private static QuarantineOrderLayout quarantineOrderWindow(boolean severalRecords) {

		return new QuarantineOrderLayout(
			DocumentWorkflow.QUARANTINE_ORDER_CASE,
			Disease.CORONAVIRUS,
			null,
			null,
			null,
			(template, sample, pathogenTest, vaccination, properties, upload) -> null,
			template -> "order.docx",
			severalRecords) {

			@Override
			protected List<DocumentTemplateDto> getAvailableTemplates(Disease disease) {
				return Collections.emptyList();
			}
		};
	}

	private static QuarantineOrderLayout bulkEmailTemplatePart() {

		return new QuarantineOrderLayout(DocumentWorkflow.QUARANTINE_ORDER_CONTACT) {

			@Override
			protected List<DocumentTemplateDto> getAvailableTemplates(Disease disease) {
				return Collections.emptyList();
			}
		};
	}
}
