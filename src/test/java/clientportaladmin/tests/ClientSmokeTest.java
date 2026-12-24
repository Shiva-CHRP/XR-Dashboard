package clientportaladmin.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;

@Listeners(Listener.class)
@Test(groups = {"Smoke", "Clientportal", "Regression"})
public class ClientSmokeTest extends ClientBaseTest {

	String orgCode = ConfigReader.getClientOrgCode();
	String email = ConfigReader.getClientUsername();
	String password = ConfigReader.getClientPassword();

	@Test(priority = 1)
	@TestInfo(module = "Client Login", description = "Login to Client Portal with Org Code, Email and Password", priority = "Critical")
	public void login_To_Client_Application() throws InterruptedException {
		clientLogin.loginToClient(orgCode, email, password);
		Assert.assertTrue(overview.isOverviewPageLoaded(), "Client Overview dashboard should load post-login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Navigation", description = "Navigate to Client Overview Dashboard", priority = "High")
	public void navigate_To_Overview() {
		overview.clickOverview();
		Assert.assertTrue(overview.isOverviewPageLoaded(), "Overview dashboard should load");
	}

	@Test(priority = 3, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Masters", description = "Navigate to Department Master screen", priority = "High")
	public void navigate_To_Department_Master() {
		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterPageLoaded(), "Department Master should load");
	}

	@Test(priority = 4, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Masters", description = "Navigate to Designation Master screen", priority = "High")
	public void navigate_To_Designation_Master() {
		designationMaster.clickDesignationMaster();
		Assert.assertTrue(designationMaster.isDesignationMasterPageLoaded(), "Designation Master should load");
	}

	@Test(priority = 5, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Masters", description = "Navigate to Contractor Master screen", priority = "High")
	public void navigate_To_Contractor_Master() {
		contractorMaster.clickContractorMaster();
		Assert.assertTrue(contractorMaster.isContractorMasterPageLoaded(), "Contractor Master should load");
	}

	@Test(priority = 6, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Masters", description = "Navigate to enabled template-gated Master screens (Plant, Division, Category, Setup, Area)", priority = "Medium")
	public void navigate_To_Template_Gated_Masters() {
		if (plantMaster.isPlantMasterPresent()) {
			plantMaster.clickPlantMaster();
			Assert.assertTrue(plantMaster.isPlantMasterPageLoaded(), "Plant Master should load");
		}
		if (divisionMaster.isDivisionMasterPresent()) {
			divisionMaster.clickDivisionMaster();
			Assert.assertTrue(divisionMaster.isDivisionMasterPageLoaded(), "Division Master should load");
		}
		if (categoryMaster.isCategoryMasterPresent()) {
			categoryMaster.clickCategoryMaster();
			Assert.assertTrue(categoryMaster.isCategoryMasterPageLoaded(), "Category Master should load");
		}
		if (setupMaster.isSetupMasterPresent()) {
			setupMaster.clickSetupMaster();
			Assert.assertTrue(setupMaster.isSetupMasterPageLoaded(), "Setup Master should load");
		}
		if (areaMaster.isAreaMasterPresent()) {
			areaMaster.clickAreaMaster();
			Assert.assertTrue(areaMaster.isAreaMasterPageLoaded(), "Area Master should load");
		}
	}

	@Test(priority = 7, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Content Hub", description = "Navigate to Content Hub screen", priority = "High")
	public void navigate_To_Content_Hub() {
		contentHub.clickContentHub();
		Assert.assertTrue(contentHub.isContentHubPageLoaded(), "Content Hub should load");
	}

	@Test(priority = 8, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Navigation", description = "Navigate to Curriculum Section", priority = "High")
	public void navigate_To_Curriculum() {
		curriculum.clickCurriculum();
		Assert.assertTrue(curriculum.isCurriculumPageLoaded(), "Curriculum page should load");
	}

	@Test(priority = 9, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Curriculum & Content", description = "Navigate to Assign Modules screen", priority = "Medium")
	public void navigate_To_Assign_Modules() {
		assignModules.clickAssignModules();
		Assert.assertTrue(assignModules.isAssignModulesPageLoaded(), "Assign Modules page should load");
	}

	@Test(priority = 10, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Curriculum & Content", description = "Navigate to Assign Curriculums screen", priority = "Medium")
	public void navigate_To_Assign_Curriculums() {
		assignCurriculums.clickAssignCurriculums();
		Assert.assertTrue(assignCurriculums.isAssignCurriculumsPageLoaded(), "Assign Curriculums page should load");
	}

	@Test(priority = 11, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Curriculum & Content", description = "Navigate to VR Modules screen if separately routed", priority = "Medium")
	public void navigate_To_VR_Modules_If_Present() {
		if (vrModules.isVRModulesPresent()) {
			vrModules.clickVRModules();
			Assert.assertTrue(vrModules.isVRModulesPageLoaded(), "VR Modules page should load");
		}
	}

	@Test(priority = 12, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client eLearning & LRS", description = "Navigate to eLearning screen", priority = "Medium")
	public void navigate_To_ELearning() {
		eLearningPage.clickELearning();
		Assert.assertTrue(eLearningPage.isPageLoaded(), "eLearning page should load");
	}

	@Test(priority = 13, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Documents & Media", description = "Navigate to Documents screen", priority = "Medium")
	public void navigate_To_Documents() {
		documentsPage.clickDocuments();
		Assert.assertTrue(documentsPage.isPageLoaded(), "Documents page should load");
	}

	@Test(priority = 14, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Documents & Media", description = "Navigate to Media Library screen", priority = "Medium")
	public void navigate_To_Media_Library() {
		mediaPage.clickMedia();
		Assert.assertTrue(mediaPage.isPageLoaded(), "Media Library page should load");
	}

	@Test(priority = 15, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Admin Events & Certificates", description = "Navigate to Events & Sessions screen", priority = "High")
	public void navigate_To_Events_And_Sessions() {
		events.clickSessions();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events & Sessions page should load");
	}

	@Test(priority = 16, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Records, Certificates & Profile", description = "Navigate to Training Record screen", priority = "Medium")
	public void navigate_To_Training_Record() {
		trainingRecordPage.clickTrainingRecord();
		Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Training Record page should load");
	}

	@Test(priority = 17, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Admin Events & Certificates", description = "Navigate to Certificates screen", priority = "High")
	public void navigate_To_Certificates() {
		certificates.clickCertificates();
		Assert.assertTrue(certificates.isCertificatesPageLoaded(), "Certificates page should load");
	}

	@Test(priority = 18, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Admin Events & Certificates", description = "Navigate to Certificate Templates screen", priority = "Medium")
	public void navigate_To_Certificate_Templates() {
		certificateTemplates.clickCertificateTemplates();
		Assert.assertTrue(certificateTemplates.isCertificateTemplatesLoaded(), "Certificate Templates page should load");
	}

	@Test(priority = 19, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Users", description = "Navigate to Users & Employees screen", priority = "Critical")
	public void navigate_To_Users() {
		users.clickUsers();
		Assert.assertTrue(users.isUsersPageLoaded(), "Users page should load");
	}

	@Test(priority = 20, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Role Assignment", description = "Navigate to Role Assignment screen", priority = "High")
	public void navigate_To_Role_Assignment() {
		roleAssignment.clickRoleAssignment();
		Assert.assertTrue(roleAssignment.isRoleAssignmentLoaded(), "Role Assignment page should load");
	}

	@Test(priority = 21, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client User Management", description = "Navigate to Trainers screen", priority = "Medium")
	public void navigate_To_Trainers() {
		trainers.clickTrainers();
		Assert.assertTrue(trainers.isTrainersPageLoaded(), "Trainers page should load");
	}

	@Test(priority = 22, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Reports & Sync", description = "Navigate to Reports & Analytics screen", priority = "High")
	public void navigate_To_Reports_And_Analytics() {
		reportsAnalytics.clickReports();
		Assert.assertTrue(reportsAnalytics.isReportsPageLoaded(), "Reports & Analytics page should load");
	}

	@Test(priority = 23, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "MDM Devices & Support", description = "Navigate to MDM Device Registry screen", priority = "High")
	public void navigate_To_MDM_Devices() {
		clientMdmDevices.clickMDMDevices();
		Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "MDM Devices page should load");
	}

	@Test(priority = 24, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Reports & Sync", description = "Navigate to Synchronization screen", priority = "Medium")
	public void navigate_To_Synchronization() {
		synchronization.clickSynchronization();
		Assert.assertTrue(synchronization.isSynchronizationPageLoaded(), "Synchronization page should load");
	}

	@Test(priority = 25, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Reports & Sync", description = "Navigate to Duplicate Conflicts screen", priority = "Medium")
	public void navigate_To_Duplicate_Conflicts() {
		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Duplicate Conflicts page should load");
	}

	@Test(priority = 26, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Reports & Sync", description = "Navigate to Recovery Center screen", priority = "Medium")
	public void navigate_To_Recovery_Center() {
		recoveryCenter.clickRecoveryCenter();
		Assert.assertTrue(recoveryCenter.isRecoveryCenterLoaded(), "Recovery Center page should load");
	}

	@Test(priority = 27, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "MDM Devices & Support", description = "Navigate to Support Tickets screen", priority = "High")
	public void navigate_To_Support_Tickets() {
		supportTickets.clickSupportTickets();
		Assert.assertTrue(supportTickets.isSupportTicketsPageLoaded(), "Support Tickets page should load");
	}

	@Test(priority = 28, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Auth - Org Super Admin", description = "Navigate to Org Admin Roles & Access screen if entitled", priority = "Medium")
	public void navigate_To_Org_Admin_RBAC_If_Entitled() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Roles')]]")).isEmpty()) {
			orgAdminRbacPage.clickRolesAccess();
			Assert.assertTrue(orgAdminRbacPage.isPageLoaded(), "Org Admin Roles & Access page should load");
		}
	}

	@Test(priority = 29, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Records, Certificates & Profile", description = "Navigate to Unified Profile & Privacy screen", priority = "Medium")
	public void navigate_To_Profile_And_Privacy() {
		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Unified Profile & Privacy page should load");
	}

	@Test(priority = 30, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Navigation", description = "Navigate to Client Settings", priority = "Medium")
	public void navigate_To_Settings() {
		settings.clickSettings();
		Assert.assertTrue(settings.isSettingsPageLoaded(), "Client Settings page should load");
	}

	@Test(priority = 31, dependsOnMethods = {"login_To_Client_Application"})
	@TestInfo(module = "Client Login", description = "Logout from Client Portal", priority = "Critical")
	public void logout_From_Client_Portal() {
		overview.signOutFromClientPortal();
		Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "User should return to /login after sign-out");
	}
}
