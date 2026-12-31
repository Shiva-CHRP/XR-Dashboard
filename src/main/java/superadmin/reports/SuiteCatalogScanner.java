package superadmin.reports;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import superadmin.reports.StudioDashboardData.SuiteInventoryItem;

/**
 * Discovers all configured TestNG suite XML files in the project and resolves their
 * declared classes, {@code @Test} method counts, groups, and {@code @TestInfo} modules
 * so the Studio Dashboard can load and compare every suite against UAT coverage.
 */
public final class SuiteCatalogScanner {

	private static final Pattern TEST_ANNOT_START = Pattern.compile("@Test\\b");
	private static final Pattern GROUPS_ATTR = Pattern.compile("groups\\s*=\\s*\\{?([^}\\)]+)");
	private static final Pattern QUOTED_STR = Pattern.compile("\"([^\"]+)\"");
	private static final Pattern TESTINFO_MOD = Pattern.compile("@TestInfo\\((?:[^()\"]|\"[^\"]*\")*module\\s*=\\s*\"([^\"]+)\"");

	private SuiteCatalogScanner() {
	}

	private static class TestClassMeta {
		String className;
		int totalTests;
		List<MethodMeta> methods = new ArrayList<>();
		Set<String> modules = new LinkedHashSet<>();
	}

	private static class MethodMeta {
		Set<String> groups = new LinkedHashSet<>();
	}

	public static List<SuiteInventoryItem> scanProjectSuites(String projectId, String projectName) {
		Path root = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
		Path testJavaRoot = root.resolve("src/test/java");
		Map<String, TestClassMeta> classMetaByFqn = scanTestClasses(testJavaRoot);

		List<Path> xmlFiles = new ArrayList<>();
		collectSuiteXmls(root, xmlFiles);
		Collections.sort(xmlFiles);

		List<SuiteInventoryItem> items = new ArrayList<>();
		for (Path xmlPath : xmlFiles) {
			try {
				SuiteInventoryItem item = parseSuiteXml(root, xmlPath, classMetaByFqn, projectId, projectName);
				if (item != null && (item.classCount > 0 || item.declaredTestCount > 0)) {
					items.add(item);
				}
			} catch (Exception e) {
				System.err.println("Warning: Could not parse suite XML " + xmlPath.getFileName() + ": " + e.getMessage());
			}
		}
		return items;
	}

	private static void collectSuiteXmls(Path root, List<Path> out) {
		Path testRes = root.resolve("src/test/resources");
		if (Files.isDirectory(testRes)) {
			try (var walk = Files.walk(testRes, 3)) {
				walk.filter(Files::isRegularFile)
						.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml"))
						.forEach(out::add);
			} catch (Exception ignored) {}
		}
	}

	private static String extractAnnotationArgs(String src, int endOfName) {
		int idx = endOfName;
		while (idx < src.length() && Character.isWhitespace(src.charAt(idx))) idx++;
		if (idx >= src.length() || src.charAt(idx) != '(') return null;
		int depth = 0;
		boolean inQuote = false;
		for (int i = idx; i < src.length(); i++) {
			char c = src.charAt(i);
			if (c == '"' && (i == 0 || src.charAt(i - 1) != '\\')) {
				inQuote = !inQuote;
			} else if (!inQuote) {
				if (c == '(') depth++;
				else if (c == ')') {
					depth--;
					if (depth == 0) return src.substring(idx + 1, i);
				}
			}
		}
		return null;
	}

	private static Map<String, TestClassMeta> scanTestClasses(Path testJavaRoot) {
		Map<String, TestClassMeta> map = new LinkedHashMap<>();
		if (!Files.isDirectory(testJavaRoot)) return map;
		try (var walk = Files.walk(testJavaRoot)) {
			walk.filter(Files::isRegularFile)
					.filter(p -> p.getFileName().toString().endsWith(".java"))
					.forEach(p -> {
						try {
							String rel = testJavaRoot.relativize(p).toString()
									.replace('\\', '.').replace('/', '.');
							if (!rel.endsWith(".java")) return;
							String fqn = rel.substring(0, rel.length() - 5);
							String src = Files.readString(p, StandardCharsets.UTF_8);

							TestClassMeta meta = new TestClassMeta();
							meta.className = fqn;

							Matcher tm = TEST_ANNOT_START.matcher(src);
							while (tm.find()) {
								MethodMeta mm = new MethodMeta();
								String inside = extractAnnotationArgs(src, tm.end());
								if (inside != null) {
									Matcher gm = GROUPS_ATTR.matcher(inside);
									if (gm.find()) {
										Matcher qm = QUOTED_STR.matcher(gm.group(1));
										while (qm.find()) {
											mm.groups.add(qm.group(1).trim());
										}
									}
								}
								meta.methods.add(mm);
								meta.totalTests++;
							}

							Matcher modM = TESTINFO_MOD.matcher(src);
							while (modM.find()) {
								meta.modules.add(modM.group(1).trim());
							}
							if (meta.modules.isEmpty() && meta.totalTests > 0) {
								int lastDot = fqn.lastIndexOf('.');
								String simple = lastDot >= 0 ? fqn.substring(lastDot + 1) : fqn;
								meta.modules.add(simple.replaceAll("Test$", ""));
							}

							if (meta.totalTests > 0) {
								map.put(fqn, meta);
							}
						} catch (Exception ignored) {}
					});
		} catch (Exception ignored) {}
		return map;
	}

