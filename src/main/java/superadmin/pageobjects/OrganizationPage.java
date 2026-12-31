package superadmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class OrganizationPage extends AbstractComponent {

	public OrganizationPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// =========================================================================
	// 1. Navigation & Header
	// =========================================================================

	@FindBy(xpath = "//a[@href='/super-admin/organizations']")
	private WebElement organizationsMenu;

	@FindBy(xpath = "//button[contains(.,'Refresh')]")
	private WebElement refreshButton;

	@FindBy(xpath = "//button[contains(.,'Export')]")
	private WebElement exportButton;

	@FindBy(xpath = "//button[normalize-space()='XLS']")
	private WebElement exportFormatXls;

	@FindBy(xpath = "//button[normalize-space()='PDF']")
	private WebElement exportFormatPdf;

	@FindBy(xpath = "//button[contains(.,'All Organisations') or contains(.,'All Organizations')]")
	private WebElement exportAllOrgsOption;

	@FindBy(xpath = "//button[contains(.,'Visible Organisations') or contains(.,'Visible Organizations')]")
	private WebElement exportVisibleOrgsOption;

	// =========================================================================
	// 2. KPI Cards
	// =========================================================================

	@FindBy(xpath = "//div[contains(@class,'transition-transform')][.//p[text()='Total Orgs'] or .//div[contains(text(),'Total Orgs')]]")
	private WebElement totalOrgsCard;

	@FindBy(xpath = "//div[contains(@class,'transition-transform')][.//p[text()='Active'] or .//div[contains(text(),'Active')]]")
	private WebElement activeOrgsCard;

	@FindBy(xpath = "//div[contains(@class,'transition-transform')][.//p[text()='Suspended'] or .//div[contains(text(),'Suspended')]]")
	private WebElement suspendedOrgsCard;

	@FindBy(xpath = "//div[contains(@class,'transition-transform')][.//p[text()='New This Month'] or .//div[contains(text(),'New This Month')]]")
	private WebElement newThisMonthCard;

	// =========================================================================
	// 3. Organization Table & Filters (Listing Page)
	// =========================================================================

	@FindBy(xpath = "//input[contains(@placeholder,'Search by name') or @name='org-search']")
	private WebElement organizationSearch;

	@FindBy(xpath = "//button[contains(.,'Add Organisation') or contains(.,'Add Organization') or .//*[local-name()='svg' and contains(@class,'lucide-plus')]]")
	private WebElement addOrganisationButton;

	@FindBy(xpath = "//div[contains(@class,'FilterBar')]//button[contains(@class,'rounded-md') and .//span[contains(text(),'Status') or contains(text(),'Active') or contains(text(),'Inactive') or contains(text(),'Suspended')]]")
	private WebElement statusFilterTrigger;

	// =========================================================================
	// 4. Modals (Suspend / Delete / GDPR Delete)
	// =========================================================================

	@FindBy(xpath = "//input[@placeholder='Organisation name' or @placeholder='Organization name']")
	private WebElement deleteConfirmationInput;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(normalize-space(),'Delete Permanently')]")
	private WebElement deletePermanentlyButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel'] | //div[contains(@class,'fixed')]//button[normalize-space()='Cancel']")
	private WebElement modalCancelButton;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(normalize-space(),'Suspend') and not(contains(normalize-space(),'Cancel'))]")
	private WebElement suspendConfirmButton;

	// =========================================================================
	// 5. Create Organization Wizard - Section 1: Org Details
	// =========================================================================

	@FindBy(xpath = "//input[@placeholder='e.g. Schneider Electric or SCHNEIDER']")
	private WebElement organizationName;

	@FindBy(xpath = "//input[@placeholder='e.g. SE']")
	private WebElement organizationCode;

	@FindBy(xpath = "//input[@placeholder='e.g. schneider.xrdashboard.com']")
	private WebElement portalDomain;

	@FindBy(xpath = "//button[@aria-haspopup='listbox'][.//span[normalize-space()='Select Industry'] or preceding-sibling::label[contains(text(),'Industry')]]")
	private WebElement industryDropdown;

	@FindBy(xpath = "//button[@aria-haspopup='listbox'][.//span[normalize-space()='Select Country'] or preceding-sibling::label[contains(text(),'Country')]]")
	private WebElement countryDropdown;

	@FindBy(xpath = "//label[contains(text(),'Timezone')]/following-sibling::div//button[@aria-haspopup='listbox'] | //button[@aria-haspopup='listbox'][.//span[contains(text(),'Timezone') or contains(text(),'UTC')]]")
	private WebElement timezoneDropdown;

	@FindBy(xpath = "//button[@aria-haspopup='listbox'][.//span[normalize-space()='Select Languages'] or preceding-sibling::label[contains(text(),'Language')]]")
	private WebElement defaultLanguageDropdown;

	// =========================================================================
	// 6. Create Organization Wizard - Section 2: Admin Account
	// =========================================================================

	@FindBy(xpath = "//input[@placeholder='Full name']")
	private WebElement adminFullName;

	@FindBy(xpath = "//input[@type='tel' and not(@disabled)]")
	private WebElement phoneNumber;

	@FindBy(xpath = "//input[@type='email'][@placeholder='admin@company.com']")
	private WebElement adminEmail;

	@FindBy(xpath = "//input[@type='password'][@placeholder='Min 8 characters']")
	private WebElement temporaryPassword;

	// =========================================================================
	// 7. Create Organization Wizard - Section 3: License / Trial
	// =========================================================================

	@FindBy(xpath = "//button[contains(text(),'Configure License')]")
	private WebElement configureLicense;

	@FindBy(xpath = "//button[contains(text(),'Start with Demo') or contains(text(),'Start with Trial')]")
	private WebElement startWithTrial;

	@FindBy(xpath = "//label[contains(text(),'License Period')]/following-sibling::button[@aria-haspopup='listbox'] | //button[@aria-haspopup='listbox'][.//span[contains(text(),'License Period')]]")
	private WebElement licensePeriodDropdown;

	@FindBy(xpath = "//span[contains(text(),'Valid:')]/following-sibling::span[1]")
	private WebElement licenseStartDate;

	@FindBy(xpath = "//span[contains(text(),'Valid:')]/following-sibling::span[3]")
	private WebElement licenseEndDate;

	@FindBy(xpath = "//label[contains(text(),'Max Active Users')]/following-sibling::input[@type='number']")
	private WebElement maxActiveUsers;

	@FindBy(xpath = "//label[contains(text(),'Max Active Devices')]/following-sibling::input[@type='number']")
	private WebElement maxActiveDevices;

	@FindBy(xpath = "//textarea[@placeholder='Optional notes...']")
	private WebElement licenseNotes;

	@FindBy(xpath = "//label[contains(text(),'Demo Period') or contains(text(),'Trial Period')]/following-sibling::button[@aria-haspopup='listbox'] | //button[@aria-haspopup='listbox'][.//span[contains(text(),'Demo Period') or contains(text(),'Trial Period')]]")
	private WebElement trialPeriodDropdown;

	@FindBy(xpath = "//span[contains(text(),'Valid:')]/following-sibling::span[1]")
	private WebElement trialStartDate;

	@FindBy(xpath = "//span[contains(text(),'Valid:')]/following-sibling::span[3]")
	private WebElement trialEndDate;

	// =========================================================================
	// 8. Create Organization Wizard - Section 4: KYC & Contacts
	// =========================================================================

	@FindBy(xpath = "//button[contains(text(),'Send Link')]")
	private WebElement sendLinkTab;

	@FindBy(xpath = "//button[contains(text(),'Manual Entry')]")
	private WebElement manualEntryTab;

	@FindBy(xpath = "//p[contains(text(),'Attach CIN Document')]/following::input[@type='file'][1]")
	private WebElement cinDocument;

	@FindBy(xpath = "//p[contains(text(),'Attach GST Document')]/following::input[@type='file'][1]")
	private WebElement gstDocument;

	@FindBy(xpath = "//p[contains(text(),'Attach PAN Document')]/following::input[@type='file'][1]")
	private WebElement panDocument;

	@FindBy(xpath = "//h4[contains(text(),'Level 1 / Invoice Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Full Name']")
	private WebElement level1FullName;

	@FindBy(xpath = "//h4[contains(text(),'Level 1 / Invoice Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Designation']")
	private WebElement level1Designation;

	@FindBy(xpath = "//h4[contains(text(),'Level 1 / Invoice Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Emp ID']")
	private WebElement level1EmpId;

	@FindBy(xpath = "//h4[contains(text(),'Level 1 / Invoice Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='email'][@placeholder='Email']")
	private WebElement level1Email;

	@FindBy(xpath = "//h4[contains(text(),'Level 1 / Invoice Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='tel'][@placeholder='e.g. 9876543210']")
	private WebElement level1Phone;

	@FindBy(xpath = "//h4[contains(text(),'Level 2 / Accounts Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Full Name']")
	private WebElement level2FullName;

	@FindBy(xpath = "//h4[contains(text(),'Level 2 / Accounts Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Designation']")
	private WebElement level2Designation;

	@FindBy(xpath = "//h4[contains(text(),'Level 2 / Accounts Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Emp ID']")
	private WebElement level2EmpId;

	@FindBy(xpath = "//h4[contains(text(),'Level 2 / Accounts Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='email'][@placeholder='Email']")
	private WebElement level2Email;

	@FindBy(xpath = "//h4[contains(text(),'Level 2 / Accounts Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='tel'][@placeholder='e.g. 9876543210']")
	private WebElement level2Phone;

	@FindBy(xpath = "//h4[contains(text(),'Level 3 / Legal Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Full Name']")
	private WebElement level3FullName;

	@FindBy(xpath = "//h4[contains(text(),'Level 3 / Legal Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Designation']")
	private WebElement level3Designation;

	@FindBy(xpath = "//h4[contains(text(),'Level 3 / Legal Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@placeholder='Emp ID']")
	private WebElement level3EmpId;

	@FindBy(xpath = "//h4[contains(text(),'Level 3 / Legal Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='email'][@placeholder='Email']")
	private WebElement level3Email;

	@FindBy(xpath = "//h4[contains(text(),'Level 3 / Legal Contact')]/ancestor::div[contains(@class,'rounded-xl')][1]//input[@type='tel'][@placeholder='e.g. 9876543210']")
	private WebElement level3Phone;

	// =========================================================================
	// 9. Portal & Branding Wizard + Submit
	// =========================================================================

	@FindBy(xpath = "//p[contains(text(),'Organisation Logo')]/ancestor::div[contains(@class,'flex-1')][1]//input[@type='file']")
	private WebElement organisationLogo;

	@FindBy(xpath = "//p[contains(text(),'Favicon')]/ancestor::div[contains(@class,'flex-1')][1]//input[@type='file']")
	private WebElement favicon;

	@FindBy(xpath = "//button[contains(normalize-space(),'Cancel')]")
	private WebElement cancelButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create Organization') or contains(normalize-space(),'Create Organisation') or (contains(normalize-space(),'Create') and not(@disabled) and ancestor::div[contains(@class,'justify-end')])]")
	private WebElement createOrganizationButton;

	@FindBy(xpath = "//button[contains(text(),'Next') or contains(.,'Next')]")
	private WebElement wizardNextButton;

	@FindBy(xpath = "//button[contains(text(),'Back') or contains(.,'Back')]")
	private WebElement wizardBackButton;

	// =========================================================================
	// 10. Post-Creation Success Modal
	// =========================================================================

	@FindBy(xpath = "//h3[contains(text(),'Organisation Created Successfully') or contains(text(),'Organization Created Successfully')]")
	private WebElement successModalTitle;

	@FindBy(xpath = "//button[@title='Copy license key' or @title='Copy licence key' or .//*[local-name()='svg' and contains(@class,'lucide-copy')]]")
	private WebElement copyLicenseKeyButton;

	@FindBy(xpath = "//button[contains(text(),'Continue to Organisation') or contains(text(),'Continue to Organization')]")
	private WebElement continueToOrgButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Go to Organisations List') or contains(normalize-space(),'Go to Organizations List')]")
	private WebElement goToOrgsListButton;

	// =========================================================================
	// 11. Manage Organization Tabs (Organizations/Manage/...)
	// =========================================================================

	@FindBy(xpath = "//button[contains(.,'Back to Organizations') or contains(.,'Back to Organisations') or .//*[local-name()='svg' and contains(@class,'lucide-arrow-left')]]")
	private WebElement backToOrganizationsButton;

	@FindBy(xpath = "//button[normalize-space()='Overview']")
	private WebElement overviewTab;

	@FindBy(xpath = "//button[normalize-space()='Admin Users']")
	private WebElement adminUsersTab;

	@FindBy(xpath = "//button[normalize-space()='Branding']")
	private WebElement brandingTab;

	@FindBy(xpath = "//button[normalize-space()='Security']")
	private WebElement securityTab;

	@FindBy(xpath = "//button[normalize-space()='Offline Config']")
	private WebElement offlineConfigTab;

	@FindBy(xpath = "//button[contains(text(),'License & Devices') or contains(text(),'Licence & Devices') or contains(text(),'License & Tokens') or contains(text(),'Licence & Tokens')]")
	private WebElement licenseAndTokensTab;

	@FindBy(xpath = "//button[normalize-space()='Storage']")
	private WebElement storageTab;

	@FindBy(xpath = "//button[normalize-space()='Notifications']")
	private WebElement notificationsTab;

	@FindBy(xpath = "//button[normalize-space()='Activity Logs']")
	private WebElement activityLogsTab;

	@FindBy(xpath = "//button[normalize-space()='Assigned Modules']")
	private WebElement assignedModulesTab;

	@FindBy(xpath = "//button[normalize-space()='Licence' or normalize-space()='License']")
	private WebElement licenceTab;

	@FindBy(xpath = "//button[normalize-space()='Devices']")
	private WebElement devicesTab;

	@FindBy(xpath = "//button[normalize-space()='Billing']")
	private WebElement billingTab;

	@FindBy(xpath = "//button[contains(.,'Create Admin') or contains(@aria-label,'Create Admin') or contains(@aria-label,'Create admin') or normalize-space()='Create']")
	private WebElement createAdminButton;

	@FindBy(xpath = "//button[contains(.,'Assign Modules') or contains(@aria-label,'Assign') or normalize-space()='Assign']")
	private WebElement assignModulesButton;

	// =========================================================================
	// Page Action Methods: Navigation & Listing
	// =========================================================================

	private static final By OVERVIEW_TAB_BY = By.xpath("//button[normalize-space()='Overview']");

	@StepName("Check if Error Boundary is Displayed")
	public boolean isErrorBoundaryDisplayed() {
		try {
			return !driver.findElements(By.xpath("//*[contains(text(),'The page stopped working')]")).isEmpty();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Recover from Error Boundary via Reload")
	public boolean recoverFromErrorBoundaryIfPresent() {
		if (!isErrorBoundaryDisplayed()) {
			return false;
		}
		// Log Technical details if present so intermittent frontend crashes remain diagnosable
		try {
			List<WebElement> detailsToggle = driver.findElements(By.xpath("//*[contains(text(),'Technical details')]"));
			if (!detailsToggle.isEmpty() && detailsToggle.get(0).isDisplayed()) {
				detailsToggle.get(0).click();
				String bodyText = driver.findElement(By.tagName("body")).getText();
				System.err.println("[OrganizationPage] ErrorBoundary detected before reload:\n"
						+ (bodyText.length() > 600 ? bodyText.substring(0, 600) : bodyText));
			}
		} catch (Exception ignored) {
		}
		try {
			List<WebElement> reloadBtns = driver.findElements(By.xpath("//button[normalize-space()='Reload']"));
			if (!reloadBtns.isEmpty() && reloadBtns.get(0).isDisplayed()) {
				reloadBtns.get(0).click();
			} else {
				driver.navigate().refresh();
			}
		} catch (Exception e) {
			driver.navigate().refresh();
		}
		try {
			superadmin.utils.WaitUtils.waitForPageLoad(driver);
			waitUtils.waitUntil(d -> !isErrorBoundaryDisplayed(), 10);
		} catch (Exception ignored) {
		}
		waitForTableToSettle();
		return true;
	}

	@StepName("Click on the Organisation Menu")
	public void clickOrganizations() {
		recoverFromErrorBoundaryIfPresent();
		waitUtils.scrollIntoView(organizationsMenu);
		waitElementToBeClickable(organizationsMenu);
		try {
			organizationsMenu.click();
		} catch (Exception e) {
			clickUsingJS(organizationsMenu);
		}
		waitUtils.waitForUrlContains("/super-admin/organizations", 8);
		recoverFromErrorBoundaryIfPresent();
		waitForTableToSettle();
	}

	@StepName("Click Refresh Button")
	public void clickRefresh() {
		waitElementToBeClickable(refreshButton);
		refreshButton.click();
	}

	@StepName("Click on the Add Organisation Button")
	public void clickAddOrganization() {
		waitElementToBeClickable(addOrganisationButton);
		addOrganisationButton.click();
	}

	@StepName("Is Add Organization Modal Displayed")
	public boolean isAddOrganizationModalDisplayed() {
		return !driver.findElements(By.xpath("//input[@placeholder='e.g. Schneider Electric or SCHNEIDER'] | //div[@role='dialog']")).isEmpty();
	}

	private void waitForTableToSettle() {
		try {
			waitUtils.waitUntil(d -> {
				boolean searchBusy = !d.findElements(By.xpath("//input[contains(@placeholder,'Search by name') and @aria-busy='true']")).isEmpty();
				boolean refreshDisabled = !d.findElements(By.xpath("//button[contains(.,'Refresh') and @disabled]")).isEmpty();
				return !searchBusy && !refreshDisabled;
			}, 10);
		} catch (Exception ignored) {
		}
	}

	@StepName("Search Organization")
	public void searchOrganization(String searchText) {
		waitElementToBeClickable(organizationSearch);
		organizationSearch.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		if (searchText != null && !searchText.isEmpty()) {
			organizationSearch.sendKeys(searchText);
		}
		// Flush FilterBar's 400ms search debounce immediately
		organizationSearch.sendKeys(org.openqa.selenium.Keys.ENTER);
		if (searchText != null && !searchText.isEmpty()) {
			waitUtils.waitForUrlContains("search=", 5);
		}
		waitForTableToSettle();
	}

	@StepName("Clear Organization Search")
	public void clearSearch() {
		try {
			waitElementToBeClickable(organizationSearch);
			organizationSearch.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
			organizationSearch.sendKeys(org.openqa.selenium.Keys.ENTER);
			waitForTableToSettle();
			waitUtils.waitUntil(d -> {
				List<WebElement> rows = d.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]"));
				return !rows.isEmpty() && rows.get(0).isDisplayed();
			}, 6);
		} catch (Exception ignored) {
		}
	}

	@StepName("Get Organizations Table Row Count")
	public int getTableRowCount() {
		return driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]")).size();
	}

	@StepName("Is Empty Table State Displayed")
	public boolean isEmptyTableStateDisplayed() {
		return !driver.findElements(By.xpath("//td[contains(.,'No') or contains(.,'found') or @colSpan] | //div[contains(.,'No') and contains(.,'found')]")).isEmpty()
				|| getTableRowCount() == 0;
	}

	@StepName("Filter Organizations by Status")
	public void filterByStatus(String status) {
		waitElementToBeClickable(statusFilterTrigger);
		statusFilterTrigger.click();
		WebElement option = driver.findElement(By.xpath(
				"//div[@role='menu']//div[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ status.toLowerCase() + "')] | //button[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ status.toLowerCase() + "')]"));
		option.click();
	}

	@StepName("Click Total Orgs KPI Card")
	public void clickTotalOrgsCard() {
		waitElementToBeClickable(totalOrgsCard);
		totalOrgsCard.click();
	}

	@StepName("Get Total Organisations Count from KPI Card")
	public int getTotalOrgsCount() {
		try {
			waitUtils.waitForVisibility(totalOrgsCard);
			String text = totalOrgsCard.getText().replaceAll("[^0-9]", "").trim();
			return text.isEmpty() ? 0 : Integer.parseInt(text);
		} catch (Exception e) {
			return 0;
		}
	}

	@StepName("Click Active Orgs KPI Card")
	public void clickActiveOrgsCard() {
		waitElementToBeClickable(activeOrgsCard);
		activeOrgsCard.click();
	}

	@StepName("Click Suspended Orgs KPI Card")
	public void clickSuspendedOrgsCard() {
		waitElementToBeClickable(suspendedOrgsCard);
		suspendedOrgsCard.click();
	}

	@StepName("Export Organizations")
	public void exportOrganizations(String format, String scope) {
		waitElementToBeClickable(exportButton);
		exportButton.click();

		if ("PDF".equalsIgnoreCase(format)) {
			waitElementToBeClickable(exportFormatPdf);
			exportFormatPdf.click();
		} else {
			waitElementToBeClickable(exportFormatXls);
			exportFormatXls.click();
		}

		if ("visible".equalsIgnoreCase(scope)) {
			waitElementToBeClickable(exportVisibleOrgsOption);
			exportVisibleOrgsOption.click();
		} else {
			waitElementToBeClickable(exportAllOrgsOption);
			exportAllOrgsOption.click();
		}
	}

	@StepName("Click Organization Row directly")
	public void clickOrganization(String organizationName) {
		WebElement organizationRow = driver
				.findElement(By.xpath("//tr[.//p[contains(text(),'" + organizationName + "')] or .//td[contains(.,'" + organizationName + "')]]"));
		waitElementToBeClickable(organizationRow);
		organizationRow.click();
	}

	@StepName("Open Row Action 3-Dots Menu")
	public void openRowActionMenu(String organizationName) {
		String safe = organizationName.replace("'", "");
		By menuBtnBy = By.xpath(
				"//table//tbody//tr[.//p[contains(text(),'" + safe + "')] or .//td[contains(.,'" + safe + "')]]//button[.//svg[contains(@class,'lucide-more-horizontal')] or contains(@class,'p-1.5') or @aria-haspopup='menu']");
		waitForTableToSettle();
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				if (recoverFromErrorBoundaryIfPresent()) {
					searchOrganization(organizationName);
				}
				waitUtils.waitForClickable(menuBtnBy);
				WebElement menuBtn = driver.findElement(menuBtnBy);
				waitUtils.scrollIntoView(menuBtn);
				menuBtn.click();
				if (isErrorBoundaryDisplayed()) {
					if (attempt == 2) {
						throw new IllegalStateException("ErrorBoundary displayed after opening row action menu for '" + organizationName + "'");
					}
					recoverFromErrorBoundaryIfPresent();
					searchOrganization(organizationName);
					continue;
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 2) {
					throw stale;
				}
				waitForTableToSettle();
			} catch (Exception e) {
				if (attempt == 2) {
					if (recoverFromErrorBoundaryIfPresent()) {
						searchOrganization(organizationName);
					}
					clickUsingJS(driver.findElement(menuBtnBy));
					return;
				}
				waitForTableToSettle();
			}
		}
	}

	@StepName("Click Manage from Row Menu")
	public void clickManageFromRowMenu(String organizationName) {
		By manageBtnBy = By.xpath("//div[contains(@class,'z-[10001]')]//button[normalize-space()='Manage'] | //*[@role='menuitem' and contains(normalize-space(),'Manage')]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				openRowActionMenu(organizationName);
				waitUtils.waitForClickable(manageBtnBy);
				driver.findElement(manageBtnBy).click();
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) throw stale;
			}
		}
	}

	@StepName("Click Suspend/Activate from Row Menu")
	public void clickToggleStatusFromRowMenu(String organizationName) {
		By toggleBtnBy = By.xpath("//div[contains(@class,'z-[10001]')]//button[normalize-space()='Suspend' or normalize-space()='Activate'] | //*[@role='menuitem' and (contains(normalize-space(),'Suspend') or contains(normalize-space(),'Activate'))]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				openRowActionMenu(organizationName);
				waitUtils.waitForClickable(toggleBtnBy);
				driver.findElement(toggleBtnBy).click();
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) throw stale;
			}
		}
	}

	@StepName("Click Delete from Row Menu")
	public void clickDeleteFromRowMenu(String organizationName) {
		By deleteBtnBy = By.xpath("//div[contains(@class,'z-[10001]')]//button[normalize-space()='Delete'] | //*[@role='menuitem' and contains(normalize-space(),'Delete')]");
		By confirmInputBy = By.xpath("//div[@role='dialog']//input[@placeholder='Organisation name' or @placeholder='Organization name']");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				openRowActionMenu(organizationName);
				waitUtils.waitForClickable(deleteBtnBy);
				driver.findElement(deleteBtnBy).click();
				waitUtils.waitForVisibility(confirmInputBy);
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) throw stale;
			}
		}
	}

	@StepName("Confirm Delete in Modal with Organization Name")
	public void confirmDeleteOrganization(String orgName) {
		By confirmInputBy = By.xpath("//div[@role='dialog']//input[@placeholder='Organisation name' or @placeholder='Organization name']");
		By deleteDialogBy = By.xpath("//div[@role='dialog'][.//input[@placeholder='Organisation name' or @placeholder='Organization name']]");
		// TitanButton with loadingLabel renders <LoadingLabel> spans ("Delete Permanently Deleting Done"), so match with contains()
		By deleteBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete Permanently')]");

		WebElement input = waitUtils.waitForVisibility(confirmInputBy);
		waitUtils.waitForClickable(confirmInputBy);
		input.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		input.sendKeys(orgName);

		waitUtils.waitUntil(d -> {
			List<WebElement> btns = d.findElements(deleteBtnBy);
			if (btns.isEmpty()) return false;
			WebElement b = btns.get(0);
			return b.isDisplayed() && b.isEnabled();
		}, 10);

		WebElement btn = driver.findElement(deleteBtnBy);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(driver.findElement(deleteBtnBy));
		}
		waitUtils.waitUntil(d -> d.findElements(deleteDialogBy).isEmpty(), 15);
		waitForTableToSettle();
	}

	@StepName("Confirm Suspend Modal")
	public void confirmSuspendOrganization() {
		By suspendBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Suspend') and not(contains(normalize-space(),'Cancel'))]");
		waitUtils.waitForClickable(suspendBtnBy);
		driver.findElement(suspendBtnBy).click();
	}

	@StepName("Cancel Any Open Modal")
	public void cancelModal() {
		waitElementToBeClickable(modalCancelButton);
		modalCancelButton.click();
	}

	@StepName("Verify Organization Present in List")
	public boolean isOrganizationPresent(String orgName) {
		try {
			searchOrganization(orgName);
			String safe = orgName.replace("'", "");
			By rowBy = By.xpath("//table//tbody//tr[.//p[contains(text(),'" + safe + "')] or .//td[contains(.,'" + safe + "')]]");
			return waitUtils.waitUntil(d -> {
				try {
					List<WebElement> rows = d.findElements(rowBy);
					return !rows.isEmpty() && rows.get(0).isDisplayed();
				} catch (org.openqa.selenium.StaleElementReferenceException stale) {
					return false;
				}
			}, 6);
		} catch (Exception e) {
			return false;
		}
	}

	// =========================================================================
	// Page Action Methods: Create Form Fields
	// =========================================================================

	@StepName("Enter Organization Name")
	public void enterOrganizationName(String name) {
		waitElementToBeClickable(organizationName);
		organizationName.clear();
		organizationName.sendKeys(name);
	}

	@StepName("Get Organization Code")
	public String getOrganizationCode() {
		return organizationCode.getAttribute("value");
	}

	@StepName("Enter Organization Code")
	public void enterOrganizationCode(String code) {
		try {
			waitElementToBeClickable(organizationCode);
			organizationCode.clear();
			organizationCode.sendKeys(code);
		} catch (Exception ignored) {
		}
	}

	@StepName("Enter Portal Domain")
	public void enterPortalDomain(String domain) {
		waitElementToBeClickable(portalDomain);
		portalDomain.clear();
		portalDomain.sendKeys(domain);
	}

	@StepName("Select or Add Industry: {0}")
	public void selectOrAddIndustry(String industry) {
		waitElementToBeClickable(industryDropdown);
		industryDropdown.click();

		try {
			WebElement searchInput = driver.findElement(By.xpath("//input[@placeholder='Search industry...' or @placeholder='Search...']"));
			searchInput.clear();
			searchInput.sendKeys(industry);
		} catch (Exception ignored) {
		}

		String safe = industry.replace("'", "");
		By optionLocator = By.xpath(
				"//button[@role='option']//span[normalize-space()='" + safe + "'] | //div[@role='option'][normalize-space()='" + safe + "']");
		List<WebElement> options = driver.findElements(optionLocator);
		if (!options.isEmpty() && options.get(0).isDisplayed()) {
			options.get(0).click();
			return;
		}

		// Fallback to partial match among existing industries (e.g. "Manufacturing" -> "Automotive Parts and Manufacturing")
		By partialOptionLocator = By.xpath(
				"//button[@role='option'][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ safe.toLowerCase() + "')] | //div[@role='option'][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ safe.toLowerCase() + "')]");
		List<WebElement> partialOptions = driver.findElements(partialOptionLocator);
		if (!partialOptions.isEmpty() && partialOptions.get(0).isDisplayed()) {
			partialOptions.get(0).click();
			return;
		}

		// If option not found, check for "+ Add New Industry" button / prompt
		By addNewIndustryLocator = By.xpath(
				"//button[contains(.,'Add New Industry') or contains(.,'Create industry') or contains(.,'Add industry')] | //div[contains(.,'Add New Industry')]");
		List<WebElement> addNewBtns = driver.findElements(addNewIndustryLocator);
		if (!addNewBtns.isEmpty() && addNewBtns.get(0).isDisplayed()) {
			addNewBtns.get(0).click();
			try {
				WebElement newIndustryInput = driver.findElement(By.xpath("//input[@placeholder='Enter industry name' or @placeholder='Industry name']"));
				newIndustryInput.clear();
				newIndustryInput.sendKeys(industry);
				WebElement saveBtn = driver.findElement(By.xpath("//button[contains(.,'Add') or contains(.,'Save')]"));
				saveBtn.click();
			} catch (Exception ignored) {}
		} else {
			try { driver.findElement(By.tagName("body")).click(); } catch (Exception ignored) {}
		}
	}

	@StepName("Select Industry")
	public void selectIndustry(String industry) {
		selectOrAddIndustry(industry);
	}

	@StepName("Select Country")
	public void selectCountry(String country) {
		waitElementToBeClickable(countryDropdown);
		countryDropdown.click();

		try {
			WebElement searchCountry = waitUtils.waitForVisibility(By.xpath("//div[@role='listbox']//input | //input[contains(@placeholder,'Search country') or contains(@placeholder,'Search')]"));
			searchCountry.clear();
			searchCountry.sendKeys(country);
		} catch (Exception ignored) {
		}

		String safe = country.replace("'", "");
		By optionBy = By.xpath(
				"//button[@role='option'][starts-with(normalize-space(),'" + safe + "') or .//span[starts-with(normalize-space(),'" + safe + "')]] | " +
				"//div[@role='option'][starts-with(normalize-space(),'" + safe + "')]");
		waitUtils.waitForClickable(optionBy);
		WebElement option = driver.findElement(optionBy);
		try {
			option.click();
		} catch (Exception e) {
			clickUsingJS(option);
		}
	}

	@StepName("Get Timezone")
	public String getTimezone() {
		return timezoneDropdown.getText();
	}

	@StepName("Select Multi Languages: {0}")
	public void selectMultiLanguages(List<String> languages) {
		if (languages == null || languages.isEmpty()) return;
		waitUtils.scrollIntoView(defaultLanguageDropdown);
		waitElementToBeClickable(defaultLanguageDropdown);
		try {
			defaultLanguageDropdown.click();
		} catch (Exception e) {
			clickUsingJS(defaultLanguageDropdown);
		}

		for (String language : languages) {
			try {
				WebElement searchLanguage = driver.findElement(By.xpath("//div[@role='listbox']//input | //input[@placeholder='Search languages...' or @placeholder='Search...']"));
				searchLanguage.clear();
				searchLanguage.sendKeys(language);
			} catch (Exception ignored) {
			}

			String safe = language.replace("'", "");
			By optionLocator = By.xpath(
					"//button[@role='option'][.//span[normalize-space()='" + safe + "'] or normalize-space()='" + safe + "'] | //div[@role='option'][normalize-space()='" + safe + "']");
			List<WebElement> options = driver.findElements(optionLocator);
			if (!options.isEmpty() && options.get(0).isDisplayed()) {
				try {
					options.get(0).click();
				} catch (Exception e) {
					clickUsingJS(options.get(0));
				}
			} else {
				By addNewLangLocator = By.xpath("//button[contains(.,'Add New Language') or contains(.,'Create language')]");
				List<WebElement> addNewBtns = driver.findElements(addNewLangLocator);
				if (!addNewBtns.isEmpty() && addNewBtns.get(0).isDisplayed()) {
					addNewBtns.get(0).click();
				}
			}
		}

		try { driver.findElement(By.tagName("body")).click(); } catch (Exception ignored) {}
	}

	@StepName("Select Default Languages")
	public void selectDefaultLanguages(String... languages) {
		selectMultiLanguages(List.of(languages));
	}

	@StepName("Enter Admin Full Name")
	public void enterAdminFullName(String name) {
		waitElementToBeClickable(adminFullName);
		adminFullName.clear();
		adminFullName.sendKeys(name);
	}

	@StepName("Enter Phone Number")
	public void enterPhoneNumber(String phone) {
		waitElementToBeClickable(phoneNumber);
		phoneNumber.clear();
		phoneNumber.sendKeys(phone);
	}

	@StepName("Enter Admin Email")
	public void enterAdminEmail(String email) {
		waitElementToBeClickable(adminEmail);
		adminEmail.clear();
		adminEmail.sendKeys(email);
	}

	@StepName("Enter Temporary Password")
	public void enterTemporaryPassword(String password) {
		waitElementToBeClickable(temporaryPassword);
		temporaryPassword.clear();
		temporaryPassword.sendKeys(password);
	}

	@StepName("Select Send Link")
	public void selectSendLink() {
		waitElementToBeClickable(sendLinkTab);
		sendLinkTab.click();
	}

	@StepName("Select Manual Entry")
	public void selectManualEntry() {
		waitElementToBeClickable(manualEntryTab);
		manualEntryTab.click();
	}

	@StepName("Upload CIN Document")
	public void uploadCinDocument(String filePath) {
		cinDocument.sendKeys(filePath);
	}

	@StepName("Upload GST Document")
	public void uploadGstDocument(String filePath) {
		gstDocument.sendKeys(filePath);
	}

	@StepName("Upload PAN Document")
	public void uploadPanDocument(String filePath) {
		panDocument.sendKeys(filePath);
	}

	@StepName("Enter Level 1 Contact Details")
	public void enterLevel1Contact(String name, String designation, String empId, String email, String phone) {
		level1FullName.clear();
		level1FullName.sendKeys(name);
		level1Designation.clear();
		level1Designation.sendKeys(designation);
		level1EmpId.clear();
		level1EmpId.sendKeys(empId);
		level1Email.clear();
		level1Email.sendKeys(email);
		level1Phone.clear();
		level1Phone.sendKeys(phone);
	}

	@StepName("Enter Level 1 Contact Full Name")
	public void enterLevel1FullName(String name) {
		level1FullName.clear();
		level1FullName.sendKeys(name);
	}

	@StepName("Enter Level 1 Contact Designation")
	public void enterLevel1Designation(String designation) {
		level1Designation.clear();
		level1Designation.sendKeys(designation);
	}

	@StepName("Enter Level 1 Contact Employee ID")
	public void enterLevel1EmpId(String empId) {
		level1EmpId.clear();
		level1EmpId.sendKeys(empId);
	}

	@StepName("Enter Level 1 Contact Email")
	public void enterLevel1Email(String email) {
		level1Email.clear();
		level1Email.sendKeys(email);
	}

	@StepName("Enter Level 1 Contact Phone")
	public void enterLevel1Phone(String phone) {
		level1Phone.clear();
		level1Phone.sendKeys(phone);
	}

	@StepName("Enter Level 2 Contact Full Name")
	public void enterLevel2FullName(String name) {
		level2FullName.clear();
		level2FullName.sendKeys(name);
	}

	@StepName("Enter Level 2 Contact Designation")
	public void enterLevel2Designation(String designation) {
		level2Designation.clear();
		level2Designation.sendKeys(designation);
	}

	@StepName("Enter Level 2 Contact Employee ID")
	public void enterLevel2EmpId(String empId) {
		level2EmpId.clear();
		level2EmpId.sendKeys(empId);
	}

	@StepName("Enter Level 2 Contact Email")
	public void enterLevel2Email(String email) {
		level2Email.clear();
		level2Email.sendKeys(email);
	}

	@StepName("Enter Level 2 Contact Phone")
	public void enterLevel2Phone(String phone) {
		level2Phone.clear();
		level2Phone.sendKeys(phone);
	}

	@StepName("Enter Level 3 Contact Full Name")
	public void enterLevel3FullName(String name) {
		level3FullName.clear();
		level3FullName.sendKeys(name);
	}

	@StepName("Enter Level 3 Contact Designation")
	public void enterLevel3Designation(String designation) {
		level3Designation.clear();
		level3Designation.sendKeys(designation);
	}

	@StepName("Enter Level 3 Contact Employee ID")
	public void enterLevel3EmpId(String empId) {
		level3EmpId.clear();
		level3EmpId.sendKeys(empId);
	}

	@StepName("Enter Level 3 Contact Email")
	public void enterLevel3Email(String email) {
		level3Email.clear();
		level3Email.sendKeys(email);
	}

	@StepName("Enter Level 3 Contact Phone")
	public void enterLevel3Phone(String phone) {
		level3Phone.clear();
		level3Phone.sendKeys(phone);
	}

	@StepName("Select Configure License")
	public void selectConfigureLicense() {
		waitElementToBeClickable(configureLicense);
		configureLicense.click();
	}

	@StepName("Select Start with Trial")
	public void selectStartWithTrial() {
		waitUtils.scrollIntoView(startWithTrial);
		waitElementToBeClickable(startWithTrial);
		try {
			startWithTrial.click();
		} catch (Exception e) {
			clickUsingJS(startWithTrial);
		}
	}

	@StepName("Select License Period")
	public void selectLicensePeriod(String period) {
		waitElementToBeClickable(licensePeriodDropdown);
		licensePeriodDropdown.click();
		WebElement option = driver.findElement(By.xpath("//button[@role='option'][contains(.,'" + period + "')]"));
		option.click();
	}

	@StepName("Get License Start Date")
	public String getLicenseStartDate() {
		return licenseStartDate.getText();
	}

	@StepName("Get License End Date")
	public String getLicenseEndDate() {
		return licenseEndDate.getText();
	}

	@StepName("Enter Max Active Users")
	public void enterMaxActiveUsers(String users) {
		maxActiveUsers.clear();
		maxActiveUsers.sendKeys(users);
	}

	@StepName("Enter Max Active Devices")
	public void enterMaxActiveDevices(String devices) {
		maxActiveDevices.clear();
		maxActiveDevices.sendKeys(devices);
	}

	@StepName("Enter License Notes")
	public void enterLicenseNotes(String notes) {
		licenseNotes.clear();
		licenseNotes.sendKeys(notes);
	}

	@StepName("Select Trial Period")
	public void selectTrialPeriod(String period) {
		waitElementToBeClickable(trialPeriodDropdown);
		trialPeriodDropdown.click();
		WebElement option = driver.findElement(By.xpath("//button[@role='option'][contains(.,'" + period + "')]"));
		option.click();
	}

	@StepName("Get Trial Start Date")
	public String getTrialStartDate() {
		return trialStartDate.getText();
	}

	@StepName("Get Trial End Date")
	public String getTrialEndDate() {
		return trialEndDate.getText();
	}

	@StepName("Select Portal")
	public void selectPortal(String portalName) {
		WebElement portal = driver.findElement(By.xpath("//button[contains(.,'" + portalName + "')]"));
		waitElementToBeClickable(portal);
		portal.click();
	}

	@StepName("Click Wizard Next")
	public void clickWizardNext() {
		waitElementToBeClickable(wizardNextButton);
		wizardNextButton.click();
	}

	@StepName("Click Wizard Back")
	public void clickWizardBack() {
		waitElementToBeClickable(wizardBackButton);
		wizardBackButton.click();
	}

	@StepName("Upload Organisation Logo")
	public void uploadOrganisationLogo(String filePath) {
		organisationLogo.sendKeys(filePath);
	}

	@StepName("Upload Favicon")
	public void uploadFavicon(String filePath) {
		favicon.sendKeys(filePath);
	}

	@StepName("Cancel Organization Creation")
	public void cancelOrganizationCreation() {
		waitElementToBeClickable(cancelButton);
		try {
			cancelButton.click();
		} catch (Exception e) {
			clickUsingJS(cancelButton);
		}
		waitUtils.waitForInvisibility(cancelButton);
	}

	@StepName("Create Organization Submit")
	public void createOrganization() {
		By btnBy = By.xpath("//button[contains(normalize-space(),'Create Organization') or contains(normalize-space(),'Create Organisation') or (contains(normalize-space(),'Create') and not(@disabled) and ancestor::div[contains(@class,'justify-end')])]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				waitUtils.waitForClickable(btnBy);
				WebElement btn = driver.findElement(btnBy);
				waitUtils.scrollIntoView(btn);
				btn.click();
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) throw stale;
			} catch (Exception e) {
				if (attempt == 1) {
					clickUsingJS(driver.findElement(btnBy));
					return;
				}
			}
		}
	}

	@StepName("Create Organization Submit (Alias)")
	public void clickCreateOrganization() {
		createOrganization();
	}

	@StepName("Enter Basic Details")
	public void enterBasicDetails(String name, String code, String domain, String industry, String phone, String email, String address) {
		enterOrganizationName(name);
		// Org code auto-generates when organization name is entered.
		// Only input manually if auto-generated value is empty and code is provided
		if (code != null && !code.isEmpty()) {
			String autoCode = getOrganizationCode();
			if (autoCode == null || autoCode.trim().isEmpty()) {
				enterOrganizationCode(code);
			}
		}
		enterPortalDomain(domain);
		if (industry != null && !industry.isEmpty()) {
			try { selectOrAddIndustry(industry); } catch (Exception ignored) {}
		}
		enterAdminFullName(name + " Admin");
		enterPhoneNumber(phone);
		enterAdminEmail(email);
		enterTemporaryPassword("Admin@12345");
	}

	@StepName("Enter Basic Details (Auto-generated Code)")
	public void enterBasicDetails(String name, String domain, String industry, String phone, String email, String address) {
		enterBasicDetails(name, null, domain, industry, phone, email, address);
	}

	@StepName("Click Next Wizard Step")
	public void clickNext() {
		clickWizardNext();
	}

	@StepName("Configure License")
	public void configureLicense(String expiry, int users, int devices) {
		try {
			selectConfigureLicense();
			enterMaxActiveUsers(String.valueOf(users));
			enterMaxActiveDevices(String.valueOf(devices));
		} catch (Exception e) {
			selectStartWithTrial();
		}
	}

	@StepName("Upload KYC Documents")
	public void uploadKYCDocuments(String cinPath, String gstPath, String panPath) {
		try {
			uploadCinDocument(cinPath);
			uploadGstDocument(gstPath);
			uploadPanDocument(panPath);
		} catch (Exception ignored) {}
	}

	@StepName("Upload Branding Files")
	public void uploadBrandingFiles(String logoPath, String faviconPath) {
		try {
			uploadOrganisationLogo(logoPath);
			uploadFavicon(faviconPath);
		} catch (Exception ignored) {}
	}

	@StepName("Configure Portal & Branding: {0}")
	public void configurePortalAndBranding(String portalName, String logoPath, String faviconPath, String primaryColor, String sidebarStyle, String navColor) {
		// 0. Scroll to Portal & Branding Configuration section so cards clear the sticky footer
		try {
			By sectionBy = By.xpath("//*[self::h2 or self::h3 or self::p][contains(normalize-space(),'Portal & Branding Configuration')]");
			WebElement section = waitUtils.waitForVisibility(sectionBy);
			waitUtils.scrollIntoView(section);
		} catch (Exception ignored) {}

		// 1. Select Available Portal by card title only (NOT description, so "Default Template" with desc "Standard Client Portal" and Guid.Empty is skipped)
		String safePortal = portalName == null ? "client portal" : portalName.replace("'", "").trim().toLowerCase();
		String compactPortal = safePortal.replace(" ", "");
		By portalCardLocator = By.xpath(
				"//button[@type='button' and .//p[contains(@class,'font-semibold') and (translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + safePortal + "' or translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + compactPortal + "')]]");
		By fallbackPortalCardLocator = By.xpath(
				"//button[@type='button' and .//p[contains(@class,'font-semibold') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + safePortal + "') and not(contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'default'))]]");
		try {
			waitUtils.waitUntil(d -> !d.findElements(portalCardLocator).isEmpty() || !d.findElements(fallbackPortalCardLocator).isEmpty(), 10);
			List<WebElement> portals = driver.findElements(portalCardLocator);
			if (portals.isEmpty()) {
				portals = driver.findElements(fallbackPortalCardLocator);
			}
			if (!portals.isEmpty()) {
				WebElement card = portals.get(0);
				waitUtils.scrollIntoView(card);
				waitUtils.waitForClickable(card);
				try {
					card.click();
				} catch (Exception e) {
					clickUsingJS(card);
				}
			}
		} catch (Exception ignored) {}

		// 2. Click Continue through Step 1 (Product) and Step 2 (Template Selection -> FormVariantSelector)
		for (int step = 0; step < 2; step++) {
			try {
				if (step == 1) {
					List<WebElement> variantCards = driver.findElements(By.xpath("//div[contains(@class,'grid-cols-2') and contains(@class,'max-w-md')]//button[@type='button']"));
					if (!variantCards.isEmpty() && variantCards.get(0).isDisplayed()) {
						waitUtils.scrollIntoView(variantCards.get(0));
						try {
							variantCards.get(0).click();
						} catch (Exception e) {
							clickUsingJS(variantCards.get(0));
						}
					}
				}
				By continueBtnLocator = By.xpath("//button[normalize-space()='Continue' and not(@disabled)]");
				List<WebElement> continueBtns = driver.findElements(continueBtnLocator);
				if (continueBtns.isEmpty()) {
					waitUtils.waitUntil(d -> !d.findElements(continueBtnLocator).isEmpty(), 5);
					continueBtns = driver.findElements(continueBtnLocator);
				}
				if (!continueBtns.isEmpty() && continueBtns.get(0).isDisplayed()) {
					WebElement btn = continueBtns.get(0);
					waitUtils.scrollIntoView(btn);
					try {
						btn.click();
					} catch (Exception e) {
						clickUsingJS(btn);
					}
				} else {
					break;
				}
			} catch (Exception ignored) {
				break;
			}
		}

		// 3. Upload Logo & Favicon in Assets (use absolute paths) and wait for upload toasts to clear
		try {
			if (logoPath != null && !logoPath.isEmpty()) {
				java.io.File lf = new java.io.File(logoPath);
				if (lf.exists()) {
					uploadOrganisationLogo(lf.getAbsolutePath());
				}
			}
			if (faviconPath != null && !faviconPath.isEmpty()) {
				java.io.File ff = new java.io.File(faviconPath);
				if (ff.exists()) {
					uploadFavicon(ff.getAbsolutePath());
				}
			}
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {}

		// 4. Primary Color
		try {
			if (primaryColor != null && !primaryColor.isEmpty()) {
				By primaryColorInputLocator = By.xpath("//input[@name='primaryColor' or @type='color' or contains(@placeholder,'#')]");
				List<WebElement> colorInputs = driver.findElements(primaryColorInputLocator);
				if (!colorInputs.isEmpty() && colorInputs.get(0).isDisplayed()) {
					colorInputs.get(0).clear();
					colorInputs.get(0).sendKeys(primaryColor);
				}
			}
		} catch (Exception ignored) {}

		// 5. Sidebar Style
		try {
			if (sidebarStyle != null && !sidebarStyle.isEmpty()) {
				By sidebarLocator = By.xpath("//button[contains(.,'" + sidebarStyle + "') or contains(@title,'" + sidebarStyle + "')] | //div[contains(@class,'card') and contains(.,'" + sidebarStyle + "')]");
				List<WebElement> sidebarBtns = driver.findElements(sidebarLocator);
				if (!sidebarBtns.isEmpty() && sidebarBtns.get(0).isDisplayed()) {
					sidebarBtns.get(0).click();
				}
			}
		} catch (Exception ignored) {}

		// 6. Navigation Colors
		try {
			if (navColor != null && !navColor.isEmpty()) {
				By navColorInputLocator = By.xpath("//input[@name='navColor' or @name='navigationColor' or contains(@placeholder,'#')][last()]");
				List<WebElement> navColorInputs = driver.findElements(navColorInputLocator);
				if (!navColorInputs.isEmpty() && navColorInputs.get(0).isDisplayed()) {
					navColorInputs.get(0).clear();
					navColorInputs.get(0).sendKeys(navColor);
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Click Submit Organization")
	public void clickSubmit() {
		clickCreateOrganization();
	}

	// =========================================================================
	// Post-Creation Success Modal Methods
	// =========================================================

	@StepName("Verify Success Modal Displayed")
	public boolean isSuccessModalDisplayed() {
		try {
			waitUtils.waitForVisibility(successModalTitle);
			return successModalTitle.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click Copy Licence Key")
	public void clickCopyLicenceKey() {
		waitElementToBeClickable(copyLicenseKeyButton);
		copyLicenseKeyButton.click();
	}

	@StepName("Click Continue to Organisation from Modal")
	public void clickContinueToOrganization() {
		waitElementToBeClickable(continueToOrgButton);
		continueToOrgButton.click();
	}

	@StepName("Click Go to Organisations List from Modal")
	public void clickGoToOrganizationsList() {
		waitElementToBeClickable(goToOrgsListButton);
		goToOrgsListButton.click();
		waitUtils.waitUntil(d -> !d.getCurrentUrl().contains("/create"), 10);
	}

	@StepName("Click Go to Organisations List (Alias)")
	public void clickGoToOrgsList() {
		clickGoToOrganizationsList();
	}

	@StepName("Close Success Modal")
	public void clickCloseSuccessModal() {
		try {
			WebElement closeBtn = driver.findElement(By.xpath("//div[@role='dialog']//button[@aria-label='Close' or normalize-space()='Close' or contains(@class,'close')]"));
			waitElementToBeClickable(closeBtn);
			closeBtn.click();
		} catch (Exception ignored) {
			try { clickGoToOrganizationsList(); } catch (Exception ignore) {}
		}
	}

	// =========================================================================
	// Manage Organization Tabs
	// =========================================================================

	@StepName("Open First Organization in Manage Mode")
	public boolean openFirstOrganizationManage() {
		try {
			clearSearch();

			waitUtils.waitUntil(d -> {
				List<WebElement> rows = d.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]"));
				return !rows.isEmpty() && rows.get(0).isDisplayed();
			});
			List<WebElement> rows = driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]"));
			if (rows.isEmpty()) {
				return false;
			}
			WebElement firstRow = rows.get(0);
			waitUtils.scrollIntoView(firstRow);

			try {
				WebElement nameCell = firstRow.findElement(By.xpath("./td[1]"));
				waitElementToBeClickable(nameCell);
				nameCell.click();
			} catch (Exception clickErr) {
				try {
					clickUsingJS(firstRow);
				} catch (Exception jsErr) {
					WebElement actionMenu = firstRow.findElement(By.xpath(".//button[.//svg[contains(@class,'lucide-more-horizontal')]] | .//td[last()]//button"));
					waitUtils.waitForClickable(actionMenu);
					actionMenu.click();
					By manageBy = By.xpath("//div[contains(@class,'fixed')]//button[normalize-space()='Manage'] | //*[@role='menuitem' and contains(normalize-space(),'Manage')]");
					waitUtils.waitForClickable(manageBy);
					driver.findElement(manageBy).click();
				}
			}
			waitUtils.waitForUrlContains("/manage");
			waitUtils.waitForVisibility(overviewTab);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click Back to Organizations")
	public void clickBackToOrganizations() {
		try {
			waitElementToBeClickable(backToOrganizationsButton);
			backToOrganizationsButton.click();
		} catch (Exception e) {
			clickUsingJS(backToOrganizationsButton);
		}
		waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/super-admin/organizations") && !d.getCurrentUrl().contains("/manage"));
		try {
			waitUtils.waitForVisibility(organizationSearch);
		} catch (Exception ignored) {
		}
	}

	private void clickManageTab(By tabBy) {
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.scrollIntoView(tab);
		try {
			waitUtils.waitForClickable(tabBy);
			driver.findElement(tabBy).click();
		} catch (Exception e) {
			clickUsingJS(driver.findElement(tabBy));
		}
	}

	@StepName("Click Overview Tab")
	public void clickOverviewTab() {
		recoverFromErrorBoundaryIfPresent();
		clickManageTab(OVERVIEW_TAB_BY);
	}

	@StepName("Click Admin Users Tab")
	public void clickAdminUsersTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Admin Users']"));
	}

	@StepName("Click Branding Tab")
	public void clickBrandingTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Branding']"));
	}

	@StepName("Click Security Tab")
	public void clickSecurityTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Security']"));
	}

	@StepName("Click Offline Config Tab")
	public void clickOfflineConfigTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Offline Config']"));
	}

	@StepName("Click License & Tokens Tab")
	public void clickLicenseAndTokensTab() {
		clickManageTab(By.xpath("//button[contains(text(),'License & Devices') or contains(text(),'Licence & Devices') or contains(text(),'License & Tokens') or contains(text(),'Licence & Tokens')]"));
	}

	@StepName("Click Storage Tab")
	public void clickStorageTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Storage']"));
	}

	@StepName("Click Notifications Tab")
	public void clickNotificationsTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Notifications']"));
	}

	@StepName("Click Activity Logs Tab")
	public void clickActivityLogsTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Activity Logs']"));
	}

	@StepName("Click Assigned Modules Tab")
	public void clickAssignedModulesTab() {
		clickManageTab(By.xpath("//button[normalize-space()='Assigned Modules']"));
	}

	@StepName("Click Licence Tab")
	public void clickLicenceTab() {
		waitUtils.scrollIntoView(licenceTab);
		try {
			waitElementToBeClickable(licenceTab);
			licenceTab.click();
		} catch (Exception e) {
			clickUsingJS(licenceTab);
		}
	}

	@StepName("Click Devices Tab")
	public void clickDevicesTab() {
		waitUtils.scrollIntoView(devicesTab);
		try {
			waitElementToBeClickable(devicesTab);
			devicesTab.click();
		} catch (Exception e) {
			clickUsingJS(devicesTab);
		}
	}

	@StepName("Click Billing Tab")
	public void clickBillingTab() {
		waitUtils.scrollIntoView(billingTab);
		try {
			waitElementToBeClickable(billingTab);
			billingTab.click();
		} catch (Exception e) {
			clickUsingJS(billingTab);
		}
	}

	public boolean isOverviewTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h3[contains(text(),'Organisation Details') or contains(text(),'Organization Details') or contains(text(),'Client Onboarding Details')] | //p[text()='USERS']")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isAdminUsersTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//button[contains(.,'Create Admin')] | //input[contains(@placeholder,'Search by name or email')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isBrandingTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h3[contains(text(),'Primary Color') or contains(text(),'Navigation Colors') or contains(text(),'Sidebar Style') or contains(text(),'Logo Size')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isSecurityTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h2[contains(text(),'Basic Security')] | //p[contains(text(),'Session Timeout')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isOfflineConfigTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h3[contains(text(),'Offline Portal')] | //*[contains(text(),'Enable Offline Portal') or contains(text(),'Desktop App') or contains(text(),'Android App')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isLicenseAndTokensTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//button[normalize-space()='Licence' or normalize-space()='License'] | //button[normalize-space()='Devices']")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isStorageTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h2[contains(text(),'Storage Usage Summary')] | //*[contains(text(),'Storage Usage')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isNotificationsTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//h2[contains(text(),'Notifications')] | //*[contains(text(),'Enable Notifications')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isActivityLogsTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//input[contains(@placeholder,'User, action, entity, IP')] | //button[contains(.,'All Actions') or contains(.,'Action Type')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	public boolean isAssignedModulesTabLoaded() {
		try {
			return waitUtils.waitUntil(d -> !d.findElements(By.xpath("//button[contains(.,'Assign Modules') or contains(@aria-label,'Assign') or normalize-space()='Assign'] | //*[contains(text(),'No modules assigned yet')] | //*[contains(text(),'Simulation Type')]")).isEmpty());
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Open Create Admin Modal")
	public void openCreateAdminModal() {
		waitUtils.scrollIntoView(createAdminButton);
		waitElementToBeClickable(createAdminButton);
		createAdminButton.click();
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@placeholder='Full name']"));
	}

	@StepName("Close Create Admin Modal")
	public void closeCreateAdminModal() {
		WebElement cancelBtn = driver.findElement(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']"));
		waitElementToBeClickable(cancelBtn);
		cancelBtn.click();
		waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
	}

	@StepName("Open Assign Modules Modal")
	public void openAssignModulesModal() {
		waitUtils.scrollIntoView(assignModulesButton);
		waitElementToBeClickable(assignModulesButton);
		assignModulesButton.click();
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']"));
	}

	@StepName("Close Assign Modules Modal")
	public void closeAssignModulesModal() {
		WebElement cancelBtn = driver.findElement(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']"));
		waitElementToBeClickable(cancelBtn);
		cancelBtn.click();
		waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
	}

	// =========================================================================
	// 12. Organization & Associated Tabs Edit Functionality
	// =========================================================================

	// --- 12.1 Overview Tab / Direct Organization Edit ---

	@StepName("Open Edit Organization from Overview")
	public void openEditOrganizationFromOverview() {
		By editBtnLocator = By.xpath(
				"//button[not(ancestor::table) and (normalize-space()='Edit' or contains(.,'Edit Organisation') or contains(.,'Edit Organization') or contains(.,'Edit Details') or contains(@title,'Edit Organisation') or contains(@title,'Edit Organization'))]");
		waitUtils.waitForClickable(editBtnLocator);
		WebElement editBtn = driver.findElement(editBtnLocator);
		waitUtils.scrollIntoView(editBtn);
		editBtn.click();
		// OverviewTab toggles inline edit mode (Cancel/Save buttons) rather than opening a modal
		By editStateLocator = By.xpath("//div[@role='dialog'] | //button[not(ancestor::table) and (normalize-space()='Cancel' or normalize-space()='Save')]");
		waitUtils.waitForVisibility(editStateLocator);
	}

	@StepName("Is Edit Organization Mode or Modal Displayed")
	public boolean isEditOrganizationModalDisplayed() {
		return !driver.findElements(By.xpath(
				"//div[@role='dialog']//h3[contains(text(),'Edit') or contains(text(),'Organisation') or contains(text(),'Organization')] | //button[not(ancestor::table) and normalize-space()='Cancel']")).isEmpty();
	}

	@StepName("Edit Organization Details: Name={0}, Industry={1}")
	public void editOrganizationDetails(String newName, String newIndustry, String newCountry, String newTimezone) {
		try {
			if (newName != null && !newName.isEmpty()) {
				WebElement nameInput = driver.findElement(By.xpath("//div[@role='dialog']//input[@placeholder='e.g. Schneider Electric or SCHNEIDER' or @name='orgName' or @name='name']"));
				nameInput.clear();
				nameInput.sendKeys(newName);
			}
			if (newIndustry != null && !newIndustry.isEmpty()) {
				selectOrAddIndustry(newIndustry);
			}
			if (newCountry != null && !newCountry.isEmpty()) {
				selectCountry(newCountry);
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Organization Edit Changes")
	public void saveOrganizationEdit() {
		By saveBtnLocator = By.xpath("//div[@role='dialog']//button[contains(.,'Save Changes') or contains(.,'Save') or contains(.,'Update')]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
		waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
	}

	@StepName("Cancel Organization Edit")
	public void cancelOrganizationEdit() {
		try {
			By modalCancelBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']");
			List<WebElement> modalCancel = driver.findElements(modalCancelBy);
			if (!modalCancel.isEmpty() && modalCancel.get(0).isDisplayed()) {
				waitUtils.waitForClickable(modalCancelBy);
				driver.findElement(modalCancelBy).click();
				waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
				return;
			}
			By inlineCancelBy = By.xpath("//button[not(ancestor::table) and normalize-space()='Cancel']");
			List<WebElement> inlineCancel = driver.findElements(inlineCancelBy);
			if (!inlineCancel.isEmpty() && inlineCancel.get(0).isDisplayed()) {
				waitUtils.waitForClickable(inlineCancelBy);
				driver.findElement(inlineCancelBy).click();
			}
		} catch (Exception ignored) {}
	}

	// --- 12.2 Admin Users Tab Edit ---

	@StepName("Open First Admin User for Edit")
	public boolean openFirstAdminUserEdit() {
		try {
			By editAdminLocator = By.xpath("//table//tbody//tr[count(td) > 1]//button[contains(.,'Edit') or @title='Edit' or .//*[local-name()='svg' and contains(@class,'lucide-pencil')]][1]");
			List<WebElement> editBtns = driver.findElements(editAdminLocator);
			if (!editBtns.isEmpty() && editBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(editBtns.get(0));
				editBtns.get(0).click();
				waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
				return true;
			}
		} catch (Exception e) {}
		return false;
	}

	@StepName("Edit Admin User Details: Name={0}, Phone={1}")
	public void editAdminUserDetails(String updatedFullName, String updatedPhone) {
		try {
			if (updatedFullName != null && !updatedFullName.isEmpty()) {
				WebElement nameInput = driver.findElement(By.xpath("//div[@role='dialog']//input[@placeholder='Full name' or @name='fullName' or @name='name']"));
				nameInput.clear();
				nameInput.sendKeys(updatedFullName);
			}
			if (updatedPhone != null && !updatedPhone.isEmpty()) {
				WebElement phoneInput = driver.findElement(By.xpath("//div[@role='dialog']//input[@type='tel' or contains(@placeholder,'9876543210') or @name='phone']"));
				phoneInput.clear();
				phoneInput.sendKeys(updatedPhone);
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Admin User Edit")
	public void saveAdminUserEdit() {
		By saveBtnLocator = By.xpath("//div[@role='dialog']//button[contains(.,'Save') or contains(.,'Update')]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
		waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
	}

	// --- 12.3 Branding Tab Edit ---

	@StepName("Edit Branding Configuration: PrimaryColor={0}, SidebarStyle={1}, NavColor={2}")
	public void editBrandingConfiguration(String newPrimaryColor, String newSidebarStyle, String newNavColor, String newLogoPath) {
		try {
			if (newPrimaryColor != null && !newPrimaryColor.isEmpty()) {
				By primaryColorLocator = By.xpath("//input[@name='primaryColor' or @type='color' or contains(@placeholder,'#')]");
				List<WebElement> colorInputs = driver.findElements(primaryColorLocator);
				if (!colorInputs.isEmpty() && colorInputs.get(0).isDisplayed()) {
					colorInputs.get(0).clear();
					colorInputs.get(0).sendKeys(newPrimaryColor);
				}
			}
			if (newSidebarStyle != null && !newSidebarStyle.isEmpty()) {
				By sidebarLocator = By.xpath("//button[contains(.,'" + newSidebarStyle + "') or contains(@title,'" + newSidebarStyle + "')] | //div[contains(@class,'card') and contains(.,'" + newSidebarStyle + "')]");
				List<WebElement> sidebarBtns = driver.findElements(sidebarLocator);
				if (!sidebarBtns.isEmpty() && sidebarBtns.get(0).isDisplayed()) {
					sidebarBtns.get(0).click();
				}
			}
			if (newNavColor != null && !newNavColor.isEmpty()) {
				By navColorLocator = By.xpath("//input[@name='navColor' or @name='navigationColor' or contains(@placeholder,'#')][last()]");
				List<WebElement> navColorInputs = driver.findElements(navColorLocator);
				if (!navColorInputs.isEmpty() && navColorInputs.get(0).isDisplayed()) {
					navColorInputs.get(0).clear();
					navColorInputs.get(0).sendKeys(newNavColor);
				}
			}
			if (newLogoPath != null && !newLogoPath.isEmpty()) {
				uploadOrganisationLogo(newLogoPath);
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Branding Changes")
	public void saveBrandingChanges() {
		By saveBtnLocator = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save Branding') or contains(.,'Update Branding') or (normalize-space()='Save' and not(ancestor::div[@role='dialog']))]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
	}

	// --- 12.4 Security Tab Edit ---

	@StepName("Edit Security Configuration: SessionTimeout={0}, ToggleMFA={1}")
	public void editSecurityConfiguration(String sessionTimeout, boolean toggleMfa) {
		try {
			if (sessionTimeout != null && !sessionTimeout.isEmpty()) {
				By timeoutLocator = By.xpath("//label[contains(text(),'Session Timeout')]/following::button[1] | //select[@name='sessionTimeout'] | //input[@name='sessionTimeout']");
				List<WebElement> timeouts = driver.findElements(timeoutLocator);
				if (!timeouts.isEmpty() && timeouts.get(0).isDisplayed()) {
					timeouts.get(0).click();
					try {
						WebElement option = driver.findElement(By.xpath("//div[@role='option'][contains(.,'" + sessionTimeout + "')] | //button[@role='option'][contains(.,'" + sessionTimeout + "')]"));
						option.click();
					} catch (Exception ignored) {}
				}
			}
			if (toggleMfa) {
				By mfaToggleLocator = By.xpath("//button[@role='switch'][preceding::*[contains(text(),'Two-Factor') or contains(text(),'MFA')]] | //input[@type='checkbox'][contains(@name,'mfa') or contains(@id,'mfa')]");
				List<WebElement> mfaToggles = driver.findElements(mfaToggleLocator);
				if (!mfaToggles.isEmpty() && mfaToggles.get(0).isDisplayed()) {
					mfaToggles.get(0).click();
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Security Changes")
	public void saveSecurityChanges() {
		By saveBtnLocator = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save Security') or contains(.,'Save Policies') or (normalize-space()='Save' and not(ancestor::div[@role='dialog']))]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
	}

	// --- 12.5 Offline Config Tab Edit ---

	@StepName("Edit Offline Configuration: EnablePortal={0}, SyncFrequency={1}")
	public void editOfflineConfiguration(boolean enableOfflinePortal, String syncFrequency) {
		try {
			if (enableOfflinePortal) {
				By offlineToggleLocator = By.xpath("//button[@role='switch'][preceding::*[contains(text(),'Offline Portal')]] | //button[contains(.,'Enable Offline Portal')]");
				List<WebElement> toggles = driver.findElements(offlineToggleLocator);
				if (!toggles.isEmpty() && toggles.get(0).isDisplayed()) {
					toggles.get(0).click();
				}
			}
			if (syncFrequency != null && !syncFrequency.isEmpty()) {
				By syncLocator = By.xpath("//label[contains(text(),'Sync')]/following::button[1] | //select[@name='syncFrequency']");
				List<WebElement> syncs = driver.findElements(syncLocator);
				if (!syncs.isEmpty() && syncs.get(0).isDisplayed()) {
					syncs.get(0).click();
					try {
						WebElement option = driver.findElement(By.xpath("//div[@role='option'][contains(.,'" + syncFrequency + "')] | //button[@role='option'][contains(.,'" + syncFrequency + "')]"));
						option.click();
					} catch (Exception ignored) {}
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Offline Config Changes")
	public void saveOfflineConfigChanges() {
		By saveBtnLocator = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save Offline') or (normalize-space()='Save' and not(ancestor::div[@role='dialog']))]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
	}

	// --- 12.6 License & Tokens Tab Edit ---

	@StepName("Open Edit License Limits Modal")
	public boolean openEditLicenseLimitsModal() {
		try {
			By editLimitsLocator = By.xpath("//button[contains(.,'Change Limits') or contains(.,'Edit Licence') or contains(.,'Edit License') or contains(.,'Edit Limits') or contains(.,'Modify Limits')]");
			List<WebElement> editBtns = driver.findElements(editLimitsLocator);
			if (!editBtns.isEmpty() && editBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(editBtns.get(0));
				editBtns.get(0).click();
				waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
				return true;
			}
		} catch (Exception e) {}
		return false;
	}

	@StepName("Edit License Limits: MaxUsers={0}, MaxDevices={1}")
	public void editLicenseLimits(int maxUsers, int maxDevices) {
		try {
			By userLimitLocator = By.xpath("//div[@role='dialog']//label[contains(text(),'Users')]/following::input[@type='number'][1] | //div[@role='dialog']//input[@name='maxUsers' or @name='userLimit']");
			List<WebElement> userInputs = driver.findElements(userLimitLocator);
			if (!userInputs.isEmpty() && userInputs.get(0).isDisplayed()) {
				userInputs.get(0).clear();
				userInputs.get(0).sendKeys(String.valueOf(maxUsers));
			}

			By deviceLimitLocator = By.xpath("//div[@role='dialog']//label[contains(text(),'Devices')]/following::input[@type='number'][1] | //div[@role='dialog']//input[@name='maxDevices' or @name='deviceLimit']");
			List<WebElement> deviceInputs = driver.findElements(deviceLimitLocator);
			if (!deviceInputs.isEmpty() && deviceInputs.get(0).isDisplayed()) {
				deviceInputs.get(0).clear();
				deviceInputs.get(0).sendKeys(String.valueOf(maxDevices));
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save License Limit Changes")
	public void saveLicenseLimitChanges() {
		By saveBtnLocator = By.xpath("//div[@role='dialog']//button[contains(.,'Save') or contains(.,'Update') or contains(.,'Confirm')]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
		waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
	}

	// --- 12.7 Storage Tab Edit ---

	@StepName("Edit Storage Quota: {0} GB")
	public void editStorageSettings(String quotaGb, boolean autoArchive) {
		try {
			if (quotaGb != null && !quotaGb.isEmpty()) {
				By quotaLocator = By.xpath("//input[@name='storageLimit' or @type='number' or contains(@placeholder,'GB')]");
				List<WebElement> inputs = driver.findElements(quotaLocator);
				if (!inputs.isEmpty() && inputs.get(0).isDisplayed()) {
					inputs.get(0).clear();
					inputs.get(0).sendKeys(quotaGb);
				}
			}
			if (autoArchive) {
				By toggleLocator = By.xpath("//button[@role='switch'][preceding::*[contains(text(),'Auto-Archive')]] | //input[@type='checkbox']");
				List<WebElement> toggles = driver.findElements(toggleLocator);
				if (!toggles.isEmpty() && toggles.get(0).isDisplayed()) {
					toggles.get(0).click();
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Storage Settings")
	public void saveStorageSettings() {
		By saveBtnLocator = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save Storage') or (normalize-space()='Save' and not(ancestor::div[@role='dialog']))]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
	}

	// --- 12.8 Notifications Tab Edit ---

	@StepName("Edit Notification Preferences: Email={0}, InApp={1}")
	public void editNotificationPreferences(boolean emailNotifications, boolean inAppAlerts) {
		try {
			if (emailNotifications) {
				By emailToggle = By.xpath("//button[@role='switch'][preceding::*[contains(text(),'Email')]] | //input[@type='checkbox'][contains(@name,'email')]");
				List<WebElement> toggles = driver.findElements(emailToggle);
				if (!toggles.isEmpty() && toggles.get(0).isDisplayed()) {
					toggles.get(0).click();
				}
			}
			if (inAppAlerts) {
				By inAppToggle = By.xpath("//button[@role='switch'][preceding::*[contains(text(),'In-App') or contains(text(),'Alerts')]] | //input[@type='checkbox'][contains(@name,'inApp')]");
				List<WebElement> toggles = driver.findElements(inAppToggle);
				if (!toggles.isEmpty() && toggles.get(0).isDisplayed()) {
					toggles.get(0).click();
				}
			}
		} catch (Exception ignored) {}
	}

	@StepName("Save Notification Settings")
	public void saveNotificationSettings() {
		By saveBtnLocator = By.xpath("//button[contains(.,'Save Changes') or contains(.,'Save Notifications') or (normalize-space()='Save' and not(ancestor::div[@role='dialog']))]");
		waitUtils.waitForClickable(saveBtnLocator);
		WebElement saveBtn = driver.findElement(saveBtnLocator);
		saveBtn.click();
	}

	// --- 12.9 Assigned Modules Tab Edit (Assign / Unassign) ---

	@StepName("Assign Module to Organization: {0}")
	public void assignModuleToOrganization(String moduleName) {
		openAssignModulesModal();
		try {
			By moduleCheckLocator = By.xpath("//div[@role='dialog']//tr[.//span[contains(text(),'" + moduleName + "')]]//input[@type='checkbox'] | //div[@role='dialog']//button[contains(.,'Select')]");
			List<WebElement> checks = driver.findElements(moduleCheckLocator);
			if (!checks.isEmpty() && checks.get(0).isDisplayed()) {
				checks.get(0).click();
			}
			By assignConfirmBtn = By.xpath("//div[@role='dialog']//button[contains(.,'Assign') or contains(.,'Confirm') or contains(.,'Save')]");
			waitUtils.waitForClickable(assignConfirmBtn);
			driver.findElement(assignConfirmBtn).click();
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception e) {
			closeAssignModulesModal();
		}
	}

	@StepName("Unassign Module from Organization: {0}")
	public boolean unassignModuleFromOrganization(String moduleName) {
		try {
			By unassignBtnLocator = By.xpath("//table//tr[.//span[contains(text(),'" + moduleName + "')] or .//td[contains(.,'" + moduleName + "')]]//button[contains(.,'Remove') or contains(.,'Unassign') or @title='Remove']");
			List<WebElement> unassignBtns = driver.findElements(unassignBtnLocator);
			if (!unassignBtns.isEmpty() && unassignBtns.get(0).isDisplayed()) {
				waitUtils.waitForClickable(unassignBtns.get(0));
				unassignBtns.get(0).click();
				By confirmBtnLocator = By.xpath("//div[contains(@class,'fixed')]//button[contains(.,'Confirm') or contains(.,'Remove') or contains(.,'Unassign')]");
				List<WebElement> confirmBtns = driver.findElements(confirmBtnLocator);
				if (!confirmBtns.isEmpty() && confirmBtns.get(0).isDisplayed()) {
					confirmBtns.get(0).click();
				}
				return true;
			}
		} catch (Exception ignored) {}
		return false;
	}

	@StepName("Verify Organization in List and Associated Tabs: {0}")
	public boolean verifyOrganizationInListAndAssociatedTabs(String orgName) {
		clickOrganizations();
		clickRefresh();
		searchOrganization(orgName);

		String safe = orgName.replace("'", "");
		By rowLocator = By.xpath("//table//tbody//tr[.//p[contains(text(),'" + safe + "')] or .//span[contains(text(),'" + safe + "')] or .//td[contains(.,'" + safe + "')]]");
		boolean found = false;
		try {
			found = waitUtils.waitUntil(d -> {
				try {
					List<WebElement> rows = d.findElements(rowLocator);
					return !rows.isEmpty() && rows.get(0).isDisplayed();
				} catch (org.openqa.selenium.StaleElementReferenceException stale) {
					return false;
				}
			}, 8);
		} catch (Exception ignored) {
		}
		if (!found) {
			return false;
		}

		// Click the Organisation name cell (td[2]) directly so we never hit the external domain <a> link or copy buttons
		By nameCellLocator = By.xpath("//table//tbody//tr[.//p[contains(text(),'" + safe + "')] or .//span[contains(text(),'" + safe + "')] or .//td[contains(.,'" + safe + "')]]/td[2]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				waitForTableToSettle();
				List<WebElement> cells = driver.findElements(nameCellLocator);
				if (!cells.isEmpty() && cells.get(0).isDisplayed()) {
					waitUtils.scrollIntoView(cells.get(0));
					cells.get(0).click();
				} else {
					WebElement row = waitUtils.waitForVisibility(rowLocator);
					waitUtils.scrollIntoView(row);
					row.click();
				}
				break;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 2) throw stale;
			}
		}

		// Wait until Manage Organisation route & Overview tab render (recover if ErrorBoundary appears)
		waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/manage")
				|| !d.findElements(OVERVIEW_TAB_BY).isEmpty()
				|| isErrorBoundaryDisplayed(), 12);
		if (recoverFromErrorBoundaryIfPresent()) {
			waitUtils.waitUntil(d -> !d.findElements(OVERVIEW_TAB_BY).isEmpty(), 12);
		}
		waitUtils.waitForVisibility(OVERVIEW_TAB_BY);

		// Verify all 10 associated tabs and fail if any tab fails to load
		boolean allLoaded = true;
		clickOverviewTab();
		allLoaded &= isOverviewTabLoaded();

		clickAdminUsersTab();
		allLoaded &= isAdminUsersTabLoaded();

		clickBrandingTab();
		allLoaded &= isBrandingTabLoaded();

		clickSecurityTab();
		allLoaded &= isSecurityTabLoaded();

		clickOfflineConfigTab();
		allLoaded &= isOfflineConfigTabLoaded();

		clickLicenseAndTokensTab();
		allLoaded &= isLicenseAndTokensTabLoaded();

		clickStorageTab();
		allLoaded &= isStorageTabLoaded();

		clickNotificationsTab();
		allLoaded &= isNotificationsTabLoaded();

		clickActivityLogsTab();
		allLoaded &= isActivityLogsTabLoaded();

		clickAssignedModulesTab();
		allLoaded &= isAssignedModulesTabLoaded();

		try {
			if (backToOrganizationsButton != null && backToOrganizationsButton.isDisplayed()) {
				waitElementToBeClickable(backToOrganizationsButton);
				backToOrganizationsButton.click();
			}
		} catch (Exception ignored) {}

		return allLoaded;
	}

	@StepName("Check if Organizations Page is Loaded")
	public boolean isPageLoaded() {
		try {
			return driver.getCurrentUrl() != null && driver.getCurrentUrl().contains("/super-admin/organizations");
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check Hosting Tab Existence on Manage Organization Page")
	public boolean isHostingTabPresent() {
		return !driver.findElements(By.xpath("//button[@role='tab' and contains(normalize-space(),'Hosting')]")).isEmpty();
	}

	@StepName("Click Manage RBAC Button in Manage Organization Header")
	public void clickManageRbacButton() {
		By rbacBtnBy = By.xpath("//button[contains(normalize-space(),'Manage RBAC') or contains(normalize-space(),'RBAC')]");
		WebElement btn = waitUtils.waitForVisibility(rbacBtnBy);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		waitUtils.waitForUrlContains("/manage/rbac", 8);
	}

	@StepName("Create Organization Admin User: {0} ({1})")
	public ToastResponse createAdminUser(String fullName, String email, String phone, String password) {
		clickAdminUsersTab();
		openCreateAdminModal();
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@placeholder='Full name' or @name='fullName' or contains(@placeholder,'name')]"));
		clearAndType(nameInput, fullName);
		if (phone != null && !phone.isBlank()) {
			List<WebElement> phoneInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='tel' or @name='phone']"));
			if (!phoneInputs.isEmpty()) clearAndType(phoneInputs.get(0), phone);
		}
		WebElement emailInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='email' or @name='email']"));
		clearAndType(emailInput, email);
		if (password != null && !password.isBlank()) {
			List<WebElement> pwdInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='password' or @name='password']"));
			if (!pwdInputs.isEmpty()) clearAndType(pwdInputs.get(0), password);
		}
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save' or contains(normalize-space(),'Add')]"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Toggle Offline Download Switch: {0}")
	public void setOfflineDownloadSwitch(String labelText, boolean enable) {
		clickOfflineConfigTab();
		String safe = labelText.replace("'", "");
		By switchBy = By.xpath("//*[contains(normalize-space(),'" + safe + "')]/ancestor::div[contains(@class,'flex') or contains(@class,'justify-between')][1]//button[@role='switch']");
		WebElement sw = waitUtils.waitForVisibility(switchBy);
		boolean current = "true".equalsIgnoreCase(sw.getAttribute("aria-checked"));
		if (current != enable) {
			clickUsingJS(sw);
		}
	}

	@StepName("Toggle Offline Master Visibility: {0}")
	public void setOfflineMasterVisibility(String masterLabel, boolean visible) {
		setOfflineDownloadSwitch(masterLabel, visible);
	}

	@StepName("Toggle Profile Photos Policy on Security Tab")
	public void setProfilePhotosAllowed(boolean allow) {
		clickSecurityTab();
		By switchBy = By.xpath("//*[contains(normalize-space(),'Profile photo') or contains(normalize-space(),'Profile Photo')]/ancestor::div[contains(@class,'flex') or contains(@class,'justify-between')][1]//button[@role='switch']");
		WebElement sw = waitUtils.waitForVisibility(switchBy);
		boolean current = "true".equalsIgnoreCase(sw.getAttribute("aria-checked"));
		if (current != allow) {
			clickUsingJS(sw);
		}
	}

	@StepName("Delete Organization Admin User: {0}")
	public ToastResponse deleteAdminUser(String adminEmailOrName) {
		clickAdminUsersTab();
		String safe = adminEmailOrName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or @aria-label='Actions']");
		clickUsingJS(waitUtils.waitForVisibility(menuBtnBy));
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//*[@role='menuitem' and (contains(normalize-space(),'Delete') or contains(normalize-space(),'Remove'))]")));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Configure Microsoft SSO Settings on Security Tab")
	public ToastResponse configureMicrosoftSso(boolean enable, String tenantId) {
		clickSecurityTab();
		List<WebElement> switches = driver.findElements(By.xpath("//*[.//*[contains(normalize-space(),'Microsoft')]]//*[@role='switch']"));
		if (!switches.isEmpty()) {
			boolean current = "true".equals(switches.get(0).getAttribute("aria-checked"));
			if (current != enable) {
				clickUsingJS(switches.get(0));
			}
		}
		if (tenantId != null && !tenantId.isEmpty()) {
			List<WebElement> tenantInputs = driver.findElements(By.xpath("//*[.//*[contains(normalize-space(),'Microsoft')]]//input[@type='text' or not(@type)]"));
			if (!tenantInputs.isEmpty()) {
				clearAndType(tenantInputs.get(0), tenantId);
			}
		}
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//*[.//*[contains(normalize-space(),'Microsoft')]]//button[normalize-space()='Save' or contains(normalize-space(),'Save')]"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
