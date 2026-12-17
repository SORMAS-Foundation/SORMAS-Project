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

import static de.symeda.sormas.api.externalpersondata.ExternalPersonDataProviderFacade.EXTERNAL_PERSON_DATA_DIRECTORY_NAME_KEY;
import static de.symeda.sormas.ui.UiUtil.permitted;
import static java.util.Objects.nonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.Navigator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener;
import com.vaadin.navigator.ViewProvider;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.themes.ValoTheme;

import de.symeda.sormas.api.CountryHelper;
import de.symeda.sormas.api.FacadeProvider;
import de.symeda.sormas.api.feature.FeatureType;
import de.symeda.sormas.api.feature.FeatureTypeProperty;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Strings;
import de.symeda.sormas.api.user.UserDto;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.criteria.BaseCriteria;
import de.symeda.sormas.ui.adverseeventsfollowingimmunization.AefiView;
import de.symeda.sormas.ui.campaign.AbstractCampaignView;
import de.symeda.sormas.ui.campaign.campaigndata.CampaignDataView;
import de.symeda.sormas.ui.campaign.campaigns.CampaignsView;
import de.symeda.sormas.ui.campaign.campaignstatistics.CampaignStatisticsView;
import de.symeda.sormas.ui.caze.CasesView;
import de.symeda.sormas.ui.configuration.AbstractConfigurationView;
import de.symeda.sormas.ui.configuration.infrastructure.CommunitiesView;
import de.symeda.sormas.ui.configuration.infrastructure.ContinentsView;
import de.symeda.sormas.ui.configuration.infrastructure.CountriesView;
import de.symeda.sormas.ui.configuration.infrastructure.DistrictsView;
import de.symeda.sormas.ui.configuration.infrastructure.FacilitiesView;
import de.symeda.sormas.ui.configuration.infrastructure.PointsOfEntryView;
import de.symeda.sormas.ui.configuration.infrastructure.RegionsView;
import de.symeda.sormas.ui.configuration.infrastructure.SubcontinentsView;
import de.symeda.sormas.ui.configuration.outbreak.OutbreaksView;
import de.symeda.sormas.ui.contact.ContactsView;
import de.symeda.sormas.ui.dashboard.AbstractDashboardView;
import de.symeda.sormas.ui.dashboard.adverseeventsfollowingimmunization.AefiDashboardView;
import de.symeda.sormas.ui.dashboard.campaigns.CampaignDashboardView;
import de.symeda.sormas.ui.dashboard.climate.ClimateDashboardView;
import de.symeda.sormas.ui.dashboard.contacts.ContactsDashboardView;
import de.symeda.sormas.ui.dashboard.gis.GisDashboardView;
import de.symeda.sormas.ui.dashboard.sample.SampleDashboardView;
import de.symeda.sormas.ui.dashboard.surveillance.SurveillanceDashboardView;
import de.symeda.sormas.ui.environment.EnvironmentsView;
import de.symeda.sormas.ui.events.EventGroupDataView;
import de.symeda.sormas.ui.events.EventsView;
import de.symeda.sormas.ui.externalmessage.ExternalMessagesView;
import de.symeda.sormas.ui.externalpersondata.ExternalPersonDataComponent;
import de.symeda.sormas.ui.externalpersondata.ExternalPersonDataContainerView;
import de.symeda.sormas.ui.externalpersondata.ExternalPersonDataListView;
import de.symeda.sormas.ui.immunization.ImmunizationsView;
import de.symeda.sormas.ui.news.NewsController;
import de.symeda.sormas.ui.news.NewsView;
import de.symeda.sormas.ui.person.PersonsView;
import de.symeda.sormas.ui.reports.ReportsView;
import de.symeda.sormas.ui.reports.aggregate.AbstractAggregateReportsView;
import de.symeda.sormas.ui.reports.aggregate.AggregateReportsView;
import de.symeda.sormas.ui.samples.SamplesView;
import de.symeda.sormas.ui.selfreport.SelfReportsView;
import de.symeda.sormas.ui.sormastosormas.ShareRequestsView;
import de.symeda.sormas.ui.statistics.AbstractStatisticsView;
import de.symeda.sormas.ui.statistics.StatisticsView;
import de.symeda.sormas.ui.survey.SurveysView;
import de.symeda.sormas.ui.task.TasksView;
import de.symeda.sormas.ui.travelentry.TravelEntriesView;
import de.symeda.sormas.ui.user.AbstractUserView;
import de.symeda.sormas.ui.user.UserRolesView;
import de.symeda.sormas.ui.user.UsersView;
import de.symeda.sormas.ui.utils.ButtonHelper;
import de.symeda.sormas.ui.utils.CssStyles;

