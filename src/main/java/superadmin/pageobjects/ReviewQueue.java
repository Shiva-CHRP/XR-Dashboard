package superadmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class ReviewQueue extends AbstractComponent {

	public ReviewQueue(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// =========================================================================
	// 1. Navigation & Header
	// =========================================================================

	@FindBy(xpath = "//a[@href='/super-admin/modules/review']")
	private WebElement reviewQueueMenu;

	@FindBy(xpath = "//h1[contains(text(),'Module Review') or contains(text(),'Review Queue')]")
	private WebElement pageTitle;

	@FindBy(xpath = "//button[contains(.,'Refresh')]")
	private WebElement refreshButton;

	// =========================================================================
	// 2. KPI StatCards
	// =========================================================================

	@FindBy(xpath = "//div[contains(@class,'TitanCard') or contains(@class,'bg-titan-card')][.//p[text()='Pending Review'] or .//div[contains(text(),'Pending Review')]]")
	private WebElement pendingReviewCard;

	@FindBy(xpath = "//div[contains(@class,'TitanCard') or contains(@class,'bg-titan-card')][.//p[contains(text(),'Overdue')] or .//div[contains(text(),'Overdue')]]")
	private WebElement overdueCard;

	@FindBy(xpath = "//div[contains(@class,'TitanCard') or contains(@class,'bg-titan-card')][.//p[text()='Approved'] or .//div[contains(text(),'Approved')]]")
	private WebElement approvedCard;

	@FindBy(xpath = "//div[contains(@class,'TitanCard') or contains(@class,'bg-titan-card')][.//p[text()='Rejected'] or .//div[contains(text(),'Rejected')]]")
	private WebElement rejectedCard;

	// =========================================================================
	// 3. Search & Filters
	// =========================================================================

	@FindBy(xpath = "//input[contains(@placeholder,'Search by module name') or contains(@placeholder,'Search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//div[contains(@class,'FilterBar')]//button[contains(@class,'rounded-md') and .//span[contains(text(),'Status') or contains(text(),'Pending') or contains(text(),'Approved') or contains(text(),'Rejected')]] | //select[.//option[contains(text(),'Status')]]")
	private WebElement statusFilterTrigger;

	@FindBy(xpath = "//div[contains(@class,'FilterBar')]//button[contains(@class,'rounded-md') and .//span[contains(text(),'Platform')]] | //select[.//option[contains(text(),'Platform')]]")
	private WebElement platformFilterTrigger;

	// =========================================================================
	// 4. Table Elements
	// =========================================================================

	@FindBy(xpath = "//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]")
	private List<WebElement> tableRows;

	// =========================================================================
	// 5. Review Detail Page Elements (/super-admin/modules/review/:versionId)
	// =========================================================================

	@FindBy(xpath = "//button[contains(.,'Back to Review Queue') or contains(.,'Back to Queue')]")
	private WebElement backToQueueButton;

	@FindBy(xpath = "//h1")
	private WebElement detailModuleTitle;

	private static final By DETAIL_STATUS_BADGE_BY = By.xpath(
			"//h1/following-sibling::span[1] | //div[contains(@class,'flex')]//span[contains(@class,'rounded-full') and (contains(normalize-space(),'Pending') or contains(normalize-space(),'Approved') or contains(normalize-space(),'Rejected') or contains(normalize-space(),'Archived'))]");

	@FindBy(xpath = "//h1/following-sibling::span[1] | //div[contains(@class,'flex')]//span[contains(@class,'rounded-full') and (contains(normalize-space(),'Pending') or contains(normalize-space(),'Approved') or contains(normalize-space(),'Rejected') or contains(normalize-space(),'Archived'))]")
	private WebElement detailStatusBadge;

	@FindBy(xpath = "//h2[contains(text(),'Module Overview')]/following-sibling::p")
	private WebElement detailDescription;

	@FindBy(xpath = "//p[text()='VERSION']/following-sibling::div//span")
	private WebElement detailVersion;

	@FindBy(xpath = "//p[text()='SIMULATION TYPE']/following-sibling::div")
	private WebElement detailSimulationType;

	@FindBy(xpath = "//p[text()='FILE TYPE']/following-sibling::div//span")
	private WebElement detailFileType;

	@FindBy(xpath = "//p[text()='DEVELOPER']/following-sibling::div//span[contains(@class,'text-sm')]")
	private WebElement detailDeveloper;

	@FindBy(xpath = "//p[text()='ORGANISATION']/following-sibling::div//span[contains(@class,'text-sm')]")
	private WebElement detailOrganisation;

	@FindBy(xpath = "//p[text()='FILE SIZE']/following-sibling::div")
	private WebElement detailFileSize;

	@FindBy(xpath = "//button[contains(.,'Download') or .//*[local-name()='svg' and contains(@class,'lucide-download')]]")
	private WebElement downloadModuleButton;

	// Decision Card (Right Panel)
	@FindBy(xpath = "//textarea[contains(@placeholder,'Describe the reason for your decision')]")
	private WebElement decisionRationaleTextarea;

	@FindBy(xpath = "//button[contains(normalize-space(),'Approve') and not(contains(normalize-space(),'Approve & Assign'))]")
	private WebElement approveButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Reject') and not(contains(normalize-space(),'Confirm Rejection'))]")
	private WebElement rejectButton;

	// Decision Confirmation Modal
	@FindBy(xpath = "//div[@role='dialog']//h2 | //div[@role='dialog']//h3 | //div[contains(@class,'fixed')]//h2")
	private WebElement modalTitle;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Cancel'] | //div[contains(@class,'fixed')]//button[normalize-space()='Cancel']")
	private WebElement modalCancelButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Approve & Assign' or normalize-space()='Confirm Rejection'] | //div[contains(@class,'fixed')]//button[normalize-space()='Approve & Assign' or normalize-space()='Confirm Rejection']")
	private WebElement modalConfirmButton;

	// =========================================================================
	// Action Methods: Navigation & KPI Cards
	// =========================================================================

	@StepName("Click on the Review Queue")
	public void clickReviewQueue() {
		waitElementToBeClickable(reviewQueueMenu);
		reviewQueueMenu.click();
	}

	@StepName("Click Refresh Button")
	public void clickRefresh() {
		waitElementToBeClickable(refreshButton);
		refreshButton.click();
	}

	@StepName("Click Pending Review KPI Card")
	public void clickPendingReviewCard() {
		waitElementToBeClickable(pendingReviewCard);
		pendingReviewCard.click();
	}

	@StepName("Click Overdue KPI Card")
	public void clickOverdueCard() {
		waitElementToBeClickable(overdueCard);
		overdueCard.click();
	}

	@StepName("Click Approved KPI Card")
	public void clickApprovedCard() {
		waitElementToBeClickable(approvedCard);
		approvedCard.click();
	}

	@StepName("Click Rejected KPI Card")
	public void clickRejectedCard() {
		waitElementToBeClickable(rejectedCard);
		rejectedCard.click();
	}

	@StepName("Get Pending Review Count")
	public String getPendingReviewCount() {
		return pendingReviewCard.getText();
	}

	@StepName("Get Pending Review Count as Integer")
	public int getPendingReviewCountInt() {
		try {
			waitUtils.waitForVisibility(pendingReviewCard);
			String text = pendingReviewCard.getText().replaceAll("[^0-9]", "").trim();
			return text.isEmpty() ? 0 : Integer.parseInt(text);
		} catch (Exception e) {
			return 0;
		}
	}

	@StepName("Get Approved Count")
	public String getApprovedCount() {
		return approvedCard.getText();
	}

	@StepName("Get Approved Count as Integer")
	public int getApprovedCountInt() {
		try {
			waitUtils.waitForVisibility(approvedCard);
			String text = approvedCard.getText().replaceAll("[^0-9]", "").trim();
			return text.isEmpty() ? 0 : Integer.parseInt(text);
		} catch (Exception e) {
			return 0;
		}
	}

	@StepName("Get Rejected Count")
	public String getRejectedCount() {
		return rejectedCard.getText();
	}

	@StepName("Get Rejected Count as Integer")
	public int getRejectedCountInt() {
		try {
			waitUtils.waitForVisibility(rejectedCard);
			String text = rejectedCard.getText().replaceAll("[^0-9]", "").trim();
			return text.isEmpty() ? 0 : Integer.parseInt(text);
		} catch (Exception e) {
			return 0;
		}
	}

	// =========================================================================
	// Action Methods: Search & Filters
	// =========================================================================

	@StepName("Search Module by Name: {0}")
	public void searchModule(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		if (query != null && !query.isEmpty()) {
			searchInput.sendKeys(query);
		}
		waitForLoadingToComplete();
	}

	@StepName("Filter Review Queue by Status")
	public void filterByStatus(String status) {
		selectDropdownOption(statusFilterTrigger, status);
	}

	@StepName("Filter Review Queue by Platform")
	public void filterByPlatform(String platform) {
		selectDropdownOption(platformFilterTrigger, platform);
	}

	// =========================================================================
	// Action Methods: Queue Table
	// =========================================================================

	@StepName("Get Total Row Count in Review Queue Table")
	public int getRowCount() {
		return tableRows.size();
	}

	@StepName("Verify Module Present in Review Queue: {0}")
	public boolean isModulePresent(String moduleName) {
		try {
			searchModule(moduleName);
			By rowLocator = By.xpath("//table//tbody//tr[.//span[contains(text(),'" + moduleName + "')] or .//td[contains(.,'" + moduleName + "')]]");
			WebElement row = waitUtils.waitForVisibility(rowLocator);
			return row.isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Module Present in Queue (Alias): {0}")
	public boolean isModulePresentInQueue(String moduleName) {
		return isModulePresent(moduleName);
	}

	@StepName("Open Review Detail for Module Name: {0}")
	public boolean openReviewDetailForModule(String moduleName) {
		try {
			searchModule(moduleName);
			By rowLocator = By.xpath("//table//tbody//tr[.//span[contains(text(),'" + moduleName + "')] or .//td[contains(.,'" + moduleName + "')]]");
			WebElement row = waitUtils.waitForVisibility(rowLocator);
			List<WebElement> actionBtns = row.findElements(By.xpath(".//button[contains(.,'Review') or contains(.,'View')]"));
			if (!actionBtns.isEmpty()) {
				waitUtils.waitForClickable(actionBtns.get(0));
				clickUsingJS(actionBtns.get(0));
			} else {
				waitUtils.waitForClickable(row);
				clickUsingJS(row);
			}
			waitUtils.waitForUrlContains("/modules/review/");
			waitUtils.waitForVisibility(backToQueueButton);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click on Module Row for Review: {0}")
	public void clickModuleForReview(String moduleName) {
		openReviewDetailForModule(moduleName);
	}

	@StepName("Get Module Status from Table Row")
	public String getModuleStatus(String moduleName) {
		try {
			WebElement statusBadge = driver.findElement(By.xpath(
					"//tr[.//span[contains(text(),'" + moduleName + "')] or .//td[contains(.,'" + moduleName + "')]]//span[contains(@class,'StatusBadge') or contains(@class,'rounded-full')]"));
			return statusBadge.getText().trim();
		} catch (Exception e) {
			return "";
		}
	}

	// =========================================================================
	// Action Methods: Review Detail Page & Decisions
	// =========================================================================

	public void waitForLoadingToComplete() {
		try {
			By loader = By.xpath("//div[contains(@class,'animate-spin') or contains(@class,'PageLoader')]");
			waitUtils.waitForInvisibility(loader);
		} catch (Exception ignored) {}
	}

	@StepName("Click Back to Review Queue")
	public void clickBackToQueue() {
		try {
			waitUtils.waitForClickable(backToQueueButton);
			clickUsingJS(backToQueueButton);
		} catch (Exception e) {
			clickUsingJS(reviewQueueMenu);
		}
		try {
			waitUtils.waitUntil(d -> !d.getCurrentUrl().matches(".*/modules/review/.+"));
		} catch (Exception e) {
			clickUsingJS(reviewQueueMenu);
			waitUtils.waitUntil(d -> !d.getCurrentUrl().matches(".*/modules/review/.+"));
		}
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Get Detail Page Module Title")
	public String getDetailModuleTitle() {
		WebElement title = waitUtils.waitForVisibility(By.xpath("//h1"));
		return title.getText().trim();
	}

	@StepName("Get Detail Page Status Badge Text")
	public String getDetailStatus() {
		WebElement badge = waitUtils.waitUntil(d -> {
			List<WebElement> found = d.findElements(DETAIL_STATUS_BADGE_BY);
			return (!found.isEmpty() && found.get(0).isDisplayed() && !found.get(0).getText().trim().isEmpty())
					? found.get(0) : null;
		}, 15);
		return badge.getText().trim();
	}

	@StepName("Get Detail Page Version")
	public String getDetailVersion() {
		return detailVersion.getText().trim();
	}

	@StepName("Get Detail Page Simulation Type")
	public String getDetailSimulationType() {
		return detailSimulationType.getText().trim();
	}

	@StepName("Get Detail Page File Type")
	public String getDetailFileType() {
		return detailFileType.getText().trim();
	}

	@StepName("Get Detail Page Developer Name")
	public String getDetailDeveloper() {
		return detailDeveloper.getText().trim();
	}

	@StepName("Get Detail Page Organisation Name")
	public String getDetailOrganisation() {
		return detailOrganisation.getText().trim();
	}

	@StepName("Click Download Module File")
	public void clickDownloadModuleFile() {
		waitElementToBeClickable(downloadModuleButton);
		downloadModuleButton.click();
	}

	@StepName("Enter Decision Rationale")
	public void enterDecisionRationale(String rationale) {
		waitElementToBeClickable(decisionRationaleTextarea);
		decisionRationaleTextarea.clear();
		decisionRationaleTextarea.sendKeys(rationale);
	}

	@StepName("Click Approve Button")
	public void clickApproveButton() {
		waitUtils.scrollIntoView(approveButton);
		waitElementToBeClickable(approveButton);
		try {
			approveButton.click();
		} catch (Exception e) {
			clickUsingJS(approveButton);
		}
	}

	@StepName("Click Reject Button")
	public void clickRejectButton() {
		waitUtils.scrollIntoView(rejectButton);
		waitElementToBeClickable(rejectButton);
		try {
			rejectButton.click();
		} catch (Exception e) {
			clickUsingJS(rejectButton);
		}
	}

	@StepName("Confirm Decision in Modal Dialog")
	public void confirmDecisionInModal() {
		waitElementToBeClickable(modalConfirmButton);
		modalConfirmButton.click();
	}

	@StepName("Cancel Decision Modal Dialog")
	public void cancelDecisionModal() {
		waitElementToBeClickable(modalCancelButton);
		modalCancelButton.click();
	}

	@StepName("Complete Approve Flow with Rationale")
	public void approveModuleWithRationale(String rationale) {
		enterDecisionRationale(rationale);
		clickApproveButton();
		confirmDecisionInModal();
	}

	@StepName("Complete Reject Flow with Rationale")
	public void rejectModuleWithRationale(String rationale) {
		enterDecisionRationale(rationale);
		clickRejectButton();
		confirmDecisionInModal();
	}

	@StepName("Open First Review Row Detail if available")
	public boolean openFirstReviewDetail() {
		try {
			waitForLoadingToComplete();
			By rowLocator = By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]");
			List<WebElement> rows = driver.findElements(rowLocator);
			if (rows.isEmpty()) {
				return false;
			}
			WebElement firstRow = rows.get(0);
			List<WebElement> actionBtns = firstRow.findElements(By.xpath(".//button[contains(.,'Review') or contains(.,'View')]"));
			if (!actionBtns.isEmpty()) {
				waitUtils.waitForClickable(actionBtns.get(0));
				clickUsingJS(actionBtns.get(0));
			} else {
				waitUtils.waitForClickable(firstRow);
				clickUsingJS(firstRow);
			}
			waitUtils.waitForUrlContains("/modules/review/");
			waitUtils.waitForVisibility(backToQueueButton);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Review Detail Page is Loaded")
	public boolean isDetailPageLoaded() {
		try {
			waitUtils.waitForVisibility(backToQueueButton);
			return backToQueueButton.isDisplayed() && driver.getCurrentUrl().contains("/modules/review/");
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Review Queue Page is Loaded")
	public boolean isPageLoaded() {
		try {
			boolean onQueueUrl = driver.getCurrentUrl().contains("/modules/review") && !driver.getCurrentUrl().matches(".*/modules/review/.+");
			if (!onQueueUrl) {
				return false;
			}
			waitUtils.waitForVisibility(pageTitle);
			return pageTitle.isDisplayed();
		} catch (Exception e) {
			try {
				WebElement heading = waitUtils.waitForVisibility(By.xpath("//h1[contains(text(),'Module Review') or contains(text(),'Review Queue')]"));
				return heading.isDisplayed();
			} catch (Exception ex) {
				return false;
			}
		}
	}

	@StepName("Verify Review Queue Page is Loaded (Alias)")
	public boolean isReviewQueueLoaded() {
		return isPageLoaded();
	}

	@StepName("Search Pending Modules (Alias)")
	public void searchPendingModules(String query) {
		searchModule(query);
	}

	@StepName("Has Matching Pending Modules")
	public boolean hasMatchingPendingModules() {
		return getRowCount() > 0;
	}

	@StepName("Open Module Review Drawer / Detail")
	public void openModuleReviewDrawer(String moduleName) {
		clickModuleForReview(moduleName);
	}

	@StepName("Enter Review Notes (Alias)")
	public void enterReviewNotes(String notes) {
		enterDecisionRationale(notes);
	}

	@StepName("Click Approve Module")
	public void clickApproveModule() {
		clickApproveButton();
		confirmDecisionInModal();
	}

	// =========================================================================
	// Edit & Delete Change Requests Tab (ModuleReview -> ChangeRequests.jsx)
	// =========================================================================

	@StepName("Switch to Submissions Tab")
	public void clickSubmissionsTab() {
		By tabBy = By.xpath("//button[contains(normalize-space(),'Submissions')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.waitForClickable(tab);
		try {
			tab.click();
		} catch (Exception e) {
			clickUsingJS(tab);
		}
		waitForLoadingToComplete();
	}

	@StepName("Switch to Edit & Delete Requests Tab")
	public void clickEditAndDeleteRequestsTab() {
		By tabBy = By.xpath("//button[contains(normalize-space(),'Edit & Delete Requests')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.waitForClickable(tab);
		try {
			tab.click();
		} catch (Exception e) {
			clickUsingJS(tab);
		}
		waitForLoadingToComplete();
	}

	@StepName("Check if Edit & Delete Requests View is Loaded")
	public boolean isEditAndDeleteRequestsLoaded() {
		try {
			return waitUtils.waitUntil(d ->
					!d.findElements(By.xpath("//h1[contains(.,'Edit & Delete Requests')]")).isEmpty()
							|| !d.findElements(By.xpath("//button[contains(normalize-space(),'Deleted Modules')]")).isEmpty()
							|| !d.findElements(By.xpath("//input[contains(@placeholder,'Search module or developer')]")).isEmpty(),
					10);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch Change Requests Pill Sub-Tab: {0}")
	public void clickChangeRequestStatusSubTab(String label) {
		By pillBy = By.xpath("//button[contains(normalize-space(),'" + label + "')]");
		WebElement pill = waitUtils.waitForVisibility(pillBy);
		waitUtils.waitForClickable(pill);
		try {
			pill.click();
		} catch (Exception e) {
			clickUsingJS(pill);
		}
		waitForLoadingToComplete();
	}

	@StepName("Approve Module Delete Change Request for: {0}")
	public ToastResponse approveDeleteChangeRequest(String moduleName) {
		return approveChangeRequestInternal(moduleName, true);
	}

	@StepName("Approve Module Edit Change Request for: {0}")
	public ToastResponse approveEditChangeRequest(String moduleName) {
		return approveChangeRequestInternal(moduleName, false);
	}

	private ToastResponse approveChangeRequestInternal(String moduleName, boolean isDelete) {
		String safe = moduleName.replace("'", "");
		List<WebElement> searchInputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search module or developer')]"));
		if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
			clearAndType(searchInputs.get(0), moduleName);
			try {
				searchInputs.get(0).sendKeys(org.openqa.selenium.Keys.ENTER);
			} catch (Exception ignored) {}
			waitForLoadingToComplete();
		}
		By approveBtnBy = isDelete
				? By.xpath("//div[contains(@class,'rounded') and .//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'approve') and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]")
				: By.xpath("//div[contains(@class,'rounded') and .//*[contains(normalize-space(),'" + safe + "')]]//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'approve') and not(contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete'))]");
		try {
			waitUtils.waitUntil(d -> {
				List<WebElement> found = d.findElements(approveBtnBy);
				return !found.isEmpty() && found.get(0).isDisplayed();
			}, 10);
		} catch (Exception e) {
			return null;
		}
		List<WebElement> btns = driver.findElements(approveBtnBy);
		if (btns.isEmpty()) {
			return null;
		}
		waitUtils.scrollIntoView(btns.get(0));
		waitUtils.waitForClickable(btns.get(0));
		try {
			btns.get(0).click();
		} catch (Exception e) {
			clickUsingJS(btns.get(0));
		}
		By confirmBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'approve') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			confirmBtn.click();
		} catch (Exception e) {
			clickUsingJS(confirmBtn);
		}
		By modalErrorBy = By.xpath("//div[@role='dialog']//p[contains(@class,'danger')]");
		waitUtils.waitUntil(d -> toastUtils.hasVisibleToast()
				|| !d.findElements(modalErrorBy).isEmpty()
				|| d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 25);
		List<WebElement> modalErrors = driver.findElements(modalErrorBy);
		if (!modalErrors.isEmpty() && modalErrors.get(0).isDisplayed()) {
			throw new IllegalStateException("Change request approval failed in modal: " + modalErrors.get(0).getText().trim());
		}
		if (!toastUtils.hasVisibleToast()) {
			return null;
		}
		ToastResponse toast = toastUtils.captureToast(5);
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
