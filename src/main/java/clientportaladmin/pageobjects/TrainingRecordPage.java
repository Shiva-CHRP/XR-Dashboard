package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

/**
 * Page Object for Shared Training Record view:
 * - Trainer Portal: standalone /trainer/training-record sidebar page
 * - Admin & Manager Portals: "Training Record" tab inside Reports & Analytics (/admin/reports, /manager/reports)
 */
public class TrainingRecordPage extends AbstractComponent {

	public TrainingRecordPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[contains(normalize-space(),'Training Record')]] | //button[.//span[contains(normalize-space(),'Training Record')]]")
	private WebElement trainingRecordNavButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Training Record') or contains(normalize-space(),'Training record')]")
	private WebElement pageHeaderTitle;

	@StepName("Click Training Record from Sidebar or Reports Tab")
	public void clickTrainingRecord() {
		List<WebElement> trainerNav = driver.findElements(By.xpath("//aside//button[.//span[normalize-space()='Training Record']]"));
		boolean hasStandaloneNav = trainerNav.stream().anyMatch(WebElement::isDisplayed);
		if (hasStandaloneNav) {
			navigateToClientRoute(trainingRecordNavButton, "training-record");
			return;
		}
		List<WebElement> reportsNav = driver.findElements(By.xpath("//aside//button[.//span[contains(normalize-space(),'Reports')]]"));
		if (!reportsNav.isEmpty()) {
			navigateToClientRoute(reportsNav.get(0), "reports");
			List<WebElement> tabs = driver.findElements(By.xpath(
					"//button[@role='tab' and contains(normalize-space(),'Training Record')] | //main//button[contains(normalize-space(),'Training Record') and not(@aria-haspopup='menu')]"));
			if (!tabs.isEmpty()) {
				selectTabByLabel("Training Record");
			}
		}
	}

	@StepName("Verify Training Record Page is Loaded")
	public boolean isPageLoaded() {
		if (waitUtils.waitForUrlContains("training-record", 2)) {
			return !driver.findElements(By.xpath("//h1")).isEmpty();
		}
		String currentUrl = driver.getCurrentUrl();
		boolean onReports = currentUrl != null && currentUrl.contains("reports");
		boolean tabSelected = currentUrl != null && currentUrl.contains("training-record")
				|| !driver.findElements(By.xpath("//button[@role='tab' and @aria-selected='true' and contains(normalize-space(),'Training Record')]")).isEmpty();
		return onReports && tabSelected && !driver.findElements(By.xpath("//h1")).isEmpty();
	}
}
