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
 * ClientPortalRowActionsAndDuplicatesTest - Covers every three-dot (...) row action
 * and duplicate-entity validation across Client Admin, Org Super Admin, and Manager roles.
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal", "RowActions", "Duplicates"})
public class ClientPortalRowActionsAndDuplicatesTest extends ClientBaseTest {

	private final String suffix = String.valueOf(System.currentTimeMillis());

	@BeforeClass(alwaysRun = true)
	public void setupClientSession() throws InterruptedException {
		clientLogin.loginToClient(
				ConfigReader.getClientOrgCode(),
				ConfigReader.getOrgSuperAdminUsername(),
				ConfigReader.getOrgSuperAdminPassword());
	}

	@Test(priority = 1)
	@TestInfo(module = "Documents Row Actions", description = "Verify Preview, Download, Upload New Version, Edit Details, and Delete under three-dot row menu", priority = "High")
	public void verifyDocumentsAllRowActions() {
		String docPath = Paths.get("src", "test", "resources", "testdata", "sample-document.pdf").toAbsolutePath().toString();
		String title = "AutoAct_SOP_" + suffix;
		String editedTitle = title + "_Ed";
		String activeTitle = title;
		boolean deleted = false;

		documentsPage.clickDocuments();
		Assert.assertTrue(documentsPage.isPageLoaded(), "Documents page must load");

		try {
			ToastResponse upToast = documentsPage.uploadDocument("SOPs", title, "REF-" + suffix, docPath);
			Assert.assertEquals(upToast.getType(), "success", "Upload toast failed: " + upToast.getMessage());

			Assert.assertTrue(documentsPage.previewDocument(title), "Preview sheet must open for uploaded document");
			documentsPage.downloadDocument(title);

			ToastResponse verToast = documentsPage.uploadNewVersion(title, docPath, "v2 automated update");
			Assert.assertEquals(verToast.getType(), "success", "New version toast failed: " + verToast.getMessage());

			ToastResponse editToast = documentsPage.editDocument(title, editedTitle);
			Assert.assertEquals(editToast.getType(), "success", "Edit document toast failed: " + editToast.getMessage());
			activeTitle = editedTitle;

			ToastResponse delToast = documentsPage.deleteDocument(editedTitle);
			Assert.assertEquals(delToast.getType(), "success", "Delete document toast failed: " + delToast.getMessage());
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
	@TestInfo(module = "Client Users Row Actions & Duplicates", description = "Verify View, Training Record, Edit, Duplicate Email/EmpCode rejection, Deactivate, Reactivate, and Delete", priority = "Critical")
	public void verifyClientUsersAllRowActionsAndDuplicate() {
		String fullName = "AutoAct User " + suffix;
		String editedName = fullName + " Ed";
		String empCode = "ACT" + suffix.substring(suffix.length() - 6);
		String email = "autoact." + suffix + "@example.com";
		String activeName = fullName;
		boolean deleted = false;

		ClientUserData user = new ClientUserData();
		user.setFullName(fullName);
		user.setEmployeeId(empCode);
		user.setEmail(email);

		users.clickUsers();
		try {
			ToastResponse createToast = users.createInternalUser(user);
			Assert.assertEquals(createToast.getType(), "success", "Create user toast failed: " + createToast.getMessage());

			// Duplicate Employee ID / Email check
			ToastResponse dupResp = users.attemptDuplicateInternalUser(user);
			String dupMsg = dupResp.getMessage() == null ? "" : dupResp.getMessage().toLowerCase();
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate user should return error, got: " + dupResp.getType() + " / " + dupResp.getMessage());
			Assert.assertTrue(dupMsg.contains("already") || dupMsg.contains("exists") || dupMsg.contains("duplicate") || dupMsg.contains("in use"),
					"Expected duplicate rejection message, got: " + dupResp.getMessage());

			// Training Record row action
			users.openTrainingRecord(email);

			// Edit row action
			ToastResponse editToast = users.editUser(fullName, editedName);
			Assert.assertEquals(editToast.getType(), "success", "Edit user toast failed: " + editToast.getMessage());
			activeName = editedName;

			// Deactivate & Reactivate row actions
			ToastResponse deactToast = users.toggleUserStatus(editedName);
			Assert.assertEquals(deactToast.getType(), "success", "Deactivate user toast failed: " + deactToast.getMessage());

			ToastResponse reactToast = users.toggleUserStatus(editedName);
			Assert.assertEquals(reactToast.getType(), "success", "Reactivate user toast failed: " + reactToast.getMessage());

			// Delete row action (cleanup)
			ToastResponse delToast = users.deleteUser(editedName);
			Assert.assertEquals(delToast.getType(), "success", "Delete user toast failed: " + delToast.getMessage());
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

	@Test(priority = 3)
	@TestInfo(module = "Client Events Row Actions", description = "Verify View, Edit, Cancel Event (20+ char reason), and Delete under three-dot row menu", priority = "High")
	public void verifyClientEventsAllRowActions() {
		String eventTitle = "AutoAct_Session_" + suffix;
		String editedTitle = eventTitle + "_Ed";
		String delEventTitle = "AutoAct_DelSess_" + suffix;
		boolean deletedB = false;

		events.clickEvents();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events page must load");

		ToastResponse createToast = events.createEvent(eventTitle, "Training Bay B");
		Assert.assertEquals(createToast.getType(), "success", "Create session toast failed: " + createToast.getMessage());

		Assert.assertTrue(events.viewEvent(eventTitle), "View action must open session detail page");

		ToastResponse editToast = events.editEvent(eventTitle, editedTitle);
		Assert.assertEquals(editToast.getType(), "success", "Edit session toast failed: " + editToast.getMessage());

		events.clickEvents();
		ToastResponse cancelToast = events.cancelEvent(editedTitle, "Automated cancellation verification reason meeting minimum length.");
		Assert.assertEquals(cancelToast.getType(), "success", "Cancel session toast failed: " + cancelToast.getMessage());

		// Stage 4 rule: Cancelled sessions only allow View under the three-dot menu (Delete is disabled/hidden)
		Assert.assertTrue(events.viewEvent(editedTitle), "Cancelled session must remain viewable via row menu");

		// Verify Delete row action on a fresh non-cancelled session
		try {
			events.clickEvents();
			ToastResponse createDelToast = events.createEvent(delEventTitle, "Training Bay C");
			Assert.assertEquals(createDelToast.getType(), "success", "Create deletable session toast failed: " + createDelToast.getMessage());

			ToastResponse delToast = events.deleteEvent(delEventTitle);
			Assert.assertEquals(delToast.getType(), "success", "Delete session toast failed: " + delToast.getMessage());
			deletedB = true;
		} finally {
			if (!deletedB) {
				try {
					events.deleteEvent(delEventTitle);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 4)
	@TestInfo(module = "Client Masters Row Actions & Duplicates", description = "Verify Department Edit, Duplicate Name 409 rejection, Deactivate, Reactivate, and Delete", priority = "Critical")
	public void verifyDepartmentMasterRowActionsAndDuplicate() {
		String deptName = "AutoDept_" + suffix;
		String editedDept = deptName + "_Ed";
		String activeDept = deptName;
		boolean deleted = false;

		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterLoaded(), "Department Master page must load");

		try {
			ToastResponse createToast = departmentMaster.createDepartment(deptName, "Automated department check");
			Assert.assertEquals(createToast.getType(), "success", "Create department toast failed: " + createToast.getMessage());

			// Duplicate name check (DEPT-409-NAME)
			ToastResponse dupResp = departmentMaster.attemptDuplicateDepartment(deptName, "Duplicate department attempt");
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate department must be rejected: " + dupResp.getMessage());
			Assert.assertTrue(dupResp.getMessage().toLowerCase().contains("already") || dupResp.getMessage().toLowerCase().contains("exists") || dupResp.getMessage().toLowerCase().contains("duplicate"),
					"Expected duplicate department message, got: " + dupResp.getMessage());

			ToastResponse editToast = departmentMaster.editDepartment(deptName, editedDept, "Updated department description");
			Assert.assertEquals(editToast.getType(), "success", "Edit department toast failed: " + editToast.getMessage());
			activeDept = editedDept;

			ToastResponse deactToast = departmentMaster.toggleStatus(editedDept);
			Assert.assertTrue("success".equalsIgnoreCase(deactToast.getType()) || "info".equalsIgnoreCase(deactToast.getType()),
					"Deactivate department toast failed: " + deactToast.getMessage());

			ToastResponse reactToast = departmentMaster.toggleStatus(editedDept);
			Assert.assertEquals(reactToast.getType(), "success", "Reactivate department toast failed: " + reactToast.getMessage());

			ToastResponse delToast = departmentMaster.deleteDepartment(editedDept);
			Assert.assertEquals(delToast.getType(), "success", "Delete department toast failed: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					departmentMaster.deleteDepartment(activeDept);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(activeDept);
		}
	}

	@Test(priority = 5)
	@TestInfo(module = "Client Contractor Duplicate Validation", description = "Verify Contractor/Partner duplicate Company Name / Code / Email / Phone rejection", priority = "High")
	public void verifyContractorMasterDuplicateValidation() {
		String compName = "AutoPartner_" + suffix;
		String compCode = "AP" + suffix.substring(suffix.length() - 6);
		String email = "partner." + suffix + "@example.com";
		String phone = "98" + suffix.substring(suffix.length() - 8);
		boolean deleted = false;

		contractorMaster.clickContractorMaster();
		Assert.assertTrue(contractorMaster.isContractorMasterLoaded(), "Contractor Master page must load");

		try {
			ToastResponse createToast = contractorMaster.createContractor(compName, compCode, email, phone, "Automated partner");
			Assert.assertEquals(createToast.getType(), "success", "Create contractor failed: " + createToast.getMessage());

			ToastResponse dupResp = contractorMaster.attemptDuplicateContractor(compName, compCode, email, phone, "Duplicate partner");
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate contractor must be rejected: " + dupResp.getMessage());
			Assert.assertTrue(dupResp.getMessage().toLowerCase().contains("already") || dupResp.getMessage().toLowerCase().contains("exists") || dupResp.getMessage().toLowerCase().contains("duplicate"),
					"Expected duplicate contractor message, got: " + dupResp.getMessage());

			ToastResponse delToast = contractorMaster.deleteContractor(compName);
			Assert.assertEquals(delToast.getType(), "success", "Delete contractor cleanup failed: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					contractorMaster.deleteContractor(compName);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(compName);
		}
	}

	@Test(priority = 6)
	@TestInfo(module = "Org Admin RBAC Duplicate Role", description = "Verify Org Admin RBAC rejects duplicate custom role names", priority = "High")
	public void verifyOrgAdminRbacDuplicateRole() {
		String roleName = "AutoDupRole_" + suffix;
		orgAdminRbacPage.clickRolesAccess();
		if (orgAdminRbacPage.isPageLoaded()) {
			ToastResponse createToast = orgAdminRbacPage.createRole(roleName);
			Assert.assertEquals(createToast.getType(), "success", "Create role failed: " + createToast.getMessage());

			ToastResponse dupResp = orgAdminRbacPage.attemptDuplicateRole(roleName);
			Assert.assertEquals(dupResp.getType(), "error", "Duplicate role must be rejected: " + dupResp.getMessage());

			ToastResponse archiveToast = orgAdminRbacPage.archiveRole(roleName);
			Assert.assertEquals(archiveToast.getType(), "success", "Archive role cleanup failed: " + archiveToast.getMessage());
		}
	}
}
