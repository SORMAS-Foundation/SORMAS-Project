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

package de.symeda.sormas.ui.hospitalization;

import java.util.function.Consumer;

import com.vaadin.ui.Window;
import com.vaadin.v7.data.Property;
import com.vaadin.v7.ui.Table;

import de.symeda.sormas.api.hospitalization.PreviousHospitalizationDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.infrastructure.community.CommunityReferenceDto;
import de.symeda.sormas.api.infrastructure.district.DistrictReferenceDto;
import de.symeda.sormas.api.infrastructure.facility.FacilityReferenceDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.fieldaccess.UiFieldAccessCheckers;
import de.symeda.sormas.api.utils.fieldvisibility.FieldVisibilityCheckers;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.caze.AbstractTableField;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent.CommitListener;
import de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent.DeleteListener;
import de.symeda.sormas.ui.utils.DateFormatHelper;
import de.symeda.sormas.ui.utils.VaadinUiUtil;

@SuppressWarnings("serial")
public class PreviousHospitalizationsField extends AbstractTableField<PreviousHospitalizationDto> {

	private static final String PERIOD = Captions.CasePreviousHospitalization_prevHospPeriod;
	private static final String COMMUNITY = Captions.Community;
	private static final String DISTRICT = Captions.District;

	private FieldVisibilityCheckers fieldVisibilityCheckers;
	private boolean isEditAllowed;
	private HospitalizationDeathDateRules deathDateRules;

	public PreviousHospitalizationsField(
		FieldVisibilityCheckers fieldVisibilityCheckers,
		UiFieldAccessCheckers fieldAccessCheckers,
		boolean isEditAllowed) {
		super(fieldAccessCheckers, isEditAllowed);
		this.fieldVisibilityCheckers = fieldVisibilityCheckers;
		this.isEditAllowed = isEditAllowed;
	}

	/**
	 * #13414 - Rules applied to every previous hospitalization opened for editing, e.g. with a date of death on 1 Dec 2026 an
	 * admission on 3 Dec 2026 is rejected. {@code null} applies no rule.
	 */
	public void setDeathDateRules(HospitalizationDeathDateRules deathDateRules) {
		this.deathDateRules = deathDateRules;
	}

	@Override
	public Class<PreviousHospitalizationDto> getEntryType() {
		return PreviousHospitalizationDto.class;
	}

