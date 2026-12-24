package superadmin.reports;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import superadmin.reports.StudioDashboardData.ExecutionHistory;
import superadmin.reports.StudioDashboardData.ModuleSummary;
import superadmin.reports.StudioDashboardData.RunSummary;
import superadmin.reports.StudioDashboardData.ScenarioRecord;
import superadmin.reports.StudioDashboardData.SuiteInventoryItem;
import superadmin.reports.StudioDashboardData.UatBaseline;
import superadmin.utils.ConfigReader;

/**
 * Generates Option B Studio Dashboard locally ({@code reports/StudioDashboard.html}),
 * loads UAT baseline metrics from {@code XRD_Test_Cases.xlsx}, scans all TestNG suites,
 * and publishes runs + UAT/suite baselines to the shared multi-project hub ({@code studio.hub.dir}).
 */
public final class StudioDashboardGenerator {

	private static final int MAX_HISTORY_RUNS = 240;
	private static final int MAX_DETAILED_RUNS = 30;
	private static final String HISTORY_FILE_NAME = "execution-history.json";
	private static final String UAT_SYNC_FILE_NAME = "uat-sync.json";
	private static final String DASHBOARD_FILE_NAME = "StudioDashboard.html";

	private static final ObjectMapper MAPPER = new ObjectMapper()
			.enable(SerializationFeature.INDENT_OUTPUT);

	private static final Map<String, ScenarioRecord> currentScenarios = new LinkedHashMap<>();
	private static final long SESSION_START_MS = System.currentTimeMillis();
	private static volatile String lastBrowser = "";

	private StudioDashboardGenerator() {
	}

	/** Standalone entry point to sync XRD_Test_Cases.xlsx and all TestNG suites into local & Hub dashboards. */
	public static void main(String[] args) {
		Path override = (args != null && args.length > 0 && args[0] != null && !args[0].isBlank())
				? Paths.get(args[0].trim())
				: null;
		Path local = syncUatOnly(override);
		if (local == null) {
			System.exit(1);
		}
		System.out.println("Synced UAT & Suite Catalog into Studio Dashboard: " + local);
	}

	/** Records or updates a single executed scenario outcome for the active run. */
	public static synchronized void recordScenario(
			String methodKey,
			String name,
			String module,
			String priority,
			String[] groups,
			String status,
			double durationSec,
			String errorMessage,
			String browser) {
		if (browser != null && !browser.isBlank()) {
			lastBrowser = browser.trim();
		}
		ScenarioRecord rec = new ScenarioRecord();
		int idx = currentScenarios.containsKey(methodKey)
				? parseIndex(currentScenarios.get(methodKey).scenarioId, currentScenarios.size())
				: currentScenarios.size() + 1;
		rec.scenarioId = String.format(Locale.ROOT, "SC-%03d", idx);
		rec.methodKey = methodKey;
		rec.name = safeText(name, methodKey);
		rec.module = safeText(module, "General");
		rec.priority = safeText(priority, "Medium");
		rec.groups = groups != null ? Arrays.asList(groups) : new ArrayList<>();
		rec.status = safeText(status, "PASSED");
		rec.durationSec = Math.max(0.0, Math.round(durationSec * 100.0) / 100.0);
		rec.errorMessage = summarizeError(errorMessage);
		currentScenarios.put(methodKey, rec);
	}

	/** Persists local analytics, syncs UAT & suites, and publishes to the shared central Studio Hub. */
	public static synchronized Path generate(
			String suiteName,
			String[] includedGroups,
			long suiteStartMs,
			int declaredMethodCount,
			Path extentReportPath) {
		Path reportsDir = Paths.get(System.getProperty("user.dir"), "reports").toAbsolutePath().normalize();
		try {
			Files.createDirectories(reportsDir);
			Path historyPath = reportsDir.resolve(HISTORY_FILE_NAME);
			Path dashboardPath = reportsDir.resolve(DASHBOARD_FILE_NAME);

			ExecutionHistory history = loadHistory(historyPath);
			RunSummary currentRun = buildCurrentRunSummary(
					suiteName, includedGroups, suiteStartMs, declaredMethodCount, extentReportPath);
			upsertRun(history, currentRun);

			String projectId = ConfigReader.getProjectId();
			String projectName = ConfigReader.getProjectName();
			UatBaseline uatBaseline = loadBaselineWithSync(reportsDir, null);
			List<SuiteInventoryItem> suiteCatalog = SuiteCatalogScanner.scanProjectSuites(projectId, projectName);

			history.hubMode = false;
			history.projectTitle = projectName;
			history.uatBaseline = uatBaseline;
			if (uatBaseline != null && uatBaseline.entries != null && !uatBaseline.entries.isEmpty()) {
				history.uatBaselinesByProject.put(projectId, uatBaseline);
			}
			history.suiteCatalog = suiteCatalog;
			if (!suiteCatalog.isEmpty()) {
				history.suiteCatalogByProject.put(projectId, suiteCatalog);
			}

			MAPPER.writeValue(historyPath.toFile(), history);
			Files.writeString(dashboardPath, buildHtmlDocument(history), StandardCharsets.UTF_8);

			publishRunToHub(currentRun, uatBaseline, suiteCatalog);
			return dashboardPath;
		} catch (Exception e) {
			System.err.println("Warning: Failed to generate CHRP Studio Dashboard: " + e.getMessage());
			return null;
		}
	}