/**
 * Content of the UI when the user is logged in.
 */
@SuppressWarnings("serial")
public class MainScreen extends HorizontalLayout {

	private static final Logger LOGGER = LoggerFactory.getLogger(MainScreen.class);

	// Add new views to this set to make sure that the right error page is shown
	private static final Set<String> KNOWN_VIEWS = initKnownViews();

	private final Menu menu;

	/**
	 * The navigation state the browser asked for with its last address change (address bar, bookmark, back or forward
	 * button), without the leading "!", or null when there is none pending. Set by the page listener registered in the
	 * constructor, consumed by {@link #collectWindowsToCloseOnNavigation(ViewChangeListener.ViewChangeEvent)}.
	 */
	private String browserNavigationState;

	/**
	 * The windows that were open when a navigation started by the browser was accepted, closed in
	 * {@link #closeWindowsAfterNavigation()} once the new page is shown. Never null.
	 */
	private List<Window> windowsToCloseAfterNavigation = Collections.emptyList();

	/**
	 * The page of the last accepted navigation while it is being shown, or null when no navigation is running. Used to
	 * recognize a redirect: a navigation that starts from this page before it is completely shown.
	 * <p>
	 * Example: the address of a deleted event participant is pasted → this is the participant page, which sends the user to
	 * the event list from its {@code enter} method.
	 */
	private View pageBeingShown;

	// notify the view menu about view changes so that it can display which view
	// is currently active
	ViewChangeListener viewChangeListener = new ViewChangeListener() {

		@Override
		public boolean beforeViewChange(ViewChangeEvent event) {

			if (event.getViewName().isEmpty()) {
				// redirect to default view
				String defaultView;
				if (surveillanceDashboardPermitted()) {
					defaultView = SurveillanceDashboardView.VIEW_NAME;
				} else if (contactDashboardPermitted()) {
					defaultView = ContactsDashboardView.VIEW_NAME;
				} else if (campaignDashboardPermitted()) {
					defaultView = CampaignDashboardView.VIEW_NAME;
				} else if (sampleDashboardPermitted()) {
					defaultView = SampleDashboardView.VIEW_NAME;
				} else if (ClimateDashboardView.permitted()) {
					defaultView = ClimateDashboardView.VIEW_NAME;
				} else if (nonNull(UserProvider.getCurrent()) && UserProvider.getCurrent().hasExternalLaboratoryJurisdictionLevel()) {
					defaultView = SamplesView.VIEW_NAME;
				} else if (permitted(FeatureType.ENVIRONMENT_MANAGEMENT, UserRight.ENVIRONMENT_VIEW)) {
					defaultView = EnvironmentsView.VIEW_NAME;
				} else if (permitted(FeatureType.SELF_REPORTING, UserRight.SELF_REPORT_VIEW)) {
					defaultView = SelfReportsView.VIEW_NAME;
				} else if (permitted(FeatureType.TASK_MANAGEMENT, UserRight.TASK_VIEW)) {
					defaultView = TasksView.VIEW_NAME;
				} else {
					defaultView = AboutView.VIEW_NAME;
				}

				// the browser asked for the empty address, so the redirect to the default view is still its navigation
				if (browserNavigationState != null && normalizeNavigationState(browserNavigationState).isEmpty()) {
					browserNavigationState = defaultView;
				}

				SormasUI.get().getNavigator().navigateTo(defaultView);
				return false;
			}

			List<Window> windowsToClose = collectWindowsToCloseOnNavigation(event);
			// a page that redirects while it is being shown must not lose the windows collected for it
			if (!windowsToClose.isEmpty() || !isRedirectOfPageBeingShown(event)) {
				windowsToCloseAfterNavigation = windowsToClose;
			}
			pageBeingShown = event.getNewView();
			return true;
		}

		@Override
		public void afterViewChange(ViewChangeEvent event) {
			pageBeingShown = null;
			closeWindowsAfterNavigation();
			menu.setActiveView(event.getViewName());

			if (!event.getParameters().contains("?")) {
				StringBuilder urlParams = new StringBuilder();
				Collection<Object> viewModels = ViewModelProviders.of(event.getNewView().getClass()).getAll();
				for (Object viewModel : viewModels) {
					if (viewModel instanceof BaseCriteria) {
						if (urlParams.length() > 0) {
							urlParams.append('&');
						}
						urlParams.append(((BaseCriteria) viewModel).toUrlParams());
						if (urlParams.length() > 0 && urlParams.charAt(urlParams.length() - 1) == '&') {
							urlParams.deleteCharAt(urlParams.length() - 1);
						}
					}
				}
				if (urlParams.length() > 0) {
					String url = event.getViewName() + "/";
					if (!DataHelper.isNullOrEmpty(event.getParameters())) {
						url += event.getParameters();
					}
					url += "?" + urlParams;

					SormasUI.get().getPage().setUriFragment("!" + url, false);
				}
			}
		}
	};

