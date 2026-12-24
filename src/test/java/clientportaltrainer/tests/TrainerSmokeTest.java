package clientportaltrainer.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;

@Listeners(Listener.class)
@Test(groups = {"Smoke", "Clientportal", "Regression"})
public class TrainerSmokeTest extends ClientBaseTest {

	String orgCode = ConfigReader.getClientOrgCode();
	String email = ConfigReader.getClientTrainerUsername();
	String password = ConfigReader.getClientTrainerPassword();

	@Test(priority = 1)
	@TestInfo(module = "Client Trainer", description = "Login to Client Portal as Trainer (approving unregistered test device if prompted)", priority = "Critical")
	public void login_As_Trainer() throws InterruptedException {
		clientLogin.loginToClient(orgCode, email, password);
		if (clientLogin.isDeviceRegistrationModalDisplayed()) {
			String deviceId = clientLogin.submitDeviceRegistrationRequest();
			loginAsClientAdmin();
			clientMdmDevices.clickMDMDevices();
			Assert.assertTrue(clientMdmDevices.isMDMDevicesPageLoaded(), "Admin MDM Devices page should load to approve Trainer device");
			ToastResponse approveToast = clientMdmDevices.approvePendingDeviceRequest(deviceId, email);
			if (approveToast != null) {
				Assert.assertEquals(approveToast.getType(), "success", "Trainer pending device approval should succeed — actual toast: " + approveToast.getMessage());
			}
			overview.signOutFromClientPortal();
			loginAsClientTrainer();
		}
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview should load post-login");
	}

	@Test(priority = 2, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Overview", priority = "High")
	public void navigate_To_Trainer_Overview() {
		trainerOverview.clickTrainerOverview();
		Assert.assertTrue(trainerOverview.isTrainerOverviewPageLoaded(), "Trainer Overview page should load");
	}

	@Test(priority = 3, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer My Events", priority = "High")
	public void navigate_To_Trainer_My_Events() {
		trainerMyEvents.clickTrainerMyEvents();
		Assert.assertTrue(trainerMyEvents.isTrainerMyEventsPageLoaded(), "Trainer My Events page should load");
	}

	@Test(priority = 4, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Schedule", priority = "High")
	public void navigate_To_Trainer_Schedule() {
		trainerSchedule.clickSchedule();
		Assert.assertTrue(trainerSchedule.isSchedulePageLoaded(), "Trainer Schedule page should load");
	}

	@Test(priority = 5, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Training Record", priority = "Medium")
	public void navigate_To_Trainer_Training_Record() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Training Record')]]")).isEmpty()) {
			trainingRecordPage.clickTrainingRecord();
			Assert.assertTrue(trainingRecordPage.isPageLoaded(), "Trainer Training Record page should load");
		}
	}

	@Test(priority = 6, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Media Library", priority = "Medium")
	public void navigate_To_Trainer_Media() {
		if (!driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Media']]")).isEmpty()) {
			mediaPage.clickMedia();
			Assert.assertTrue(mediaPage.isPageLoaded(), "Trainer Media Library page should load");
		}
	}

	@Test(priority = 7, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Duplicate Conflicts", priority = "Medium")
	public void navigate_To_Trainer_Duplicate_Conflicts() {
		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Trainer Duplicate Conflicts page should load");
	}

	@Test(priority = 8, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Unified Profile & Privacy", priority = "Medium")
	public void navigate_To_Trainer_Profile_And_Privacy() {
		profilePrivacyPage.openProfileViaAccountPill();
		Assert.assertTrue(profilePrivacyPage.isPageLoaded(), "Trainer Unified Profile & Privacy page should load");
	}

	@Test(priority = 9, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Navigate to Trainer Settings", priority = "Medium")
	public void navigate_To_Trainer_Settings() {
		trainerSettings.clickTrainerSettings();
		Assert.assertTrue(trainerSettings.isTrainerSettingsPageLoaded(), "Trainer Settings page should load");
	}

	@Test(priority = 10, dependsOnMethods = {"login_As_Trainer"})
	@TestInfo(module = "Client Trainer", description = "Logout from Client Portal as Trainer", priority = "Critical")
	public void logout_As_Trainer() {
		trainerOverview.signOutFromClientPortal();
		Assert.assertTrue(waitUtils.waitForUrlContains("/login", 5), "Trainer should return to /login after sign-out");
	}
}
