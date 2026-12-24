package superadmin.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;

@Listeners(Listener.class)
@Test(groups = {"Smoke", "Superadmin", "Regression"})
public class RoleSwitchTest extends BaseTest {

	@BeforeClass(alwaysRun = true)
	public void roleSwitchPrerequisite() {
		loginAsSuperAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Role Switch", description = "Switch to VR Developer Role", priority = "High")
	public void switch_To_VR_Developer_Role() {
		loginPage.switchToVRDeveloper();
		Assert.assertTrue(developerDashboard.isPageLoaded(), "VR Developer Dashboard should load after switching role");
	}

	@Test(priority = 2, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "Developer Portal", description = "Access Developer Dashboard", priority = "High")
	public void access_Developer_Dashboard() {
		developerDashboard.clickDeveloperDashboard();
		Assert.assertTrue(developerDashboard.isPageLoaded(), "VR Developer Dashboard page should load");
	}

	@Test(priority = 3, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "VR Developer Submissions", description = "Navigate to VR Developer Submission Tracker screen", priority = "High")
	public void navigate_To_Submission_Tracker() {
		submissionTracker.clickSubmissionTracker();
		Assert.assertTrue(submissionTracker.isPageLoaded(), "Submission Tracker page should load");
	}

	@Test(priority = 4, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "VR Developer Organisations", description = "Navigate to VR Developer My Organisations screen", priority = "High")
	public void navigate_To_Developer_Organisations() {
		developerOrganisations.clickDeveloperOrganisations();
		Assert.assertTrue(developerOrganisations.isPageLoaded(), "Developer Organisations page should load");
	}

	@Test(priority = 5, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "VR Developer API Creation", description = "Navigate to VR Developer API Creation screen", priority = "Medium")
	public void navigate_To_Developer_API_Creation() {
		developerApiCreation.clickApiCreation();
		Assert.assertTrue(developerApiCreation.isPageLoaded(), "VR Developer API Creation page should load");
	}

	@Test(priority = 6, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "VR Developer Profile", description = "Navigate to VR Developer Profile screen", priority = "Medium")
	public void navigate_To_Developer_Profile() {
		developerProfile.clickDeveloperProfile();
		Assert.assertTrue(developerProfile.isPageLoaded(), "VR Developer Profile page should load");
	}

	@Test(priority = 7, dependsOnMethods = {"switch_To_VR_Developer_Role"})
	@TestInfo(module = "Role Switch", description = "Switch back to Super Admin Role", priority = "High")
	public void switch_Back_To_SuperAdmin_Role() {
		loginPage.switchToSuperAdmin();
		loginPage.dashboardName();
		Assert.assertTrue(loginPage.isDashboardLoaded(), "Super Admin Governance Dashboard should load after switching back");
	}

	@AfterClass(alwaysRun = true)
	public void tearDownRoleSwitch() {
		try {
			loginPage.clickProfile();
			loginPage.clickLogOut();
		} catch (Exception e) {
			// Best-effort cleanup prior to driver quit
		}
	}
}
