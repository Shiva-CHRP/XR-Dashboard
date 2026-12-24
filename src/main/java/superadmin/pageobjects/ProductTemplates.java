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
 * Page Object for Super Admin Product Templates (/super-admin/templates-manage)
 * covering Create, Read, Edit, Delete, and org-count deletion guard checks.
 */
public class ProductTemplates extends AbstractComponent {

	public ProductTemplates(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/templates-manage']")
	private WebElement templatesNavLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Template')]")
	private WebElement pageTitle;

	@FindBy(xpath = "//button[contains(@aria-label,'Create') or normalize-space()='Create' or contains(normalize-space(),'Create template')]")
	private WebElement createTemplateButton;

	@StepName("Click Product Template in Super Admin Sidebar")
	public void clickProductTemplates() {
		waitUtils.waitForClickable(templatesNavLink);
		try {
			templatesNavLink.click();
		} catch (Exception e) {
			clickUsingJS(templatesNavLink);
		}
		waitUtils.waitForUrlContains("/super-admin/templates-manage", 8);
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify Product Templates Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/super-admin/templates-manage", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Open Create Product Template Modal")
	public void openCreateTemplateModal() {
		waitUtils.waitForClickable(createTemplateButton);
		try {
			createTemplateButton.click();
		} catch (Exception e) {
			clickUsingJS(createTemplateButton);
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
	}

	@StepName("Close Active Dialog")
	public void closeDialog() {
		List<WebElement> closes = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or @aria-label='Close']"));
		if (!closes.isEmpty()) {
			clickUsingJS(closes.get(0));
		}
	}

	@StepName("Create Product Template: {0}")
	public ToastResponse createTemplate(String name, String description) {
		openCreateTemplateModal();
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, name);
		List<WebElement> inputs = driver.findElements(By.xpath("//div[@role='dialog']//input"));
		if (inputs.size() >= 2 && description != null) {
			clearAndType(inputs.get(1), description);
		}
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Check Product Template Present: {0}")
	public boolean isTemplatePresent(String name) {
		String safe = name.replace("'", "");
		return !driver.findElements(By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]] | //*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Edit Product Template: {0} -> {1}")
	public ToastResponse editTemplate(String currentName, String updatedName, String updatedDescription) {
		String safe = currentName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		clickMenuTriggerAndSelect(menuBtnBy, "Edit");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[not(contains(@placeholder,'Search')) and (@type='text' or not(@type))])[1]"));
		clearAndType(nameInput, updatedName);
		List<WebElement> inputs = driver.findElements(By.xpath("//div[@role='dialog']//input[not(contains(@placeholder,'Search'))]"));
		if (inputs.size() >= 2 && updatedDescription != null) {
			clearAndType(inputs.get(1), updatedDescription);
		}
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("View Product Template Details: {0}")
	public boolean viewTemplate(String name) {
		String safe = name.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		clickMenuTriggerAndSelect(menuBtnBy, "View");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		boolean visible = !driver.findElements(By.xpath("//div[@role='dialog']//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
		closeDialogIfOpen();
		return visible;
	}

	@StepName("Attempt Duplicate Product Template Creation: {0}")
	public ToastResponse attemptDuplicateTemplate(String existingName, String description) {
		openCreateTemplateModal();
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, existingName);
		List<WebElement> inputs = driver.findElements(By.xpath("//div[@role='dialog']//input"));
		if (inputs.size() >= 2 && description != null) {
			clearAndType(inputs.get(1), description);
		}
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}

	@StepName("Delete Product Template: {0}")
	public ToastResponse deleteTemplate(String name) {
		String safe = name.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		clickMenuTriggerAndSelect(menuBtnBy, "Delete");
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
