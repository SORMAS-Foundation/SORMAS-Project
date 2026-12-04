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

package de.symeda.sormas.api.sample;

import java.util.Locale;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.utils.Diseases;

/**
 * Serotypes of disease.
 */

public enum Serotype {

	@Diseases({
		Disease.DENGUE })
	DENV_1,
	@Diseases({
		Disease.DENGUE })
	DENV_2,
	@Diseases({
		Disease.DENGUE })
	DENV_3,
	@Diseases({
		Disease.DENGUE })
	DENV_4,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_1,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_2,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_3,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_4,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_5,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_5_27,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_8,
	@Diseases({
		Disease.YERSINIOSIS })
	YERSINIOSIS_9,
	@Diseases({
		Disease.MUMPS })
	MUMPV_A,
	@Diseases({
		Disease.MUMPS })
	MUMPV_B,
	@Diseases({
		Disease.MUMPS })
	MUMPV_C,
	@Diseases({
		Disease.MUMPS })
	MUMPV_D,
	@Diseases({
		Disease.MUMPS })
	MUMPV_F,
	@Diseases({
		Disease.MUMPS })
	MUMPV_G,
	@Diseases({
		Disease.MUMPS })
	MUMPV_H,
	@Diseases({
		Disease.MUMPS })
	MUMPV_I,
	@Diseases({
		Disease.MUMPS })
	MUMPV_J,
	@Diseases({
		Disease.MUMPS })
	MUMPV_K,
	@Diseases({
		Disease.MUMPS })
	MUMPV_L,
	@Diseases({
		Disease.MUMPS })
	MUMPV_N,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1A,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1B,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1C,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1D,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1E,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1F,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1G,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1H,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1I,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_1J,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_2A,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_2B,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_2C,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_NA,
	@Diseases({
		Disease.RUBELLA,
		Disease.CONGENITAL_RUBELLA })
	RUBV_UNK,
	UNKNOWN,
	OTHER;

	// if a serotype is not in the list (existing serotypes) -> will be displayed with OTHER along with its value in the serotypetext.
	public static Serotype fromString(String serotype) {
		if (StringUtils.isBlank(serotype)) {
			return null;
		}
		String serotypeEnumVal = StringUtils.trim(serotype).toUpperCase(Locale.ROOT).replaceAll("[-_\\s]+", "_");

		return Stream.of(Serotype.values()).noneMatch(s -> s.name().equals(serotypeEnumVal)) ? OTHER : Serotype.valueOf(serotypeEnumVal);
	}

	@Override
	public String toString() {
		return I18nProperties.getEnumCaption(this);
	}
}
