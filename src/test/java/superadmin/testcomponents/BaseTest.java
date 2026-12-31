package superadmin.testcomponents;

import java.io.IOException;
import java.lang.reflect.Method;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import clientportaladmin.pageobjects.AreaMaster;
import clientportaladmin.pageobjects.AssignCurriculums;
import clientportaladmin.pageobjects.AssignModules;
import clientportaladmin.pageobjects.CategoryMaster;
import clientportaladmin.pageobjects.CertificateTemplates;
import clientportaladmin.pageobjects.ClientLogin;
import clientportaladmin.pageobjects.Certificates;
import clientportaladmin.pageobjects.CertificateVerifyPage;
import clientportaladmin.pageobjects.ContentHub;
import clientportaladmin.pageobjects.ContractorMaster;
import clientportaladmin.pageobjects.Curriculum;
import clientportaladmin.pageobjects.DepartmentMaster;
import clientportaladmin.pageobjects.DesignationMaster;
import clientportaladmin.pageobjects.DivisionMaster;
import clientportaladmin.pageobjects.DocumentsPage;
import clientportaladmin.pageobjects.DuplicateConflicts;
import clientportaladmin.pageobjects.ELearningPage;
import clientportaladmin.pageobjects.Events;
import clientportaladmin.pageobjects.MediaPage;
import clientportaladmin.pageobjects.OrgAdminRbacPage;
import clientportaladmin.pageobjects.Overview;
import clientportaladmin.pageobjects.PlantMaster;
import clientportaladmin.pageobjects.ProfilePrivacyPage;
import clientportaladmin.pageobjects.RecoveryCenter;
import clientportaladmin.pageobjects.ReportsAnalytics;
import clientportaladmin.pageobjects.RoleAssignment;
import clientportaladmin.pageobjects.Settings;
import clientportaladmin.pageobjects.SetupMaster;
import clientportaladmin.pageobjects.SupportTickets;
import clientportaladmin.pageobjects.Synchronization;
import clientportaladmin.pageobjects.Trainers;
import clientportaladmin.pageobjects.TrainingRecordPage;
import clientportaladmin.pageobjects.Users;
import clientportaladmin.pageobjects.VRModules;
import clientportalmanager.pageobjects.AssignEmployees;
import clientportalmanager.pageobjects.DesignateTrainer;
import clientportalmanager.pageobjects.ManagerAssignCurriculums;
import clientportalmanager.pageobjects.ManagerAssignModules;
import clientportalmanager.pageobjects.ManagerCertificates;
import clientportalmanager.pageobjects.ManagerContentHub;
import clientportalmanager.pageobjects.ManagerOverview;
import clientportalmanager.pageobjects.ManagerRecoveryCenter;
import clientportalmanager.pageobjects.ManagerReportsAnalytics;
import clientportalmanager.pageobjects.ManagerSettings;
import clientportalmanager.pageobjects.ManagerSupportTickets;
import clientportalmanager.pageobjects.ManagerTrainers;
import clientportalmanager.pageobjects.ManagerUsers;
import clientportalmanager.pageobjects.MyEvents;
import clientportaltrainer.pageobjects.TrainerMyEvents;
import clientportaltrainer.pageobjects.TrainerOverview;
import clientportaltrainer.pageobjects.TrainerResults;
import clientportaltrainer.pageobjects.TrainerSchedule;
import clientportaltrainer.pageobjects.TrainerSessionDetail;
import clientportaltrainer.pageobjects.TrainerSettings;
import superadmin.pageobjects.ApiRequests;
import superadmin.pageobjects.Assessments;
import superadmin.pageobjects.AuditLog;
import superadmin.pageobjects.CurriculumCatalogue;
import superadmin.pageobjects.DeveloperApiCreation;
import superadmin.pageobjects.DeveloperDashboard;
import superadmin.pageobjects.DeveloperOrganisations;
import superadmin.pageobjects.DeveloperProfile;
import superadmin.pageobjects.Developers;
import superadmin.pageobjects.ElearningCourses;
import superadmin.pageobjects.IntegrationHub;
import superadmin.pageobjects.License;
import superadmin.pageobjects.LoginPage;
import superadmin.pageobjects.MDMDevices;
import superadmin.pageobjects.ModuleCatalogue;
import superadmin.pageobjects.OfflinePortalRelease;
import superadmin.pageobjects.OrgApplications;
import superadmin.pageobjects.OrganizationPage;
import superadmin.pageobjects.OrganizationRbac;
import superadmin.pageobjects.OrganizationSync;
import superadmin.pageobjects.ProductTemplates;
import superadmin.pageobjects.QuestionBank;
import superadmin.pageobjects.ReviewQueue;
import superadmin.pageobjects.ServiceNotices;
import superadmin.pageobjects.SubmissionTracker;
import superadmin.pageobjects.SuperAdminRecoveryCenter;
import superadmin.pageobjects.Support;
import superadmin.pageobjects.SystemHealth;
import superadmin.reports.ExtentReportNG;
import superadmin.reports.ExtentTestManager;
import superadmin.utils.ConfigReader;
import superadmin.utils.ToastResponse;
import superadmin.utils.ToastUtils;
import superadmin.utils.WebDriverFactory;

