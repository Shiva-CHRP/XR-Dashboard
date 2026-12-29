package clientportalmanager.pageobjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class ManagerSettings extends AbstractComponent {

	public ManagerSettings(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Settings']] | //button[.//span[normalize-space()='Settings']]")
	private WebElement settingsButton;

	@FindBy(xpath = "//h1[contains(.,'Settings')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[normalize-space()='Account'] | //nav//button[contains(.,'Account')]")
	private WebElement accountTab;

	@FindBy(xpath = "//nav//button[contains(.,'Notifications')] | (//button[normalize-space()='Notifications'])[last()]")
	private WebElement notificationsTab;

	@FindBy(xpath = "//button[normalize-space()='Security'] | //nav//button[contains(.,'Security')]")
	private WebElement securityTab;

	@StepName("Click Manager Settings")
	public void clickManagerSettings() {
		navigateToClientRoute(settingsButton, "settings");
	}

	@StepName("Verify Manager Settings Page is Loaded")
	public boolean isManagerSettingsPageLoaded() {
		return waitUtils.waitForUrlContains("settings", 2)
				|| !driver.findElements(org.openqa.selenium.By.xpath("//h1[contains(.,'Settings')] | //header//h1")).isEmpty();
	}

	@StepName("Switch to Account Tab")
	public void clickAccountTab() {
		waitUtils.waitForClickable(accountTab);
		accountTab.click();
	}

	@StepName("Switch to Notifications Tab")
	public void clickNotificationsTab() {
		waitUtils.waitForClickable(notificationsTab);
		notificationsTab.click();
	}

	@StepName("Switch to Security Tab")
	public void clickSecurityTab() {
		waitUtils.waitForClickable(securityTab);
		securityTab.click();
	}

	@StepName("Check if Manager Settings Tab Is Visible: {0}")
	public boolean isTabVisible(String tabLabel) {
		org.openqa.selenium.By tabBy = org.openqa.selenium.By.xpath("//nav//button[normalize-space()='" + tabLabel + "'] | //button[normalize-space()='" + tabLabel + "']");
		return driver.findElements(tabBy).stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Check if Notification Preference Switches Are Visible")
	public boolean areNotificationSwitchesVisible() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//main//*[@role='switch' or @type='checkbox']")).isEmpty()
				|| !driver.findElements(org.openqa.selenium.By.xpath("//main//*[contains(normalize-space(),'Training Assigned') or contains(normalize-space(),'Reports & Analytics')]")).isEmpty();
	}
}
