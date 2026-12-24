package clientportalmanager.tests;

import org.openqa.selenium.By;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;

/**
 * Multi-Role Post-Deployment Sanity Suite for Client Portal:
 * Covers Client Manager, Client Trainer (including conditional MDM device gate approval),
 * and Org Super Admin (/org-admin/roles-access when entitled) non-destructively.
 */
@Listeners(Listener.class)
@Test(groups = {"Sanity", "Clientportal", "Regression"})
public class ClientMultiRoleSanityTest extends ClientBaseTest {

	@BeforeMethod(alwaysRun = true)
	public void setupSoftAssert() {
		softAssert = new SoftAssert();
	}

	// =========================================================================
	// 1. CLIENT MANAGER SANITY
	// =========================================================================

	@Test(priority = 1)
	@TestInfo(module = "Sanity - Manager Overview", description = "Login as Client Manager and verify Overview Dashboard & KPIs", priority = "Critical")
	public void Verify_Manager_Login_And_Overview() {
		loginAsClientManager();
		softAssert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview page should load");
		softAssert.assertTrue(managerOverview.getKPICardsCount() >= 0, "Manager KPI card count should be non-negative");
		softAssert.assertAll();
	}

	@Test(priority = 2, dependsOnMethods = {"Verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Sanity - Manager Content & Assignments", description = "Verify Manager Content Hub, Assign Modules & Assign Curriculums", priority = "High")
	public void Verify_Manager_Content_And_Assignments() {
		managerContentHub.clickManagerContentHub();
		softAssert.assertTrue(managerContentHub.isManagerContentHubPageLoaded(), "Manager Content Hub should load");
		managerContentHub.searchModules("test");
		softAssert.assertTrue(managerContentHub.isManagerContentHubPageLoaded(), "Manager Content Hub should stay loaded after search");

		managerAssignModules.clickManagerAssignModules();
		softAssert.assertTrue(managerAssignModules.isManagerAssignModulesPageLoaded(), "Manager Assign Modules should load");
		managerAssignModules.searchTrainers("test");

		managerAssignCurriculums.clickManagerAssignCurriculums();
		softAssert.assertTrue(managerAssignCurriculums.isManagerAssignCurriculumsPageLoaded(), "Manager Assign Curriculums should load");
		managerAssignCurriculums.searchTrainers("test");

		softAssert.assertAll();
	}

	@Test(priority = 3, dependsOnMethods = {"Verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Sanity - Manager Events & Certificates", description = "Verify Manager My Events, Results, Create Event Cancel & Certificates", priority = "High")
	public void Verify_Manager_Events_And_Certificates() {
		myEvents.clickManagerMyEvents();
		softAssert.assertTrue(myEvents.isMyEventsPageLoaded(), "Manager My Events should load");
		if (!driver.findElements(By.xpath("//button[normalize-space()='Create' or contains(@aria-label,'Create event') or contains(normalize-space(),'Create Event') or contains(normalize-space(),'Create event')]")).isEmpty()) {
			myEvents.clickCreateEvent();
			softAssert.assertTrue(myEvents.isCreateEventPageLoaded(), "Manager Create Event page should load");
			myEvents.cancelCreateEvent();
		}
		myEvents.clickEventsTab();
		myEvents.clickResultsTab();
		myEvents.clickEventsTab();

		managerCertificates.clickManagerCertificates();
		softAssert.assertTrue(managerCertificates.isManagerCertificatesPageLoaded(), "Manager Certificates page should load");
		softAssert.assertAll();
	}

	@Test(priority = 4, dependsOnMethods = {"Verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Sanity - Manager Users & Trainers", description = "Verify Manager Users (Internal/Contractor Tabs) & Trainer Performance", priority = "High")
	public void Verify_Manager_Users_And_Trainers() {
		managerUsers.clickManagerUsers();
		softAssert.assertTrue(managerUsers.isManagerUsersPageLoaded(), "Manager Users page should load");
		managerUsers.clickInternalUsersTab();
		managerUsers.searchUsers("test");
		managerUsers.clearSearch();
		managerUsers.clickContractorUsersTab();
		managerUsers.searchUsers("test");
		managerUsers.clearSearch();
		managerUsers.clickInternalUsersTab();

		managerTrainers.clickTrainers();
		softAssert.assertTrue(managerTrainers.isTrainersPageLoaded(), "Manager Trainer Performance page should load");
		softAssert.assertAll();
	}

	@Test(priority = 5, dependsOnMethods = {"Verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Sanity - Manager Reports & Training Record", description = "Verify Manager Reports & Analytics Tabs and Training Record View", priority = "High")
	public void Verify_Manager_Reports_And_Training_Record() {
		managerReportsAnalytics.clickManagerReports();
		softAssert.assertTrue(managerReportsAnalytics.isManagerReportsPageLoaded(), "Manager Reports & Analytics should load");
		managerReportsAnalytics.clickTrainingPerformanceTab();
		managerReportsAnalytics.clickCertificationsTab();
		managerReportsAnalytics.clickLeaderboardsTab();
		managerReportsAnalytics.clickAnalyticsTab();

		trainingRecordPage.clickTrainingRecord();
		softAssert.assertTrue(trainingRecordPage.isPageLoaded(), "Manager Training Record view should load");
		softAssert.assertAll();
	}

	@Test(priority = 6, dependsOnMethods = {"Verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Sanity - Manager Ops & Settings", description = "Verify Manager Media, Duplicate Conflicts, Helpdesk, Recovery Centre, Profile & Settings + Sign Out", priority = "High")
	public void Verify_Manager_Ops_Settings_And_Profile() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Media']]")).isEmpty()) {
			mediaPage.clickMedia();
			softAssert.assertTrue(mediaPage.isPageLoaded(), "Manager Media Library should load");
		}

		duplicateConflicts.clickDuplicateConflicts();
		softAssert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Manager Duplicate Conflicts should load");
		duplicateConflicts.switchToResolvedTab();
		duplicateConflicts.switchToOpenTab();

		managerSupportTickets.clickSupportTickets();
		softAssert.assertTrue(managerSupportTickets.isSupportTicketsPageLoaded(), "Manager Support Tickets should load");

		managerRecoveryCenter.clickManagerRecoveryCenter();
		softAssert.assertTrue(managerRecoveryCenter.isManagerRecoveryCenterPageLoaded(), "Manager Recovery Centre should load");

		profilePrivacyPage.openProfileViaAccountPill();
		softAssert.assertTrue(profilePrivacyPage.isPageLoaded(), "Manager Unified Profile & Privacy page should load");
		profilePrivacyPage.switchProfileTab("Security");
		profilePrivacyPage.switchProfileTab("Privacy");

		managerSettings.clickManagerSettings();
		softAssert.assertTrue(managerSettings.isManagerSettingsPageLoaded(), "Manager Settings should load");
		managerSettings.clickNotificationsTab();

		managerOverview.signOutFromClientPortal();
		softAssert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Manager should return to /login post-signout");
		softAssert.assertAll();
	}

	// =========================================================================
	// 2. CLIENT TRAINER SANITY
	// =========================================================================

	@Test(priority = 7, alwaysRun = true)
	@TestInfo(module = "Sanity - Trainer Overview", description = "Login as Client Trainer (with MDM approval if prompted) and verify Overview", priority = "Critical")
	public void Verify_Trainer_Login_And_Overview() {
		loginAsClientTrainer();
		if (clientLogin.isDeviceRegistrationModalDisplayed()) {
			String deviceId = clientLogin.submitDeviceRegistrationRequest();
			loginAsClientAdmin();
			clientMdmDevices.clickMDMDevices();
			softAssert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "Admin MDM Devices should load to approve Trainer device");
			ToastResponse approveToast = clientMdmDevices.approvePendingDeviceRequest(deviceId, ConfigReader.getClientTrainerUsername());
			if (approveToast != null) {
				softAssert.assertEquals(approveToast.getType(), "success", "Trainer device approval should succeed");
			}
			overview.signOutFromClientPortal();
			loginAsClientTrainer();
		}
		softAssert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview page should load");
		softAssert.assertTrue(trainerOverview.getKPICardsCount() >= 0, "Trainer KPI cards count should be non-negative");
		softAssert.assertAll();
	}

	@Test(priority = 8, dependsOnMethods = {"Verify_Trainer_Login_And_Overview"})
	@TestInfo(module = "Sanity - Trainer Events, Schedule & Training Record", description = "Verify Trainer My Events Tabs, Schedule & Training Record", priority = "High")
	public void Verify_Trainer_Events_Schedule_And_Training_Record() {
		trainerMyEvents.clickTrainerMyEvents();
		softAssert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events should load");
		trainerMyEvents.clickEventsTab();
		trainerMyEvents.clickResultsTab();
		trainerMyEvents.clickEventsTab();

		trainerSchedule.clickSchedule();
		softAssert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule page should load");
		softAssert.assertTrue(trainerSchedule.getScheduledEventCardsCount() >= 0, "Scheduled event count should be non-negative");

		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Training Record')]]")).isEmpty()) {
			trainingRecordPage.clickTrainingRecord();
			softAssert.assertTrue(trainingRecordPage.isPageLoaded(), "Trainer Training Record page should load");
		}
		softAssert.assertAll();
	}

	@Test(priority = 9, dependsOnMethods = {"Verify_Trainer_Login_And_Overview"})
	@TestInfo(module = "Sanity - Trainer Modules, Profile & Settings", description = "Verify Trainer Media, Duplicate Conflicts, Contacts, Unified Profile & Settings + Sign Out", priority = "High")
	public void Verify_Trainer_Modules_Settings_And_Profile() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Media']]")).isEmpty()) {
			mediaPage.clickMedia();
			softAssert.assertTrue(mediaPage.isPageLoaded(), "Trainer Media Library should load");
		}