	public MainScreen(SormasUI ui) {

		CssLayout viewContainer = new CssLayout();
		viewContainer.setSizeFull();
		viewContainer.addStyleName("sormas-content");

		// Must be registered before the Navigator is created: page listeners are called in the order they were added,
		// so this one remembers the requested state before the Navigator's own listener starts the navigation.
		if (ui != null && ui.getPage() != null) {
			ui.getPage().addUriFragmentChangedListener(e -> browserNavigationState = toNavigationState(e.getUriFragment()));
		}

		final Navigator navigator = new Navigator(ui, viewContainer);
		navigator.setErrorProvider(new ViewProvider() {

			@Override
			public String getViewName(String viewAndParameters) {
				return viewAndParameters;
			}

			@Override
			public View getView(String viewName) {
				try {
					Class<? extends View> errViewType;
					if (KNOWN_VIEWS.contains(viewName)) {
						errViewType = AccessDeniedView.class;
					} else {
						errViewType = ErrorView.class;
					}
					return errViewType.newInstance();
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			}
		});

		menu = new Menu(navigator);

		// Dashboard
		ControllerProvider.getDashboardController().registerViews(navigator);
		if (surveillanceDashboardPermitted()) {
			menu.addView(
				SurveillanceDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (contactDashboardPermitted()) {
			menu.addView(
				ContactsDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (campaignDashboardPermitted()) {
			menu.addView(
				CampaignDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (sampleDashboardPermitted()) {
			menu.addView(
				SampleDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (aefiDashboardPermitted()) {
			menu.addView(
				AefiDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (gisDashboardPermitted()) {
			menu.addView(
				GisDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		} else if (ClimateDashboardView.permitted()) {
			menu.addView(
				ClimateDashboardView.class,
				AbstractDashboardView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuDashboard),
				VaadinIcons.DASHBOARD);
		}

		if (permitted(FeatureType.TASK_MANAGEMENT, UserRight.TASK_VIEW)) {
			menu.addView(TasksView.class, TasksView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuTasks), VaadinIcons.TASKS);
		}

		if (permitted(FeatureType.EXTERNAL_MESSAGES, UserRight.EXTERNAL_MESSAGE_ACCESS)) {
			ControllerProvider.getExternalMessageController().registerViews(navigator);
			menu.addView(
				ExternalMessagesView.class,
				ExternalMessagesView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuExternalMessages),
				VaadinIcons.NOTEBOOK);
		}

		if (permitted(FeatureType.PERSON_MANAGEMENT, UserRight.PERSON_VIEW)) {
			ControllerProvider.getPersonController().registerViews(navigator);
			menu.addView(PersonsView.class, PersonsView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuPersons), VaadinIcons.USER_CARD);
		}
		if (ExternalPersonDataComponent.isAvailable()) {
			navigator.addView(ExternalPersonDataContainerView.VIEW_NAME, ExternalPersonDataContainerView.class);
			menu.addView(
				ExternalPersonDataListView.class,
				ExternalPersonDataListView.VIEW_NAME,
				FacadeProvider.getSystemConfigurationValueFacade()
					.getValueOrDefaultTo(EXTERNAL_PERSON_DATA_DIRECTORY_NAME_KEY, I18nProperties.getCaption(Captions.mainMenuExternalPersons)),
				VaadinIcons.GROUP);
		}
		if (permitted(FeatureType.CASE_SURVEILANCE, UserRight.CASE_VIEW)) {
			ControllerProvider.getCaseController().registerViews(navigator);
			menu.addView(CasesView.class, CasesView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuCases), VaadinIcons.EDIT);
		}
		if (permitted(FeatureType.AGGREGATE_REPORTING, UserRight.AGGREGATE_REPORT_VIEW)) {
			AbstractAggregateReportsView.registerViews(navigator);
			menu.addView(
				AggregateReportsView.class,
				AbstractAggregateReportsView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuAggregateReports),
				VaadinIcons.GRID_SMALL);
		}
		if (permitted(FeatureType.CONTACT_TRACING, UserRight.CONTACT_VIEW)) {
			ControllerProvider.getContactController().registerViews(navigator);
			menu.addView(ContactsView.class, ContactsView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuContacts), VaadinIcons.HAND);
		}
		if (permitted(FeatureType.EVENT_SURVEILLANCE, UserRight.EVENT_VIEW)) {
			ControllerProvider.getEventController().registerViews(navigator);
			ControllerProvider.getEventParticipantController().registerViews(navigator);
			navigator.addView(EventGroupDataView.VIEW_NAME, EventGroupDataView.class);
			menu.addView(EventsView.class, EventsView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuEvents), VaadinIcons.PHONE);
		}

		if (permitted(FeatureType.SAMPLES_LAB, UserRight.SAMPLE_VIEW)
			|| permitted(FeatureType.ENVIRONMENT_MANAGEMENT, UserRight.ENVIRONMENT_SAMPLE_VIEW)) {
			ControllerProvider.getSampleController().registerViews(navigator);
			menu.addView(SamplesView.class, SamplesView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuSamples), VaadinIcons.DATABASE);
		}

		if (permitted(FeatureType.ENVIRONMENT_MANAGEMENT, UserRight.ENVIRONMENT_VIEW)) {
			ControllerProvider.getEnvironmentController().registerViews(navigator);
			menu.addView(
				EnvironmentsView.class,
				EnvironmentsView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuEnvironments),
				VaadinIcons.GLOBE);
		}

		if (permitted(FeatureType.IMMUNIZATION_MANAGEMENT, UserRight.IMMUNIZATION_VIEW)
			&& !FacadeProvider.getFeatureConfigurationFacade()
				.isPropertyValueTrue(FeatureType.IMMUNIZATION_MANAGEMENT, FeatureTypeProperty.REDUCED)) {
			ControllerProvider.getImmunizationController().registerViews(navigator);
			menu.addView(
				ImmunizationsView.class,
				ImmunizationsView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuImmunizations),
				VaadinIcons.HEALTH_CARD);
		}

		if (permitted(FeatureType.IMMUNIZATION_MANAGEMENT, UserRight.IMMUNIZATION_VIEW)
			&& !FacadeProvider.getFeatureConfigurationFacade().isPropertyValueTrue(FeatureType.IMMUNIZATION_MANAGEMENT, FeatureTypeProperty.REDUCED)
			&& permitted(FeatureType.ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_MANAGEMENT, UserRight.ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_VIEW)) {
			ControllerProvider.getAefiController().registerViews(navigator);
			menu.addView(AefiView.class, AefiView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuAdverseEvents), VaadinIcons.BELL_SLASH);
		}

		if (permitted(FeatureType.TRAVEL_ENTRIES, UserRight.TRAVEL_ENTRY_MANAGEMENT_ACCESS)
			&& FacadeProvider.getConfigFacade().isConfiguredCountry(CountryHelper.COUNTRY_CODE_GERMANY)) {
			ControllerProvider.getTravelEntryController().registerViews(navigator);
			menu.addView(
				TravelEntriesView.class,
				TravelEntriesView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuEntries),
				VaadinIcons.AIRPLANE);
		}

