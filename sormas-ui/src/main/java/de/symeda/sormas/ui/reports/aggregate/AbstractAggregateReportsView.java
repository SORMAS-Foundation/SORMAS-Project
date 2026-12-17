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
package de.symeda.sormas.ui.reports.aggregate;

import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.View;
import com.vaadin.ui.Component;

import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.report.AggregateReportCriteria;
import de.symeda.sormas.ui.SormasUI;
import de.symeda.sormas.ui.SubMenu;
import de.symeda.sormas.ui.utils.AbstractSubNavigationView;

public class AbstractAggregateReportsView extends AbstractSubNavigationView<Component> {

	public static final String ROOT_VIEW_NAME = "aggregatereports";

	public AggregateReportCriteria criteria = new AggregateReportCriteria();

	protected AbstractAggregateReportsView(String viewName) {
		super(viewName);
	}

	@Override
	public void refreshMenu(SubMenu menu, String params) {
		menu.removeAllViews();
		menu.addView(
			AggregateReportsView.VIEW_NAME,
			I18nProperties.getPrefixCaption("View", AggregateReportsView.VIEW_NAME.replaceAll("/", ".")),
			params);

		menu.addView(ReportDataView.VIEW_NAME, I18nProperties.getPrefixCaption("View", ReportDataView.VIEW_NAME.replaceAll("/", ".")), params);
	}

	public static void registerViews(Navigator navigator) {
		navigator.addView(AggregateReportsView.VIEW_NAME, AggregateReportsView.class);
		navigator.addView(ReportDataView.VIEW_NAME, ReportDataView.class);
	}

	/**
	 * Reloads this page with its current filters after the window for creating or editing a report was closed. Does nothing
	 * when another page is shown by now: the filters would otherwise be written to the address of that page, because
	 * {@link #navigateTo(de.symeda.sormas.api.utils.criteria.BaseCriteria, boolean)} always changes the current address.
	 * <p>
	 * Example: "Save" in the window on the report data page → the page is reloaded and shows the new report. The address
	 * "cases/?disease=CHOLERA" is pasted while the window is open → the case directory is shown, the window is closed and the
	 * case directory keeps its disease filter.
	 */
	protected void reloadAfterWindowClosed() {

		SormasUI ui = SormasUI.get();
		Navigator navigator = ui != null ? ui.getNavigator() : null;
		View currentView = navigator != null ? navigator.getCurrentView() : null;
		// compare the type, not the instance: the navigator creates a new instance whenever the page is reloaded
		if (currentView == null || currentView.getClass() != getClass()) {
			return;
		}

		navigateTo(criteria, true);
	}

	public AggregateReportCriteria getCriteria() {
		return criteria;
	}

	public void setCriteria(AggregateReportCriteria criteria) {
		this.criteria = criteria;
	}
}
