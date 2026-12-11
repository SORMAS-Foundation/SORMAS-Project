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

package de.symeda.sormas.ui.externalmessage;

import static de.symeda.sormas.ui.utils.LayoutUtil.fluidRowLocs;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vaadin.server.ExternalResource;
import com.vaadin.shared.ui.ContentMode;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.ui.Component;
import com.vaadin.ui.CustomLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Link;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.VerticalLayout;

import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.caze.CaseReferenceDto;
import de.symeda.sormas.api.caze.surveillancereport.SurveillanceReportDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageDto;
import de.symeda.sormas.api.externalmessage.ExternalMessageResult;
import de.symeda.sormas.api.externalmessage.ExternalMessageType;
import de.symeda.sormas.api.externalmessage.labmessage.SampleReportDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.sample.SampleDto;
import de.symeda.sormas.api.sample.SampleReferenceDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.caze.CaseDataView;
import de.symeda.sormas.ui.utils.AbstractEditForm;
import de.symeda.sormas.ui.utils.VaadinUiUtil;

@SuppressWarnings({
	"java:S110", // suppress sonar too many parents warning
	"java:S2160" // equals not overridden; value-equality is not needed for Vaadin form components
})
public class ExternalMessageForm extends AbstractEditForm<ExternalMessageDto> {

	private static final long serialVersionUID = -3859401780981133265L;
	private static final String CASE_LINKS_LOC = "caseLinks";

	//@formatter:off
	private static final String HTML_LAYOUT =
			fluidRowLocs(ExternalMessageDto.UUID, ExternalMessageDto.MESSAGE_DATE_TIME) +
			fluidRowLocs(CASE_LINKS_LOC) +
			fluidRowLocs(ExternalMessageDto.EXTERNAL_MESSAGE_DETAILS);
	//@formatter:on

	private TabSheet detailsTabSheet;
	private Panel structuredViewPanel;
	@SuppressWarnings("java:S1450") // referenced in addFields, tab listener and setValue - cannot be local
	private Panel detailedViewPanel;
	private VerticalLayout structuredViewContainer;
	private VerticalLayout detailedViewContainer;
	private VerticalLayout caseLink;
	private boolean structuredViewLoaded;
	private boolean detailedViewLoaded;

	@SuppressWarnings("java:S1948") // Logger is effectively serializable via its name
	private final Logger logger = LoggerFactory.getLogger(getClass());

	public ExternalMessageForm() {
		super(ExternalMessageDto.class, ExternalMessageDto.I18N_PREFIX);
	}

	@Override
	protected void addFields() {
		addFields(ExternalMessageDto.UUID, ExternalMessageDto.MESSAGE_DATE_TIME);

		caseLink = new VerticalLayout();
		caseLink.setMargin(new MarginInfo(false, false, true, false));
		caseLink.setVisible(false);
		getContent().addComponent(caseLink, CASE_LINKS_LOC);

		structuredViewContainer = new VerticalLayout();
		structuredViewContainer.setMargin(false);
		structuredViewContainer.setSizeUndefined();

		structuredViewPanel = new Panel();
		structuredViewPanel.setSizeFull();
		structuredViewPanel.addStyleName("lab-message-structured-view");
		structuredViewPanel.setContent(structuredViewContainer);

		detailedViewContainer = new VerticalLayout();
		detailedViewContainer.setMargin(false);
		detailedViewContainer.setSizeUndefined();

		detailedViewPanel = new Panel();
		detailedViewPanel.setSizeFull();
		detailedViewPanel.addStyleName("lab-message-detailed-view");
		detailedViewPanel.setContent(detailedViewContainer);

		detailsTabSheet = new TabSheet();
		detailsTabSheet.setSizeFull();
		detailsTabSheet.addStyleName("lab-message-details");
		detailsTabSheet.addTab(structuredViewPanel, I18nProperties.getCaption(Captions.externalMessage_structuredView));
		detailsTabSheet.addTab(detailedViewPanel, I18nProperties.getCaption(Captions.externalMessage_detailedView));

		detailsTabSheet.addSelectedTabChangeListener(event -> {
			ExternalMessageDto msg = getValue();
			if (msg == null) {
				return;
			}
			Component selected = event.getTabSheet().getSelectedTab();
			if (selected == structuredViewPanel) {
				loadStructuredView(msg);
			} else if (selected == detailedViewPanel) {
				loadDetailedView(msg);
			}
		});

		getContent().addComponent(detailsTabSheet, ExternalMessageDto.EXTERNAL_MESSAGE_DETAILS);
	}

