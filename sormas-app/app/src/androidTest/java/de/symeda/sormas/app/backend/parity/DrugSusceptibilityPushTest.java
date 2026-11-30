package de.symeda.sormas.app.backend.parity;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.runner.AndroidJUnit4;

import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.app.TestHelper;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.sample.PathogenTest;
import de.symeda.sormas.app.backend.sample.PathogenTestDao;
import de.symeda.sormas.app.backend.sample.PathogenTestDtoHelper;

@RunWith(AndroidJUnit4.class)
public class DrugSusceptibilityPushTest {

	private final PathogenTestDtoHelper helper = new PathogenTestDtoHelper();
	private PathogenTestDao dao;
	private PathogenTest stored;
	private String gridUuid;

	@Before
	public void pullATestWithAGrid() throws Exception {
		TestHelper.initTestEnvironment(false);
		ParityValues values = new ParityValues(ParityFixtures.createReferencedRows());
		PathogenTestDto test = ParityValues.newDto(PathogenTestDto.class);
		values.fill(test);
		DrugSusceptibilityDto grid = ParityValues.newDto(DrugSusceptibilityDto.class);
		values.fill(grid);
		test.setDrugSusceptibility(grid);
		gridUuid = grid.getUuid();

		dao = DatabaseHelper.getSampleTestDao();
		helper.handlePulledList(dao, Collections.singletonList(test));
		stored = dao.queryUuid(test.getUuid());
		assertNotNull(stored.getDrugSusceptibility());
	}

	@Test
	public void unchangedPulledGridIsPushedAsNull() {
		assertNull(helper.adoToDto(stored).getDrugSusceptibility());
	}

	@Test
	public void locallyChangedGridIsPushedWithItsUuid() throws Exception {
		stored.getDrugSusceptibility().setAmikacinMic("changed-locally");
		dao.saveAndSnapshot(stored);

		DrugSusceptibilityDto pushed = helper.adoToDto(dao.queryUuid(stored.getUuid())).getDrugSusceptibility();
		assertNotNull(pushed);
		assertEquals(gridUuid, pushed.getUuid());
		assertEquals("changed-locally", pushed.getAmikacinMic());
	}
}
