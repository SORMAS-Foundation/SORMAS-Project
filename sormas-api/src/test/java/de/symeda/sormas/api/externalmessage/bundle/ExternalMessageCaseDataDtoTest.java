package de.symeda.sormas.api.externalmessage.bundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.AbstractUnitTest;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.TestReportDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.user.UserReferenceDto;
import de.symeda.sormas.api.utils.DataHelper;

class ExternalMessageCaseDataDtoTest extends AbstractUnitTest {

	private final ExternalMessageCaseDataDto victim = new ExternalMessageCaseDataDto();

	@Test
	void linksReportsAndTestsWithoutDuplicatingReports() {
		// PREPARE
		CaseDataDto caze = new CaseDataDto();
		caze.setUuid(DataHelper.createUuid());
		caze.setReportingUser(new UserReferenceDto(DataHelper.createUuid()));
		victim.setCaseData(caze);
		victim.setPerson(PersonDto.build());
		ExternalMessageDto message = ExternalMessageDto.build();
		message.setExternalMessageCaseData(victim);
		ExternalMessageSampleBundleDto bundle = new ExternalMessageSampleBundleDto();
		SampleReportDto report = SampleReportDto.build();
		TestReportDto testReport = TestReportDto.build();
		report.setTestReports(List.of(testReport));
		bundle.setSampleReport(report);
		SampleDto sample = new SampleDto();
		sample.setUuid(DataHelper.createUuid());
		bundle.setSample(sample);
		PathogenTestDto test = new PathogenTestDto();
		bundle.setPathogenTests(List.of(test));
		victim.setSampleBundles(List.of(bundle));

		// EXECUTE
		victim.link();
		victim.link();

		// CHECK
		assertEquals(victim.getPerson().toReference(), caze.getPerson());
		assertEquals(List.of(report), message.getSampleReports());
		assertEquals(List.of(bundle), victim.getSampleBundles());
		assertNull(report.getLabMessage());
		assertEquals(report.toReference(), testReport.getSampleReport());
		assertEquals(caze.toReference(), sample.getAssociatedCase());
		assertEquals(caze.getReportingUser(), sample.getReportingUser());
		assertEquals(sample.toReference(), report.getSample());
		assertEquals(sample.toReference(), test.getSample());
	}

	@Test
	void rejectsMissingPathogenTest() {
		// PREPARE
		victim.setCaseData(new CaseDataDto());
		victim.setPerson(PersonDto.build());
		ExternalMessageSampleBundleDto bundle = new ExternalMessageSampleBundleDto();
		bundle.setSample(new SampleDto());
		SampleReportDto report = SampleReportDto.build();
		report.addTestReport(TestReportDto.build());
		bundle.setSampleReport(report);
		victim.setSampleBundles(List.of(bundle));

		// EXECUTE
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class, victim::link);

		// CHECK
		assertEquals("Each test report requires one pathogen test", error.getMessage());
	}
}