	private static SuiteInventoryItem parseSuiteXml(
			Path root,
			Path xmlPath,
			Map<String, TestClassMeta> classMetaByFqn,
			String projectId,
			String projectName) throws Exception {

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setValidating(false);
		dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		try {
			dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
		} catch (Exception ignored) {}
		Document doc = dbf.newDocumentBuilder().parse(xmlPath.toFile());
		Element rootEl = doc.getDocumentElement();
		if (rootEl == null || !"suite".equals(rootEl.getNodeName())) {
			return null;
		}

		String suiteName = rootEl.getAttribute("name");
		if (suiteName == null || suiteName.isBlank()) {
			suiteName = xmlPath.getFileName().toString();
		}

		Set<String> suiteGroups = new LinkedHashSet<>();
		Set<String> resolvedClasses = new LinkedHashSet<>();
		Set<String> resolvedModules = new LinkedHashSet<>();
		int testCount = 0;

		NodeList testNodes = rootEl.getElementsByTagName("test");
		for (int i = 0; i < testNodes.getLength(); i++) {
			Element testEl = (Element) testNodes.item(i);
			Set<String> testIncludeGroups = new LinkedHashSet<>();
			NodeList incNodes = testEl.getElementsByTagName("include");
			for (int g = 0; g < incNodes.getLength(); g++) {
				Element incEl = (Element) incNodes.item(g);
				if (incEl.getParentNode() != null && "run".equals(incEl.getParentNode().getNodeName())) {
					String gName = incEl.getAttribute("name");
					if (gName != null && !gName.isBlank()) {
						testIncludeGroups.add(gName.trim());
						suiteGroups.add(gName.trim());
					}
				}
			}

			Set<String> candidateClasses = new LinkedHashSet<>();
			NodeList classNodes = testEl.getElementsByTagName("class");
			for (int c = 0; c < classNodes.getLength(); c++) {
				String cls = ((Element) classNodes.item(c)).getAttribute("name");
				if (cls != null && !cls.isBlank()) candidateClasses.add(cls.trim());
			}
			NodeList pkgNodes = testEl.getElementsByTagName("package");
			for (int p = 0; p < pkgNodes.getLength(); p++) {
				String pkg = ((Element) pkgNodes.item(p)).getAttribute("name");
				if (pkg == null || pkg.isBlank()) continue;
				boolean wildcard = pkg.endsWith(".*");
				String prefix = wildcard ? pkg.substring(0, pkg.length() - 2) : pkg.trim();
				for (String fqn : classMetaByFqn.keySet()) {
					String pkgOfClass = fqn.contains(".") ? fqn.substring(0, fqn.lastIndexOf('.')) : "";
					if (wildcard ? fqn.startsWith(prefix + ".") : pkgOfClass.equals(prefix)) {
						candidateClasses.add(fqn);
					}
				}
			}

			for (String cls : candidateClasses) {
				TestClassMeta meta = classMetaByFqn.get(cls);
				if (meta == null) {
					resolvedClasses.add(cls);
					continue;
				}
				int matchedInClass = 0;
				if (testIncludeGroups.isEmpty()) {
					matchedInClass = meta.totalTests;
				} else {
					for (MethodMeta mm : meta.methods) {
						for (String g : testIncludeGroups) {
							if (mm.groups.contains(g)) {
								matchedInClass++;
								break;
							}
						}
					}
				}
				if (matchedInClass > 0) {
					resolvedClasses.add(cls);
					resolvedModules.addAll(meta.modules);
					testCount += matchedInClass;
				}
			}
		}

		SuiteInventoryItem item = new SuiteInventoryItem();
		item.projectId = projectId;
		item.projectName = projectName;
		item.suiteFile = root.relativize(xmlPath).toString().replace('\\', '/');
		item.suiteName = suiteName;
		item.groups = new ArrayList<>(suiteGroups);
		item.suiteCategory = resolveSuiteCategory(item.suiteFile + " " + suiteName, item.groups);
		item.classes = new ArrayList<>(resolvedClasses);
		item.classCount = resolvedClasses.size();
		item.declaredTestCount = testCount;
		item.modules = new ArrayList<>(resolvedModules);
		return item;
	}

	private static String resolveSuiteCategory(String text, List<String> groups) {
		String s = text != null ? text.toLowerCase(Locale.ROOT) : "";
		String g = groups != null ? String.join(" ", groups).toLowerCase(Locale.ROOT) : "";
		if (s.contains("critical") || g.contains("critical") || s.contains("p0") || g.contains("p0")) return "Critical";
		if (s.contains("negative") || s.contains("edge")) return "Negative/Edge";
		if (s.contains("e2e")) return "E2E";
		if (s.contains("api")) return "API";
		if (s.contains("sanity") || g.contains("sanity")) return "Sanity";
		if (s.contains("regression") || g.contains("regression")) return "Regression";
		if (s.contains("smoke") || g.contains("smoke")) return "Smoke";
		if (s.contains("full")) return "Full";
		return "General";
	}
}
