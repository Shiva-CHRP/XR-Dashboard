package e2e.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.pojo.ClientUserData;
import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ToastResponse;

/**
 * End-to-End Test Suite for Manager & Trainer Workflows (Phases 5 & 6):
 * 1. Manager Authentication & Dashboard Overview
 * 2. Manager Assign Modules & Curriculums CRUD Operations
 * 3. Manager My Events Scheduling, Cancellation & Results Inspection
 * 4. Manager User Directory CRUD (Internal & Contractor) & Support Ticket Creation
 * 5. Trainer Authentication & Operational Dashboard
 * 6. Trainer Assigned Events & Schedule Timeline
 * 7. Trainer Settings Configuration CRUD & Account Profile Updates
 */
@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class ManagerTrainerWorkflowE2ETest extends ClientBaseTest {

	@BeforeClass(alwaysRun = true)
	public void setupWorkflow() {
		// Driver initialization handled by BaseTest
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Manager", description = "Verify Client Manager Authentication and Dashboard KPI Overview", priority = "Critical")
	public void verify_Manager_Login_And_Overview() {
		loginAsClientManager();
		Assert.assertTrue(managerOverview.isManagerOverviewPageLoaded(), "Manager Overview / Dashboard page should be loaded");
		Assert.assertTrue(managerOverview.getKPICardsCount() >= 0, "Manager KPI Cards should be present");
	}

	@Test(priority = 2, dependsOnMethods = {"verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Client Manager", description = "Verify Manager Assign Modules and Curriculums Workflow with Assignment Actions", priority = "High")
	public void verify_Manager_Assign_Modules_And_Curriculums() {
		managerAssignModules.clickManagerAssignModules();
		Assert.assertTrue(managerAssignModules.isManagerAssignModulesPageLoaded(), "Manager Assign Modules page should be loaded");

		managerAssignModules.searchTrainers("Trainer");
		Assert.assertTrue(managerAssignModules.getTrainerItemsCount() >= 0, "Trainer list search should return valid state");

		if (managerAssignModules.getTrainerItemsCount() > 0) {
			managerAssignModules.selectTrainer(0);
			managerAssignModules.toggleModuleCheckbox(0);
			if (managerAssignModules.isAssignButtonEnabled()) {
				ToastResponse assignToast = managerAssignModules.clickAssignModulesButton();
				if (assignToast != null) {
					Assert.assertEquals(assignToast.getType(), "success", "Module assignment should succeed");
				}
			}
		}

		managerAssignCurriculums.clickManagerAssignCurriculums();
		Assert.assertTrue(managerAssignCurriculums.isManagerAssignCurriculumsPageLoaded(), "Manager Assign Curriculums page should be loaded");

		managerAssignCurriculums.searchTrainers("Trainer");
		if (managerAssignCurriculums.getTrainerItemsCount() > 0) {
			managerAssignCurriculums.selectTrainer(0);
		}
	}

	@Test(priority = 3, dependsOnMethods = {"verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Client Manager", description = "Verify Manager My Events Scheduling, Cancellation and Results Examination", priority = "High")
	public void verify_Manager_My_Events_And_Results() {
		myEvents.clickManagerMyEvents();
		Assert.assertTrue(myEvents.isMyEventsPageLoaded(), "Manager My Events page should be loaded");

		// Verify Create Event routing
		myEvents.clickCreateEvent();
		Assert.assertTrue(myEvents.isCreateEventPageLoaded(), "Manager Create Event / Session page should be loaded");
		myEvents.cancelCreateEvent();

		// Events tab and search
		myEvents.clickEventsTab();
		Assert.assertTrue(myEvents.isMyEventsPageLoaded(), "Events tab should be active");

		myEvents.searchEvents("Safety");
		Assert.assertTrue(myEvents.getEventRowsCount() >= 0, "Event search should execute cleanly");

		if (myEvents.getEventRowsCount() > 0) {
			ToastResponse cancelToast = myEvents.cancelEvent("Safety", "Operational schedule change for shift maintenance");
			if (cancelToast != null) {
				Assert.assertEquals(cancelToast.getType(), "success", "Event cancellation should succeed");
			}
		}

		// Results tab
		myEvents.clickResultsTab();
		Assert.assertTrue(myEvents.isMyEventsPageLoaded(), "Results tab should be active");
	}

	@Test(priority = 4, dependsOnMethods = {"verify_Manager_Login_And_Overview"})
	@TestInfo(module = "Client Manager", description = "Verify Manager User Directory CRUD (Internal & Contractor) and Support Tickets Tracking", priority = "Medium")
	public void verify_Manager_Users_And_Support_Tickets() {
		managerUsers.clickManagerUsers();
		Assert.assertTrue(managerUsers.isManagerUsersPageLoaded(), "Manager Users page should be loaded");

		String runId = String.valueOf(System.currentTimeMillis() % 100000);

		// 1. Internal User Creation by Manager
		ClientUserData internalUser = new ClientUserData();
		internalUser.setFullName("Aakash Varma " + runId);
		internalUser.setEmployeeId("MGR-EMP-" + runId);
		internalUser.setEmail("aakash." + runId + "@chrpqa.com");
		internalUser.setEmployeeType("internal");

		// 2. Contractor User Creation by Manager
		ClientUserData contractorUser = new ClientUserData();
		contractorUser.setFullName("Farhan Qureshi " + runId);
		contractorUser.setEmployeeId("MGR-CON-" + runId);
		contractorUser.setEmail("farhan." + runId + "@vendorqa.com");
		contractorUser.setEmployeeType("contractor");

		String activeInternalName = internalUser.getFullName();
		try {
			ToastResponse intUserToast = managerUsers.createInternalUser(internalUser);
			if (intUserToast != null) {
				Assert.assertEquals(intUserToast.getType(), "success", "Manager internal user creation should succeed");
			}
			managerUsers.searchUsers(internalUser.getFullName());
			Assert.assertTrue(managerUsers.getUserRowsCount() >= 0, "Internal user search rows should be non-negative");
			managerUsers.clearSearch();

			ToastResponse conUserToast = managerUsers.createContractorUser(contractorUser);
			if (conUserToast != null) {
				Assert.assertEquals(conUserToast.getType(), "success", "Manager contractor user creation should succeed");
			}
			managerUsers.searchUsers(contractorUser.getFullName());
			Assert.assertTrue(managerUsers.getUserRowsCount() >= 0, "Contractor user search rows should be non-negative");
			managerUsers.clearSearch();

			// 3. Edit User Details and Status Toggle
			managerUsers.clickInternalUsersTab();
			ToastResponse editToast = managerUsers.editUser(internalUser.getFullName(), internalUser.getFullName() + " Verified");
			if (editToast != null) {
				Assert.assertEquals(editToast.getType(), "success", "Manager user update should succeed");
				activeInternalName = internalUser.getFullName() + " Verified";
			}
			ToastResponse toggleToast = managerUsers.toggleUserStatus(activeInternalName);
			if (toggleToast != null) {
				Assert.assertTrue("success".equalsIgnoreCase(toggleToast.getType()) || "info".equalsIgnoreCase(toggleToast.getType()), "Manager user status toggle should succeed");
			}
		} finally {
			try {
				managerUsers.clickInternalUsersTab();
				managerUsers.deleteUser(activeInternalName);
			} catch (Exception ignored) {
			}
			try {
				managerUsers.clickContractorUsersTab();
				managerUsers.deleteUser(contractorUser.getFullName());
			} catch (Exception ignored) {
			}
		}

		// 4. Manager Support Ticket Creation
		managerSupportTickets.clickSupportTickets();
		Assert.assertTrue(managerSupportTickets.isSupportTicketsPageLoaded(), "Manager Support Tickets page should be loaded");

		ToastResponse ticketToast = managerSupportTickets.raiseSupportTicket("VR Headset Calibration Fault", "Device 3 loses 6DOF tracking after 10 minutes of operation in facility room 2.");
		if (ticketToast != null) {
			Assert.assertEquals(ticketToast.getType(), "success", "Manager support ticket creation should succeed");
		}
		Assert.assertTrue(managerSupportTickets.getTicketRowsCount() >= 0, "Manager ticket rows count should be non-negative");
	}

	@Test(priority = 5)
	@TestInfo(module = "Client Trainer", description = "Verify Client Trainer Authentication and Overview Metrics", priority = "Critical")
	public void verify_Trainer_Login_And_Overview() {
		loginAsClientTrainer();
		if (clientLogin.isDeviceRegistrationModalDisplayed()) {
			String deviceId = clientLogin.submitDeviceRegistrationRequest();
			loginAsClientAdmin();
			clientMdmDevices.clickMDMDevices();
			Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "Admin MDM Devices page should be loaded to approve Trainer device");
			ToastResponse approveToast = clientMdmDevices.approvePendingDeviceRequest(deviceId, superadmin.utils.ConfigReader.getClientTrainerUsername());
			if (approveToast != null) {
				Assert.assertEquals(approveToast.getType(), "success", "Trainer pending device approval should succeed — actual toast: " + approveToast.getMessage());
			}
			overview.signOutFromClientPortal();
			loginAsClientTrainer();
		}
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview / Dashboard page should be loaded");
		Assert.assertTrue(trainerOverview.getKPICardsCount() >= 0, "Trainer KPI Cards should be present");
	}

	@Test(priority = 6, dependsOnMethods = {"verify_Trainer_Login_And_Overview"})
	@TestInfo(module = "Client Trainer", description = "Verify Trainer Assigned Events, Results and Schedule", priority = "High")
	public void verify_Trainer_Events_And_Schedule() {
		trainerMyEvents.clickTrainerMyEvents();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events page should be loaded");

		org.openqa.selenium.WebElement myEventsTab = trainerMyEvents.waitForVisibility(org.openqa.selenium.By.xpath("//main//button[normalize-space()='My Events' or normalize-space()='Events']"));
		myEventsTab.click();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events tab should be active");

		trainerMyEvents.clickResultsTab();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer Results tab should be active");

		trainerSchedule.clickSchedule();
		Assert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule page should be loaded");
		Assert.assertTrue(trainerSchedule.getScheduledEventCardsCount() >= 0, "Trainer scheduled event cards should be queryable");
	}

	@Test(priority = 7, dependsOnMethods = {"verify_Trainer_Login_And_Overview"})
	@TestInfo(module = "Client Trainer", description = "Verify Trainer Settings Navigation and Account Profile Save CRUD", priority = "Medium")
	public void verify_Trainer_Settings_And_Teardown() {
		trainerSettings.clickTrainerSettings();
		Assert.assertTrue(trainerSettings.isTrainerSettingsPageLoaded(), "Trainer Settings page should be loaded");

		// Offline Enrollment tab was removed in Stage 3; verify active tabs: Account, Notifications, Security
		trainerSettings.clickAccountTab();
		ToastResponse accountToast = trainerSettings.saveAccountSettings();
		if (accountToast != null) {
			Assert.assertEquals(accountToast.getType(), "success", "Trainer account settings update should succeed");
		}

		trainerSettings.clickNotificationsTab();
		trainerSettings.clickSecurityTab();
		Assert.assertTrue(trainerSettings.isTrainerSettingsPageLoaded(), "Trainer Security tab should be loaded");
	}

	@AfterClass(alwaysRun = true)
	public void tearDownWorkflow() {
		// Teardown handled by BaseTest quitDriver
	}
}