package superadmin.listener;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.IAnnotationTransformer;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import superadmin.annotations.TestInfo;
import superadmin.reports.DashboardBuilder;
import superadmin.reports.ExtentReportNG;
import superadmin.reports.ExtentTestManager;
import superadmin.reports.ModuleDashboard;
import superadmin.reports.StudioDashboardGenerator;
import superadmin.utils.ConfigReader;
import superadmin.utils.DriverUtils;
import superadmin.utils.ScreenshotUtils;
import superadmin.utils.WebDriverFactory;

public class Listener implements ITestListener, ISuiteListener, IAnnotationTransformer {
	private final ThreadLocal<Long> start = ThreadLocal.withInitial(() -> 0L);
	private volatile long suiteStartMs = System.currentTimeMillis();
	private static ExtentReports extent = ExtentReportNG.getInstance();

	@Override
	public void onStart(ISuite suite) {
		suiteStartMs = System.currentTimeMillis();
	}

	@Override
	public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
		annotation.setRetryAnalyzer(RetryAnalyzer.class);
	}

	@Override
	public void onTestStart(ITestResult result) {
		WebDriver driver = WebDriverFactory.getDriver();
		start.set(System.currentTimeMillis());
		Method method = result.getMethod().getConstructorOrMethod().getMethod();
		TestInfo info = method.getAnnotation(TestInfo.class);
		String testName;
		if (info != null && !info.description().isEmpty()) {
			testName = info.description();
		} else if (result.getMethod().getDescription() != null && !result.getMethod().getDescription().trim().isEmpty()) {
			testName = result.getMethod().getDescription().trim();
		} else {
			testName = result.getMethod().getMethodName();
		}
		ExtentTest extentTest = extent.createTest(testName);
		ExtentTestManager.setTest(extentTest);
		String[] groups = result.getMethod().getGroups();

	    for (String group : groups) {
	        ExtentTestManager.getTest().assignCategory(group);
	    }
	    if (info != null) {
			ExtentTestManager.getTest().assignAuthor(info.author());
			ExtentTestManager.getTest().info(info.description());
			ExtentTestManager.getTest().info("Module : " + info.module());
			ExtentTestManager.getTest().info("Priority : " + info.priority());			
		}
	    Capabilities cap = DriverUtils.getCapabilities(driver);
	    if (cap != null) {
			ExtentTestManager.getTest().info("Browser: " + cap.getBrowserName());
			ExtentTestManager.getTest().info("Version: " + cap.getBrowserVersion());
		}
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		WebDriver driver = WebDriverFactory.getDriver();
		long end = System.currentTimeMillis();
		long testStart = start.get();
		ExtentTest test = ExtentTestManager.getTest();
		if (test != null) {
			test.info("Execution Time : " + (end - testStart) / 1000.0 + " sec");
			test.pass("Test Passed");
		}
		Method method = result.getMethod().getConstructorOrMethod().getMethod();
		TestInfo info = method.getAnnotation(TestInfo.class);

		if (info != null) {
			ModuleDashboard.markPassed(info.module());
		}
		String testName = result.getMethod().getMethodName();

		if (driver != null && test != null) {
			ScreenshotUtils.getScreenshot(driver, testName);
			String base64 = ScreenshotUtils.getBase64Screenshot(driver);
			if (base64 != null && !base64.isEmpty()) {
				test.addScreenCaptureFromBase64String(base64, testName);
			}
		}
		String[] groups = getSuite(result);

		DashboardBuilder.markPassed(groups);

		DashboardBuilder.addTags(groups);
		recordStudioScenario(result, "PASSED", DriverUtils.getCapabilities(driver), "");
	}

	@Override
	public void onTestFailure(ITestResult result) {
		WebDriver driver = WebDriverFactory.getDriver();
		ExtentTest test = ExtentTestManager.getTest();
		if (test != null) {
			test.fail(result.getThrowable());
		}
		if (driver != null && test != null) {
			String testName = result.getMethod().getMethodName();
			ScreenshotUtils.getScreenshot(driver, testName);
			String base64 = ScreenshotUtils.getBase64Screenshot(driver);
			if (base64 != null && !base64.isEmpty()) {
				test.addScreenCaptureFromBase64String(base64, testName);
			}
			try {
				LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
				if (logs != null) {
					test.info("Current URL : " + driver.getCurrentUrl());
				}
				Capabilities cap = DriverUtils.getCapabilities(driver);
				if (cap != null) {
					test.info("Browser : " + cap.getBrowserName());
					test.info("Version : " + cap.getBrowserVersion());
				}
			} catch (Exception ignored) {}
		} else if (test != null) {
			test.info("<span style='color:#94a3b8; font-style:italic;'>Headless API Test - No browser session active</span>");
		}
		if (!result.wasRetried()) {
			String[] groups = getSuite(result);
			DashboardBuilder.markFailed(groups);
			DashboardBuilder.addTags(groups);

			Method method = result.getMethod().getConstructorOrMethod().getMethod();
			TestInfo info = method.getAnnotation(TestInfo.class);
			if (info != null) {
				ModuleDashboard.markFailed(info.module());
			}
		}
		String errMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "";
		recordStudioScenario(result, "FAILED", DriverUtils.getCapabilities(driver), errMsg);
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		ExtentTest test = ExtentTestManager.getTest();
		if (test == null) {
			Method method = result.getMethod().getConstructorOrMethod().getMethod();
			TestInfo info = method.getAnnotation(TestInfo.class);
			String label = (info != null && !info.description().isEmpty())
					? info.description()
					: result.getMethod().getMethodName();
			test = extent.createTest(label);
			ExtentTestManager.setTest(test);
		}
		test.skip(result.getThrowable() != null ? result.getThrowable().getMessage() : "Test Skipped");
		if (!result.wasRetried()) {
			String errMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "";
			recordStudioScenario(result, "SKIPPED", null, errMsg);
		}
	}

	@Override
	public void onFinish(ISuite suite) {
		String suiteParam = (suite != null && suite.getXmlSuite() != null)
				? suite.getXmlSuite().getAllParameters().get("reportStyle")
				: null;
		String reportStyle = ConfigReader.getReportStyle(suiteParam);

		String dashboardHtml = DashboardBuilder.generateDashboard();
		if ("studio".equals(reportStyle)) {
			dashboardHtml += "<p style='margin-top:8px'><a href='../reports/StudioDashboard.html' target='_blank'>Open Studio Dashboard &#8599;</a></p>";
		}
		ExtentReportNG.getInstance().createTest("Execution Dashboard").info(dashboardHtml);
		ExtentReportNG.getInstance().createTest("Execution Module Dashboard").info(ModuleDashboard.generateDashboard());
		extent.flush();

		if ("studio".equals(reportStyle)) {
			String suiteName = suite != null ? suite.getName() : "CHRP Simulation Suite";
			java.util.Set<String> incGroupsSet = new java.util.LinkedHashSet<>();
			int declaredCount = 0;
			if (suite != null) {
				java.util.Set<String> allDeclared = new java.util.TreeSet<>();
				for (org.testng.ITestNGMethod m : suite.getAllMethods()) {
					allDeclared.add(m.getQualifiedName());
				}
				for (org.testng.ITestNGMethod m : suite.getExcludedMethods()) {
					allDeclared.add(m.getQualifiedName());
				}
				declaredCount = allDeclared.size();
				if (suite.getXmlSuite() != null && suite.getXmlSuite().getIncludedGroups() != null) {
					incGroupsSet.addAll(suite.getXmlSuite().getIncludedGroups());
				}
			}
			String[] incGroups = incGroupsSet.toArray(new String[0]);
			java.nio.file.Path studioPath = StudioDashboardGenerator.generate(
					suiteName, incGroups, suiteStartMs, declaredCount, ExtentReportNG.getReportFilePath());
			if (studioPath != null) {
				System.out.println("Studio Dashboard generated: " + studioPath.toAbsolutePath());
			}
		}
	}

	private void recordStudioScenario(ITestResult result, String status, Capabilities cap, String errorMsg) {
		Method method = result.getMethod().getConstructorOrMethod().getMethod();
		TestInfo info = method.getAnnotation(TestInfo.class);
		String methodName = result.getMethod().getMethodName();
		String methodKey = result.getTestClass().getRealClass().getSimpleName() + "." + methodName;
		String displayName = (info != null && !info.description().isEmpty()) ? info.description() : methodName;
		String module = (info != null && !info.module().isEmpty())
				? info.module()
				: result.getTestClass().getRealClass().getSimpleName();
		String priority = (info != null && !info.priority().isEmpty()) ? info.priority() : "Medium";
		long rawDurationMs = result.getEndMillis() - result.getStartMillis();
		long testStart = start.get();
		if (rawDurationMs <= 0 && testStart > 0) {
			rawDurationMs = System.currentTimeMillis() - testStart;
		}
		start.remove();
		double durationSec = Math.max(0.0, rawDurationMs / 1000.0);
		String browser = cap != null ? cap.getBrowserName() : ConfigReader.getBrowser();
		StudioDashboardGenerator.recordScenario(
				methodKey, displayName, module, priority, result.getMethod().getGroups(),
				status, durationSec, errorMsg, browser);
	}
	
	public void log(String message) {
		ExtentTest test = ExtentTestManager.getTest();

		if (test != null) {
			test.pass(message);
		} else {
			System.out.println("ExtentTest NULL → " + message);
		}
	}
	
	private String[] getSuite(ITestResult result) {
		return result.getMethod().getGroups();
	}
	
	public static Capabilities getCapabilities(WebDriver driver) {
		try {
			if (driver instanceof RemoteWebDriver) {
				return ((RemoteWebDriver) driver).getCapabilities();
			}

			// fallback for EventFiringDecorator
			if (driver instanceof HasCapabilities) {
				return ((HasCapabilities) driver).getCapabilities();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
