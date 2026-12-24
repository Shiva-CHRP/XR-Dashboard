package clientportalmanager.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class ManagerAssignCurriculums extends AbstractComponent {

	public ManagerAssignCurriculums(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Assign Curriculums']] | //button[.//span[normalize-space()='Assign Curriculums']]")
	private WebElement assignCurriculumsButton;

	@FindBy(xpath = "//h1[contains(.,'Assign Curricul')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search Trainers') or contains(@placeholder,'Search')]")
	private WebElement trainerSearchInput;

	@FindBy(xpath = "//main//button[contains(normalize-space(),'Assign Curricul') or contains(normalize-space(),'Assign')]")
	private WebElement assignButton;

	@FindBy(xpath = "//main//button[.//div[contains(@class,'rounded-full')]]")
	private List<WebElement> trainerItems;

	@StepName("Click Manager Assign Curriculums")
	public void clickManagerAssignCurriculums() {
		try {
			WebElement btn = driver.findElement(By.xpath("//aside//button[contains(.,'Assign Curricul')]"));
			waitUtils.scrollIntoView(btn);
			waitUtils.clickUsingJS(btn);
		} catch (Exception e) {
			navigateToClientRoute(assignCurriculumsButton, "assign-curricula");
		}
		try {
			waitUtils.waitUntil(d -> isManagerAssignCurriculumsPageLoaded(), 5);
		} catch (Exception ignored) {
		}
	}

	@StepName("Verify Manager Assign Curriculums Page is Loaded")
	public boolean isManagerAssignCurriculumsPageLoaded() {
		return waitUtils.waitForUrlContains("assign-curricula", 2)
				|| waitUtils.waitForUrlContains("curriculum-assignment", 2)
				|| !driver.findElements(By.xpath("//h1[contains(.,'Assign Curricul')] | //header//h1")).isEmpty();
	}

	@StepName("Search Trainers")
	public void searchTrainers(String query) {
		By searchBy = By.xpath("//input[contains(@placeholder,'Search Trainers') or contains(@placeholder,'Search')]");
		WebElement input = waitUtils.waitForVisibility(searchBy);
		try {
			clearAndType(input, query);
		} catch (org.openqa.selenium.StaleElementReferenceException e) {
			clearAndType(waitUtils.waitForVisibility(searchBy), query);
		}
	}

	@StepName("Get Trainer Items Count")
	public int getTrainerItemsCount() {
		return trainerItems.size();
	}

	@StepName("Select Trainer Item by Index")
	public void selectTrainer(int index) {
		if (index >= 0 && index < trainerItems.size()) {
			WebElement item = trainerItems.get(index);
			waitUtils.scrollIntoView(item);
			try {
				item.click();
			} catch (Exception e) {
				clickUsingJS(item);
			}
		}
	}

	@StepName("Is Assign Button Enabled")
	public boolean isAssignButtonEnabled() {
		try {
			return assignButton.isEnabled();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click Assign Curriculums Button and Capture Toast")
	public ToastResponse clickAssignCurriculumsButton() {
		waitUtils.waitForVisibility(assignButton);
		waitUtils.waitForClickable(assignButton);
		try {
			assignButton.click();
		} catch (Exception e) {
			clickUsingJS(assignButton);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}