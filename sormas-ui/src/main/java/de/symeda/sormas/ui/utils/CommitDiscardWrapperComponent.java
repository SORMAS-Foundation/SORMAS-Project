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
package de.symeda.sormas.ui.utils;

import static java.util.Objects.nonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.naming.CannotProceedException;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import com.vaadin.event.Action.Notifier;
import com.vaadin.event.ShortcutAction.KeyCode;
import com.vaadin.server.Page;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Button.ClickListener;
import com.vaadin.ui.Component;
import com.vaadin.ui.HasComponents;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.JavaScript;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Notification.Type;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.themes.ValoTheme;
import com.vaadin.v7.data.Buffered;
import com.vaadin.v7.data.Validator;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.fieldgroup.FieldGroup;
import com.vaadin.v7.data.fieldgroup.FieldGroup.CommitException;
import com.vaadin.v7.ui.AbstractLegacyComponent;
import com.vaadin.v7.ui.Field;
import com.vaadin.v7.ui.RichTextArea;
import com.vaadin.v7.ui.TextArea;

import de.symeda.sormas.api.CoreFacade;
import de.symeda.sormas.api.DeletableFacade;
import de.symeda.sormas.api.EditPermissionType;
import de.symeda.sormas.api.common.DeletionDetails;
import de.symeda.sormas.api.event.EventDto;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.Descriptions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.location.LocationDto;
import de.symeda.sormas.api.person.PersonDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.ui.UiUtil;
import de.symeda.sormas.ui.clinicalcourse.HealthConditionsForm;
import de.symeda.sormas.ui.events.EventDataForm;
import de.symeda.sormas.ui.location.AccessibleTextField;
import de.symeda.sormas.ui.location.LocationEditForm;
import de.symeda.sormas.ui.person.PersonEditForm;

public class CommitDiscardWrapperComponent<C extends Component> extends VerticalLayout implements DirtyStateComponent, Buffered {

	private static final long serialVersionUID = 1L;
	private Set<String> activeButtons = new HashSet<>();

	public static final String DELETE_RESTORE = "deleteRestore";

	public static interface PreCommitListener {

		void onPreCommit(Runnable successCallback);
	}

	public static interface CommitListener {

		void onCommit() throws CannotProceedException;
	}

	public static interface DiscardListener {

		void onDiscard();
	}

	public static interface DoneListener {

		void onDone();
	}

	public static interface DeleteListener {

		void onDelete();
	}

	public static interface DeleteWithDetailsListener {

		void onDelete(DeletionDetails deletionDetails);
	}

	private transient PreCommitListener preCommitListener;
	private transient Runnable postCommitListener;
	private transient List<CommitListener> commitListeners = new ArrayList<>();
	private transient List<DiscardListener> discardListeners = new ArrayList<>();
	private transient List<DoneListener> doneListeners = new ArrayList<>();
	private transient List<DeleteListener> deleteListeners = new ArrayList<>();
	private transient List<DeleteWithDetailsListener> deleteWithDetailsListeners = new ArrayList<>();
	// only to check if it's set
	private transient CommitListener primaryCommitListener;

	private Panel contentPanel;

	private C wrappedComponent;
	private ArrayList<FieldGroup> fieldGroups;

	private HorizontalLayout buttonsPanel;
	private Button commitButton;
	private Button discardButton;

	/**
	 * Optional second Save/Discard bar above the content, see {@link #setStickyTopButtons(boolean)}; {@code null} while
	 * the feature is off.
	 */
	private HorizontalLayout topButtonsPanel;
	private Button topCommitButton;
	private Button topDiscardButton;
	/**
	 * {@code true} once a caller decided via {@link #setStickyTopButtons(boolean)}; the automatic default for detail views
	 * (see {@link #attach()}) then no longer applies, so a view can opt out with {@code setStickyTopButtons(false)}.
	 */
	private boolean stickyTopButtonsSetExplicitly;

	private Button deleteButton;

	private boolean commited = false;
	private boolean dirty = false;

	private boolean shortcutsEnabled = false;

	private boolean hideButtons = false;

	protected transient List<ClickShortcut> actions;

	protected CommitDiscardWrapperComponent() {

	}

	public CommitDiscardWrapperComponent(C component, FieldGroup... fieldGroups) {
		this(component, null, fieldGroups);
	}

	public CommitDiscardWrapperComponent(C component, Boolean isEditingAllowed, FieldGroup... fieldGroups) {
		this(component, isEditingAllowed, false, fieldGroups);
	}

	public CommitDiscardWrapperComponent(C component, Boolean isEditingAllowed, boolean hideButtons, FieldGroup... fieldGroups) {
		this.hideButtons = hideButtons;
		setWrappedComponent(component, fieldGroups);
		if (isEditingAllowed != null) {
			setEnabled(isEditingAllowed);
		}
	}

	/**
	 * Meant to be used when the wrapper is required due to used API but the inner component(s) already contains the discard/save/delete UI.
	 * 
	 * @param component
	 *            that will be integrated within the wrapper.
	 * @param fieldGroups
	 *            additional fields
	 * @return invisible wrapper: no buttons
	 * @param <C>
	 *            component type.
	 */
	public static <C extends Component> CommitDiscardWrapperComponent<C> withoutButtons(C component, FieldGroup... fieldGroups) {
		return new CommitDiscardWrapperComponent<>(component, true, true, fieldGroups);
	}

