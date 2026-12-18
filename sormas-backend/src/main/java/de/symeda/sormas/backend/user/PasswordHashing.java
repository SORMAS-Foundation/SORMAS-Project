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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;

import de.symeda.sormas.api.utils.PasswordHelper;

/**
 * Hashes and verifies passwords for the SORMAS authentication provider.
 * 
 * <p>
 * New hashes use Argon2id with OWASP-recommended parameters and are stored in PHC string format:
 * {@code $argon2id$v=19$m=19456,t=2,p=1$<salt>$<hash>}
 * 
 * <p>
 * Legacy hashes as hex see {@link PasswordHelper#encodePassword(String, String)}: {@code sha256(password + seed)}
 * 
 * <p>
 * Legacy hashes are still verified so existing users can log in. {@link #needsRehash(String)} indicates when a stored hash should be
 * replaced after a successful login.
 * 
 */
public final class PasswordHashing {

	static final int MEMORY_KB = 19456;
	static final int ITERATIONS = 2;
	static final int PARALLELISM = 1;
	static final int HASH_LENGTH = 32;
	static final int SALT_LENGTH = 16;

	private static final String ARGON2ID_PREFIX = "$argon2id$";
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordHashing() {
		// Hide Utility Class Constructor
	}

	/**
	 * @return a new Argon2id hash of the password, in PHC string format
	 */
	public static String hash(String password) {

		byte[] salt = new byte[SALT_LENGTH];
		RANDOM.nextBytes(salt);
		byte[] hash = argon2id(password, Argon2Parameters.ARGON2_VERSION_13, MEMORY_KB, ITERATIONS, PARALLELISM, salt, HASH_LENGTH);
		return new Argon2Hash(Argon2Parameters.ARGON2_VERSION_13, MEMORY_KB, ITERATIONS, PARALLELISM, salt, hash).toString();
	}

	/**
	 * @param storedHash
	 *            an Argon2id hash in PHC string format or a legacy SHA-256 hash
	 * @param legacySeed
	 *            the seed of a legacy hash; ignored for Argon2id hashes
	 * @return whether the password matches the stored hash
	 */
	public static boolean verify(String password, String storedHash, String legacySeed) {

		if (password == null || storedHash == null) {
			return false;
		}

		if (isArgon2id(storedHash)) {
			Argon2Hash expected = Argon2Hash.parse(storedHash);
			if (expected == null) {
				return false;
			}
			byte[] actual = argon2id(
				password,
				expected.getVersion(),
				expected.getMemoryKb(),
				expected.getIterations(),
				expected.getParallelism(),
				expected.getSalt(),
				expected.getHash().length);
			return MessageDigest.isEqual(actual, expected.getHash());
		}

		if (legacySeed == null) {
			return false;
		}
		return MessageDigest.isEqual(
			PasswordHelper.encodePassword(password, legacySeed).getBytes(StandardCharsets.UTF_8),
			storedHash.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * @return whether the stored hash is not an Argon2id hash with the current parameters and should be replaced
	 */
	public static boolean needsRehash(String storedHash) {

		Argon2Hash hash = isArgon2id(storedHash) ? Argon2Hash.parse(storedHash) : null;
		return hash == null
			|| hash.getVersion() != Argon2Parameters.ARGON2_VERSION_13
			|| hash.getMemoryKb() != MEMORY_KB
			|| hash.getIterations() != ITERATIONS
			|| hash.getParallelism() != PARALLELISM
			|| hash.getHash().length != HASH_LENGTH;
	}

	public static boolean isArgon2id(String storedHash) {
		return storedHash != null && storedHash.startsWith(ARGON2ID_PREFIX);
	}

	private static byte[] argon2id(String password, int version, int memoryKb, int iterations, int parallelism, byte[] salt, int hashLength) {

		Argon2BytesGenerator generator = new Argon2BytesGenerator();
		generator.init(
			new Argon2Parameters.Builder(Argon2Parameters.ARGON2_id).withVersion(version)
				.withMemoryAsKB(memoryKb)
				.withIterations(iterations)
				.withParallelism(parallelism)
				.withSalt(salt)
				.build());
		byte[] hash = new byte[hashLength];
		generator.generateBytes(password.getBytes(StandardCharsets.UTF_8), hash);
		return hash;
	}

	/**
	 * An Argon2id hash with its parameters, as stored in PHC string format.
	 */
	public static final class Argon2Hash {

		private static final Base64.Encoder ENCODER = Base64.getEncoder().withoutPadding();
		private static final Base64.Decoder DECODER = Base64.getDecoder();

		private final int version;
		private final int memoryKb;
		private final int iterations;
		private final int parallelism;
		private final byte[] salt;
		private final byte[] hash;

		private Argon2Hash(int version, int memoryKb, int iterations, int parallelism, byte[] salt, byte[] hash) {
			this.version = version;
			this.memoryKb = memoryKb;
			this.iterations = iterations;
			this.parallelism = parallelism;
			this.salt = salt;
			this.hash = hash;
		}

		/**
		 * @return the parsed hash, or {@code null} if the value is not a valid Argon2id hash in PHC string format
		 */
		public static Argon2Hash parse(String value) {

			if (!isArgon2id(value)) {
				return null;
			}
			// "", "argon2id", "v=19", "m=19456,t=2,p=1", salt, hash
			String[] parts = value.split("\\$");
			if (parts.length != 6 || !parts[2].startsWith("v=")) {
				return null;
			}
			String[] params = parts[3].split(",");
			if (params.length != 3 || !params[0].startsWith("m=") || !params[1].startsWith("t=") || !params[2].startsWith("p=")) {
				return null;
			}
			try {
				return new Argon2Hash(
					Integer.parseInt(parts[2].substring(2)),
					Integer.parseInt(params[0].substring(2)),
					Integer.parseInt(params[1].substring(2)),
					Integer.parseInt(params[2].substring(2)),
					DECODER.decode(parts[4]),
					DECODER.decode(parts[5]));
			} catch (IllegalArgumentException e) {
				return null;
			}
		}

		public int getVersion() {
			return version;
		}

		public int getMemoryKb() {
			return memoryKb;
		}

		public int getIterations() {
			return iterations;
		}

		public int getParallelism() {
			return parallelism;
		}

		public byte[] getSalt() {
			return salt.clone();
		}

		public byte[] getHash() {
			return hash.clone();
		}

		@Override
		public String toString() {
			return ARGON2ID_PREFIX + "v=" + version + "$m=" + memoryKb + ",t=" + iterations + ",p=" + parallelism + "$" + ENCODER.encodeToString(salt)
				+ "$" + ENCODER.encodeToString(hash);
		}
	}
}
