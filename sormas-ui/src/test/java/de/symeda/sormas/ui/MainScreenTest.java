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
package de.symeda.sormas.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewBeforeLeaveEvent;
import com.vaadin.navigator.ViewChangeListener;
import com.vaadin.server.VaadinRequest;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

import de.symeda.sormas.api.ConfigFacade;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.systemconfiguration.SystemConfigurationValueFacade;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.ui.dashboard.DashboardController;
import de.symeda.sormas.ui.dashboard.surveillance.SurveillanceDashboardView;

/**
 * Tests which windows {@link MainScreen} closes when the user moves to another page.
 * <p>
 * The main screen, its navigator, the page and the windows are real, only facades, user rights and controllers are mocked.
 * Example: {@code browseTo("cases")} behaves like pasting the address ".../sormas-ui/#!cases", while
 * {@code navigateTo("cases")} behaves like a click on the "cases" menu entry.
 */
class MainScreenTest extends AbstractUnitTest {

	private static final String EVENT = "events/data/U4U62S";
	private static final String EVENT_PARTICIPANT = "eventparticipants/data/WABHHU";
	private static final String CASES = "cases";

	private MockedStatic<FacadeProvider> facades;
	private MockedStatic<UiUtil> uiUtil;
	private MockedStatic<ControllerProvider> controllers;

	private SormasUI ui;
	private TestView eventView;
	private TestView eventParticipantView;
	private TestView casesView;

	@BeforeEach
	void createMainScreen() {

		facades = mockStatic(FacadeProvider.class);
		facades.when(FacadeProvider::getConfigFacade).thenReturn(mock(ConfigFacade.class));
		facades.when(FacadeProvider::getSystemConfigurationValueFacade).thenReturn(mock(SystemConfigurationValueFacade.class));
		// No stubbing: the user has no rights and all features are off, so only the "about" view is registered
		uiUtil = mockStatic(UiUtil.class);
		controllers = mockStatic(ControllerProvider.class);
		controllers.when(ControllerProvider::getDashboardController).thenReturn(mock(DashboardController.class));

		ui = new SormasUI();
		UI.setCurrent(ui);

		// The page reads its first address from the request; without it no URI fragment can be set
		VaadinRequest request = mock(VaadinRequest.class);
		lenient().when(request.getParameter("v-loc")).thenReturn("http://localhost:6080/sormas-ui/");
		ui.getPage().init(request);

		ui.setContent(new MainScreen(ui));

		eventView = new TestView();
		eventParticipantView = new TestView();
		casesView = new TestView();
		ui.getNavigator().addView("events/data", eventView);
		ui.getNavigator().addView("eventparticipants/data", eventParticipantView);
		ui.getNavigator().addView(CASES, casesView);
	}

	@AfterEach
	void releaseMocks() {

		UI.setCurrent(null);
		if (controllers != null) {
			controllers.close();
		}
		if (uiUtil != null) {
			uiUtil.close();
		}
		if (facades != null) {
			facades.close();
		}
	}

	@Test
	void browserNavigationClosesTheOpenWindow() {

		navigateTo(EVENT);
		AtomicInteger closeCount = new AtomicInteger();
		Window window = openWindow(true, closeCount);

		browseTo(EVENT_PARTICIPANT);

		assertSame(eventParticipantView, ui.getNavigator().getCurrentView());
		assertClosed(window);
		// like a click on the X: the close listeners, which e.g. discard the form, are called exactly once
		assertEquals(1, closeCount.get());
	}

	@Test
	void windowIsClosedOnlyAfterTheNewPageIsShown() {

		navigateTo(EVENT);
		Window window = openWindow(true);
		AtomicBoolean openWhileEntering = new AtomicBoolean();
		eventParticipantView.onEnter = () -> openWhileEntering.set(ui.getWindows().contains(window));

		browseTo(EVENT_PARTICIPANT);

		assertTrue(openWhileEntering.get());
		assertClosed(window);
	}

