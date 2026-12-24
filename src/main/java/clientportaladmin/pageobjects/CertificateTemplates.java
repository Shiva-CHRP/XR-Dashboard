package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class CertificateTemplates extends AbstractComponent {

	public CertificateTemplates(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Cert. Templates'] or .//span[normalize-space()='Certificate Templates']] | //button[.//span[normalize-space()='Cert. Templates'] or .//span[normalize-space()='Certificate Templates']]")
	private WebElement certificateTemplatesNavButton;

	@FindBy(xpath = "//h1[contains(.,'Certificate Templates')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[contains(normalize-space(),'Built-in Templates')]")
	private WebElement builtInTemplatesTab;

	@FindBy(xpath = "//button[contains(normalize-space(),'Custom Templates')]")
	private WebElement customTemplatesTab;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create Template') or contains(.,'Create')]")
	private WebElement createTemplateButton;

	@FindBy(xpath = "//div[contains(@class,'grid')]//div[contains(@class,'card') or contains(@class,'border')]")
	private java.util.List<WebElement> templateCards;

	private void dismissCertifiedByPromptIfPresent(int waitSeconds) {
		By skipBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Skip for now']");
		try {
			if (waitSeconds > 0 && driver.findElements(skipBtnBy).isEmpty()) {
				waitUtils.waitUntil(d -> !d.findElements(skipBtnBy).isEmpty(), waitSeconds);
			}
			List<WebElement> skipBtns = driver.findElements(skipBtnBy);
			if (!skipBtns.isEmpty() && skipBtns.get(0).isDisplayed()) {
				try {
					skipBtns.get(0).click();
				} catch (Exception e) {
					clickUsingJS(skipBtns.get(0));
				}
				waitUtils.waitUntil(d -> d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 3);
			}
		} catch (Exception ignored) {
		}
	}

	private void clickWithCertifiedByDismissal(WebElement target) {
		dismissCertifiedByPromptIfPresent(0);
		waitUtils.waitForClickable(target);
		try {
			target.click();
		} catch (ElementClickInterceptedException e) {
			dismissCertifiedByPromptIfPresent(2);
			waitUtils.waitForClickable(target);
			try {
				target.click();
			} catch (Exception ex) {
				clickUsingJS(target);
			}
		}
	}

	@StepName("Click Certificate Templates from Sidebar")
	public void clickCertificateTemplates() {
		navigateToClientRoute(certificateTemplatesNavButton, "certificate-templates");
		dismissCertifiedByPromptIfPresent(2);
	}

	@StepName("Verify Certificate Templates Page is Loaded")
	public boolean isCertificateTemplatesLoaded() {
		return waitUtils.waitForUrlContains("certificate-templates") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Click Create Template Button")
	public void clickCreateTemplate() {
		clickWithCertifiedByDismissal(createTemplateButton);
	}

	@StepName("Switch to Built-in Templates Tab")
	public void clickBuiltInTemplatesTab() {
		clickWithCertifiedByDismissal(builtInTemplatesTab);
	}

	@StepName("Switch to Custom Templates Tab")
	public void clickCustomTemplatesTab() {
		clickWithCertifiedByDismissal(customTemplatesTab);
	}

	@StepName("Get Template Cards Count")
	public int getTemplateCardsCount() {
		return templateCards.size();
	}

	@StepName("Create Custom Certificate Template: {0}")
	public ToastResponse createCustomTemplate(String templateName) {
		clickCustomTemplatesTab();
		clickCreateTemplate();
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog'] | //form"));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, templateName);
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//button[@type='submit' or contains(normalize-space(),'Save') or contains(normalize-space(),'Create')]"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Custom Certificate Template: {0} -> {1}")
	public ToastResponse editCustomTemplate(String currentName, String updatedName) {
		clickCustomTemplatesTab();
		String safe = currentName.replace("'", "");
		By editBtnBy = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(normalize-space(),'Edit') or contains(@aria-label,'Edit')]");
		clickUsingJS(waitUtils.waitForVisibility(editBtnBy));
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath("(//input[@type='text' or not(@type)])[1]"));
		clearAndType(nameInput, updatedName);
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//button[@type='submit' or contains(normalize-space(),'Save')]"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Custom Certificate Template: {0}")
	public ToastResponse deleteCustomTemplate(String templateName) {
		clickCustomTemplatesTab();
		String safe = templateName.replace("'", "");
		By delBtnBy = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(normalize-space(),'Delete') or contains(@aria-label,'Delete')]");
		clickUsingJS(waitUtils.waitForVisibility(delBtnBy));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
