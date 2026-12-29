package clientportalmanager.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class ManagerCertificates extends AbstractComponent {

	public ManagerCertificates(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Certificates']] | //button[.//span[normalize-space()='Certificates']]")
	private WebElement certificatesButton;

	@FindBy(xpath = "//h1[contains(.,'Certificates')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> certificateRows;

	@FindBy(xpath = "//button[contains(normalize-space(),'Export')]")
	private WebElement exportButton;

	@StepName("Click Manager Certificates")
	public void clickManagerCertificates() {
		navigateToClientRoute(certificatesButton, "certificates");
	}

	@StepName("Verify Manager Certificates Page is Loaded")
	public boolean isManagerCertificatesPageLoaded() {
		return waitUtils.waitForUrlContains("certificates", 2)
				|| !driver.findElements(org.openqa.selenium.By.xpath("//h1[contains(.,'Certificates')] | //header//h1")).isEmpty();
	}

	@StepName("Search Certificates")
	public void searchCertificates(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get Certificate Rows Count")
	public int getCertificateRowsCount() {
		return certificateRows.size();
	}

	@StepName("Check if Certificates Export Button Is Visible")
	public boolean isExportButtonVisible() {
		return driver.findElements(org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Export')]"))
				.stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Open First Certificate Preview Modal if Available")
	public boolean openFirstCertificateModal() {
		List<WebElement> btns = driver.findElements(org.openqa.selenium.By.xpath(
				"(//main//table//tbody//tr[count(td) > 1]//button[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'view') or contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'certificate') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'view')])[1]"));
		if (btns.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(btns.get(0));
		clickUsingJS(btns.get(0));
		try {
			waitUtils.waitForVisibility(org.openqa.selenium.By.xpath("//div[@role='dialog']"));
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}
