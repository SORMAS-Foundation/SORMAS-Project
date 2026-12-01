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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.ValueChangeMode;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Component;
import com.vaadin.ui.TextField;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateDto;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateReferenceDto;
import de.symeda.sormas.api.docgeneneration.DocumentVariables;
import de.symeda.sormas.api.docgeneneration.DocumentWorkflow;
import de.symeda.sormas.ui.AbstractUiBeanTest;

/**
 * The window shared by quarantine orders and event documents (#14506).
 */
class AbstractDocgenerationLayoutTest extends AbstractUiBeanTest {

	private static final String EXTRA_COMMENT = "extraComment";

	private static final DocumentTemplateDto TEMPLATE = DocumentTemplateDto.build(DocumentWorkflow.QUARANTINE_ORDER_CONTACT, "Template.docx");
	private static final DocumentTemplateDto OTHER_TEMPLATE =
		DocumentTemplateDto.build(DocumentWorkflow.QUARANTINE_ORDER_CONTACT, "OtherTemplate.docx");

	/**
	 * The Create button downloads from the same address for as long as the window is open. A download the browser may
	 * cache is answered from its cache on the second click, with the first document.
	 */
	@Test
	void shouldNotLetTheBrowserCacheTheCreatedDocument() throws IOException {

		TestLayout layout = new TestLayout();

		layout.templateSelector.setValue(TEMPLATE);
		assertEquals(0, downloadResource(layout).getCacheTime(), "the first template chosen");

		layout.templateSelector.setValue(OTHER_TEMPLATE);
		assertEquals(0, downloadResource(layout).getCacheTime(), "a template chosen later");

		// each download is built from what is in the window at that moment
		extraComment(layout).setValue("first");
		assertEquals("first", download(layout));
		extraComment(layout).setValue("second");
		assertEquals("second", download(layout));
	}

	/**
	 * The download starts in the browser as soon as Create is clicked. A field that sends its value only after a pause
	 * in typing can reach the server after the document has been built.
	 */
	@Test
	void shouldSendExtraVariablesToTheServerWhileTyping() {

		TestLayout layout = new TestLayout();
		layout.templateSelector.setValue(TEMPLATE);

		assertEquals(ValueChangeMode.EAGER, extraComment(layout).getValueChangeMode());
	}

	/**
	 * #14513: without a template for the chosen disease the template dropdown was just empty and did not open, with
	 * nothing saying why.
	 */
	@Test
	void shouldTellWhenNoTemplateIsAvailableForTheDisease() {

		TestLayout layout = new TestLayout(Disease.CHOLERA);
		assertFalse(layout.templateSelector.isEnabled());
		assertEquals("Template not available", layout.templateSelector.getPlaceholder());

		ComboBox<Disease> diseaseSelector = diseaseSelector(layout);
		diseaseSelector.setValue(Disease.CORONAVIRUS);
		assertTrue(layout.templateSelector.isEnabled());
		assertEquals("", StringUtils.defaultString(layout.templateSelector.getPlaceholder()));

		layout.templateSelector.setValue(TEMPLATE);
		diseaseSelector.setValue(Disease.CHOLERA);
		assertNull(layout.templateSelector.getValue());
		assertFalse(layout.templateSelector.isEnabled());
		assertEquals("Template not available", layout.templateSelector.getPlaceholder());
	}

	@SuppressWarnings("unchecked")
	private static ComboBox<Disease> diseaseSelector(TestLayout layout) {

		for (Component component : layout) {
			if (component instanceof ComboBox && component != layout.templateSelector) {
				return (ComboBox<Disease>) component;
			}
		}
		throw new AssertionError("No disease dropdown");
	}

	private static StreamResource downloadResource(TestLayout layout) {
		return (StreamResource) layout.fileDownloader.getFileDownloadResource();
	}

	private static String download(TestLayout layout) throws IOException {
		return IOUtils.toString(downloadResource(layout).getStreamSource().getStream(), StandardCharsets.UTF_8);
	}

	private static TextField extraComment(TestLayout layout) {
		return (TextField) layout.additionalVariablesComponent.getComponent(0);
	}

	/** A window with two templates that each have one extra variable; its document is the text of that variable. */
	private static class TestLayout extends AbstractDocgenerationLayout {

		private static final long serialVersionUID = 1L;

		TestLayout() {
			this(null);
		}

		TestLayout(Disease defaultDisease) {
			super(defaultDisease, "Template", template -> "document.txt", false, false);
			init();
		}

		/** Every disease has the two templates, except Cholera, which has none. */
		@Override
		protected List<DocumentTemplateDto> getAvailableTemplates(Disease disease) {
			return disease == Disease.CHOLERA ? Collections.emptyList() : Arrays.asList(TEMPLATE, OTHER_TEMPLATE);
		}

		@Override
		protected DocumentVariables getDocumentVariables(DocumentTemplateReferenceDto templateReference) {
			DocumentVariables variables = new DocumentVariables(Collections.emptySet(), Collections.emptySet());
			variables.setAdditionalVariables(Collections.singletonList(EXTRA_COMMENT));
			return variables;
		}

		@Override
		protected StreamResource createStreamResource(DocumentTemplateDto template, String filename) {
			return new StreamResource(
				() -> new ByteArrayInputStream(readAdditionalVariables().getProperty(EXTRA_COMMENT).getBytes(StandardCharsets.UTF_8)),
				filename);
		}

		@Override
		protected String getWindowCaption() {
			return "Create";
		}
	}
}
