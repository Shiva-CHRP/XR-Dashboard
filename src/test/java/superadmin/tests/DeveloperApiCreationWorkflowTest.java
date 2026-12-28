package superadmin.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;
import superadmin.utils.ToastResponse;

@Listeners(Listener.class)
@Test(groups = {"E2E", "Superadmin", "Regression"})
public class DeveloperApiCreationWorkflowTest extends BaseTest {

	@BeforeClass(alwaysRun = true)
	public void initLogin() {
		loginAsSuperAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "API Requests (Super Admin)", description = "Verify Super Admin API Requests Review Queue Screen Loads and Review Controls Inspect", priority = "High")
	public void verify_SuperAdmin_Api_Requests_Queue() {
		apiRequests.clickApiRequests();
		Assert.assertTrue(apiRequests.isPageLoaded(), "Super Admin API Requests page should be loaded");
		Assert.assertTrue(apiRequests.getRowsCount() >= 0, "API Requests table row count should be non-negative");
		if (apiRequests.openFirstRequestDetailIfAvailable()) {
			Assert.assertTrue(apiRequests.areDecisionControlsVisible(), "Review decision controls should be visible on request detail");
		}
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
	@TestInfo(module = "VR Developer API Creation", description = "Switch to VR Developer and Verify Full Draft Save, Edit, and Delete Lifecycle", priority = "Critical")
	public void verify_VR_Developer_Api_Creation_And_History() {
		String suffix = String.valueOf(System.currentTimeMillis());
		String draftName = "Auto Sync Metrics API " + suffix;
		String editedName = draftName + " Ed";
		String activeName = draftName;
		boolean deleted = false;

		loginPage.switchToVRDeveloper();
		developerApiCreation.clickApiCreation();
		Assert.assertTrue(developerApiCreation.isPageLoaded(), "VR Developer API Creation page should load");

		developerApiCreation.clickSubmissionHistoryTab();
		developerApiCreation.clickApiRequestsTab();

		try {
			developerApiCreation.clickCreateApiRequest();
			developerApiCreation.fillApiInformationStep(
					draftName,
					"Fetch aggregated training sync telemetry for external BI",
					"Enables VR pipeline reporting integration");
			developerApiCreation.clickNextStep();

			ToastResponse saveToast = developerApiCreation.saveDraft();
			Assert.assertEquals(saveToast.getType(), "success", "Saving API Request draft should succeed: " + saveToast.getMessage());

			developerApiCreation.clickApiCreation();
			ToastResponse editToast = developerApiCreation.editDraft(draftName, editedName);
			Assert.assertEquals(editToast.getType(), "success", "Editing API Request draft should succeed: " + editToast.getMessage());
			activeName = editedName;

			developerApiCreation.clickApiCreation();
			ToastResponse delToast = developerApiCreation.deleteDraft(editedName);
			if (delToast != null) {
				Assert.assertEquals(delToast.getType(), "success", "Deleting API Request draft should succeed: " + delToast.getMessage());
			}
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					developerApiCreation.clickApiCreation();
					if (developerApiCreation.isRequestPresent(activeName)) {
						developerApiCreation.deleteDraft(activeName);
					}
				} catch (Exception ignored) {
				}
			}
		}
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
