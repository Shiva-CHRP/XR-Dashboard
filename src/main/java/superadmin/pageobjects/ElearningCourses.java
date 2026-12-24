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
 * Page Object for Super Admin eLearning Courses (/super-admin/elearning-courses)
 * supporting Create, Read/Filter, Edit, Manage Access, Archive/Restore, and Delete.
 */
public class ElearningCourses extends AbstractComponent {

	public ElearningCourses(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//a[@href='/super-admin/curriculum/elearning']")
	private WebElement elearningNavLink;

	@FindBy(xpath = "//h1[contains(normalize-space(),'eLearning') or contains(normalize-space(),'Courses')]")
	private WebElement pageTitle;

	@FindBy(xpath = "//input[@type='search' or contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@StepName("Navigate to Super Admin eLearning Courses")
	public void clickElearningCourses() {
		By elearningBy = By.xpath("//a[@href='/super-admin/curriculum/elearning']");
		if (driver.findElements(elearningBy).isEmpty() || !driver.findElements(elearningBy).get(0).isDisplayed()) {
			List<WebElement> curriculumGroups = driver.findElements(By.xpath("//nav//button[contains(normalize-space(),'Curriculum')]"));
			if (!curriculumGroups.isEmpty()) {
				clickUsingJS(curriculumGroups.get(0));
			}
		}
		WebElement link = waitUtils.waitForVisibility(elearningBy);
		waitUtils.scrollIntoView(link);
		waitUtils.waitForClickable(link);
		try {
			link.click();
		} catch (Exception e) {
			clickUsingJS(link);
		}
		waitUtils.waitForUrlContains("/super-admin/curriculum/elearning", 8);
		waitUtils.waitForVisibility(pageTitle);
	}

	@StepName("Verify eLearning Courses Page is Loaded")
	public boolean isPageLoaded() {
		return waitUtils.waitForUrlContains("/super-admin/curriculum/elearning", 5)
				&& !driver.findElements(By.xpath("//h1")).isEmpty();
	}

	@StepName("Search eLearning Course: {0}")
	public void searchCourse(String query) {
		waitUtils.waitForVisibility(searchInput);
		clearAndType(searchInput, query);
		waitUtils.waitUntil(d -> d.getPageSource() != null, 1);
	}

	@StepName("Check eLearning Course Present: {0}")
	public boolean isCoursePresent(String title) {
		String safe = title.replace("'", "");
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'" + safe + "')]")).isEmpty();
	}

	@StepName("Create eLearning Course: {0}")
	public ToastResponse createCourse(String title, String description, String zipAbsolutePath) {
		clickActionButton("Add", "Add course");
		By dialogBy = By.xpath("//div[@role='dialog']");
		waitUtils.waitForVisibility(dialogBy);

		WebElement titleInput = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//input[contains(@id,'title') or preceding-sibling::label[contains(.,'Title')] or ../preceding-sibling::*[contains(.,'Title')] or @type='text']"));
		clearAndType(titleInput, title);

		List<WebElement> descBoxes = driver.findElements(By.xpath("//div[@role='dialog']//textarea[@id='course-description' or @rows]"));
		if (!descBoxes.isEmpty() && description != null) {
			clearAndType(descBoxes.get(0), description);
		}

		List<WebElement> nextBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Next' or contains(normalize-space(),'Continue')]"));
		if (!nextBtns.isEmpty()) {
			waitUtils.waitForClickable(nextBtns.get(0));
			clickUsingJS(nextBtns.get(0));
		}

		By fileInputBy = By.xpath("//div[@role='dialog']//input[@type='file' and (contains(@accept,'zip') or not(@accept) or @accept='*/*')] | //div[@role='dialog']//input[@type='file']");
		waitUtils.waitUntil(d -> !d.findElements(fileInputBy).isEmpty(), 10);
		WebElement fileInput = driver.findElements(fileInputBy).get(0);
		fileInput.sendKeys(zipAbsolutePath);

		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath(
				"//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Upload') or normalize-space()='Add' or normalize-space()='Create']"));
		waitUtils.waitForClickable(submitBtn);
		try {
			submitBtn.click();
		} catch (Exception e) {
			clickUsingJS(submitBtn);
		}

