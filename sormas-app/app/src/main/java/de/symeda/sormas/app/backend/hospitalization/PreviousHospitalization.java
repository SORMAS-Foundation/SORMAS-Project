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

package de.symeda.sormas.app.backend.hospitalization;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_BIG;
import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import de.symeda.sormas.api.hospitalization.HospitalizationReasonType;
import de.symeda.sormas.api.utils.YesNoUnknown;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;
import de.symeda.sormas.app.backend.facility.Facility;
import de.symeda.sormas.app.backend.region.Community;
import de.symeda.sormas.app.backend.region.District;
import de.symeda.sormas.app.backend.region.Region;
import de.symeda.sormas.app.util.DateFormatHelper;

/**
 * Created by Mate Strysewske on 22.02.2017.
 */

@Entity(name = PreviousHospitalization.TABLE_NAME)
@DatabaseTable(tableName = PreviousHospitalization.TABLE_NAME)
@EmbeddedAdo(parentAccessor = PreviousHospitalization.HOSPITALIZATION)
public class PreviousHospitalization extends PseudonymizableAdo {

	private static final long serialVersionUID = 768263094433806267L;

	public static final String TABLE_NAME = "previoushospitalizations";
	public static final String I18N_PREFIX = "CasePreviousHospitalization";
	public static final String HOSPITALIZATION = "hospitalization";

	@Enumerated(EnumType.STRING)
	private YesNoUnknown admittedToHealthFacility;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date admissionDate;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date dischargeDate;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private Region region;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private District district;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private Community community;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 3)
	private Facility healthFacility;

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String healthFacilityDetails;

	@Enumerated(EnumType.STRING)
	private YesNoUnknown isolated;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date isolationDate;

	@Column(length = CHARACTER_LIMIT_BIG)
	private String description;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private Hospitalization hospitalization;

	@Enumerated(EnumType.STRING)
	private HospitalizationReasonType hospitalizationReason;

	@Column(columnDefinition = "text")
	private String otherHospitalizationReason;

	@Enumerated(EnumType.STRING)
	private YesNoUnknown intensiveCareUnit;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date intensiveCareUnitStart;

	@DatabaseField(dataType = DataType.DATE_LONG)
	private Date intensiveCareUnitEnd;

	public YesNoUnknown getAdmittedToHealthFacility() {
		return admittedToHealthFacility;
	}

	public void setAdmittedToHealthFacility(YesNoUnknown admittedToHealthFacility) {
		this.admittedToHealthFacility = admittedToHealthFacility;
	}

	public Date getAdmissionDate() {
		return admissionDate;
	}

	public void setAdmissionDate(Date admissionDate) {
		this.admissionDate = admissionDate;
	}

	public Date getDischargeDate() {
		return dischargeDate;
	}

	public void setDischargeDate(Date dischargeDate) {
		this.dischargeDate = dischargeDate;
	}

	public Region getRegion() {
		return region;
	}

	public void setRegion(Region region) {
		this.region = region;
	}

	public District getDistrict() {
		return district;
	}

	public void setDistrict(District district) {
		this.district = district;
	}

	public Community getCommunity() {
		return community;
	}

	public void setCommunity(Community community) {
		this.community = community;
	}

	public Facility getHealthFacility() {
		return healthFacility;
	}

	public void setHealthFacility(Facility healthFacility) {
		this.healthFacility = healthFacility;
	}

	public String getHealthFacilityDetails() {
		return healthFacilityDetails;
	}

	public void setHealthFacilityDetails(String healthFacilityDetails) {
		this.healthFacilityDetails = healthFacilityDetails;
	}

	public YesNoUnknown getIsolated() {
		return isolated;
	}

	public void setIsolated(YesNoUnknown isolated) {
		this.isolated = isolated;
	}

	public Date getIsolationDate() {
		return isolationDate;
	}

	public void setIsolationDate(Date isolationDate) {
		this.isolationDate = isolationDate;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Hospitalization getHospitalization() {
		return hospitalization;
	}

	public void setHospitalization(Hospitalization hospitalization) {
		this.hospitalization = hospitalization;
	}

	public HospitalizationReasonType getHospitalizationReason() {
		return hospitalizationReason;
	}

	public void setHospitalizationReason(HospitalizationReasonType hospitalizationReason) {
		this.hospitalizationReason = hospitalizationReason;
	}

	public String getOtherHospitalizationReason() {
		return otherHospitalizationReason;
	}

	public void setOtherHospitalizationReason(String otherHospitalizationReason) {
		this.otherHospitalizationReason = otherHospitalizationReason;
	}

	public YesNoUnknown getIntensiveCareUnit() {
		return intensiveCareUnit;
	}

	public void setIntensiveCareUnit(YesNoUnknown intensiveCareUnit) {
		this.intensiveCareUnit = intensiveCareUnit;
	}

	public Date getIntensiveCareUnitStart() {
		return intensiveCareUnitStart;
	}

	public void setIntensiveCareUnitStart(Date intensiveCareUnitStart) {
		this.intensiveCareUnitStart = intensiveCareUnitStart;
	}

	public Date getIntensiveCareUnitEnd() {
		return intensiveCareUnitEnd;
	}

	public void setIntensiveCareUnitEnd(Date intensiveCareUnitEnd) {
		this.intensiveCareUnitEnd = intensiveCareUnitEnd;
	}

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@Override
	public String buildCaption() {
		return super.buildCaption() + " " + DateFormatHelper.formatLocalDate(getDischargeDate());
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String healthFacilityDepartment;

	public String getHealthFacilityDepartment() {
		return healthFacilityDepartment;
	}

	public void setHealthFacilityDepartment(String healthFacilityDepartment) {
		this.healthFacilityDepartment = healthFacilityDepartment;
	}

	@DatabaseField
	private Integer icuLengthOfStay;

	public Integer getIcuLengthOfStay() {
		return icuLengthOfStay;
	}

	public void setIcuLengthOfStay(Integer icuLengthOfStay) {
		this.icuLengthOfStay = icuLengthOfStay;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown oxygenPrescribed;

	public YesNoUnknown getOxygenPrescribed() {
		return oxygenPrescribed;
	}

	public void setOxygenPrescribed(YesNoUnknown oxygenPrescribed) {
		this.oxygenPrescribed = oxygenPrescribed;
	}

	@Enumerated(EnumType.STRING)
	private YesNoUnknown stillHospitalized;

	public YesNoUnknown getStillHospitalized() {
		return stillHospitalized;
	}

	public void setStillHospitalized(YesNoUnknown stillHospitalized) {
		this.stillHospitalized = stillHospitalized;
	}
}