public class BaseTest {
	protected static ExtentReports extent = ExtentReportNG.getInstance();
	protected SoftAssert softAssert;
	public WebDriver driver;
	public ToastUtils toastUtils;
	public superadmin.utils.WaitUtils waitUtils;
	protected ExtentTest test;
	WebDriverFactory factory;

	public LoginPage loginPage;
	public Assessments assessments;
	public AuditLog auditLog;
	public CurriculumCatalogue curriculumCatalogue;
	public DeveloperDashboard developerDashboard;
	public DeveloperOrganisations developerOrganisations;
	public DeveloperProfile developerProfile;
	public Developers developers;
	public License license;
	public MDMDevices mdmDevices;
	public ModuleCatalogue moduleCatalogue;
	public OfflinePortalRelease offlinePortalRelease;
	public OrgApplications orgApplications;
	public OrganizationPage organizationPage;
	public OrganizationSync organizationSync;
	public QuestionBank questionBank;
	public ReviewQueue reviewQueue;
	public SubmissionTracker submissionTracker;
	public Support support;
	public SystemHealth systemHealth;
	public superadmin.pageobjects.Settings superAdminSettings;
	public superadmin.pageobjects.AdminNotifications adminNotifications;
	public superadmin.pageobjects.RegisterOrganisationPage registerOrganisationPage;
	public ApiRequests apiRequests;
	public DeveloperApiCreation developerApiCreation;
	public ElearningCourses elearningCourses;
	public IntegrationHub integrationHub;
	public ProductTemplates productTemplates;
	public ServiceNotices serviceNotices;
	public SuperAdminRecoveryCenter superAdminRecoveryCenter;
	public OrganizationRbac organizationRbac;

	public AreaMaster areaMaster;
	public AssignCurriculums assignCurriculums;
	public AssignModules assignModules;
	public CategoryMaster categoryMaster;
	public Certificates certificates;
	public CertificateVerifyPage certificateVerifyPage;
	public CertificateTemplates certificateTemplates;
	public ClientLogin clientLogin;
	public ContentHub contentHub;
	public ContractorMaster contractorMaster;
	public Curriculum curriculum;
	public DepartmentMaster departmentMaster;
	public DesignationMaster designationMaster;
	public DivisionMaster divisionMaster;
	public DocumentsPage documentsPage;
	public DuplicateConflicts duplicateConflicts;
	public ELearningPage eLearningPage;
	public Events events;
	public clientportaladmin.pageobjects.MDMDevices clientMdmDevices;
	public MediaPage mediaPage;
	public OrgAdminRbacPage orgAdminRbacPage;
	public Overview overview;
	public PlantMaster plantMaster;
	public ProfilePrivacyPage profilePrivacyPage;
	public RecoveryCenter recoveryCenter;
	public ReportsAnalytics reportsAnalytics;
	public RoleAssignment roleAssignment;
	public Settings settings;
	public SetupMaster setupMaster;
	public SupportTickets supportTickets;
	public Synchronization synchronization;
	public Trainers trainers;
	public TrainingRecordPage trainingRecordPage;
	public Users users;
	public VRModules vrModules;
	