		ToastResponse toast = toastUtils.captureToast(25);
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	private void openCourseRowOrCardMenuAction(String title, String actionLabel) {
		searchCourse(title);
		String safe = title.replace("'", "");
		By menuBtnBy = By.xpath(
				"//*[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or contains(@aria-label,'Action') or contains(@aria-label,'More')]");
		List<WebElement> menus = driver.findElements(menuBtnBy);
		if (!menus.isEmpty()) {
			clickMenuTriggerAndSelect(menuBtnBy, actionLabel);
		} else {
			WebElement card = waitUtils.waitForVisibility(By.xpath("//*[contains(normalize-space(),'" + safe + "')]"));
			clickUsingJS(card);
			By actionBy = By.xpath("//button[contains(normalize-space(),'" + actionLabel + "') or contains(@aria-label,'" + actionLabel + "')]");
			if (!driver.findElements(actionBy).isEmpty()) {
				clickUsingJS(driver.findElements(actionBy).get(0));
			} else {
				By moreBtn = By.xpath("//button[@aria-haspopup='menu' or contains(@aria-label,'More')]");
				clickMenuTriggerAndSelect(moreBtn, actionLabel);
			}
		}
	}

	@StepName("Edit eLearning Course: {0} -> {1}")
	public ToastResponse editCourse(String currentTitle, String updatedTitle, String updatedDescription) {
		openCourseRowOrCardMenuAction(currentTitle, "Edit");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		WebElement titleInput = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		clearAndType(titleInput, updatedTitle);
		List<WebElement> descBoxes = driver.findElements(By.xpath("//div[@role='dialog']//textarea"));
		if (!descBoxes.isEmpty() && updatedDescription != null) {
			clearAndType(descBoxes.get(0), updatedDescription);
		}
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Save') or contains(@aria-label,'Save')]"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Archive eLearning Course: {0}")
	public ToastResponse archiveCourse(String title) {
		openCourseRowOrCardMenuAction(title, "Archive");
		List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Archive') or contains(normalize-space(),'Confirm')]"));
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Restore Archived eLearning Course: {0}")
	public ToastResponse restoreCourse(String title) {
		selectTabByLabel("Archived");
		openCourseRowOrCardMenuAction(title, "Restore");
		List<WebElement> confirmBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Restore') or contains(normalize-space(),'Confirm')]"));
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Open eLearning Course Details via Row Menu: {0}")
	public boolean openCourseDetails(String title) {
		openCourseRowOrCardMenuAction(title, "Details");
		boolean loaded = waitUtils.waitForUrlContains("/super-admin/curriculum/elearning/", 6);
		List<WebElement> backs = driver.findElements(By.xpath("//button[contains(normalize-space(),'Back') or @aria-label='Back']"));
		if (!backs.isEmpty()) {
			clickUsingJS(backs.get(0));
		} else {
			driver.navigate().back();
		}
		waitUtils.waitForVisibility(pageTitle);
		return loaded;
	}

	@StepName("Open eLearning Course Manage Access Modal via Row Menu: {0}")
	public boolean openManageAccessModal(String title) {
		openCourseRowOrCardMenuAction(title, "Manage access");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		boolean opened = !driver.findElements(By.xpath("//div[@role='dialog']")).isEmpty();
		closeDialogIfOpen();
		return opened;
	}

	@StepName("Delete eLearning Course: {0}")
	public ToastResponse deleteCourse(String title) {
		openCourseRowOrCardMenuAction(title, "Delete");
		By confirmBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm') or contains(normalize-space(),'Move to Recovery')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmBy);
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
