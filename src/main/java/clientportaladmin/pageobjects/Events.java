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

public class Events extends AbstractComponent {

	public Events(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[not(contains(@class,'justify-between')) and (.//span[normalize-space()='Events'] or .//span[normalize-space()='Sessions'])] | //aside//button[not(contains(@class,'justify-between')) and (.//span[normalize-space()='Events'] or .//span[normalize-space()='Sessions'])]")
	private WebElement eventsNavButton;

	@FindBy(xpath = "//h1[contains(.,'Event')]")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[normalize-space()='Events']")
	private WebElement eventsOuterTab;

	@FindBy(xpath = "//button[normalize-space()='Results']")
	private WebElement resultsOuterTab;

	@FindBy(xpath = "//button[contains(@aria-label,'Create') or contains(normalize-space(),'Create Event') or contains(normalize-space(),'Create Session') or normalize-space()='Create']")
	private WebElement createEventButton;

	@FindBy(xpath = "//input[contains(@class,'fb-search-input') or contains(@placeholder,'Search') or contains(@placeholder,'search') or contains(@placeholder,'event')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Export')]")
	private WebElement exportButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> eventRows;

	@StepName("Click Events from Sidebar")
	public void clickEvents() {
		try {
			WebElement btn = driver.findElement(By.xpath("//aside[contains(@class,'lg:flex')]//button[not(contains(@class,'justify-between')) and .//span[normalize-space()='Events' or normalize-space()='Sessions']]"));
			waitUtils.scrollIntoView(btn);
			waitUtils.clickUsingJS(btn);
		} catch (Exception e) {
			navigateToClientRoute(eventsNavButton, "sessions");
		}
		waitUtils.waitForUrlContains("sessions", 5);
	}

	@StepName("Click Sessions (Backward Compatibility)")
	public void clickSessions() {
		clickEvents();
	}

	@StepName("Verify Events Page is Loaded")
	public boolean isEventsPageLoaded() {
		try {
			return waitUtils.waitForUrlContains("sessions", 5) 
					|| !driver.findElements(By.xpath("//h1[contains(.,'Event') or contains(.,'Session')]")).isEmpty();
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch to Events Tab")
	public void switchToEventsTab() {
		waitUtils.waitForClickable(eventsOuterTab);
		eventsOuterTab.click();
	}

	@StepName("Switch to Results Tab")
	public void switchToResultsTab() {
		waitUtils.waitForClickable(resultsOuterTab);
		resultsOuterTab.click();
	}

	@StepName("Click Create Event")
	public void clickCreateEvent() {
		waitUtils.waitForClickable(createEventButton);
		createEventButton.click();
	}

	@StepName("Verify Create Event Page is Loaded")
	public boolean isCreateEventPageLoaded() {
		return waitUtils.waitForUrlContains("sessions/create", 5)
				|| !driver.findElements(By.xpath("//h1[contains(.,'Create Event') or contains(.,'Create Session')]")).isEmpty();
	}

	@StepName("Cancel Create Event and Return")
	public void cancelCreateEvent() {
		By backBtnBy = By.xpath("//button[@aria-label='Back' or contains(normalize-space(),'Cancel')]");
		List<WebElement> backBtns = driver.findElements(backBtnBy);
		if (!backBtns.isEmpty()) {
			backBtns.get(0).click();
		} else {
			clickEvents();
		}
	}

	@StepName("Search Events")
	public void searchEvents(String query) {
		List<WebElement> clearAll = driver.findElements(By.xpath("//button[normalize-space()='Clear all']"));
		if (!clearAll.isEmpty() && clearAll.get(0).isDisplayed()) {
			clickUsingJS(clearAll.get(0));
		}
		By searchBy = By.xpath("//input[contains(@placeholder,'Search events') or contains(@placeholder,'Search')]");
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				WebElement input = waitUtils.waitForVisibility(searchBy);
				clearAndType(input, query);
				input.sendKeys(org.openqa.selenium.Keys.ENTER);
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
	}

	@StepName("Get Event Rows Count")
	public int getEventRowsCount() {
		return eventRows.size();
	}

	@StepName("Create Event/Session: {0}")
	public ToastResponse createEvent(String eventName, String location) {
		clickCreateEvent();
		waitUtils.waitUntil(d -> isCreateEventPageLoaded(), 6);

		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"(//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')])[1]"));
		clearAndType(nameInput, eventName);

		List<WebElement> inputs = driver.findElements(By.xpath("//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')]"));
		if (inputs.size() >= 2 && location != null) {
			clearAndType(inputs.get(1), location);
		}

		// Populate non-colliding future date via native React value setter so locale dd/MM/yyyy masks cannot scramble yyyy-MM-dd
		String futureDate = java.time.LocalDate.now().plusDays(10 + (int) (System.currentTimeMillis() % 14)).toString();
		List<WebElement> dates = driver.findElements(By.xpath("//input[@type='date']"));
		for (WebElement d : dates) {
			if (d.getAttribute("value") == null || d.getAttribute("value").isEmpty()) {
				setNativeInputValue(d, futureDate);
			}
		}

		// Populate valid 24h time for native input[type="time"] if blank
		List<WebElement> times = driver.findElements(By.xpath("//input[@type='time']"));
		for (WebElement t : times) {
			if (t.getAttribute("value") == null || t.getAttribute("value").isEmpty()) {
				setNativeInputValue(t, "10:00");
			}
		}

		// Select first available training module (required even for Save as Draft in Stage 4 backend)
		List<WebElement> selectModulesBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Select Modules')]"));
		if (!selectModulesBtns.isEmpty()) {
			waitUtils.scrollIntoView(selectModulesBtns.get(0));
			clickUsingJS(selectModulesBtns.get(0));
			By firstCheckboxBy = By.xpath("//div[@role='dialog']//input[@type='checkbox']");
			WebElement firstCb = waitUtils.waitForVisibility(firstCheckboxBy);
			if (!firstCb.isSelected()) {
				clickUsingJS(firstCb);
			}
			By confirmModsBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save') or contains(normalize-space(),'Apply')][not(@disabled)]");
			clickUsingJS(waitUtils.waitForVisibility(confirmModsBy));
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		// Select first available trainer if picker enabled
		List<WebElement> selectTrainerBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Select Trainer') and not(@disabled)]"));
		if (!selectTrainerBtns.isEmpty()) {
			waitUtils.scrollIntoView(selectTrainerBtns.get(0));
			clickUsingJS(selectTrainerBtns.get(0));
			By anyTrainerBy = By.xpath("//div[@role='dialog']//button[contains(@class,'trainer-row')]");
			waitUtils.waitUntil(d -> !d.findElements(anyTrainerBy).isEmpty(), 6);
			By firstTrainerBy = By.xpath("(//div[@role='dialog']//button[contains(@class,'trainer-row') and not(@disabled)])[1]");
			List<WebElement> availTrainers = driver.findElements(firstTrainerBy);
			if (!availTrainers.isEmpty()) {
				clickUsingJS(availTrainers.get(0));
				By confirmTrainerBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmTrainerBy));
			} else {
				List<WebElement> cancelBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']"));
				if (!cancelBtns.isEmpty()) clickUsingJS(cancelBtns.get(0));
			}
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		// Assign first available employee (required by Stage 4 draft validation; scoped to //main to avoid sidebar nav)
		List<WebElement> assignBtns = driver.findElements(By.xpath("//main//button[(normalize-space()='+ Assign' or normalize-space()='Assign') and not(@disabled)]"));
		if (!assignBtns.isEmpty()) {
			waitUtils.scrollIntoView(assignBtns.get(0));
			clickUsingJS(assignBtns.get(0));
			By firstEmpCbBy = By.xpath("(//div[@role='dialog']//div[@role='presentation' and not(contains(@style,'not-allowed'))]//button[@role='checkbox'])[1]");
			clickUsingJS(waitUtils.waitForVisibility(firstEmpCbBy));
			By confirmEmpBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
			clickUsingJS(waitUtils.waitForVisibility(confirmEmpBy));
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath(
				"//button[contains(normalize-space(),'Save as Draft') or normalize-space()='Save Draft'] | //button[@type='submit' or contains(normalize-space(),'Publish') or normalize-space()='Save']"));
		waitUtils.scrollIntoView(submitBtn);
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	private void openEventRowMenuAction(String eventName, String actionLabel) {
		if ("Edit".equalsIgnoreCase(actionLabel)) {
			try {
				selectTabByLabel("My Events");
			} catch (Exception ignored) {
			}
		}
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		By rowBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]");
		waitUtils.waitUntil(d -> d.findElements(rowBy).size() == 1 || !d.findElements(rowBy).isEmpty(), 8);
		By menuBtnBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		try {
			clickMenuTriggerAndSelect(menuBtnBy, actionLabel);
		} catch (org.openqa.selenium.StaleElementReferenceException stale) {
			waitUtils.waitForVisibility(menuBtnBy);
			clickMenuTriggerAndSelect(menuBtnBy, actionLabel);
		}
	}

	@StepName("Edit Event/Session: {0} -> {1}")
	public ToastResponse editEvent(String currentName, String updatedName) {
		openEventRowMenuAction(currentName, "Edit");
		waitUtils.waitForUrlContains("/edit", 8);
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"(//main//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')])[1]"));
		clearAndType(nameInput, updatedName);
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//button[contains(normalize-space(),'Save as Draft') or normalize-space()='Save' or contains(normalize-space(),'Update')] | //button[@type='submit']"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("View Event/Session Detail via Row Menu: {0}")
	public boolean viewEvent(String eventName) {
		openEventRowMenuAction(eventName, "View");
		boolean loaded = waitUtils.waitForUrlContains("sessions/", 6);
		clickEvents();
		return loaded;
	}

	@StepName("Cancel Event/Session with Reason: {0}")
	public ToastResponse cancelEvent(String eventName, String reason) {
		openEventRowMenuAction(eventName, "Cancel");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		List<WebElement> textareas = driver.findElements(By.xpath("//div[@role='dialog']//textarea"));
		if (!textareas.isEmpty() && reason != null) {
			clearAndType(textareas.get(0), reason);
		}
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Cancel Event')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Event/Session: {0}")
	public ToastResponse deleteEvent(String eventName) {
		if (!driver.getCurrentUrl().endsWith("/sessions")) {
			clickEvents();
		}
		openEventRowMenuAction(eventName, "Delete");
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm') or contains(normalize-space(),'Move to Recovery')]"));
		clickUsingJS(confirmBtn);
		return toastUtils.captureToast();
	}

	@StepName("Create and Publish Event for Trainer: {0} (trainerHint={2})")
	public ToastResponse createAndPublishEventForTrainer(String eventName, String location, String trainerNameHint, boolean scheduleToday) {
		clickCreateEvent();
		waitUtils.waitUntil(d -> isCreateEventPageLoaded(), 8);

		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"(//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')])[1]"));
		clearAndType(nameInput, eventName);

		List<WebElement> inputs = driver.findElements(By.xpath("//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')]"));
		if (inputs.size() >= 2 && location != null) {
			clearAndType(inputs.get(1), location);
		}

		// Date: schedule today when explicitly requested, otherwise future non-colliding date (+2 days) so event stays 'Scheduled' and deletable
		java.time.LocalDate startLocal = scheduleToday
				? java.time.LocalDate.now()
				: java.time.LocalDate.now().plusDays(2);
		String targetDate = startLocal.toString();
		List<WebElement> dates = driver.findElements(By.xpath("//input[@type='date']"));
		for (int i = 0; i < dates.size(); i++) {
			WebElement d = dates.get(i);
			if (d.getAttribute("value") == null || d.getAttribute("value").isEmpty()) {
				String val = (i >= 1) ? startLocal.plusDays(3).toString() : targetDate;
				setNativeInputValue(d, val);
			}
		}

		List<WebElement> times = driver.findElements(By.xpath("//input[@type='time']"));
		for (WebElement t : times) {
			if (t.getAttribute("value") == null || t.getAttribute("value").isEmpty()) {
				setNativeInputValue(t, "10:00");
			}
		}

		// Select first available training module
		List<WebElement> selectModulesBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Select Modules')]"));
		if (!selectModulesBtns.isEmpty()) {
			waitUtils.scrollIntoView(selectModulesBtns.get(0));
			clickUsingJS(selectModulesBtns.get(0));
			By firstCheckboxBy = By.xpath("//div[@role='dialog']//input[@type='checkbox']");
			WebElement firstCb = waitUtils.waitForVisibility(firstCheckboxBy);
			if (!firstCb.isSelected()) {
				clickUsingJS(firstCb);
			}
			By confirmModsBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save') or contains(normalize-space(),'Apply')][not(@disabled)]");
			clickUsingJS(waitUtils.waitForVisibility(confirmModsBy));
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		// Select target trainer by name hint (matches Stage 4 trainer.name inside button.trainer-row); avoid silently assigning the wrong trainer
		List<WebElement> selectTrainerBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Select Trainer') and not(@disabled)]"));
		if (!selectTrainerBtns.isEmpty()) {
			waitUtils.scrollIntoView(selectTrainerBtns.get(0));
			clickUsingJS(selectTrainerBtns.get(0));
			By anyTrainerBy = By.xpath("//div[@role='dialog']//button[contains(@class,'trainer-row')]");
			waitUtils.waitUntil(d -> !d.findElements(anyTrainerBy).isEmpty(), 10);
			WebElement chosenTrainer = null;
			List<WebElement> availTrainers = driver.findElements(By.xpath("//div[@role='dialog']//button[contains(@class,'trainer-row') and not(@disabled)]"));
			if (trainerNameHint != null && !trainerNameHint.isBlank()) {
				String hintLower = trainerNameHint.toLowerCase();
				for (WebElement tr : availTrainers) {
					if (tr.getText() != null && tr.getText().toLowerCase().contains(hintLower)) {
						chosenTrainer = tr;
						break;
					}
				}
				if (chosenTrainer == null) {
					List<WebElement> allMatches = driver.findElements(anyTrainerBy);
					StringBuilder seen = new StringBuilder();
					for (WebElement tr : allMatches) {
						seen.append("[").append(tr.getText().replace("\n", " ")).append(" disabled=").append(!tr.isEnabled()).append("] ");
					}
					throw new IllegalStateException("Target trainer matching '" + trainerNameHint + "' was not available in picker: " + seen);
				}
			} else if (!availTrainers.isEmpty()) {
				chosenTrainer = availTrainers.get(0);
			}
			if (chosenTrainer != null) {
				clickUsingJS(chosenTrainer);
				By confirmTrainerBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmTrainerBy));
			} else {
				List<WebElement> cancelBtns = driver.findElements(By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel']"));
				if (!cancelBtns.isEmpty()) clickUsingJS(cancelBtns.get(0));
			}
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		// Assign first available employee
		List<WebElement> assignBtns = driver.findElements(By.xpath("//main//button[(normalize-space()='+ Assign' or normalize-space()='Assign') and not(@disabled)]"));
		if (!assignBtns.isEmpty()) {
			waitUtils.scrollIntoView(assignBtns.get(0));
			clickUsingJS(assignBtns.get(0));
			By firstEmpCbBy = By.xpath("(//div[@role='dialog']//div[@role='presentation' and not(contains(@style,'not-allowed'))]//button[@role='checkbox'])[1]");
			clickUsingJS(waitUtils.waitForVisibility(firstEmpCbBy));
			By confirmEmpBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
			clickUsingJS(waitUtils.waitForVisibility(confirmEmpBy));
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		}

		// Prefer Publish so the event is immediately visible to the assigned Trainer; fall back to Save Draft if disabled
		By publishBy = By.xpath("//main//button[normalize-space()='Publish' and not(@disabled)]");
		List<WebElement> publishBtns = driver.findElements(publishBy);
		WebElement submitBtn = !publishBtns.isEmpty()
				? publishBtns.get(0)
				: waitUtils.waitForVisibility(By.xpath("//button[contains(normalize-space(),'Save as Draft') or normalize-space()='Save Draft'] | //button[@type='submit']"));
		waitUtils.scrollIntoView(submitBtn);
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}