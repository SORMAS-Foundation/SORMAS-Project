package de.symeda.sormas.app.backend.common;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DatabaseUpgradeStartStepTest {

	@Test
	public void upgradeStartStepIsClosed() {
		assertEquals(358, DatabaseHelper.upgradeStartStep(358));
		assertEquals(359, DatabaseHelper.upgradeStartStep(359));
		assertEquals(359, DatabaseHelper.upgradeStartStep(362));
		assertEquals(359, DatabaseHelper.upgradeStartStep(364));
		assertEquals(365, DatabaseHelper.upgradeStartStep(365));
	}
}