	public AssignEmployees assignEmployees;
	public DesignateTrainer designateTrainer;
	public ManagerAssignCurriculums managerAssignCurriculums;
	public ManagerAssignModules managerAssignModules;
	public ManagerCertificates managerCertificates;
	public ManagerContentHub managerContentHub;
	public ManagerOverview managerOverview;
	public ManagerRecoveryCenter managerRecoveryCenter;
	public ManagerSettings managerSettings;
	public ManagerSupportTickets managerSupportTickets;
	public ManagerTrainers managerTrainers;
	public ManagerUsers managerUsers;
	public ManagerReportsAnalytics managerReportsAnalytics;
	public MyEvents myEvents;
	
	public TrainerMyEvents trainerMyEvents;
	public TrainerOverview trainerOverview;
	public TrainerResults trainerResults;
	public TrainerSchedule trainerSchedule;
	public TrainerSessionDetail trainerSessionDetail;
	public TrainerSettings trainerSettings;

	protected void initializeEnvironment() throws IOException {
		factory = new WebDriverFactory();
		extent = ExtentReportNG.getInstance();
		driver = factory.initializeDriver();
		waitUtils = new superadmin.utils.WaitUtils(driver);
		initializePageObjects();
		initializeSuperAdminPageObjects();
		initializeClientAdminPageObjects();
		initializeClientManagerPageObjects();
		initializeClientTrainerPageObjects();
	}

	@BeforeClass(alwaysRun = true)
	public void setup() throws IOException, InterruptedException {
		initializeEnvironment();
		launchSuperAdmin();
	}

	public void launchClientPortal() {
		driver.get(ConfigReader.getClientUrl());
	}

	public void launchSuperAdmin() {
		driver.get(ConfigReader.getUrl());
	}

	public void initializePageObjects() {
		loginPage = new LoginPage(driver);
	}

	public void initializeSuperAdminPageObjects() {

		assessments = new Assessments(driver);
		auditLog = new AuditLog(driver);
		curriculumCatalogue = new CurriculumCatalogue(driver);
		developerDashboard = new DeveloperDashboard(driver);
		developerOrganisations = new DeveloperOrganisations(driver);
		developerProfile = new DeveloperProfile(driver);
		developers = new Developers(driver);
		license = new License(driver);
		mdmDevices = new MDMDevices(driver);
		moduleCatalogue = new ModuleCatalogue(driver);
		offlinePortalRelease = new OfflinePortalRelease(driver);
		orgApplications = new OrgApplications(driver);
		organizationPage = new OrganizationPage(driver);
		organizationSync = new OrganizationSync(driver);
		questionBank = new QuestionBank(driver);
		reviewQueue = new ReviewQueue(driver);
		submissionTracker = new SubmissionTracker(driver);
		support = new Support(driver);
		systemHealth = new SystemHealth(driver);
		superAdminSettings = new superadmin.pageobjects.Settings(driver);
		adminNotifications = new superadmin.pageobjects.AdminNotifications(driver);
		registerOrganisationPage = new superadmin.pageobjects.RegisterOrganisationPage(driver);
		apiRequests = new ApiRequests(driver);
		developerApiCreation = new DeveloperApiCreation(driver);
		elearningCourses = new ElearningCourses(driver);
		integrationHub = new IntegrationHub(driver);
		productTemplates = new ProductTemplates(driver);
		serviceNotices = new ServiceNotices(driver);
		superAdminRecoveryCenter = new SuperAdminRecoveryCenter(driver);
		organizationRbac = new OrganizationRbac(driver);
	}

