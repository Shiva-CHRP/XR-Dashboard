package clientportaltrainer.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class TrainerSessionDetail extends AbstractComponent {

	public TrainerSessionDetail(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//button[contains(normalize-space(),'Back to Events')]")
	private WebElement backToEventsButton;

	@FindBy(xpath = "//main//h1 | //header//h1")
	private WebElement eventTitleHeading;

	@StepName("Verify Trainer Session Detail Page is Loaded")
	public boolean isPageLoaded() {
		try {
			return waitUtils.waitForUrlContains("/trainer/sessions/", 8)
					&& waitUtils.waitUntil(d ->
							!d.findElements(By.xpath("//button[contains(normalize-space(),'Back to Events')]")).isEmpty()
									|| !d.findElements(By.xpath("//main//h1")).isEmpty(), 8);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Get Session Detail Event Title")
	public String getEventTitle() {
		waitUtils.waitForVisibility(eventTitleHeading);
		return eventTitleHeading.getText().trim();
	}

	@StepName("Click Back to Events")
	public void clickBackToEvents() {
		waitUtils.waitForClickable(backToEventsButton);
		try {
			backToEventsButton.click();
		} catch (Exception e) {
			clickUsingJS(backToEventsButton);
		}
		waitUtils.waitForUrlContains("/trainer/sessions", 8);
	}

	@StepName("Switch to Launch Tab")
	public boolean clickLaunchTab() {
		return clickDetailTab("Launch");
	}

	@StepName("Switch to Results Tab")
	public boolean clickResultsTab() {
		return clickDetailTab("Results");
	}

	private boolean clickDetailTab(String label) {
		By tabBy = By.xpath("//button[@role='tab' and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
				+ label.toLowerCase() + "')] | //main//button[normalize-space()='" + label + "']");
		List<WebElement> tabs = driver.findElements(tabBy);
		if (tabs.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(tabs.get(0));
		waitUtils.waitForClickable(tabs.get(0));
		try {
			tabs.get(0).click();
		} catch (Exception e) {
			clickUsingJS(tabs.get(0));
		}
		return true;
	}

	@StepName("Check if Admin-Only Event Actions Are Hidden for Trainer")
	public boolean areAdminActionsHidden() {
		By adminBtnBy = By.xpath(
				"//main//button[normalize-space()='Edit event' or normalize-space()='Cancel Event' or normalize-space()='Publish']");
		return driver.findElements(adminBtnBy).stream().noneMatch(WebElement::isDisplayed);
	}

	@StepName("Get Assigned Modules Count on Detail Page")
	public boolean isAssignedModulesSectionVisible() {
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'Assigned Modules')]")).isEmpty();
	}

	@StepName("Is Participants Section Visible")
	public boolean isParticipantsSectionVisible() {
		return !driver.findElements(By.xpath("//*[contains(normalize-space(),'Event Participants') or contains(normalize-space(),'Participants')]")).isEmpty();
	}

	@StepName("Search Participants on Detail Page: {0}")
	public boolean searchParticipants(String query) {
		List<WebElement> inputs = driver.findElements(By.xpath("//input[contains(@placeholder,'Search by name or user ID') or contains(@placeholder,'Search users')]"));
		if (inputs.isEmpty()) {
			return false;
		}
		clearAndType(inputs.get(0), query);
		return true;
	}

	@StepName("Check if Start Training Action Is Available")
	public boolean isStartTrainingButtonAvailable() {
		By startBy = By.xpath("//main//button[normalize-space()='Start' and not(@disabled)]");
		return driver.findElements(startBy).stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Check if Schedule Date Gate Banner Is Visible")
	public boolean isScheduleGateBannerVisible() {
		return !driver.findElements(By.xpath(
				"//*[contains(normalize-space(),'Training not available yet') or contains(normalize-space(),'Training can only start on') or contains(normalize-space(),'Event has not started yet')]"))
				.isEmpty();
	}

	@StepName("Start First Waiting Participant Training")
	public boolean startFirstParticipantTraining() {
		By startBy = By.xpath("(//main//button[normalize-space()='Start' and not(@disabled)])[1]");
		WebElement startBtn = waitUtils.waitForVisibility(startBy);
		waitUtils.scrollIntoView(startBtn);
		waitUtils.waitForClickable(startBtn);
		try {
			startBtn.click();
		} catch (Exception e) {
			clickUsingJS(startBtn);
		}
		// Stage 4 SessionDetailPage shows inline "Training Code:" on success (toast only fires on error)
		return waitUtils.waitUntil(d ->
				!d.findElements(By.xpath("//*[contains(normalize-space(),'Training Code:')]")).isEmpty()
						|| toastUtils.hasVisibleToast(), 12)
				&& !driver.findElements(By.xpath("//*[contains(normalize-space(),'Training Code:')]")).isEmpty();
	}

	@StepName("Check if Training Code Is Displayed")
	public boolean isTrainingCodeDisplayed() {
		try {
			return waitUtils.waitUntil(d ->
					!d.findElements(By.xpath("//*[contains(normalize-space(),'Training Code:')]")).isEmpty(), 6);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Cancel Active Training")
	public ToastResponse cancelActiveTraining() {
		By cancelBy = By.xpath("(//main//button[normalize-space()='Cancel' and not(@disabled)])[1]");
		WebElement cancelBtn = waitUtils.waitForVisibility(cancelBy);
		waitUtils.scrollIntoView(cancelBtn);
		waitUtils.waitForClickable(cancelBtn);
		try {
			cancelBtn.click();
		} catch (Exception e) {
			clickUsingJS(cancelBtn);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Is Mark as Completed Button Available")
	public boolean isMarkAsCompletedAvailable() {
		By btnBy = By.xpath("//main//button[contains(normalize-space(),'Mark as Completed') and not(@disabled)]");
		return driver.findElements(btnBy).stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Click Mark as Completed")
	public ToastResponse clickMarkAsCompleted() {
		By btnBy = By.xpath("//main//button[contains(normalize-space(),'Mark as Completed') and not(@disabled)]");
		WebElement btn = waitUtils.waitForVisibility(btnBy);
		waitUtils.scrollIntoView(btn);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}
