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

package de.symeda.sormas.ui.docgeneration;

import static java.util.Objects.nonNull;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.function.Function;

import javax.annotation.Nullable;

import org.slf4j.LoggerFactory;

import com.vaadin.server.Page;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Notification;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateDto;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateException;
import de.symeda.sormas.api.docgeneneration.DocumentTemplateReferenceDto;
import de.symeda.sormas.api.docgeneneration.DocumentVariables;
import de.symeda.sormas.api.docgeneneration.DocumentWorkflow;
import de.symeda.sormas.api.docgeneneration.QuarantineOrderDocumentOptionsDto;
import de.symeda.sormas.api.docgeneneration.RootEntityType;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.feature.FeatureTypeProperty;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestReferenceDto;
import de.symeda.sormas.api.sample.SampleCriteria;
import de.symeda.sormas.api.sample.SampleIndexDto;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.utils.SortProperty;
import de.symeda.sormas.api.vaccination.VaccinationCriteria;
import de.symeda.sormas.api.vaccination.VaccinationListEntryDto;
import de.symeda.sormas.api.vaccination.VaccinationReferenceDto;
import de.symeda.sormas.ui.document.DocumentListComponent;
import de.symeda.sormas.ui.utils.CssStyles;

public class QuarantineOrderLayout extends AbstractDocgenerationLayout {

	private static final long serialVersionUID = 8188715887512127569L;

	private final DocumentWorkflow workflow;
	private final DocumentStreamSupplier documentStreamSupplier;

	private ComboBox<SampleIndexDto> sampleSelector;
	private ComboBox<PathogenTestDto> pathogenTestSelector;
	private ComboBox<VaccinationListEntryDto> vaccinationSelector;
	private DocumentListComponent documentListComponent;

	/**
	 * @param documentListComponent
	 *            the document list of the record's page, reloaded after a document was created; null when the page has none
	 *            (bulk action, documents feature switched off, or the user may not view documents)
	 * @param severalRecords
	 *            whether the window creates documents for several records (bulk action). It decides the text of the upload
	 *            checkbox: "to this entity" for one record, "to the selected entities" for several. It is not derived from
	 *            the sample criteria and the document list, which are also missing for a single record without them
	 */
	public QuarantineOrderLayout(
		DocumentWorkflow workflow,
		Disease defaultDisease,
		@Nullable SampleCriteria sampleCriteria,
		@Nullable VaccinationCriteria vaccinationCriteria,
		DocumentListComponent documentListComponent,
		DocumentStreamSupplier documentStreamSupplier,
		Function<DocumentTemplateDto, String> fileNameFunction,
		boolean severalRecords) {
		super(defaultDisease, I18nProperties.getCaption(Captions.DocumentTemplate_QuarantineOrder), fileNameFunction, severalRecords, false);
		this.workflow = workflow;
		this.documentStreamSupplier = documentStreamSupplier;

		this.documentListComponent = documentListComponent;

		init();

		if (sampleCriteria != null) {
			createSampleSelector(sampleCriteria);
		}

		if (vaccinationCriteria != null
			&& FacadeProvider.getFeatureConfigurationFacade().isPropertyValueTrue(FeatureType.IMMUNIZATION_MANAGEMENT, FeatureTypeProperty.REDUCED)) {
			createVaccinationSelector(vaccinationCriteria);
		}
	}

	/**
	 * Creates the template part of the bulk email form: no buttons, because the email form sends the documents itself.
	 * When the upload checkbox is offered (see {@link AbstractDocgenerationLayout#checkBoxUploadGeneratedDoc}) it is
	 * ticked, so by default the generated documents are also uploaded to the records. Without the checkbox (documents
	 * feature switched off, or no right to upload documents) the documents are only attached to the emails.
	 * <p>
	 * Example: documents feature off → the form opens without the checkbox and
	 * {@code getFieldValues().getShouldUploadGeneratedDoc()} is {@code false}; documents feature on and right to upload
	 * documents → the checkbox is shown ticked and the value is {@code true}.
	 */
	public QuarantineOrderLayout(DocumentWorkflow workflow) {
		super(null, I18nProperties.getCaption(Captions.DocumentTemplate_QuarantineOrder), null, true, true);

		this.workflow = workflow;
		this.documentStreamSupplier = null;
		init();
		if (buttonBar != null) {
			buttonBar.setVisible(false);
		}

		if (checkBoxUploadGeneratedDoc != null) {
			checkBoxUploadGeneratedDoc.setValue(true);
			checkBoxUploadGeneratedDoc.setStyleName(CssStyles.VSPACE_3);
		}
	}

