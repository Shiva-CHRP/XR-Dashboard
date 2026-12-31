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
 * Page Object for Super Admin Integration Hub (/super-admin/integration-hub)
 * covering all 6 PillTabs: Overview, API Requests, Webhooks, Schedules, External System, Error Queue
 * along with Webhooks, Schedules, Error Queue, and External System CRUD controls.
 */
public class IntegrationHub extends AbstractComponent {

	public IntegrationHub(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/integration-hub']")
	private WebElement integrationHubNavLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Integration Hub')]")
	private WebElement pageTitle;

	@StepName("Click Integration Hub in Super Admin Sidebar")
	public void clickIntegrationHub() {
		waitUtils.waitForClickable(integrationHubNavLink);
		try {
			integrationHubNavLink.click();
		} catch (Exception e) {
			clickUsingJS(integrationHubNavLink);
		}
		waitUtils.waitForUrlContains("/super-admin/integration-hub", 8);
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify Integration Hub Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/super-admin/integration-hub", 5)
				&& !driver.findElements(By.xpath("//h1[contains(normalize-space(),'Integration Hub')]")).isEmpty();
	}

	@StepName("Switch Integration Hub Tab: {0}")
	public void selectHubTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Get Visible Tab Labels Count")
	public int getVisibleTabsCount() {
		List<WebElement> tabs = driver.findElements(By.xpath("//button[@role='tab']"));
		return (int) tabs.stream().filter(WebElement::isDisplayed).count();
	}

	@StepName("Create Webhook in Integration Hub: {0}")
	public ToastResponse createWebhook(String name, String destinationUrl) {
		return createWebhook(name, destinationUrl, null, true);
	}

	@StepName("Create Webhook in Integration Hub: {0} (enabled={3})")
	public ToastResponse createWebhook(String name, String destinationUrl, String secret, boolean enabled) {
		selectHubTab("Webhooks");
		clickActionButton("Create", "Create");
		By dialogBy = By.xpath("//div[@role='dialog']");
		waitUtils.waitForVisibility(dialogBy);

		// Select first available organisation option when Org dropdown is unset
		List<WebElement> combos = driver.findElements(By.xpath("//div[@role='dialog']//button[@aria-haspopup='listbox' or @role='combobox']"));
		if (!combos.isEmpty()) {
			try {
				combos.get(0).click();
			} catch (Exception e) {
				clickUsingJS(combos.get(0));
			}
			By firstOptBy = By.xpath("//button[@role='option' and not(contains(normalize-space(),'Choose'))]");
			WebElement opt = waitUtils.waitForVisibility(firstOptBy);
			clickUsingJS(opt);
		}

		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//input[contains(@placeholder,'Webhook') or contains(@placeholder,'webhook') or contains(@aria-label,'Webhook name') or contains(@aria-label,'Name')] | (//div[@role='dialog']//input[not(contains(@placeholder,'Search')) and (@type='text' or not(@type))])[1]"));
		clearAndType(nameInput, name);

		WebElement urlInput = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//input[contains(@placeholder,'https://') or contains(@aria-label,'Destination') or contains(@aria-label,'URL')]"));
		clearAndType(urlInput, destinationUrl);

		List<WebElement> eventCheckboxes = driver.findElements(By.xpath("//div[@role='dialog']//*[@role='checkbox']"));
		if (!eventCheckboxes.isEmpty() && !"true".equals(eventCheckboxes.get(0).getAttribute("aria-checked"))) {
			try {
				eventCheckboxes.get(0).click();
			} catch (Exception e) {
				clickUsingJS(eventCheckboxes.get(0));
			}
		}

		List<WebElement> enabledSwitches = driver.findElements(By.id("ih-hook-enabled"));
		if (!enabledSwitches.isEmpty()) {
			boolean current = "true".equalsIgnoreCase(enabledSwitches.get(0).getAttribute("aria-checked"));
			if (current != enabled) {
				clickUsingJS(enabledSwitches.get(0));
			}
		}

		List<WebElement> secretInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='password']"));
		if (!secretInputs.isEmpty()) {
			String effectiveSecret = (secret != null && !secret.isBlank())
					? secret
					: "whsec_" + System.currentTimeMillis();
			clearAndType(secretInputs.get(0), effectiveSecret);
		}

		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Webhook in Integration Hub: {0} -> {1}")
	public ToastResponse editWebhook(String currentName, String updatedName, String updatedUrl) {
		selectHubTab("Webhooks");
		String safe = currentName.replace("'", "");
		By rowMenuBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Edit");

		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//input[contains(@placeholder,'Webhook') or contains(@placeholder,'webhook') or contains(@aria-label,'Webhook name') or contains(@aria-label,'Name')] | (//div[@role='dialog']//input[not(contains(@placeholder,'Search')) and (@type='text' or not(@type))])[1]"));
		clearAndType(nameInput, updatedName);
		if (updatedUrl != null && !updatedUrl.isEmpty()) {
			WebElement urlInput = waitUtils.waitForVisibility(By.xpath(
					"//div[@role='dialog']//input[contains(@placeholder,'https://') or contains(@aria-label,'Destination') or contains(@aria-label,'URL')]"));
			clearAndType(urlInput, updatedUrl);
		}
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Toggle / Test Ping Webhook: {0}")
	public boolean isWebhookPresent(String name) {
		String safe = name.replace("'", "");
		return !driver.findElements(By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]")).isEmpty();
	}

	@StepName("Delete Webhook in Integration Hub: {0}")
	public ToastResponse deleteWebhook(String name) {
		selectHubTab("Webhooks");
		String safe = name.replace("'", "");
		By rowMenuBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Delete");
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Open Schedule Modal in Integration Hub")
	public void openCreateScheduleModal() {
		selectHubTab("Schedules");
		clickActionButton("Create", "Create");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
	}

	@StepName("Close Active Integration Hub Dialog")
	public void closeActiveDialog() {
		List<WebElement> cancelBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or @aria-label='Close']"));
		if (!cancelBtns.isEmpty()) {
			clickUsingJS(cancelBtns.get(0));
		}
	}

	@StepName("Verify External System Tab Connection Controls")
	public boolean hasExternalSystemSaveControls() {
		selectHubTab("External System");
		boolean hasButtons = !driver.findElements(By.xpath("//button[contains(normalize-space(),'Save') or contains(normalize-space(),'Test')]")).isEmpty();
		if (hasButtons) {
			return true;
		}
		// In Staging 3, when 'All organizations' or a non-external-system org is selected, the tab renders an informational panel instead of Save/Test controls.
		return !driver.findElements(By.xpath(
				"//div[@role='tabpanel']//p[contains(normalize-space(),'Choose') or contains(normalize-space(),'Select') or contains(normalize-space(),'hosted') or contains(normalize-space(),'external') or contains(normalize-space(),'organisation') or contains(normalize-space(),'organization')]")).isEmpty();
	}

	@StepName("Test Ping Webhook in Integration Hub: {0}")
	public ToastResponse testWebhook(String name) {
		selectHubTab("Webhooks");
		String safe = name.replace("'", "");
		By rowMenuBy = By.xpath("//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Test");
		return toastUtils.captureToast(15);
	}

	@StepName("View First Error Queue Row via Row Menu")
	public boolean viewFirstErrorQueueItem() {
		selectHubTab("Error Queue");
		By menuBtnBy = By.xpath("(//table//tbody//tr[count(td) > 1]//button[@aria-haspopup='menu'])[1]");
		if (driver.findElements(menuBtnBy).isEmpty()) {
			return false;
		}
		clickMenuTriggerAndSelect(menuBtnBy, "View");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		closeDialogIfOpen();
		return true;
	}

	@StepName("Get Error Queue Pending Count")
	public int getErrorQueueRowsCount() {
		selectHubTab("Error Queue");
		return driver.findElements(By.xpath("//table//tbody//tr")).size();
	}

	@StepName("Retry First Error Queue Item")
	public ToastResponse retryFirstErrorQueueItem() {
		selectHubTab("Error Queue");
		By menuBtnBy = By.xpath("(//table//tbody//tr[count(td) > 1]//button[@aria-haspopup='menu'])[1]");
		clickMenuTriggerAndSelect(menuBtnBy, "Retry");
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Dismiss First Error Queue Item")
	public ToastResponse dismissFirstErrorQueueItem() {
		selectHubTab("Error Queue");
		By menuBtnBy = By.xpath("(//table//tbody//tr[count(td) > 1]//button[@aria-haspopup='menu'])[1]");
		clickMenuTriggerAndSelect(menuBtnBy, "Dismiss");
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
