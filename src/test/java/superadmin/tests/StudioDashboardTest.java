package superadmin.tests;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import superadmin.reports.StudioDashboardData.ExecutionHistory;
import superadmin.reports.StudioDashboardData.SuiteInventoryItem;
import superadmin.reports.StudioDashboardData.UatBaseline;
import superadmin.reports.StudioDashboardGenerator;
import superadmin.reports.SuiteCatalogScanner;
import superadmin.utils.ConfigReader;

public class StudioDashboardTest {

	@AfterMethod(alwaysRun = true)
	public void cleanup() {
		System.clearProperty("studio.hub.dir");
		System.clearProperty("reportStyle");
		StudioDashboardGenerator.reset();
	}

	@Test
	public void verifyChrpStudioDashboardAndHubSync() throws Exception {
		Assert.assertEquals(ConfigReader.getReportStyle("studio"), "studio");
		Path origUserDir = Path.of(System.getProperty("user.dir"));
		Path tempProject = Files.createTempDirectory("chrp-studio-proj-");
		Path tempHub = Files.createTempDirectory("chrp-studio-hub-");
		try {
			System.setProperty("user.dir", tempProject.toString());
			System.setProperty("studio.hub.dir", tempHub.toString());
			Files.createDirectories(tempProject.resolve("src/main/resources/templates"));
			Files.copy(
					origUserDir.resolve("src/main/resources/templates/studio-dashboard.html"),
					tempProject.resolve("src/main/resources/templates/studio-dashboard.html"));

			StudioDashboardGenerator.reset();
			StudioDashboardGenerator.recordScenario(
					"ClientSanity.login",
					"Verify Client Login",
					"Client Auth",
					"P0",
					new String[] { "Sanity" },
					"PASSED",
					5.5,
					null,
					"chrome");

			Path out = StudioDashboardGenerator.generate(
					"CHRP Simulation Platform Sanity",
					new String[] { "Sanity" },
					System.currentTimeMillis() - 5500,
					1,
					tempProject.resolve("test-output/ExtentReport.html"));

			Assert.assertNotNull(out, "Local CHRP StudioDashboard.html must be generated");
			Assert.assertTrue(Files.isRegularFile(out), "Local CHRP StudioDashboard.html file must exist");
			Assert.assertTrue(Files.isRegularFile(tempHub.resolve("execution-history.json")),
					"Central hub execution-history.json must be generated");
			Assert.assertTrue(Files.isRegularFile(tempHub.resolve("StudioDashboard.html")),
					"Central hub StudioDashboard.html must be generated");

			ExecutionHistory hist = new ObjectMapper()
					.readValue(tempHub.resolve("execution-history.json").toFile(), ExecutionHistory.class);
			Assert.assertEquals(hist.runs.size(), 1);
			Assert.assertEquals(hist.runs.get(0).projectId, "chrp-simulation-platform");
			Assert.assertEquals(hist.runs.get(0).projectName, "CHRP Simulation Platform");
			Assert.assertEquals(ConfigReader.getReportStyle("studio"), "studio");

			String html = Files.readString(tempHub.resolve("StudioDashboard.html"), StandardCharsets.UTF_8);
			Assert.assertTrue(html.contains("CHRP Simulation Platform"));
			Assert.assertTrue(html.contains("id=\"projectFilter\""));
			Assert.assertTrue(html.contains("id=\"uatSuiteFilter\""));
			Assert.assertTrue(html.contains("id=\"uatSuitesWrap\""));
		} finally {
			System.setProperty("user.dir", origUserDir.toString());
			for (Path root : new Path[] { tempProject, tempHub }) {
				try (var walk = Files.walk(root)) {
					walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
						try { Files.deleteIfExists(p); } catch (Exception ignored) {}
					});
				}
			}
		}
	}

	@Test
	public void verifyXrdUatWorkbookAndSuiteCatalogLoading() throws Exception {
		Path excelPath = Path.of(ConfigReader.getUatFilePath());
		Assert.assertTrue(Files.isRegularFile(excelPath), "Expected XRD_Test_Cases.xlsx at " + excelPath);

		java.util.List<SuiteInventoryItem> suites = SuiteCatalogScanner.scanProjectSuites(
				ConfigReader.getProjectId(), ConfigReader.getProjectName());
		Assert.assertTrue(suites.size() >= 22, "Expected all consolidated TestNG suites scanned, got " + suites.size());
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("Smoke")), "Smoke suite missing");
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("Sanity")), "Sanity suite missing");
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("Regression")), "Regression suite missing");
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("Negative/Edge")), "Negative/Edge suite missing");
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("E2E")), "E2E suite missing");
		Assert.assertTrue(suites.stream().anyMatch(s -> s.suiteCategory.equals("API")), "API suite missing");

		Path origUserDir = Path.of(System.getProperty("user.dir"));
		UatBaseline baseline = new ObjectMapper().readValue(
				origUserDir.resolve("src/main/resources/testdata/uat-baseline.json").toFile(), UatBaseline.class);
		boolean merged = superadmin.reports.UatExcelSync.mergeWorkbookIntoBaseline(excelPath, baseline);
		Assert.assertTrue(merged, "UatExcelSync must parse XRD_Test_Cases.xlsx successfully");
		int totalCount = baseline.entries.stream().mapToInt(e -> e.uatCount).sum();
		Assert.assertEquals(totalCount, 1147, "XRD_Test_Cases.xlsx must tally 1147 UAT test cases across all 7 sheets");
		Assert.assertTrue(baseline.entries.stream().anyMatch(e -> "XRD-56".equals(e.id) && e.uatCount == 12), "Integration Hub XRD-56 count mismatch");
		Assert.assertTrue(baseline.entries.stream().anyMatch(e -> "XRD-62".equals(e.id) && e.uatCount == 12), "Org Super Admin RBAC XRD-62 count mismatch");
		Assert.assertTrue(baseline.entries.stream().anyMatch(e -> "XRD-65".equals(e.id) && e.uatCount == 10), "eLearning & LRS XRD-65 count mismatch");
		Assert.assertTrue(baseline.entries.stream().anyMatch(e -> "XRD-69".equals(e.id) && e.uatCount == 3), "Trainer Training Record XRD-69 count mismatch");
		Assert.assertTrue(baseline.entries.stream().anyMatch(e -> "XRD-70".equals(e.id) && e.uatCount == 7), "SA eLearning Courses XRD-70 count mismatch");
		Assert.assertEquals(baseline.sourceWorkbook, "XRD_Test_Cases.xlsx");
	}
}
