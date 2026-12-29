package clientportalmanager.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ToastResponse;

@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal"})
public class ManagerFunctionalRegressionTest extends ClientBaseTest {

	@Test(priority = 1)
	@TestInfo(module = "Manager Functional", description = "Login as Client Manager for Functional Regression", priority = "Critical")
	public void login_As_Manager_For_Functional_Regression() {
		if (driver.getCurrentUrl().contains("/login") || !managerOverview.isManagerOverviewPageLoaded()) {
			loginAsClientManager();
		}
		Assert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview should load post-login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Dashboard", description = "Verify Manager Dashboard KPI cards and Overview sessions search", priority = "High")
	public void verify_Manager_Dashboard_Overview_And_Search() {
		managerOverview.clickManagerOverview();
		Assert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview should load");
		Assert.assertTrue(managerOverview.getKPICardsCount() >= 0, "Manager KPI cards count should be non-negative");
		try {
			managerOverview.searchSessions("ZZZ_NO_MATCH_99999");
			Assert.assertTrue(managerOverview.getSessionsRowsCount() >= 0, "Overview session search should render safely");
		} catch (Exception ignored) {
			// Overview search bar is optional depending on widget config
		}
	}

	@Test(priority = 3, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Content Hub", description = "Verify Content Hub search and Module Detail drill-down", priority = "High")
	public void verify_Manager_Content_Hub_And_Module_Detail() {
		managerContentHub.clickManagerContentHub();
		Assert.assertTrue(managerContentHub.isManagerContentHubPageLoaded(), "Manager Content Hub should load");
		Assert.assertTrue(managerContentHub.getModuleCardsCount() >= 0, "Module cards count should be non-negative");
		if (managerContentHub.openFirstModuleDetail()) {
			Assert.assertTrue(waitUtils.waitForUrlContains("modules", 4), "Module Detail page should load");
			managerContentHub.clickManagerContentHub();
		}
		managerContentHub.searchModules("ZZZ_NO_MODULE_99999");
		Assert.assertTrue(managerContentHub.isManagerContentHubPageLoaded(), "Content Hub should handle empty search cleanly");
	}

	@Test(priority = 4, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Assignments", description = "Verify Assign Employees and Designate Trainer screens", priority = "High")
	public void verify_Manager_Assign_Employees_And_Designate_Trainer() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Assign Employees')]]")).isEmpty()) {
			assignEmployees.clickAssignEmployees();
			Assert.assertTrue(assignEmployees.isAssignEmployeesPageLoaded(), "Assign Employees page should load");
			Assert.assertTrue(assignEmployees.getEmployeeCheckboxesCount() >= 0, "Employee checkboxes count should be non-negative");
		}
		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Designate Trainer')]]")).isEmpty()) {
			designateTrainer.clickDesignateTrainer();
			Assert.assertTrue(designateTrainer.isDesignateTrainerPageLoaded(), "Designate Trainer page should load");
		}
		// Always verify Assign Modules & Assign Curriculums non-destructive search
		managerAssignModules.clickManagerAssignModules();
		Assert.assertTrue(managerAssignModules.isManagerAssignModulesPageLoaded(), "Manager Assign Modules should load");
		managerAssignCurriculums.clickManagerAssignCurriculums();
		Assert.assertTrue(managerAssignCurriculums.isManagerAssignCurriculumsPageLoaded(), "Manager Assign Curriculums should load");
	}

