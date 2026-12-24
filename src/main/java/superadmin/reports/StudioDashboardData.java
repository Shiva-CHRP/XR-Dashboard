package superadmin.reports;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Jackson-serializable data structures matching the shared Studio Dashboard schema
 * so CHRP Simulation Platform runs merge seamlessly into the central multi-project hub.
 */
public final class StudioDashboardData {

	private StudioDashboardData() {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ExecutionHistory {
		public boolean hubMode;
		public String projectTitle;
		public List<RunSummary> runs = new ArrayList<>();
		public UatBaseline uatBaseline;
		public Map<String, UatBaseline> uatBaselinesByProject = new LinkedHashMap<>();
		public List<SuiteInventoryItem> suiteCatalog = new ArrayList<>();
		public Map<String, List<SuiteInventoryItem>> suiteCatalogByProject = new LinkedHashMap<>();
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class UatBaseline {
		public String sourceWorkbook;
		public String lastSynced;
		public boolean syncedFromExcel;
		public int manualPassed;
		public int manualFailed;
		public int manualBlocked;
		public int manualSkipped;
		public int manualPending;
		public List<UatEntry> entries = new ArrayList<>();
		public List<UatDefectRecord> defects = new ArrayList<>();
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class UatEntry {
		public String id;
		public String sheetName;
		public String portal;
		public String module;
		public String subModule;
		public List<String> moduleHints = new ArrayList<>();
		public List<String> subModules = new ArrayList<>();
		public int uatCount;
		public boolean automated;
		public String automationSuite;
		public String automationStatus;
		public String uatStatus;
		public int manualPassed;
		public int manualFailed;
		public int manualBlocked;
		public int manualSkipped;
		public int manualPending;
		public String manualResultStatus;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class UatDefectRecord {
		public String testCaseId;
		public String portal;
		public String module;
		public String subModule;
		public String scenario;
		public String status;
		public String actualResult;
		public String severity;
		public String priority;
		public String testedBy;
		public String executionDate;
		public String comments;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class RunSummary {
		public String runId;
		public String projectId;
		public String projectName;
		public long timestampEpochMs;
		public String timestampIso;
		public String displayDate;
		public String dateKey;
		public String dateLabel;
		public String shortLabel;
		public String suiteName;
		public String suiteCategory;
		public List<String> includedGroups = new ArrayList<>();
		public String environment;
		public String targetUrl;
		public String browser;
		public String executedBy;
		public String reportFileName;
		public String reportHref;
		public double durationSec;
		public int totalInScope;
		public int executedCount;
		public int excludedCount;
		public int passed;
		public int failed;
		public int skipped;
		public int blocked;
		public List<ModuleSummary> modules = new ArrayList<>();
		public List<ScenarioRecord> scenarios = new ArrayList<>();
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ModuleSummary {
		public String name;
		public int passed;
		public int failed;
		public int skipped;
		public int blocked;
		public int total;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class SuiteInventoryItem {
		public String projectId;
		public String projectName;
		public String suiteFile;
		public String suiteName;
		public String suiteCategory;
		public int classCount;
		public int declaredTestCount;
		public List<String> groups = new ArrayList<>();
		public List<String> classes = new ArrayList<>();
		public List<String> modules = new ArrayList<>();
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ScenarioRecord {
		public String scenarioId;
		public String methodKey;
		public String name;
		public String module;
		public String priority;
		public List<String> groups = new ArrayList<>();
		public String status;
		public double durationSec;
		public String errorMessage;
		public String reportFileName;
		public String reportHref;
	}
}
