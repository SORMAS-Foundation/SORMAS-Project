package de.symeda.sormas.api.externalmessage;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import de.symeda.sormas.api.audit.AuditedClass;
import de.symeda.sormas.api.caze.CaseDataDto;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.person.notifier.NotifierDto;
import de.symeda.sormas.api.task.TaskDto;
import de.symeda.sormas.api.therapy.TreatmentDto;
import de.symeda.sormas.api.utils.DependingOnFeatureType;

/**
 * Nested External Message data that allows the producer (adapter) to publish all the data it requires.
 */
@Valid
@DependingOnFeatureType(featureType = FeatureType.EXTERNAL_MESSAGES)
@AuditedClass
public class ExternalMessageCaseDataDto implements Serializable {

	private static final long serialVersionUID = 1L;

	@NotNull
	@Valid
	private CaseDataDto caseData;

	/**
	 */
	@Valid
	private List<SampleReportDto> sampleReports;

	@NotNull
	@Valid
	private PersonDto person;

	@Valid
	private List<TreatmentDto> treatments;

	@Valid
	private NotifierDto notifier;

	@Valid
	@Nullable
	private SurveillanceReportDto surveillanceReportDto;

	/**
	 * Create tasks that will be linked to the created / updated case.
	 */
	@JsonIgnoreProperties("contextReference")
	@Valid
	private List<TaskDto> tasks;

	/**
	 * Optional patch for a newly created case and its nested entities.
	 */
	@Valid
	private ExternalMessageCustomizableFieldsPatchRequest customizableFieldsPatchRequest;

	public PersonDto getPerson() {
		return person;
	}

	public void setPerson(PersonDto person) {
		this.person = person;
	}

	public List<SampleReportDto> getSampleReports() {
		return sampleReports;
	}

	public void setSampleReports(List<SampleReportDto> sampleReports) {
		this.sampleReports = sampleReports;
	}

	public CaseDataDto getCaseData() {
		return caseData;
	}

	public void setCaseData(CaseDataDto caseData) {
		this.caseData = caseData;
	}

	public List<TreatmentDto> getTreatments() {
		return treatments;
	}

	public void setTreatments(List<TreatmentDto> treatments) {
		this.treatments = treatments;
	}

	public NotifierDto getNotifier() {
		return notifier;
	}

	public void setNotifier(NotifierDto notifier) {
		this.notifier = notifier;
	}

	@Nullable
	public SurveillanceReportDto getSurveillanceReportDto() {
		return surveillanceReportDto;
	}

	public void setSurveillanceReportDto(@Nullable SurveillanceReportDto surveillanceReportDto) {
		this.surveillanceReportDto = surveillanceReportDto;
	}

	public List<TaskDto> getTasks() {
		return tasks;
	}

	public void setTasks(List<TaskDto> tasks) {
		this.tasks = tasks;
	}

	public ExternalMessageCustomizableFieldsPatchRequest getCustomizableFieldsPatchRequest() {
		return customizableFieldsPatchRequest;
	}

	public void setCustomizableFieldsPatchRequest(ExternalMessageCustomizableFieldsPatchRequest customizableFieldsPatchRequest) {
		this.customizableFieldsPatchRequest = customizableFieldsPatchRequest;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass())
			return false;
		ExternalMessageCaseDataDto that = (ExternalMessageCaseDataDto) o;
		return Objects.equals(caseData, that.caseData)
			&& Objects.equals(sampleReports, that.sampleReports)
			&& Objects.equals(person, that.person)
			&& Objects.equals(treatments, that.treatments)
			&& Objects.equals(notifier, that.notifier)
			&& Objects.equals(surveillanceReportDto, that.surveillanceReportDto)
			&& Objects.equals(tasks, that.tasks)
			&& Objects.equals(customizableFieldsPatchRequest, that.customizableFieldsPatchRequest);
	}

	@Override
	public int hashCode() {
		return Objects.hash(caseData, sampleReports, person, treatments, notifier, surveillanceReportDto, tasks, customizableFieldsPatchRequest);
	}
}