	public void initializeClientAdminPageObjects() {
		areaMaster = new AreaMaster(driver);
		assignCurriculums = new AssignCurriculums(driver);
		assignModules = new AssignModules(driver);
		categoryMaster = new CategoryMaster(driver);
		certificates = new Certificates(driver);
		certificateVerifyPage = new CertificateVerifyPage(driver);
		certificateTemplates = new CertificateTemplates(driver);
		clientLogin = new ClientLogin(driver);
		clientMdmDevices = new clientportaladmin.pageobjects.MDMDevices(driver);
		contentHub = new ContentHub(driver);
		contractorMaster = new ContractorMaster(driver);
		curriculum = new Curriculum(driver);
		departmentMaster = new DepartmentMaster(driver);
		designationMaster = new DesignationMaster(driver);
		divisionMaster = new DivisionMaster(driver);
		documentsPage = new DocumentsPage(driver);
		duplicateConflicts = new DuplicateConflicts(driver);
		eLearningPage = new ELearningPage(driver);
		events = new Events(driver);
		mediaPage = new MediaPage(driver);
		orgAdminRbacPage = new OrgAdminRbacPage(driver);
		overview = new Overview(driver);
		plantMaster = new PlantMaster(driver);
		profilePrivacyPage = new ProfilePrivacyPage(driver);
		recoveryCenter = new RecoveryCenter(driver);
		reportsAnalytics = new ReportsAnalytics(driver);
		roleAssignment = new RoleAssignment(driver);
		settings = new Settings(driver);
		setupMaster = new SetupMaster(driver);
		supportTickets = new SupportTickets(driver);
		synchronization = new Synchronization(driver);
		trainers = new Trainers(driver);
		trainingRecordPage = new TrainingRecordPage(driver);
		users = new Users(driver);
		vrModules = new VRModules(driver);
	}

	public void initializeClientManagerPageObjects() {
		assignEmployees = new AssignEmployees(driver);
		designateTrainer = new DesignateTrainer(driver);
		managerAssignCurriculums = new ManagerAssignCurriculums(driver);
		managerAssignModules = new ManagerAssignModules(driver);
		managerCertificates = new ManagerCertificates(driver);
		managerContentHub = new ManagerContentHub(driver);
		managerOverview = new ManagerOverview(driver);
		managerRecoveryCenter = new ManagerRecoveryCenter(driver);
		managerSettings = new ManagerSettings(driver);
		managerSupportTickets = new ManagerSupportTickets(driver);
		managerTrainers = new ManagerTrainers(driver);
		managerUsers = new ManagerUsers(driver);
		managerReportsAnalytics = new ManagerReportsAnalytics(driver);
		myEvents = new MyEvents(driver);
	}

	public void initializeClientTrainerPageObjects() {
		trainerMyEvents = new TrainerMyEvents(driver);
		trainerOverview = new TrainerOverview(driver);
		trainerResults = new TrainerResults(driver);
		trainerSchedule = new TrainerSchedule(driver);
		trainerSessionDetail = new TrainerSessionDetail(driver);
		trainerSettings = new TrainerSettings(driver);
	}

