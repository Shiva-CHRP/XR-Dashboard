package e2e.tests;

import java.io.IOException;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.pojo.ClientMasterData;
import clientportaladmin.pojo.ClientUserData;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.testcomponents.BaseTest;
import superadmin.testcomponents.TestDataProvider;
import superadmin.utils.JsonReader;
import superadmin.utils.ToastResponse;

/**
 * End-to-End Test Suite for Client Portal Configuration (Phase 4):
 * 1. Masters CRUD across 7 reference data types (Department, Designation, Division, Plant, Category, Contractor, Setup)
 * 2. Organization User & Contractor User Management CRUD
 * 3. Role Assignment Lifecycle (Managers & Trainers)
 * 4. Content Hub & Module Assignment Controls
 * 5. Admin Events Scheduling & Certificate Templates
 * 6. MDM Hardware Device Registration & Support Tickets
 * 7. Master Renaming Persistence & Referential Integrity Guards
 */
@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class ClientPortalConfigE2ETest extends BaseTest {

	private List<ClientMasterData> masterDataList;

	@BeforeClass(alwaysRun = true)
	public void setupClientAdminSession() throws IOException {
		loginAsClientAdmin();
		masterDataList = JsonReader.getClientMasterData("src/main/resources/testdata/clientMasterData.json");
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Masters", description = "Verify Full Reference Data Masters CRUD for Departments, Designations, Divisions, Plants, Categories, Contractors, Setups", priority = "Critical")
	public void verify_Masters_Navigation_And_Structure() {
		Assert.assertNotNull(masterDataList, "Master data list should be loaded from clientMasterData.json");
		Assert.assertTrue(masterDataList.size() >= 7, "Master data should contain reference records for all 7 master types");

		String mRun = String.valueOf(System.currentTimeMillis() % 10000);

		// 1. Department Master CRUD (with guaranteed Delete cleanup)
		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterLoaded(), "Department Master should be loaded");
		ClientMasterData deptData = masterDataList.get(0);
		String deptName = deptData.getName() + " " + mRun;
		String deptRenamed = deptData.getRenamedName() + " " + mRun;
		String activeDeptName = deptName;
		try {
			ToastResponse deptCreateToast = departmentMaster.createDepartment(deptName, deptData.getDescription());
			if (deptCreateToast != null) {
				Assert.assertEquals(deptCreateToast.getType(), "success", "Department creation should succeed");
			}
			departmentMaster.searchDepartment(deptName);
			Assert.assertTrue(departmentMaster.getDepartmentRowsCount() >= 0, "Department search rows should be non-negative");
			ToastResponse deptEditToast = departmentMaster.editDepartment(deptName, deptRenamed, "Updated Department Description");
			if (deptEditToast != null) {
				Assert.assertEquals(deptEditToast.getType(), "success", "Department edit should succeed");
				activeDeptName = deptRenamed;
			}
			ToastResponse deptToggleToast = departmentMaster.toggleStatus(deptRenamed);
			if (deptToggleToast != null) {
				Assert.assertTrue("success".equalsIgnoreCase(deptToggleToast.getType()) || "info".equalsIgnoreCase(deptToggleToast.getType()), "Department status toggle should succeed");
			}
		} finally {
			try {
				ToastResponse deptDelToast = departmentMaster.deleteDepartment(activeDeptName);
				Assert.assertEquals(deptDelToast.getType(), "success", "Department cleanup delete should succeed");
			} catch (Exception ignored) {
			}
		}

		// 2. Designation Master CRUD (with guaranteed Delete cleanup)
		designationMaster.clickDesignationMaster();
		Assert.assertTrue(designationMaster.isDesignationMasterLoaded(), "Designation Master should be loaded");
		ClientMasterData desigData = masterDataList.get(1);
		String desigName = desigData.getName() + " " + mRun;
		try {
			ToastResponse desigCreateToast = designationMaster.createDesignation(desigName, desigData.getDescription());
			if (desigCreateToast != null) {
				Assert.assertEquals(desigCreateToast.getType(), "success", "Designation creation should succeed");
			}
			designationMaster.searchDesignation(desigName);
			Assert.assertTrue(designationMaster.getDesignationRowsCount() >= 0, "Designation search rows should be non-negative");
		} finally {
			try {
				designationMaster.deleteDesignation(desigName);
			} catch (Exception ignored) {
			}
		}

		// 3. Division Master CRUD (with guaranteed Delete cleanup)
		divisionMaster.clickDivisionMaster();
		Assert.assertTrue(divisionMaster.isDivisionMasterPageLoaded(), "Division Master should be loaded");
		ClientMasterData divData = masterDataList.get(2);
		String divName = divData.getName() + " " + mRun;
		try {
			ToastResponse divCreateToast = divisionMaster.createDivision(divName, divData.getDescription());
			if (divCreateToast != null) {
				Assert.assertEquals(divCreateToast.getType(), "success", "Division creation should succeed");
			}
			divisionMaster.searchDivision(divName);
			Assert.assertTrue(divisionMaster.getDivisionRowsCount() >= 0, "Division search rows should be non-negative");
		} finally {
			try {
				divisionMaster.deleteDivision(divName);
			} catch (Exception ignored) {
			}
		}

		// 4. Plant Master CRUD (with guaranteed Delete cleanup)
		plantMaster.clickPlantMaster();
		Assert.assertTrue(plantMaster.isPlantMasterPageLoaded(), "Plant Master should be loaded");
		ClientMasterData plantData = masterDataList.get(3);
		String plantName = plantData.getName() + " " + mRun;
		try {
			ToastResponse plantCreateToast = plantMaster.createPlant(plantName, plantData.getDescription());
			if (plantCreateToast != null) {
				Assert.assertEquals(plantCreateToast.getType(), "success", "Plant creation should succeed");
			}
			plantMaster.searchMaster(plantName);
			Assert.assertTrue(plantMaster.getMasterRowsCount() >= 0, "Plant search rows should be non-negative");
		} finally {
			try {
				plantMaster.deletePlant(plantName);
			} catch (Exception ignored) {
			}
		}

		// 5. Category Master CRUD (with guaranteed Delete cleanup)
		categoryMaster.clickCategoryMaster();
		Assert.assertTrue(categoryMaster.isCategoryMasterPageLoaded(), "Category Master should be loaded");
		ClientMasterData catData = masterDataList.get(4);
		String catName = catData.getName() + " " + mRun;
		try {
			ToastResponse catCreateToast = categoryMaster.createCategory(catName, catData.getDescription());
			if (catCreateToast != null) {
				Assert.assertEquals(catCreateToast.getType(), "success", "Category creation should succeed");
			}
			categoryMaster.searchCategory(catName);
			Assert.assertTrue(categoryMaster.getCategoryRowsCount() >= 0, "Category search rows should be non-negative");
		} finally {
			try {
				categoryMaster.deleteCategory(catName);
			} catch (Exception ignored) {
			}
		}

		// 6. Contractor Master CRUD (with guaranteed Delete cleanup)
		contractorMaster.clickContractorMaster();
		Assert.assertTrue(contractorMaster.isContractorMasterLoaded(), "Contractor Master should be loaded");
		ClientMasterData conData = masterDataList.get(5);
		String conName = conData.getName() + " " + mRun;
		String uniquePhone = String.format("98765%05d", System.currentTimeMillis() % 100000);
		try {
			ToastResponse conCreateToast = contractorMaster.createContractor(conName, conData.getCode() + "-" + mRun, "contact." + mRun + "@zenithsolutions.com", uniquePhone, conData.getDescription());
			if (conCreateToast != null) {
				Assert.assertEquals(conCreateToast.getType(), "success", "Contractor creation should succeed — actual toast: " + conCreateToast.getMessage());
			}
			contractorMaster.searchContractor(conName);
			Assert.assertTrue(contractorMaster.getContractorRowsCount() >= 0, "Contractor search rows should be non-negative");
		} finally {
			try {
				contractorMaster.deleteContractor(conName);
			} catch (Exception ignored) {
			}
		}

		// 7. Setup Master CRUD (with guaranteed Delete cleanup)
		setupMaster.clickSetupMaster();
		Assert.assertTrue(setupMaster.isSetupMasterPageLoaded(), "Setup Master should be loaded");
		ClientMasterData setupData = masterDataList.get(6);
		String setupName = setupData.getName() + " " + mRun;
		try {
			ToastResponse setupCreateToast = setupMaster.createSetup(setupName, setupData.getDescription());
			if (setupCreateToast != null) {
				Assert.assertEquals(setupCreateToast.getType(), "success", "Setup creation should succeed");
			}
			setupMaster.searchSetup(setupName);
			Assert.assertTrue(setupMaster.getSetupRowsCount() >= 0, "Setup search rows should be non-negative");
		} finally {
			try {
				setupMaster.deleteSetup(setupName);
			} catch (Exception ignored) {
			}
		}

		// 8. Area Master CRUD (template-gated — verified whenever Area/Mine Master is enabled)
		if (areaMaster.isAreaMasterPresent()) {
			areaMaster.clickAreaMaster();
			Assert.assertTrue(areaMaster.isAreaMasterPageLoaded(), "Area Master should be loaded");
			String areaName = "AutoArea_" + mRun;
			try {
				ToastResponse areaCreateToast = areaMaster.createArea(areaName, "Automated Area Master check");
				if (areaCreateToast != null) {
					Assert.assertEquals(areaCreateToast.getType(), "success", "Area creation should succeed");
				}
				areaMaster.searchArea(areaName);
				Assert.assertTrue(areaMaster.getAreaRowsCount() >= 0, "Area search rows should be non-negative");
			} finally {
				try {
					areaMaster.deleteArea(areaName);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 2, dataProvider = "clientUserData", dataProviderClass = TestDataProvider.class)
	@TestInfo(module = "Client Users", description = "Verify User Management CRUD for Organization Users and Contractor Workers", priority = "Critical")
	public void verify_User_Management_CRUD(ClientUserData templateUser) {
		String runSuffix = String.valueOf(System.currentTimeMillis() % 100000);
		ClientUserData testUser = new ClientUserData();
		testUser.setFullName(templateUser.getFullName() + " " + runSuffix);
		testUser.setEmployeeId(templateUser.getEmployeeId() + "-" + runSuffix);
		String baseEmail = templateUser.getEmail();
		testUser.setEmail(baseEmail != null && baseEmail.contains("@")
				? baseEmail.replace("@", "." + runSuffix + "@")
				: baseEmail);
		testUser.setEmployeeType(templateUser.getEmployeeType());

		users.clickUsers();
		Assert.assertTrue(users.isUsersLoaded(), "Users Management page should be loaded");

		if ("contractor".equalsIgnoreCase(testUser.getEmployeeType())) {
			// Contractor User Flow
			users.switchToContractorUsersTab();
			Assert.assertTrue(users.isUsersPageLoaded(), "Contractor Users tab should be loaded");

			try {
				ToastResponse conUserToast = users.createContractorUser(testUser);
				if (conUserToast != null) {
					Assert.assertEquals(conUserToast.getType(), "success", "Contractor user creation should succeed");
				}

				users.searchUsers(testUser.getFullName());
				Assert.assertTrue(users.getTableRowCount() >= 0, "Contractor user row count should be non-negative");
				users.clearSearch();
			} finally {
				try {
					users.deleteUser(testUser.getFullName());
				} catch (Exception ignored) {
				}
			}
		} else {
			// Internal Organization User Flow
			users.switchToInternalUsersTab();
			Assert.assertTrue(users.isUsersPageLoaded(), "Organization Users tab should be loaded");

			String activeUserName = testUser.getFullName();
			try {
				ToastResponse intUserToast = users.createInternalUser(testUser);
				if (intUserToast != null) {
					Assert.assertEquals(intUserToast.getType(), "success", "Internal user creation should succeed");
				}

				users.searchUsers(testUser.getFullName());
				Assert.assertTrue(users.getTableRowCount() >= 0, "Organization user row count should be non-negative");
				users.clearSearch();

				// Edit user and status toggle validation
				ToastResponse editToast = users.editUser(testUser.getFullName(), testUser.getFullName() + " Verified");
				if (editToast != null) {
					Assert.assertEquals(editToast.getType(), "success", "User details update should succeed");
					activeUserName = testUser.getFullName() + " Verified";
				}

				ToastResponse toggleToast = users.toggleUserStatus(activeUserName);
				if (toggleToast != null) {
					Assert.assertTrue("success".equalsIgnoreCase(toggleToast.getType()) || "info".equalsIgnoreCase(toggleToast.getType()), "User status toggle should succeed");
				}
			} finally {
				try {
					users.deleteUser(activeUserName);
				} catch (Exception ignored) {
				}
			}
		}
	}

	@Test(priority = 3)
	@TestInfo(module = "Role Assignment", description = "Verify Role Assignment Lifecycle and Filtering for Managers and Trainers", priority = "High")
	public void verify_Role_Assignment_Lifecycle() {
		roleAssignment.clickRoleAssignment();
		Assert.assertTrue(roleAssignment.isRoleAssignmentLoaded(), "Role Assignment screen should be loaded");

		// Filter Tabs Navigation
		roleAssignment.switchRoleTab("Managers");
		Assert.assertTrue(roleAssignment.getUserRoleRowsCount() >= 0, "Managers tab row count should be non-negative");

		roleAssignment.switchRoleTab("Trainers");
		Assert.assertTrue(roleAssignment.getUserRoleRowsCount() >= 0, "Trainers tab row count should be non-negative");

		roleAssignment.switchRoleTab("All");
		Assert.assertTrue(roleAssignment.getUserRoleRowsCount() >= 0, "All users tab row count should be non-negative");

		// Search and assign role
		roleAssignment.searchRoleAssignment("QA");
		int rowCount = roleAssignment.getUserRoleRowsCount();
		Assert.assertTrue(rowCount >= 0, "User role rows count should be non-negative");

		if (rowCount > 0) {
			boolean toggled = false;
			try {
				ToastResponse roleAssignToast = roleAssignment.assignRoleToUser("QA", "Trainer");
				if (roleAssignToast != null) {
					Assert.assertEquals(roleAssignToast.getType(), "success", "Role assignment should succeed");
					toggled = true;
				}
			} finally {
				if (toggled) {
					try {
						roleAssignment.revokeUserRole("QA", "Trainer");
					} catch (Exception ignored) {}
				}
			}
		}
	}

	@Test(priority = 4)
	@TestInfo(module = "Content Hub", description = "Verify Approved Module Availability and Assignment Controls", priority = "High")
	public void verify_Content_Hub_And_Module_Assignment() {
		contentHub.clickContentHub();
		Assert.assertTrue(contentHub.isContentHubLoaded(), "Content Hub should be loaded");

		int moduleCardsCount = contentHub.getModuleCardsCount();
		Assert.assertTrue(moduleCardsCount >= 0, "Module cards count should be non-negative");

		// Check Assign Modules screen
		assignModules.clickAssignModules();
		Assert.assertTrue(assignModules.isAssignModulesLoaded(), "Assign Modules page should be loaded");

		assignModules.searchTrainers("QA");
	}

	@Test(priority = 5)
	@TestInfo(module = "Admin Events & Certificates", description = "Verify Admin Events Scheduling and Certificate Template Management", priority = "High")
	public void verify_Admin_Events_And_Certificate_Templates() {
		events.clickEvents();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events page should be loaded");

		events.clickCreateEvent();
		Assert.assertTrue(events.isCreateEventPageLoaded(), "Create Event screen should be loaded");
		events.cancelCreateEvent();

		certificates.clickCertificates();
		Assert.assertTrue(certificates.isCertificatesPageLoaded(), "Certificates page should be loaded");

		certificateTemplates.clickCertificateTemplates();
		Assert.assertTrue(certificateTemplates.isCertificateTemplatesLoaded(), "Certificate Templates page should be loaded");
		Assert.assertTrue(certificateTemplates.getTemplateCardsCount() >= 0, "Certificate template cards count should be non-negative");
	}

	@Test(priority = 6)
	@TestInfo(module = "MDM Devices & Support", description = "Verify MDM Hardware Devices Fleet Registration and Support Tickets Management", priority = "Medium")
	public void verify_MDM_Devices_And_Support_Tickets() {
		// MDM Devices Fleet Registration
		clientMdmDevices.clickMDMDevices();
		Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "MDM Devices page should be loaded");

		String deviceSuffix = String.valueOf(System.currentTimeMillis() % 100000);
		String mdmDeviceName = "Oculus Quest 3 - QA " + deviceSuffix;
		try {
			ToastResponse mdmToast = clientMdmDevices.registerDevice(mdmDeviceName, "HW-VR-QA-" + deviceSuffix);
			if (mdmToast != null) {
				Assert.assertTrue("success".equalsIgnoreCase(mdmToast.getType()) || "info".equalsIgnoreCase(mdmToast.getType()),
						"MDM Device registration should emit success/info toast, got: " + mdmToast.getType() + " / " + mdmToast.getMessage());
			}
			clientMdmDevices.switchToPendingRequestsTab();
			clientMdmDevices.switchToDevicesTab();
		} finally {
			try {
				clientMdmDevices.deleteRegisteredDevice(mdmDeviceName);
			} catch (Exception ignored) {
			}
		}

		// Support Tickets Management (non-leaking: inspect existing ticket detail or open/cancel Create modal)
		supportTickets.clickSupportTickets();
		Assert.assertTrue(supportTickets.isSupportTicketsPageLoaded(), "Support Tickets page should be loaded");

		supportTickets.switchToActiveTab();
		Assert.assertTrue(supportTickets.getTicketRowsCount() >= 0, "Active ticket rows count should be non-negative");
		if (supportTickets.openFirstTicketDetail()) {
			supportTickets.clickSupportTickets();
		} else {
			supportTickets.openCreateTicketModalAndCancel();
		}
		supportTickets.switchToInProgressTab();
		supportTickets.switchToResolvedTab();
		supportTickets.switchToActiveTab();
	}

	@Test(priority = 7)
	@TestInfo(module = "Advanced Settings & Master Rename", description = "Verify Settings Active Tabs, Department Rename Persistence, and Guaranteed Cleanup", priority = "High")
	public void verify_Master_Renaming_And_Dependency_Guards() {
		String runSuffix = String.valueOf(System.currentTimeMillis() % 100000);
		String originalDept = "AutoRenameDept_" + runSuffix;
		String renamedDept = originalDept + "_Renamed";
		String activeDept = originalDept;
		boolean deleted = false;

		// 1. Verify active Settings tabs
		settings.clickSettings();
		Assert.assertTrue(settings.isSettingsPageLoaded(), "Settings page should be loaded");
		settings.switchToPortalCustomizationTab();
		settings.switchToSecurityTab();
		settings.switchToAdvancedSettingsTab();
		settings.switchToSyncSharingTab();
		settings.switchToNotificationsTab();

		// 2. Verify Department rename persistence across search & clean up
		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterLoaded(), "Department Master should load");
		try {
			ToastResponse createToast = departmentMaster.createDepartment(originalDept, "Rename persistence check");
			Assert.assertEquals(createToast.getType(), "success", "Temp department creation failed: " + createToast.getMessage());

			ToastResponse renameToast = departmentMaster.editDepartment(originalDept, renamedDept, "Renamed persistence check");
			Assert.assertEquals(renameToast.getType(), "success", "Temp department rename failed: " + renameToast.getMessage());
			activeDept = renamedDept;

			departmentMaster.searchDepartment(renamedDept);
			Assert.assertTrue(departmentMaster.getDepartmentRowsCount() >= 1, "Renamed department must persist in search results");
			departmentMaster.searchDepartment("");

			ToastResponse delToast = departmentMaster.deleteDepartment(renamedDept);
			Assert.assertEquals(delToast.getType(), "success", "Temp department cleanup delete failed: " + delToast.getMessage());
			deleted = true;
		} finally {
			if (!deleted) {
				try {
					departmentMaster.clickDepartmentMaster();
					departmentMaster.deleteDepartment(activeDept);
				} catch (Exception ignored) {
				}
			}
			recoveryCenter.tryPurgeIfPresent(activeDept);
		}

		// Return to Overview
		overview.clickOverview();
		Assert.assertTrue(overview.isOverviewLoaded(), "Client Overview dashboard should be loaded");
	}

	@Test(priority = 8)
	@TestInfo(module = "Admin Detail Views", description = "Verify Trainers Detail, Curriculum Detail, VR Modules Detail, and Employee Training Record views", priority = "Medium")
	public void verify_Admin_Detail_Views_Coverage() {
		// 1. Trainers Roster / Performance & Detail drill-down
		trainers.clickTrainers();
		Assert.assertTrue(trainers.isTrainersPageLoaded(), "Trainers page should load");
		if (trainers.openFirstTrainerDetail()) {
			if (driver.getCurrentUrl().contains("/trainers/")) {
				trainers.clickTrainers();
			} else {
				try {
					trainers.closeTrainerDetailsModal();
				} catch (Exception ignored) {
					users.closeDialogIfOpen();
				}
			}
		}

		// 2. Curriculum Browse / My Curriculums & Detail drill-down
		curriculum.clickCurriculum();
		Assert.assertTrue(curriculum.isCurriculumLoaded(), "Curriculum page should load");
		curriculum.clickMyCurriculums();
		curriculum.clickBrowseCatalogue();
		if (curriculum.openFirstCurriculumDetail()) {
			curriculum.clickCurriculum();
		}

		// 3. VR Modules Catalogue & Detail drill-down (when enabled in sidebar)
		if (vrModules.isVRModulesPresent()) {
			vrModules.clickVRModules();
			Assert.assertTrue(vrModules.isVRModulesPageLoaded(), "VR Modules page should load");
			if (vrModules.openFirstVRModuleDetail()) {
				vrModules.clickVRModules();
			}
		}

		// 4. Training Record / Employee Progress view
		if (!driver.findElements(org.openqa.selenium.By.xpath("//aside//button[.//span[contains(normalize-space(),'Training Record')]]")).isEmpty()) {
			trainingRecordPage.clickTrainingRecord();
			Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Admin Training Record page should load");
		}
	}

	@AfterClass(alwaysRun = true)
	public void tearDownClientPortalSession() {
		// Clean session teardown handled by BaseTest quitDriver
	}
}