	protected void setWrappedComponent(C component, FieldGroup... fieldGroups) {

		this.wrappedComponent = component;
		this.fieldGroups = new ArrayList(Arrays.asList(fieldGroups));

		if (contentPanel != null) {
			contentPanel.setContent(wrappedComponent);
			return;
		}

		setSpacing(false);
		setMargin(true);
		setSizeUndefined();

		contentPanel = new Panel(component);
		updateInternalWidth();
		updateInternalHeight();
		addComponent(contentPanel);
		setExpandRatio(contentPanel, 1);

		if (!hideButtons) {
			// several controllers hide the bar via getButtonsPanel().setVisible(..); the sticky top bar follows it,
			// so it never offers Save/Discard while the bottom bar is hidden
			buttonsPanel = new HorizontalLayout() {

				private static final long serialVersionUID = 1L;

				@Override
				public void setVisible(boolean visible) {
					boolean becomesVisible = visible && !isVisible();
					super.setVisible(visible);
					if (topButtonsPanel != null) {
						topButtonsPanel.setVisible(visible);
						if (becomesVisible) {
							// hidden components are not rendered in the browser; showing them again creates new DOM
							// elements, so the client script has to observe those
							registerStickyTopButtonsScript();
						}
					}
				}
			};
			buttonsPanel.setMargin(false);
			buttonsPanel.setSpacing(true);
			buttonsPanel.setWidth(100, Unit.PERCENTAGE);

			Button discardButton = getDiscardButton();
			buttonsPanel.addComponent(discardButton);
			buttonsPanel.setComponentAlignment(discardButton, Alignment.BOTTOM_RIGHT);
			buttonsPanel.setExpandRatio(discardButton, 1);

			Button commitButton = getCommitButton();
			buttonsPanel.addComponent(commitButton);
			buttonsPanel.setComponentAlignment(commitButton, Alignment.BOTTOM_RIGHT);
			buttonsPanel.setExpandRatio(commitButton, 0);

			addComponent(buttonsPanel);
			setComponentAlignment(buttonsPanel, Alignment.BOTTOM_RIGHT);
		}

		setShortcutsEnabled(shortcutsEnabled);

		if (fieldGroups != null && fieldGroups.length > 0) {
			// convention: set wrapper to read-only when all wrapped field groups are read-only
			boolean allReadOnly = true;
			for (FieldGroup fieldGroup : fieldGroups) {
				if (!fieldGroup.isReadOnly()) {
					allReadOnly = false;
					break;
				}
			}
			if (allReadOnly) {
				setReadOnly(true);
			}
		} else if (wrappedComponent != null) {
			if (wrappedComponent instanceof AbstractLegacyComponent && ((AbstractLegacyComponent) wrappedComponent).isReadOnly()) {
				setReadOnly(true);
			}
		}

		dirty = false;
		addDirtyHandler(fieldGroups);
	}

	public void addFieldGroups(FieldGroup... fieldGroups) {

		if (this.fieldGroups == null) {
			this.fieldGroups = new ArrayList(Arrays.asList(fieldGroups));
		} else {
			this.fieldGroups.addAll(Arrays.asList(fieldGroups));
		}
		addDirtyHandler(fieldGroups);
	}

	public void removeFieldGroups(FieldGroup... fieldGroups) {
		if (fieldGroups == null || this.fieldGroups == null) {
			return;
		}
		this.fieldGroups.removeAll(Arrays.asList(fieldGroups));

	}

	@SuppressWarnings("deprecation")
	protected void addDirtyHandler(FieldGroup[] fieldGroups) {
		if (fieldGroups != null) {
			Stream.of(fieldGroups).forEach(fg -> fg.getFields().forEach(f -> f.addValueChangeListener(ev -> {
				final Object source = ((Field.ValueChangeEvent) ev).getSource();
				// Note by @MateStrysewske: It seems like the duplicate code here is necessary; for some reason,
				// moving it to a separate method breaks the logic at least on my dev system
				if (source instanceof PersonEditForm) {
					final PersonEditForm personEditForm = (PersonEditForm) source;
					final LocationEditForm locationEditForm = personEditForm.getField(PersonDto.ADDRESS);
					if (atLeastOneFieldModified(
						locationEditForm.getField(LocationDto.LATITUDE),
						locationEditForm.getField(LocationDto.LONGITUDE),
						locationEditForm.getField(LocationDto.LAT_LON_ACCURACY))) {
						dirty = true;
					} else if (locationEditForm.getFieldGroup()
						.getFields()
						.stream()
						.filter(lf -> !(lf instanceof AccessibleTextField))
						.anyMatch(Buffered::isModified)) {
						dirty = true;
					} else if (personEditForm.getFieldGroup()
						.getFields()
						.stream()
						.filter(lf -> !(lf instanceof AccessibleTextField))
						.anyMatch(Buffered::isModified)) {
						dirty = true;
					}
				} else if (source instanceof EventDataForm) {
					final EventDataForm eventDataForm = (EventDataForm) source;
					final LocationEditForm locationEditForm = eventDataForm.getField(EventDto.EVENT_LOCATION);
					if (atLeastOneFieldModified(
						locationEditForm.getField(LocationDto.LATITUDE),
						locationEditForm.getField(LocationDto.LONGITUDE),
						locationEditForm.getField(LocationDto.LAT_LON_ACCURACY))) {
						dirty = true;
					} else if (locationEditForm.getFieldGroup()
						.getFields()
						.stream()
						.filter(lf -> !(lf instanceof AccessibleTextField))
						.anyMatch(Buffered::isModified)) {
						dirty = true;
					} else if (eventDataForm.getFieldGroup()
						.getFields()
						.stream()
						.filter(lf -> !(lf instanceof AccessibleTextField))
						.anyMatch(Buffered::isModified)) {
						dirty = true;
					}
				} else if (source instanceof LocationEditForm) {
					final LocationEditForm locationEditForm = (LocationEditForm) source;
					if (atLeastOneFieldModified(
						locationEditForm.getField(LocationDto.LATITUDE),
						locationEditForm.getField(LocationDto.LONGITUDE),
						locationEditForm.getField(LocationDto.LAT_LON_ACCURACY))) {
						dirty = true;
					} else if (locationEditForm.getFieldGroup()
						.getFields()
						.stream()
						.filter(lf -> !(lf instanceof AccessibleTextField))
						.anyMatch(Buffered::isModified)) {
						dirty = true;
					}
				} else if (source instanceof HealthConditionsForm) {
					final HealthConditionsForm healthConditionsForm = (HealthConditionsForm) source;
					if (healthConditionsForm.isModified()) {
						dirty = true;
					}
				} else if (source instanceof AccessibleTextField) {
					final AccessibleTextField accessibleTextField = (AccessibleTextField) source;
					if (accessibleTextField.isModified()) {
						dirty = true;
					}
				} else {
					dirty = true;
				}
			})));
		}
	}

	private boolean atLeastOneFieldModified(AccessibleTextField... fields) {
		for (AccessibleTextField field : fields) {
			if (field.getState().modified) {
				return true;
			}
		}
		return false;
	}

