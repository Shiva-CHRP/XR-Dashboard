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
 * Page Object for Super Admin Organization RBAC Console (/super-admin/organizations/:id/manage/rbac)
 * supporting Roles CRUD, Permission Matrix updates, Assignments, Org Super Admin toggles, and Audit logs.
 */
public class OrganizationRbac extends AbstractComponent {

	public OrganizationRbac(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1[contains(normalize-space(),'Roles') or contains(normalize-space(),'Access') or contains(normalize-space(),'RBAC')]")
	private WebElement pageTitle;

	@StepName("Verify Organization RBAC Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/manage/rbac", 8)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Organization RBAC Tab: {0}")
	public void selectRbacTab(String tabLabel) {
		String key = tabLabel.trim().toLowerCase();
		By idTabBy = By.id("rbac-tab-" + key);
		List<WebElement> byId = driver.findElements(idTabBy);
		if (!byId.isEmpty()) {
			waitUtils.scrollIntoView(byId.get(0));
			waitUtils.waitForClickable(byId.get(0));
			clickUsingJS(byId.get(0));
			return;
		}
		By lowerTabBy = By.xpath(
				"//button[@role='tab' and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + key.replace("'", "") + "')]");
		List<WebElement> matches = driver.findElements(lowerTabBy);
		if (!matches.isEmpty()) {
			waitUtils.scrollIntoView(matches.get(0));
			clickUsingJS(matches.get(0));
			return;
		}
		selectTabByLabel(tabLabel);
	}

	@StepName("Get Visible RBAC PillTabs Count")
	public int getRbacTabsCount() {
		List<WebElement> tabs = driver.findElements(By.xpath("//button[@role='tab']"));
		return (int) tabs.stream().filter(WebElement::isDisplayed).count();
	}

	@StepName("Create Custom Organization Role: {0}")
	public ToastResponse createRole(String roleName) {
		selectRbacTab("Roles");
		clickActionButton("Create", "Create");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, roleName);
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Attempt Duplicate Organization Role Creation: {0}")
	public ToastResponse attemptDuplicateRole(String existingRoleName) {
		selectRbacTab("Roles");
		clickActionButton("Create", "Create");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, existingRoleName);
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}

	@StepName("Archive Organization Role: {0}")
	public ToastResponse archiveRole(String roleName) {
		selectRbacTab("Roles");
		String safe = roleName.replace("'", "");
		By roleCardBtn = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(normalize-space(),'Edit') or contains(normalize-space(),'" + safe + "')]");
		if (!driver.findElements(roleCardBtn).isEmpty()) {
			clickUsingJS(driver.findElements(roleCardBtn).get(0));
		}
		By archiveBtnBy = By.xpath("//button[contains(normalize-space(),'Archive') or contains(@aria-label,'Archive')]");
		if (!driver.findElements(archiveBtnBy).isEmpty()) {
			clickUsingJS(driver.findElements(archiveBtnBy).get(0));
			List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Archive') or contains(normalize-space(),'Confirm')]"));
			if (!confirmBtns.isEmpty()) {
				clickUsingJS(confirmBtns.get(0));
			}
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
