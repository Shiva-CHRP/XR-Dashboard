package clientportalmanager.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class ManagerRecoveryCenter extends AbstractComponent {

	public ManagerRecoveryCenter(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//button[.//span[normalize-space()='Recovery Centre' or normalize-space()='Recovery Center']]")
	private WebElement recoveryCenterButton;

	@FindBy(xpath = "//h1[contains(.,'Recovery Centre') or contains(.,'Recovery Center')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//div[contains(@class,'portal-card') or contains(@class,'card')] | //table//tbody//tr")
	private List<WebElement> recoveryItems;

	@StepName("Click Manager Recovery Center")
	public void clickManagerRecoveryCenter() {
		navigateToClientRoute(recoveryCenterButton, "recovery");
	}

	@StepName("Verify Manager Recovery Center Page is Loaded")
	public boolean isManagerRecoveryCenterPageLoaded() {
		waitUtils.waitForVisibility(pageHeaderTitle);
		return pageHeaderTitle.isDisplayed();
	}

	@StepName("Search Recovery Items")
	public void searchRecoveryItems(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get Recovery Items Count")
	public int getRecoveryItemsCount() {
		return recoveryItems.size();
	}

	@StepName("Check if Recovery Record Is Visible: {0}")
	public boolean isRecordVisible(String entityName) {
		searchRecoveryItems(entityName);
		String safe = entityName.replace("'", "");
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath(
					"//main//*[contains(normalize-space(),'" + safe + "')]")).isEmpty(), 8);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Manager Restore Deleted Item: {0}")
	public ToastResponse restoreRecord(String entityName) {
		searchRecoveryItems(entityName);
		String safe = entityName.replace("'", "");
		By restoreBtnBy = By.xpath(
				"//div[contains(@class,'rounded') and .//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore') or contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore')]");
		WebElement restoreBtn = waitUtils.waitForVisibility(restoreBtnBy);
		waitUtils.scrollIntoView(restoreBtn);
		clickUsingJS(restoreBtn);
		By confirmBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'restore') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm')]");
		List<WebElement> confirmBtns = driver.findElements(confirmBy);
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Manager Permanently Delete Item from Recovery Center: {0}")
	public ToastResponse deleteForeverRecord(String entityName) {
		searchRecoveryItems(entityName);
		String safe = entityName.replace("'", "");
		By delForeverBtnBy = By.xpath(
				"//div[contains(@class,'rounded') and .//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever')]");
		List<WebElement> btns = driver.findElements(delForeverBtnBy);
		if (btns.isEmpty()) {
			return null;
		}
		waitUtils.scrollIntoView(btns.get(0));
		clickUsingJS(btns.get(0));
		WebElement confirmInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		clearAndType(confirmInput, "DELETE");
		By confirmDelBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete forever') and not(@disabled)]");
		clickUsingJS(waitUtils.waitForVisibility(confirmDelBy));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
