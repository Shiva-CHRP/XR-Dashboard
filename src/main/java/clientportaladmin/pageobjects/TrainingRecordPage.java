package clientportaladmin.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

/**
 * Page Object for Shared Training Record Page (/admin/training-record, /manager/training-record, /trainer/training-record).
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

	@StepName("Click Training Record from Sidebar")
	public void clickTrainingRecord() {
		navigateToClientRoute(trainingRecordNavButton, "training-record");
	}

	@StepName("Verify Training Record Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("training-record", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}
}
