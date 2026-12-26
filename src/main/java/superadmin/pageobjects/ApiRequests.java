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
 * Page Object for Super Admin API Requests Review Queue (/super-admin/api-requests).
 */
public class ApiRequests extends AbstractComponent {

	public ApiRequests(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/api-requests'] | //a[@href='/super-admin/integration-hub']")
	private WebElement apiRequestsNavLink;

	@FindBy(xpath = "//button[@role='tab' and contains(normalize-space(),'API Requests')]")
	private WebElement apiRequestsTabButton;

	@FindBy(xpath = "//h1[normalize-space()='API Requests' or normalize-space()='Integration Hub']")
	private WebElement pageTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> requestRows;

	@FindBy(xpath = "//button[contains(normalize-space(),'Approve')]")
	private WebElement approveButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Request changes')]")
	private WebElement requestChangesButton;

	@FindBy(xpath = "//button[contains(normalize-space(),'Reject')]")
	private WebElement rejectButton;

	@FindBy(xpath = "//div[@role='dialog']//textarea")
	private WebElement decisionNoteTextarea;

	@FindBy(xpath = "//div[@role='dialog']//button[contains(normalize-space(),'Approve') or contains(normalize-space(),'Reject') or contains(normalize-space(),'Request')]")
	private WebElement confirmDecisionButton;

	@StepName("Click API Requests via Integration Hub Tab")
	public void clickApiRequests() {
		waitUtils.waitForClickable(apiRequestsNavLink);
		try {
			apiRequestsNavLink.click();
		} catch (Exception e) {
			clickUsingJS(apiRequestsNavLink);
		}
		if (!waitUtils.waitForUrlContains("tab=api-requests", 2)) {
			List<WebElement> tabs = driver.findElements(By.xpath("//button[@role='tab' and contains(normalize-space(),'API Requests')]"));
			if (!tabs.isEmpty()) {
				waitUtils.waitForClickable(tabs.get(0));
				tabs.get(0).click();
			}
		}
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify API Requests Page is Loaded")
	public boolean isPageLoaded() {
		return (waitUtils.waitForUrlContains("/super-admin/integration-hub", 5)
				|| waitUtils.waitForUrlContains("/super-admin/api-requests", 2))
				&& !driver.findElements(By.xpath("//h1[normalize-space()='API Requests' or normalize-space()='Integration Hub']")).isEmpty();
	}

	@StepName("Search API Requests: {0}")
	public void searchRequests(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get API Requests Row Count")
	public int getRowsCount() {
		return requestRows.size();
	}

	@StepName("Open API Request Detail by Name: {0}")
	public void openRequestDetail(String apiName) {
		By rowActionBy = By.xpath("//table//tbody//tr[.//*[contains(text(),'" + apiName + "')]]//button[contains(.,'Review') or contains(.,'View')]");
		WebElement btn = waitUtils.waitForVisibility(rowActionBy);
		waitUtils.waitForClickable(btn);
		btn.click();
		waitUtils.waitForUrlContains("/super-admin/api-requests/", 5);
	}

	@StepName("Open First API Request Detail if Available")
	public boolean openFirstRequestDetailIfAvailable() {
		List<WebElement> btns = driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])][1]//button[contains(.,'Review') or contains(.,'View')]"));
		if (btns.isEmpty()) {
			return false;
		}
		waitUtils.waitForClickable(btns.get(0));
		try {
			btns.get(0).click();
		} catch (Exception e) {
			clickUsingJS(btns.get(0));
		}
		return waitUtils.waitForUrlContains("/api-requests", 5);
	}

	@StepName("Check Review Decision Controls Visible")
	public boolean areDecisionControlsVisible() {
		return !driver.findElements(By.xpath("//button[contains(normalize-space(),'Approve') or contains(normalize-space(),'Reject') or contains(normalize-space(),'Request changes')]")).isEmpty();
	}

	@StepName("Submit Review Decision: {0}")
	public ToastResponse submitReviewDecision(String decision, String comment) {
		WebElement actionBtn = "Approved".equalsIgnoreCase(decision) ? approveButton
				: ("Rejected".equalsIgnoreCase(decision) ? rejectButton : requestChangesButton);
		waitUtils.waitForClickable(actionBtn);
		actionBtn.click();
		if (comment != null && !comment.isEmpty()) {
			waitUtils.waitForVisibility(decisionNoteTextarea);
			decisionNoteTextarea.clear();
			decisionNoteTextarea.sendKeys(comment);
		}
		waitUtils.waitForClickable(confirmDecisionButton);
		confirmDecisionButton.click();
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