	protected Stream<Field<?>> getFieldsStream() {

		if (fieldGroups != null) {
			return fieldGroups.stream().map(FieldGroup::getFields).flatMap(Collection::stream);
		} else {
			return Stream.empty();
		}
	}

	/**
	 * Whether the buttons can be operated by ENTER and ESC
	 * 
	 * @param shortcutsEnabled
	 */
	public void setShortcutsEnabled(boolean shortcutsEnabled) {

		if (shortcutsEnabled == this.shortcutsEnabled) {
			if (!shortcutsEnabled || actions != null)
				return;
		}

		this.shortcutsEnabled = shortcutsEnabled;

		if (actions == null) {
			actions = new ArrayList<>();
		}

		Collection<Notifier> notifiers = Arrays.asList((Notifier) contentPanel);

		if (shortcutsEnabled) {
			for (Notifier notifier : notifiers) {
				registerActions(notifier);
			}

		} else {
			for (ClickShortcut action : actions) {
				action.remove();
			}
			actions.clear();
		}
	}

	protected void registerActions(Notifier notifier) {
		actions.add(new ClickShortcut(notifier, commitButton, KeyCode.ENTER));
		actions.add(new ClickShortcut(notifier, discardButton, KeyCode.ESCAPE));
	}

	public C getWrappedComponent() {
		return wrappedComponent;
	}

	public HorizontalLayout getButtonsPanel() {
		return buttonsPanel;
	}

	/**
	 * 
	 * Calling this method creates a save button. The button will not be added, though.
	 * This happens in setWrappedComponent().
	 * 
	 * @return
	 */
	public Button getCommitButton() {
		if (commitButton == null) {
			// a MirroringButton, so a sticky top Save button follows its enabled/visible state and caption
			commitButton =
				ButtonHelper.createButton(MirroringButton::new, "commit", I18nProperties.getCaption(Captions.actionSave), false, ValoTheme.BUTTON_PRIMARY);
			commitButton.addClickListener(new ClickListener() {

				private static final long serialVersionUID = 1L;

				@Override
				public void buttonClick(ClickEvent event) {
					commitAndHandle();
				}
			});
		}

		return commitButton;
	}

	/**
	 * 
	 * Calling this method creates a discard button. The button will not be added, though.
	 * This happens in setWrappedComponent().
	 * 
	 * @return
	 */
	public Button getDiscardButton() {
		if (discardButton == null) {
			// a MirroringButton, so a sticky top Discard button follows its enabled/visible state and caption
			discardButton = ButtonHelper.createButton(MirroringButton::new, "discard", I18nProperties.getCaption(Captions.actionDiscard), false);
			discardButton.addClickListener(new ClickListener() {

				private static final long serialVersionUID = 1L;

				@Override
				public void buttonClick(ClickEvent event) {
					discard();
				}
			});
			discardButton.setDescription(I18nProperties.getDescription(Descriptions.discardDescription));
		}

		return discardButton;
	}

	public Button getDeleteButton(String entityName, Supplier<String> confirmationMessageSupplier) {
		if (deleteButton == null) {
			deleteButton = buildDeleteButton(() -> {
				String confirmationMessage = confirmationMessageSupplier == null ? null : confirmationMessageSupplier.get();

				VaadinUiUtil.showDeleteConfirmationWindow(
					StringUtils.isBlank(confirmationMessage)
						? String.format(I18nProperties.getString(Strings.confirmationDeleteEntity), entityName)
						: confirmationMessage,
					this::onDelete);
			}, false);
		}

		return deleteButton;
	}

	public Button getDeleteWithReasonOrRestoreButton(String entityName, boolean deleted, String details) {

		if (deleteButton == null) {
			deleteButton = buildDeleteButton(() -> {
				if (!deleted) {
					DeletableUtils.showDeleteWithReasonPopup(
						String.format(
							I18nProperties.getString(Strings.confirmationDeleteEntityWithDetails),
							entityName,
							details != null ? details : ""),
						this::onDeleteWithReason);
				} else {
					onDeleteWithReason(null);
				}
			}, deleted);
		}

		return deleteButton;
	}

	private Button buildDeleteButton(Runnable deletePopupCallback, boolean deleted) {

		Button deleteButton = ButtonHelper.createButton(
			DELETE_RESTORE,
			deleted ? I18nProperties.getCaption(Captions.actionRestore) : I18nProperties.getCaption(Captions.actionDelete),
			e -> {
				if (isDirty()) {
					DirtyCheckPopup.show(this, () -> deletePopupCallback.run());
				} else {
					deletePopupCallback.run();
				}
			},
			ValoTheme.BUTTON_DANGER,
			CssStyles.BUTTON_BORDER_NEUTRAL);

		return deleteButton;
	}

	@Override
	public boolean isModified() {
		if (fieldGroups != null) {
			for (FieldGroup fieldGroup : fieldGroups) {
				if (fieldGroup.isModified()) {
					return true;
				}
			}
		} else if (wrappedComponent instanceof Buffered) {
			return ((Buffered) wrappedComponent).isModified();
		}
		return false;
	}

	public boolean isCommited() {
		return commited;
	}

	@Override
	public void commit() throws InvalidValueException, SourceException, CommitRuntimeException {

		if (preCommitListener != null) {
			preCommitListener.onPreCommit(this::doCommit);
		} else {
			doCommit();
		}

		if (postCommitListener != null) {
			postCommitListener.run();
		}

	}

