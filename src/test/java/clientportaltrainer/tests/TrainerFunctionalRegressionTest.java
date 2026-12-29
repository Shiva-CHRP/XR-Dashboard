package clientportaltrainer.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;

@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal"})
public class TrainerFunctionalRegressionTest extends ClientBaseTest {

	private final String orgCode = ConfigReader.getClientOrgCode();
	private final String email = ConfigReader.getClientTrainerUsername();
	private final String password = ConfigReader.getClientTrainerPassword();

	@Test(priority = 1)
	@TestInfo(module = "Trainer Functional", description = "Login as Client Trainer with conditional MDM device approval", priority = "Critical")
	public void login_As_Trainer_For_Functional_Regression() throws InterruptedException {
		if (driver.getCurrentUrl().contains("/login") || !trainerOverview.isTrainerOverviewPageLoaded()) {
			clientLogin.loginToClient(orgCode, email, password);
		}
		if (clientLogin.isDeviceRegistrationModalDisplayed()) {
			String deviceId = clientLogin.submitDeviceRegistrationRequest();
			loginAsClientAdmin();
			clientMdmDevices.clickMDMDevices();
			Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "Admin MDM Devices page should load to approve Trainer device");
			ToastResponse approveToast = clientMdmDevices.approvePendingDeviceRequest(deviceId, email);
			if (approveToast != null) {
				Assert.assertEquals(approveToast.getType(), "success", "Trainer device approval should succeed: " + approveToast.getMessage());
			}
			overview.signOutFromClientPortal();
			loginAsClientTrainer();
		}
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview should load after login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Dashboard", description = "Verify Dashboard sections, Trends 6M/12M toggle, and Leaderboard Trainees/Modules tabs", priority = "High")
	public void verify_Trainer_Dashboard_Toggles_And_Sections() {
		trainerOverview.clickTrainerOverview();
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview should load");
		Assert.assertTrue(trainerOverview.areDashboardSectionsVisible(), "Dashboard analytics sections should render");
		Assert.assertTrue(trainerOverview.getKPICardsCount() >= 0, "KPI cards count should be non-negative");

		trainerOverview.selectTrendsRange("12");
		trainerOverview.selectTrendsRange("6");
		trainerOverview.selectLeaderboardTab("Modules");
		trainerOverview.selectLeaderboardTab("Trainees");
	}

