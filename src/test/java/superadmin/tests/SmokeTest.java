package superadmin.tests;

import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;
import superadmin.utils.ConfigReader;

@Listeners(Listener.class)
@Test(groups = {"Smoke", "Superadmin", "Regression"})
public class SmokeTest extends BaseTest {
	String username = ConfigReader.getUsername();
	String password = ConfigReader.getPassword();

	@Test(priority = 1)
	@TestInfo(module = "Login", description = "Login using valid Email and Password", priority = "Critical")
	public void login_With_Valid_Credintials() throws InterruptedException {
		loginPage.enterUsername(username);
		loginPage.enterPassword(password);
		loginPage.clickLogin();
		loginPage.dashboardName();
		Assert.assertTrue(loginPage.isDashboardLoaded(), "Governance Dashboard should load post-login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Organizations", description = "Navigate to Organizations screen", priority = "High")
	public void navigate_To_Organizations() {
		organizationPage.clickOrganizations();
		waitUtils.waitForUrlContains("/super-admin/organizations", 5);
		Assert.assertTrue(organizationPage.isPageLoaded(), "Organizations page should load");
	}

	@Test(priority = 3, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Organisation Applications", description = "Navigate to Organisation Applications screen", priority = "High")
	public void navigate_To_Org_Applications() {
		orgApplications.clickApplications();
		Assert.assertTrue(orgApplications.isPageLoaded(), "Organisation Applications page should load");
	}

	@Test(priority = 4, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Developer Management", description = "Navigate to Developers screen", priority = "High")
	public void navigate_To_Developers() {
		developers.clickDevelopers();
		Assert.assertTrue(developers.isPageLoaded(), "Developers page should load");
	}

	@Test(priority = 5, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Module Review Queue", description = "Navigate to Module Review Queue screen", priority = "High")
	public void navigate_To_Module_Review_Queue() {
		reviewQueue.clickReviewQueue();
		waitUtils.waitForUrlContains("/modules/review", 5);
		Assert.assertTrue(reviewQueue.isPageLoaded(), "Module Review Queue page should load");
	}

	@Test(priority = 6, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Module Catalogue", description = "Navigate to Module Catalogue screen", priority = "High")
	public void navigate_To_Module_Catalogue() {
		moduleCatalogue.clickModuleCatalogue();
		Assert.assertTrue(moduleCatalogue.isPageLoaded(), "Module Catalogue page should load");
	}

	@Test(priority = 7, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Catalogue", description = "Navigate to Curriculum Catalogue screen", priority = "High")
	public void navigate_To_Curriculum_Catalogue() {
		curriculumCatalogue.clickCurriculumCatalogue();
		Assert.assertTrue(curriculumCatalogue.isPageLoaded(), "Curriculum Catalogue page should load");
	}

	@Test(priority = 8, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Super Admin eLearning", description = "Navigate to eLearning Courses screen", priority = "Medium")
	public void navigate_To_Elearning_Courses() {
		elearningCourses.clickElearningCourses();
		Assert.assertTrue(elearningCourses.isPageLoaded(), "eLearning Courses page should load");
	}

	@Test(priority = 9, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Question Bank", description = "Navigate to Question Bank screen", priority = "Medium")
	public void navigate_To_Question_Bank() {
		questionBank.clickQuestionBank();
		Assert.assertTrue(questionBank.isPageLoaded(), "Question Bank page should load");
	}

	@Test(priority = 10, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Assessments", description = "Navigate to Assessments screen", priority = "Medium")
	public void navigate_To_Assessments() {
		assessments.clickAssessments();
		Assert.assertTrue(assessments.isPageLoaded(), "Assessments page should load");
	}

	@Test(priority = 11, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Super Admin Integration Hub", description = "Navigate to Integration Hub screen", priority = "Medium")
	public void navigate_To_Integration_Hub() {
		integrationHub.clickIntegrationHub();
		Assert.assertTrue(integrationHub.isPageLoaded(), "Integration Hub page should load");
	}

	@Test(priority = 12, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Super Admin Product Templates", description = "Navigate to Product Templates screen", priority = "Medium")
	public void navigate_To_Product_Templates() {
		productTemplates.clickProductTemplates();
		Assert.assertTrue(productTemplates.isPageLoaded(), "Product Templates page should load");
	}

	@Test(priority = 13, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "ServiceNotices", description = "Navigate to Service Notices screen", priority = "Medium")
	public void navigate_To_Service_Notices() {
		serviceNotices.clickServiceNotices();
		Assert.assertTrue(serviceNotices.isPageLoaded(), "Service Notices page should load");
	}

	@Test(priority = 14, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "License Management", description = "Navigate to License Management screen", priority = "High")
	public void navigate_To_License_Management() {
		license.clickLicense();
		Assert.assertTrue(license.isPageLoaded(), "License Management page should load");
	}

	@Test(priority = 15, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "MDM Devices", description = "Navigate to MDM Devices screen", priority = "Medium")
	public void navigate_To_MDM_Devices() {
		mdmDevices.clickMDMDevices();
		Assert.assertTrue(mdmDevices.isPageLoaded(), "MDM Devices page should load");
	}

	@Test(priority = 16, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Organization Sync", description = "Navigate to Organization Sync Center screen", priority = "Medium")
	public void navigate_To_Organization_Sync() {
		organizationSync.clickOrganizationSync();
		Assert.assertTrue(organizationSync.isPageLoaded(), "Organization Sync Center page should load");
	}

	@Test(priority = 17, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Offline Portal Releases", description = "Navigate to Offline Portal Releases screen", priority = "Medium")
	public void navigate_To_Offline_Portal_Releases() {
		offlinePortalRelease.clickOfflinePortalRelease();
		Assert.assertTrue(offlinePortalRelease.isPageLoaded(), "Offline Portal Releases page should load");
	}

	@Test(priority = 18, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "System Health", description = "Navigate to System Health screen", priority = "High")
	public void navigate_To_System_Health() {
		systemHealth.clickSystemHealth();
		Assert.assertTrue(systemHealth.isPageLoaded(), "System Health page should load");
	}

	@Test(priority = 19, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Audit Logs", description = "Navigate to Audit Logs screen", priority = "Medium")
	public void navigate_To_Audit_Logs() {
		auditLog.clickAuditLog();
		Assert.assertTrue(auditLog.isPageLoaded(), "Audit Logs page should load");
	}

	@Test(priority = 20, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Support Center", description = "Navigate to Support Center screen", priority = "Medium")
	public void navigate_To_Support_Center() {
		support.clickSupport();
		Assert.assertTrue(support.isPageLoaded(), "Support Center page should load");
	}

	@Test(priority = 21, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Super Admin Recovery Centre", description = "Navigate to Recovery Centre screen", priority = "Medium")
	public void navigate_To_Recovery_Centre() {
		superAdminRecoveryCenter.clickRecoveryCenter();
		Assert.assertTrue(superAdminRecoveryCenter.isPageLoaded(), "Recovery Centre page should load");
	}

	@Test(priority = 22, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Notifications", description = "Navigate to Super Admin Notifications screen", priority = "Low")
	public void navigate_To_Notifications() {
		adminNotifications.navigateToNotifications();
		Assert.assertTrue(adminNotifications.isNotificationsPageLoaded(), "Notifications page should load");
	}

	@Test(priority = 23, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Settings", description = "Navigate to Super Admin Settings screen", priority = "Low")
	public void navigate_To_Settings() {
		superAdminSettings.navigateToSettings();
		Assert.assertTrue(superAdminSettings.isSettingsPageLoaded(), "Settings page should load");
	}

	@Test(priority = 24, dependsOnMethods = {"login_With_Valid_Credintials"})
	@TestInfo(module = "Login", description = "Logout from the Application", priority = "Critical")
	public void logout_from_Application() throws InterruptedException {
		loginPage.clickProfile();
		loginPage.clickLogOut();
		Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "User should return to /login after logout");
	}

}