	public void loginAsSuperAdmin() {
		String currentUrl = driver.getCurrentUrl();
		boolean onSuperAdminAuthRoute = currentUrl != null
				&& !currentUrl.contains("/login")
				&& !currentUrl.contains("/register-organisation")
				&& (currentUrl.contains("/dashboard") || currentUrl.contains("/super-admin"));
		if (onSuperAdminAuthRoute) {
			return;
		}
		if (currentUrl == null || !currentUrl.contains("/login")) {
			driver.get(ConfigReader.getUrl());
		}
		// Wait for either the login form or the authenticated SPA redirect (/login -> /dashboard)
		org.openqa.selenium.By emailInputBy = org.openqa.selenium.By.xpath("//input[@type='email' or @placeholder='admin@company.com']");
		org.openqa.selenium.By authShellBy = org.openqa.selenium.By.xpath("//a[@href='/super-admin/organizations'] | //h1[contains(.,'Dashboard')]");
		String state = waitUtils.waitUntil(d -> {
			String url = d.getCurrentUrl();
			if (url != null && !url.contains("/login") && !url.contains("/register-organisation")
					&& (url.contains("/dashboard") || url.contains("/super-admin") || !d.findElements(authShellBy).isEmpty())) {
				return "AUTH";
			}
			java.util.List<org.openqa.selenium.WebElement> emails = d.findElements(emailInputBy);
			if (!emails.isEmpty()) {
				try {
					if (emails.get(0).isDisplayed()) {
						return "LOGIN";
					}
				} catch (org.openqa.selenium.StaleElementReferenceException ignored) {
				}
			}
			return null;
		}, 12);
		if ("AUTH".equals(state)) {
			return;
		}
		try {
			loginPage.enterUsername(ConfigReader.getUsername());
			loginPage.enterPassword(ConfigReader.getPassword());
			loginPage.clickLogin();
			loginPage.dashboardName();
		} catch (RuntimeException e) {
			// Guard against SPA redirecting /login -> /dashboard mid-typing when session token is still valid
			String afterUrl = driver.getCurrentUrl();
			if (afterUrl != null && !afterUrl.contains("/login") && !afterUrl.contains("/register-organisation")
					&& (afterUrl.contains("/dashboard") || afterUrl.contains("/super-admin") || !driver.findElements(authShellBy).isEmpty())) {
				return;
			}
			throw e;
		}
	}

	protected void prepareClientPortalLogin() {
		String clientUrl = ConfigReader.getClientUrl();
		String currentUrl = driver.getCurrentUrl();
		boolean onClientHost = false;
		try {
			String targetHost = java.net.URI.create(clientUrl).getHost();
			String currentHost = currentUrl != null ? java.net.URI.create(currentUrl).getHost() : null;
			onClientHost = targetHost != null && targetHost.equalsIgnoreCase(currentHost);
		} catch (Exception ignored) {
		}
		if (!onClientHost) {
			driver.get(clientUrl);
		}
		// Ensure prior role/admin tokens on Client Portal do not redirect /login back into an old session
		try {
			((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
					"window.localStorage.clear(); window.sessionStorage.clear();");
			driver.manage().deleteAllCookies();
		} catch (Exception ignored) {
		}
		driver.get(clientUrl);
	}

	public void loginAsClientAdmin() {
		prepareClientPortalLogin();
		clientLogin.loginToClient(ConfigReader.getClientOrgCode(), ConfigReader.getClientUsername(), ConfigReader.getClientPassword());
	}

	public void loginAsClientManager() {
		prepareClientPortalLogin();
		clientLogin.loginToClient(ConfigReader.getClientOrgCode(), ConfigReader.getClientManagerUsername(), ConfigReader.getClientManagerPassword());
		managerOverview.isManagerOverviewPageLoaded();
	}

	public void loginAsClientTrainer() {
		prepareClientPortalLogin();
		clientLogin.loginToClient(ConfigReader.getClientOrgCode(), ConfigReader.getClientTrainerUsername(), ConfigReader.getClientTrainerPassword());
		if (!clientLogin.isDeviceRegistrationModalDisplayed()) { trainerOverview.isTrainerOverviewPageLoaded(); }
	}

	public void assertToast(ToastResponse toast, String expectedMessage, String expectedType) {

		Assert.assertEquals(toast.getMessage(), expectedMessage);
		Assert.assertEquals(toast.getType(), expectedType);
	}

	@BeforeMethod(alwaysRun = true)
	public void setUp(Method method) {

		toastUtils = new ToastUtils(driver);
		softAssert = new SoftAssert();
//		 test = extent.createTest(method.getName());
//		    ExtentTestManager.setTest(test);
	}

	@AfterClass(alwaysRun = true)
	public void tearDownSuite() {
		if (driver != null) {
			WebDriverFactory.quitDriver(driver);
			driver = null;
		}
		ExtentTestManager.unload();
		extent.flush();
	}
}