	private void doCommit() throws InvalidValueException, SourceException, CommitRuntimeException {
		if (fieldGroups != null) {
			if (fieldGroups.size() > 1) {
				List<InvalidValueException> invalidValueExceptions =
					fieldGroups.stream().filter(fieldGroup -> !fieldGroup.isValid()).map(fieldGroup -> {
						try {
							// all invalid fieldGroups are committed to fetch the CommitExceptions
							fieldGroup.commit();
						} catch (CommitException e) {
							return e;
						}
						// when the fieldGroup did not throw a CommitException, it is invalid and committed
						throw new IllegalStateException();
					}).map(e -> {
						// keep invalid value exceptions, throw the rest
						Throwable c = e.getCause();
						if (c instanceof InvalidValueException) {
							return (InvalidValueException) c;
						} else if (c instanceof SourceException) {
							throw (SourceException) c;
						} else {
							throw new CommitRuntimeException(e);
						}
					}).collect(Collectors.toList());

				if (invalidValueExceptions.isEmpty()) {
					//NOOP
				} else if (invalidValueExceptions.size() == 1) {
					throw invalidValueExceptions.get(0);
				} else {
					throw new InvalidValueException(
						null,
						invalidValueExceptions.stream()
							.map(InvalidValueException::getCauses)
							.flatMap(Arrays::stream)
							.toArray(InvalidValueException[]::new));
				}
			}

			try {
				for (FieldGroup fieldGroup : fieldGroups) {
					fieldGroup.commit();
				}
			} catch (CommitException e) {
				Throwable c = e.getCause();
				if (c instanceof InvalidValueException) {
					throw (InvalidValueException) c;
				} else if (c instanceof SourceException) {
					throw (SourceException) c;
				} else {
					throw new CommitRuntimeException(e);
				}
			}
		} else if (wrappedComponent instanceof Buffered) {
			((Buffered) wrappedComponent).commit();
		} else {
			// NOOP
		}
		dirty = false;

		onCommit();
		commited = true;
		onDone();
	}

	private String findHtmlMessage(InvalidValueException exception) {
		if (!(exception.getMessage() == null || exception.getMessage().isEmpty()))
			return exception.getHtmlMessage();

		for (InvalidValueException cause : exception.getCauses()) {
			String message = findHtmlMessage(cause);
			if (message != null)
				return message;
		}

		return null;
	}

	private String findHtmlMessageDetails(InvalidValueException exception) {
		for (InvalidValueException cause : exception.getCauses()) {
			if (!cause.getMessage().equalsIgnoreCase(exception.getMessage())) {
				String message = findHtmlMessage(cause);
				if (message != null && !message.equalsIgnoreCase(exception.getMessage()))
					return message;
			}
		}

		return null;
	}

	@Override
	public boolean commitAndHandle() {
		try {
			commit();
			return true;
		} catch (InvalidValueException ex) {
			StringBuilder htmlMsg = new StringBuilder();
			String message = ex.getMessage();
			if (message != null && !message.isEmpty() && ex.getCauses().length == 0) {
				htmlMsg.append(ex.getHtmlMessage());
			} else {

				List<InvalidValueException> causes = extractCauses(ex);

				if (causes != null) {

					if (causes.size() > 1) {
						htmlMsg.append("<ul>");
						// All again
						for (InvalidValueException cause : causes) {
							htmlMsg.append("<li style=\"color: #FFF;\">").append(findHtmlMessage(cause)).append("</li>");
						}
						htmlMsg.append("</ul>");
					} else if (causes.size() > 0) {
						htmlMsg.append("<ul>");
						InvalidValueException firstCause = causes.get(0);
						String info = findHtmlMessage(firstCause);
						boolean validInfo = nonNull(info) && !info.isEmpty() && !info.equalsIgnoreCase("null");
						if (validInfo) {
							htmlMsg.append("<li style=\"color: #FFF;\">").append(info).append("</li>");
							htmlMsg.append("</ul>");
						}
						String additionalInfo = findHtmlMessageDetails(firstCause);
						if (nonNull(additionalInfo) && !additionalInfo.isEmpty()) {
							if (validInfo) {
								htmlMsg.append(" : ");
							}
							htmlMsg.append(findHtmlMessageDetails(firstCause));
						}
					}
				}
			}

			new Notification(I18nProperties.getString(Strings.messageCheckInputData), htmlMsg.toString(), Type.ERROR_MESSAGE, true)
				.show(Page.getCurrent());

			return false;
		}
	}

	public List<InvalidValueException> extractCauses(InvalidValueException cause) {
		List<Validator.InvalidValueException> tempCauses = new ArrayList<>();

		if (cause.isInvisible()) {
			return tempCauses;
		}

		if (cause.getCauses().length == 0) {
			tempCauses.add(cause);
		}

		for (InvalidValueException childCause : cause.getCauses()) {
			tempCauses.addAll(extractCauses(childCause));
		}

		return tempCauses;
	}

	@Override
	public void discard() {
		if (fieldGroups != null) {
			for (FieldGroup fieldGroup : fieldGroups) {
				fieldGroup.discard();
			}
		} else if (wrappedComponent instanceof Buffered) {
			((Buffered) wrappedComponent).discard();
		} else {
			// NOOP
		}
		dirty = false;

		onDiscard();
		onDone();
	}

	@Override
	public void setBuffered(boolean buffered) {
		if (fieldGroups != null) {
			for (FieldGroup fieldGroup : fieldGroups) {
				fieldGroup.setBuffered(buffered);
			}
		} else if (wrappedComponent instanceof Buffered) {
			((Buffered) wrappedComponent).setBuffered(buffered);
		} else {
			// NOOP
		}
	}

	@Override
	public boolean isBuffered() {
		if (fieldGroups != null) {
			Boolean buffered = null;
			for (FieldGroup fieldGroup : fieldGroups) {
				if (buffered != null && buffered.booleanValue() != fieldGroup.isBuffered())
					throw new IllegalStateException("FieldGroups have different isBuffered states");
				buffered = fieldGroup.isBuffered();
			}
			return Boolean.TRUE.equals(buffered);
		} else if (wrappedComponent instanceof Buffered) {
			return ((Buffered) wrappedComponent).isBuffered();
		} else {
			return false;
		}
	}

	public void setPreCommitListener(PreCommitListener listener) {
		this.preCommitListener = listener;
	}

	public void setPostCommitListener(Runnable postCommitListener) {
		this.postCommitListener = postCommitListener;
	}

	public void addCommitListener(CommitListener listener) {
		if (!commitListeners.contains(listener))
			commitListeners.add(listener);
	}

	public void setPrimaryCommitListener(CommitListener listener) {
		if (primaryCommitListener != null)
			throw new UnsupportedOperationException("primary listener already set");
		if (!commitListeners.contains(listener))
			commitListeners.add(0, listener);
		primaryCommitListener = null;
	}

	public void removeCommitListener(CommitListener listener) {
		commitListeners.remove(listener);
		if (primaryCommitListener != null && primaryCommitListener.equals(listener))
			primaryCommitListener = null;
	}

