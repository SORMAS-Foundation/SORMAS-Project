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
package de.symeda.sormas.ui.utils;

import com.vaadin.shared.ui.ContentMode;
import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

public class SoftWarningWrapper extends VerticalLayout {

	private static final long serialVersionUID = 1L;

	private final AbstractComponent field;
	private final Label textLabel = new Label();
	private boolean textActive;

	SoftWarningWrapper(AbstractComponent field) {
		this.field = field;

		setMargin(new MarginInfo(false));
		setSpacing(false);
		setWidth(field.getWidth(), field.getWidthUnits());
		addStyleName("soft-warning-wrapper");

		textLabel.setContentMode(ContentMode.TEXT);
		textLabel.setVisible(false);
	}

	void attachField() {
		addComponent(field);
		addComponent(textLabel);
	}

	public AbstractComponent getField() {
		return field;
	}

	public Label getTextLabel() {
		return textLabel;
	}

	void showText(String message, ErrorLevel level) {
		textActive = true;
		textLabel.setValue(message);
		textLabel.setStyleName("soft-warning-text");
		textLabel.addStyleName(level == ErrorLevel.INFO ? "soft-warning-text-info" : "soft-warning-text-warning");
		syncTextVisibility();
	}

	void hideText() {
		textActive = false;
		syncTextVisibility();
	}

	@Override
	public void beforeClientResponse(boolean initial) {
		syncTextVisibility();
		super.beforeClientResponse(initial);
	}

	private void syncTextVisibility() {
		textLabel.setVisible(textActive && field.isVisible());
	}
}
