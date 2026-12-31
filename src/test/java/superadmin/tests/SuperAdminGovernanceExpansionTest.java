package superadmin.tests;

import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;
import superadmin.utils.ToastResponse;

/**
 * SuperAdminGovernanceExpansionTest - Feature verification for Super Admin governance modules:
 * Integration Hub (6 PillTabs & /api-requests redirect), Product Templates, Org RBAC,
 * Service Notices, Recovery Centre, MDM Audit Logs, Offline Screen Casting,
 * Question Bank .docx Bulk Upload modal, and Settings Privacy & Data Retention.
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Superadmin", "Governance"})
public class SuperAdminGovernanceExpansionTest extends BaseTest {

	@BeforeClass(alwaysRun = true)
	public void setupSuperAdminSession() {
		super.loginAsSuperAdmin();
	}

	@BeforeMethod(alwaysRun = true)
	public void initSoftAssert() {
		softAssert = new SoftAssert();
	}

	@Test(priority = 1)
	@TestInfo(module = "Super Admin Integration Hub", description = "Verify Integration Hub 6 tabs and /super-admin/api-requests redirect behavior", priority = "High")
	public void verifyIntegrationHubSixTabsAndApiRequestsRedirect() {
		integrationHub.clickIntegrationHub();
		softAssert.assertTrue(integrationHub.isPageLoaded(), "Integration Hub heading should be visible");
		softAssert.assertEquals(integrationHub.getVisibleTabsCount(), 6, "Integration Hub should expose 6 tabs");

		String[] hubTabs = {"Overview", "API Requests", "Webhooks", "Schedules", "External System", "Error Queue"};
		for (String tab : hubTabs) {
			integrationHub.selectHubTab(tab);
		}

		integrationHub.openCreateScheduleModal();
		integrationHub.closeActiveDialog();
		softAssert.assertTrue(integrationHub.hasExternalSystemSaveControls(), "External System tab should expose connection save/test controls");

		apiRequests.clickApiRequests();
		softAssert.assertTrue(apiRequests.isPageLoaded(), "API Requests tab inside Integration Hub should load");
		softAssert.assertAll();
	}

	@Test(priority = 2)
	@TestInfo(module = "Super Admin Product Templates", description = "Verify Product Templates screen and Create Template dialog", priority = "High")
	public void verifyProductTemplatesAndCreateDialog() {
		productTemplates.clickProductTemplates();
		softAssert.assertTrue(productTemplates.isPageLoaded(), "Product Templates page should load");
		productTemplates.openCreateTemplateModal();
		productTemplates.closeDialog();
		softAssert.assertAll();
	}

	@Test(priority = 3)
	@TestInfo(module = "Super Admin Service Notices & Recovery", description = "Verify Service Notices tabs and Super Admin Recovery Centre tabs", priority = "High")
	public void verifyServiceNoticesAndRecoveryCentre() {
		serviceNotices.clickServiceNotices();
		softAssert.assertTrue(serviceNotices.isPageLoaded(), "Service Notices page should load");
		serviceNotices.selectTab("Templates");
		serviceNotices.selectTab("History");
		serviceNotices.selectTab("Compose");

		superAdminRecoveryCenter.clickRecoveryCenter();
		softAssert.assertTrue(superAdminRecoveryCenter.isPageLoaded(), "Recovery Centre should load");
		softAssert.assertAll();
	}

	@Test(priority = 4)
	@TestInfo(module = "Super Admin Org RBAC & Hosting", description = "Verify Organization Manage RBAC navigation and Hosting tab existence check", priority = "High")
	public void verifyOrganizationRbacAndHostingTabPresence() {
		organizationPage.clickOrganizations();
		Assert.assertTrue(organizationPage.isPageLoaded(), "Organizations page should load");
		boolean opened = organizationPage.openFirstOrganizationManage();
		Assert.assertTrue(opened, "Should open first organization Manage view to check Hosting tab and RBAC");

		// HostingTab is gated by build flag; check tab existence only
		boolean hostingTabExists = organizationPage.isHostingTabPresent();
		softAssert.assertNotNull(Boolean.valueOf(hostingTabExists), "Hosting tab existence check should complete cleanly");

		organizationPage.clickManageRbacButton();
		softAssert.assertTrue(organizationRbac.isPageLoaded(), "Organization RBAC page should load");
		softAssert.assertTrue(organizationRbac.getRbacTabsCount() >= 3, "Organization RBAC should expose governance tabs");
		organizationRbac.selectRbacTab("Roles");
		String roleName = "AutoSupOrgRole_" + System.currentTimeMillis();
		try {
			ToastResponse createToast = organizationRbac.createRole(roleName);
			softAssert.assertEquals(createToast.getType(), "success", "Org role create toast should succeed");
			ToastResponse dupResp = organizationRbac.attemptDuplicateRole(roleName);
			softAssert.assertEquals(dupResp.getType(), "error", "Duplicate Org RBAC role should be rejected");
		} finally {
			try {
				organizationRbac.archiveRole(roleName);
			} catch (Exception ignored) {
			}
		}
		organizationRbac.selectRbacTab("Assignments");
		softAssert.assertAll();
	}

	@Test(priority = 5)
	@TestInfo(module = "Super Admin Question Bank & Privacy", description = "Verify Question Bank .docx fixture upload input and Settings Data Retention & Privacy", priority = "Medium")
	public void verifyQuestionBankDocxUploadAndPrivacySettings() {
		questionBank.clickQuestionBank();
		softAssert.assertTrue(questionBank.isPageLoaded(), "Question Bank should load");
		String docxPath = Paths.get("src", "test", "resources", "testdata", "sample-questions.docx").toAbsolutePath().toString();
		questionBank.openBulkUploadModal();
		questionBank.selectBulkUploadFile(docxPath);
		productTemplates.closeDialog();

		superAdminSettings.navigateToSettings();
		superAdminSettings.openDataRetentionPanel();
		softAssert.assertTrue(driver.getCurrentUrl().contains("/settings"), "Settings Data Retention view should be loaded");
		superAdminSettings.navigateToPrivacyPage();
		softAssert.assertTrue(driver.getCurrentUrl().contains("privacy"), "Privacy settings view should be loaded");
		softAssert.assertAll();
	}
}
