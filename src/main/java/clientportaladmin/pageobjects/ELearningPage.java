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
 * Page Object for Client Admin eLearning Page (/admin/elearning)
 * covering Courses (SCORM 1.2 / 2004 / cmi5 CRUD) and LRS (xAPI) tabs.
 */
public class ELearningPage extends AbstractComponent {

	public ELearningPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='eLearning' or contains(normalize-space(),'e-Learning')]] | //button[.//span[normalize-space()='eLearning']]")
	private WebElement eLearningNavButton;

	@FindBy(xpath = "//h1[contains(normalize-space(),'eLearning')]")
	private WebElement pageHeaderTitle;

	@StepName("Click eLearning from Sidebar")
	public void clickELearning() {
		navigateToClientRoute(eLearningNavButton, "elearning");
	}

	@StepName("Verify eLearning Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("elearning", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Switch to Courses Tab")
	public void switchToCoursesTab() {
		List<WebElement> stage4Pills = driver.findElements(By.xpath(
				"//main//button[contains(normalize-space(),'My courses') or normalize-space()='Active'] | //button[@role='tab' and contains(normalize-space(),'Courses')]"));
		if (!stage4Pills.isEmpty()) {
			waitUtils.scrollIntoView(stage4Pills.get(0));
			clickUsingJS(stage4Pills.get(0));
			return;
		}
		selectTabByLabel("Courses");
	}

	@StepName("Switch to LRS (xAPI) Tab")
	public void switchToLrsTab() {
		By lrsBtnBy = By.xpath("//button[contains(normalize-space(),'Learning record store') or contains(normalize-space(),'LRS')]");
		List<WebElement> btns = driver.findElements(lrsBtnBy);
		if (!btns.isEmpty()) {
			waitUtils.scrollIntoView(btns.get(0));
			waitUtils.waitForClickable(btns.get(0));
			try {
				btns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(btns.get(0));
			}
			waitUtils.waitUntil(d -> d.getCurrentUrl().contains("tab=lrs")
					|| !d.findElements(By.xpath("//h1[contains(normalize-space(),'Learning record store') or contains(normalize-space(),'LRS')]")).isEmpty(), 5);
			return;
		}
		selectTabByLabel("LRS");
	}

	@StepName("Open Upload eLearning Package Dialog")
	public void openUploadCourseDialog() {
		clickActionButton("Add", "Add course");
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
	}

	@StepName("Upload SCORM / cmi5 Package: {0}")
	public ToastResponse uploadCoursePackage(String title, String zipAbsolutePath) {
		openUploadCourseDialog();
		List<WebElement> textInputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		if (!textInputs.isEmpty() && title != null) {
			clearAndType(textInputs.get(0), title);
		}
		List<WebElement> nextBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Next' or contains(normalize-space(),'Continue')]"));
		if (!nextBtns.isEmpty()) {
			clickUsingJS(nextBtns.get(0));
		}
		WebElement fileInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='file']"));
		fileInput.sendKeys(zipAbsolutePath);
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Upload') or normalize-space()='Add' or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Check Client eLearning Course Present: {0}")
	public boolean isCoursePresent(String title) {
		String safe = title.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Edit Client eLearning Course: {0} -> {1}")
	public ToastResponse editCourse(String currentTitle, String updatedTitle) {
		List<WebElement> directEdits = driver.findElements(By.xpath("//button[normalize-space()='Edit' or contains(@aria-label,'Edit course')]"));
		if (directEdits.isEmpty() || !directEdits.get(0).isDisplayed()) {
			String safe = currentTitle.replace("'", "");
			By menuBtnBy = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or contains(@aria-label,'More')]");
			clickMenuTriggerAndSelect(menuBtnBy, "Edit");
		} else {
			clickUsingJS(directEdits.get(0));
		}
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement titleInput = waitUtils.waitForVisibility(By.xpath("(//div[@role='dialog']//input[@type='text' or not(@type)])[1]"));
		clearAndType(titleInput, updatedTitle);
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or normalize-space()='Save']")));
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Client eLearning Course: {0}")
	public ToastResponse deleteCourse(String title) {
		By detailMoreBy = By.xpath("//button[normalize-space()='Assign to employees']/following-sibling::button[@aria-haspopup='menu']");
		if (!driver.findElements(detailMoreBy).isEmpty() && driver.findElements(detailMoreBy).get(0).isDisplayed()) {
			clickMenuTriggerAndSelect(detailMoreBy, "Remove", "Delete");
		} else {
			String safe = title.replace("'", "");
			By menuBtnBy = By.xpath("//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or contains(@aria-label,'More')]");
			clickMenuTriggerAndSelect(menuBtnBy, "Remove", "Delete");
		}
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Remove') or contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
