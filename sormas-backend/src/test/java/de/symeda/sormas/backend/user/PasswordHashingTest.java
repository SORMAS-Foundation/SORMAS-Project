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

package de.symeda.sormas.backend.user;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.utils.FieldConstraints;
import de.symeda.sormas.api.utils.PasswordHelper;

public class PasswordHashingTest {

	private static final String PASSWORD = "Pässword-12345";

	@Test
	public void testHashFormat() {

		String hash = PasswordHashing.hash(PASSWORD);

		assertThat(hash, matchesPattern("\\$argon2id\\$v=19\\$m=19456,t=2,p=1\\$[A-Za-z0-9+/]{22}\\$[A-Za-z0-9+/]{43}"));
		assertThat(hash.length(), lessThanOrEqualTo(FieldConstraints.CHARACTER_LIMIT_DEFAULT));
		assertThat(PasswordHashing.hash(PASSWORD), not(hash));
	}

	@Test
	public void testVerifyArgon2id() {

		String hash = PasswordHashing.hash(PASSWORD);

		assertTrue(PasswordHashing.verify(PASSWORD, hash, null));
		assertTrue(PasswordHashing.verify(PASSWORD, hash, "ignored"));
		assertFalse(PasswordHashing.verify(PASSWORD + "x", hash, null));
		assertFalse(PasswordHashing.verify("", hash, null));
		assertFalse(PasswordHashing.verify(null, hash, null));
	}

	@Test
	public void testVerifyLegacy() {

		String seed = PasswordHelper.createPass(16);
		String legacyHash = PasswordHelper.encodePassword(PASSWORD, seed);

		assertTrue(PasswordHashing.verify(PASSWORD, legacyHash, seed));
		assertFalse(PasswordHashing.verify(PASSWORD + "x", legacyHash, seed));
		assertFalse(PasswordHashing.verify(PASSWORD, legacyHash, null));
		assertFalse(PasswordHashing.verify(PASSWORD, null, seed));
	}

	@Test
	public void testVerifyMalformedArgon2id() {

		assertFalse(PasswordHashing.verify(PASSWORD, "$argon2id$v=19$m=19456,t=2,p=1$salt", null));
		assertFalse(PasswordHashing.verify(PASSWORD, "$argon2id$v=19$m=abc,t=2,p=1$c2FsdHNhbHRzYWx0c2FsdA$aGFzaA", null));
		assertFalse(PasswordHashing.verify(PASSWORD, "$argon2id$v=19$m=19456,t=2,p=1$!!!$aGFzaA", null));
	}

	@Test
	public void testNeedsRehash() {

		String seed = PasswordHelper.createPass(16);

		assertFalse(PasswordHashing.needsRehash(PasswordHashing.hash(PASSWORD)));
		assertTrue(PasswordHashing.needsRehash(PasswordHelper.encodePassword(PASSWORD, seed)));
		assertTrue(PasswordHashing.needsRehash(null));

	}

	@Test
	public void testVerifyUsesStoredParameters() {

		// a hash with other parameters, e.g. created before the parameters were changed, must still verify
		byte[] salt = new byte[16];
		Argon2BytesGenerator generator = new Argon2BytesGenerator();
		generator.init(
			new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id).withVersion(Argon2Parameters.ARGON2_VERSION_13)
				.withMemoryAsKB(7168)
				.withIterations(5)
				.withParallelism(1)
				.withSalt(salt)
				.build());
		byte[] hash = new byte[32];
		generator.generateBytes(PASSWORD.getBytes(StandardCharsets.UTF_8), hash);
		Base64.Encoder encoder = Base64.getEncoder().withoutPadding();
		String storedHash = "$argon2id$v=19$m=7168,t=5,p=1$" + encoder.encodeToString(salt) + "$" + encoder.encodeToString(hash);

		assertTrue(PasswordHashing.verify(PASSWORD, storedHash, null));
		assertFalse(PasswordHashing.verify(PASSWORD + "x", storedHash, null));
		assertTrue(PasswordHashing.needsRehash(storedHash));
	}

	@Test
	public void testParse() {

		String hash = PasswordHashing.hash(PASSWORD);
		PasswordHashing.Argon2Hash parsed = PasswordHashing.Argon2Hash.parse(hash);

		assertNotNull(parsed);
		assertEquals(0x13, parsed.getVersion());
		assertEquals(PasswordHashing.MEMORY_KB, parsed.getMemoryKb());
		assertEquals(PasswordHashing.ITERATIONS, parsed.getIterations());
		assertEquals(PasswordHashing.PARALLELISM, parsed.getParallelism());
		assertEquals(PasswordHashing.SALT_LENGTH, parsed.getSalt().length);
		assertEquals(PasswordHashing.HASH_LENGTH, parsed.getHash().length);
		assertEquals(hash, parsed.toString());

		byte[] salt = parsed.getSalt();
		salt[0]++;
		assertArrayEquals(PasswordHashing.Argon2Hash.parse(hash).getSalt(), parsed.getSalt());

		assertNull(PasswordHashing.Argon2Hash.parse(PasswordHelper.encodePassword(PASSWORD, "seed")));
		assertNull(PasswordHashing.Argon2Hash.parse("$argon2i$v=19$m=19456,t=2,p=1$c2FsdA$aGFzaA"));
		assertNull(PasswordHashing.Argon2Hash.parse(null));
	}
}
