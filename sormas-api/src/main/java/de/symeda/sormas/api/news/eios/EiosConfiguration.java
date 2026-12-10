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

package de.symeda.sormas.api.news.eios;

/**
 * Keys of the EIOS settings in system configuration (category {@link #CATEGORY_NAME}).
 */
public final class EiosConfiguration {

	public static final String CATEGORY_NAME = "EIOS";

	/** Base URL of the EIOS API; request paths such as Items/matching-board/{boardId} are appended to it. */
	public static final String URL = "EIOS_URL";
	/** Token URL of the OpenID Connect provider that issues EIOS access tokens. */
	public static final String OIDC_URL = "EIOS_OIDC_URL";
	public static final String CLIENT_ID = "EIOS_CLIENT_ID";
	public static final String CLIENT_SECRET = "EIOS_CLIENT_SECRET";
	public static final String SCOPE = "EIOS_SCOPE";
	/** Comma-separated ids of the EIOS boards news are fetched from, e.g. 133,23432,234 */
	public static final String BOARD_IDS = "EIOS_BOARD_IDS";

	private EiosConfiguration() {
	}
}
