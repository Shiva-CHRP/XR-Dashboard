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

/**
 * Page Object for Client Admin Documents Page (/admin/documents)
 * covering Upload/Add, Edit Details, Upload New Version, Audit Sheet, and Delete to Recovery.
 */
public class DocumentsPage extends AbstractComponent {

	public DocumentsPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Documents']] | //button[.//span[normalize-space()='Documents']]")
	private WebElement documentsNavButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Documents')]")
	private WebElement pageHeaderTitle;

	@StepName("Click Documents from Sidebar")
	public void clickDocuments() {
		navigateToClientRoute(documentsNavButton, "documents");
	}

	@StepName("Verify Documents Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("documents", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Documents Tab: {0}")
	public void switchTab(String tabLabel) {
		String safe = tabLabel.replace("'", "");
		By tabBy = By.xpath("//button[@role='tab' and contains(normalize-space(),'" + safe + "')] | //main//button[contains(normalize-space(),'" + safe + "')]");
		WebElement tab = waitUtils.waitForVisibility(tabBy);
		waitUtils.scrollIntoView(tab);
		clickUsingJS(tab);
	}

	@StepName("Verify Confidential Badge Present")
	public boolean isConfidentialBadgePresent() {
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'Confidential')]")).isEmpty();
	}

	@StepName("Open Document Audit Sheet")
	public void openAuditSheet() {
		List<WebElement> btns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Audit') or contains(@aria-label,'Audit')]"));
		if (!btns.isEmpty()) {
			waitUtils.waitForClickable(btns.get(0));
			clickUsingJS(btns.get(0));
		}
	}

	@StepName("Check Document Present: {0}")
	public boolean isDocumentPresent(String title) {
		String safe = title.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Upload Document on Tab {0}: {1}")
	public ToastResponse uploadDocument(String tabLabel, String title, String referenceNumber, String fileAbsolutePath) {
		if (tabLabel != null && !tabLabel.isEmpty()) {
			switchTab(tabLabel);
		}
		clickActionButton("Upload", "Upload");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));

		WebElement fileInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='file']"));
		fileInput.sendKeys(fileAbsolutePath);

		List<WebElement> textInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[not(@type='file') and not(@type='date') and not(@type='checkbox')]"));
		if (!textInputs.isEmpty()) {
			clearAndType(textInputs.get(0), title);
		}
		if (textInputs.size() >= 2 && referenceNumber != null) {
			clearAndType(textInputs.get(1), referenceNumber);
		}
		List<WebElement> noExp = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='checkbox']"));
		if (!noExp.isEmpty() && !noExp.get(0).isSelected()) {
			clickUsingJS(noExp.get(0));
		}

		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Upload') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Edit Document Details: {0} -> {1}")
	public ToastResponse editDocument(String currentTitle, String updatedTitle) {
		String safe = currentTitle.replace("'", "");
		By rowMenuBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		if (!driver.findElements(rowMenuBy).isEmpty()) {
			clickMenuTriggerAndSelect(rowMenuBy, "Edit details", "Edit");
		} else {
			By directEditBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(@aria-label,'Edit') or normalize-space()='Edit']");
			clickUsingJS(waitUtils.waitForVisibility(directEditBy));
		}
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		List<WebElement> textInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[not(@type='file') and not(@type='date') and not(@type='checkbox')]"));
		if (!textInputs.isEmpty()) {
			clearAndType(textInputs.get(0), updatedTitle);
		}
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Preview Document via Row Menu: {0}")
	public boolean previewDocument(String title) {
		String safe = title.replace("'", "");
		By rowMenuBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Preview");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		boolean visible = !driver.findElements(By.xpath("//div[@role='dialog']//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
		closeDialogIfOpen();
		return visible;
	}

	@StepName("Trigger Download Document via Row Menu: {0}")
	public void downloadDocument(String title) {
		String safe = title.replace("'", "");
		By rowMenuBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Download");
	}

	@StepName("Upload New Version of Document via Row Menu: {0}")
	public ToastResponse uploadNewVersion(String title, String fileAbsolutePath, String changeNote) {
		String safe = title.replace("'", "");
		By rowMenuBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		clickMenuTriggerAndSelect(rowMenuBy, "Upload new version", "New version");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement fileInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='file']"));
		fileInput.sendKeys(fileAbsolutePath);
		List<WebElement> notes = driver.findElements(By.xpath("//div[@role='dialog']//textarea | //div[@role='dialog']//input[@type='text']"));
		if (!notes.isEmpty() && changeNote != null) {
			clearAndType(notes.get(0), changeNote);
		}
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Upload') or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast(15);
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Document to Recovery: {0}")
	public ToastResponse deleteDocument(String title) {
		String safe = title.replace("'", "");
		By rowMenuBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu']");
		if (!driver.findElements(rowMenuBy).isEmpty()) {
			clickMenuTriggerAndSelect(rowMenuBy, "Delete");
		} else {
			By directDelBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[contains(@aria-label,'Delete') or normalize-space()='Delete']");
			clickUsingJS(waitUtils.waitForVisibility(directDelBy));
		}
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm') or contains(normalize-space(),'Move to Recovery')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
