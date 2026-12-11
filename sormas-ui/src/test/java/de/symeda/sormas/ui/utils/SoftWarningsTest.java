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

package de.symeda.sormas.ui.utils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.vaadin.shared.ui.ErrorLevel;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.ui.Component;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomLayout;
import com.vaadin.v7.ui.TextField;

public class SoftWarningsTest {

	private static TextField newField() {
		TextField field = new TextField("caption");
		field.setWidth(100, Component.Unit.PERCENTAGE);
		return field;
	}

	@Test
	void showWrapsFieldAndShowsText() {
		CssLayout parent = new CssLayout();
		parent.addComponent(new TextField());
		TextField field = newField();
		parent.addComponent(field);
		parent.addComponent(new TextField());

		SoftWarnings.show(field, "msg");

		assertThat(field.getParent(), instanceOf(SoftWarningWrapper.class));
		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();
		assertThat(wrapper.getParent(), sameInstance(parent));
		assertThat(parent.getComponentIndex(wrapper), is(1));
		assertThat(SoftWarnings.getText(field), is(Optional.of("msg")));
		assertThat(field.getComponentError().getErrorLevel(), is(ErrorLevel.INFO));
		assertThat(wrapper.getTextLabel().getStyleName().contains("soft-warning-text-info"), is(true));
	}

	@Test
	void showInCustomLayoutKeepsLocation() {
		CustomLayout layout = new CustomLayout();
		TextField field = newField();
		layout.addComponent(field, "loc");

		SoftWarnings.show(field, "msg");

		assertThat(field.getParent(), instanceOf(SoftWarningWrapper.class));
		assertThat(layout.getComponent("loc"), sameInstance(field.getParent()));
	}

	@Test
	void repeatedShowDoesNotNest() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);

		SoftWarnings.show(field, "one");
		SoftWarnings.show(field, "two");
		SoftWarnings.show(field, "three");

		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();
		assertThat(wrapper.getParent(), sameInstance(parent));
		assertThat(wrapper.getComponentCount(), is(2));
		assertThat(SoftWarnings.getText(field), is(Optional.of("three")));
	}

	@Test
	void clearHidesTextAndRemovesError() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);
		SoftWarnings.show(field, "msg");

		SoftWarnings.clear(field);

		assertThat(field.getComponentError(), nullValue());
		assertThat(SoftWarnings.getText(field), is(Optional.empty()));
		assertThat(field.getParent(), instanceOf(SoftWarningWrapper.class));
	}

	@Test
	void wrapperHasFieldWrapperStyleOnlyWhileTextIsShown() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);
		SoftWarnings.show(field, "msg");
		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();

		assertThat(wrapper.getStyleName().contains(CssStyles.FIELD_WRAPPER), is(true));

		field.setVisible(false);
		wrapper.beforeClientResponse(false);
		assertThat(wrapper.getStyleName().contains(CssStyles.FIELD_WRAPPER), is(false));

		field.setVisible(true);
		wrapper.beforeClientResponse(false);
		assertThat(wrapper.getStyleName().contains(CssStyles.FIELD_WRAPPER), is(true));

		SoftWarnings.clear(field);
		assertThat(wrapper.getStyleName().contains(CssStyles.FIELD_WRAPPER), is(false));
	}

	@Test
	void clearWithoutShowIsNoOp() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);

		SoftWarnings.clear(field);

		assertThat(field.getParent(), sameInstance(parent));
		assertThat(field.getComponentError(), nullValue());
	}

	@Test
	void showWithoutParentSetsErrorOnly() {
		TextField field = newField();

		SoftWarnings.show(field, "msg");

		assertThat(field.getComponentError().getErrorLevel(), is(ErrorLevel.INFO));
		assertThat(field.getParent(), nullValue());
		assertThat(SoftWarnings.getText(field), is(Optional.empty()));
	}

	@Test
	void warningLevelUsesWarningStyle() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);

		SoftWarnings.show(field, "m", ErrorLevel.WARNING);

		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();
		assertThat(wrapper.getTextLabel().getStyleName().contains("soft-warning-text-warning"), is(true));
		assertThat(field.getComponentError().getErrorLevel(), is(ErrorLevel.WARNING));
	}

	@Test
	void hiddenFieldHidesText() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);
		SoftWarnings.show(field, "msg");
		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();

		field.setVisible(false);
		wrapper.beforeClientResponse(false);

		assertThat(wrapper.getTextLabel().isVisible(), is(false));
		assertThat(SoftWarnings.getText(field), is(Optional.empty()));

		field.setVisible(true);
		wrapper.beforeClientResponse(false);

		assertThat(SoftWarnings.getText(field), is(Optional.of("msg")));
	}

	@Test
	void wrapperTakesFieldWidth() {
		CssLayout parent = new CssLayout();
		TextField field = newField();
		parent.addComponent(field);

		SoftWarnings.show(field, "msg");

		SoftWarningWrapper wrapper = (SoftWarningWrapper) field.getParent();
		assertThat(wrapper.getWidth(), is(field.getWidth()));
		assertThat(wrapper.getWidthUnits(), is(field.getWidthUnits()));
		assertThat(wrapper.getMargin(), is(new MarginInfo(false)));
		assertThat(wrapper.isSpacing(), is(false));
	}
}
