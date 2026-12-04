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

package de.symeda.sormas.ui.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.docgeneneration.DocumentTemplateDto;
import de.symeda.sormas.api.docgeneneration.DocumentWorkflow;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.ui.AbstractUiBeanTest;

class DocumentTemplateReceiverTest extends AbstractUiBeanTest {

	/**
	 * #14513: a template that could not be uploaded, e.g. a .txt file for the case document templates, was reported as
	 * "Import failed", although this is an upload.
	 */
	@Test
	void shouldReportATemplateThatCouldNotBeSavedAsAFailedUpload() throws IOException {

		String reason = "For Document Templates Case, please provide a .docx file.";
		List<String> failures = new ArrayList<>();
		List<String> savedFileNames = new ArrayList<>();

		DocumentTemplateReceiver receiver = new DocumentTemplateReceiver(DocumentWorkflow.QUARANTINE_ORDER_CASE) {

			@Override
			protected void writeDocumentTemplate(DocumentTemplateDto documentTemplateDto, byte[] fileContent) {
				savedFileNames.add(documentTemplateDto.getFileName());
				// what the server answers for a wrong file type
				throw new ValidationRuntimeException(reason);
			}

			@Override
			protected void showUploadFailed(String message) {
				failures.add(message);
			}
		};

		try (OutputStream upload = receiver.receiveUpload("Template.txt", "text/plain")) {
			upload.write("not a template".getBytes(StandardCharsets.UTF_8));
		}
		receiver.writeTemplateFile();

		assertEquals(Collections.singletonList("Template.txt"), savedFileNames);
		assertEquals(Collections.singletonList(reason), failures);
		assertEquals("Upload failed", I18nProperties.getString(Strings.headingUploadFailed));
	}
}
