package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class Certificates extends AbstractComponent {

	public Certificates(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Certificates']] | //button[.//span[normalize-space()='Certificates']]")
	private WebElement certificatesNavButton;

	@FindBy(xpath = "//h1[normalize-space()='Certificates'] | //header//h1[contains(.,'Certificate')]")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Refresh')] | //button[.//svg[contains(@class,'lucide-refresh')]]")
	private WebElement refreshButton;

	@FindBy(xpath = "//button[normalize-space()='All']")
	private WebElement allSourceTab;

	@FindBy(xpath = "//button[normalize-space()='Online']")
	private WebElement onlineSourceTab;

	@FindBy(xpath = "//button[normalize-space()='Offline']")
	private WebElement offlineSourceTab;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> certificateRows;

	@FindBy(xpath = "//table//tbody//tr[1]//button[.//svg or contains(.,'View')]")
	private WebElement firstRowViewButton;

	@FindBy(xpath = "//*[@role='dialog']//*[contains(text(),'Certificate')]")
	private WebElement certificateModalTitle;

	@FindBy(xpath = "//*[@role='dialog']//button[.//svg or @aria-label='Close']")
	private WebElement closeCertificateModalButton;

	@StepName("Click Certificates from Sidebar")
	public void clickCertificates() {
		navigateToClientRoute(certificatesNavButton, "certificates");
	}

	@StepName("Verify Certificates Page is Loaded")
	public boolean isCertificatesPageLoaded() {
		return waitUtils.waitForUrlContains("certificates") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Search Certificates")
	public void searchCertificates(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get Certificate Rows Count")
	public int getCertificateRowsCount() {
		return certificateRows.size();
	}

	@StepName("View First Certificate Modal")
	public void viewFirstCertificate() {
		waitUtils.waitForClickable(firstRowViewButton);
		firstRowViewButton.click();
	}

	@StepName("Verify Certificate Modal is Displayed")
	public boolean isCertificateModalDisplayed() {
		waitUtils.waitForVisibility(certificateModalTitle);
		return certificateModalTitle.isDisplayed();
	}

	@StepName("Close Certificate Modal")
	public void closeCertificateModal() {
		waitUtils.waitForClickable(closeCertificateModalButton);
		closeCertificateModalButton.click();
	}

	@StepName("Switch Certificate Source Tab: {0}")
	public void switchSourceTab(String sourceLabel) {
		WebElement target = "online".equalsIgnoreCase(sourceLabel) ? onlineSourceTab
				: ("offline".equalsIgnoreCase(sourceLabel) ? offlineSourceTab : allSourceTab);
		waitUtils.waitForClickable(target);
		target.click();
	}

	@StepName("Open Certificate Validity Panel (/admin/certificates?validity=1)")
	public void openValidityPanel() {
		By validityBtnBy = By.xpath("//button[contains(normalize-space(),'Validity') or contains(@aria-label,'Validity')]");
		List<WebElement> btns = driver.findElements(validityBtnBy);
		if (!btns.isEmpty()) {
			waitUtils.waitForClickable(btns.get(0));
			try {
				btns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(btns.get(0));
			}
		} else {
			String base = driver.getCurrentUrl().split("/admin")[0];
			driver.get(base + "/admin/certificates?validity=1");
		}
		waitUtils.waitUntil(d -> d.getCurrentUrl().contains("validity=1")
				|| !d.findElements(By.xpath("//*[contains(normalize-space(),'Certificate validity') or contains(normalize-space(),'Certificate Validity')]")).isEmpty(), 5);
	}

	@StepName("Verify Certificate Validity Panel is Displayed")
	public boolean isValidityPanelLoaded() {
		return driver.getCurrentUrl().contains("validity=1")
				|| !driver.findElements(By.xpath("//*[contains(normalize-space(),'validity') or contains(normalize-space(),'Validity')]")).isEmpty();
	}

	@StepName("Update First Module Certificate Validity Months and Save: {0}")
	public ToastResponse updateValidityMonthsAndSave(String months) {
		openValidityPanel();
		List<WebElement> inputs = driver.findElements(By.xpath("//input[@type='number' or contains(@placeholder,'month') or contains(@aria-label,'Valid')]"));
		if (!inputs.isEmpty()) {
			clearAndType(inputs.get(0), months);
		}
		List<WebElement> saveBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Save') or contains(normalize-space(),'Apply')]"));
		if (!saveBtns.isEmpty()) {
			clickUsingJS(saveBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
