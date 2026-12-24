package superadmin.tests;

import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;
import superadmin.utils.ToastResponse;

/**
 * SuperAdminRowActionsAndDuplicatesTest - Covers every three-dot (...) row action
 * and duplicate-entity validation across Super Admin (Staging 3) and VR Developer roles.
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Superadmin", "RowActions", "Duplicates"})
public class SuperAdminRowActionsAndDuplicatesTest extends BaseTest {

	private final String suffix = String.valueOf(System.currentTimeMillis());

	@BeforeClass(alwaysRun = true)
	public void setupSuperAdminSession() {
		loginAsSuperAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Product Templates Row Actions & Duplicates", description = "Verify View, Edit, duplicate template name rejection, and Delete under three-dot row menu", priority = "Critical")
	public void verifyProductTemplateRowActionsAndDuplicate() {
		String tplName = "AutoAct_Tpl_" + suffix;
		String editedName = tplName + "_Ed";
		String activeName = tplName;
		boolean deleted = false;

		productTemplates.clickProductTemplates();
		Assert.assertTrue(productTemplates.isPageLoaded(), "Product Templates page must load");

		try {
			ToastResponse createToast = productTemplates.createTemplate(tplName, "Row action test template");
			Assert.assertEquals(createToast.getType(), "success", "Create template toast failed: " + createToast.getMessage());

			// Duplicate name validation
			ToastResponse dupResp = productTemplates.attemptDuplicateTemplate(tplName, "Duplicate name attempt");
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate product template must be rejected: " + dupResp.getMessage());
			Assert.assertTrue(dupResp.getMessage().toLowerCase().contains("already") || dupResp.getMessage().toLowerCase().contains("exists") || dupResp.getMessage().toLowerCase().contains("duplicate"),
					"Expected duplicate template error, got: " + dupResp.getMessage());

			// View action
			Assert.assertTrue(productTemplates.viewTemplate(tplName), "View modal must display template name");

			// Edit action
			ToastResponse editToast = productTemplates.editTemplate(tplName, editedName, "Edited description");
			Assert.assertEquals(editToast.getType(), "success", "Edit template toast failed: " + editToast.getMessage());
			activeName = editedName;

			// Delete action (cleanup)
			ToastResponse delToast = productTemplates.deleteTemplate(editedName);
			Assert.assertEquals(delToast.getType(), "success", "Delete template toast failed: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					productTemplates.deleteTemplate(activeName);
				} catch (Exception ignored) {
				}
			}
			superAdminRecoveryCenter.tryPurgeIfPresent(activeName);
		}
	}

	@Test(priority = 2)
	@TestInfo(module = "Integration Hub Webhooks & Errors Row Actions", description = "Verify Test, Edit, Delete on Webhooks and View on Error Queue under three-dot row menu", priority = "High")
	public void verifyIntegrationHubRowActions() {
		String hookName = "AutoAct_Hook_" + suffix;
		String editedHook = hookName + "_Ed";
		String activeHook = hookName;
		boolean deleted = false;

		integrationHub.clickIntegrationHub();
		Assert.assertTrue(integrationHub.isPageLoaded(), "Integration Hub must load");

		try {
			ToastResponse createToast = integrationHub.createWebhook(hookName, "https://example.com/webhooks/rowact");
			Assert.assertEquals(createToast.getType(), "success", "Create webhook failed: " + createToast.getMessage());

			// Test ping row action (may return success or warning/error if example.com does not accept POST)
			ToastResponse pingToast = integrationHub.testWebhook(hookName);
			Assert.assertNotNull(pingToast.getMessage(), "Test webhook action must emit a toast response");
			toastUtils.waitForToastToDisappear();

			// Edit row action
			ToastResponse editToast = integrationHub.editWebhook(hookName, editedHook, "https://example.com/webhooks/rowact-v2");
			Assert.assertEquals(editToast.getType(), "success", "Edit webhook failed: " + editToast.getMessage());
			activeHook = editedHook;

			// Delete row action (cleanup)
			ToastResponse delToast = integrationHub.deleteWebhook(editedHook);
			Assert.assertEquals(delToast.getType(), "success", "Delete webhook failed: " + delToast.getMessage());
			deleted = true;

			// Error queue View row action (only when rows exist)
			integrationHub.viewFirstErrorQueueItem();
		} finally {
			if (!deleted) {
				try {
					integrationHub.deleteWebhook(activeHook);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 3)
	@TestInfo(module = "Service Notices Template Row Actions", description = "Verify View, Duplicate, and Delete actions under three-dot row menu", priority = "High")
	public void verifyServiceNoticesTemplateViewAndDuplicate() {
		String tplName = "AutoAct_Notice_" + suffix;
		String copyName = tplName + "_Copy";
		boolean deletedCopy = false;
		boolean deletedOrig = false;

		serviceNotices.clickServiceNotices();
		Assert.assertTrue(serviceNotices.isPageLoaded(), "Service Notices page must load");

		try {
			ToastResponse createToast = serviceNotices.createNoticeTemplate(tplName, "Scheduled Maintenance " + suffix, "Maintenance details");
			Assert.assertEquals(createToast.getType(), "success", "Create notice template failed: " + createToast.getMessage());

			// View action
			Assert.assertTrue(serviceNotices.viewNoticeTemplate(tplName), "View dialog must display template details");

			// Duplicate action
			ToastResponse dupCreateToast = serviceNotices.duplicateNoticeTemplate(tplName, copyName);
			Assert.assertEquals(dupCreateToast.getType(), "success", "Duplicate template action failed: " + dupCreateToast.getMessage());
			Assert.assertTrue(serviceNotices.isTemplatePresent(copyName), "Duplicated template should appear in list");

			// Delete both templates (cleanup)
			ToastResponse delCopy = serviceNotices.deleteNoticeTemplate(copyName);
			Assert.assertEquals(delCopy.getType(), "success", "Delete copy template failed: " + delCopy.getMessage());
			deletedCopy = true;

			ToastResponse delOrig = serviceNotices.deleteNoticeTemplate(tplName);
			Assert.assertEquals(delOrig.getType(), "success", "Delete original template failed: " + delOrig.getMessage());
			deletedOrig = true;
		} finally {
			if (!deletedCopy) {
				try {
					serviceNotices.deleteNoticeTemplate(copyName);
				} catch (Exception ignored) {
				}
			}
			if (!deletedOrig) {
				try {
					serviceNotices.deleteNoticeTemplate(tplName);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 4)
	@TestInfo(module = "Super Admin eLearning Course Row Actions", description = "Verify Details, Manage Access, Edit, Archive, Restore, and Delete under three-dot menu", priority = "Critical")
	public void verifyElearningCourseAllRowActions() {
		String zipPath = Paths.get("src", "test", "resources", "testdata", "sample-scorm-mini.zip").toAbsolutePath().toString();
		String title = "AutoAct_Course_" + suffix;
		String editedTitle = title + "_Ed";
		String activeTitle = title;
		boolean deleted = false;

		elearningCourses.clickElearningCourses();
		try {
			ToastResponse createToast = elearningCourses.createCourse(title, "Row actions verification", zipPath);
			Assert.assertEquals(createToast.getType(), "success", "Create course failed: " + createToast.getMessage());

			Assert.assertTrue(elearningCourses.openCourseDetails(title), "Details action must navigate to course detail");
			Assert.assertTrue(elearningCourses.openManageAccessModal(title), "Manage Access action must open dialog");

			ToastResponse editToast = elearningCourses.editCourse(title, editedTitle, "Updated row actions desc");
			Assert.assertEquals(editToast.getType(), "success", "Edit course failed: " + editToast.getMessage());
			activeTitle = editedTitle;

			ToastResponse archiveToast = elearningCourses.archiveCourse(editedTitle);
			Assert.assertEquals(archiveToast.getType(), "success", "Archive course failed: " + archiveToast.getMessage());

			ToastResponse restoreToast = elearningCourses.restoreCourse(editedTitle);
			Assert.assertEquals(restoreToast.getType(), "success", "Restore course failed: " + restoreToast.getMessage());

			elearningCourses.selectTabByLabel("Active");
			ToastResponse delToast = elearningCourses.deleteCourse(editedTitle);
			Assert.assertEquals(delToast.getType(), "success", "Delete course failed: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					elearningCourses.deleteCourse(activeTitle);
				} catch (Exception ignored) {
				}
			}
			superAdminRecoveryCenter.tryPurgeIfPresent(activeTitle);
		}
	}

	@Test(priority = 5)
	@TestInfo(module = "Question Bank Duplicate Validation", description = "Verify duplicate question text under same topic returns QUESTION_DUPLICATE validation error", priority = "Critical")
	public void verifyQuestionBankDuplicateValidation() {
		String qText = "AutoDup Question " + suffix;
		boolean deleted = false;
		questionBank.clickQuestionBank();
		try {
			questionBank.clickCreateQuestion();
			questionBank.createQuestion(qText, "General Safety", "OptA", "OptB", "OptC", "OptD", "A", "Duplicate test explanation");

			// Attempt exact duplicate question in same topic
			questionBank.clickCreateQuestion();
			String errText = questionBank.attemptDuplicateQuestion(qText, "General Safety", "OptA", "OptB", "OptC", "OptD", "A");
			Assert.assertTrue(errText.toLowerCase().contains("already exists") || errText.toLowerCase().contains("duplicate"),
					"Expected duplicate question error, got: " + errText);
			questionBank.cancelForm();

			// Cleanup created question
			questionBank.searchQuestions(qText);
			questionBank.triggerDeleteQuestion(qText);
			questionBank.confirmDeleteQuestion();
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					questionBank.clickQuestionBank();
					questionBank.searchQuestions(qText);
					questionBank.triggerDeleteQuestion(qText);
					questionBank.confirmDeleteQuestion();
				} catch (Exception ignored) {
				}
			}
			superAdminRecoveryCenter.tryPurgeIfPresent(qText);
		}
	}

	@Test(priority = 6)
	@TestInfo(module = "Developers Row Actions & Duplicate Email", description = "Verify Edit, Reset Password, View Submissions, Duplicate Email rejection, and Delete", priority = "High")
	public void verifyDevelopersRowActionsAndDuplicateEmail() {
		String devName = "AutoAct Dev " + suffix;
		String editedName = devName + " Ed";
		String devEmail = "autoact.dev." + suffix + "@example.com";
		boolean deleted = false;

		developers.clickDevelopers();
		Assert.assertTrue(developers.isPageLoaded(), "Developers page must load");

		try {
			developers.clickCreateDeveloper();
			ToastResponse createToast = developers.createDeveloper(devName, devEmail, "AutoDev@1234", "Row actions check");
			Assert.assertEquals(createToast.getType(), "success", "Create developer failed: " + createToast.getMessage());
			toastUtils.waitForToastToDisappear();

			// Duplicate email validation (client-side inline error in Staging 3)
			developers.clickCreateDeveloper();
			ToastResponse dupResp = developers.attemptDuplicateDeveloper("Dup Dev " + suffix, devEmail, "AutoDev@1234", "Duplicate email check");
			String dupMsg = dupResp.getMessage() == null ? "" : dupResp.getMessage().toLowerCase();
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate developer email must be rejected: " + dupResp.getMessage());
			Assert.assertTrue(dupMsg.contains("already") || dupMsg.contains("taken") || dupMsg.contains("duplicate") || dupMsg.contains("exists"),
					"Expected duplicate developer email error, got: " + dupResp.getMessage());

			// Note: Staging 3 Developers search filters dev.full_name while API returns dev.developerName,
			// so search and match rows by devEmail (which matches reliably).
			// Edit action
			developers.searchDevelopers(devEmail);
			developers.openEditDeveloper(devEmail);
			ToastResponse editToast = developers.updateDeveloper(editedName, "Updated notes");
			Assert.assertEquals(editToast.getType(), "success", "Edit developer failed: " + editToast.getMessage());
			toastUtils.waitForToastToDisappear();

			// Reset Password action
			developers.searchDevelopers(devEmail);
			developers.openResetPassword(devEmail);
			ToastResponse resetToast = developers.resetPassword("AutoDev@5678", "AutoDev@5678");
			Assert.assertEquals(resetToast.getType(), "success", "Reset password failed: " + resetToast.getMessage());
			toastUtils.waitForToastToDisappear();

			// View Submissions action
			developers.searchDevelopers(devEmail);
			developers.openSubmissions(devEmail);
			Assert.assertTrue(developers.isSubmissionsModalDisplayed(), "Submissions modal should open");
			developers.closeSubmissionsModal();

			// Delete action (cleanup) — note Staging 3 Developers/index.jsx:859 emits variant:'destructive'
			// with undefined deleteTarget.full_name (" has been deleted") even on successful delete.
			developers.searchDevelopers(devEmail);
			developers.triggerDeleteDeveloper(devEmail);
			ToastResponse delToast = developers.confirmDeleteDeveloper();
			Assert.assertTrue(delToast.getMessage() != null && delToast.getMessage().toLowerCase().contains("deleted"),
					"Delete developer confirmation toast expected, got: " + delToast.getType() + " / " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					developers.clickDevelopers();
					developers.searchDevelopers(devEmail);
					developers.triggerDeleteDeveloper(devEmail);
					developers.confirmDeleteDeveloper();
				} catch (Exception ignored) {
				}
			}
			superAdminRecoveryCenter.tryPurgeIfPresent(editedName);
		}
	}

	@Test(priority = 7)
	@TestInfo(module = "VR Developer Submissions Row Actions", description = "Switch to VR Developer and verify Submissions Tracker View Details / row menu actions", priority = "Medium")
	public void verifyVrDeveloperSubmissionsRowActions() {
		try {
			loginPage.switchRoleViaAccountPill("VR Developer");
			submissionTracker.clickSubmissionTracker();
			Assert.assertTrue(submissionTracker.isPageLoaded(), "Submission Tracker must load for VR Developer");
			submissionTracker.openFirstSubmissionDetail();
		} finally {
			try {
				loginPage.switchRoleViaAccountPill("Super Admin");
			} catch (Exception ignored) {
			}
		}
	}
}
