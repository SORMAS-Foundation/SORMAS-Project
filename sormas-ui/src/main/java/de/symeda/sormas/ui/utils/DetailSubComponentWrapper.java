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

import java.util.Optional;
import java.util.function.Supplier;

import com.vaadin.ui.VerticalLayout;

public class DetailSubComponentWrapper extends VerticalLayout implements DirtyStateComponent {

	private final Supplier<DirtyStateComponent> dirtyStateComponentSupplier;

	public DetailSubComponentWrapper(Supplier<DirtyStateComponent> dirtyStateComponentSupplier) {
		this.dirtyStateComponentSupplier = dirtyStateComponentSupplier;
	}

	@Override
	public boolean isDirty() {
		return getWrappedComponent().map(DirtyStateComponent::isDirty).orElse(false);
	}

	@Override
	public boolean commitAndHandle() {
		return getWrappedComponent().map(DirtyStateComponent::commitAndHandle).orElse(false);
	}

	@Override
	public void discard() {
		getWrappedComponent().ifPresent(DirtyStateComponent::discard);
	}

	/**
	 * Tells whether {@code component} is the main edit component of this detail view, i.e. the one returned by the
	 * supplier. Returns {@code false} for {@code null}, while the supplier still returns {@code null}, or if the supplier
	 * fails.
	 * <p>
	 * Example: in {@code CaseSymptomsView} the supplier returns the symptoms {@link CommitDiscardWrapperComponent}, so
	 * {@code wraps(symptomsWrapper)} is {@code true}, while a wrapper nested inside the symptoms form gives {@code false}.
	 */
	boolean wraps(DirtyStateComponent component) {
		if (component == null) {
			return false;
		}
		try {
			return getWrappedComponent().map(wrapped -> wrapped == component).orElse(false);
		} catch (RuntimeException e) {
			// the supplier belongs to the view; a failure there must not break attaching the form
			return false;
		}
	}

	private Optional<DirtyStateComponent> getWrappedComponent() {
		return Optional.ofNullable(dirtyStateComponentSupplier.get());
	}
}
