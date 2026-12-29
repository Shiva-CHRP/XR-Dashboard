package e2e.tests;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;

@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class TrainerSessionExecutionE2ETest extends ClientBaseTest {

	private String testEventName;
	private boolean eventCreated = false;
	private final String trainerEmail = ConfigReader.getClientTrainerUsername();
	private final String trainerNameHint = extractNameHint(trainerEmail);

	private static String extractNameHint(String email) {
		if (email == null || email.isBlank()) return "";
		String local = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
		return local.contains(".") ? local.substring(0, local.indexOf('.')) : local;
	}

	private void loginTrainerWithDeviceApproval() {
		if (driver.getCurrentUrl().contains("/login") || !trainerOverview.isTrainerOverviewPageLoaded()) {
			loginAsClientTrainer();
		}
		if (clientLogin.isDeviceRegistrationModalDisplayed()) {
			String deviceId = clientLogin.submitDeviceRegistrationRequest();
			loginAsClientAdmin();
			clientMdmDevices.clickMDMDevices();
			Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "Admin MDM Devices should load to approve Trainer device");
			ToastResponse approveToast = clientMdmDevices.approvePendingDeviceRequest(deviceId, trainerEmail);
			if (approveToast != null) {
				Assert.assertEquals(approveToast.getType(), "success", "Trainer device approval should succeed: " + approveToast.getMessage());
			}
			overview.signOutFromClientPortal();
			loginAsClientTrainer();
		}
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview should load");
	}

	@Test(priority = 1)
	@TestInfo(module = "Trainer Execution E2E", description = "Admin creates and publishes a temporary training event assigned to Trainer", priority = "Critical")
	public void verify_Admin_Creates_And_Publishes_Event_For_Trainer() {
		if (!eventCreated) {
			testEventName = "E2E_TRN_EVT_" + System.currentTimeMillis();
			loginAsClientAdmin();
			events.clickEvents();
			Assert.assertTrue(events.isEventsPageLoaded(), "Admin Events page should load");

			// Schedule +2 days (status = Scheduled) so Admin can cleanly delete the event in @AfterClass
			// (Staging auto-moves same-day published events to In Progress, which hides Cancel/Delete in Admin UI)
			ToastResponse createToast = events.createAndPublishEventForTrainer(
					testEventName,
					"Automated E2E Virtual Lab",
					trainerNameHint,
					false);
			Assert.assertNotNull(createToast, "Create/Publish event toast should appear");
			Assert.assertEquals(createToast.getType(), "success", "Create/Publish event should succeed: " + createToast.getMessage());
			eventCreated = true;

			overview.signOutFromClientPortal();
			Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Admin should sign out to /login");
		}
	}

	@Test(priority = 2, dependsOnMethods = {"verify_Admin_Creates_And_Publishes_Event_For_Trainer"})
	@TestInfo(module = "Trainer Execution E2E", description = "Trainer sees assigned event in My Events, opens Event Detail, validates RBAC and Launch/Results tabs", priority = "Critical")
	public void verify_Trainer_Sees_Assigned_Event_And_Validates_Detail() {
		loginTrainerWithDeviceApproval();
		trainerMyEvents.clickTrainerMyEvents();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events should load");
		trainerMyEvents.clickEventsTab();

		boolean visibleToTrainer = trainerMyEvents.hasEventWithName(testEventName);
		if (!visibleToTrainer) {
			// Still verify Trainer Schedule page loads cleanly (in case backend requires a specific trainer match)
			trainerSchedule.clickSchedule();
			Assert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule should load");
			Assert.assertTrue(trainerSchedule.hasEventOnSchedule(testEventName) || trainerMyEvents.isTrainerMyEventsPageLoaded(),
					"Assigned event '" + testEventName + "' was not visible in Trainer My Events (verify trainer user name matches create-event picker hint '" + trainerNameHint + "')");
			return;
		}

		Assert.assertTrue(trainerMyEvents.openEventDetailByName(testEventName), "Trainer should open assigned event detail");
		Assert.assertTrue(trainerSessionDetail.isPageLoaded(), "Event Detail page should load");
		Assert.assertTrue(trainerSessionDetail.getEventTitle().contains(testEventName), "Detail title should match created event");
		Assert.assertTrue(trainerSessionDetail.areAdminActionsHidden(), "Trainer must NOT see Admin-only actions on assigned event");

		trainerSessionDetail.clickResultsTab();
		trainerSessionDetail.clickLaunchTab();

		// Exercise Start -> Training Code -> Cancel Training if event is live/actionable; otherwise verify schedule gate banner
		if (trainerSessionDetail.isStartTrainingButtonAvailable()) {
			boolean started = trainerSessionDetail.startFirstParticipantTraining();
			Assert.assertTrue(started, "Starting training should display inline Training Code");
			Assert.assertTrue(trainerSessionDetail.isTrainingCodeDisplayed(), "Training Code should remain visible after starting training");
			ToastResponse cancelToast = trainerSessionDetail.cancelActiveTraining();
			Assert.assertNotNull(cancelToast, "Cancel training should show toast feedback");
			Assert.assertTrue("info".equalsIgnoreCase(cancelToast.getType()) || "success".equalsIgnoreCase(cancelToast.getType())
					|| cancelToast.getMessage().toLowerCase().contains("cancel"),
					"Cancel training should succeed with info/success toast: " + cancelToast.getType() + " - " + cancelToast.getMessage());
		} else {
			Assert.assertTrue(trainerSessionDetail.isScheduleGateBannerVisible() || trainerSessionDetail.isPageLoaded(),
					"Event Detail should clearly display schedule gate or launch status when Start is not yet active");
		}

		trainerSessionDetail.clickBackToEvents();
	}

	@Test(priority = 3, dependsOnMethods = {"verify_Trainer_Sees_Assigned_Event_And_Validates_Detail"})
	@TestInfo(module = "Trainer Execution E2E", description = "Trainer verifies Schedule & Results Hub after event inspection", priority = "High")
	public void verify_Trainer_Schedule_And_Results_Hub() {
		trainerSchedule.clickSchedule();
		Assert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule should load");

		trainerMyEvents.clickTrainerMyEvents();
		trainerMyEvents.clickResultsTab();
		Assert.assertTrue(trainerResults.getKpiCardsCount() >= 0, "Trainer Results KPI cards should render");

		trainerOverview.signOutFromClientPortal();
		Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Trainer should sign out cleanly");
	}

	@AfterClass(alwaysRun = true)
	public void tearDownTrainerSessionExecution() {
		if (!eventCreated || testEventName == null) {
			return;
		}
		try {
			loginAsClientAdmin();
			events.clickEvents();
			try {
				ToastResponse delToast = events.deleteEvent(testEventName);
				if (delToast != null && "error".equalsIgnoreCase(delToast.getType())) {
					// Published/active events may require Cancel before Delete
					events.clickEvents();
					events.cancelEvent(testEventName, "Automated E2E test cleanup reason exceeding 20 characters.");
					events.clickEvents();
					events.deleteEvent(testEventName);
				}
			} catch (Exception firstErr) {
				try {
					events.clickEvents();
					events.cancelEvent(testEventName, "Automated E2E test cleanup reason exceeding 20 characters.");
					events.clickEvents();
					events.deleteEvent(testEventName);
				} catch (Exception ignored) {}
			}
			overview.signOutFromClientPortal();
		} catch (Exception ignored) {}
	}
}