		if (UiUtil.enabled(FeatureType.SORMAS_TO_SORMAS_ACCEPT_REJECT)
			&& FacadeProvider.getSormasToSormasFacade().isProcessingShareEnabledForUser()) {
			ControllerProvider.getSormasToSormasController().registerViews(navigator);
			menu.addView(
				ShareRequestsView.class,
				ShareRequestsView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuShareRequests),
				VaadinIcons.SHARE);
		}

		if (permitted(FeatureType.CAMPAIGNS, UserRight.CAMPAIGN_VIEW)) {
			AbstractCampaignView.registerViews(navigator);
			menu.addView(
				CampaignDataView.class,
				AbstractCampaignView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuCampaigns),
				VaadinIcons.CLIPBOARD_CHECK);
		}

		if (permitted(FeatureType.SELF_REPORTING, UserRight.SELF_REPORT_VIEW)) {
			ControllerProvider.getSelfReportController().registerViews(navigator);
			menu.addView(
				SelfReportsView.class,
				SelfReportsView.VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuSelfReports),
				VaadinIcons.USER_CHECK);
		}

		if (permitted(FeatureType.SURVEYS, UserRight.SURVEY_VIEW)) {
			ControllerProvider.getSurveyController().registeredViews(navigator);
			if (permitted(UserRight.SURVEY_TOKEN_VIEW)) {
				ControllerProvider.getSurveyTokenController().registeredViews(navigator);
			}
			menu.addView(SurveysView.class, SurveysView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuSurveys), VaadinIcons.BULLETS);
		}

		if (permitted(FeatureType.WEEKLY_REPORTING, UserRight.WEEKLYREPORT_VIEW)) {
			menu.addView(ReportsView.class, ReportsView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuReports), VaadinIcons.FILE_TEXT);
		}
		if (permitted(FeatureType.CASE_SURVEILANCE, UserRight.STATISTICS_ACCESS)) {
			ControllerProvider.getStatisticsController().registerViews(navigator);
			menu.addView(
				StatisticsView.class,
				AbstractStatisticsView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuStatistics),
				VaadinIcons.BAR_CHART);
		}

		if (UiUtil.hasUserAccess()) {
			AbstractUserView.registerViews(navigator);

			menu.addView(UsersView.class, AbstractUserView.ROOT_VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuUsers), VaadinIcons.USERS);
		}

		if (UiUtil.hasConfigurationAccess()) {
			Class<? extends AbstractConfigurationView> firstAccessibleView = AbstractConfigurationView.registerViews(navigator);
			menu.addView(
				firstAccessibleView,
				AbstractConfigurationView.ROOT_VIEW_NAME,
				I18nProperties.getCaption(Captions.mainMenuConfiguration),
				VaadinIcons.COGS);
		}
		if (permitted(FeatureType.NEWS_FEATURE, UserRight.VIEW_NEWS)) {
			menu.addView(NewsView.class, NewsView.VIEW_NAME, I18nProperties.getCaption(Captions.news), VaadinIcons.NEWSPAPER);
			NewsController.registerViews(navigator);
		}
		menu.addView(AboutView.class, AboutView.VIEW_NAME, I18nProperties.getCaption(Captions.mainMenuAbout), VaadinIcons.INFO_CIRCLE);

		navigator.addViewChangeListener(viewChangeListener);

		// Add GDPR window
		// possible to desactivate it with check
		UserDto user = UiUtil.getUser();
		if (UiUtil.enabled(FeatureType.GDPR_CONSENT_POPUP) && !user.isHasConsentedToGdpr()) {
			Window subWindowGdpR = new Window(I18nProperties.getPrefixCaption(UserDto.I18N_PREFIX, UserDto.HAS_CONSENTED_TO_GDPR));
			VerticalLayout subContentGdpr = new VerticalLayout();
			subWindowGdpR.setContent(subContentGdpr);
			subWindowGdpR.center();
			subWindowGdpR.setWidth("40%");
			subWindowGdpR.setModal(true);
			subWindowGdpR.setClosable(true);

			Label textGdpr = new Label();
			textGdpr.setWidth("80%");
			textGdpr.setSizeFull();
			textGdpr.setValue(I18nProperties.getString(Strings.messageGdpr));
			subContentGdpr.addComponent(textGdpr);

			CheckBox checkBoxGdpr = new CheckBox(I18nProperties.getString(Strings.messageGdprCheck));

			HorizontalLayout buttonLayout = new HorizontalLayout();
			buttonLayout.setMargin(false);
			buttonLayout.setSpacing(true);
			buttonLayout.setWidth(100, Unit.PERCENTAGE);
			Button buttonGdpr = ButtonHelper.createButton(I18nProperties.getCaption(Captions.actionConfirm), event -> {
				if (checkBoxGdpr.getValue()) {
					user.setHasConsentedToGdpr(true);
					FacadeProvider.getUserFacade().saveUser(user, true);
					navigator.getUI().removeWindow(subWindowGdpR);
				}
				navigator.getUI().removeWindow(subWindowGdpR);
			}, ValoTheme.BUTTON_PRIMARY);
			buttonLayout.addComponent(buttonGdpr);
			subContentGdpr.addComponent(checkBoxGdpr);
			subContentGdpr.addComponent(buttonLayout);
			buttonLayout.setComponentAlignment(buttonGdpr, Alignment.BOTTOM_RIGHT);
			buttonLayout.setExpandRatio(buttonGdpr, 0);
			navigator.getUI().addWindow(subWindowGdpR);
		}

		ui.setNavigator(navigator);

		addComponent(menu);
		addComponent(viewContainer);

		// Add some css for printable version
		menu.addStyleName(CssStyles.PRINT_MENU);
		viewContainer.addStyleName(CssStyles.PRINT_VIEW_CONTAINER);
		addStyleName(CssStyles.PRINT_CONTAINER);

		setExpandRatio(viewContainer, 1);
		setSpacing(false);
		setMargin(false);
		setSizeFull();
	}

	/**
	 * Decides which open windows have to be closed because the user moved to another page with the browser: by typing or
	 * pasting an address, opening a bookmark or using the back and forward buttons. Such a navigation bypasses the modal
	 * window, but the window still belongs to the record or list selection of the previous page, so e.g. "Create" in a
	 * document window would create the document of the previous record.
	 * <p>
	 * Only these windows are returned:
	 * <ul>
	 * <li>only when the navigation was started by the browser, i.e. it goes to the state the browser asked for in its last
	 * address change ({@link #browserNavigationState}). Navigations started by the application (menu, buttons, "Save" in a
	 * window that then opens the new record, {@code SormasUI.refreshView()}, filters) keep all windows open as before;</li>
	 * <li>only when a page was shown before. The first navigation after the login keeps windows opened while the UI was
	 * built, e.g. the GDPR consent window;</li>
	 * <li>only windows the user may close ({@link Window#isClosable()}). Closing one has the same effect as clicking its X,
	 * including its close listeners (e.g. discarding the form). Windows that must not be closed by the user, like the
	 * progress windows of imports and bulk actions or the change of a default password, stay open.</li>
	 * </ul>
	 * The pending browser state is consumed by every call, so it can never close windows of a later navigation.
	 * <p>
	 * Example: on event U4U62S the "Create Event Handout" window is open; the user pastes the address of event participant
	 * WABHHU → browser state "eventparticipants/data/WABHHU" equals the target of the navigation → the window is returned
	 * and closed after the participant page is shown. "Save" in the "New case" window navigates to the new case → no
	 * browser state is pending → nothing is returned.
	 *
	 * @param event
	 *            the navigation that is about to happen; null returns no window
	 * @return the windows to close after the navigation, never null
	 */
	private List<Window> collectWindowsToCloseOnNavigation(ViewChangeListener.ViewChangeEvent event) {

		String requestedState = browserNavigationState;
		browserNavigationState = null;

		if (event == null || event.getOldView() == null || requestedState == null) {
			return Collections.emptyList();
		}

		String viewName = event.getViewName() != null ? event.getViewName() : "";
		String targetState = DataHelper.isNullOrEmpty(event.getParameters()) ? viewName : viewName + "/" + event.getParameters();
		if (!normalizeNavigationState(requestedState).equals(normalizeNavigationState(targetState))) {
			return Collections.emptyList();
		}

		UI ui = event.getNavigator() != null ? event.getNavigator().getUI() : null;
		if (ui == null) {
			ui = UI.getCurrent();
		}
		if (ui == null || ui.getWindows() == null) {
			return Collections.emptyList();
		}

		List<Window> windows = new ArrayList<>();
		for (Window window : ui.getWindows()) {
			if (window != null && window.isClosable()) {
				windows.add(window);
			}
		}
		return windows;
	}

	/**
	 * Checks whether a navigation is a redirect, i.e. was started by the page of the previous navigation while that page
	 * was still being shown.
	 * <p>
	 * Example: the address of a deleted event participant is pasted, the participant page finds no record and navigates to
	 * the event list from its {@code enter} method → true. A click on "Cases" in the menu after a page was shown → false.
	 *
	 * @param event
	 *            the navigation that is about to happen; null returns false
	 * @return true if the navigation is a redirect
	 */
	private boolean isRedirectOfPageBeingShown(ViewChangeListener.ViewChangeEvent event) {
		return event != null && pageBeingShown != null && event.getOldView() == pageBeingShown;
	}

	/**
	 * Closes the windows collected by {@link #collectWindowsToCloseOnNavigation(ViewChangeListener.ViewChangeEvent)},
	 * once the new page is shown. Windows opened while the new page was being built (e.g. in its {@code enter} method)
	 * were not open before the navigation and are therefore not touched; windows that were already closed in the meantime
	 * are skipped.
	 * <p>
	 * Example: "Create Quarantine Order" window of event participant T3JA7Z open, browser back to the Email Templates
	 * page → after the page is shown, the window is closed as if the user had clicked its X.
	 * <p>
	 * An error in a close listener is logged and does not stop the navigation. Example: two windows are open and discarding
	 * the form of the first one fails → the error is logged, the second window is closed as well and the menu is updated.
	 */
	private void closeWindowsAfterNavigation() {

		List<Window> windows = windowsToCloseAfterNavigation;
		windowsToCloseAfterNavigation = Collections.emptyList();
		if (windows == null || windows.isEmpty()) {
			return;
		}

		for (Window window : windows) {
			UI ui = window != null ? window.getUI() : null;
			if (ui != null && ui.getWindows() != null && ui.getWindows().contains(window)) {
				try {
					window.close();
				} catch (RuntimeException e) {
					LOGGER.error("Error while closing the window '{}' after a navigation", window.getCaption(), e);
				}
			}
		}
	}

	/**
	 * Turns a URI fragment as the browser reports it into a navigation state, the same way the Navigator does: a fragment
	 * starting with "!" is the state without the "!", anything else is the empty state.
	 * <p>
	 * Example: "!eventparticipants/data/WABHHU" → "eventparticipants/data/WABHHU"; "top" or null → "".
	 *
	 * @param uriFragment
	 *            the URI fragment without "#", may be null
	 * @return the navigation state, never null
	 */
	private String toNavigationState(String uriFragment) {
		return uriFragment != null && uriFragment.startsWith("!") ? uriFragment.substring(1) : "";
	}

	/**
	 * Makes two navigation states comparable by removing trailing slashes, which the Navigator drops when it splits a
	 * state into view name and parameters.
	 * <p>
	 * Example: "cases/" and "cases" → both "cases"; "events/data/U4U62S" stays unchanged; null → "".
	 *
	 * @param state
	 *            the navigation state, may be null
	 * @return the state without trailing slashes, never null
	 */
	private String normalizeNavigationState(String state) {

		if (state == null) {
			return "";
		}

		String normalized = state;
		while (normalized.endsWith("/")) {
			normalized = normalized.substring(0, normalized.length() - 1);
		}
		return normalized;
	}

	private static boolean surveillanceDashboardPermitted() {
		return permitted(EnumSet.of(FeatureType.DASHBOARD_SURVEILLANCE, FeatureType.CASE_SURVEILANCE), UserRight.DASHBOARD_SURVEILLANCE_VIEW);
	}

	private static boolean contactDashboardPermitted() {
		return permitted(EnumSet.of(FeatureType.DASHBOARD_CONTACTS, FeatureType.CONTACT_TRACING), UserRight.DASHBOARD_CONTACT_VIEW);
	}

	private static boolean campaignDashboardPermitted() {
		return permitted(EnumSet.of(FeatureType.DASHBOARD_CAMPAIGNS, FeatureType.CAMPAIGNS), UserRight.DASHBOARD_CAMPAIGNS_VIEW);
	}

	private static boolean sampleDashboardPermitted() {
		return permitted(EnumSet.of(FeatureType.DASHBOARD_SAMPLES, FeatureType.SAMPLES_LAB), UserRight.DASHBOARD_SAMPLES_VIEW);
	}

	private static boolean aefiDashboardPermitted() {
		return permitted(
			EnumSet.of(FeatureType.ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_MANAGEMENT),
			UserRight.DASHBOARD_ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_VIEW);
	}

	private static boolean gisDashboardPermitted() {
		return permitted(
			EnumSet.of(
				FeatureType.CASE_SURVEILANCE,
				FeatureType.CONTACT_TRACING,
				FeatureType.SAMPLES_LAB,
				FeatureType.ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_MANAGEMENT),
			new UserRight[] {
				UserRight.DASHBOARD_SURVEILLANCE_VIEW,
				UserRight.DASHBOARD_CONTACT_VIEW,
				UserRight.DASHBOARD_SAMPLES_VIEW,
				UserRight.DASHBOARD_ADVERSE_EVENTS_FOLLOWING_IMMUNIZATION_VIEW });
	}

	private static Set<String> initKnownViews() {
		final Set<String> views = new HashSet<>(
			Arrays.asList(
				TasksView.VIEW_NAME,
				CasesView.VIEW_NAME,
				ContactsView.VIEW_NAME,
				EventsView.VIEW_NAME,
				EventGroupDataView.VIEW_NAME,
				SamplesView.VIEW_NAME,
				EnvironmentsView.VIEW_NAME,
				CampaignsView.VIEW_NAME,
				CampaignDataView.VIEW_NAME,
				CampaignStatisticsView.VIEW_NAME,
				ReportsView.VIEW_NAME,
				StatisticsView.VIEW_NAME,
				PersonsView.VIEW_NAME,
				ExternalPersonDataListView.VIEW_NAME,
				ExternalPersonDataContainerView.VIEW_NAME,
				UsersView.VIEW_NAME,
				UserRolesView.VIEW_NAME,
				OutbreaksView.VIEW_NAME,
				RegionsView.VIEW_NAME,
				DistrictsView.VIEW_NAME,
				CommunitiesView.VIEW_NAME,
				FacilitiesView.VIEW_NAME,
				PointsOfEntryView.VIEW_NAME,
				ContinentsView.VIEW_NAME,
				SubcontinentsView.VIEW_NAME,
				CountriesView.VIEW_NAME,
				ExternalMessagesView.VIEW_NAME,
				TravelEntriesView.VIEW_NAME,
				ImmunizationsView.VIEW_NAME,
				SurveysView.VIEW_NAME,
				AefiView.VIEW_NAME));

		if (surveillanceDashboardPermitted()) {
			views.add(SurveillanceDashboardView.VIEW_NAME);
		}
		if (contactDashboardPermitted()) {
			views.add(ContactsDashboardView.VIEW_NAME);
		}
		if (campaignDashboardPermitted()) {
			views.add(CampaignDashboardView.VIEW_NAME);
		}

		if (sampleDashboardPermitted()) {
			views.add(SampleDashboardView.VIEW_NAME);
		}
		if (ClimateDashboardView.permitted()) {
			views.add(ClimateDashboardView.VIEW_NAME);
		}

		return views;
	}

}
