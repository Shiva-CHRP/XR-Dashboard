package superadmin.reports;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import superadmin.reports.StudioDashboardData.UatBaseline;
import superadmin.reports.StudioDashboardData.UatDefectRecord;
import superadmin.reports.StudioDashboardData.UatEntry;

/**
 * Pure-JDK OpenXML ({@code .xlsx}) reader that syncs UAT test case counts,
 * execution statuses ({@code Pass / Fail / Blocked / Skipped / Pending}),
 * and defects from {@code XRD_Test_Cases.xlsx} across all 7 sheets into {@link UatBaseline}.
 */
public final class UatExcelSync {

	private static final int MAX_DEFECT_RECORDS = 200;
	private static final LocalDate EXCEL_EPOCH = LocalDate.of(1899, 12, 30);

	private static final List<String> XRD_SHEETS = List.of(
			"SuperAdmin", "VRDeveloper", "ClientAdmin", "ClientHOD-Manager", "ClientTrainer", "EXE", "APK");

	private UatExcelSync() {
	}

	public static boolean mergeWorkbookIntoBaseline(Path xlsxPath, UatBaseline baseline) {
		if (xlsxPath == null || baseline == null || baseline.entries == null || !Files.isRegularFile(xlsxPath)) {
			return false;
		}
		try (ZipFile zip = new ZipFile(xlsxPath.toFile())) {
			List<String> sharedStrings = readSharedStrings(zip);
			Map<String, String> sheetTargets = readSheetTargets(zip);

			Map<String, UatEntry> byId = new LinkedHashMap<>();
			Map<String, Integer> countedRows = new HashMap<>();
			for (UatEntry e : baseline.entries) {
				e.manualPassed = 0;
				e.manualFailed = 0;
				e.manualBlocked = 0;
				e.manualSkipped = 0;
				e.manualPending = 0;
				e.manualResultStatus = "Not Started";
				byId.put(e.id, e);
				countedRows.put(e.id, 0);
			}

			baseline.manualPassed = 0;
			baseline.manualFailed = 0;
			baseline.manualBlocked = 0;
			baseline.manualSkipped = 0;
			baseline.manualPending = 0;
			baseline.defects = new ArrayList<>();

			int parsedSheets = 0;
			for (String sheetName : XRD_SHEETS) {
				String target = findSheetTarget(sheetTargets, sheetName);
				if (target == null) {
					continue;
				}
				parsedSheets++;
				parsePortalSheet(zip, target, sheetName, sharedStrings, byId, countedRows, baseline);
			}

			if (parsedSheets == 0) {
				return false;
			}

			for (UatEntry e : baseline.entries) {
				e.uatCount = countedRows.getOrDefault(e.id, 0);
				e.manualResultStatus = computeModuleManualStatus(e);
			}

			baseline.sourceWorkbook = xlsxPath.getFileName().toString();
			baseline.lastSynced = LocalDate.now().toString();
			baseline.syncedFromExcel = true;
			return true;
		} catch (Exception e) {
			System.err.println("Warning: Could not sync UAT workbook '" + xlsxPath + "': " + e.getMessage());
			return false;
		}
	}

