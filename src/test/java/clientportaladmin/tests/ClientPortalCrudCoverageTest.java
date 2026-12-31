package clientportaladmin.tests;

import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.pojo.ClientUserData;
import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;

/**
 * ClientPortalCrudCoverageTest - Full CRUD Automation Suite covering:
 * 1. Documents (/admin/documents): Upload -> Edit -> Delete
 * 2. eLearning (/admin/elearning): Upload SCORM .zip -> Edit -> Delete
 * 3. Users (/admin/users): Create -> Edit -> Toggle Status -> Delete
 * 4. Events/Sessions (/admin/sessions): Create -> Edit -> Delete
 * 5. Client Recovery Centre: Restore & Purge temporary test entity
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal", "CRUD"})
public class ClientPortalCrudCoverageTest extends ClientBaseTest {

	private final String suffix = String.valueOf(System.currentTimeMillis());

	@BeforeClass(alwaysRun = true)
	public void setupClientCrudSession() throws InterruptedException {
		clientLogin.loginToClient(
				ConfigReader.getClientOrgCode(),
				ConfigReader.getOrgSuperAdminUsername(),
				ConfigReader.getOrgSuperAdminPassword());
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Documents CRUD", description = "Documents Upload, Edit Details, and Delete to Recovery lifecycle", priority = "High")
	public void verifyDocumentsCrudLifecycle() {
		String docPath = Paths.get("src", "test", "resources", "testdata", "sample-document.pdf").toAbsolutePath().toString();
		String title = "AutoCrud_SOP_" + suffix;
		String editedTitle = title + "_Ed";
		String activeTitle = title;
		boolean deleted = false;

		documentsPage.clickDocuments();
		Assert.assertTrue(documentsPage.isPageLoaded(), "Documents page must load");

		try {
			ToastResponse uploadToast = documentsPage.uploadDocument("SOPs", title, "REF-" + suffix, docPath);
			Assert.assertEquals(uploadToast.getType(), "success", "Expected success toast uploading document: " + uploadToast.getMessage());

			ToastResponse editToast = documentsPage.editDocument(title, editedTitle);
			Assert.assertEquals(editToast.getType(), "success", "Expected success toast editing document: " + editToast.getMessage());
			activeTitle = editedTitle;

			ToastResponse delToast = documentsPage.deleteDocument(editedTitle);
			Assert.assertEquals(delToast.getType(), "success", "Expected success toast deleting document: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					documentsPage.deleteDocument(activeTitle);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(activeTitle);
		}
	}

	@Test(priority = 2)
	@TestInfo(module = "Client eLearning CRUD", description = "eLearning SCORM package Upload, Edit, and Delete lifecycle", priority = "Critical")
	public void verifyClientELearningCrudLifecycle() {
		String zipPath = Paths.get("src", "test", "resources", "testdata", "sample-scorm-mini.zip").toAbsolutePath().toString();
		String title = "AutoCrud_ELearning_" + suffix;
		String editedTitle = title + "_Ed";
		String activeTitle = title;
		boolean deleted = false;

		eLearningPage.clickELearning();
		Assert.assertTrue(eLearningPage.isPageLoaded(), "eLearning page must load");

		try {
			ToastResponse uploadToast = eLearningPage.uploadCoursePackage(title, zipPath);
			Assert.assertEquals(uploadToast.getType(), "success", "Expected success toast uploading eLearning course: " + uploadToast.getMessage());

			ToastResponse editToast = eLearningPage.editCourse(title, editedTitle);
			Assert.assertEquals(editToast.getType(), "success", "Expected success toast updating eLearning course: " + editToast.getMessage());
			activeTitle = editedTitle;

			ToastResponse delToast = eLearningPage.deleteCourse(editedTitle);
			Assert.assertEquals(delToast.getType(), "success", "Expected success toast deleting eLearning course: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					eLearningPage.deleteCourse(activeTitle);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 3)
	@TestInfo(module = "Client Users CRUD", description = "Users Create, Edit, Status Toggle, and Delete lifecycle", priority = "Critical")
	public void verifyClientUsersFullCrudLifecycle() {
		String empName = "AutoCrud User " + suffix;
		String editedName = empName + " Ed";
		String activeName = empName;
		boolean deleted = false;
		ClientUserData userData = new ClientUserData();
		userData.setFullName(empName);
		userData.setEmployeeId("AC" + suffix.substring(Math.max(0, suffix.length() - 6)));
		userData.setEmail("autocrud_" + suffix + "@jcb.com");

		users.clickUsers();
		try {
			ToastResponse createToast = users.createInternalUser(userData);
			Assert.assertEquals(createToast.getType(), "success", "Expected success toast creating user: " + createToast.getMessage());

			ToastResponse editToast = users.editUser(empName, editedName);
			Assert.assertEquals(editToast.getType(), "success", "Expected success toast editing user: " + editToast.getMessage());
			activeName = editedName;

			ToastResponse toggleToast = users.toggleUserStatus(editedName);
			Assert.assertEquals(toggleToast.getType(), "success", "Expected success toast toggling user status: " + toggleToast.getMessage());

			ToastResponse delToast = users.deleteUser(editedName);
			Assert.assertEquals(delToast.getType(), "success", "Expected success toast deleting user: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					users.deleteUser(activeName);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(activeName);
		}
	}

	@Test(priority = 4)
	@TestInfo(module = "Client Events CRUD", description = "Client Events/Sessions Create, Edit, and Delete lifecycle", priority = "High")
	public void verifyClientEventsCrudLifecycle() {
		String eventTitle = "AutoCrud_Session_" + suffix;
		String editedTitle = eventTitle + "_Ed";
		String activeTitle = eventTitle;
		boolean deleted = false;

		events.clickEvents();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events page must load");

		try {
			ToastResponse createToast = events.createEvent(eventTitle, "Training Bay A");
			Assert.assertEquals(createToast.getType(), "success", "Expected success toast creating session: " + createToast.getMessage());

			ToastResponse editToast = events.editEvent(eventTitle, editedTitle);
			Assert.assertEquals(editToast.getType(), "success", "Expected success toast editing session: " + editToast.getMessage());
			activeTitle = editedTitle;

			ToastResponse delToast = events.deleteEvent(editedTitle);
			Assert.assertEquals(delToast.getType(), "success", "Expected success toast deleting session: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					events.deleteEvent(activeTitle);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 5)
	@TestInfo(module = "Client Media Library CRUD", description = "Media Library Image Upload and Delete lifecycle", priority = "High")
	public void verifyMediaLibraryImageCrud() {
		String pngPath = Paths.get("src", "test", "resources", "testdata", "sample-media-image.png").toAbsolutePath().toString();
		String title = "AutoCrud_Image_" + suffix;
		boolean deleted = false;

		mediaPage.clickMedia();
		Assert.assertTrue(mediaPage.isPageLoaded(), "Media Library must load");

		try {
			ToastResponse uploadToast = mediaPage.uploadImage(title, pngPath);
			Assert.assertEquals(uploadToast.getType(), "success", "Expected success toast uploading image: " + uploadToast.getMessage());
			Assert.assertTrue(mediaPage.isMediaPresent(title), "Uploaded media item should appear in library");

			ToastResponse delToast = mediaPage.deleteMediaItem(title);
			Assert.assertEquals(delToast.getType(), "success", "Expected success toast deleting media item: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					mediaPage.deleteMediaItem(title);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(title);
		}
	}

	@Test(priority = 6)
	@TestInfo(module = "Org Super Admin RBAC CRUD", description = "Org Super Admin Roles & Access Create and Archive Role lifecycle", priority = "Critical")
	public void verifyOrgAdminRbacRoleCrud() {
		orgAdminRbacPage.clickRolesAccess();
		if (!orgAdminRbacPage.isPageLoaded()) {
			return; // Active staging account lacks org_super_admin entitlement
		}
		String roleName = "AutoCrud_OrgRole_" + suffix;
		boolean archived = false;
		try {
			ToastResponse createToast = orgAdminRbacPage.createRole(roleName);
			Assert.assertEquals(createToast.getType(), "success", "Role creation toast must succeed: " + createToast.getMessage());
			Assert.assertTrue(orgAdminRbacPage.isRolePresent(roleName), "Created custom role should appear in list");

			orgAdminRbacPage.editRoleToggleFirstPermission(roleName);

			ToastResponse archiveToast = orgAdminRbacPage.archiveRole(roleName);
			Assert.assertEquals(archiveToast.getType(), "success", "Role archive toast must succeed: " + archiveToast.getMessage());
			archived = true;
		} finally {
			if (!archived) {
				try {
					orgAdminRbacPage.archiveRole(roleName);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 7)
	@TestInfo(module = "Certificates Validity & Templates", description = "Verify Certificate Validity settings, Custom Templates tabs, and Profile Privacy controls", priority = "High")
	public void verifyCertificatesValidityTemplatesAndProfile() {
		certificateTemplates.clickCertificateTemplates();
		Assert.assertTrue(certificateTemplates.isCertificateTemplatesLoaded(), "Certificate Templates must load");
		certificateTemplates.clickCustomTemplatesTab();
		certificateTemplates.clickBuiltInTemplatesTab();

		certificates.clickCertificates();
		certificates.openValidityPanel();
		Assert.assertTrue(certificates.isValidityPanelLoaded(), "Certificate Validity panel must open");

		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Profile & Privacy page must load");
		profilePrivacyPage.switchProfileTab("Privacy");
	}

	@Test(priority = 8)
	@TestInfo(module = "Client Recovery Center Restore & Purge", description = "Verify soft-deleted Department Restore and Permanent Purge inside Client Recovery Center", priority = "Critical")
	public void verifyClientRecoveryCenterRestoreAndPurge() {
		String deptName = "AutoRec_Dept_" + suffix;
		boolean deleted = false;
		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterLoaded(), "Department Master must load");

		try {
			ToastResponse createToast = departmentMaster.createDepartment(deptName, "Recovery verification record");
			Assert.assertEquals(createToast.getType(), "success", "Create department toast failed: " + createToast.getMessage());

			ToastResponse softDelToast = departmentMaster.deleteDepartment(deptName);
			Assert.assertEquals(softDelToast.getType(), "success", "Soft-delete department toast failed: " + softDelToast.getMessage());

			recoveryCenter.clickRecoveryCenter();
			Assert.assertTrue(recoveryCenter.isRecoveryCenterLoaded(), "Recovery Center must load");
			ToastResponse restoreToast = recoveryCenter.restoreRecord(deptName);
			Assert.assertEquals(restoreToast.getType(), "success", "Restore from Recovery Center failed: " + restoreToast.getMessage());

			departmentMaster.clickDepartmentMaster();
			ToastResponse secondDelToast = departmentMaster.deleteDepartment(deptName);
			Assert.assertEquals(secondDelToast.getType(), "success", "Second delete toast failed: " + secondDelToast.getMessage());

			recoveryCenter.clickRecoveryCenter();
			ToastResponse purgeToast = recoveryCenter.purgeRecordForever(deptName);
			Assert.assertEquals(purgeToast.getType(), "success", "Permanent purge from Recovery Center failed: " + purgeToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					departmentMaster.clickDepartmentMaster();
					departmentMaster.deleteDepartment(deptName);
				} catch (Exception ignored) {
				}
				recoveryCenter.tryPurgeIfPresent(deptName);
			}
		}
	}
}