	protected void onCommit() {

		for (CommitListener listener : commitListeners) {
			try {
				listener.onCommit();
			} catch (CannotProceedException e) {
				break;
			}
		}
	}

	/**
	 * 
	 * Adds a discard listener , but does not show it.
	 * 
	 * @param listener
	 */
	public void addDiscardListener(DiscardListener listener) {
		if (!discardListeners.contains(listener))
			discardListeners.add(listener);
	}

	public void removeDiscardListener(DiscardListener listener) {
		discardListeners.remove(listener);
	}

	private void onDiscard() {
		for (DiscardListener listener : discardListeners)
			listener.onDiscard();
	}

	public void addDoneListener(DoneListener listener) {
		if (!doneListeners.contains(listener))
			doneListeners.add(listener);
	}

	public void removeDoneListener(DoneListener listener) {
		doneListeners.remove(listener);
	}

	private void onDone() {
		for (DoneListener listener : doneListeners)
			listener.onDone();
	}

	public void addDeleteListener(DeleteListener listener, String entityName) {
		if (deleteListeners.isEmpty())
			buttonsPanel.addComponent(getDeleteButton(entityName, null), 0);
		if (!deleteListeners.contains(listener))
			deleteListeners.add(listener);
	}

	public void addDeleteListener(DeleteListener listener, String entityName, Supplier<String> confirmationMessageSupplier) {
		if (deleteListeners.isEmpty())
			buttonsPanel.addComponent(getDeleteButton(entityName, confirmationMessageSupplier), 0);
		if (!deleteListeners.contains(listener))
			deleteListeners.add(listener);
	}

	public void addDeleteWithReasonOrRestoreListener(DeleteWithDetailsListener listener, String entityName) {

		addDeleteWithReasonListener(listener, entityName, null);
	}

	public void addDeleteWithReasonListener(DeleteWithDetailsListener listener, String entityName, String details) {

		if (deleteWithDetailsListeners.isEmpty()) {
			buttonsPanel.addComponent(getDeleteWithReasonOrRestoreButton(entityName, false, null), 0);
		}
		if (!deleteWithDetailsListeners.contains(listener)) {
			deleteWithDetailsListeners.add(listener);
		}
	}

	public void addDeleteWithReasonOrRestoreListener(
		DeleteWithDetailsListener deleteListener,
		String details,
		DeleteWithDetailsListener restoreListener,
		String entityName,
		String entityUuid,
		CoreFacade coreFacade) {

		final boolean deleted = coreFacade.isDeleted(entityUuid);

		if (deleteWithDetailsListeners.isEmpty()) {
			buttonsPanel.addComponent(getDeleteWithReasonOrRestoreButton(entityName, deleted, details), 0);
		}

		if (!deleted) {
			deleteWithDetailsListeners.add(deleteListener);
		} else {
			deleteWithDetailsListeners.add(restoreListener);
		}
	}

	public void addDeleteWithReasonOrRestoreListener(
		DeleteWithDetailsListener deleteListener,
		DeleteWithDetailsListener restoreListener,
		String entityName,
		boolean isDeleted) {

		if (deleteWithDetailsListeners.isEmpty()) {
			buttonsPanel.addComponent(getDeleteWithReasonOrRestoreButton(entityName, isDeleted, null), 0);
		}

		if (!isDeleted) {
			deleteWithDetailsListeners.add(deleteListener);
		} else {
			deleteWithDetailsListeners.add(restoreListener);
		}
	}

	public void addDeleteWithReasonOrRestoreListener(
		String viewName,
		String details,
		String entityName,
		String entityUuid,
		DeletableFacade deletableFacade) {
		addDeleteWithReasonOrRestoreListener(viewName, details, entityName, entityUuid, deletableFacade, null, null);
	}

	public void addDeleteWithReasonOrRestoreListener(
		String viewName,
		String details,
		String entityName,
		String entityUuid,
		DeletableFacade deletableFacade,
		String restoreInvalidMessage,
		Function<String, Boolean> checkRestoreValidity) {

		final boolean deleted = deletableFacade.isDeleted(entityUuid);

		if (deleteWithDetailsListeners.isEmpty()) {
			buttonsPanel.addComponent(getDeleteWithReasonOrRestoreButton(entityName, deleted, details), 0);
		}

		if (!deleted) {
			deleteWithDetailsListeners.add((deleteDetails) -> deletableFacade.delete(entityUuid, deleteDetails));
		} else {
			deleteWithDetailsListeners.add((deleteDetails) -> {
				if (checkRestoreValidity == null || checkRestoreValidity.apply(entityUuid)) {
					deletableFacade.restore(entityUuid);
				} else {
					NotificationHelper.showNotification(restoreInvalidMessage, Type.ERROR_MESSAGE, -1);
				}
			});
		}
		deleteWithDetailsListeners.add((deleteDetails) -> UI.getCurrent().getNavigator().navigateTo(viewName));

	}

	private void onDelete() {
		for (DeleteListener listener : deleteListeners)
			listener.onDelete();
	}

	private void onDeleteWithReason(DeletionDetails deletionDetails) {
		for (DeleteWithDetailsListener listener : deleteWithDetailsListeners) {
			listener.onDelete(deletionDetails);
		}
	}

	@Override
	public void setReadOnly(boolean readOnly) {
		try {
			super.setReadOnly(readOnly);
		} catch (IllegalStateException e) {
			super.setEnabled(readOnly);
		}
	}

	protected static class ClickShortcut extends Button.ClickShortcut {

		private static final long serialVersionUID = 1L;

		private final Notifier notifier;

		public ClickShortcut(Notifier notifier, Button button, int keyCode) {
			super(button, keyCode, null);
			this.notifier = notifier;
			notifier.addAction(this);
		}

		public void remove() {
			notifier.removeAction(this);
		}

		@Override
		public void handleAction(Object sender, Object target) {

			if (target instanceof TextArea || target instanceof RichTextArea) {
				// NOOP
			} else {
				super.handleAction(sender, target);
			}
		}

		@Override
		public String toString() {
			return notifier + "[" + getKeyCode() + "] =>" + button.getCaption();
		}
	}

	public static class CommitRuntimeException extends RuntimeException {

