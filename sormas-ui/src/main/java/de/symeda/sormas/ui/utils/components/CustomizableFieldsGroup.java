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

package de.symeda.sormas.ui.utils.components;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.vaadin.data.HasValue;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.VerticalLayout;

import de.symeda.sormas.api.customizablefield.CustomizableFieldGroup;
import de.symeda.sormas.api.customizablefield.CustomizableFieldMetadataDto;
import de.symeda.sormas.api.customizablefield.CustomizableFieldValueDto;
import de.symeda.sormas.api.customizablefield.CustomizableFieldVisibilityContext;
import de.symeda.sormas.api.customizablefield.CustomizableFieldVisibilityRestrictions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.ui.utils.components.customizablefield.CustomizableFieldInput;
import de.symeda.sormas.ui.utils.components.customizablefield.CustomizableFieldInputFactory;

/**
 * Container component for managing multiple customizable field value fields belonging to a specific UI group.
 * 
 * Each group is bound to one {@code uiGroup} value (from {@link CustomizableFieldMetadataDto#UI_GROUP}).
 * When rendering, only fields whose metadata {@code uiGroup} matches this group's value are displayed.
 * 
 * Usage:
 * 
 * <pre>
 * CustomizableFieldsGroup group = new CustomizableFieldsGroup(CustomizableFieldGroup.EPIDATA_EXPOSURE_INVESTIGATION);
 * group.setFieldsMetadata(fieldsList);   // full list – group filters by its own group
 * group.setFieldsValues(valuesMap);
 * group.updateFieldsDisplay();
 * form.addComponent(group, CustomizableFieldGroup.EPIDATA_EXPOSURE_INVESTIGATION.getKey());
 * </pre>
 */
@SuppressWarnings({
	"java:S110", // suppress sonar too many parents warning
	"java:S2160", // suppress sonar missing equals
})
public class CustomizableFieldsGroup extends VerticalLayout {

	private static final long serialVersionUID = 1L;

	private static final String STYLE_NAME_CUSTOMIZABLE_FIELDS_GROUP = "customizable-fields-group";

	private final CustomizableFieldGroup group;
	private final Map<CustomizableFieldMetadataDto, CustomizableFieldInput<?>> fieldComponents;
	private final List<HasValue.ValueChangeListener<Object>> valueChangeListeners = new ArrayList<>();
	private List<CustomizableFieldMetadataDto> fieldsMetadata;
	private Map<CustomizableFieldMetadataDto, CustomizableFieldValueDto> fieldsValues;

	@SuppressWarnings("java:S1948") // CustomizableFieldVisibilityContext implements Serializable; Sonar can't verify it
	private CustomizableFieldVisibilityContext visibilityContext;

	/**
	 * Creates a group scoped to the given UI group.
	 * Only fields whose metadata {@code uiGroup} equals this group will be rendered.
	 *
	 * @param group
	 *            the UI group, must not be null
	 */
	public CustomizableFieldsGroup(CustomizableFieldGroup group) {
		if (group == null) {
			throw new IllegalArgumentException("group must not be null");
		}
		this.group = group;
		this.fieldComponents = new HashMap<>();
		this.setSpacing(true);
		this.setMargin(false);
		this.setWidth(100, Unit.PERCENTAGE);
		this.addStyleName(STYLE_NAME_CUSTOMIZABLE_FIELDS_GROUP);
		this.addStyleName(group.getKey());

		this.setId(group.getKey());
	}

	/**
	 * Returns the UI group this group is scoped to.
	 *
	 * @return the UI group
	 */
	public CustomizableFieldGroup getGroup() {
		return group;
	}

