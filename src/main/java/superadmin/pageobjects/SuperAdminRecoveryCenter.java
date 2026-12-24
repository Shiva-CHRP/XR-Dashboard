package superadmin.pageobjects;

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
 * Page Object for Super Admin Recovery Centre (/super-admin/recovery)
 * supporting search/filter, Restore, Permanent Purge (Delete forever), and Retention configuration.
 */
public class SuperAdminRecoveryCenter extends AbstractComponent {

	public SuperAdminRecoveryCenter(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/recovery']")
	private WebElement recoveryNavLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Recovery')]")
	private WebElement pageTitle;

	@StepName("Click Recovery Centre in Super Admin Sidebar")
	public void clickRecoveryCenter() {
		waitUtils.waitForClickable(recoveryNavLink);
		try {
			recoveryNavLink.click();
		} catch (Exception e) {
			clickUsingJS(recoveryNavLink);
		}
		waitUtils.waitForUrlContains("/super-admin/recovery", 8);
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify Recovery Centre Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/super-admin/recovery", 5)
				&& !driver.findElements(By.xpath("//h1[contains(normalize-space(),'Recovery')]")).isEmpty();
	}

	@StepName("Switch Recovery Centre Tab: {0}")
	public void selectTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Search Deleted Record in Recovery Centre: {0}")
	public void searchRecords(String query) {
		List<WebElement> inputs = driver.findElements(By.xpath("//input[@type='search' or contains(@placeholder,'Search') or contains(@placeholder,'search')]"));
		if (!inputs.isEmpty()) {
			clearAndType(inputs.get(0), query);
		}
	}

	@StepName("Restore Record from Recovery Centre: {0}")
	public ToastResponse restoreRecord(String entityName) {
		searchRecords(entityName);
		String safe = entityName.replace("'", "");
		By restoreBtnBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-label='Restore' or contains(normalize-space(),'Restore')]");
		WebElement restoreBtn = waitUtils.waitForVisibility(restoreBtnBy);
		clickUsingJS(restoreBtn);
		List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Restore') or contains(normalize-space(),'Confirm')]"));
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		return toastUtils.captureToast();
	}

	@StepName("Permanently Purge Record from Recovery Centre: {0}")
	public ToastResponse purgeRecordForever(String entityName) {
		searchRecords(entityName);
		String safe = entityName.replace("'", "");
		By purgeBtnBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-label='Delete forever' or contains(normalize-space(),'Delete forever') or contains(normalize-space(),'Purge')]");
		WebElement purgeBtn = waitUtils.waitForVisibility(purgeBtnBy);
		clickUsingJS(purgeBtn);
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Purge') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		return toastUtils.captureToast();
	}

	@StepName("Best-Effort Purge Record from Super Admin Recovery Centre: {0}")
	public void tryPurgeIfPresent(String entityName) {
		try {
			clickRecoveryCenter();
			searchRecords(entityName);
			String safe = entityName.replace("'", "");
			By purgeBtnBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-label='Delete forever' or contains(normalize-space(),'Delete forever') or contains(normalize-space(),'Purge')]");
			if (!driver.findElements(purgeBtnBy).isEmpty()) {
				purgeRecordForever(entityName);
				toastUtils.waitForToastToDisappear();
			}
		} catch (Exception ignored) {
			closeDialogIfOpen();
		}
	}
}