		private static final long serialVersionUID = 1L;

		public CommitRuntimeException(CommitException e) {
			super(e.getMessage(), e);
		}
	}

	@Override
	public void setWidth(float width, Unit unit) {
		super.setWidth(width, unit);
		updateInternalWidth();
	}

	@Override
	public void setHeight(float height, Unit unit) {
		super.setHeight(height, unit);
		updateInternalHeight();
	}

	private void updateInternalWidth() {
		if (contentPanel == null) {
			return;
		}
		if (getWidth() < 0) {
			contentPanel.setWidth(-1, Unit.PIXELS);
		} else {
			contentPanel.setWidth(100, Unit.PERCENTAGE);
		}
	}

	private void updateInternalHeight() {
		if (contentPanel == null) {
			return;
		}
		if (getHeight() < 0) {
			contentPanel.setHeight(-1, Unit.PIXELS);
		} else {
			contentPanel.setHeight(100, Unit.PERCENTAGE);
		}
	}

	@Override
	public boolean isDirty() {
		return dirty;
	}

	public void setDirty(boolean dirty) {
		this.dirty = dirty;
	}

	//In case of having delete right without edit right the delete button should remain enabled
	public void restrictEditableComponentsOnEditView(
		UserRight editParentRight,
		UserRight editChildRight,
		UserRight deleteEntityRight,
		EditPermissionType editPermissionType,
		boolean isInJurisdiction) {

		boolean isEditAllowed = isEditAllowed(editParentRight, editChildRight, editPermissionType);

		if (!isEditAllowed) {
			if (isInJurisdiction && UiUtil.permitted(deleteEntityRight)) {
				addToActiveButtonsList(CommitDiscardWrapperComponent.DELETE_RESTORE);
			}

			this.setNonEditable();
		}
	}

	public void restrictEditableComponentsOnEditView(
		UserRight editParentRight,
		UserRight editChildRight,
		UserRight deleteEntityRight,
		UserRight archiveEntityRight,
		EditPermissionType editPermissionType,
		boolean isInJurisdiction) {

		boolean isEditAllowed = isEditAllowed(editParentRight, editChildRight, editPermissionType);

		if (!isEditAllowed) {
			if (isInJurisdiction && UiUtil.permitted(deleteEntityRight)) {
				addToActiveButtonsList(CommitDiscardWrapperComponent.DELETE_RESTORE);
			}
			if (isInJurisdiction && archiveEntityRight != null && UiUtil.permitted(archiveEntityRight)) {
				addToActiveButtonsList(ArchivingController.ARCHIVE_DEARCHIVE_BUTTON_ID);
			}

			this.setNonEditable();
		}
	}

	public void setNonEditable() {
		this.setEditable(false, activeButtons.stream().toArray(String[]::new));
	}

	public boolean isEditAllowed(UserRight editParentRight, UserRight editChildRight, EditPermissionType editPermissionType) {
		if (editChildRight != null) {
			return UiUtil.permitted(editParentRight, editChildRight);
		} else {
			return UiUtil.permitted(editPermissionType, editParentRight);
		}
	}

	//excludedButtons: contains the buttons attached to the CommitDiscardWrapperComponent which we intend to
	// exclude from applying a new editable status
	public void setEditable(boolean editable, String... excludedButtons) {
		if (WithChildComponents.class.isAssignableFrom(wrappedComponent.getClass())) {
			((WithChildComponents) wrappedComponent).forEachComponent(component -> {
				component.setEnabled(editable);
			});
		} else {
			wrappedComponent.setEnabled(editable);
		}

		for (int i = 0; i < buttonsPanel.getComponentCount(); i++) {
			Component button = buttonsPanel.getComponent(i);
			if (!ArrayUtils.contains(excludedButtons, button.getId())) {
				button.setEnabled(editable);
			}
		}
	}

	public void addToActiveButtonsList(String button) {
		activeButtons.add(button);
	}

	public void setButtonsVisible(boolean visible) {
		buttonsPanel.setVisible(visible);
	}

	/**
	 * Shows a second Save/Discard bar above the content that stays pinned to the top of the view while the user scrolls,
	 * so long forms can be saved without scrolling to the end. As soon as the regular bar at the bottom scrolls into view,
	 * the top bar is hidden, so only one bar is visible at a time.
	 * <p>
	 * The top buttons delegate to the bottom ones ({@link Button#click()}), so all commit/discard listeners, confirmations
	 * and the double-click protection behave exactly the same. Their enabled/visible state and caption follow the bottom
	 * buttons; when the bottom bar is hidden (e.g. {@code getButtonsPanel().setVisible(false)}), the top bar is hidden too.
	 * Delete/restore buttons stay at the bottom only.
	 * <p>
	 * Example: in {@code UserRoleView}, after ticking a user right in the middle of the long rights list, the user clicks
	 * Save in the pinned top bar instead of scrolling down.
	 * <p>
	 * Does nothing for wrappers without buttons ({@link #withoutButtons(Component, FieldGroup...)}).
	 * <p>
	 * The top bar is switched on automatically for the main edit component of a full-page detail view (see
	 * {@link #attach()}), so this method is only needed to opt out ({@code false}) or to enable it elsewhere ({@code true}).
	 * Once called, the automatic default no longer applies to this wrapper.
	 *
	 * @param sticky
	 *            {@code true} to add the top bar, {@code false} to remove it again
	 */
	public void setStickyTopButtons(boolean sticky) {
		stickyTopButtonsSetExplicitly = true;
		applyStickyTopButtons(sticky);
	}

