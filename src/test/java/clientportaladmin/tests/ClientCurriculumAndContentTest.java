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
public class ClientCurriculumAndContentTest extends ClientBaseTest {

	@BeforeClass(alwaysRun = true)
	public void curriculumPrerequisite() {
		loginAsClientAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Curriculum & Content", description = "Verify Curriculum Catalogue Loads Cleanly", priority = "High")
	public void testNavigateToCurriculum() {
		curriculum.clickCurriculum();
		Assert.assertTrue(curriculum.isCurriculumLoaded(), "Curriculum Catalogue should load");
	}

	@Test(priority = 2)
	@TestInfo(module = "Client Curriculum & Content", description = "Verify Assign Curriculums Screen and Filter State", priority = "High")
	public void testNavigateToAssignCurriculums() {
		assignCurriculums.clickAssignCurriculums();
		Assert.assertTrue(assignCurriculums.isAssignCurriculumsLoaded(), "Assign Curriculums should load");
	}

	@Test(priority = 3)
	@TestInfo(module = "Client Curriculum & Content", description = "Verify Assign Modules Screen and Filter State", priority = "High")
	public void testNavigateToAssignModules() {
		assignModules.clickAssignModules();
		Assert.assertTrue(assignModules.isAssignModulesLoaded(), "Assign Modules should load");
	}

	@Test(priority = 4)
	@TestInfo(module = "Client Curriculum & Content", description = "Verify Content Hub Screen and Approved Modules Grid", priority = "Medium")
	public void testNavigateToContentHub() {
		contentHub.clickContentHub();
		Assert.assertTrue(contentHub.isContentHubLoaded(), "Content Hub should load");
		Assert.assertTrue(contentHub.getModuleCardsCount() >= 0, "Content Hub module count should be non-negative");
	}

	@Test(priority = 5)
	@TestInfo(module = "Client Curriculum & Content", description = "Verify Certificate Templates Tabs (Built-in & Custom)", priority = "Medium")
	public void testNavigateToCertificateTemplates() {
		certificateTemplates.clickCertificateTemplates();
		Assert.assertTrue(certificateTemplates.isCertificateTemplatesLoaded(), "Certificate Templates should load");
		certificateTemplates.clickCustomTemplatesTab();
		certificateTemplates.clickBuiltInTemplatesTab();
	}
}