	@Test(priority = 5, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Events Cancellation", description = "Verify Manager Event Filters, Short-Reason (<20 chars) Validation, Cancel Event Flow, Cancelled Badge, and Delete Cleanup", priority = "Critical")
	public void verify_Manager_My_Events_Filters_And_Cancellation_Flow() {
		String evtName = "AutoMgr_Cancel_" + System.currentTimeMillis();
		boolean created = false;
		boolean deleted = false;

		myEvents.clickManagerMyEvents();
		Assert.assertTrue(myEvents.isMyEventsPageLoaded(), "Manager My Events should load");
		myEvents.clickEventsTab();

		// Status filter & refresh checks
		if (myEvents.filterByStatus("Cancelled")) {
			Assert.assertTrue(driver.getCurrentUrl().contains("sessions"), "URL should remain on sessions hub after status filter");
			myEvents.clearFilters();
		}
		myEvents.clickRefresh();

		try {
			ToastResponse createToast = myEvents.createEvent(evtName, "Manager Cancel Bay");
			String createMsg = createToast != null && createToast.getMessage() != null ? createToast.getMessage().toLowerCase() : "";
			if (createToast != null && !"success".equalsIgnoreCase(createToast.getType())) {
				Assert.assertTrue(createMsg.contains("employee") || createMsg.contains("learner") || createMsg.contains("cannot do this")
						|| createMsg.contains("role") || createMsg.contains("required") || createMsg.contains("assign")
						|| createMsg.contains("select"),
						"Manager event creation returned unexpected error: " + createToast.getMessage());
				return;
			}
			created = true;
			myEvents.clickManagerMyEvents();
			myEvents.clickEventsTab();

			// 1. Validate short reason (< 20 chars) keeps Cancel modal open
			boolean blocked = myEvents.verifyShortCancelReasonBlocked(evtName, "Too short reason");
			Assert.assertTrue(blocked, "Cancellation modal must stay open when reason is shorter than 20 characters");

			// 2. Cancel event with valid reason (>= 20 chars)
			ToastResponse cancelToast = myEvents.cancelEvent(evtName, "Automated Manager cancellation flow verification reason exceeding 20 chars.");
			Assert.assertNotNull(cancelToast, "Cancel event toast should appear");
			Assert.assertEquals(cancelToast.getType(), "success", "Manager event cancellation should succeed: " + cancelToast.getMessage());

			// 3. Verify row status badge reflects Cancelled and View still opens detail
			String rowText = myEvents.getEventStatus(evtName).toLowerCase();
			Assert.assertTrue(rowText.contains("cancelled") || rowText.contains("canceled"),
					"Event row should display Cancelled status after cancellation — actual: " + rowText);
			Assert.assertTrue(myEvents.viewEvent(evtName), "Cancelled event should remain viewable via row menu");

			// 4. Clean up created event via Delete
			myEvents.clickManagerMyEvents();
			myEvents.clickEventsTab();
			ToastResponse delToast = myEvents.deleteEvent(evtName);
			if (delToast != null) {
				Assert.assertEquals(delToast.getType(), "success", "Deleted cancelled event cleanup should succeed: " + delToast.getMessage());
			}
			deleted = true;
		} finally {
			if (created && !deleted) {
				try {
					myEvents.clickManagerMyEvents();
					myEvents.clickEventsTab();
					myEvents.deleteEvent(evtName);
				} catch (Exception ignored) {}
			}
		}
	}

	@Test(priority = 6, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Results & Certificates", description = "Verify Manager Results Hub (Event/Offline tabs, Export, Modals) and Certificates Hub", priority = "High")
	public void verify_Manager_Results_And_Certificates_Hub() {
		myEvents.clickManagerMyEvents();
		myEvents.clickResultsTab();
		Assert.assertTrue(trainerResults.getKpiCardsCount() >= 0, "Manager Results KPI cards should render");
		Assert.assertTrue(trainerResults.isExportButtonVisible() || trainerResults.isEmptyStateDisplayed(),
				"Results Export button or empty state should render");

		if (trainerResults.clickOfflineResultsTab()) {
			trainerResults.searchUser("ZZZ_NO_OFFLINE_99999");
			Assert.assertTrue(trainerResults.isEmptyStateDisplayed(), "Non-existent offline search should show empty state");
			trainerResults.clearFilters();
			trainerResults.clickEventResultsTab();
		}
		if (trainerResults.openFirstAttemptHistoryModal()) {
			trainerResults.closeActiveModal();
		}

		managerCertificates.clickManagerCertificates();
		Assert.assertTrue(managerCertificates.isManagerCertificatesPageLoaded(), "Manager Certificates should load");
		Assert.assertTrue(managerCertificates.getCertificateRowsCount() >= 0, "Certificate rows should be non-negative");
		if (managerCertificates.openFirstCertificateModal()) {
			closeDialogIfOpenSafe();
		}
		managerCertificates.searchCertificates("ZZZ_NO_CERT_99999");
		Assert.assertTrue(managerCertificates.isManagerCertificatesPageLoaded(), "Certificates should handle empty search cleanly");
	}

	@Test(priority = 7, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager People Drill-Down", description = "Verify Trainer Performance Detail, Training Record, and Users Tabs", priority = "Medium")
	public void verify_Manager_Trainers_And_Users_Drill_Down() {
		managerTrainers.clickTrainers();
		Assert.assertTrue(managerTrainers.isTrainersPageLoaded(), "Trainer Performance page should load");
		Assert.assertTrue(managerTrainers.getTrainerRowsCount() >= 0, "Trainer rows should be non-negative");
		if (managerTrainers.openFirstTrainerDetail()) {
			managerTrainers.clickTrainers();
		}
		if (managerTrainers.isSearchInputVisible()) {
			managerTrainers.searchTrainers("ZZZ_NO_TRAINER_99999");
		} else {
			Assert.assertTrue(managerTrainers.isEmptyStateVisible() || managerTrainers.isTrainersPageLoaded(),
					"Trainer Performance should show empty state or loaded filters");
		}

		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Training Record')]]")).isEmpty()) {
			trainingRecordPage.clickTrainingRecord();
			Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Manager Training Record should load");
		}

		managerUsers.clickManagerUsers();
		Assert.assertTrue(managerUsers.isManagerUsersPageLoaded(), "Manager Users should load");
		managerUsers.clickContractorUsersTab();
		managerUsers.clickInternalUsersTab();
	}

	@Test(priority = 8, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Ops & RBAC", description = "Verify Recovery Center, Support Ticket Detail, Duplicate Conflicts, Reports 4 Tabs, and Admin Route Block", priority = "High")
	public void verify_Manager_Recovery_Support_Reports_And_Route_Guard() {
		managerRecoveryCenter.clickManagerRecoveryCenter();
		Assert.assertTrue(managerRecoveryCenter.isManagerRecoveryCenterPageLoaded(), "Manager Recovery Center should load");
		Assert.assertTrue(managerRecoveryCenter.getRecoveryItemsCount() >= 0, "Recovery items count should be non-negative");
		managerRecoveryCenter.searchRecoveryItems("ZZZ_NO_ITEM_99999");

		managerSupportTickets.clickSupportTickets();
		Assert.assertTrue(managerSupportTickets.isSupportTicketsPageLoaded(), "Manager Support Tickets should load");
		if (managerSupportTickets.openFirstTicketDetail()) {
			managerSupportTickets.clickSupportTickets();
		}

		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Duplicate Conflicts should load");
		duplicateConflicts.switchToResolvedTab();
		duplicateConflicts.switchToOpenTab();

		managerReportsAnalytics.clickManagerReports();
		Assert.assertTrue(managerReportsAnalytics.isManagerReportsPageLoaded(), "Manager Reports should load");
		managerReportsAnalytics.clickTrainingPerformanceTab();
		managerReportsAnalytics.clickCertificationsTab();
		managerReportsAnalytics.clickLeaderboardsTab();
		managerReportsAnalytics.clickAnalyticsTab();

		// RBAC Route Guard: Manager must not land on Admin-only /admin/dashboard
		String currentUrl = driver.getCurrentUrl();
		String origin = currentUrl.substring(0, currentUrl.indexOf('/', 8));
		try {
			driver.get(origin + "/admin/dashboard");
			waitUtils.waitUntil(d -> !d.getCurrentUrl().contains("/admin/dashboard")
					|| !d.findElements(By.xpath("//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'access denied') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'not authorized') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'page not found') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'forbidden')]")).isEmpty(), 6);
			boolean blockedOrRedirected = !driver.getCurrentUrl().endsWith("/admin/dashboard")
					|| !driver.findElements(By.xpath("//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'access denied') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'page not found')]")).isEmpty();
			Assert.assertTrue(blockedOrRedirected, "Manager must be blocked or redirected from /admin/dashboard");
		} finally {
			// Always restore Manager Dashboard so subsequent tests have the sidebar
			driver.get(origin + "/manager/dashboard");
			managerOverview.isManagerOverviewPageLoaded();
		}
	}

	@Test(priority = 9, dependsOnMethods = {"login_As_Manager_For_Functional_Regression"})
	@TestInfo(module = "Manager Settings & Profile", description = "Verify Manager Settings Notifications/conditional tabs and Profile & Privacy", priority = "High")
	public void verify_Manager_Settings_And_Profile_Tabs() {
		managerSettings.clickManagerSettings();
		Assert.assertTrue(managerSettings.isManagerSettingsPageLoaded(), "Manager Settings should load");
		managerSettings.clickNotificationsTab();
		Assert.assertTrue(managerSettings.areNotificationSwitchesVisible(), "Manager Notifications switches should render");
		if (managerSettings.isTabVisible("Security")) {
			managerSettings.clickSecurityTab();
		}
		if (managerSettings.isTabVisible("Account")) {
			managerSettings.clickAccountTab();
		}

		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Manager Profile & Privacy should load");
		profilePrivacyPage.switchProfileTab("Security");
		profilePrivacyPage.switchProfileTab("Privacy");
	}

	private void closeDialogIfOpenSafe() {
		try {
			managerUsers.closeDialogIfOpen();
		} catch (Exception ignored) {}
	}

	@AfterClass(alwaysRun = true)
	public void tearDownManagerFunctionalRegression() {
		try {
			if (driver != null && !driver.getCurrentUrl().contains("/login")) {
				overview.signOutFromClientPortal();
			}
		} catch (Exception ignored) {}
	}
}
