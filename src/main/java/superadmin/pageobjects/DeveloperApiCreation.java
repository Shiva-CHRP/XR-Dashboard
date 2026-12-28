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
 * Page Object for VR Developer API Creation (/developer/api-creation).
 * Replaces deprecated API Integration & API Guidelines screens in Staging 2.
 */
public class DeveloperApiCreation extends AbstractComponent {

	public DeveloperApiCreation(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/developer/api-creation']")
	private WebElement apiCreationNavLink;

	@FindBy(xpath = "//h1[normalize-space()='API Creation']")
	private WebElement pageTitle;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create API Request') or normalize-space()='Create' or contains(@aria-label,'Create API Request') or contains(@title,'Create API Request')]")
	private WebElement createApiRequestButton;

	@FindBy(xpath = "//button[normalize-space()='API Requests']")
	private WebElement apiRequestsTab;

	@FindBy(xpath = "//button[normalize-space()='Submission History']")
	private WebElement submissionHistoryTab;

	// Form Locators (/developer/api-creation/new and /edit)
	@FindBy(xpath = "//input[@aria-label='API name']")
	private WebElement apiNameInput;

	@FindBy(xpath = "//textarea[@aria-label='Description']")
	private WebElement descriptionTextarea;

	@FindBy(xpath = "//textarea[@aria-label='Use case']")
	private WebElement useCaseTextarea;

	@FindBy(xpath = "//input[@aria-label='API path']")
	private WebElement apiPathInput;

	@FindBy(xpath = "//button[normalize-space()='Next']")
	private WebElement nextStepButton;

	@FindBy(xpath = "//button[normalize-space()='Save draft']")
	private WebElement saveDraftButton;

	@FindBy(xpath = "//button[normalize-space()='Submit for approval']")
	private WebElement submitForApprovalButton;

	@FindBy(xpath = "//div[@role='dialog']//button[normalize-space()='Submit']")
	private WebElement confirmSubmitModalButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> tableRows;

	@StepName("Click API Creation in VR Developer Sidebar")
	public void clickApiCreation() {
		waitUtils.waitForClickable(apiCreationNavLink);
		try {
			apiCreationNavLink.click();
		} catch (Exception e) {
			clickUsingJS(apiCreationNavLink);
		}
		// Dismiss unsaved changes guard modal if retrying from an open dirty form
		List<WebElement> leaveBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Leave']"));
		if (!leaveBtns.isEmpty() && leaveBtns.get(0).isDisplayed()) {
			clickUsingJS(leaveBtns.get(0));
		}
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify API Creation Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/developer/api-creation", 5)
				&& !driver.findElements(By.xpath("//h1[normalize-space()='API Creation']")).isEmpty();
	}

	@StepName("Switch to Submission History Tab")
	public void clickSubmissionHistoryTab() {
		waitUtils.waitForClickable(submissionHistoryTab);
		submissionHistoryTab.click();
	}

	@StepName("Switch to API Requests Tab")
	public void clickApiRequestsTab() {
		waitUtils.waitForClickable(apiRequestsTab);
		apiRequestsTab.click();
	}

	@StepName("Click Create API Request")
	public void clickCreateApiRequest() {
		waitUtils.waitForClickable(createApiRequestButton);
		createApiRequestButton.click();
		waitUtils.waitForVisibility(apiNameInput);
	}

	@StepName("Fill Step 1 API Information: {0}")
	public void fillApiInformationStep(String name, String description, String useCase) {
		waitUtils.waitForVisibility(apiNameInput);
		apiNameInput.clear();
		apiNameInput.sendKeys(name);
		descriptionTextarea.clear();
		descriptionTextarea.sendKeys(description);
		useCaseTextarea.clear();
		useCaseTextarea.sendKeys(useCase);
	}

	@StepName("Click Next Wizard Step")
	public void clickNextStep() {
		// Staging 3 renders all API Creation form sections on a single scrollable page with a summary rail
		List<WebElement> nextBtns = driver.findElements(By.xpath("//button[normalize-space()='Next']"));
		if (!nextBtns.isEmpty() && nextBtns.get(0).isDisplayed()) {
			waitUtils.waitForClickable(nextBtns.get(0));
			nextBtns.get(0).click();
			return;
		}
		List<WebElement> endpointLinks = driver.findElements(By.xpath("//button[contains(normalize-space(),'Endpoint')]"));
		if (!endpointLinks.isEmpty() && endpointLinks.get(0).isDisplayed()) {
			clickUsingJS(endpointLinks.get(0));
		} else {
			waitUtils.waitForVisibility(apiPathInput);
			waitUtils.scrollIntoView(apiPathInput);
		}
	}

	@StepName("Save API Request Draft")
	public ToastResponse saveDraft() {
		waitUtils.waitForClickable(saveDraftButton);
		try {
			saveDraftButton.click();
		} catch (Exception e) {
			clickUsingJS(saveDraftButton);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Check Draft or Request Present in Table: {0}")
	public boolean isRequestPresent(String apiName) {
		String safe = apiName.replace("'", "");
		return !driver.findElements(By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]")).isEmpty();
	}

	@StepName("Check API Form Still Active (Not Submitted)")
	public boolean isFormStillOpen() {
		return !driver.findElements(By.xpath("//input[@aria-label='API name']")).isEmpty();
	}

	@StepName("Get API Creation Table Rows Count")
	public int getRowsCount() {
		return tableRows.size();
	}

	@StepName("Complete Endpoint Steps and Submit API Request for Approval")
	public ToastResponse fillEndpointAndSubmitForApproval(String apiPath) {
		if (!driver.findElements(By.xpath("//input[@aria-label='API path']")).isEmpty()) {
			clearAndType(apiPathInput, apiPath);
		}
		for (int i = 0; i < 4; i++) {
			List<WebElement> submitBtns = driver.findElements(By.xpath("//button[normalize-space()='Submit for approval']"));
			if (!submitBtns.isEmpty() && submitBtns.get(0).isDisplayed()) {
				clickUsingJS(submitBtns.get(0));
				break;
			}
			List<WebElement> nexts = driver.findElements(By.xpath("//button[normalize-space()='Next']"));
			if (!nexts.isEmpty() && nexts.get(0).isDisplayed()) {
				clickUsingJS(nexts.get(0));
			}
		}
		List<WebElement> modalSubmits = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Submit' or contains(normalize-space(),'Confirm')]"));
		if (!modalSubmits.isEmpty()) {
			clickUsingJS(modalSubmits.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Draft API Request: {0} -> {1}")
	public ToastResponse editDraft(String currentApiName, String updatedApiName) {
		clickApiRequestsTab();
		String safe = currentApiName.replace("'", "");
		By rowEditBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(@aria-label,'Edit') or contains(normalize-space(),'Edit') or @aria-haspopup='menu']");
		clickUsingJS(waitUtils.waitForVisibility(rowEditBy));
		List<WebElement> menuEdit = driver.findElements(By.xpath("//*[@role='menuitem' and contains(normalize-space(),'Edit')]"));
		if (!menuEdit.isEmpty()) {
			clickUsingJS(menuEdit.get(0));
		}
		waitUtils.waitForVisibility(apiNameInput);
		clearAndType(apiNameInput, updatedApiName);
		return saveDraft();
	}

	@StepName("Delete Draft API Request: {0}")
	public ToastResponse deleteDraft(String apiName) {
		clickApiRequestsTab();
		String safe = apiName.replace("'", "");
		By rowDelBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(@aria-label,'Delete') or contains(normalize-space(),'Delete') or @aria-haspopup='menu']");
		List<WebElement> delTriggers = driver.findElements(rowDelBy);
		if (delTriggers.isEmpty()) {
			// Staging 3 DeveloperList.jsx only exposes View/Edit on Drafts (no Delete action)
			return null;
		}
		clickUsingJS(delTriggers.get(0));
		List<WebElement> menuDel = driver.findElements(By.xpath("//*[@role='menuitem' and contains(normalize-space(),'Delete')]"));
		if (!menuDel.isEmpty()) {
			clickUsingJS(menuDel.get(0));
		}
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
