package clientportaladmin.tests;

import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;

@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class PublicCertificateVerifyTest extends ClientBaseTest {

	@Test(priority = 1)
	@TestInfo(module = "Public Certificate Verify (QR)", description = "Verify Unknown Certificate ID Shows Certificate Not Found Without Authentication", priority = "High")
	public void verify_Public_Certificate_Not_Found_State() {
		String base = ConfigReader.getClientUrl().replaceAll("/+$", "");
		String verifyBase = base.replaceAll("/login$", "");
		certificateVerifyPage.openVerifyUrl(verifyBase + "/verify-certificate/NON-EXISTENT-CERT-ID-99999");
		Assert.assertTrue(
				certificateVerifyPage.isCertificateNotFoundDisplayed() || certificateVerifyPage.isRetryErrorDisplayed(),
				"Public verify route should render 'Certificate Not Found' (or offline error card) cleanly without redirecting to login");
	}

	@Test(priority = 2)
	@TestInfo(module = "Public Certificate Verify (QR)", description = "Verify Legacy /login/verify-certificate/:id Route Redirects to Public Verification Page", priority = "Medium")
	public void verify_Legacy_Login_Verify_Certificate_Redirect() {
		String base = ConfigReader.getClientUrl().replaceAll("/+$", "").replaceAll("/login$", "");
		certificateVerifyPage.openVerifyUrl(base + "/login/verify-certificate/LEGACY-REDIRECT-CHECK-001");
		Assert.assertTrue(driver.getCurrentUrl().contains("/verify-certificate/"),
				"Legacy /login/verify-certificate/:id URL should redirect to /verify-certificate/:id");
	}

	@Test(priority = 3)
	@TestInfo(module = "Client Portal Live Features", description = "Verify Events+Results Hub, Built-in/Custom Cert Templates, and Source Filter Tabs", priority = "High")
	public void verify_Client_Admin_Merged_Tabs_And_Filters() {
		launchClientPortal();
		loginAsClientAdmin();
		Assert.assertTrue(overview.isOverviewPageLoaded(),
				"Client Admin login should reach Client Portal dashboard (verify Staging clientUsername/clientPassword in GlobalData.properties)");

		events.clickEvents();
		Assert.assertTrue(events.isEventsPageLoaded(), "Events hub should load");
		events.switchToResultsTab();
		events.switchToEventsTab();

		certificateTemplates.clickCertificateTemplates();
		Assert.assertTrue(certificateTemplates.isCertificateTemplatesLoaded(), "Certificate Templates should load");
		certificateTemplates.clickCustomTemplatesTab();
		certificateTemplates.clickBuiltInTemplatesTab();

		certificates.clickCertificates();
		Assert.assertTrue(certificates.isCertificatesPageLoaded(), "Certificates page should load");
		certificates.switchSourceTab("online");
		certificates.switchSourceTab("offline");
		certificates.switchSourceTab("all");
	}
}
