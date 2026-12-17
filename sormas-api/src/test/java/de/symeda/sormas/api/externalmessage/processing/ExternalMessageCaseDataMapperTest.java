package de.symeda.sormas.api.externalmessage.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.AbstractUnitTest;
import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageCaseDataDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.bundle.ExternalMessageSampleBundleDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.person.PersonDto;

class ExternalMessageCaseDataMapperTest extends AbstractUnitTest {

	@Test
	void preparesNewRecordsWithFieldsOutsideTheFlatFormat() {
		// PREPARE
		PersonDto sourcePerson = PersonDto.build();
		sourcePerson.setBirthName("Birth name");
		CaseDataDto sourceCase = CaseDataDto.build(sourcePerson.toReference(), Disease.TUBERCULOSIS);
		sourceCase.setClassificationComment("Reported classification");
		sourceCase.getHospitalization().setDescription("Reported hospitalization");
		ExternalMessageCaseDataDto source = new ExternalMessageCaseDataDto();
		source.setPerson(sourcePerson);
		source.setCaseData(sourceCase);

		// EXECUTE
		PersonDto person = ExternalMessageCaseDataMapper.buildPerson(source);
		CaseDataDto caze = ExternalMessageCaseDataMapper.buildCase(source, person);

		// CHECK
		assertNotEquals(sourcePerson.getUuid(), person.getUuid());
		assertEquals(sourcePerson.getBirthName(), person.getBirthName());
		assertEquals(person.toReference(), caze.getPerson());
		assertNotEquals(sourceCase.getUuid(), caze.getUuid());
		assertEquals(sourceCase.getClassificationComment(), caze.getClassificationComment());
		assertEquals(sourceCase.getHospitalization().getDescription(), caze.getHospitalization().getDescription());
		assertNotSame(sourceCase.getHospitalization(), caze.getHospitalization());
		assertNotEquals(sourceCase.getHospitalization().getUuid(), caze.getHospitalization().getUuid());
	}

	@Test
	void usesSampleReportsFromTheSelectedFormat() {
		// PREPARE
		ExternalMessageDto flatMessage = ExternalMessageDto.build();
		SampleReportDto flatReport = SampleReportDto.build();
		flatMessage.addSampleReport(flatReport);
		ExternalMessageDto nestedMessage = ExternalMessageDto.build();
		ExternalMessageCaseDataDto caseData = new ExternalMessageCaseDataDto();
		SampleReportDto nestedReport = SampleReportDto.build();
		ExternalMessageSampleBundleDto bundle = new ExternalMessageSampleBundleDto();
		bundle.setSampleReport(nestedReport);
		caseData.setSampleBundles(List.of(bundle));
		nestedMessage.setExternalMessageCaseData(caseData);

		// EXECUTE
		List<SampleReportDto> flatReports = flatMessage.getSampleReportsNullSafe();
		List<SampleReportDto> nestedReports = nestedMessage.getSampleReportsNullSafe();

		// CHECK
		assertSame(flatReport, flatReports.get(0));
		assertSame(nestedReport, nestedReports.get(0));
	}
}