	/**
	 * Registers a listener that is called whenever any field in this group changes its value.
	 * The listener is also applied retroactively to any fields already rendered.
	 *
	 * @param listener
	 *            the listener to register
	 */
	@SuppressWarnings("unchecked")
	public void addValueChangeListener(HasValue.ValueChangeListener<?> listener) {
		HasValue.ValueChangeListener<Object> typed = (HasValue.ValueChangeListener<Object>) listener;
		valueChangeListeners.add(typed);
		for (CustomizableFieldInput<?> field : fieldComponents.values()) {
			((CustomizableFieldInput<Object>) field).addValueChangeListener(typed);
		}
	}

	/**
	 * Sets the runtime visibility context used to evaluate
	 * {@link CustomizableFieldVisibilityRestrictions} during {@link #updateFieldsDisplay()}.
	 * Fields whose restrictions do not match the context are omitted from the rendered output.
	 * When {@code null}, all restriction checks are skipped (fields are shown regardless).
	 *
	 * @param visibilityContext
	 *            the current runtime values (e.g. the active disease)
	 */
	public void setVisibilityContext(CustomizableFieldVisibilityContext visibilityContext) {
		this.visibilityContext = visibilityContext;
	}

	/**
	 * Sets the metadata for customizable fields that can be displayed in this panel.
	 * After setting metadata, you can call {@link #updateFieldsDisplay()} to render the fields.
	 *
	 * @param metadata
	 *            the list of field metadata DTOs
	 */
	public void setFieldsMetadata(List<CustomizableFieldMetadataDto> metadata) {
		this.fieldsMetadata = metadata;
	}

	/**
	 * Sets the values for customizable fields to be displayed.
	 * Key should be the field metadata UUID.
	 *
	 * @param values
	 *            map of field values keyed by metadata UUID
	 */
	public void setFieldsValues(Map<CustomizableFieldMetadataDto, CustomizableFieldValueDto> values) {
		this.fieldsValues = values;
	}

	/**
	 * Updates the display of all fields based on current metadata and values.
	 * <p>
	 * Active fields whose {@code uiGroup} matches this group are:
	 * <ol>
	 * <li>sorted by {@link CustomizableFieldMetadataDto#getUiLinePosition()} ascending
	 * (fields with {@code null} position are placed last, each on its own row);</li>
	 * <li>grouped by {@code uiLinePosition} – fields sharing the same (non-null) position
	 * are placed side-by-side in a {@link HorizontalLayout};</li>
	 * <li>sized within their row proportionally to
	 * {@link CustomizableFieldMetadataDto#getUiLineWeight()} (Vaadin expand ratio;
	 * defaults to {@code 1.0} when the weight is {@code null}).</li>
	 * </ol>
	 */
	public void updateFieldsDisplay() {
		removeAllComponents();
		fieldComponents.clear();

		if (fieldsMetadata == null || fieldsMetadata.isEmpty()) {
			setVisible(false);
			return;
		}

		// Collect active fields for this group that match the current visibility context
		List<CustomizableFieldMetadataDto> groupFields = new ArrayList<>();
		for (CustomizableFieldMetadataDto metadata : fieldsMetadata) {
			boolean visibilityContextMatch = visibilityContext == null
				|| metadata.getVisibilityRestrictions() == null
				|| metadata.getVisibilityRestrictions().matches(visibilityContext);
			if (metadata.isActive() && metadata.getUiGroup() == group && visibilityContextMatch) {
				groupFields.add(metadata);
			}
		}

		if (groupFields.isEmpty()) {
			setVisible(false);
			return;
		}

		setVisible(true);

		// Sort: non-null positions first (ascending), null positions last (stable)
		groupFields.sort(Comparator.comparing(metadata -> metadata.getUiLinePosition(), Comparator.nullsLast(Comparator.naturalOrder())));

		// Group by uiLinePosition; null-positioned fields each get their own synthetic key
		// using a LinkedHashMap to preserve insertion (sorted) order.
		LinkedHashMap<Object, List<CustomizableFieldMetadataDto>> lines = new LinkedHashMap<>();
		int nullKeyCounter = 0;
		for (CustomizableFieldMetadataDto metadata : groupFields) {
			Object lineKey = metadata.getUiLinePosition() != null ? metadata.getUiLinePosition() : "__null_" + nullKeyCounter++;
			lines.computeIfAbsent(lineKey, k -> new ArrayList<>()).add(metadata);
		}

		// Render each line as a HorizontalLayout row
		for (List<CustomizableFieldMetadataDto> lineFields : lines.values()) {
			addLineRow(lineFields);
		}
	}

