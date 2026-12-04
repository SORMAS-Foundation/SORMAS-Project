/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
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
package de.symeda.sormas.ui.samples.diseasesection;

import com.vaadin.ui.CheckBox;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;

import de.symeda.sormas.api.sample.AvidityInterpretation;
import de.symeda.sormas.api.sample.GenoType;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestResultType;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.api.sample.Serotype;
import de.symeda.sormas.ui.samples.events.SetTestResultEvent;
import de.symeda.sormas.ui.samples.events.TestResultChangedEvent;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.StringToFloatNullableConverter;

public class RubellaSectionComponent extends AbstractDiseaseSectionComponent {

	private ComboBox<GenoType> genoTypeField;
	private TextField genoTypeTextField;
	private Label genoTypeTextSpacer;
	private TextField sequenceIdTextField;
	private ComboBox<Serotype> serotypeField;
	private TextField serotypeTextField;
	private Label serotypeTextSpacer;
	private CheckBox avidityPerformedCheckBox;
	private TextField avidityIndexTextField;
	private ComboBox<AvidityInterpretation> avidityInterpretationComboBox;

	private PathogenTestType currentTestType;
	private PathogenTestResultType currentResult;

	@Override
	protected void buildLayout() {
		genoTypeField = createComboBox(PathogenTestDto.GENOTYPE);
		genoTypeField.setItemCaptionGenerator(GenoType::toString);
		genoTypeField.setVisible(false);
		updateGenoTypeItems();

		genoTypeTextField = createTextField(PathogenTestDto.GENOTYPE_TEXT);
		genoTypeTextField.setVisible(false);

		genoTypeTextSpacer = createSpacer();
		addToggleRow(genoTypeField, genoTypeTextField, genoTypeTextSpacer);

		serotypeField = createComboBox(PathogenTestDto.SEROTYPE);
		serotypeField.setItemCaptionGenerator(Serotype::toString);
		serotypeField.setVisible(false);
		updateComboBoxByDisease(serotypeField, Serotype.class, disease);

		serotypeTextField = createTextField(PathogenTestDto.SEROTYPE_TEXT);
		serotypeTextField.setVisible(false);
		serotypeTextSpacer = createSpacer();
		addToggleRow(serotypeField, serotypeTextField, serotypeTextSpacer);

		sequenceIdTextField = createTextField(PathogenTestDto.SEQUENCE_ID);
		sequenceIdTextField.setVisible(false);
		addRow(sequenceIdTextField);

		avidityPerformedCheckBox = createCheckBox(PathogenTestDto.AVIDITY_PERFORMED);
		avidityIndexTextField = createTextField(PathogenTestDto.AVIDITY_INDEX);
		avidityInterpretationComboBox = createComboBox(PathogenTestDto.AVIDITY_INTERPRETATION);
		avidityInterpretationComboBox.setItems(AvidityInterpretation.values());
		avidityInterpretationComboBox.setItemCaptionGenerator(AvidityInterpretation::toString);
		avidityPerformedCheckBox.setVisible(false);
		avidityIndexTextField.setVisible(false);
		avidityInterpretationComboBox.setVisible(false);
		addRow(avidityPerformedCheckBox, avidityIndexTextField, avidityInterpretationComboBox);

		binder.forField(genoTypeField).bind(PathogenTestDto::getGenoType, PathogenTestDto::setGenoType);
		binder.forField(genoTypeTextField).bind(PathogenTestDto::getGenoTypeText, PathogenTestDto::setGenoTypeText);
		binder.forField(serotypeField).bind(PathogenTestDto::getSerotype, PathogenTestDto::setSerotype);
		binder.forField(serotypeTextField).bind(PathogenTestDto::getSerotypeText, PathogenTestDto::setSerotypeText);
		binder.forField(sequenceIdTextField).bind(PathogenTestDto::getSequenceId, PathogenTestDto::setSequenceId);
		binder.forField(avidityPerformedCheckBox).bind(PathogenTestDto::getAvidityPerformed, PathogenTestDto::setAvidityPerformed);
		binder.forField(avidityIndexTextField)
			.withConverter(new StringToFloatNullableConverter(avidityIndexTextField.getCaption()))
			.bind(PathogenTestDto::getAvidityIndex, PathogenTestDto::setAvidityIndex);
		binder.forField(avidityInterpretationComboBox)
			.bind(PathogenTestDto::getAvidityInterpretation, PathogenTestDto::setAvidityInterpretation);
	}