	private void applyStickyTopButtons(boolean sticky) {

		if (buttonsPanel == null || commitButton == null || discardButton == null) {
			return;
		}

		if (!sticky) {
			if (topButtonsPanel != null) {
				removeComponent(topButtonsPanel);
				topButtonsPanel = null;
				linkMirror(commitButton, null);
				linkMirror(discardButton, null);
				topCommitButton = null;
				topDiscardButton = null;
			}
			return;
		}

		if (topButtonsPanel != null) {
			return;
		}

		topDiscardButton = ButtonHelper.createButton("discardTop", discardButton.getCaption(), event -> discardButton.click());
		topCommitButton = ButtonHelper.createButton("commitTop", commitButton.getCaption(), event -> commitButton.click(), ValoTheme.BUTTON_PRIMARY);
		linkMirror(discardButton, topDiscardButton);
		linkMirror(commitButton, topCommitButton);

		topButtonsPanel = new HorizontalLayout();
		topButtonsPanel.setMargin(false);
		topButtonsPanel.setSpacing(true);
		topButtonsPanel.setWidth(100, Unit.PERCENTAGE);
		topButtonsPanel.addStyleName(CssStyles.STICKY_TOP_BUTTONS);
		topButtonsPanel.setId("stickyTopButtons-" + UUID.randomUUID());
		topButtonsPanel.addComponent(topDiscardButton);
		topButtonsPanel.setComponentAlignment(topDiscardButton, Alignment.TOP_RIGHT);
		topButtonsPanel.setExpandRatio(topDiscardButton, 1);
		topButtonsPanel.addComponent(topCommitButton);
		topButtonsPanel.setComponentAlignment(topCommitButton, Alignment.TOP_RIGHT);
		topButtonsPanel.setExpandRatio(topCommitButton, 0);
		topButtonsPanel.setVisible(buttonsPanel.isVisible());

		// the client script finds the bottom bar by its id; keep an id set by a caller (e.g. for tests)
		if (StringUtils.isBlank(buttonsPanel.getId())) {
			buttonsPanel.setId("commitDiscardButtons-" + UUID.randomUUID());
		}

		addComponentAsFirst(topButtonsPanel);

		if (isAttached()) {
			registerStickyTopButtonsScript();
		}
	}

	/**
	 * Besides the regular attach, switches the sticky top bar on by default when this wrapper is the main edit component of
	 * a full-page detail view, i.e. the component returned by the supplier of the enclosing {@link DetailSubComponentWrapper}
	 * (case data, symptoms, epi data, contact, event, sample, user role, ...) or the sub component of the enclosing
	 * {@link AbstractSubNavigationView} (hospitalization, therapy, maternal history, port health info, contact epi data).
	 * Popups, dialogs and wrappers nested inside other forms have no such ancestor (or are not its main component) and stay
	 * unchanged.
	 * <p>
	 * Example: {@code CaseSymptomsView} puts the symptoms wrapper into a {@code DetailSubComponentWrapper} whose supplier
	 * returns that wrapper, so the symptoms form gets the top bar without calling {@link #setStickyTopButtons(boolean)}.
	 */
	@Override
	public void attach() {
		super.attach();

		if (!stickyTopButtonsSetExplicitly && topButtonsPanel == null && isMainComponentOfDetailView()) {
			// also registers the client script, as the wrapper is attached now
			applyStickyTopButtons(true);
		} else {
			// the DOM elements are re-created on every attach (e.g. navigating back to the view), so observe them again
			registerStickyTopButtonsScript();
		}
	}

	/**
	 * Walks up the parents to the nearest {@link DetailSubComponentWrapper} or {@link AbstractSubNavigationView}, whichever
	 * comes first, and asks it whether this wrapper is its main component. Returns {@code false} if there is no such
	 * ancestor, e.g. inside a popup window.
	 * <p>
	 * Examples:
	 * <ul>
	 * <li>{@code CaseSymptomsView} puts the symptoms wrapper into a {@code DetailSubComponentWrapper} whose supplier returns
	 * it: {@code true}.</li>
	 * <li>{@code HospitalizationView} passes the hospitalization wrapper directly to {@code setSubComponent}, without a
	 * {@code DetailSubComponentWrapper}: {@code true}, via {@link AbstractSubNavigationView#isSubComponent(Component)}.</li>
	 * <li>The wrapper of a previous hospitalization popup has neither ancestor: {@code false}.</li>
	 * </ul>
	 */
	private boolean isMainComponentOfDetailView() {
		HasComponents parent = getParent();
		while (parent != null) {
			if (parent instanceof DetailSubComponentWrapper) {
				return ((DetailSubComponentWrapper) parent).wraps(this);
			}
			if (parent instanceof AbstractSubNavigationView) {
				return ((AbstractSubNavigationView<?>) parent).isSubComponent(this);
			}
			parent = parent.getParent();
		}
		return false;
	}

	/**
	 * Links the bottom button to its top copy, or unlinks it when {@code mirror} is {@code null}. Only buttons created by
	 * this wrapper are {@link MirroringButton}s; for any other button (e.g. returned by an overridden
	 * {@link #getCommitButton()}) the top copy keeps the state it had when it was created, and a click is still delegated
	 * to (and checked by) the bottom button.
	 */
	private void linkMirror(Button source, Button mirror) {
		if (source instanceof MirroringButton) {
			((MirroringButton) source).setMirror(mirror);
		} else if (mirror != null && source != null) {
			mirror.setEnabled(source.isEnabled());
			mirror.setVisible(source.isVisible());
		}
	}

