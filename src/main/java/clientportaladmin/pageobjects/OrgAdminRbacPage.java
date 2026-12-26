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
 * Page Object for Client Portal Org Super Admin RBAC Console (/org-admin/roles-access)
 * supporting Role Creation, Clone, Permission Matrix Edit/Save, Archive/Restore, and User Role Assignments.
 */
public class OrgAdminRbacPage extends AbstractComponent {

	public OrgAdminRbacPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[contains(normalize-space(),'Roles')]] | //button[.//span[contains(normalize-space(),'Roles')]]")
	private WebElement rolesAccessNavButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Roles') or contains(normalize-space(),'Access')]")
	private WebElement pageHeaderTitle;

	@StepName("Click Roles & Access in Org Admin Sidebar")
	public void clickRolesAccess() {
		navigateToClientRoute(rolesAccessNavButton, "roles-access");
	}

	@StepName("Verify Org Admin Roles & Access Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("roles-access", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Org Admin RBAC Tab: {0}")
	public void switchTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Get Visible RBAC Tabs Count")
	public int getVisibleTabsCount() {
		List<WebElement> tabs = driver.findElements(By.xpath("//button[@role='tab']"));
		return (int) tabs.stream().filter(WebElement::isDisplayed).count();
	}

	@StepName("Create Org Role: {0}")
	public ToastResponse createRole(String roleName) {
		switchTab("Roles");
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

	@StepName("Check Org Role Present: {0}")
	public boolean isRolePresent(String roleName) {
		String safe = roleName.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Attempt Duplicate Org Role Creation: {0}")
	public ToastResponse attemptDuplicateRole(String existingRoleName) {
		switchTab("Roles");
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

	@StepName("Archive Org Role: {0}")
	public ToastResponse archiveRole(String roleName) {
		switchTab("Roles");
		String safe = roleName.replace("'", "");
		By roleLink = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(normalize-space(),'Edit') or contains(normalize-space(),'Open')] | //button[contains(normalize-space(),'" + safe + "')]");
		if (!driver.findElements(roleLink).isEmpty()) {
			clickUsingJS(driver.findElements(roleLink).get(0));
		}
		WebElement archiveBtn = waitUtils.waitForVisibility(By.xpath("//button[contains(normalize-space(),'Archive') or contains(@aria-label,'Archive')]"));
		clickUsingJS(archiveBtn);
		List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Archive') or contains(normalize-space(),'Confirm')]"));
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Org Role Permissions and Save: {0}")
	public ToastResponse editRoleToggleFirstPermission(String roleName) {
		switchTab("Roles");
		String safe = roleName.replace("'", "");
		By roleBtn = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(normalize-space(),'Edit') or contains(normalize-space(),'Open')] | //button[contains(normalize-space(),'" + safe + "')]");
		if (!driver.findElements(roleBtn).isEmpty()) {
			clickUsingJS(driver.findElements(roleBtn).get(0));
		}
		List<WebElement> checkboxes = driver.findElements(By.xpath("//main//*[@role='checkbox' or @type='checkbox'] | //div[@role='dialog']//*[@role='checkbox' or @type='checkbox']"));
		if (!checkboxes.isEmpty()) {
			clickUsingJS(checkboxes.get(0));
		}
		List<WebElement> saveBtns = driver.findElements(By.xpath("//button[@type='submit' or contains(normalize-space(),'Save Changes') or normalize-space()='Save']"));
		if (!saveBtns.isEmpty()) {
			clickUsingJS(saveBtns.get(0));
			ToastResponse toast = toastUtils.captureToast();
			toastUtils.waitForToastToDisappear();
			return toast;
		}
		return null;
	}
}
