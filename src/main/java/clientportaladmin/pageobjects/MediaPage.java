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
 * Page Object for Shared Media Library Page (/admin/media, /manager/media)
 * supporting Image Upload/Edit/Delete and Video/Testimonial Add/Edit/Delete.
 */
public class MediaPage extends AbstractComponent {

	public MediaPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Media']] | //button[.//span[normalize-space()='Media']]")
	private WebElement mediaNavButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'Media')]")
	private WebElement pageHeaderTitle;

	@StepName("Click Media from Sidebar")
	public void clickMedia() {
		navigateToClientRoute(mediaNavButton, "media");
	}

	@StepName("Verify Media Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("media", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch Media Tab or Album: {0}")
	public void switchTab(String tabLabel) {
		selectTabByLabel(tabLabel);
	}

	@StepName("Get Visible Album Tabs Count")
	public int getVisibleTabsCount() {
		List<WebElement> tabs = driver.findElements(By.xpath(
				"//button[@role='tab'] | //main//button[normalize-space()='Images' or normalize-space()='Videos' or contains(normalize-space(),'Inside XR') or contains(normalize-space(),'Outside')]"));
		return (int) tabs.stream().filter(WebElement::isDisplayed).count();
	}

	@StepName("Upload Media Image: {0}")
	public ToastResponse uploadImage(String title, String imageAbsolutePath) {
		clickActionButton("Add", "Add");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement fileInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='file']"));
		fileInput.sendKeys(imageAbsolutePath);
		List<WebElement> textInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		if (!textInputs.isEmpty() && title != null) {
			clearAndType(textInputs.get(0), title);
		}
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Upload') or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Check Media Item Present: {0}")
	public boolean isMediaPresent(String title) {
		String safe = title.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Delete Media Item: {0}")
	public ToastResponse deleteMediaItem(String title) {
		String safe = title.replace("'", "");
		By tileBy = By.xpath("//button[@data-image-tile and .//*[contains(normalize-space(),'" + safe + "')]]");
		WebElement tile = waitUtils.waitForVisibility(tileBy);
		waitUtils.scrollIntoView(tile);
		try {
			tile.click();
		} catch (Exception e) {
			clickUsingJS(tile);
		}
		By lightboxDelBy = By.xpath("//div[@data-lightbox]//button[contains(normalize-space(),'Delete')]");
		clickUsingJS(waitUtils.waitForVisibility(lightboxDelBy));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm') or contains(normalize-space(),'Move to Recovery')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
