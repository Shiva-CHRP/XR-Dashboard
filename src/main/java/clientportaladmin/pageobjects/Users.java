package clientportaladmin.pageobjects;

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

public class Users extends AbstractComponent {

	public Users(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Users'] or .//span[normalize-space()='Employees']] | //button[.//span[normalize-space()='Users'] or .//span[normalize-space()='Employees']]")
	private WebElement usersNavButton;

	@FindBy(xpath = "//h1[normalize-space()='Users'] | //header//h1[contains(.,'Users')]")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//main//button[(contains(.,'Users') and not(contains(.,'Contractor')) and not(contains(.,'Partner'))) or contains(.,'Internal') or contains(.,'MCL') or contains(.,'JIL')]")
	private WebElement internalUsersTab;

	@FindBy(xpath = "//main//button[contains(.,'Contractor') or contains(.,'Partner')]")
	private WebElement contractorUsersTab;

	@FindBy(xpath = "//input[contains(translate(@placeholder,'SEARCH','search'),'search') or contains(@placeholder,'user') or contains(@placeholder,'contractor') or @type='search']")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(@aria-label,'Add') or contains(normalize-space(),'Add User') or normalize-space()='Add']")
	private WebElement addUserButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Import CSV') or contains(@aria-label,'Import')]")
	private WebElement importCsvButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Export')]")
	private WebElement exportButton;

	// Add User Modal Locators
	@FindBy(xpath = "//div[@role='dialog']//input[contains(@placeholder,'Rahul Sharma') or preceding-sibling::label[contains(.,'Full Name')]]")
	private WebElement fullNameInput;

	@FindBy(xpath = "//div[@role='dialog']//input[contains(@placeholder,'EMP-01') or preceding-sibling::label[contains(.,'User ID')]]")
	private WebElement employeeIdInput;

	@FindBy(xpath = "//div[@role='dialog']//input[@type='email' or contains(@placeholder,'acme.com')]")
	private WebElement emailInput;

