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

package de.symeda.sormas.ui.adverseeventsfollowingimmunization.components.information;

import java.util.Date;
import java.util.function.Consumer;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.ui.Label;
import com.vaadin.ui.VerticalLayout;

import de.symeda.sormas.api.adverseeventsfollowingimmunization.AdverseEventsDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiHelper;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiListEntryDto;
import de.symeda.sormas.api.adverseeventsfollowingimmunization.AefiType;
import de.symeda.sormas.api.caze.Vaccine;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.api.vaccination.VaccinationDto;
import de.symeda.sormas.ui.utils.CssStyles;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.components.sidecomponent.SideComponent;

public class AefiInfo extends SideComponent {

	public static final String SEPARATOR = ": ";

	/**
	 * Shown instead of a value that is not set, e.g. {@code "Vaccine name: -"} when the primary suspect vaccination has no vaccine
	 * name.
	 */
	public static final String MISSING_VALUE = "-";

	private AefiDto aefi;
	private final VerticalLayout mainLayout;

	public AefiInfo(AefiDto aefi, Consumer<Runnable> actionCallback) {
		super(I18nProperties.getString(Strings.entityAdverseEvent), actionCallback);

		this.aefi = aefi;
		mainLayout = new VerticalLayout();
		mainLayout.setWidth(100, Unit.PERCENTAGE);
		mainLayout.setMargin(false);
		mainLayout.setSpacing(false);

		buildMainLayout();
		addComponent(mainLayout);
	}

	public void buildMainLayout() {

		Label labelAefiType = new Label(AefiType.toString(aefi.getSerious()));
		CssStyles.style(labelAefiType, CssStyles.LABEL_BOLD, CssStyles.LABEL_UPPERCASE);
		if (aefi.getSerious() == YesNoUnknown.YES) {
			CssStyles.style(labelAefiType, CssStyles.LABEL_CRITICAL);
		}
		mainLayout.addComponent(labelAefiType);

		// The primary suspect vaccine is required on save, but the column is nullable; its vaccine name is optional
		VaccinationDto primarySuspectVaccine = aefi.getPrimarySuspectVaccine();
		Vaccine vaccine = primarySuspectVaccine != null ? primarySuspectVaccine.getVaccineName() : null;
		String vaccineDose = primarySuspectVaccine != null ? primarySuspectVaccine.getVaccineDose() : null;
		Date vaccinationDate = primarySuspectVaccine != null ? primarySuspectVaccine.getVaccinationDate() : null;

		Label labelVaccineName = new Label(
			vaccine != null
				? vaccine.toString()
				: I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_NAME) + SEPARATOR + MISSING_VALUE);
		CssStyles.style(labelVaccineName, CssStyles.LABEL_BOLD, CssStyles.LABEL_UPPERCASE);
		mainLayout.addComponent(labelVaccineName);

		if (!StringUtils.isBlank(vaccineDose)) {
			Label labelVaccineDose =
				new Label(I18nProperties.getPrefixCaption(VaccinationDto.I18N_PREFIX, VaccinationDto.VACCINE_DOSE) + SEPARATOR + vaccineDose);
			CssStyles.style(labelVaccineDose, CssStyles.LABEL_BOLD, CssStyles.LABEL_UPPERCASE);
			mainLayout.addComponent(labelVaccineDose);
		}

		Label labelVaccineDate = new Label(
			I18nProperties.getPrefixCaption(AefiListEntryDto.I18N_PREFIX, AefiListEntryDto.PRIMARY_VACCINE_VACCINATION_DATE)
				+ SEPARATOR
				+ DateFormatHelper.formatLocalDate(vaccinationDate));
		mainLayout.addComponent(labelVaccineDate);

		// Adverse events are required on save; keep the label (empty) instead of failing if they are ever missing
		AdverseEventsDto adverseEvents = aefi.getAdverseEvents();
		String adverseEventsText = adverseEvents != null ? AefiHelper.buildAdverseEventsString(adverseEvents) : "";
		Label labelAdverseEvents = new Label(StringUtils.abbreviate(adverseEventsText, 56));
		CssStyles.style(labelAdverseEvents, CssStyles.LABEL_BOLD, CssStyles.LABEL_UPPERCASE);
		mainLayout.addComponent(labelAdverseEvents);
	}
}
