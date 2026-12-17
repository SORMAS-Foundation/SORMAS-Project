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
 * Keys of the EIOS settings in system configuration (category {@link #CATEGORY_NAME}). They are named after the terms
 * in WHO's document "EIOS Portal: Web API connection for external applications", with the prefix EIOS_, so that
 * each value can be copied from the document into the setting of the same name.
 */
public final class EiosConfiguration {

	public static final String CATEGORY_NAME = "EIOS";

	/** Base URL of the EIOS API; request paths such as Items/matching-board/{boardId} are appended to it. */
	public static final String URL = "EIOS_URL";
	/** WHO_TENANT_ID: WHO's Azure AD tenant, the same for every application; the token URL is built from it. */
	public static final String WHO_TENANT_ID = "EIOS_WHO_TENANT_ID";
	/** CONSUMER_CLIENT_ID: the client ID WHO issues to the application. */
	public static final String CONSUMER_CLIENT_ID = "EIOS_CONSUMER_CLIENT_ID";
	/** CONSUMER_SECRET: the secret issued with the client ID. */
	public static final String CONSUMER_SECRET = "EIOS_CONSUMER_SECRET";
	/** EIOS_CLIENT_ID_SCOPE: the scope of the EIOS environment (UAT or PROD) the credentials were issued for. */
	public static final String CLIENT_ID_SCOPE = "EIOS_CLIENT_ID_SCOPE";
	/** Comma-separated ids of the EIOS boards news are fetched from, e.g. 133,23432,234 */
	public static final String BOARD_IDS = "EIOS_BOARD_IDS";

	private EiosConfiguration() {
	}
}
