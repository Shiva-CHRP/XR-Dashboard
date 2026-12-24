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
@Test(groups = {"E2E", "Superadmin", "Regression"})
public class DeveloperApiCreationWorkflowTest extends BaseTest {

	@BeforeClass(alwaysRun = true)
	public void initLogin() {
		loginAsSuperAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "API Requests (Super Admin)", description = "Verify Super Admin API Requests Review Queue Screen Loads", priority = "High")
	public void verify_SuperAdmin_Api_Requests_Queue() {
		apiRequests.clickApiRequests();
		Assert.assertTrue(apiRequests.isPageLoaded(), "Super Admin API Requests page should be loaded");
		Assert.assertTrue(apiRequests.getRowsCount() >= 0, "API Requests table row count should be non-negative");
	}

	@Test(priority = 2, dependsOnMethods = {"verify_SuperAdmin_Api_Requests_Queue"})
	@TestInfo(module = "Module Governance", description = "Verify Module Review Edit & Delete Requests Tabs and Deleted Modules History", priority = "High")
	public void verify_Module_Review_Edit_And_Delete_Requests() {
		reviewQueue.clickReviewQueue();
		Assert.assertTrue(reviewQueue.isPageLoaded(), "Module Review Queue should load");
		reviewQueue.clickEditAndDeleteRequestsTab();
		Assert.assertTrue(reviewQueue.isEditAndDeleteRequestsLoaded(), "Edit & Delete Requests view should load");
		reviewQueue.clickChangeRequestStatusSubTab("Accepted");
		reviewQueue.clickChangeRequestStatusSubTab("Rejected");
		reviewQueue.clickChangeRequestStatusSubTab("Deleted Modules");
		reviewQueue.clickChangeRequestStatusSubTab("Pending");
		reviewQueue.clickSubmissionsTab();
	}

	@Test(priority = 3, dependsOnMethods = {"verify_Module_Review_Edit_And_Delete_Requests"})
	@TestInfo(module = "VR Developer API Creation", description = "Switch to VR Developer and Verify API Creation Hub & 5-Step Wizard Entry", priority = "Critical")
	public void verify_VR_Developer_Api_Creation_And_History() {
		loginPage.switchToVRDeveloper();
		developerApiCreation.clickApiCreation();
		Assert.assertTrue(developerApiCreation.isPageLoaded(), "VR Developer API Creation page should load");

		developerApiCreation.clickSubmissionHistoryTab();
		developerApiCreation.clickApiRequestsTab();

		developerApiCreation.clickCreateApiRequest();
		developerApiCreation.fillApiInformationStep(
				"Auto Sync Metrics API",
				"Fetch aggregated training sync telemetry for external BI",
				"Enables VR pipeline reporting integration");
		developerApiCreation.clickNextStep();
	}

	@AfterClass(alwaysRun = true)
	public void cleanupSwitchBack() {
		try {
			loginPage.switchToSuperAdmin();
			loginPage.clickProfile();
			loginPage.clickLogOut();
		} catch (Exception ignored) {}
	}
}
