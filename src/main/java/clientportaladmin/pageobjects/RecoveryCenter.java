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

public class RecoveryCenter extends AbstractComponent {

	public RecoveryCenter(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Recovery Centre' or normalize-space()='Recovery Center']] | //button[.//span[normalize-space()='Recovery Centre' or normalize-space()='Recovery Center']]")
	private WebElement recoveryCenterNavButton;

	@FindBy(xpath = "//h1[contains(.,'Recovery') or contains(.,'Recycle')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr")
	private java.util.List<WebElement> recoveryRows;

	@StepName("Click Recovery Center from Sidebar")
	public void clickRecoveryCenter() {
		navigateToClientRoute(recoveryCenterNavButton, "recovery");
	}

	@StepName("Verify Recovery Center Page is Loaded")
	public boolean isRecoveryCenterLoaded() {
		return waitUtils.waitForUrlContains("recovery") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Search Deleted Records")
	public void searchDeletedRecords(String query) {
		clearAndType(searchInput, query);
		waitForTableSearchSettle(query);
	}

	@StepName("Get Deleted Rows Count")
	public int getDeletedRowsCount() {
		return recoveryRows.size();
	}

	@StepName("Restore Soft-Deleted Record: {0}")
	public ToastResponse restoreRecord(String entityName) {
		searchDeletedRecords(entityName);
		String safe = entityName.replace("'", "");
		By restoreBtnBy = By.xpath("//div[.//h2[contains(normalize-space(),'" + safe + "')] or .//h3[contains(normalize-space(),'" + safe + "')]][.//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore')]][1]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore')] | //tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore')]");
		clickUsingJS(waitUtils.waitForVisibility(restoreBtnBy));
		List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore') or contains(normalize-space(),'Confirm')]"));
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Permanently Purge Record: {0}")
	public ToastResponse purgeRecordForever(String entityName) {
		searchDeletedRecords(entityName);
		String safe = entityName.replace("'", "");
		By purgeBtnBy = By.xpath("//div[.//h2[contains(normalize-space(),'" + safe + "')] or .//h3[contains(normalize-space(),'" + safe + "')]][.//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever')]][1]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever')] | //tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever') or contains(normalize-space(),'Purge')]");
		clickUsingJS(waitUtils.waitForVisibility(purgeBtnBy));
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		List<WebElement> confirmInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		if (!confirmInputs.isEmpty() && confirmInputs.get(0).isDisplayed()) {
			clearAndType(confirmInputs.get(0), "DELETE");
		}
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete') or contains(normalize-space(),'Purge') or contains(normalize-space(),'Confirm')]"));
		waitUtils.waitForClickable(confirmBtn);
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Best-Effort Permanent Purge if Present in Recovery Centre: {0}")
	public void tryPurgeIfPresent(String entityName) {
		try {
			clickRecoveryCenter();
			searchDeletedRecords(entityName);
			String safe = entityName.replace("'", "");
			By purgeBtnBy = By.xpath("//div[.//h2[contains(normalize-space(),'" + safe + "')] or .//h3[contains(normalize-space(),'" + safe + "')]][.//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever')]][1]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever')] | //tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever') or contains(normalize-space(),'Purge')]");
			if (!driver.findElements(purgeBtnBy).isEmpty()) {
				purgeRecordForever(entityName);
			}
		} catch (Exception ignored) {
			closeDialogIfOpen();
		}
	}
}
