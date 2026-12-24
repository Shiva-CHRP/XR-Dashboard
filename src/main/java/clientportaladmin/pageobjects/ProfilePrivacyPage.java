package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

/**
 * Page Object for Unified Client Portal Profile and Privacy Page (all-roles /profile and /privacy routes)
 * covering profile details update, avatar photo upload, notifications, and privacy consent toggles.
 */
public class ProfilePrivacyPage extends AbstractComponent {

	public ProfilePrivacyPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//*[@data-testid='account-profile'] | //button[contains(@aria-label,'Profile')]")
	private WebElement accountProfileButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Profile') or contains(normalize-space(),'profile')]")
	private WebElement pageHeaderTitle;

	@StepName("Open Unified Profile via AccountPill")
	public void openProfileViaAccountPill() {
		openAccountPopover();
		By profBy = By.xpath("//*[@data-testid='account-profile'] | //button[contains(@aria-label,'Profile') or contains(@title,'Profile')]");
		WebElement btn = waitUtils.waitForVisibility(profBy);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		waitUtils.waitForUrlContains("profile", 8);
	}

	@StepName("Verify Unified Profile Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("profile", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Profile Tab: {0}")
	public void switchProfileTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Get Visible Profile Tabs Count")
	public int getProfileTabsCount() {
		List<WebElement> tabs = driver.findElements(By.xpath("//button[@role='tab']"));
		return (int) tabs.stream().filter(WebElement::isDisplayed).count();
	}

	@StepName("Update Full Name on Profile Details Tab and Save: {0}")
	public ToastResponse updateFullNameAndSave(String fullName) {
		switchProfileTab("Profile");
		List<WebElement> inputs = driver.findElements(By.xpath("//main//input[@type='text' or not(@type)]"));
		if (!inputs.isEmpty()) {
			clearAndType(inputs.get(0), fullName);
		}
		List<WebElement> saveBtns = driver.findElements(By.xpath("//main//button[@type='submit' or normalize-space()='Save']"));
		if (!saveBtns.isEmpty()) {
			clickUsingJS(saveBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Upload Avatar Photo in Profile Page: {0}")
	public ToastResponse uploadAvatar(String imageAbsolutePath) {
		switchProfileTab("Profile");
		List<WebElement> fileInputs = driver.findElements(By.xpath("//input[@type='file']"));
		if (!fileInputs.isEmpty()) {
			fileInputs.get(0).sendKeys(imageAbsolutePath);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Toggle Privacy Consent and Save")
	public ToastResponse toggleFirstPrivacyConsentAndSave() {
		switchProfileTab("Privacy");
		List<WebElement> switches = driver.findElements(By.xpath("//main//*[@role='switch' or @type='checkbox']"));
		if (!switches.isEmpty()) {
			clickUsingJS(switches.get(0));
		}
		List<WebElement> saveBtns = driver.findElements(By.xpath("//main//button[contains(normalize-space(),'Save')]"));
		if (!saveBtns.isEmpty()) {
			clickUsingJS(saveBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
