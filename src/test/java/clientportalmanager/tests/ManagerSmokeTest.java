package clientportalmanager.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;

@Listeners(Listener.class)
@Test(groups = {"Smoke", "Clientportal", "Regression"})
public class ManagerSmokeTest extends ClientBaseTest {

	String orgCode = ConfigReader.getClientOrgCode();
	String email = ConfigReader.getClientManagerUsername();
	String password = ConfigReader.getClientManagerPassword();

	@Test(priority = 1)
	@TestInfo(module = "Client Manager", description = "Login to Client Portal as Manager", priority = "Critical")
	public void login_As_Manager() throws InterruptedException {
		clientLogin.loginToClient(orgCode, email, password);
		Assert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview should load post-login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Overview", priority = "High")
	public void navigate_To_Manager_Overview() {
		managerOverview.clickManagerOverview();
		Assert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview page should load");
	}

	@Test(priority = 3, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Content Hub", priority = "High")
	public void navigate_To_Manager_Content_Hub() {
		managerContentHub.clickManagerContentHub();
		Assert.assertTrue(managerContentHub.isManagerContentHubPageLoaded(), "Manager Content Hub page should load");
	}

	@Test(priority = 4, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Assign Curriculums", priority = "High")
	public void navigate_To_Assign_Curriculums() {
		managerAssignCurriculums.clickManagerAssignCurriculums();
		Assert.assertTrue(managerAssignCurriculums.isManagerAssignCurriculumsPageLoaded(), "Assign Curriculums page should load");
	}

	@Test(priority = 5, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Assign Modules", priority = "High")
	public void navigate_To_Assign_Modules() {
		managerAssignModules.clickManagerAssignModules();
		Assert.assertTrue(managerAssignModules.isManagerAssignModulesPageLoaded(), "Assign Modules page should load");
	}

	@Test(priority = 6, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Users", priority = "High")
	public void navigate_To_Manager_Users() {
		managerUsers.clickManagerUsers();
		Assert.assertTrue(managerUsers.isManagerUsersPageLoaded(), "Manager Users page should load");
	}

	@Test(priority = 7, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to My Events", priority = "Medium")
	public void navigate_To_My_Events() {
		myEvents.clickManagerMyEvents();
		Assert.assertTrue(myEvents.isMyEventsPageLoaded(), "Manager My Events page should load");
	}

	@Test(priority = 8, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Trainer Performance", priority = "Medium")
	public void navigate_To_Trainer_Performance() {
		managerTrainers.clickTrainers();
		Assert.assertTrue(managerTrainers.isTrainersPageLoaded(), "Manager Trainers page should load");
	}

	@Test(priority = 9, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Certificates", priority = "Medium")
	public void navigate_To_Certificates() {
		managerCertificates.clickManagerCertificates();
		Assert.assertTrue(managerCertificates.isManagerCertificatesPageLoaded(), "Manager Certificates page should load");
	}

	@Test(priority = 10, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Training Record", priority = "Medium")
	public void navigate_To_Manager_Training_Record() {
		trainingRecordPage.clickTrainingRecord();
		Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Manager Training Record view should load");
	}

	@Test(priority = 11, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Reports & Analytics", priority = "Medium")
	public void navigate_To_Manager_Reports() {
		managerReportsAnalytics.clickManagerReports();
		Assert.assertTrue(managerReportsAnalytics.isManagerReportsPageLoaded(), "Manager Reports & Analytics page should load");
	}

	@Test(priority = 12, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Media Library", priority = "Medium")
	public void navigate_To_Manager_Media() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Media']]")).isEmpty()) {
			mediaPage.clickMedia();
			Assert.assertTrue(mediaPage.isPageLoaded(), "Manager Media Library page should load");
		}
	}

	@Test(priority = 13, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Duplicate Conflicts", priority = "Medium")
	public void navigate_To_Manager_Duplicate_Conflicts() {
		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Manager Duplicate Conflicts page should load");
	}

	@Test(priority = 14, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Support Tickets", priority = "Medium")
	public void navigate_To_Manager_Support_Tickets() {
		managerSupportTickets.clickSupportTickets();
		Assert.assertTrue(managerSupportTickets.isSupportTicketsPageLoaded(), "Manager Support Tickets page should load");
	}

	@Test(priority = 15, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Recovery Center", priority = "Medium")
	public void navigate_To_Manager_Recovery_Center() {
		managerRecoveryCenter.clickManagerRecoveryCenter();
		Assert.assertTrue(managerRecoveryCenter.isManagerRecoveryCenterPageLoaded(), "Manager Recovery Center page should load");
	}

	@Test(priority = 16, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Unified Profile & Privacy", priority = "Medium")
	public void navigate_To_Manager_Profile_And_Privacy() {
		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Manager Unified Profile & Privacy page should load");
	}

	@Test(priority = 17, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Navigate to Manager Settings", priority = "Low")
	public void navigate_To_Manager_Settings() {
		managerSettings.clickManagerSettings();
		Assert.assertTrue(managerSettings.isManagerSettingsPageLoaded(), "Manager Settings page should load");
	}

	@Test(priority = 18, dependsOnMethods = {"login_As_Manager"})
	@TestInfo(module = "Client Manager", description = "Logout from Client Portal as Manager", priority = "Critical")
	public void logout_As_Manager() {
		managerOverview.signOutFromClientPortal();
		Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Manager should return to /login after sign-out");
	}
}