	@Override
	protected String createHtmlLayout() {
		return HTML_LAYOUT;
	}

	@Override
	public void setValue(ExternalMessageDto externalMessage) {
		super.setValue(externalMessage);
		getFieldGroup().setReadOnly(true);
		addLinkedCaseLinkFrom(externalMessage);
		structuredViewLoaded = false;
		detailedViewLoaded = false;
		structuredViewContainer.removeAllComponents();
		detailedViewContainer.removeAllComponents();
		loadStructuredView(externalMessage);
		detailsTabSheet.setSelectedTab(structuredViewPanel);
	}

	private void addLinkedCaseLinkFrom(ExternalMessageDto externalMessage) {
		caseLink.removeAllComponents();
		caseLink.setVisible(false);

		ExternalMessageType type = externalMessage.getType();
		if (type != ExternalMessageType.LAB_MESSAGE && type != ExternalMessageType.PHYSICIANS_REPORT) {
			return;
		}
		if (!UiUtil.getCurrentUserProvider().hasAllUserRights(UserRight.CASE_VIEW)) {
			return;
		}

		if (externalMessage.getSurveillanceReport() != null) {
			SurveillanceReportDto report = FacadeProvider.getSurveillanceReportFacade().getByUuid(externalMessage.getSurveillanceReport().getUuid());
			if (report != null && report.getCaze() != null) {
				addCaseLink(report.getCaze().getUuid());
				return;
			}
		}

		if (type == ExternalMessageType.LAB_MESSAGE
			&& externalMessage.getSampleReports() != null
			&& UiUtil.getCurrentUserProvider().hasAllUserRights(UserRight.SAMPLE_VIEW)) {
			List<String> sampleUuids = externalMessage.getSampleReports()
				.stream()
				.map(SampleReportDto::getSample)
				.filter(Objects::nonNull)
				.map(SampleReferenceDto::getUuid)
				.distinct()
				.collect(Collectors.toList());
			if (!sampleUuids.isEmpty()) {
				FacadeProvider.getSampleFacade()
					.getByUuids(sampleUuids)
					.stream()
					.map(SampleDto::getAssociatedCase)
					.filter(Objects::nonNull)
					.map(CaseReferenceDto::getUuid)
					.distinct()
					.forEach(this::addCaseLink);
			}
		}
	}

	private void addCaseLink(String caseUuid) {
		Link caseLink = new Link(
			I18nProperties.getCaption(Captions.CaseData) + ": " + caseUuid,
			new ExternalResource("#!" + CaseDataView.VIEW_NAME + "/" + caseUuid));
		caseLink.setTargetName("_blank");
		this.caseLink.addComponent(caseLink);
		this.caseLink.setVisible(true);
	}

	private void loadStructuredView(ExternalMessageDto externalMessage) {
		if (structuredViewLoaded) {
			return;
		}
		try {
			ExternalMessageResult<String> result = FacadeProvider.getExternalLabResultsFacade().convertToHTML(externalMessage);
			if (result.isSuccess()) {
				CustomLayout layout = new CustomLayout();
				layout.setTemplateContents(result.getValue());
				structuredViewContainer.addComponent(layout);
			} else {
				structuredViewContainer.addComponent(createXmlDisplay(externalMessage.getExternalMessageDetails()));
				VaadinUiUtil.showWarningPopup(result.getError());
			}
		} catch (Exception e) {
			structuredViewContainer.addComponent(createXmlDisplay(externalMessage.getExternalMessageDetails()));
			logger.error(e.getMessage());
		}
		structuredViewLoaded = true;
	}

	private void loadDetailedView(ExternalMessageDto externalMessage) {
		if (detailedViewLoaded) {
			return;
		}
		try {
			ExternalMessageResult<String> result = FacadeProvider.getExternalLabResultsFacade().convertToDetailedHTML(externalMessage);
			if (result.isSuccess()) {
				CustomLayout layout = new CustomLayout();
				layout.setTemplateContents(result.getValue());
				detailedViewContainer.addComponent(layout);
			} else {
				detailedViewContainer.addComponent(createXmlDisplay(externalMessage.getExternalMessageDetails()));
				VaadinUiUtil.showWarningPopup(result.getError());
			}
		} catch (Exception e) {
			detailedViewContainer.addComponent(createXmlDisplay(externalMessage.getExternalMessageDetails()));
			logger.error(e.getMessage());
		}
		detailedViewLoaded = true;
	}

	private Component createXmlDisplay(String xml) {
		Label label = new Label();
		label.setValue(xml);
		label.setContentMode(ContentMode.PREFORMATTED);
		return label;
	}
}