	private static String findSheetTarget(Map<String, String> targets, String expected) {
		if (targets.containsKey(expected)) {
			return targets.get(expected);
		}
		for (Map.Entry<String, String> entry : targets.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(expected)) {
				return entry.getValue();
			}
		}
		return null;
	}

	private static void parsePortalSheet(
			ZipFile zip,
			String entryPath,
			String sheetName,
			List<String> sharedStrings,
			Map<String, UatEntry> byId,
			Map<String, Integer> countedRows,
			UatBaseline baseline) throws Exception {

		ZipEntry sheetEntry = zip.getEntry(entryPath);
		if (sheetEntry == null) {
			return;
		}
		Document doc = parseXml(zip.getInputStream(sheetEntry));
		NodeList rowNodes = doc.getElementsByTagName("row");
		if (rowNodes.getLength() <= 1) {
			return;
		}

		Map<String, Integer> cols = resolveColumnIndices((Element) rowNodes.item(0), sharedStrings);
		int colId = cols.getOrDefault("test case id", 0);
		int colMod = cols.getOrDefault("module", 1);
		int colSub = cols.getOrDefault("sub module", 2);
		int colScen = cols.getOrDefault("test scenario", 3);
		int colStep = cols.getOrDefault("test steps", 4);
		int colActual = cols.getOrDefault("actual result", 6);
		int colStatus = cols.getOrDefault("status", 7);
		int colSeverity = cols.getOrDefault("severity", 8);
		int colPriority = cols.getOrDefault("priority", 9);
		int colTestedBy = cols.getOrDefault("tested by", 10);
		int colExecDate = cols.getOrDefault("execution date", 12);
		int colComments = cols.getOrDefault("comments", 13);

		String lastMod = "";
		String lastSub = "";
		String lastScen = "";

		for (int i = 1; i < rowNodes.getLength(); i++) {
			Element rowEl = (Element) rowNodes.item(i);
			Map<Integer, String> vals = readRowCells(rowEl, sharedStrings);
			String id = trimOrEmpty(vals.get(colId));
			String mod = trimOrEmpty(vals.get(colMod));
			String sub = trimOrEmpty(vals.get(colSub));
			String scen = trimOrEmpty(vals.get(colScen));
			String step = trimOrEmpty(vals.get(colStep));

			if (id.isEmpty() && mod.isEmpty() && sub.isEmpty() && scen.isEmpty() && step.isEmpty()) {
				continue;
			}
			if (!mod.isEmpty()) {
				lastMod = mod;
			} else {
				mod = lastMod;
			}
			if (!sub.isEmpty()) {
				lastSub = sub;
			} else {
				sub = lastSub;
			}
			if (!scen.isEmpty()) {
				lastScen = scen;
			} else {
				scen = lastScen;
			}

			String normStatus = normalizeExecutionStatus(vals.get(colStatus));
			String targetId = resolveTargetUatId(sheetName, mod, sub, scen, step, id);
			UatEntry entry = byId.get(targetId);

			if (entry != null) {
				countedRows.put(targetId, countedRows.getOrDefault(targetId, 0) + 1);
				switch (normStatus) {
					case "PASSED":
						entry.manualPassed++;
						baseline.manualPassed++;
						break;
					case "FAILED":
						entry.manualFailed++;
						baseline.manualFailed++;
						break;
					case "BLOCKED":
						entry.manualBlocked++;
						baseline.manualBlocked++;
						break;
					case "SKIPPED":
						entry.manualSkipped++;
						baseline.manualSkipped++;
						break;
					default:
						entry.manualPending++;
						baseline.manualPending++;
						break;
				}
			}

			if (("FAILED".equals(normStatus) || "BLOCKED".equals(normStatus))
					&& baseline.defects.size() < MAX_DEFECT_RECORDS) {
				UatDefectRecord def = new UatDefectRecord();
				def.testCaseId = !id.isEmpty() ? id : targetId;
				def.portal = sheetName;
				def.module = mod;
				def.subModule = sub;
				def.scenario = !scen.isEmpty() ? scen : step;
				def.status = normStatus;
				def.actualResult = trimOrEmpty(vals.get(colActual));
				def.severity = trimOrEmpty(vals.get(colSeverity));
				def.priority = trimOrEmpty(vals.get(colPriority));
				def.testedBy = trimOrEmpty(vals.get(colTestedBy));
				def.executionDate = formatExcelDate(vals.get(colExecDate));
				def.comments = trimOrEmpty(vals.get(colComments));
				baseline.defects.add(def);
			}
		}
	}

	static String resolveTargetUatId(String sheetName, String module, String subModule, String scenario, String step, String id) {
		String s = lower(sheetName);
		String m = lower(module);
		String sub = lower(subModule);

		if ("superadmin".equals(s)) {
			if (m.contains("authentication")) return "XRD-01";
			if (m.contains("dashboard")) return "XRD-02";
			if (m.contains("organization management") || m.contains("organisation management")) return "XRD-03";
			if (m.contains("application")) return "XRD-04";
			if (m.contains("api requests")) return "XRD-20";
			if (m.contains("integration hub")) return "XRD-56";
			if (m.contains("product templates")) return "XRD-57";
			if (m.contains("organization rbac") || m.contains("organisation rbac")) return "XRD-58";
			if (m.contains("service notices")) return "XRD-59";
			if (m.contains("recovery")) return "XRD-60";
			if (m.contains("elearning")) return "XRD-70";
			if (m.contains("review")) return "XRD-05";
			if (m.contains("vr module catalogue") || m.contains("module catalogue")) return "XRD-06";
			if (m.contains("curriculum")) return "XRD-07";
			if (m.contains("question bank")) return "XRD-08";
			if (m.contains("assessment")) return "XRD-09";
			if (m.contains("license")) return "XRD-10";
			if (m.contains("mdm")) return "XRD-11";
			if (m.contains("offline portal")) return "XRD-12";
			if (m.contains("synchronization")) return "XRD-13";
			if (m.contains("developer")) return "XRD-14";
			if (m.contains("system health")) return "XRD-15";
			if (m.contains("audit log")) return "XRD-16";
			if (m.contains("support") || m.contains("helpdesk")) return "XRD-17";
			if (m.contains("privacy")) return "XRD-61";
			if (m.contains("settings") || m.contains("customization") || m.contains("customisation")) return "XRD-18";
			if (m.contains("notification")) return "XRD-19";
			if (m.contains("global ui")) return "XRD-21";
			return "XRD-03";
		}
		if ("vrdeveloper".equals(s)) {
			if (m.contains("authentication")) return "XRD-22";
			if (m.contains("dashboard")) return "XRD-23";
			if (m.contains("assigned client")) return "XRD-24";
			if (m.contains("upload")) return "XRD-25";
			if (m.contains("submission")) return "XRD-26";
			if (m.contains("api")) return "XRD-27";
			if (m.contains("profile") || m.contains("notification")) return "XRD-28";
			return "XRD-24";
		}
		if ("clientadmin".equals(s)) {
			if (m.contains("org super admin") || m.contains("dynamic rbac")) return "XRD-62";
			if (m.contains("authentication") && !m.contains("lockout")) return "XRD-29";
			if (m.contains("dashboard")) return "XRD-30";
			if (m.contains("master")) return "XRD-31";
			if (m.contains("user management")) return "XRD-32";
			if (m.contains("documents")) return "XRD-63";
			if (m.contains("media")) return "XRD-64";
			if (m.contains("elearning") || m.contains("lrs")) return "XRD-65";
			if (m.contains("training record")) return "XRD-66";
			if (m.contains("unified profile") || m.contains("privacy")) return "XRD-67";
			if (m.contains("content hub") || m.contains("curriculum")) return "XRD-33";
			if (m.contains("training sessions") || m.contains("events")) return "XRD-34";
			if (m.contains("certificate")) return "XRD-35";
			if (m.contains("mdm") || m.contains("device verification")) return "XRD-36";
			if (m.contains("offline operations") || m.contains("sync")) return "XRD-37";
			if (m.contains("reports") || m.contains("downloads") || m.contains("lockout") || m.contains("helpdesk")) return "XRD-38";
			if (m.contains("settings")) return "XRD-39";
			return "XRD-39";
		}
		if ("clienthod-manager".equals(s)) {
			if (m.contains("training record")) return "XRD-68";
			if (m.contains("authentication") || m.contains("dashboard")) return "XRD-40";
			if (m.contains("content hub") || m.contains("assignment")) return "XRD-41";
			if (m.contains("my events")) return "XRD-42";
			if (m.contains("team management")) return "XRD-43";
			return "XRD-44";
		}
		if ("clienttrainer".equals(s)) {
			if (m.contains("training record")) return "XRD-69";
			if (m.contains("authentication") || m.contains("dashboard") || m.contains("schedule")) return "XRD-45";
			if (m.contains("sessions") || m.contains("results")) return "XRD-46";
			return "XRD-47";
		}
		if ("exe".equals(s)) {
			if (m.contains("desktop shell") || m.contains("enrollment") || m.contains("authentication")) return "XRD-48";
			if (m.contains("dashboard") || m.contains("master") || m.contains("employee")) return "XRD-49";
			if (m.contains("catalog") || m.contains("execution") || m.contains("results") || m.contains("analytics")) return "XRD-50";
			return "XRD-51";
		}
		if ("apk".equals(s)) {
			if (m.contains("mdm gate") || m.contains("authentication") || m.contains("spatial")) return "XRD-52";
			if (m.contains("dashboard") || m.contains("users") || m.contains("vault")) return "XRD-53";
			if (m.contains("execution") || m.contains("unity") || m.contains("results") || m.contains("analytics")) return "XRD-54";
			return "XRD-55";
		}
		return id != null && !id.isEmpty() ? id : sub;
	}

	static String normalizeExecutionStatus(String raw) {
		if (raw == null) return "PENDING";
		String val = raw.trim().toUpperCase(Locale.ROOT);
		if (val.isEmpty() || val.equals("PENDING") || val.equals("NOT STARTED") || val.equals("IN PROGRESS") || val.equals("TODO")) {
			return "PENDING";
		}
		if (val.startsWith("PASS") || val.equals("OK") || val.equals("COMPLETED") || val.equals("DONE")) return "PASSED";
		if (val.startsWith("FAIL") || val.equals("BUG") || val.equals("DEFECT") || val.equals("ERROR")) return "FAILED";
		if (val.startsWith("BLOCK") || val.contains("HOLD")) return "BLOCKED";
		if (val.startsWith("SKIP") || val.equals("N/A") || val.equals("NA") || val.contains("NOT APPLICABLE")) return "SKIPPED";
		return "PENDING";
	}

	private static String computeModuleManualStatus(UatEntry e) {
		if (e.manualFailed > 0) return "Failed";
		if (e.manualBlocked > 0) return "Blocked";
		if (e.manualPassed + e.manualSkipped == 0) return "Not Started";
		if (e.manualPending > 0) return "In Progress";
		return "Completed";
	}

	private static Map<String, Integer> resolveColumnIndices(Element headerRow, List<String> sharedStrings) {
		Map<String, Integer> map = new HashMap<>();
		Map<Integer, String> vals = readRowCells(headerRow, sharedStrings);
		for (Map.Entry<Integer, String> e : vals.entrySet()) {
			String name = trimOrEmpty(e.getValue()).toLowerCase(Locale.ROOT);
			if (!name.isEmpty()) map.put(name, e.getKey());
		}
		return map;
	}

	private static List<String> readSharedStrings(ZipFile zip) throws Exception {
		List<String> list = new ArrayList<>();
		ZipEntry entry = zip.getEntry("xl/sharedStrings.xml");
		if (entry == null) return list;
		Document doc = parseXml(zip.getInputStream(entry));
		NodeList sis = doc.getElementsByTagName("si");
		for (int i = 0; i < sis.getLength(); i++) {
			list.add(collectElementText((Element) sis.item(i)));
		}
		return list;
	}

	private static String collectElementText(Element el) {
		StringBuilder sb = new StringBuilder();
		NodeList ts = el.getElementsByTagName("t");
		for (int i = 0; i < ts.getLength(); i++) {
			sb.append(ts.item(i).getTextContent());
		}
		return sb.toString();
	}

	private static Map<String, String> readSheetTargets(ZipFile zip) throws Exception {
		Map<String, String> relTargets = new HashMap<>();
		ZipEntry relsEntry = zip.getEntry("xl/_rels/workbook.xml.rels");
		if (relsEntry != null) {
			Document relDoc = parseXml(zip.getInputStream(relsEntry));
			NodeList rels = relDoc.getElementsByTagName("Relationship");
			for (int i = 0; i < rels.getLength(); i++) {
				Element rel = (Element) rels.item(i);
				String id = rel.getAttribute("Id");
				String target = rel.getAttribute("Target").replaceFirst("^/+", "");
				if (!target.startsWith("xl/")) target = "xl/" + target;
				relTargets.put(id, target);
			}
		}

		Map<String, String> sheets = new LinkedHashMap<>();
		ZipEntry wbEntry = zip.getEntry("xl/workbook.xml");
		if (wbEntry != null) {
			Document wbDoc = parseXml(zip.getInputStream(wbEntry));
			NodeList sheetNodes = wbDoc.getElementsByTagName("sheet");
			for (int i = 0; i < sheetNodes.getLength(); i++) {
				Element sh = (Element) sheetNodes.item(i);
				String name = sh.getAttribute("name");
				String rid = sh.getAttribute("r:id");
				if (rid == null || rid.isEmpty()) {
					rid = sh.getAttributeNS("http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id");
				}
				String tgt = relTargets.get(rid);
				if (name != null && tgt != null) sheets.put(name, tgt);
			}
		}
		return sheets;
	}

	private static Map<Integer, String> readRowCells(Element rowEl, List<String> sharedStrings) {
		Map<Integer, String> out = new HashMap<>();
		NodeList cells = rowEl.getElementsByTagName("c");
		int seqIdx = 0;
		for (int i = 0; i < cells.getLength(); i++) {
			Element c = (Element) cells.item(i);
			String ref = c.getAttribute("r");
			int colIdx = !ref.isEmpty() ? colRefToIndex(ref) : seqIdx;
			seqIdx = colIdx + 1;
			String t = c.getAttribute("t");
			String val = "";
			if ("inlineStr".equals(t)) {
				val = collectElementText(c);
			} else {
				Node vNode = firstChild(c, "v");
				if (vNode != null) {
					String raw = vNode.getTextContent();
					if ("s".equals(t)) {
						try {
							int idx = Integer.parseInt(raw.trim());
							if (idx >= 0 && idx < sharedStrings.size()) val = sharedStrings.get(idx);
						} catch (NumberFormatException ignored) {}
					} else {
						val = raw;
					}
				}
			}
			out.put(colIdx, val);
		}
		return out;
	}

	private static Node firstChild(Element parent, String name) {
		NodeList children = parent.getChildNodes();
		for (int i = 0; i < children.getLength(); i++) {
			Node n = children.item(i);
			if (name.equals(n.getLocalName()) || name.equals(n.getNodeName())) return n;
		}
		return null;
	}

	private static int colRefToIndex(String cellRef) {
		int idx = 0;
		for (int i = 0; i < cellRef.length(); i++) {
			char ch = cellRef.charAt(i);
			if (ch >= 'A' && ch <= 'Z') idx = idx * 26 + (ch - 'A' + 1);
			else if (ch >= 'a' && ch <= 'z') idx = idx * 26 + (ch - 'a' + 1);
			else break;
		}
		return Math.max(0, idx - 1);
	}

	private static Document parseXml(InputStream is) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		try {
			dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		} catch (Exception ignored) {}
		return dbf.newDocumentBuilder().parse(is);
	}

	private static String formatExcelDate(String raw) {
		String s = trimOrEmpty(raw);
		if (s.isEmpty()) return "";
		try {
			double num = Double.parseDouble(s);
			if (num > 20000 && num < 90000) return EXCEL_EPOCH.plusDays((long) num).toString();
		} catch (NumberFormatException ignored) {}
		return s;
	}

	private static String trimOrEmpty(String s) {
		return s == null ? "" : s.trim();
	}

	private static String lower(String s) {
		return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
	}
}
