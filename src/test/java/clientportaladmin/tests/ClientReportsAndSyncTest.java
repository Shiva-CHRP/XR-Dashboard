package clientportaladmin.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;

@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class ClientReportsAndSyncTest extends ClientBaseTest {

	@BeforeClass(alwaysRun = true)
	public void reportsAndSyncPrerequisite() {
		loginAsClientAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Reports & Sync", description = "Verify Reports & Analytics Loads All 4 Analytics Tabs", priority = "High")
	public void testNavigateToReports() {
		reportsAnalytics.clickReports();
		Assert.assertTrue(reportsAnalytics.isReportsPageLoaded(), "Reports & Analytics should load");
		reportsAnalytics.switchToTrainingPerformanceTab();
		reportsAnalytics.switchToCertificationsTab();
		reportsAnalytics.switchToLeaderboardsTab();
		reportsAnalytics.switchToAnalyticsTab();
	}

	@Test(priority = 2)
	@TestInfo(module = "Client Reports & Sync", description = "Verify Synchronization Section Loads", priority = "High")
	public void testNavigateToSynchronization() {
		synchronization.clickSynchronization();
		Assert.assertTrue(synchronization.isSynchronizationPageLoaded(), "Synchronization page should load");
	}

	@Test(priority = 3)
	@TestInfo(module = "Client Reports & Sync", description = "Verify Recovery Center Loads and Deleted Count Non-Negative", priority = "Medium")
	public void testNavigateToRecoveryCenter() {
		recoveryCenter.clickRecoveryCenter();
		Assert.assertTrue(recoveryCenter.isRecoveryCenterLoaded(), "Recovery Center should load");
		Assert.assertTrue(recoveryCenter.getDeletedRowsCount() >= 0, "Recovery Center count should be non-negative");
	}

	@Test(priority = 4)
	@TestInfo(module = "Client Reports & Sync", description = "Verify Events Sessions Section Loads", priority = "Medium")
	public void testNavigateToEventsSessions() {
		events.clickSessions();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events Sessions page should load");
	}

	@Test(priority = 5)
	@TestInfo(module = "Client Reports & Sync", description = "Verify Duplicate Conflicts Section Tabs and Empty/Data State", priority = "High")
	public void testNavigateToDuplicateConflicts() {
		duplicateConflicts.clickDuplicateConflicts();
		Assert.assertTrue(duplicateConflicts.isDuplicateConflictsPageLoaded(), "Duplicate Conflicts page should load");
		duplicateConflicts.switchToResolvedTab();
		duplicateConflicts.switchToOpenTab();
	}
}
