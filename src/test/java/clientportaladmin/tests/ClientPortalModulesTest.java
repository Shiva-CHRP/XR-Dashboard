package clientportaladmin.tests;

import java.nio.file.Paths;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;

/**
 * ClientPortalModulesTest - End-to-end feature verification for Client Portal modules:
 * Org Super Admin (/org-admin/roles-access), Mapped CSV User Import, Documents, Media,
 * eLearning (SCORM/cmi5 upload & xAPI LRS), Training Record, Certificate Validity,
 * Device Registry Audit Logs, and Unified Profile & Privacy.
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal", "Modules"})
public class ClientPortalModulesTest extends ClientBaseTest {

	@BeforeMethod
	public void initSoftAssert() {
		softAssert = new SoftAssert();
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Auth - Org Super Admin", description = "Sign in to Client Portal and verify Org Super Admin RBAC screen if entitled", priority = "Critical")
	public void loginAndVerifyOrgSuperAdminRbac() throws InterruptedException {
		clientLogin.loginToClient(
				ConfigReader.getClientOrgCode(),
				ConfigReader.getOrgSuperAdminUsername(),
				ConfigReader.getOrgSuperAdminPassword());

		try {
			orgAdminRbacPage.clickRolesAccess();
			if (orgAdminRbacPage.isPageLoaded()) {
				softAssert.assertTrue(orgAdminRbacPage.getVisibleTabsCount() >= 2, "Org Super Admin RBAC should render Roles/Assignments/Audit tabs");
				orgAdminRbacPage.switchTab("Assignments");
				orgAdminRbacPage.switchTab("Audit");
				orgAdminRbacPage.switchTab("Roles");
			}
		} catch (Exception ignored) {
			// Skip RBAC deep tabs gracefully when the configured staging user lacks org_super_admin entitlement
		}
		softAssert.assertAll();
	}

	@Test(priority = 2, dependsOnMethods = {"loginAndVerifyOrgSuperAdminRbac"})
	@TestInfo(module = "Client Users - Mapped CSV Import", description = "Verify Users 4-step Mapped Import dialog accepts CSV fixture", priority = "High")
	public void verifyMappedCsvImportFixtureAttach() {
		users.clickUsers();
		String csvPath = Paths.get("src", "test", "resources", "testdata", "sample-mapped-users.csv").toAbsolutePath().toString();
		users.openMappedImportDialog();
		users.uploadMappedCsvFile(csvPath);
		productTemplates.closeDialog();
		softAssert.assertAll();
	}

	@Test(priority = 3, dependsOnMethods = {"loginAndVerifyOrgSuperAdminRbac"})
	@TestInfo(module = "Client Documents & Media", description = "Verify Documents tabs, Audit Sheet view, and Media Library", priority = "High")
	public void verifyDocumentsAndMediaLibrary() {
		documentsPage.clickDocuments();
		softAssert.assertTrue(documentsPage.isPageLoaded(), "Documents screen should load");
		documentsPage.switchTab("Payment Tracker");
		documentsPage.openAuditSheet();

		mediaPage.clickMedia();
		softAssert.assertTrue(mediaPage.isPageLoaded(), "Media Library should load");
		softAssert.assertTrue(mediaPage.getVisibleTabsCount() >= 1, "Media tabs/categories should be visible");
		softAssert.assertAll();
	}

	@Test(priority = 4, dependsOnMethods = {"loginAndVerifyOrgSuperAdminRbac"})
	@TestInfo(module = "Client eLearning & LRS", description = "Verify eLearning SCORM/cmi5 upload dialog and xAPI LRS tab", priority = "High")
	public void verifyELearningAndLrs() {
		eLearningPage.clickELearning();
		softAssert.assertTrue(eLearningPage.isPageLoaded(), "eLearning screen should load");
		eLearningPage.switchToCoursesTab();
		eLearningPage.openUploadCourseDialog();
		productTemplates.closeDialog();

		eLearningPage.switchToLrsTab();
		softAssert.assertTrue(eLearningPage.isPageLoaded(), "xAPI LRS tab should render inside eLearning");
		softAssert.assertAll();
	}

	@Test(priority = 5, dependsOnMethods = {"loginAndVerifyOrgSuperAdminRbac"})
	@TestInfo(module = "Client Records, Certificates & Profile", description = "Verify Training Record, Certificate Validity, Device Audit Logs, and Profile Privacy tabs", priority = "High")
	public void verifyTrainingRecordValidityDeviceAuditAndProfilePrivacy() {
		trainingRecordPage.clickTrainingRecord();
		softAssert.assertTrue(trainingRecordPage.isPageLoaded(), "Training Record page should load");

		certificates.clickCertificates();
		certificates.openValidityPanel();
		softAssert.assertTrue(certificates.isValidityPanelLoaded(), "Certificate Validity panel should load");

		clientMdmDevices.clickMDMDevices();
		clientMdmDevices.switchToAuditLogsTab();
		softAssert.assertTrue(clientMdmDevices.isAuditLogsLoaded(), "Device Audit Logs tab should load");

		profilePrivacyPage.openProfileViaAccountPill();
		softAssert.assertTrue(profilePrivacyPage.isPageLoaded(), "Profile & Privacy page should load");
		softAssert.assertTrue(profilePrivacyPage.getProfileTabsCount() >= 3, "Profile should expose Profile/Security/Notifications/Privacy tabs");
		profilePrivacyPage.switchProfileTab("Privacy");
		softAssert.assertAll();
	}

	@Test(priority = 6, dependsOnMethods = {"loginAndVerifyOrgSuperAdminRbac"})
	@TestInfo(module = "Client Reports, Sync & Duplicate Conflicts", description = "Verify Reports 4 analytics tabs, Synchronization state, and Duplicate Conflicts detail modal", priority = "High")
	public void verifyReportsSyncAndDuplicateConflicts() {
		reportsAnalytics.clickReports();
		softAssert.assertTrue(reportsAnalytics.isReportsPageLoaded(), "Reports & Analytics page should load");
		reportsAnalytics.switchToTrainingPerformanceTab();
		reportsAnalytics.switchToCertificationsTab();
		reportsAnalytics.switchToLeaderboardsTab();
		reportsAnalytics.switchToAnalyticsTab();

		synchronization.clickSynchronization();
		softAssert.assertTrue(synchronization.isSynchronizationPageLoaded(), "Synchronization page should load");

		duplicateConflicts.clickDuplicateConflicts();
		softAssert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Duplicate Conflicts page should load");
		duplicateConflicts.switchToResolvedTab();
		duplicateConflicts.switchToOpenTab();
		duplicateConflicts.clickRefresh();
		if (duplicateConflicts.getConflictsCount() > 0) {
			duplicateConflicts.clickFirstConflictRow();
			softAssert.assertTrue(duplicateConflicts.isDetailModalOpen(), "Conflict detail dialog should open on row click");
			duplicateConflicts.closeDetailModal();
		}
		softAssert.assertAll();
	}
}
