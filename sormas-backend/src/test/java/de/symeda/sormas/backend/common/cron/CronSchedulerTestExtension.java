/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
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

package de.symeda.sormas.backend.common.cron;

import javax.annotation.PostConstruct;
import javax.enterprise.event.Observes;
import javax.enterprise.inject.spi.Extension;
import javax.enterprise.inject.spi.ObserverMethod;
import javax.enterprise.inject.spi.ProcessAnnotatedType;
import javax.enterprise.inject.spi.ProcessObserverMethod;

import de.hilling.junit.cdi.annotations.BypassTestInterceptor;
import de.symeda.sormas.backend.systemconfiguration.event.SystemConfigurationValueChangedEvent;

/** Prevents automatic cron scheduling in the CDI test container. */
@BypassTestInterceptor
public class CronSchedulerTestExtension implements Extension {

	private static final ThreadLocal<Boolean> RESCHEDULING_ENABLED = new ThreadLocal<>();

	public void disableStartup(@Observes ProcessAnnotatedType<CronScheduler> type) {
		type.configureAnnotatedType()
			.filterMethods(method -> method.isAnnotationPresent(PostConstruct.class))
			.forEach(method -> method.remove(annotation -> annotation.annotationType() == PostConstruct.class));
	}

	public void disableAutomaticRescheduling(
		@Observes ProcessObserverMethod<SystemConfigurationValueChangedEvent, CronScheduler> observer) {
		ObserverMethod<SystemConfigurationValueChangedEvent> original = observer.getObserverMethod();
		observer.configureObserverMethod().notifyWith(event -> {
			if (Boolean.TRUE.equals(RESCHEDULING_ENABLED.get())) {
				original.notify(event);
			}
		});
	}

	/** Allows a test to exercise the real CDI observer, including its transaction phase. */
	static void withAutomaticRescheduling(Runnable action) {
		RESCHEDULING_ENABLED.set(true);
		try {
			action.run();
		} finally {
			RESCHEDULING_ENABLED.remove();
		}
	}
}
