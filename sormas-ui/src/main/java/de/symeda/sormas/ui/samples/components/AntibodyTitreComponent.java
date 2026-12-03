package de.symeda.sormas.ui.samples.components;

import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.TextField;

import de.symeda.sormas.api.sample.PathogenTestDto;
import de.symeda.sormas.api.sample.PathogenTestType;
import de.symeda.sormas.ui.samples.events.TestTypeChangedEvent;
import de.symeda.sormas.ui.utils.FormComponent;
import de.symeda.sormas.ui.utils.FormEventBus;

public class AntibodyTitreComponent extends FormComponent<PathogenTestDto> {

	private static final long serialVersionUID = 1L;

	private final FormEventBus eventBus;

	private TextField antibodyTitreField;
	private HorizontalLayout titreRow;

	public AntibodyTitreComponent(FormEventBus eventBus) {
		super(PathogenTestDto.class);
		this.eventBus = eventBus;
		buildLayout();
		bindFields();
		wireEvents();
	}

	private void buildLayout() {
		antibodyTitreField = createTextField(PathogenTestDto.ANTIBODY_TITRE, PathogenTestDto.I18N_PREFIX);
		antibodyTitreField.setVisible(false);
		titreRow = addRow(antibodyTitreField, createSpacer());
		updateVisibility(null);
	}

	private void bindFields() {
		binder.forField(antibodyTitreField).bind(PathogenTestDto::getAntibodyTitre, PathogenTestDto::setAntibodyTitre);
	}

	private void wireEvents() {
		track(eventBus.on(TestTypeChangedEvent.class, event -> updateVisibility(event.getTestType())));
	}

	private void updateVisibility(PathogenTestType testType) {
		boolean visible = testType == PathogenTestType.NEUTRALIZING_ANTIBODIES;
		antibodyTitreField.setVisible(visible);
		if (!visible) {
			antibodyTitreField.clear();
		}
		updateRowVisibility(titreRow);
		setVisible(titreRow.isVisible());
	}

	TextField antibodyTitreField() {
		return antibodyTitreField;
	}
}