	protected void createSampleSelector(SampleCriteria sampleCriteria) {
		List<SampleIndexDto> samples = FacadeProvider.getSampleFacade()
			.getIndexList(sampleCriteria, 0, 20, Collections.singletonList(new SortProperty("sampleDateTime", false)));

		pathogenTestSelector = new ComboBox<>(I18nProperties.getCaption(Captions.PathogenTest));
		pathogenTestSelector.setWidth(100F, Unit.PERCENTAGE);
		pathogenTestSelector.setItemCaptionGenerator(e -> e.buildCaption());
		pathogenTestSelector.setEnabled(false);
		pathogenTestSelector.setItemCaptionGenerator(item -> item.buildCaption());

		sampleSelector = new ComboBox<>(I18nProperties.getCaption(Captions.Sample));
		sampleSelector.setItemCaptionGenerator(item -> item.buildCaption());
		sampleSelector.setWidth(100F, Unit.PERCENTAGE);
		sampleSelector.setItemCaptionGenerator(e -> e.getCaption());
		sampleSelector.setItems(samples);
		sampleSelector.setEnabled(!samples.isEmpty());
		sampleSelector.addValueChangeListener(e -> {
			pathogenTestSelector.clear();
			if (e != null && e.getValue() != null) {
				List<PathogenTestDto> pathogenTests = FacadeProvider.getPathogenTestFacade().getAllBySample(e.getValue().toReference());
				pathogenTestSelector.setItems(pathogenTests);
				pathogenTestSelector.setEnabled(!pathogenTests.isEmpty());
				if (pathogenTests.size() == 1) {
					pathogenTestSelector.setSelectedItem(pathogenTests.get(0));
				}
			} else {
				pathogenTestSelector.setEnabled(false);
			}
		});
		if (samples.size() == 1) {
			sampleSelector.setSelectedItem(samples.get(0));
		}

		additionalParametersComponent.addComponent(sampleSelector);
		additionalParametersComponent.addComponent(pathogenTestSelector);
	}

	protected void createVaccinationSelector(VaccinationCriteria vaccinationCriteria) {
		List<VaccinationListEntryDto> vaccinations = FacadeProvider.getVaccinationFacade()
			.getEntriesList(vaccinationCriteria, 0, 20, Collections.singletonList(new SortProperty("vaccinationDate", false)));

		vaccinationSelector = new ComboBox<>(I18nProperties.getCaption(Captions.Vaccination));
		vaccinationSelector.setWidth(100F, Unit.PERCENTAGE);
		vaccinationSelector.setItemCaptionGenerator(e -> e.getCaption());
		vaccinationSelector.setItems(vaccinations);
		vaccinationSelector.setEnabled(!vaccinations.isEmpty());

		if (vaccinations.size() == 1) {
			vaccinationSelector.setSelectedItem(vaccinations.get(0));
		}

		additionalParametersComponent.addComponent(vaccinationSelector);
	}

	@Override
	protected List<DocumentTemplateDto> getAvailableTemplates(Disease disease) {
		try {
			return FacadeProvider.getQuarantineOrderFacade().getAvailableTemplates(workflow, disease);
		} catch (Exception e) {
			new Notification(I18nProperties.getString(Strings.errorProcessingTemplate), e.getMessage(), Notification.Type.ERROR_MESSAGE)
				.show(Page.getCurrent());
			return Collections.emptyList();
		}
	}

	@Override
	protected DocumentVariables getDocumentVariables(DocumentTemplateReferenceDto templateReference) throws DocumentTemplateException {
		return FacadeProvider.getQuarantineOrderFacade().getDocumentVariables(templateReference);
	}