	/** Syncs XRD_Test_Cases.xlsx and all TestNG suites into local & central Hub Studio Dashboards without executing tests. */
	public static synchronized Path syncUatOnly(Path uatFileOverride) {
		Path reportsDir = Paths.get(System.getProperty("user.dir"), "reports").toAbsolutePath().normalize();
		try {
			Files.createDirectories(reportsDir);
			Path historyPath = reportsDir.resolve(HISTORY_FILE_NAME);
			Path dashboardPath = reportsDir.resolve(DASHBOARD_FILE_NAME);

			ExecutionHistory history = loadHistory(historyPath);
			for (RunSummary existing : history.runs) {
				backfillRunMetadata(existing);
			}
			String projectId = ConfigReader.getProjectId();
			String projectName = ConfigReader.getProjectName();
			UatBaseline uatBaseline = loadBaselineWithSync(reportsDir, uatFileOverride);
			List<SuiteInventoryItem> suiteCatalog = SuiteCatalogScanner.scanProjectSuites(projectId, projectName);

			history.hubMode = false;
			history.projectTitle = projectName;
			history.uatBaseline = uatBaseline;
			if (uatBaseline != null && uatBaseline.entries != null && !uatBaseline.entries.isEmpty()) {
				history.uatBaselinesByProject.put(projectId, uatBaseline);
			}
			history.suiteCatalog = suiteCatalog;
			if (!suiteCatalog.isEmpty()) {
				history.suiteCatalogByProject.put(projectId, suiteCatalog);
			}

			MAPPER.writeValue(historyPath.toFile(), history);
			Files.writeString(dashboardPath, buildHtmlDocument(history), StandardCharsets.UTF_8);

			publishHistoryToHub(history.runs, projectId, uatBaseline, suiteCatalog);
			return dashboardPath;
		} catch (Exception e) {
			System.err.println("Warning: Failed to sync XRD UAT & Suites into Studio Dashboard: " + e.getMessage());
			return null;
		}
	}

	private static UatBaseline loadBaselineWithSync(Path reportsDir, Path uatFileOverride) {
		UatBaseline baseline = loadUatBaseline();
		Path syncCachePath = reportsDir.resolve(UAT_SYNC_FILE_NAME);

		Path excelPath = uatFileOverride;
		if (excelPath == null) {
			String configured = ConfigReader.getUatFilePath();
			if (configured != null && !configured.trim().isEmpty()) {
				excelPath = Paths.get(configured.trim());
			}
		}

		if (excelPath != null && Files.isRegularFile(excelPath)
				&& UatExcelSync.mergeWorkbookIntoBaseline(excelPath, baseline)) {
			try {
				MAPPER.writeValue(syncCachePath.toFile(), baseline);
			} catch (Exception ignored) {
			}
			return baseline;
		}

		if (Files.isRegularFile(syncCachePath)) {
			try {
				UatBaseline cached = MAPPER.readValue(syncCachePath.toFile(), UatBaseline.class);
				if (cached != null && cached.entries != null && !cached.entries.isEmpty()) {
					return cached;
				}
			} catch (Exception ignored) {
			}
		}
		return baseline;
	}

