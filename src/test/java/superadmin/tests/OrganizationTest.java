package superadmin.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;

/**
 * Enterprise Test Suite for Super Admin Organization Management:
 * Covers navigation, search, modal validation, dynamic creation wizard,
 * and comprehensive Edit functionality across Organization Details and all Associated Tabs.
 */
@Listeners(Listener.class)
@Test(groups = {"E2E", "Superadmin", "Regression"})
public class OrganizationTest extends BaseTest {

	@BeforeClass(alwaysRun = true)
	public void organizationTestPrerequisite() {
		loginAsSuperAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Organizations", description = "Navigate to Organizations Page", priority = "High")
	public void navigate_To_Organizations() {
		organizationPage.clickOrganizations();
		Assert.assertTrue(organizationPage.isPageLoaded(), "Organizations page should be loaded");
	}

	@Test(priority = 2, dependsOnMethods = {"navigate_To_Organizations"})
	@TestInfo(module = "Organizations", description = "Search Organization in the list", priority = "Medium")
	public void search_Organization() {
		organizationPage.searchOrganization("Test");
		Assert.assertTrue(organizationPage.isPageLoaded(), "Organizations page should remain loaded after searching");
		organizationPage.clearSearch();
	}

	@Test(priority = 3, dependsOnMethods = {"navigate_To_Organizations"})
	@TestInfo(module = "Organizations", description = "Open and Cancel Add Organization Modal", priority = "Medium")
	public void verify_Add_Organization_Modal() {
		organizationPage.clickAddOrganization();
		Assert.assertTrue(organizationPage.isAddOrganizationModalDisplayed(), "Add organization modal should be displayed");
		organizationPage.cancelOrganizationCreation();
	}

	@Test(priority = 4, dependsOnMethods = {"navigate_To_Organizations"})
	@TestInfo(module = "Organizations", description = "Fill Organization Form with Dynamic Data & Trial License", priority = "High")
	public void fill_Organization_Form_With_Dynamic_Data() {
		String dynamicOrgName = superadmin.utils.TestDataUtil.getRandomOrgName();
		String dynamicPhone = superadmin.utils.TestDataUtil.getRandomPhone();
		String dynamicEmail = superadmin.utils.TestDataUtil.getRandomEmail();
		String dynamicDomain = superadmin.utils.TestDataUtil.getRandomDomain();

		organizationPage.clickAddOrganization();
		organizationPage.enterOrganizationName(dynamicOrgName);
		organizationPage.enterPortalDomain(dynamicDomain);
		organizationPage.selectCountry("India");
		organizationPage.enterAdminFullName("Auto Admin");
		organizationPage.enterPhoneNumber(dynamicPhone);
		organizationPage.enterAdminEmail(dynamicEmail);
		organizationPage.enterTemporaryPassword(superadmin.utils.ConfigReader.get("test.tempPassword") != null ? superadmin.utils.ConfigReader.get("test.tempPassword") : "AutoTemp@" + (System.currentTimeMillis() % 100000));
		organizationPage.selectStartWithTrial();
		Assert.assertTrue(organizationPage.isAddOrganizationModalDisplayed(), "Create Organization wizard should stay open before cancel");
		organizationPage.cancelOrganizationCreation();
		Assert.assertTrue(organizationPage.isPageLoaded(), "Cancelling Create Organization wizard should return to listing");
	}

	@Test(priority = 5, dependsOnMethods = {"navigate_To_Organizations"})
	@TestInfo(module = "Organizations", description = "Verify Associated Tabs and Non-Destructive Modals on First Organization", priority = "High")
	public void verify_Edit_Organization_And_Associated_Tabs() {
		boolean opened = organizationPage.openFirstOrganizationManage();
		Assert.assertTrue(opened, "First organization should open in Manage mode");
		try {
			organizationPage.clickOverviewTab();
			Assert.assertTrue(organizationPage.isOverviewTabLoaded(), "Overview tab should load");
			organizationPage.openEditOrganizationFromOverview();
			if (organizationPage.isEditOrganizationModalDisplayed()) {
				organizationPage.cancelOrganizationEdit();
			}

			organizationPage.clickAdminUsersTab();
			Assert.assertTrue(organizationPage.isAdminUsersTabLoaded(), "Admin Users tab should load");
			if (organizationPage.openFirstAdminUserEdit()) {
				organizationPage.cancelModal();
			}

			organizationPage.clickBrandingTab();
			Assert.assertTrue(organizationPage.isBrandingTabLoaded(), "Branding tab should load");

			organizationPage.clickSecurityTab();
			Assert.assertTrue(organizationPage.isSecurityTabLoaded(), "Security tab should load");

			organizationPage.clickOfflineConfigTab();
			Assert.assertTrue(organizationPage.isOfflineConfigTabLoaded(), "Offline Config tab should load");

			organizationPage.clickLicenseAndTokensTab();
			Assert.assertTrue(organizationPage.isLicenseAndTokensTabLoaded(), "License & Devices tab should load");
			if (organizationPage.openEditLicenseLimitsModal()) {
				organizationPage.cancelModal();
			}

			organizationPage.clickStorageTab();
			Assert.assertTrue(organizationPage.isStorageTabLoaded(), "Storage tab should load");

			organizationPage.clickNotificationsTab();
			Assert.assertTrue(organizationPage.isNotificationsTabLoaded(), "Notifications tab should load");
		} finally {
			organizationPage.clickOrganizations();
		}
	}

	@AfterClass(alwaysRun = true)
	public void tearDownOrganizationTest() {
		try {
			loginPage.clickProfile();
			loginPage.clickLogOut();
		} catch (Exception e) {
			// Best-effort cleanup prior to driver quit
		}
	}
}