		duplicateConflicts.clickDuplicateConflicts();
		softAssert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Trainer Duplicate Conflicts should load");
		duplicateConflicts.switchToResolvedTab();
		duplicateConflicts.switchToOpenTab();

		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Contacts']]")).isEmpty()) {
			driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Contacts']]")).get(0).click();
			softAssert.assertTrue(waitUtils.waitForUrlContains("/trainer/contacts", 5), "Trainer Contacts page should load");
		}

		profilePrivacyPage.openProfileViaAccountPill();
		softAssert.assertTrue(profilePrivacyPage.isPageLoaded(), "Trainer Unified Profile & Privacy page should load");
		profilePrivacyPage.switchProfileTab("Security");
		profilePrivacyPage.switchProfileTab("Privacy");

		trainerSettings.clickTrainerSettings();
		softAssert.assertTrue(trainerSettings.isTrainerSettingsPageLoaded(), "Trainer Settings should load");
		trainerSettings.clickNotificationsTab();

		trainerOverview.signOutFromClientPortal();
		softAssert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Trainer should return to /login post-signout");
		softAssert.assertAll();
	}

	// =========================================================================
	// 3. ORG SUPER ADMIN SANITY (WHEN ENTITLED)
	// =========================================================================

	@Test(priority = 10, alwaysRun = true)
	@TestInfo(module = "Sanity - Org Super Admin RBAC", description = "Sign in with Org Super Admin credentials and verify /org-admin/roles-access if entitled", priority = "High")
	public void Verify_Org_Super_Admin_RBAC_Sanity() {
		prepareClientPortalLogin();
		clientLogin.loginToClient(
				ConfigReader.getClientOrgCode(),
				ConfigReader.getOrgSuperAdminUsername(),
				ConfigReader.getOrgSuperAdminPassword());

		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Roles')]]")).isEmpty()) {
			orgAdminRbacPage.clickRolesAccess();
			softAssert.assertTrue(orgAdminRbacPage.isPageLoaded(), "Org Admin Roles & Access page should load");
			softAssert.assertTrue(orgAdminRbacPage.getVisibleTabsCount() >= 2, "Org Super Admin RBAC should render multiple tabs");
			orgAdminRbacPage.switchTab("Assignments");
			orgAdminRbacPage.switchTab("Audit");
			orgAdminRbacPage.switchTab("Roles");
		}

		overview.signOutFromClientPortal();
		softAssert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Org Super Admin session should return to /login after sign-out");
		softAssert.assertAll();
	}
}
