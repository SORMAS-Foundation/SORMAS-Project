/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *******************************************************************************/
package de.symeda.sormas.ui.samples.components;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.ui.TextArea;

import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.ui.samples.events.SetResultTextEvent;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormComponent;
import de.symeda.sormas.ui.utils.FormEventBus;

/**
 * Test result free-text field.
 * Vaadin 8 components with own Binder, self-managed visibility.
 */
public class ResultTextComponent extends FormComponent<PathogenTestDto> {

	private static final long serialVersionUID = 1L;

	private TextArea resultText;

	public ResultTextComponent() {
		super(PathogenTestDto.class);
		buildLayout();
		bindFields();
	}

	public ResultTextComponent(FormEventBus eventBus) {
		super(PathogenTestDto.class);
		buildLayout();
		bindFields();
		track(eventBus.on(SetResultTextEvent.class, this::applyResultText));
		track(eventBus.on(TestTypeChangedEvent.class, this::applyCaption));
	}

	TextArea resultTextField() {
		return resultText;
	}

	private void applyCaption(TestTypeChangedEvent event) {
		resultText.setCaption(
			event.getTestType() == PathogenTestType.GRAM_STAIN
				? I18nProperties.getCaption(Captions.PathogenTest_testResultText_GRAM_STAIN)
				: I18nProperties.getPrefixCaption(PathogenTestDto.I18N_PREFIX, PathogenTestDto.TEST_RESULT_TEXT));
	}

	private void applyResultText(SetResultTextEvent event) {
		String current = resultText.getValue();
		if (event.getExpectedCurrentText() != null && StringUtils.isNotBlank(current) && !current.equals(event.getExpectedCurrentText())) {
			return;
		}
		resultText.setValue(event.getResultText() != null ? event.getResultText() : "");
	}

	private void buildLayout() {
		resultText = createTextArea(PathogenTestDto.TEST_RESULT_TEXT, PathogenTestDto.I18N_PREFIX);
		resultText.setRows(6);
		addFullWidthRow(resultText);
	}

	private void bindFields() {
		binder.forField(resultText).bind(PathogenTestDto::getTestResultText, PathogenTestDto::setTestResultText);
	}
}
