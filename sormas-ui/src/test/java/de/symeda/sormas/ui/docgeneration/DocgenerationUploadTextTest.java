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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.ui.AbstractUiBeanTest;
import de.symeda.sormas.ui.UserProvider;

/**
 * The text of the "also upload" checkbox in the document creation windows (#14513): a window for one record said "the
 * selected entities" whenever its page had no document list, e.g. with the documents feature switched off. None of the
 * windows below has a document list.
 */
class DocgenerationUploadTextTest extends AbstractUiBeanTest {

	private static final String ONE_RECORD = "Also upload the generated document to this entity";
	private static final String SEVERAL_RECORDS = "Also upload the generated documents to the selected entities";

	@BeforeEach
	void permitDocumentUpload() {

		// the checkbox is only shown to users who may upload documents
		UserProvider userProvider = mock(UserProvider.class);
		when(userProvider.hasUserRight(any(UserRight.class))).thenReturn(true);
		UI ui = mock(UI.class, withSettings().extraInterfaces(UserProvider.HasUserProvider.class));
		when(((UserProvider.HasUserProvider) ui).getUserProvider()).thenReturn(userProvider);
		UI.setCurrent(ui);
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
}
