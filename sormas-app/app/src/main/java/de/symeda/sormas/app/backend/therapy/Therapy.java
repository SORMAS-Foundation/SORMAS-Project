/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

package de.symeda.sormas.app.backend.therapy;

import javax.persistence.Entity;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.app.backend.common.AbstractDomainObject;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;

@Entity(name = Therapy.TABLE_NAME)
@DatabaseTable(tableName = Therapy.TABLE_NAME)
@EmbeddedAdo
public class Therapy extends AbstractDomainObject {

	private static final long serialVersionUID = -1467303502817738376L;

	public static final String TABLE_NAME = "therapy";
	public static final String I18N_PREFIX = "Therapy";

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@DatabaseField
	private boolean beijingLineage;

	public boolean isBeijingLineage() {
		return beijingLineage;
	}

	public void setBeijingLineage(boolean beijingLineage) {
		this.beijingLineage = beijingLineage;
	}

	@DatabaseField
	private boolean directlyObservedTreatment;

	public boolean isDirectlyObservedTreatment() {
		return directlyObservedTreatment;
	}

	public void setDirectlyObservedTreatment(boolean directlyObservedTreatment) {
		this.directlyObservedTreatment = directlyObservedTreatment;
	}

	@DatabaseField
	private boolean mdrXdrTuberculosis;

	public boolean isMdrXdrTuberculosis() {
		return mdrXdrTuberculosis;
	}

	public void setMdrXdrTuberculosis(boolean mdrXdrTuberculosis) {
		this.mdrXdrTuberculosis = mdrXdrTuberculosis;
	}
}