	@Override
	protected StreamResource createStreamResource(DocumentTemplateDto template, String filename) {
		return new StreamResource((StreamSource) () -> {
			SampleReferenceDto sampleReference =
				sampleSelector != null && sampleSelector.getValue() != null ? sampleSelector.getValue().toReference() : null;
			PathogenTestReferenceDto pathogenTestReference =
				pathogenTestSelector != null && pathogenTestSelector.getValue() != null ? pathogenTestSelector.getValue().toReference() : null;

			VaccinationReferenceDto vaccinationReference =
				vaccinationSelector != null && vaccinationSelector.getValue() != null ? vaccinationSelector.getValue().toReference() : null;

			try {
				InputStream stream = documentStreamSupplier.getStream(
					template,
					sampleReference,
					pathogenTestReference,
					vaccinationReference,
					readAdditionalVariables(),
					shouldUploadGeneratedDocument());

				new Notification(
					I18nProperties.getString(Strings.headingDocumentCreated),
					I18nProperties.getString(Strings.messageQuarantineOrderDocumentCreated),
					Notification.Type.TRAY_NOTIFICATION,
					false).show(Page.getCurrent());

				if (nonNull(documentListComponent)) {
					documentListComponent.reload();
				}

				return stream;
			} catch (DocumentTemplateException e) {
				LoggerFactory.getLogger(getClass()).error("Error while reading document variables.", e);
				new Notification(I18nProperties.getString(Strings.errorProcessingTemplate), e.getMessage(), Notification.Type.ERROR_MESSAGE)
					.show(Page.getCurrent());
				return null;
			}
		}, filename);
	}

	@Override
	protected String getWindowCaption() {
		return Captions.DocumentTemplate_QuarantineOrder_create;
	}

	@Override
	protected void performTemplateUpdates() {
		if (documentVariables == null) {
			hideAdditionalParameters();
			return;
		}
		boolean showSampleSelector = documentVariables.isUsedEntity(RootEntityType.ROOT_SAMPLE.getEntityName());
		boolean showPathogenTestSelector = documentVariables.isUsedEntity(RootEntityType.ROOT_PATHOGEN_TEST.getEntityName());
		boolean showVaccinationSelector = documentVariables.isUsedEntity(RootEntityType.ROOT_VACCINATION.getEntityName());
		if (showSampleSelector || showPathogenTestSelector || showVaccinationSelector) {
			showAdditionalParameters();
			if (sampleSelector != null) {
				sampleSelector.setVisible(showSampleSelector);
			}
			if (pathogenTestSelector != null) {
				pathogenTestSelector.setVisible(showPathogenTestSelector);
			}
			if (vaccinationSelector != null) {
				vaccinationSelector.setVisible(showVaccinationSelector);
			}
		} else {
			hideAdditionalParameters();
		}
	}

	public QuarantineOrderDocumentOptionsDto getFieldValues() {
		QuarantineOrderDocumentOptionsDto options = new QuarantineOrderDocumentOptionsDto();
		options.setDocumentWorkflow(workflow);
		options.setExtraProperties(readAdditionalVariables());
		if (sampleSelector != null) {
			options.setSample(new SampleReferenceDto(sampleSelector.getValue().getUuid()));
		}
		if (pathogenTestSelector != null) {
			options.setPathogenTest(new PathogenTestReferenceDto(pathogenTestSelector.getValue().getUuid()));
		}
		if (templateSelector != null && templateSelector.getValue() != null) {
			options.setTemplate(templateSelector.getValue().toReference());
		}
		options.setShouldUploadGeneratedDoc(shouldUploadGeneratedDocument());

		if (vaccinationSelector != null) {
			options.setVaccinationReference(
				new VaccinationReferenceDto(vaccinationSelector.getValue().getUuid(), vaccinationSelector.getValue().getCaption()));
		}

		return options;
	}

	public interface DocumentStreamSupplier {

		InputStream getStream(
			DocumentTemplateDto template,
			SampleReferenceDto sample,
			PathogenTestReferenceDto pathogenTest,
			VaccinationReferenceDto vaccinationReference,
			Properties extraProperties,
			Boolean shouldUploadGeneratedDoc)
			throws DocumentTemplateException;
	}
}