	@FindBy(xpath = "//div[@role='dialog']//input[contains(@placeholder,'9800') or contains(@placeholder,'9876') or preceding-sibling::label[contains(.,'Phone')]]")
	private WebElement phoneInput;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(normalize-space(),'Add User') or normalize-space()='Add' or normalize-space()='Save' or contains(@aria-label,'Add')]")
	private WebElement saveUserButton;

	@FindBy(xpath = "//div[contains(@class,'fixed') or @role='dialog']//button[normalize-space()='Cancel'] | //button[normalize-space()='Cancel']")
	private WebElement cancelModalButton;

	@FindBy(xpath = "//*[@role='dialog']//button[contains(@class,'rounded-full')][1]")
	private WebElement modalInternalChip;

	@FindBy(xpath = "//*[@role='dialog']//button[contains(@class,'rounded-full')][2] | //*[@role='dialog']//button[contains(.,'Contractor') or contains(.,'Partner')]")
	private WebElement modalContractorChip;

	// View Details Modal Locators
	@FindBy(xpath = "//*[@role='dialog']//*[normalize-space()='User Details']")
	private WebElement userDetailsModalTitle;

	@FindBy(xpath = "//*[@role='dialog']//button[.//svg or @aria-label='Close' or contains(@class,'close')]")
	private WebElement closeDetailsModalButton;

	// Table First Row Actions
	@FindBy(xpath = "//table//tbody//tr[1]//button[.//svg or @aria-haspopup='menu']")
	private WebElement firstRowActionMenu;

	@FindBy(xpath = "//div[@role='menuitem' and contains(.,'View')]")
	private WebElement viewActionMenuItem;

	@FindBy(xpath = "//div[@role='menuitem' and contains(.,'Edit')]")
	private WebElement editActionMenuItem;

	@StepName("Click Users / Employees from Sidebar")
	public void clickUsers() {
		navigateToClientRoute(usersNavButton, "employees");
	}

	@StepName("Click Employees (Backward Compatibility)")
	public void clickEmployees() {
		clickUsers();
	}

	@StepName("Verify Users Page is Loaded")
	public boolean isUsersPageLoaded() {
		return waitUtils.waitForUrlContains("employees", 2)
				|| waitUtils.waitForUrlContains("users", 2)
				|| waitUtils.waitForUrlContains("contractor", 2)
				|| waitUtils.waitForUrlContains("partner", 2)
				|| !driver.findElements(By.xpath("//h1[contains(.,'User') or contains(.,'Employee') or contains(.,'Contractor') or contains(.,'Partner')] | //header//h1 | //h2[contains(.,'User') or contains(.,'Employee') or contains(.,'Contractor')]")).isEmpty();
	}

	@StepName("Verify Users Page is Loaded (Alias)")
	public boolean isUsersLoaded() {
		return isUsersPageLoaded();
	}

	@StepName("Switch to Internal Users Tab")
	public void switchToInternalUsersTab() {
		List<WebElement> tabs = driver.findElements(By.xpath("//main//button[(contains(.,'Users') and not(contains(.,'Contractor')) and not(contains(.,'Partner'))) or contains(.,'Internal') or contains(.,'MCL') or contains(.,'JIL')]"));
		if (!tabs.isEmpty()) {
			waitUtils.scrollIntoView(tabs.get(0));
			waitUtils.clickUsingJS(tabs.get(0));
		}
	}

	@StepName("Switch to Contractor Users Tab")
	public void switchToContractorUsersTab() {
		List<WebElement> tabs = driver.findElements(By.xpath("//main//button[contains(.,'Contractor') or contains(.,'Partner')]"));
		if (!tabs.isEmpty()) {
			waitUtils.scrollIntoView(tabs.get(0));
			waitUtils.clickUsingJS(tabs.get(0));
		}
	}

	@StepName("Search Users")
	public void searchUsers(String query) {
		By searchBy = By.xpath("//main//input[contains(translate(@placeholder,'SEARCH','search'),'search') or contains(@placeholder,'user') or contains(@placeholder,'contractor') or @type='search']");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				WebElement input = waitUtils.waitForVisibility(searchBy);
				clearAndType(input, query);
				waitForTableSearchSettle(query);
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
	}

	@StepName("Open Add User Modal")
	public void clickAddUser() {
		waitUtils.waitForVisibility(addUserButton);
		waitUtils.scrollIntoView(addUserButton);
		waitUtils.waitForClickable(addUserButton);
		try {
			addUserButton.click();
		} catch (Exception e) {
			clickUsingJS(addUserButton);
		}
		waitUtils.waitForVisibility(fullNameInput);
	}

	@StepName("Close Add User Modal")
	public void closeAddUserModal() {
		try {
			waitUtils.waitForClickable(cancelModalButton);
			cancelModalButton.click();
		} catch (Exception e) {
			clickUsingJS(cancelModalButton);
		}
		try {
			waitUtils.waitUntil(d -> d.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		} catch (Exception ignored) {
		}
	}

	@StepName("Open First Row View Details Modal")
	public void openFirstRowViewDetails() {
		waitUtils.waitForClickable(firstRowActionMenu);
		firstRowActionMenu.click();
		waitUtils.waitForClickable(viewActionMenuItem);
		viewActionMenuItem.click();
	}

	@StepName("Verify User Details Modal is Displayed")
	public boolean isUserDetailsModalDisplayed() {
		waitUtils.waitForVisibility(userDetailsModalTitle);
		return userDetailsModalTitle.isDisplayed();
	}

	@StepName("Close User Details Modal")
	public void closeUserDetailsModal() {
		waitUtils.waitForClickable(closeDetailsModalButton);
		closeDetailsModalButton.click();
	}

	@StepName("Get Table Row Count")
	public int getTableRowCount() {
		return driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]")).size();
	}

	@StepName("Is Empty Table State Displayed")
	public boolean isEmptyTableStateDisplayed() {
		return !driver.findElements(By.xpath("//td[contains(.,'No') or contains(.,'found') or @colSpan or @colspan] | //div[contains(.,'No') and contains(.,'found')]")).isEmpty()
				|| getTableRowCount() == 0;
	}

	@StepName("Clear Users Search")
	public void clearSearch() {
		searchUsers("");
	}

	@StepName("Enter Full Name in Add User Modal")
	public void enterFullName(String name) {
		clearAndType(fullNameInput, name);
	}

	@StepName("Enter Email in Add User Modal")
	public void enterEmail(String email) {
		clearAndType(emailInput, email);
	}

	@StepName("Is Save User Button Enabled")
	public boolean isSaveUserButtonEnabled() {
		try {
			return saveUserButton.isEnabled();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click Save User")
	public void clickSaveUser() {
		waitUtils.waitForVisibility(saveUserButton);
		waitUtils.scrollIntoView(saveUserButton);
		waitUtils.waitForClickable(saveUserButton);
		try {
			saveUserButton.click();
		} catch (Exception e) {
			clickUsingJS(saveUserButton);
		}
	}

	@StepName("Select Internal Employee Chip in Modal")
	public void selectModalInternalEmployee() {
		try {
			WebElement chip = driver.findElement(By.xpath("//*[@role='dialog']//button[contains(@class,'rounded-full')][1]"));
			waitUtils.waitForClickable(chip);
			chip.click();
		} catch (Exception e) {
			try {
				clickUsingJS(modalInternalChip);
			} catch (Exception ignored) {
			}
		}
	}

	@StepName("Select Contractor Employee Chip in Modal")
	public void selectModalContractorEmployee() {
		try {
			WebElement chip = driver.findElement(By.xpath("//*[@role='dialog']//button[contains(@class,'rounded-full')][2] | //*[@role='dialog']//button[contains(.,'Contractor') or contains(.,'Partner')]"));
			waitUtils.waitForClickable(chip);
			chip.click();
		} catch (Exception e) {
			try {
				clickUsingJS(modalContractorChip);
			} catch (Exception ignored) {
			}
		}
	}

	public void selectInternalChip() {
		selectModalInternalEmployee();
	}

	public void selectContractorChip() {
		selectModalContractorEmployee();
	}

	private ToastResponse fillAndSubmitAddUserModal(ClientUserData user, boolean contractor) {
		clickAddUser();
		if (contractor) {
			selectModalContractorEmployee();
		} else {
			selectModalInternalEmployee();
		}

		enterFullName(user.getFullName());

		if (user.getEmployeeId() != null && !user.getEmployeeId().isEmpty()) {
			clearAndType(employeeIdInput, user.getEmployeeId());
		}

		if (contractor) {
			selectFirstComboboxOptionIfUnset("contractor");
			selectFirstComboboxOptionIfUnset("partner");
		}
		selectFirstComboboxOptionIfUnset("department");
		selectFirstComboboxOptionIfUnset("designation");

		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			enterEmail(user.getEmail());
		}

		clickSaveUser();
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Create Internal User")
	public ToastResponse createInternalUser(ClientUserData user) {
		switchToInternalUsersTab();
		return fillAndSubmitAddUserModal(user, false);
	}

	@StepName("Create Contractor User")
	public ToastResponse createContractorUser(ClientUserData user) {
		switchToContractorUsersTab();
		return fillAndSubmitAddUserModal(user, true);
	}

	@StepName("Edit User Details")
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

	@StepName("Toggle User Status (Deactivate / Reactivate)")
	public ToastResponse toggleUserStatus(String searchName) {
		searchUsers(searchName);
		By statusMenuItemBy = By.xpath("//div[@role='menuitem' and (contains(.,'Deactivate') or contains(.,'Reactivate'))]");
		By actionMenuBy = By.xpath("(//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])])[1]//button[@aria-haspopup='menu' or .//*[local-name()='svg' and (contains(@class,'ellipsis') or contains(@class,'more'))]]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				List<WebElement> existingItems = driver.findElements(statusMenuItemBy);
				if (!existingItems.isEmpty() && existingItems.get(0).isDisplayed()) {
					break;
				}
				WebElement actionMenu = waitUtils.waitForVisibility(actionMenuBy);
				waitUtils.scrollIntoView(actionMenu);
				waitUtils.waitForClickable(actionMenu);
				if (attempt == 0) {
					actionMenu.click();
				} else if (attempt == 1) {
					new org.openqa.selenium.interactions.Actions(driver).moveToElement(actionMenu).click().perform();
				} else {
					clickUsingJS(actionMenu);
				}
				waitUtils.waitUntil(d -> {
					List<WebElement> items = d.findElements(statusMenuItemBy);
					return !items.isEmpty() && items.get(0).isDisplayed();
				}, 3);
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

		// Only Deactivate opens a confirmation modal; Reactivate triggers the API immediately.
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

	@StepName("Open 4-Step Mapped CSV User Import Dialog")
	public void openMappedImportDialog() {
		By importTriggerBy = By.xpath("//main//button[normalize-space()='Import' or contains(normalize-space(),'Import CSV') or contains(@aria-label,'Import')]");
		WebElement trigger = waitUtils.waitForVisibility(importTriggerBy);
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(trigger);
		try {
			trigger.click();
		} catch (Exception e) {
			clickUsingJS(trigger);
		}
		if (!waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty()
				|| !d.findElements(By.xpath("//*[@role='menuitem' and (contains(normalize-space(),'mapping') or contains(normalize-space(),'Import CSV'))]")).isEmpty(), 4)) {
			clickUsingJS(trigger);
		}
		List<WebElement> mappedItems = driver.findElements(By.xpath("//*[@role='menuitem' and (contains(normalize-space(),'mapping') or contains(normalize-space(),'Mapped'))]"));
		if (!mappedItems.isEmpty()) {
			clickUsingJS(mappedItems.get(0));
		} else {
			List<WebElement> csvItems = driver.findElements(By.xpath("//*[@role='menuitem' and contains(normalize-space(),'Import')]"));
			if (!csvItems.isEmpty()) {
				clickUsingJS(csvItems.get(0));
			}
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
	}

	@StepName("Select File in Mapped CSV User Import Dialog: {0}")
	public void uploadMappedCsvFile(String absoluteFilePath) {
		By fileInputBy = By.xpath("//div[@role='dialog']//input[@type='file']");
		waitUtils.waitUntil(d -> !d.findElements(fileInputBy).isEmpty(), 6);
		WebElement input = driver.findElements(fileInputBy).get(0);
		input.sendKeys(absoluteFilePath);
	}

	@StepName("Complete 4-Step Mapped CSV User Import: {0}")
	public ToastResponse importMappedCsvUsers(String absoluteFilePath) {
		return importMappedCsvUsers(absoluteFilePath, "Internal");
	}

	@StepName("Complete 4-Step Mapped CSV User Import ({1}): {0}")
	public ToastResponse importMappedCsvUsers(String absoluteFilePath, String employeeType) {
		openMappedImportDialog();
		if (employeeType != null && !employeeType.isBlank()) {
			List<WebElement> typeChips = driver.findElements(By.xpath(
					"//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
							+ employeeType.trim().toLowerCase() + "')]"));
			if (!typeChips.isEmpty()) {
				clickUsingJS(typeChips.get(0));
			}
		}
		uploadMappedCsvFile(absoluteFilePath);
		for (int step = 0; step < 3; step++) {
			By nextBy = By.xpath("//div[@role='dialog']//button[not(@disabled) and (contains(normalize-space(),'Next') or contains(normalize-space(),'Continue') or contains(normalize-space(),'Import') or normalize-space()='Upload')]");
			if (waitUtils.waitUntil(d -> !d.findElements(nextBy).isEmpty(), 5)) {
				clickUsingJS(driver.findElements(nextBy).get(0));
			} else {
				break;
			}
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Open User Training Record via Row Menu: {0}")
	public boolean openTrainingRecord(String searchNameOrEmail) {
		searchUsers(searchNameOrEmail);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]"));
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'] | //main//h1 | //*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]"));
		boolean opened = !driver.findElements(By.xpath("//div[@role='dialog'] | //*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'training record')]")).isEmpty();
		closeDialogIfOpen();
		return opened;
	}

	@StepName("Attempt Duplicate Internal User (Email / Employee ID)")
	public ToastResponse attemptDuplicateInternalUser(ClientUserData user) {
		switchToInternalUsersTab();
		clickAddUser();
		selectModalInternalEmployee();
		enterFullName(user.getFullName());
		if (user.getEmployeeId() != null && !user.getEmployeeId().isEmpty()) {
			clearAndType(employeeIdInput, user.getEmployeeId());
		}
		selectFirstComboboxOptionIfUnset("department");
		selectFirstComboboxOptionIfUnset("designation");
		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			enterEmail(user.getEmail());
		}
		clickSaveUser();
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}

	@StepName("Attempt Duplicate Contractor User (Email / Employee ID)")
	public ToastResponse attemptDuplicateContractorUser(ClientUserData user) {
		switchToContractorUsersTab();
		clickAddUser();
		selectModalContractorEmployee();
		enterFullName(user.getFullName());
		if (user.getEmployeeId() != null && !user.getEmployeeId().isEmpty()) {
			clearAndType(employeeIdInput, user.getEmployeeId());
		}
		selectFirstComboboxOptionIfUnset("contractor");
		selectFirstComboboxOptionIfUnset("partner");
		selectFirstComboboxOptionIfUnset("department");
		selectFirstComboboxOptionIfUnset("designation");
		if (user.getEmail() != null && !user.getEmail().isEmpty()) {
			enterEmail(user.getEmail());
		}
		clickSaveUser();
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}

	@StepName("Delete User: {0}")
	public ToastResponse deleteUser(String searchNameOrEmail) {
		searchUsers(searchNameOrEmail);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and (contains(.,'Delete') or contains(.,'Remove'))]"));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}