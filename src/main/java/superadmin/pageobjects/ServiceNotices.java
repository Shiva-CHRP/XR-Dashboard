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
 * Page Object for Super Admin Service Notices (/super-admin/service-notices)
 * covering Compose, Templates CRUD, and History PillTabs.
 */
public class ServiceNotices extends AbstractComponent {

	public ServiceNotices(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/service-notices']")
	private WebElement serviceNoticesNavLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Service') or contains(normalize-space(),'Notice')]")
	private WebElement pageTitle;

	@StepName("Click Service Notices in Super Admin Sidebar")
	public void clickServiceNotices() {
		waitUtils.waitForClickable(serviceNoticesNavLink);
		try {
			serviceNoticesNavLink.click();
		} catch (Exception e) {
			clickUsingJS(serviceNoticesNavLink);
		}
		waitUtils.waitForUrlContains("/super-admin/service-notices", 8);
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify Service Notices Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/super-admin/service-notices", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Service Notices Tab: {0}")
	public void selectTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Create Notice Template: {0}")
	public ToastResponse createNoticeTemplate(String templateName, String title, String message) {
		selectTab("Templates");
		clickActionButton("Create", "Create");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-name")), templateName);
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-title")), title);
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-message")), message);
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Create']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Notice Template: {0} -> {1}")
	public ToastResponse editNoticeTemplate(String templateName, String updatedTitle) {
		selectTab("Templates");
		String safe = templateName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(menuBtnBy, "Edit");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-title")), updatedTitle);
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast(35);
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("View Notice Template via Row Menu: {0}")
	public boolean viewNoticeTemplate(String templateName) {
		selectTab("Templates");
		String safe = templateName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(menuBtnBy, "View");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		boolean visible = !driver.findElements(By.xpath("//div[@role='dialog']//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
		closeDialogIfOpen();
		return visible;
	}

	@StepName("Duplicate Notice Template via Row Menu: {0} -> {1}")
	public ToastResponse duplicateNoticeTemplate(String sourceTemplateName, String copyName) {
		selectTab("Templates");
		String safe = sourceTemplateName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(menuBtnBy, "Duplicate");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		if (copyName != null && !copyName.isEmpty()) {
			clearAndType(waitUtils.waitForVisibility(By.id("tpl-name")), copyName);
		}
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or contains(normalize-space(),'Save')]"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Notice Template: {0}")
	public ToastResponse deleteNoticeTemplate(String templateName) {
		selectTab("Templates");
		String safe = templateName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(menuBtnBy, "Delete");
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Check Notice Template Present: {0}")
	public boolean isTemplatePresent(String templateName) {
		String safe = templateName.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}
}