	private static UatBaseline loadUatBaseline() {
		Path localJson = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "testdata", "uat-baseline.json");
		if (Files.isRegularFile(localJson)) {
			try {
				UatBaseline baseline = MAPPER.readValue(localJson.toFile(), UatBaseline.class);
				if (baseline != null && baseline.entries != null) {
					return baseline;
				}
			} catch (Exception e) {
				System.err.println("Warning: Failed reading local uat-baseline.json: " + e.getMessage());
			}
		}
		try (InputStream is = StudioDashboardGenerator.class.getClassLoader().getResourceAsStream("testdata/uat-baseline.json")) {
			if (is != null) {
				UatBaseline baseline = MAPPER.readValue(is, UatBaseline.class);
				if (baseline != null && baseline.entries != null) {
					return baseline;
				}
			}
		} catch (Exception e) {
			System.err.println("Warning: Could not load classpath uat-baseline.json: " + e.getMessage());
		}
		return new UatBaseline();
	}

	public static synchronized void reset() {
		currentScenarios.clear();
		lastBrowser = "";
	}

	private static ExecutionHistory loadHistory(Path historyPath) {
		if (Files.isRegularFile(historyPath)) {
			try {
				ExecutionHistory loaded = MAPPER.readValue(historyPath.toFile(), ExecutionHistory.class);
				if (loaded != null && loaded.runs != null) {
					return loaded;
				}
			} catch (Exception ignored) {
			}
		}
		return new ExecutionHistory();
	}

	private static RunSummary buildCurrentRunSummary(
			String suiteName,
			String[] includedGroups,
			long suiteStartMs,
			int declaredMethodCount,
			Path extentReportPath) {
		long now = System.currentTimeMillis();
		RunSummary run = new RunSummary();
		String reportFile = extentReportPath != null ? extentReportPath.getFileName().toString() : "ExtentReport.html";

		Date runDate = new Date(now);
		run.runId = "CHRP_" + SESSION_START_MS;
		run.projectId = ConfigReader.getProjectId();
		run.projectName = ConfigReader.getProjectName();
		run.timestampEpochMs = now;
		run.timestampIso = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT).format(runDate);
		run.displayDate = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ROOT).format(runDate);
		run.dateKey = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(runDate);
		run.dateLabel = new SimpleDateFormat("dd MMM", Locale.ROOT).format(runDate);
		run.shortLabel = new SimpleDateFormat("dd MMM HH:mm", Locale.ROOT).format(runDate);
		run.suiteName = safeText(suiteName, "CHRP Simulation Suite");
		if (includedGroups != null) {
			run.includedGroups = new ArrayList<>(Arrays.asList(includedGroups));
		}
		run.suiteCategory = resolveSuiteCategory(run.suiteName, run.includedGroups);
		run.environment = ConfigReader.getEnv();
		run.targetUrl = ConfigReader.getUrl();
		run.browser = !lastBrowser.isEmpty() ? lastBrowser : safeText(ConfigReader.getBrowser(), "chrome");
		run.executedBy = safeText(ConfigReader.get("tester"), System.getProperty("user.name"));
		run.reportFileName = reportFile;
		if (extentReportPath != null) {
			run.reportHref = extentReportPath.toAbsolutePath().normalize().toUri().toString();
		}

		long startMs = SESSION_START_MS;
		if (suiteStartMs > 0) {
			startMs = Math.min(startMs, suiteStartMs);
		}
		run.durationSec = Math.max(0.0, Math.round(((now - startMs) / 1000.0) * 100.0) / 100.0);

		Map<String, ModuleSummary> moduleMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		for (ScenarioRecord rec : currentScenarios.values()) {
			rec.reportFileName = reportFile;
			rec.reportHref = run.reportHref;
			run.scenarios.add(rec);

			ModuleSummary mod = moduleMap.computeIfAbsent(rec.module, k -> {
				ModuleSummary ms = new ModuleSummary();
				ms.name = k;
				return ms;
			});
			mod.total++;
			switch (rec.status) {
				case "FAILED":
					run.failed++;
					mod.failed++;
					break;
				case "SKIPPED":
					run.skipped++;
					mod.skipped++;
					break;
				case "BLOCKED":
					run.blocked++;
					mod.blocked++;
					break;
				default:
					run.passed++;
					mod.passed++;
					break;
			}
		}

		run.executedCount = run.passed + run.failed + run.skipped + run.blocked;
		run.excludedCount = declaredMethodCount > run.executedCount ? (declaredMethodCount - run.executedCount) : 0;
		run.totalInScope = run.executedCount + run.excludedCount;
		run.modules.addAll(moduleMap.values());
		return run;
	}

	private static void publishRunToHub(RunSummary currentRun, UatBaseline uatBaseline, List<SuiteInventoryItem> suiteCatalog) {
		String configured = ConfigReader.getStudioHubDir();
		if (configured == null || configured.isBlank()) {
			return;
		}
		Path hubDir = Paths.get(configured).toAbsolutePath().normalize();
		try {
			Files.createDirectories(hubDir);
			Path hubHistoryPath = hubDir.resolve(HISTORY_FILE_NAME);
			Path hubDashboardPath = hubDir.resolve(DASHBOARD_FILE_NAME);
			ExecutionHistory hubHistory = loadHistory(hubHistoryPath);
			RunSummary hubCopy = MAPPER.readValue(MAPPER.writeValueAsString(currentRun), RunSummary.class);
			upsertRun(hubHistory, hubCopy);
			if (uatBaseline != null && uatBaseline.entries != null && !uatBaseline.entries.isEmpty()) {
				hubHistory.uatBaselinesByProject.put(hubCopy.projectId, uatBaseline);
				if (hubHistory.uatBaseline == null || hubHistory.uatBaseline.entries == null || hubHistory.uatBaseline.entries.isEmpty()) {
					hubHistory.uatBaseline = uatBaseline;
				}
			}
			if (suiteCatalog != null && !suiteCatalog.isEmpty()) {
				hubHistory.suiteCatalogByProject.put(hubCopy.projectId, suiteCatalog);
				hubHistory.suiteCatalog = flattenSuiteCatalog(hubHistory.suiteCatalogByProject);
			}
			hubHistory.hubMode = true;
			hubHistory.projectTitle = "QA Studio Hub";
			MAPPER.writeValue(hubHistoryPath.toFile(), hubHistory);
			Files.writeString(hubDashboardPath, buildHtmlDocument(hubHistory), StandardCharsets.UTF_8);
		} catch (Exception e) {
			System.err.println("Warning: Failed to sync CHRP run to Studio Hub: " + e.getMessage());
		}
	}

	private static void publishHistoryToHub(
			List<RunSummary> runs,
			String projectId,
			UatBaseline uatBaseline,
			List<SuiteInventoryItem> suiteCatalog) {
		String configured = ConfigReader.getStudioHubDir();
		if (configured == null || configured.isBlank()) {
			return;
		}
		Path hubDir = Paths.get(configured).toAbsolutePath().normalize();
		try {
			Files.createDirectories(hubDir);
			Path hubHistoryPath = hubDir.resolve(HISTORY_FILE_NAME);
			Path hubDashboardPath = hubDir.resolve(DASHBOARD_FILE_NAME);
			ExecutionHistory hubHistory = loadHistory(hubHistoryPath);
			if (runs != null) {
				for (RunSummary r : runs) {
					RunSummary copy = MAPPER.readValue(MAPPER.writeValueAsString(r), RunSummary.class);
					upsertRun(hubHistory, copy);
				}
			}
			if (uatBaseline != null && uatBaseline.entries != null && !uatBaseline.entries.isEmpty()) {
				hubHistory.uatBaselinesByProject.put(projectId, uatBaseline);
				if (hubHistory.uatBaseline == null || hubHistory.uatBaseline.entries == null || hubHistory.uatBaseline.entries.isEmpty()) {
					hubHistory.uatBaseline = uatBaseline;
				}
			}
			if (suiteCatalog != null && !suiteCatalog.isEmpty()) {
				hubHistory.suiteCatalogByProject.put(projectId, suiteCatalog);
				hubHistory.suiteCatalog = flattenSuiteCatalog(hubHistory.suiteCatalogByProject);
			}
			hubHistory.hubMode = true;
			hubHistory.projectTitle = "QA Studio Hub";
			MAPPER.writeValue(hubHistoryPath.toFile(), hubHistory);
			Files.writeString(hubDashboardPath, buildHtmlDocument(hubHistory), StandardCharsets.UTF_8);
		} catch (Exception e) {
			System.err.println("Warning: Failed to sync CHRP history to Studio Hub: " + e.getMessage());
		}
	}

	private static List<SuiteInventoryItem> flattenSuiteCatalog(Map<String, List<SuiteInventoryItem>> byProject) {
		List<SuiteInventoryItem> all = new ArrayList<>();
		if (byProject == null) return all;
		for (List<SuiteInventoryItem> list : byProject.values()) {
			if (list != null) all.addAll(list);
		}
		return all;
	}

	private static void upsertRun(ExecutionHistory history, RunSummary currentRun) {
		for (RunSummary existing : history.runs) {
			backfillRunMetadata(existing);
		}
		backfillRunMetadata(currentRun);
		boolean replaced = false;
		for (int i = 0; i < history.runs.size(); i++) {
			RunSummary ex = history.runs.get(i);
			if (sameRunKey(ex, currentRun)) {
				history.runs.set(i, currentRun);
				replaced = true;
				break;
			}
		}
		if (!replaced) {
			history.runs.add(currentRun);
		}
		history.runs.sort((a, b) -> Long.compare(a.timestampEpochMs, b.timestampEpochMs));
		while (history.runs.size() > MAX_HISTORY_RUNS) {
			history.runs.remove(0);
		}
		int trimCutoff = history.runs.size() - MAX_DETAILED_RUNS;
		for (int i = 0; i < trimCutoff; i++) {
			if (history.runs.get(i).scenarios != null && !history.runs.get(i).scenarios.isEmpty()) {
				history.runs.get(i).scenarios = new ArrayList<>();
			}
		}
	}

	private static boolean sameRunKey(RunSummary a, RunSummary b) {
		if (a == null || b == null || a.runId == null || b.runId == null) {
			return false;
		}
		return a.runId.equals(b.runId) && safeText(a.projectId, "").equals(safeText(b.projectId, ""));
	}

	private static void backfillRunMetadata(RunSummary run) {
		if (run == null) return;
		if (run.projectName == null || run.projectName.isBlank()) {
			run.projectName = ConfigReader.getProjectName();
		}
		if (run.projectId == null || run.projectId.isBlank()) {
			run.projectId = ConfigReader.getProjectId();
		}
		if ((run.dateKey == null || run.dateKey.isBlank()) && run.timestampEpochMs > 0) {
			Date d = new Date(run.timestampEpochMs);
			run.dateKey = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(d);
			run.dateLabel = new SimpleDateFormat("dd MMM", Locale.ROOT).format(d);
		}
		if (run.includedGroups == null) {
			run.includedGroups = new ArrayList<>();
		}
		if (run.suiteCategory == null || run.suiteCategory.isBlank()) {
			run.suiteCategory = resolveSuiteCategory(run.suiteName, run.includedGroups);
		}
	}

	private static String resolveSuiteCategory(String suiteName, List<String> includedGroups) {
		String s = suiteName != null ? suiteName.toLowerCase(Locale.ROOT) : "";
		String g = includedGroups != null ? String.join(" ", includedGroups).toLowerCase(Locale.ROOT) : "";
		if (s.contains("critical") || g.contains("critical") || s.contains("p0") || g.contains("p0")) return "Critical";
		if (s.contains("negative") || s.contains("edge")) return "Negative/Edge";
		if (s.contains("e2e") || g.contains("e2e")) return "E2E";
		if (s.contains("sanity") || g.contains("sanity")) return "Sanity";
		if (s.contains("regression") || g.contains("regression")) return "Regression";
		if (s.contains("smoke") || g.contains("smoke")) return "Smoke";
		if (s.contains("full")) return "Full";
		if (s.contains("api")) return "API";
		return "General";
	}

	private static int parseIndex(String scenarioId, int fallback) {
		if (scenarioId != null && scenarioId.startsWith("SC-")) {
			try {
				return Integer.parseInt(scenarioId.substring(3));
			} catch (NumberFormatException ignored) {
			}
		}
		return fallback;
	}

	private static String safeText(String val, String fallback) {
		return (val != null && !val.trim().isEmpty()) ? val.trim() : fallback;
	}

	private static String summarizeError(String raw) {
		if (raw == null || raw.trim().isEmpty()) return "";
		String firstLine = raw.trim().split("\\R", 2)[0];
		return firstLine.length() > 260 ? firstLine.substring(0, 257) + "..." : firstLine;
	}

	private static String buildHtmlDocument(ExecutionHistory history) throws Exception {
		String jsonPayload = MAPPER.writeValueAsString(history).replace("</", "<\\/");
		Path localTpl = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "templates", "studio-dashboard.html");
		String template;
		if (Files.isRegularFile(localTpl)) {
			template = Files.readString(localTpl, StandardCharsets.UTF_8);
		} else {
			try (InputStream is = StudioDashboardGenerator.class.getClassLoader().getResourceAsStream("templates/studio-dashboard.html")) {
				if (is == null) {
					throw new IllegalStateException("Missing templates/studio-dashboard.html resource");
				}
				template = new String(is.readAllBytes(), StandardCharsets.UTF_8);
			}
		}
		return template.replace("__STUDIO_DATA_JSON__", jsonPayload);
	}
}