	/**
	 * Hides the sticky top bar while the bottom Save/Discard bar is visible in the browser window, by setting
	 * {@code data-sticky-hidden} on the slot of the top bar (styled in orderedlayout.scss).
	 * <p>
	 * Modern browsers report the visibility via an IntersectionObserver. Browsers without it (Internet Explorer 11,
	 * Safari before 12.1) check the position of the bottom bar on every scroll (of the page or any inner scroll
	 * container) and resize, at most once per animation frame, and additionally every 500 ms for layout changes without
	 * scrolling (e.g. an expanding section).
	 * <p>
	 * Every observer or listener is kept in {@code window.sormasStickyTopButtons} under the id of the top bar. A new run
	 * for the same id replaces the old entry, and every run removes the entries whose bars are no longer in the page
	 * (e.g. after navigating to another view); an entry also removes itself when it notices that. So nothing piles up,
	 * whether the script runs again on attach, when the bars become visible again or never again.
	 * <p>
	 * Example: in {@code HospitalizationView} the user leaves the case and comes back; the second attach re-creates the
	 * DOM, this method runs again, drops the entry of the first visit and observes the new bottom bar.
	 * <p>
	 * If anything is missing (no top bar, no page, element not rendered, browser without either way), the top bar simply
	 * stays visible.
	 */
	private void registerStickyTopButtonsScript() {

		if (topButtonsPanel == null || buttonsPanel == null || StringUtils.isBlank(buttonsPanel.getId())) {
			return;
		}
		UI ui = getUI();
		if (ui == null || ui.getPage() == null) {
			return;
		}
		JavaScript javaScript = ui.getPage().getJavaScript();
		if (javaScript == null) {
			return;
		}

		//@formatter:off
		String script = "(function run(topId, bottomId, attempt) {"
			+ "  var registry = window.sormasStickyTopButtons || (window.sormasStickyTopButtons = {});"
			// replace the entry of an earlier run for this bar, drop entries of bars no longer in the page
			+ "  for (var id in registry) {"
			+ "    if (!registry.hasOwnProperty(id)) { continue; }"
			+ "    var old = registry[id];"
			+ "    var valid = !!old && typeof old.isConnected === 'function' && typeof old.cleanup === 'function';"
			+ "    if (!valid || id === topId || !old.isConnected()) {"
			+ "      if (valid) { old.cleanup(); }"
			+ "      delete registry[id];"
			+ "    }"
			+ "  }"
			+ "  var top = document.getElementById(topId);"
			+ "  var bottom = document.getElementById(bottomId);"
			+ "  if (!top || !bottom || !top.parentElement) {"
			// not rendered yet: retry for about 2 seconds, then give up (top bar stays visible)
			+ "    if (attempt < 20) { setTimeout(function () { run(topId, bottomId, attempt + 1); }, 100); }"
			+ "    return;"
			+ "  }"
			+ "  var slot = top.parentElement;"
			+ "  var entry = {};"
			+ "  entry.isConnected = function () {"
			+ "    return !!document.body && document.body.contains(slot) && document.body.contains(bottom);"
			+ "  };"
			// stops this entry once its bars left the page; never removes a newer entry for the same id
			+ "  function removeIfDisconnected() {"
			+ "    if (entry.isConnected()) { return false; }"
			+ "    entry.cleanup();"
			+ "    if (registry[topId] === entry) { delete registry[topId]; }"
			+ "    return true;"
			+ "  }"
			+ "  function setHidden(hidden) {"
			+ "    if (hidden) { slot.setAttribute('data-sticky-hidden', 'true'); }"
			+ "    else { slot.removeAttribute('data-sticky-hidden'); }"
			+ "  }"
			+ "  if (typeof IntersectionObserver !== 'undefined') {"
			+ "    var observer = new IntersectionObserver(function (changes) {"
			+ "      if (removeIfDisconnected()) { return; }"
			+ "      for (var i = 0; i < changes.length; i++) {"
			// early implementations (Chrome 51-57, Edge 15) have no isIntersecting
			+ "        var change = changes[i];"
			+ "        setHidden(typeof change.isIntersecting === 'boolean' ? change.isIntersecting : change.intersectionRatio > 0);"
			+ "      }"
			+ "    });"
			+ "    entry.cleanup = function () { observer.disconnect(); };"
			+ "    registry[topId] = entry;"
			+ "    observer.observe(bottom);"
			+ "    return;"
			+ "  }"
			// fallback for Internet Explorer 11 and Safari before 12.1: check the position on scroll, resize and every 500 ms
			+ "  if (!document.addEventListener || !window.addEventListener || !bottom.getBoundingClientRect) { return; }"
			+ "  var pending = false;"
			+ "  var timer = null;"
			+ "  function check() {"
			+ "    pending = false;"
			+ "    if (removeIfDisconnected()) { return; }"
			+ "    var rect = bottom.getBoundingClientRect();"
			+ "    var viewportHeight = window.innerHeight || document.documentElement.clientHeight;"
			+ "    setHidden(rect.height > 0 && rect.top < viewportHeight && rect.bottom > 0);"
			+ "  }"
			+ "  function onChange() {"
			+ "    if (pending) { return; }"
			+ "    pending = true;"
			+ "    if (window.requestAnimationFrame) { window.requestAnimationFrame(check); } else { setTimeout(check, 16); }"
			+ "  }"
			+ "  entry.cleanup = function () {"
			+ "    document.removeEventListener('scroll', onChange, true);"
			+ "    window.removeEventListener('resize', onChange, false);"
			+ "    if (timer !== null) { clearInterval(timer); timer = null; }"
			+ "  };"
			+ "  registry[topId] = entry;"
			// capture phase, as scroll events of inner scroll containers (Vaadin panels) do not bubble
			+ "  document.addEventListener('scroll', onChange, true);"
			+ "  window.addEventListener('resize', onChange, false);"
			// catches layout changes without scrolling, e.g. an expanding section
			+ "  timer = setInterval(onChange, 500);"
			+ "  check();"
			+ "})('" + escapeJsString(topButtonsPanel.getId()) + "', '" + escapeJsString(buttonsPanel.getId()) + "', 0);";
		//@formatter:on

		javaScript.execute(script);
	}

	/**
	 * Escapes a value for a single-quoted JavaScript string literal, e.g. {@code it's} becomes {@code it\'s}.
	 */
	private String escapeJsString(String value) {
		if (value == null) {
			return "";
		}
		return value.replace("\\", "\\\\").replace("'", "\\'");
	}

	/**
	 * Button that forwards changes of its enabled/visible state and caption to an optional mirror button, e.g. the bottom
	 * Save button disabled by {@link #setEditable(boolean, String...)} also disables the sticky top Save button.
	 */
	private static class MirroringButton extends Button {

		private static final long serialVersionUID = 1L;

		private Button mirror;

		MirroringButton(String caption) {
			super(caption);
		}

		void setMirror(Button mirror) {
			this.mirror = mirror;
			if (mirror != null) {
				mirror.setEnabled(isEnabled());
				mirror.setVisible(isVisible());
				mirror.setCaption(getCaption());
				mirror.setDescription(getDescription());
			}
		}

		@Override
		public void setEnabled(boolean enabled) {
			super.setEnabled(enabled);
			if (mirror != null) {
				mirror.setEnabled(enabled);
			}
		}

		@Override
		public void setVisible(boolean visible) {
			super.setVisible(visible);
			if (mirror != null) {
				mirror.setVisible(visible);
			}
		}

		@Override
		public void setCaption(String caption) {
			super.setCaption(caption);
			if (mirror != null) {
				mirror.setCaption(caption);
			}
		}
	}
}