	/**
	 * Renders a single horizontal row for the given list of fields.
	 * Each field's width within the row is controlled by its {@code uiLineWeight}
	 * (used as a Vaadin expand ratio; defaults to {@code 1.0} when absent).
	 *
	 * @param lineFields
	 *            fields to place side-by-side on this row
	 */
	@SuppressWarnings("unchecked")
	private void addLineRow(List<CustomizableFieldMetadataDto> lineFields) {
		HorizontalLayout row = new HorizontalLayout();
		row.setWidth(100, Unit.PERCENTAGE);
		row.setSpacing(true);
		row.setMargin(false);

		for (CustomizableFieldMetadataDto metadata : lineFields) {
			CustomizableFieldInput<?> field = CustomizableFieldInputFactory.create(metadata);

			CustomizableFieldValueDto dto = createInitialFieldValue(metadata);
			field.setFieldValue(dto);

			field.setWidth(100, Unit.PERCENTAGE);
			row.addComponent(field);

			float expandRatio = metadata.getUiLineWeight() != null ? metadata.getUiLineWeight() : 1.0f;
			row.setExpandRatio(field, expandRatio);

			for (HasValue.ValueChangeListener<Object> listener : valueChangeListeners) {
				((CustomizableFieldInput<Object>) field).addValueChangeListener(listener);
			}

			fieldComponents.put(metadata, field);
		}

		// When a single field has a weight < 1.0, expand ratio has no effect on a lone component.
		// Add an invisible filler with the complementary ratio so the field takes only its proportional share.
		if (lineFields.size() == 1) {
			CustomizableFieldMetadataDto sole = lineFields.get(0);
			if (sole.getUiLineWeight() != null && sole.getUiLineWeight() < 1.0f) {
				Label filler = new Label();
				row.addComponent(filler);
				row.setExpandRatio(filler, 1.0f - sole.getUiLineWeight());
			}
		}

		addComponent(row);
	}

	/**
	 * Gets a specific field component by metadata UUID.
	 *
	 * @param metadataUuid
	 *            the UUID of the field metadata
	 * @return the field component, or null if not found
	 */
	@SuppressWarnings("java:S1452") // wildcard return type is intentional for CustomizableFieldInput<?>
	public CustomizableFieldInput<?> getFieldByMetadataUuid(String metadataUuid) {
		for (Map.Entry<CustomizableFieldMetadataDto, CustomizableFieldInput<?>> entry : fieldComponents.entrySet()) {
			if (metadataUuid.equals(entry.getKey().getUuid())) {
				return entry.getValue();
			}
		}
		return null;
	}

	/**
	 * Gets all field value components.
	 *
	 * @return map of field components keyed by metadata UUID
	 */
	public Map<CustomizableFieldMetadataDto, CustomizableFieldInput<?>> getAllFields() {
		return new HashMap<>(fieldComponents);
	}

	/**
	 * Gets all current field values as a map.
	 * Key is the metadata UUID, value is the CustomizableFieldValueDto.
	 *
	 * @return map of all current field values
	 */
	public Map<CustomizableFieldMetadataDto, CustomizableFieldValueDto> getFieldsValues() {
		Map<CustomizableFieldMetadataDto, CustomizableFieldValueDto> result = new HashMap<>();
		for (Map.Entry<CustomizableFieldMetadataDto, CustomizableFieldInput<?>> entry : fieldComponents.entrySet()) {
			CustomizableFieldValueDto value = entry.getValue().getFieldValue();
			if (shouldIncludeFieldValue(entry.getKey(), value)) {
				result.put(entry.getKey(), value);
			}
		}
		return result;
	}

