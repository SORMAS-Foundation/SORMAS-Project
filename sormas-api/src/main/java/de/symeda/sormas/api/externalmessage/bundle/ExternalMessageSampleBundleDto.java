package de.symeda.sormas.api.externalmessage.bundle;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.TestReportDto;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.user.UserReferenceDto;

/**
 * Simplifies relationships among DTOs related to PathogenTests.
 * Meant to be used to set data from external messages.
 */
public class ExternalMessageSampleBundleDto implements Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull
	@Valid
	private SampleReportDto sampleReport;

	@NotNull
	@Valid
	private SampleDto sample;

	@NotNull
	@Valid
	private List<PathogenTestDto> pathogenTests = new ArrayList<>();

	public void link(CaseReferenceDto caseRef, UserReferenceDto reportingUser) {
		Objects.requireNonNull(sample, "sample");
		Objects.requireNonNull(sampleReport, "sampleReport");
		List<TestReportDto> reports = sampleReport.getTestReports();
		if (reports == null || pathogenTests == null || reports.size() != pathogenTests.size()) {
			throw new IllegalArgumentException("Each test report requires one pathogen test");
		}

		for (TestReportDto report : reports) {
			report.setSampleReport(sampleReport.toReference());
		}

		sample.setAssociatedCase(caseRef);
		if (sample.getReportingUser() == null) {
			sample.setReportingUser(reportingUser);
		}
		SampleReferenceDto sampleRef = sample.toReference();
		sampleReport.setSample(sampleRef);
		for (PathogenTestDto test : pathogenTests) {
			test.setSample(sampleRef);
		}
	}

	public SampleReportDto getSampleReport() {
		return sampleReport;
	}

	public void setSampleReport(SampleReportDto sampleReport) {
		this.sampleReport = sampleReport;
	}

	public SampleDto getSample() {
		return sample;
	}

	public void setSample(SampleDto sample) {
		this.sample = sample;
	}

	public List<PathogenTestDto> getPathogenTests() {
		return pathogenTests;
	}

	public void setPathogenTests(List<PathogenTestDto> pathogenTests) {
		this.pathogenTests = pathogenTests;
	}
}