	@Test
	void browserNavigationClosesAllClosableWindowsAndKeepsTheOthers() {

		navigateTo(EVENT);
		Window firstWindow = openWindow(true);
		Window progressWindow = openWindow(false);
		Window secondWindow = openWindow(true);

		browseTo(EVENT_PARTICIPANT);

		assertClosed(firstWindow);
		assertOpen(progressWindow);
		assertClosed(secondWindow);
	}

	@Test
	void failingCloseListenerDoesNotKeepTheOtherWindowsOpen() {

		navigateTo(EVENT);
		AtomicInteger failingListenerCalls = new AtomicInteger();
		Window failingWindow = openWindow(true);
		failingWindow.addCloseListener(e -> {
			failingListenerCalls.incrementAndGet();
			throw new IllegalStateException("Discarding the form failed");
		});
		AtomicInteger closeCount = new AtomicInteger();
		Window otherWindow = openWindow(true, closeCount);

		browseTo(EVENT_PARTICIPANT);

		assertSame(eventParticipantView, ui.getNavigator().getCurrentView());
		assertEquals(1, failingListenerCalls.get());
		assertClosed(failingWindow);
		assertClosed(otherWindow);
		assertEquals(1, closeCount.get());
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"cases",
		// the navigator drops the trailing slash
		"cases/",
		"cases/?disease=CHOLERA",
		"eventparticipants/data/WABHHU",
		"eventparticipants/data/WABHHU/" })
	void browserNavigationClosesTheWindowForEveryFormOfAddress(String state) {

		navigateTo(EVENT);
		Window window = openWindow(true);

		browseTo(state);

		assertFalse(ui.getNavigator().getCurrentView() == eventView);
		assertClosed(window);
	}

	@Test
	void browserNavigationToAnotherRecordOfTheSameViewClosesTheWindow() {

		navigateTo(EVENT);
		Window window = openWindow(true);

		browseTo("events/data/T3JA7Z");

		assertClosed(window);
	}

	@Test
	void browserNavigationToAnUnknownPageClosesTheWindow() {

		navigateTo(EVENT);
		Window window = openWindow(true);

		browseTo("doesnotexist");

		assertInstanceOf(ErrorView.class, ui.getNavigator().getCurrentView());
		assertClosed(window);
	}

	@Test
	void browserNavigationWithoutOpenWindowsShowsTheNewPage() {

		navigateTo(EVENT);

		browseTo(EVENT_PARTICIPANT);

		assertSame(eventParticipantView, ui.getNavigator().getCurrentView());
		assertTrue(ui.getWindows().isEmpty());
	}

	@Test
	void applicationNavigationKeepsTheWindow() {

		navigateTo(EVENT);
		Window window = openWindow(true);

		navigateTo(EVENT_PARTICIPANT);

		assertSame(eventParticipantView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void refreshingTheViewKeepsTheWindow() {

		navigateTo(EVENT);
		// the current page was reached with the browser, so its address equals the last browser address
		browseTo(EVENT_PARTICIPANT);
		Window window = openWindow(true);

		SormasUI.refreshView();

		assertOpen(window);
	}

	@Test
	void firstNavigationKeepsWindowsOpenedWhileTheUiWasBuilt() {

		// e.g. the GDPR consent window
		Window window = openWindow(true);

		browseTo(EVENT);

		assertSame(eventView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void windowOpenedByTheNewPageStaysOpen() {

		navigateTo(EVENT);
		Window oldWindow = openWindow(true);
		Window newWindow = new Window();
		eventParticipantView.onEnter = () -> ui.addWindow(newWindow);

		browseTo(EVENT_PARTICIPANT);

		assertClosed(oldWindow);
		assertOpen(newWindow);
	}

	@Test
	void windowClosedByTheNewPageIsNotClosedTwice() {

		navigateTo(EVENT);
		AtomicInteger closeCount = new AtomicInteger();
		Window window = openWindow(true, closeCount);
		eventParticipantView.onEnter = window::close;

		browseTo(EVENT_PARTICIPANT);

		assertClosed(window);
		assertEquals(1, closeCount.get());
	}

	@Test
	void earlierBrowserNavigationDoesNotAffectALaterApplicationNavigation() {

		navigateTo(EVENT);
		browseTo(EVENT_PARTICIPANT);
		navigateTo(EVENT);
		Window window = openWindow(true);

		// same address as the earlier browser navigation, but started by the application
		navigateTo(EVENT_PARTICIPANT);

		assertOpen(window);
	}

	@Test
	void everyBrowserNavigationClosesTheWindowsOpenAtThatTime() {

		navigateTo(EVENT);
		Window firstWindow = openWindow(true);
		browseTo(EVENT_PARTICIPANT);
		assertClosed(firstWindow);
		Window secondWindow = openWindow(true);

		browseTo(EVENT);

		assertSame(eventView, ui.getNavigator().getCurrentView());
		assertClosed(secondWindow);
	}

	@Test
	void rejectedBrowserNavigationKeepsTheWindowAlsoForTheNextNavigation() {

		navigateTo(EVENT);
		Window window = openWindow(true);
		AtomicBoolean reject = new AtomicBoolean(true);
		ui.getNavigator().addViewChangeListener(new ViewChangeListener() {

			@Override
			public boolean beforeViewChange(ViewChangeEvent event) {
				return !reject.get();
			}

			@Override
			public void afterViewChange(ViewChangeEvent event) {
				// nothing to do
			}
		});

		browseTo(EVENT_PARTICIPANT);

		assertSame(eventView, ui.getNavigator().getCurrentView());
		assertOpen(window);

		reject.set(false);
		navigateTo(CASES);

		assertSame(casesView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void browserNavigationDelayedByUnsavedChangesClosesTheWindowOnceItContinues() {

		navigateTo(EVENT);
		Window window = openWindow(true);
		// detail views with unsaved changes ask the user first and continue the navigation after "Save" or "Discard"
		eventView.holdLeave = true;

		browseTo(EVENT_PARTICIPANT);

		assertSame(eventView, ui.getNavigator().getCurrentView());
		assertOpen(window);

		assertNotNull(eventView.heldLeave);
		eventView.heldLeave.navigate();

		assertSame(eventParticipantView, ui.getNavigator().getCurrentView());
		assertClosed(window);
	}

	@Test
	void browserNavigationCancelledByUnsavedChangesDoesNotAffectTheNextNavigation() {

		navigateTo(EVENT);
		Window window = openWindow(true);
		eventView.holdLeave = true;
		browseTo(EVENT_PARTICIPANT);
		eventView.holdLeave = false;

		navigateTo(CASES);

		assertSame(casesView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"",
		"!",
		// fragments without "!" are no navigation state, the navigator treats them as the empty one
		"top" })
	void browserNavigationToTheEmptyAddressClosesTheWindowAfterTheRedirect(String uriFragment) {

		TestView defaultView = registerDefaultView();
		navigateTo(EVENT);
		AtomicInteger closeCount = new AtomicInteger();
		Window window = openWindow(true, closeCount);
		Window progressWindow = openWindow(false);

		ui.getPage().setUriFragment(uriFragment, true);

		assertSame(defaultView, ui.getNavigator().getCurrentView());
		assertClosed(window);
		assertEquals(1, closeCount.get());
		assertOpen(progressWindow);
	}

	@Test
	void applicationNavigationToTheEmptyAddressKeepsTheWindow() {

		TestView defaultView = registerDefaultView();
		navigateTo(EVENT);
		Window window = openWindow(true);

		navigateTo("");

		assertSame(defaultView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void firstNavigationToTheEmptyAddressKeepsWindowsOpenedWhileTheUiWasBuilt() {

		TestView defaultView = registerDefaultView();
		// e.g. the GDPR consent window
		Window window = openWindow(true);

		browseTo("");

		assertSame(defaultView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void browserNavigationToAPageThatRedirectsClosesTheWindow() {

		navigateTo(EVENT);
		AtomicInteger closeCount = new AtomicInteger();
		Window window = openWindow(true, closeCount);
		Window progressWindow = openWindow(false);
		AtomicBoolean openWhileEntering = new AtomicBoolean();
		// detail views navigate to their list when the record of the address does not exist
		eventParticipantView.onEnter = () -> navigateTo(CASES);
		casesView.onEnter = () -> openWhileEntering.set(ui.getWindows().contains(window));

		browseTo("eventparticipants/data/UNKNOWN");

		assertSame(casesView, ui.getNavigator().getCurrentView());
		assertTrue(openWhileEntering.get());
		assertClosed(window);
		assertEquals(1, closeCount.get());
		assertOpen(progressWindow);
	}

	@Test
	void windowOpenedByTheRedirectTargetStaysOpen() {

		navigateTo(EVENT);
		Window oldWindow = openWindow(true);
		Window newWindow = new Window();
		eventParticipantView.onEnter = () -> navigateTo(CASES);
		casesView.onEnter = () -> ui.addWindow(newWindow);

		browseTo("eventparticipants/data/UNKNOWN");

		assertClosed(oldWindow);
		assertOpen(newWindow);
	}

	@Test
	void applicationNavigationToAPageThatRedirectsKeepsTheWindow() {

		navigateTo(EVENT);
		Window window = openWindow(true);
		eventParticipantView.onEnter = () -> navigateTo(CASES);

		navigateTo("eventparticipants/data/UNKNOWN");

		assertSame(casesView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	@Test
	void redirectDoesNotAffectTheNextApplicationNavigation() {

		navigateTo(EVENT);
		eventParticipantView.onEnter = () -> navigateTo(CASES);
		browseTo("eventparticipants/data/UNKNOWN");
		Window window = openWindow(true);

		navigateTo(EVENT);

		assertSame(eventView, ui.getNavigator().getCurrentView());
		assertOpen(window);
	}

	/**
	 * Gives the user the right to see the surveillance dashboard, which makes it the default view for the empty address,
	 * and replaces the dashboard by an empty page.
	 *
	 * @return the page shown as default view
	 */
	private TestView registerDefaultView() {

		uiUtil.when(
			() -> UiUtil
				.permitted(EnumSet.of(FeatureType.DASHBOARD_SURVEILLANCE, FeatureType.CASE_SURVEILANCE), UserRight.DASHBOARD_SURVEILLANCE_VIEW))
			.thenReturn(true);
		TestView defaultView = new TestView();
		ui.getNavigator().addView(SurveillanceDashboardView.VIEW_NAME, defaultView);
		return defaultView;
	}

	/**
	 * Navigates like the application does, e.g. after a click on a menu entry or on "Save".
	 *
	 * @param state
	 *            the navigation state, e.g. "events/data/U4U62S"
	 */
	private void navigateTo(String state) {
		ui.getNavigator().navigateTo(state);
	}

	/**
	 * Navigates like the browser does: the address of the page changes and the page informs its listeners.
	 *
	 * @param state
	 *            the navigation state without "#!", e.g. "events/data/U4U62S" for the address ".../#!events/data/U4U62S"
	 */
	private void browseTo(String state) {
		ui.getPage().setUriFragment("!" + state, true);
	}

	private Window openWindow(boolean closable) {
		return openWindow(closable, new AtomicInteger());
	}

	private Window openWindow(boolean closable, AtomicInteger closeCount) {

		Window window = new Window();
		window.setClosable(closable);
		window.addCloseListener(e -> closeCount.incrementAndGet());
		ui.addWindow(window);
		return window;
	}

	private void assertOpen(Window window) {
		assertTrue(ui.getWindows().contains(window), "The window should still be open");
	}

	private void assertClosed(Window window) {
		assertFalse(ui.getWindows().contains(window), "The window should be closed");
	}

	/**
	 * An empty page. {@link #onEnter} runs while the page is being shown; with {@link #holdLeave} the page keeps the
	 * navigation in {@link #heldLeave} instead of continuing it, like a detail view with unsaved changes.
	 */
	@SuppressWarnings("serial")
	private static class TestView extends VerticalLayout implements View {

		private Runnable onEnter;
		private boolean holdLeave;
		private ViewBeforeLeaveEvent heldLeave;

		@Override
		public void enter(ViewChangeListener.ViewChangeEvent event) {
			if (onEnter != null) {
				onEnter.run();
			}
		}

		@Override
		public void beforeLeave(ViewBeforeLeaveEvent event) {
			if (holdLeave) {
				heldLeave = event;
			} else {
				event.navigate();
			}
		}
	}
}
