/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

package de.symeda.sormas.ui.configuration.system;

import static de.symeda.sormas.ui.utils.LayoutUtil.locs;

import com.vaadin.data.Binder;
import com.vaadin.icons.VaadinIcons;
import com.vaadin.shared.ui.ContentMode;
import com.vaadin.ui.Label;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.ui.PasswordField;

import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueDto;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.CssStyles;

/**
 * Form for editing system configuration values.
 */
@SuppressWarnings({
	"java:S2160",
	"java:S110" })
public class SystemConfigurationValueEditForm extends AbstractEditForm<SystemConfigurationValueDto> {

	private static final String LOC_OPTION_WARNING = "optionWarning";

	private static final String HTML_LAYOUT = locs(
		SystemConfigurationValueDto.DESCRIPTION_PROPERTY_NAME,
		SystemConfigurationValueDtoWrapper.WRAPPED_OBJECT_PROPERTY_NAME,
		LOC_OPTION_WARNING,
		SystemConfigurationValueDto.VALIDATION_MESSAGE_PROPERTY_NAME);

	/**
	 * The label for displaying the description of the system configuration value.
	 */
	private Label descriptionLabel;

	/**
	 * The dynamic input field for the system configuration value.
	 */
	private final SystemConfigurationValueDynamicInput dynamicInput;

	/**
	 * Constructor for creating a new SystemConfigurationValueEditForm.
	 *
	 * @param value
	 *            the system configuration value to be edited
	 */
	public SystemConfigurationValueEditForm(final SystemConfigurationValueDto value) {

		super(
			SystemConfigurationValueDto.class,
			SystemConfigurationValueDto.I18N_PREFIX,
			false,
			FieldVisibilityCheckers.getNoop(),
			UiFieldAccessCheckers.getNoop());

		setWidth(640, Unit.PIXELS);
		setValue(value);

		if (value.getDescription() != null && !value.getDescription().isEmpty()) {
			descriptionLabel = new Label(value.getDescription());

			descriptionLabel.setWidth(600, Unit.PIXELS);
			descriptionLabel.addStyleName(ValoTheme.LABEL_H3);

			SystemConfigurationI18nHelper
				.processI18nString(value.getDescription(), (key) -> descriptionLabel.setValue(I18nProperties.getString(key)));

			getContent().addComponent(descriptionLabel, SystemConfigurationValueDto.DESCRIPTION_PROPERTY_NAME);
		}

		dynamicInput = new SystemConfigurationValueDynamicInput();

		final Binder<SystemConfigurationValueDtoWrapper> binder = new Binder<>(SystemConfigurationValueDtoWrapper.class);
		binder.setBean(new SystemConfigurationValueDtoWrapper(value));

		binder.forField(dynamicInput).bind(SystemConfigurationValueDtoWrapper.WRAPPED_OBJECT_PROPERTY_NAME);
		getContent().addComponent(dynamicInput, SystemConfigurationValueDtoWrapper.WRAPPED_OBJECT_PROPERTY_NAME);

		if (SystemConfigurationOptionWarnings.hasWarning(value.getKey())) {
			final Label optionWarningLabel = new Label("", ContentMode.HTML);
			optionWarningLabel.setWidth(600, Unit.PIXELS);
			CssStyles.style(optionWarningLabel, CssStyles.LABEL_WARNING, CssStyles.LABEL_WHITE_SPACE_NORMAL, CssStyles.VSPACE_TOP_3);
			getContent().addComponent(optionWarningLabel, LOC_OPTION_WARNING);

			updateOptionWarning(optionWarningLabel, value);
			dynamicInput.addValueChangeListener(
				(SystemConfigurationValueDynamicInput.ValueChangeListener) e -> updateOptionWarning(optionWarningLabel, dynamicInput.getValue()));
		}
	}

	/**
	 * Shows the warning registered for the selected value under the input, or hides the label when there is none.
	 */
	private static void updateOptionWarning(Label optionWarningLabel, SystemConfigurationValueDto value) {

		String warning = SystemConfigurationOptionWarnings.getWarning(value.getKey(), value.getValue());
		optionWarningLabel.setValue(warning != null ? VaadinIcons.WARNING.getHtml() + " " + warning : "");
		optionWarningLabel.setVisible(warning != null);
	}

	/**
	 * Adds the fields to the form based on the system configuration value.
	 */
	@Override
	protected void addFields() {

		if (getValue().getEncrypt().booleanValue()) {
			addField(SystemConfigurationValueDto.VALUE_PROPERTY_NAME, PasswordField.class);
		} else {
			addFields(SystemConfigurationValueDto.VALUE_PROPERTY_NAME);
		}

		setEnabled(true, SystemConfigurationValueDto.VALUE_PROPERTY_NAME);
	}

	/**
	 * Creates the HTML layout for the form.
	 *
	 * @return the HTML layout as a string
	 */
	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}
}