	@Override
	protected void updateColumns() {

		Table table = getTable();

		table.addGeneratedColumn(PERIOD, new Table.ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				PreviousHospitalizationDto prevHospitalization = (PreviousHospitalizationDto) itemId;
				if (prevHospitalization.getAdmissionDate() == null && prevHospitalization.getDischargeDate() == null) {
					return I18nProperties.getString(Strings.notSpecified);
				} else {
					StringBuilder periodBuilder = new StringBuilder();
					periodBuilder.append(
						prevHospitalization.getAdmissionDate() != null ? DateFormatHelper.formatDate(prevHospitalization.getAdmissionDate()) : "?");
					periodBuilder.append(" - ");
					periodBuilder.append(
						prevHospitalization.getDischargeDate() != null ? DateFormatHelper.formatDate(prevHospitalization.getDischargeDate()) : "?");
					return periodBuilder.toString();
				}
			}
		});

		table.addGeneratedColumn(COMMUNITY, (Table.ColumnGenerator) (source, itemId, columnId) -> {
			PreviousHospitalizationDto prevHospitalization = (PreviousHospitalizationDto) itemId;
			CommunityReferenceDto community = prevHospitalization.getCommunity();

			return community != null ? community.getCaption() : null;
		});

		table.addGeneratedColumn(DISTRICT, (Table.ColumnGenerator) (source, itemId, columnId) -> {
			PreviousHospitalizationDto prevHospitalization = (PreviousHospitalizationDto) itemId;
			DistrictReferenceDto district = prevHospitalization.getDistrict();

			return district != null ? district.getCaption() : I18nProperties.getCaption(Captions.unknown);
		});

		table.addGeneratedColumn(PreviousHospitalizationDto.HEALTH_FACILITY, (Table.ColumnGenerator) (source, itemId, columnId) -> {
			PreviousHospitalizationDto prevHospitalization = (PreviousHospitalizationDto) itemId;
			FacilityReferenceDto healthFacility = prevHospitalization.getHealthFacility();

			return healthFacility != null ? healthFacility.getCaption() : I18nProperties.getCaption(Captions.unknown);
		});

		table.setVisibleColumns(
			ACTION_COLUMN_ID,
			PERIOD,
			PreviousHospitalizationDto.HEALTH_FACILITY,
			COMMUNITY,
			DISTRICT,
			PreviousHospitalizationDto.DESCRIPTION,
			PreviousHospitalizationDto.ISOLATED);
		table.setColumnExpandRatio(ACTION_COLUMN_ID, 0);

		table.setColumnExpandRatio(PERIOD, 0);
		table.setColumnExpandRatio(PreviousHospitalizationDto.HEALTH_FACILITY, 0);
		table.setColumnExpandRatio(COMMUNITY, 0);
		table.setColumnExpandRatio(DISTRICT, 0);
		table.setColumnExpandRatio(PreviousHospitalizationDto.DESCRIPTION, 0);
		table.setColumnExpandRatio(PreviousHospitalizationDto.ISOLATED, 0);

		for (Object columnId : table.getVisibleColumns()) {
			if (columnId.equals(ACTION_COLUMN_ID)) {
				table.setColumnHeader(columnId, "&nbsp");
			} else {
				table.setColumnHeader(columnId, I18nProperties.getPrefixCaption(PreviousHospitalizationDto.I18N_PREFIX, (String) columnId));
			}
		}
	}

	@Override
	protected boolean isEmpty(PreviousHospitalizationDto entry) {

		// has required fields, no empty objects possible
		return false;
	}

	@Override
	protected boolean isModified(PreviousHospitalizationDto oldEntry, PreviousHospitalizationDto newEntry) {

		if (isModifiedObject(oldEntry.getAdmissionDate(), newEntry.getAdmissionDate()))
			return true;
		if (isModifiedObject(oldEntry.getDischargeDate(), newEntry.getDischargeDate()))
			return true;
		if (isModifiedObject(oldEntry.getHealthFacility(), newEntry.getHealthFacility()))
			return true;
		if (isModifiedObject(oldEntry.getIsolated(), newEntry.getIsolated()))
			return true;
		if (isModifiedObject(oldEntry.getDescription(), newEntry.getDescription()))
			return true;

		return false;
	}

	@Override
	protected void editEntry(PreviousHospitalizationDto entry, boolean create, Consumer<PreviousHospitalizationDto> commitCallback) {
		if (create && entry.getUuid() == null) {
			entry.setUuid(DataHelper.createUuid());
		}

		PreviousHospitalizationEditForm editForm = new PreviousHospitalizationEditForm(create, fieldVisibilityCheckers, fieldAccessCheckers);
		// own copy per popup, so that its fields are not mixed into the message of the main hospitalization form
		editForm.addDeathDateValidators(deathDateRules != null ? deathDateRules.copyForAnotherForm() : null);
		editForm.setValue(entry);

		final CommitDiscardWrapperComponent<PreviousHospitalizationEditForm> editView =
			new CommitDiscardWrapperComponent<PreviousHospitalizationEditForm>(
				editForm,
				UiUtil.permitted(isEditAllowed, UserRight.CASE_EDIT),
				editForm.getFieldGroup());
		editView.getCommitButton().setCaption(I18nProperties.getString(Strings.done));

		Window popupWindow = VaadinUiUtil.showModalPopupWindow(editView, I18nProperties.getCaption(PreviousHospitalizationDto.I18N_PREFIX));

		if (isEditAllowed) {
			editView.addCommitListener(new CommitListener() {

				@Override
				public void onCommit() {
					if (!editForm.getFieldGroup().isModified()) {
						commitCallback.accept(editForm.getValue());
					}
				}
			});

			if (!isEmpty(entry)) {
				editView.addDeleteListener(new DeleteListener() {

					@Override
					public void onDelete() {
						popupWindow.close();
						PreviousHospitalizationsField.this.removeEntry(entry);
					}
				}, I18nProperties.getCaption(PreviousHospitalizationDto.I18N_PREFIX));
			}
		} else {
			editView.getCommitButton().setVisible(false);
			editView.getDiscardButton().setVisible(false);
		}
	}

	@Override
	public void setPropertyDataSource(Property newDataSource) {
		super.setPropertyDataSource(newDataSource);
		getAddButton().setVisible(isEditAllowed);
	}
}
