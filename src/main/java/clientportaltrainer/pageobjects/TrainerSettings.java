package clientportaltrainer.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class TrainerSettings extends AbstractComponent {

	public TrainerSettings(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Settings']] | //button[.//span[normalize-space()='Settings']]")
	private WebElement settingsButton;

	@FindBy(xpath = "//h1[contains(.,'Settings')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[normalize-space()='Offline Enrollment'] | //nav//button[contains(.,'Offline Enrollment')]")
	private WebElement offlineEnrollmentTab;

	@FindBy(xpath = "//nav//button[normalize-space()='Account']")
	private WebElement accountTab;

	@FindBy(xpath = "//nav//button[normalize-space()='Notifications']")
	private WebElement notificationsTab;

	@FindBy(xpath = "//nav//button[normalize-space()='Security']")
	private WebElement securityTab;

	@StepName("Click Trainer Settings")
	public void clickTrainerSettings() {
		navigateToClientRoute(settingsButton, "settings");
	}

	@StepName("Verify Trainer Settings Page is Loaded")
	public boolean isTrainerSettingsPageLoaded() {
		return waitUtils.waitForUrlContains("settings", 2)
				|| !driver.findElements(By.xpath("//h1[contains(.,'Settings')] | //header//h1")).isEmpty();
	}

	/**
	 * @deprecated OfflineEnrollmentSettings.jsx was removed from the Client Portal Settings UI in Stage 3.
	 */
	@Deprecated
	@StepName("Switch to Offline Enrollment Tab (Deprecated - Removed in UI)")
	public void clickOfflineEnrollmentTab() {
		// No-op safe guard if called by legacy tests; Trainer Settings now only exposes Account, Notifications, Security
	}

	@StepName("Switch to Account Tab")
	public void clickAccountTab() {
		waitUtils.scrollIntoView(accountTab);
		waitUtils.waitForClickable(accountTab);
		accountTab.click();
	}

	@StepName("Switch to Notifications Tab")
	public void clickNotificationsTab() {
		waitUtils.scrollIntoView(notificationsTab);
		waitUtils.waitForClickable(notificationsTab);
		notificationsTab.click();
	}

	@StepName("Switch to Security Tab")
	public void clickSecurityTab() {
		waitUtils.scrollIntoView(securityTab);
		waitUtils.waitForClickable(securityTab);
		securityTab.click();
	}

	@StepName("Check if Settings Tab Is Visible: {0}")
	public boolean isTabVisible(String tabLabel) {
		By tabBy = By.xpath("//nav//button[normalize-space()='" + tabLabel + "'] | //button[normalize-space()='" + tabLabel + "']");
		return driver.findElements(tabBy).stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Check if Notification Preference Switches Are Visible")
	public boolean areNotificationSwitchesVisible() {
		return !driver.findElements(By.xpath("//main//*[@role='switch' or @type='checkbox']")).isEmpty()
				|| !driver.findElements(By.xpath("//main//*[contains(normalize-space(),'Training Assigned') or contains(normalize-space(),'Reports & Analytics')]")).isEmpty();
	}

	@StepName("Save Account Settings with Toast Verification")
	public ToastResponse saveAccountSettings() {
		clickAccountTab();
		By saveBtnBy = By.xpath("//main//button[contains(normalize-space(),'Save Changes')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.scrollIntoView(saveBtn);
		waitUtils.waitForClickable(saveBtn);
		try {
			saveBtn.click();
		} catch (Exception e) {
			clickUsingJS(saveBtn);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}