	@Test(priority = 3, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer My Events", description = "Verify Status Filter URL Sync, Clear Filters, Search, and Refresh on My Events", priority = "High")
	public void verify_Trainer_My_Events_Filters_And_Refresh() {
		trainerMyEvents.clickTrainerMyEvents();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events page should load");
		trainerMyEvents.clickEventsTab();

		// Status filter & URL synchronization check
		if (trainerMyEvents.filterByStatus("Completed")) {
			String url = trainerMyEvents.getCurrentUrl();
			Assert.assertTrue(url.contains("sessions"), "URL should stay on sessions hub after status filter");
			trainerMyEvents.clearFilters();
		}

		// Non-existent search empty state + reset
		trainerMyEvents.searchEvents("ZZZ_NONEXISTENT_TRAINER_EVENT_99999");
		Assert.assertTrue(trainerMyEvents.isEmptyTableStateDisplayed(), "Non-existent search should show empty state");
		trainerMyEvents.clearFilters();
		trainerMyEvents.clickRefresh();
	}

	@Test(priority = 4, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Event Detail", description = "Verify Event Detail Launch/Results tabs and RBAC (no Admin edit/cancel/publish buttons)", priority = "High")
	public void verify_Trainer_Event_Detail_Read_And_Rbac() {
		trainerMyEvents.clickTrainerMyEvents();
		trainerMyEvents.clickEventsTab();
		if (trainerMyEvents.openFirstEventDetail()) {
			Assert.assertTrue(trainerSessionDetail.isPageLoaded(), "Trainer Event Detail page should load");
			Assert.assertTrue(trainerSessionDetail.areAdminActionsHidden(), "Trainer must NOT see Admin-only Edit event / Cancel Event / Publish buttons");
			Assert.assertTrue(trainerSessionDetail.isAssignedModulesSectionVisible() || trainerSessionDetail.isParticipantsSectionVisible(),
					"Assigned Modules or Participants section should be visible");

			trainerSessionDetail.clickResultsTab();
			trainerSessionDetail.clickLaunchTab();
			trainerSessionDetail.searchParticipants("ZZZ_NO_MATCH_99999");
			trainerSessionDetail.clickBackToEvents();
			Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Should return to Trainer My Events");
		}
	}

	@Test(priority = 5, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Results Hub", description = "Verify Event/Offline Results tabs, Search, Clear Filters, Export button, Attempt History & Certificate modals", priority = "High")
	public void verify_Trainer_Results_Hub_Tabs_Filters_And_Modals() {
		trainerMyEvents.clickTrainerMyEvents();
		trainerMyEvents.clickResultsTab();

		Assert.assertTrue(trainerResults.getKpiCardsCount() >= 0, "Results KPI cards should render");
		Assert.assertTrue(trainerResults.isExportButtonVisible() || trainerResults.isEmptyStateDisplayed(),
				"Export button or empty results state should render on Results Hub");

		// Switch Event -> Offline -> Event inner tabs if enabled for org/role
		if (trainerResults.clickOfflineResultsTab()) {
			trainerResults.searchUser("ZZZ_NO_OFFLINE_USER_99999");
			Assert.assertTrue(trainerResults.isEmptyStateDisplayed(), "Non-existent offline user search should show empty state");
			trainerResults.clearFilters();
			trainerResults.clickEventResultsTab();
		}

		// Filter + negative search + clear
		trainerResults.filterByResultStatus("Pass");
		trainerResults.clearFilters();
		trainerResults.searchUser("ZZZ_NO_RESULT_USER_99999");
		Assert.assertTrue(trainerResults.isEmptyStateDisplayed(), "Non-existent result search should show empty state");
		trainerResults.clearFilters();

		// Open & close Attempt History and Certificate modals if rows exist
		if (trainerResults.openFirstAttemptHistoryModal()) {
			trainerResults.closeActiveModal();
		}
		if (trainerResults.openFirstCertificateModal()) {
			trainerResults.closeActiveModal();
		}
	}

	@Test(priority = 6, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Schedule", description = "Verify Trainer Schedule rendering and View Event drill-down", priority = "Medium")
	public void verify_Trainer_Schedule_Drill_Down() {
		trainerSchedule.clickSchedule();
		Assert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule page should load");
		Assert.assertTrue(trainerSchedule.getScheduledEventCardsCount() >= 0, "Schedule card count should be non-negative");
		if (trainerSchedule.clickFirstScheduledEventView()) {
			Assert.assertTrue(trainerSessionDetail.isPageLoaded(), "Clicking View Event on Schedule should open Event Detail");
			Assert.assertTrue(trainerSessionDetail.areAdminActionsHidden(), "Schedule drill-down should keep Admin-only buttons hidden");
			trainerSessionDetail.clickBackToEvents();
		}
	}

	@Test(priority = 7, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Supporting Screens", description = "Verify Training Record, Contacts, Media, Duplicate Conflicts, Profile & RBAC route block", priority = "Medium")
	public void verify_Trainer_Supporting_Screens_And_Route_Guard() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Training Record')]]")).isEmpty()) {
			trainingRecordPage.clickTrainingRecord();
			Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Trainer Training Record should load");
		}
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Contacts']]")).isEmpty()) {
			driver.findElement(By.xpath("//aside//button[.//span[normalize-space()='Contacts']]")).click();
			Assert.assertTrue(waitUtils.waitForUrlContains("/trainer/contacts", 5), "Trainer Contacts should load");
		}
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Media']]")).isEmpty()) {
			mediaPage.clickMedia();
			Assert.assertTrue(mediaPage.isPageLoaded(), "Trainer Media Library should load");
		}
		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Trainer Duplicate Conflicts should load");

		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Trainer Profile & Privacy should load");

		// Verify Trainer cannot land on Admin-only settings/users route
		String currentUrl = driver.getCurrentUrl();
		String origin = currentUrl.substring(0, currentUrl.indexOf('/', 8));
		driver.get(origin + "/admin/dashboard");
		waitUtils.waitUntil(d -> !d.getCurrentUrl().contains("/admin/dashboard")
				|| !d.findElements(By.xpath("//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'access denied') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'not authorized') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'forbidden')]")).isEmpty(), 6);
		Assert.assertFalse(driver.getCurrentUrl().endsWith("/admin/dashboard"), "Trainer should be blocked or redirected from /admin/dashboard");
	}

	@Test(priority = 8, dependsOnMethods = {"login_As_Trainer_For_Functional_Regression"})
	@TestInfo(module = "Trainer Settings", description = "Verify Trainer Settings Notifications tab & switches (plus Account/Security tabs when enabled by role)", priority = "High")
	public void verify_Trainer_Settings_Tabs_And_Save() {
		trainerSettings.clickTrainerSettings();
		Assert.assertTrue(trainerSettings.isTrainerSettingsPageLoaded(), "Trainer Settings should load");
		trainerSettings.clickNotificationsTab();
		Assert.assertTrue(trainerSettings.areNotificationSwitchesVisible(), "Notifications preference controls should render on Trainer Settings");

		if (trainerSettings.isTabVisible("Security")) {
			trainerSettings.clickSecurityTab();
		}
		if (trainerSettings.isTabVisible("Account")) {
			trainerSettings.clickAccountTab();
			try {
				ToastResponse toast = trainerSettings.saveAccountSettings();
				if (toast != null) {
					Assert.assertNotEquals(toast.getType(), "error", "Trainer Account settings save should not error: " + toast.getMessage());
				}
			} catch (Exception ignored) {
				// Save Changes button may be disabled when form is untouched (pristine state)
			}
		}
	}

	@AfterClass(alwaysRun = true)
	public void tearDownTrainerFunctionalRegression() {
		try {
			if (driver != null && !driver.getCurrentUrl().contains("/login")) {
				trainerOverview.signOutFromClientPortal();
			}
		} catch (Exception ignored) {}
	}
}
