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
		return createNoticeTemplate(templateName, title, message, null, null, null);
	}

	@StepName("Create Notice Template: {0} (type={3}, severity={4})")
	public ToastResponse createNoticeTemplate(String templateName, String title, String message, String type, String severity, String impact) {
		selectTab("Templates");
		clickActionButton("Create", "Create");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-name")), templateName);
		if (type != null && !type.isBlank()) {
			selectFieldById("tpl-type", type);
		}
		if (severity != null && !severity.isBlank()) {
			selectFieldById("tpl-severity", severity);
		}
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-title")), title);
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-message")), message);
		if (impact != null && !impact.isBlank()) {
			List<WebElement> impactEls = driver.findElements(By.id("tpl-impact"));
			if (!impactEls.isEmpty()) clearAndType(impactEls.get(0), impact);
		}
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Create']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Compose Service Notice Draft: {0}")
	public void fillComposeNotice(String templateLabel, String message, String impact) {
		selectTab("Compose");
		if (templateLabel != null && !templateLabel.isBlank()) {
			selectFieldById("sn-template", templateLabel);
		}
		if (message != null && !message.isBlank()) {
			clearAndType(waitUtils.waitForVisibility(By.id("sn-message")), message);
		}
		if (impact != null && !impact.isBlank()) {
			List<WebElement> impactEls = driver.findElements(By.id("sn-impact"));
			if (!impactEls.isEmpty()) clearAndType(impactEls.get(0), impact);
		}
	}

	@StepName("Filter Service Notices History by Date Range: {0} to {1}")
	public void filterHistoryByDateRange(String fromDate, String toDate) {
		selectTab("History");
		List<WebElement> dates = driver.findElements(By.xpath("//input[@type='date']"));
		if (dates.size() >= 1 && fromDate != null && !fromDate.isBlank()) {
			clearAndType(dates.get(0), fromDate);
		}
		if (dates.size() >= 2 && toDate != null && !toDate.isBlank()) {
			clearAndType(dates.get(1), toDate);
		}
	}

	private void selectFieldById(String id, String visibleText) {
		List<WebElement> els = driver.findElements(By.id(id));
		if (els.isEmpty()) return;
		WebElement el = els.get(0);
		if ("select".equalsIgnoreCase(el.getTagName())) {
			new org.openqa.selenium.support.ui.Select(el).selectByVisibleText(visibleText);
		} else {
			clickUsingJS(el);
			By optBy = By.xpath("//*[@role='option' and contains(normalize-space(),'" + visibleText.replace("'", "") + "')]");
			if (!driver.findElements(optBy).isEmpty()) {
				clickUsingJS(driver.findElements(optBy).get(0));
			}
		}
	}

	@StepName("Edit Notice Template: {0} -> {1}")
	public ToastResponse editNoticeTemplate(String templateName, String updatedTitle) {
		selectTab("Templates");
		String safe = templateName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(menuBtnBy, "Edit");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		clearAndType(waitUtils.waitForVisibility(By.id("tpl-title")), updatedTitle);
		// Use native click on form submit button so React form onSubmit fires reliably
		By saveBtnBy = By.xpath("//div[@role='dialog']//button[@type='submit' and contains(normalize-space(),'Save')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.scrollIntoView(saveBtn);
		waitUtils.waitForClickable(saveBtnBy);
		try {
			driver.findElement(saveBtnBy).click();
		} catch (Exception e) {
			clickUsingJS(driver.findElement(saveBtnBy));
		}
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
