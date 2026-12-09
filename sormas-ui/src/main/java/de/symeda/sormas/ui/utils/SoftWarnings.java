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

import java.util.Optional;

import com.vaadin.server.ErrorMessage;
import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.ComponentContainer;

public final class SoftWarnings {

	private SoftWarnings() {
	}

	public static void show(AbstractComponent field, String message) {
		show(field, message, ErrorLevel.INFO);
	}

	public static void show(AbstractComponent field, String message, ErrorLevel level) {
		field.setComponentError(new ErrorMessage() {

			@Override
			public ErrorLevel getErrorLevel() {
				return level;
			}

			@Override
			public String getFormattedHtmlMessage() {
				return message;
			}
		});

		wrapperOf(field, true).ifPresent(wrapper -> wrapper.showText(message, level));
	}

	public static void clear(AbstractComponent field) {
		field.setComponentError(null);
		field.markAsDirty();

		wrapperOf(field, false).ifPresent(SoftWarningWrapper::hideText);
	}

	public static Optional<String> getText(AbstractComponent field) {
		return wrapperOf(field, false).map(SoftWarningWrapper::getTextLabel).filter(label -> label.isVisible()).map(label -> label.getValue());
	}

	private static Optional<SoftWarningWrapper> wrapperOf(AbstractComponent field, boolean createIfMissing) {
		if (field.getParent() instanceof SoftWarningWrapper) {
			return Optional.of((SoftWarningWrapper) field.getParent());
		}
		if (!createIfMissing || !(field.getParent() instanceof ComponentContainer)) {
			return Optional.empty();
		}

		ComponentContainer parent = (ComponentContainer) field.getParent();
		SoftWarningWrapper wrapper = new SoftWarningWrapper(field);
		parent.replaceComponent(field, wrapper);
		wrapper.attachField();
		return Optional.of(wrapper);
	}
}
