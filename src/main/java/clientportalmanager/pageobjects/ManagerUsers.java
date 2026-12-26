package clientportalmanager.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import clientportaladmin.pojo.ClientUserData;
import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class ManagerUsers extends AbstractComponent {

	public ManagerUsers(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//button[.//span[normalize-space()='Users'] or .//span[normalize-space()='Employees']]")
	private WebElement usersButton;

	@FindBy(xpath = "//h1[contains(.,'Users') or contains(.,'Employees')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//main//button[(contains(.,'Users') and not(contains(.,'Contractor')) and not(contains(.,'Partner'))) or contains(.,'Internal') or contains(.,'MCL') or contains(.,'JIL')]")
	private WebElement internalUsersTab;

	@FindBy(xpath = "//main//button[contains(.,'Contractor') or contains(.,'Partner')]")
	private WebElement contractorUsersTab;

	@FindBy(xpath = "//input[contains(translate(@placeholder,'SEARCH','search'),'search') or contains(@placeholder,'user') or contains(@placeholder,'contractor') or @type='search']")
	private WebElement searchInput;

	@FindBy(xpath = "//main//button[contains(normalize-space(),'Add User')]")
	private WebElement addUserButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> userRows;

	@FindBy(xpath = "//button[contains(normalize-space(),'Export')]")
	private WebElement exportButton;

	// Add User Modal Elements
	@FindBy(xpath = "//div[@role='dialog']//input[contains(@placeholder,'Rahul Sharma') or preceding-sibling::label[contains(.,'Full Name')]]")
	private WebElement fullNameInput;

	@FindBy(xpath = "//div[@role='dialog']//input[contains(@placeholder,'EMP-01') or preceding-sibling::label[contains(.,'User ID')]]")
	private WebElement employeeIdInput;

	@FindBy(xpath = "//div[@role='dialog']//input[@type='email' or contains(@placeholder,'acme.com')]")
	private WebElement emailInput;

	@FindBy(xpath = "//div[contains(@class,'fixed') or @role='dialog']//button[normalize-space()='Add User']")
	private WebElement saveUserButton;

	@FindBy(xpath = "//*[@role='dialog']//button[contains(@class,'rounded-full')][1]")
	private WebElement modalInternalChip;

	@FindBy(xpath = "//*[@role='dialog']//button[contains(@class,'rounded-full')][2] | //*[@role='dialog']//button[contains(.,'Contractor') or contains(.,'Partner')]")
	private WebElement modalContractorChip;

	@FindBy(xpath = "//table//tbody//tr[1]//button[.//svg or @aria-haspopup='menu']")
	private WebElement firstRowActionMenu;

	@FindBy(xpath = "//div[@role='menuitem' and contains(.,'Edit')]")
	private WebElement editActionMenuItem;

	@StepName("Click Manager Users")
	public void clickManagerUsers() {
		try {
			WebElement btn = driver.findElement(By.xpath("//aside//button[.//span[normalize-space()='Users'] or .//span[normalize-space()='Employees']] | //button[.//span[normalize-space()='Users'] or .//span[normalize-space()='Employees']]"));
			waitUtils.scrollIntoView(btn);
			waitUtils.clickUsingJS(btn);
		} catch (Exception e) {
			navigateToClientRoute(usersButton, "employees");
		}
		waitUtils.waitForUrlContains("employees", 5);
	}

	@StepName("Verify Manager Users Page is Loaded")
	public boolean isManagerUsersPageLoaded() {
		return waitUtils.waitForUrlContains("employees", 2)
				|| !driver.findElements(By.xpath("//h1[contains(.,'Users') or contains(.,'Employees')] | //header//h1")).isEmpty();
	}

	@StepName("Switch to Internal Users Tab")
	public void clickInternalUsersTab() {
		By tabBy = By.xpath("//main//button[(contains(.,'Users') and not(contains(.,'Contractor')) and not(contains(.,'Partner'))) or contains(.,'Internal') or contains(.,'MCL') or contains(.,'JIL')]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				List<WebElement> tabs = driver.findElements(tabBy);
				if (!tabs.isEmpty()) {
					waitUtils.scrollIntoView(tabs.get(0));
					waitUtils.clickUsingJS(tabs.get(0));
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
	}

	@StepName("Switch to Contractor Users Tab")
	public void clickContractorUsersTab() {
		By tabBy = By.xpath("//main//button[contains(.,'Contractor') or contains(.,'Partner')]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				List<WebElement> tabs = driver.findElements(tabBy);
				if (!tabs.isEmpty()) {
					waitUtils.scrollIntoView(tabs.get(0));
					waitUtils.clickUsingJS(tabs.get(0));
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
	}

	@StepName("Search Users")
	public void searchUsers(String query) {
		By searchBy = By.xpath("//input[contains(translate(@placeholder,'SEARCH','search'),'search') or contains(@placeholder,'user') or contains(@placeholder,'contractor') or @type='search']");
		WebElement input = waitUtils.waitForVisibility(searchBy);
		clearAndType(input, query);
		waitForTableSearchSettle(query);
	}

	@StepName("Clear Search")
	public void clearSearch() {
		searchUsers("");
	}

	@StepName("Get User Rows Count")
	public int getUserRowsCount() {
		return driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]")).size();
	}

	@StepName("Open Add User Modal")
	public void clickAddUser() {
		By addBtnBy = By.xpath("//main//button[contains(normalize-space(),'Add User') or normalize-space()='Add' or contains(@aria-label,'Add')]");
		WebElement btn = waitUtils.waitForVisibility(addBtnBy);
		waitUtils.scrollIntoView(btn);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		if (driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty()) {
			try {
				clickUsingJS(btn);
			} catch (Exception ignored) {
			}
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 8);
	}

	private ToastResponse fillAndSubmitAddUserModal(ClientUserData user, boolean contractor) {
		clickAddUser();
		try {
			By chipBy = contractor
					? By.xpath("//*[@role='dialog']//button[contains(@class,'rounded-full')][2] | //*[@role='dialog']//button[contains(.,'Contractor') or contains(.,'Partner')]")
					: By.xpath("//*[@role='dialog']//button[contains(@class,'rounded-full')][1]");
			WebElement chip = driver.findElement(chipBy);
			waitUtils.waitForClickable(chip);
			chip.click();
		} catch (Exception ignored) {
		}

		By nameBy = By.xpath("//div[@role='dialog']//input[contains(@placeholder,'Rahul Sharma') or preceding-sibling::label[contains(.,'Full Name')]]");
		WebElement nameInput = waitUtils.waitForVisibility(nameBy);
		clearAndType(nameInput, user.getFullName());

		if (user.getEmployeeId() != null && !user.getEmployeeId().isEmpty()) {
			By empIdBy = By.xpath("//div[@role='dialog']//input[contains(@placeholder,'EMP-01') or preceding-sibling::label[contains(.,'User ID')]]");
			List<WebElement> empIdInputs = driver.findElements(empIdBy);
			if (!empIdInputs.isEmpty()) {
				clearAndType(empIdInputs.get(0), user.getEmployeeId());
			}
		}

		if (contractor) {
			selectFirstComboboxOptionIfUnset("contractor");
			selectFirstComboboxOptionIfUnset("partner");
		}
		selectFirstComboboxOptionIfUnset("department");
		selectFirstComboboxOptionIfUnset("designation");

		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			By emailBy = By.xpath("//div[@role='dialog']//input[@type='email' or contains(@placeholder,'acme.com')]");
			List<WebElement> emailInputs = driver.findElements(emailBy);
			if (!emailInputs.isEmpty()) {
				clearAndType(emailInputs.get(0), user.getEmail());
			}
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Add User' or normalize-space()='Add' or normalize-space()='Save' or @type='submit']");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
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

	@StepName("Manager Create Internal User")
	public ToastResponse createInternalUser(ClientUserData user) {
		clickInternalUsersTab();
		return fillAndSubmitAddUserModal(user, false);
	}

	@StepName("Manager Create Contractor User")
	public ToastResponse createContractorUser(ClientUserData user) {
		clickContractorUsersTab();
		return fillAndSubmitAddUserModal(user, true);
	}

	@StepName("Manager Edit User Details")
	public ToastResponse editUser(String currentName, String updatedName) {
		searchUsers(currentName);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(.,'Edit')]"));

		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		By nameInputBy = By.xpath("//div[@role='dialog']//input[contains(@placeholder,'Rahul Sharma') or preceding-sibling::label[contains(.,'Full Name')]]");
		WebElement nameInput = waitUtils.waitForVisibility(nameInputBy);
		clearAndType(nameInput, updatedName);

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Save Changes') or contains(.,'Update') or contains(.,'Save')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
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

	@StepName("Manager Toggle User Status (Deactivate / Reactivate)")
	public ToastResponse toggleUserStatus(String searchName) {
		searchUsers(searchName);
		By statusMenuItemBy = By.xpath("//div[@role='menuitem' and (contains(.,'Deactivate') or contains(.,'Reactivate'))]");
		By actionMenuBy = By.xpath("(//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])])[1]//button[@aria-haspopup='menu' or .//*[local-name()='svg' and (contains(@class,'ellipsis') or contains(@class,'more'))]]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement actionMenu = waitUtils.waitForVisibility(actionMenuBy);
				waitUtils.scrollIntoView(actionMenu);
				waitUtils.waitForClickable(actionMenu);
				if (attempt == 0) {
					actionMenu.click();
				} else {
					new org.openqa.selenium.interactions.Actions(driver).moveToElement(actionMenu).click().perform();
				}
				waitUtils.waitUntil(d -> {
					List<WebElement> items = d.findElements(statusMenuItemBy);
					return !items.isEmpty() && items.get(0).isDisplayed();
				}, 2);
				break;
			} catch (Exception ignored) {
			}
		}
		WebElement item = waitUtils.waitForVisibility(statusMenuItemBy);
		String clickedLabel = item.getText() == null ? "" : item.getText().trim().toLowerCase();
		waitUtils.waitForClickable(item);
		try {
			item.click();
		} catch (Exception e) {
			clickUsingJS(item);
		}

		// Only Deactivate opens a confirmation modal; Reactivate triggers immediately.
		if (clickedLabel.contains("deactivate")) {
			By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Deactivate') or contains(.,'Confirm') or contains(.,'Yes')]");
			try {
				waitUtils.waitUntil(d -> !d.findElements(confirmBtnBy).isEmpty(), 3);
			} catch (Exception ignored) {
			}
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty()) {
				try {
					confirmBtns.get(0).click();
				} catch (Exception e) {
					clickUsingJS(confirmBtns.get(0));
				}
			}
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Manager View User Details via Row Menu: {0}")
	public boolean viewUser(String searchName) {
		searchUsers(searchName);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(.,'View')]"));
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		boolean visible = !driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty();
		closeDialogIfOpen();
		return visible;
	}

	@StepName("Manager Open Training Record via Row Menu: {0}")
	public boolean openTrainingRecord(String searchName) {
		searchUsers(searchName);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]"));
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'] | //main//h1 | //*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]"));
		boolean opened = !driver.findElements(By.xpath("//div[@role='dialog'] | //*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]")).isEmpty();
		closeDialogIfOpen();
		return opened;
	}

	@StepName("Manager Attempt Duplicate Employee Creation: {0}")
	public ToastResponse attemptDuplicateInternalUser(ClientUserData user) {
		clickInternalUsersTab();
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//main//button[contains(normalize-space(),'Add User')]")));
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		List<WebElement> chips = driver.findElements(By.xpath("//*[@role='dialog']//button[contains(@class,'rounded-full')][1]"));
		if (!chips.isEmpty()) clickUsingJS(chips.get(0));
		clearAndType(fullNameInput, user.getFullName());
		if (user.getEmployeeId() != null && !user.getEmployeeId().isEmpty()) {
			clearAndType(employeeIdInput, user.getEmployeeId());
		}
		selectFirstComboboxOptionIfUnset("department");
		selectFirstComboboxOptionIfUnset("designation");
		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			clearAndType(emailInput, user.getEmail());
		}
		waitUtils.waitForClickable(saveUserButton);
		clickUsingJS(saveUserButton);
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}

	@StepName("Manager Delete User: {0}")
	public ToastResponse deleteUser(String searchName) {
		searchUsers(searchName);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and (contains(.,'Delete') or contains(.,'Remove'))]"));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}