	private CustomizableFieldValueDto createInitialFieldValue(CustomizableFieldMetadataDto metadata) {
		if (fieldsValues != null && fieldsValues.containsKey(metadata)) {
			CustomizableFieldValueDto existingValue = fieldsValues.get(metadata);
			// The input's binder writesinto the bound DTO we keep a copy to restore
			return existingValue != null ? copyOf(existingValue) : new CustomizableFieldValueDto();
		}

		CustomizableFieldValueDto defaultValue = new CustomizableFieldValueDto();
		if (StringUtils.isNotBlank(metadata.getDefaultValue())) {
			defaultValue.setValue(metadata.getDefaultValue());
		}
		return defaultValue;
	}

	private static CustomizableFieldValueDto copyOf(CustomizableFieldValueDto source) {
		try {
			// keeps uuid and the other entity properties, saving still updates the existing record
			return (CustomizableFieldValueDto) source.clone();
		} catch (CloneNotSupportedException e) {
			// only thrown for a DTO without uuid
			CustomizableFieldValueDto copy = new CustomizableFieldValueDto();
			copy.setCustomizableFieldMetadataUuid(source.getCustomizableFieldMetadataUuid());
			copy.setEntityUuid(source.getEntityUuid());
			copy.setContextClass(source.getContextClass());
			copy.setValue(source.getValue());
			return copy;
		}
	}

	private boolean shouldIncludeFieldValue(CustomizableFieldMetadataDto metadata, CustomizableFieldValueDto value) {
		return value != null
			&& (value.getValue() != null
				|| (fieldsValues != null && fieldsValues.containsKey(metadata))
				|| StringUtils.isNotBlank(metadata.getDefaultValue()));
	}

	/**
	 * Validates all rendered customizable field inputs and returns collected error messages.
	 *
	 * @return list of validation messages prefixed with the field caption when available
	 */
	public List<String> validateAndCollectErrors() {
		List<String> errors = new ArrayList<>();
		for (CustomizableFieldInput<?> field : fieldComponents.values()) {
			String caption = field.getCaption();
			for (String error : field.validateAndGetErrors()) {
				if (caption != null && !caption.isEmpty()) {
					errors.add(caption + ": " + error);
				} else {
					errors.add(error);
				}
			}
		}
		return errors;
	}

	/**
	 * Validates the fields of the given groups (mandatory and type checks). If any fail, shows a
	 * single error notification listing them.
	 * <p>
	 * Intended for a {@link de.symeda.sormas.ui.utils.CommitDiscardWrapperComponent.PreCommitListener}:
	 * only proceed with the commit if this returns {@code true}.
	 *
	 * @param groups
	 *            groups to validate; {@code null} entries are ignored
	 * @return {@code true} if all fields are valid
	 */
	public static boolean validateAndNotify(Collection<CustomizableFieldsGroup> groups) {
		List<String> errors = groups.stream()
			.filter(Objects::nonNull)
			.flatMap(group -> group.validateAndCollectErrors().stream())
			.filter(StringUtils::isNotBlank)
			.distinct()
			.collect(Collectors.toList());

		if (errors.isEmpty()) {
			return true;
		}

		Notification.show(I18nProperties.getString(Strings.messageCheckInputData), String.join("\n", errors), Notification.Type.ERROR_MESSAGE);
		return false;
	}

	/**
	 * Clears all field values.
	 */
	public void clearAllValues() {
		for (CustomizableFieldInput<?> field : fieldComponents.values()) {
			field.clear();
		}
	}

	/**
	 * Checks if any of the customizable fields have values.
	 *
	 * @return true if at least one field has a non-empty value
	 */
	public boolean hasAnyValues() {
		return fieldComponents.values().stream().anyMatch(field -> !field.isEmpty());
	}
}