	@Override
	protected void wireVisibility() {
		track(genoTypeField.addValueChangeListener(e -> {
			boolean showText = e.getValue() == GenoType.OTHER && genoTypeField.isVisible();
			genoTypeTextField.setVisible(showText);
			genoTypeTextSpacer.setVisible(!showText);
			if (!showText) {
				genoTypeTextField.clear();
			}
		}));

		track(serotypeField.addValueChangeListener(e -> {
			boolean showText = e.getValue() == Serotype.OTHER && serotypeField.isVisible();
			serotypeTextField.setVisible(showText);
			serotypeTextSpacer.setVisible(!showText);
			if (!showText) {
				serotypeTextField.clear();
			}
			updateRowAndSelfVisibility();
		}));

		track(avidityPerformedCheckBox.addValueChangeListener(e -> updateAvidityDetailsVisibility()));

		track(eventBus.on(TestTypeChangedEvent.class, event -> {
			currentTestType = event.getTestType();
			updateVisibility();
			updateGenoTypeItems();

			if (currentTestType == PathogenTestType.GENOTYPING) {
				eventBus.fire(new SetTestResultEvent(PathogenTestResultType.POSITIVE));
			} else if (currentTestType != null) {
				eventBus.fire(new SetTestResultEvent(null));
			}
		}));

		track(eventBus.on(TestResultChangedEvent.class, event -> {
			currentResult = event.getTestResult();
			updateVisibility();
		}));

	}

	private void updateVisibility() {
		boolean visible = currentTestType == PathogenTestType.GENOTYPING && currentResult == PathogenTestResultType.POSITIVE;
		genoTypeField.setVisible(visible);
		sequenceIdTextField.setVisible(visible);
		if (!visible) {
			setVisibleClear(false, genoTypeField, genoTypeTextField, sequenceIdTextField);
		}

		boolean showSerotype = currentTestType == PathogenTestType.NEUTRALIZING_ANTIBODIES && currentResult == PathogenTestResultType.POSITIVE;
		serotypeField.setVisible(showSerotype);
		if (!showSerotype) {
			serotypeField.clear();
			serotypeTextField.setVisible(false);
			serotypeTextField.clear();
		}

		boolean positiveIgg = currentTestType == PathogenTestType.IGG_SERUM_ANTIBODY && currentResult == PathogenTestResultType.POSITIVE;
		avidityPerformedCheckBox.setVisible(positiveIgg);
		if (!positiveIgg) {
			setVisibleClear(false, avidityPerformedCheckBox);
		}
		updateAvidityDetailsVisibility();
	}

	private void updateAvidityDetailsVisibility() {
		boolean avidityPerformed = avidityPerformedCheckBox.isVisible() && Boolean.TRUE.equals(avidityPerformedCheckBox.getValue());
		avidityIndexTextField.setVisible(avidityPerformed);
		avidityInterpretationComboBox.setVisible(avidityPerformed);
		if (!avidityPerformed) {
			setVisibleClear(false, avidityIndexTextField, avidityInterpretationComboBox);
		}
		updateRowAndSelfVisibility();
	}

	@Override
	protected void clearOwnedFields() {
		PathogenTestDto dto = binder.getBean();
		if (dto == null) {
			return;
		}
		dto.setGenoType(null);
		dto.setGenoTypeText(null);
		dto.setSequenceId(null);
		dto.setSerotype(null);
		dto.setSerotypeText(null);
		dto.setAvidityPerformed(null);
		dto.setAvidityIndex(null);
		dto.setAvidityInterpretation(null);
	}

	ComboBox<Serotype> serotypeField() {
		return serotypeField;
	}

	TextField serotypeTextField() {
		return serotypeTextField;
	}

	ComboBox<GenoType> genoTypeField() {
		return genoTypeField;
	}

	TextField sequenceIdField() {
		return sequenceIdTextField;
	}

	CheckBox avidityPerformedField() {
		return avidityPerformedCheckBox;
	}

	TextField avidityIndexField() {
		return avidityIndexTextField;
	}

	ComboBox<AvidityInterpretation> avidityInterpretationField() {
		return avidityInterpretationComboBox;
	}

	private void updateGenoTypeItems() {
		updateComboBoxByDisease(genoTypeField, GenoType.class, disease);
	}

}
