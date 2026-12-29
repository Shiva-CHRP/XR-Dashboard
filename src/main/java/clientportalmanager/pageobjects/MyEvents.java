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

public class MyEvents extends AbstractComponent {

	public MyEvents(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[not(contains(@class,'justify-between')) and .//span[normalize-space()='My Events' or normalize-space()='Events' or normalize-space()='Sessions']] | //aside//button[not(contains(@class,'justify-between')) and .//span[normalize-space()='My Events' or normalize-space()='Events' or normalize-space()='Sessions']]")
	private WebElement myEventsButton;

	@FindBy(xpath = "//h1[contains(.,'Event') or contains(.,'Session')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//main//button[@role='tab' and (normalize-space()='Events' or normalize-space()='My Events')] | (//main//button[normalize-space()='Events' or normalize-space()='My Events'])[1]")
	private WebElement eventsTab;

	@FindBy(xpath = "//main//button[@role='tab' and normalize-space()='Results'] | (//main//button[normalize-space()='Results'])[1]")
	private WebElement resultsTab;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create Event')]")
	private WebElement createEventButton;

	@FindBy(xpath = "//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]")
	private List<WebElement> eventRows;

	@StepName("Click Manager My Events")
	public void clickManagerMyEvents() {
		try {
			WebElement btn = driver.findElement(By.xpath("//aside[contains(@class,'lg:flex')]//button[not(contains(@class,'justify-between')) and .//span[normalize-space()='My Events' or normalize-space()='Events' or normalize-space()='Sessions']] | //aside//button[not(contains(@class,'justify-between')) and contains(.,'My Events')]"));
			waitUtils.scrollIntoView(btn);
			waitUtils.clickUsingJS(btn);
		} catch (Exception e) {
			navigateToClientRoute(myEventsButton, "sessions");
		}
		waitUtils.waitForUrlContains("sessions", 8);
	}

	@StepName("Verify My Events Page is Loaded")
	public boolean isMyEventsPageLoaded() {
		try {
			return waitUtils.waitUntil(d -> {
				String url = d.getCurrentUrl();
				return (url != null && (url.contains("sessions") || url.contains("events")))
						|| !d.findElements(By.xpath("//main//h1[contains(.,'Event') or contains(.,'Session')]")).isEmpty();
			}, 8);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Switch to Events Tab")
	public void clickEventsTab() {
		waitUtils.waitForClickable(eventsTab);
		eventsTab.click();
	}

	@StepName("Switch to Results Tab")
	public void clickResultsTab() {
		waitUtils.waitForClickable(resultsTab);
		resultsTab.click();
	}

	@StepName("Search Events")
	public void searchEvents(String query) {
		clearAndType(searchInput, query);
		try {
			waitUtils.waitUntil(d -> !d.findElements(By.xpath("//table//tbody//tr")).isEmpty(), 3);
		} catch (Exception ignored) {
		}
	}

	@StepName("Get Event Rows Count")
	public int getEventRowsCount() {
		return driver.findElements(By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]")).size();
	}

	@StepName("Is Empty Table State Displayed")
	public boolean isEmptyTableStateDisplayed() {
		return !driver.findElements(By.xpath("//td[contains(.,'No') or contains(.,'found') or @colSpan or @colspan] | //div[contains(.,'No') and contains(.,'found')]")).isEmpty()
				|| getEventRowsCount() == 0;
	}

	@StepName("Click Create Event")
	public void clickCreateEvent() {
		By createBtnBy = By.xpath("//button[normalize-space()='Create' or contains(@aria-label,'Create event') or contains(normalize-space(),'Create Event') or contains(normalize-space(),'Create event')]");
		WebElement btn = waitUtils.waitForVisibility(createBtnBy);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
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
			clickManagerMyEvents();
		}
	}

	private void openRowMenuForEvent(String eventName, String actionLabel) {
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		By rowBy = By.xpath("//table//tbody//tr[count(td) > 1 and .//*[contains(normalize-space(),'" + safe + "')]]");
		waitUtils.waitUntil(d -> !d.findElements(rowBy).isEmpty(), 8);
		By menuBtnBy = By.xpath("//table//tbody//tr[count(td) > 1 and .//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		try {
			clickMenuTriggerAndSelect(menuBtnBy, actionLabel);
		} catch (org.openqa.selenium.StaleElementReferenceException stale) {
			waitUtils.waitForVisibility(menuBtnBy);
			clickMenuTriggerAndSelect(menuBtnBy, actionLabel);
		}
	}

	@StepName("Filter Manager Events by Status: {0}")
	public boolean filterByStatus(String statusLabel) {
		By triggerBy = By.xpath(
				"//main//button[contains(normalize-space(),'All Status') or contains(normalize-space(),'Scheduled') or contains(normalize-space(),'In Progress') or contains(normalize-space(),'Completed') or contains(normalize-space(),'Cancelled') or contains(normalize-space(),'Draft')] | //main//select");
		List<WebElement> triggers = driver.findElements(triggerBy);
		if (triggers.isEmpty()) {
			return false;
		}
		WebElement trigger = triggers.get(0);
		if ("select".equalsIgnoreCase(trigger.getTagName())) {
			org.openqa.selenium.support.ui.Select sel = new org.openqa.selenium.support.ui.Select(trigger);
			for (WebElement opt : sel.getOptions()) {
				if (opt.getText().trim().equalsIgnoreCase(statusLabel) || opt.getText().toLowerCase().contains(statusLabel.toLowerCase())) {
					sel.selectByVisibleText(opt.getText());
					return true;
				}
			}
			return false;
		}
		try {
			selectDropdownOption(trigger, statusLabel);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Clear Manager Event Filters")
	public void clearFilters() {
		List<WebElement> clearBtns = driver.findElements(By.xpath(
				"//button[normalize-space()='Clear all' or normalize-space()='Clear Filters' or normalize-space()='Clear']"));
		if (!clearBtns.isEmpty() && clearBtns.get(0).isDisplayed()) {
			clickUsingJS(clearBtns.get(0));
		} else {
			List<WebElement> inputs = driver.findElements(By.xpath("//main//input[contains(@placeholder,'Search')]"));
			if (!inputs.isEmpty()) {
				clearAndType(inputs.get(0), "");
				inputs.get(0).sendKeys(org.openqa.selenium.Keys.ENTER);
			}
		}
	}

	@StepName("Click Refresh on Manager Events")
	public void clickRefresh() {
		List<WebElement> btns = driver.findElements(By.xpath("//button[@aria-label='Refresh' or contains(normalize-space(),'Refresh')]"));
		if (!btns.isEmpty()) {
			waitUtils.waitForClickable(btns.get(0));
			try {
				btns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(btns.get(0));
			}
		}
	}

	@StepName("Get Event Status Badge for: {0}")
	public String getEventStatus(String eventName) {
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		By rowBy = By.xpath("//table//tbody//tr[count(td) > 1 and .//*[contains(normalize-space(),'" + safe + "')]]");
		try {
			WebElement row = waitUtils.waitForVisibility(rowBy);
			return row.getText();
		} catch (Exception e) {
			return "";
		}
	}

	@StepName("Validate Short Cancellation Reason Error on Event: {0}")
	public boolean verifyShortCancelReasonBlocked(String eventName, String shortReason) {
		openRowMenuForEvent(eventName, "Cancel");
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		List<WebElement> reasonTextareas = driver.findElements(By.xpath("//div[@role='dialog']//textarea"));
		if (!reasonTextareas.isEmpty()) {
			clearAndType(reasonTextareas.get(0), shortReason);
		}
		By confirmCancelBtnBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm cancellation') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm')]");
		List<WebElement> confirmBtns = driver.findElements(confirmCancelBtnBy);
		if (!confirmBtns.isEmpty()) {
			clickUsingJS(confirmBtns.get(0));
		}
		// Dialog must stay open when reason < 20 characters
		boolean stillOpen = !driver.findElements(By.xpath("//div[@role='dialog']//textarea")).isEmpty();
		closeDialogIfOpen();
		try {
			waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
		} catch (Exception ignored) {}
		return stillOpen;
	}

	@StepName("Manager Cancel Event with Reason")
	public ToastResponse cancelEvent(String eventName, String reason) {
		openRowMenuForEvent(eventName, "Cancel");
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		By reasonBy = By.xpath("//div[@role='dialog']//textarea");
		List<WebElement> reasonTextareas = driver.findElements(reasonBy);
		if (!reasonTextareas.isEmpty()) {
			clearAndType(reasonTextareas.get(0), reason);
		}

		By confirmCancelBtnBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm cancellation') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'confirm')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmCancelBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			confirmBtn.click();
		} catch (Exception e) {
			clickUsingJS(confirmBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Manager Delete Event")
	public ToastResponse deleteEvent(String eventName) {
		openRowMenuForEvent(eventName, "Delete");
		By confirmDeleteBtnBy = By.xpath("//div[@role='dialog']//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete event') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'delete')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmDeleteBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			confirmBtn.click();
		} catch (Exception e) {
			clickUsingJS(confirmBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Manager Create Event/Session: {0}")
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

		// Populate future date via native React value setter
		String futureDate = java.time.LocalDate.now().plusDays(10 + (int) (System.currentTimeMillis() % 14)).toString();
		List<WebElement> dates = driver.findElements(By.xpath("//input[@type='date']"));
		for (WebElement d : dates) {
			if (d.getAttribute("value") == null || d.getAttribute("value").isEmpty()) {
				setNativeInputValue(d, futureDate);
			}
		}

		// Populate valid 24h time
		List<WebElement> times = driver.findElements(By.xpath("//input[@type='time']"));
		for (WebElement t : times) {
			if (t.getAttribute("value") == null || t.getAttribute("value").isEmpty()) {
				setNativeInputValue(t, "10:00");
			}
		}

		// Select first available training module (required even for Save as Draft in Stage 4)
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
			try {
				waitUtils.waitUntil(d -> !d.findElements(anyTrainerBy).isEmpty(), 4);
			} catch (Exception ignored) {
			}
			By firstTrainerBy = By.xpath("(//div[@role='dialog']//button[contains(@class,'trainer-row') and not(@disabled)])[1]");
			List<WebElement> availTrainers = driver.findElements(firstTrainerBy);
			if (!availTrainers.isEmpty()) {
				clickUsingJS(availTrainers.get(0));
				By confirmTrainerBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmTrainerBy));
			} else {
				closeDialogIfOpen();
			}
			try {
				waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
			} catch (Exception ignored) {
			}
		}

		// Assign first available employee when department has eligible users
		List<WebElement> assignBtns = driver.findElements(By.xpath("//main//button[(normalize-space()='+ Assign' or normalize-space()='Assign') and not(@disabled)]"));
		if (!assignBtns.isEmpty()) {
			waitUtils.scrollIntoView(assignBtns.get(0));
			clickUsingJS(assignBtns.get(0));
			By firstEmpCbBy = By.xpath("(//div[@role='dialog']//div[@role='presentation' and not(contains(@style,'not-allowed'))]//button[@role='checkbox'])[1]");
			try {
				waitUtils.waitUntil(d -> !d.findElements(firstEmpCbBy).isEmpty(), 4);
			} catch (Exception ignored) {
			}
			List<WebElement> empCbs = driver.findElements(firstEmpCbBy);
			if (!empCbs.isEmpty()) {
				clickUsingJS(empCbs.get(0));
				By confirmEmpBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmEmpBy));
			} else {
				closeDialogIfOpen();
			}
			try {
				waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
			} catch (Exception ignored) {
			}
		}

		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath(
				"//button[contains(normalize-space(),'Save as Draft') or normalize-space()='Save Draft'] | //button[@type='submit' or contains(normalize-space(),'Publish') or normalize-space()='Save']"));
		waitUtils.scrollIntoView(submitBtn);
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Manager View Event Detail via Row Menu: {0}")
	public boolean viewEvent(String eventName) {
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		By menuBtnBy = By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]//button[@aria-haspopup='menu' or .//svg]");
		clickMenuTriggerAndSelect(menuBtnBy, "View");
		boolean loaded = waitUtils.waitForUrlContains("sessions/", 6);
		clickManagerMyEvents();
		return loaded;
	}

	@StepName("Check if Event Exists in Manager My Events: {0}")
	public boolean hasEventWithName(String eventName) {
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		By rowBy = By.xpath("//table//tbody//tr[count(td) > 1 and .//*[contains(normalize-space(),'" + safe + "')]]");
		try {
			waitUtils.waitUntil(d -> !d.findElements(rowBy).isEmpty(), 8);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Manager Create and Publish Scheduled Event for Trainer: {0} (trainerHint={2})")
	public ToastResponse createAndPublishEventForTrainer(String eventName, String location, String trainerNameHint) {
		clickCreateEvent();
		waitUtils.waitUntil(d -> isCreateEventPageLoaded(), 8);

		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"(//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')])[1]"));
		clearAndType(nameInput, eventName);

		List<WebElement> inputs = driver.findElements(By.xpath("//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')]"));
		if (inputs.size() >= 2 && location != null) {
			clearAndType(inputs.get(1), location);
		}

		// Schedule +2 days so status stays 'Scheduled' (deletable and cancellable cleanly)
		java.time.LocalDate startLocal = java.time.LocalDate.now().plusDays(2);
		String targetDate = startLocal.toString();
		List<WebElement> dates = driver.findElements(By.xpath("//input[@type='date']"));
		for (int i = 0; i < dates.size(); i++) {
			WebElement d = dates.get(i);
			if (d.getAttribute("value") == null || d.getAttribute("value").isEmpty()) {
				setNativeInputValue(d, i >= 1 ? startLocal.plusDays(3).toString() : targetDate);
			}
		}

		List<WebElement> times = driver.findElements(By.xpath("//input[@type='time']"));
		for (WebElement t : times) {
			if (t.getAttribute("value") == null || t.getAttribute("value").isEmpty()) {
				setNativeInputValue(t, "10:00");
			}
		}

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

		// Strictly match target trainer if picker available (fail clearly if busy/absent)
		List<WebElement> selectTrainerBtns = driver.findElements(By.xpath("//button[contains(normalize-space(),'Select Trainer') and not(@disabled)]"));
		if (!selectTrainerBtns.isEmpty()) {
			waitUtils.scrollIntoView(selectTrainerBtns.get(0));
			clickUsingJS(selectTrainerBtns.get(0));
			By anyTrainerBy = By.xpath("//div[@role='dialog']//button[contains(@class,'trainer-row')]");
			By emptyTrainerBy = By.xpath("//div[@role='dialog']//*[contains(normalize-space(),'No trainers found')]");
			waitUtils.waitUntil(d -> !d.findElements(anyTrainerBy).isEmpty() || !d.findElements(emptyTrainerBy).isEmpty(), 10);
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
					closeDialogIfOpen();
					throw new IllegalStateException("Target trainer matching '" + trainerNameHint + "' was not available in Manager trainer picker.");
				}
			} else if (!availTrainers.isEmpty()) {
				chosenTrainer = availTrainers.get(0);
			}
			if (chosenTrainer != null) {
				clickUsingJS(chosenTrainer);
				By confirmTrainerBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmTrainerBy));
			} else {
				closeDialogIfOpen();
			}
			try {
				waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
			} catch (Exception ignored) {}
		}

		List<WebElement> assignBtns = driver.findElements(By.xpath("//main//button[(normalize-space()='+ Assign' or normalize-space()='Assign') and not(@disabled)]"));
		if (!assignBtns.isEmpty()) {
			waitUtils.scrollIntoView(assignBtns.get(0));
			clickUsingJS(assignBtns.get(0));
			By firstEmpCbBy = By.xpath("(//div[@role='dialog']//div[@role='presentation' and not(contains(@style,'not-allowed'))]//button[@role='checkbox'])[1]");
			try {
				waitUtils.waitUntil(d -> !d.findElements(firstEmpCbBy).isEmpty(), 4);
			} catch (Exception ignored) {}
			List<WebElement> empCbs = driver.findElements(firstEmpCbBy);
			if (!empCbs.isEmpty()) {
				clickUsingJS(empCbs.get(0));
				By confirmEmpBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm') or contains(normalize-space(),'Save')][not(@disabled)]");
				clickUsingJS(waitUtils.waitForVisibility(confirmEmpBy));
			} else {
				closeDialogIfOpen();
			}
			try {
				waitUtils.waitForInvisibility(By.xpath("//div[@role='dialog']"));
			} catch (Exception ignored) {}
		}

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

	@StepName("Manager Edit Event/Session: {0} -> {1}")
	public ToastResponse editEvent(String currentName, String updatedName) {
		openRowMenuForEvent(currentName, "Edit");
		waitUtils.waitForUrlContains("/edit", 8);
		WebElement nameInput = waitUtils.waitForVisibility(By.xpath(
				"(//main//input[not(@type='date') and not(@type='time') and not(@type='checkbox') and not(@type='search')])[1]"));
		clearAndType(nameInput, updatedName);
		WebElement saveBtn = waitUtils.waitForVisibility(By.xpath("//button[contains(normalize-space(),'Save as Draft') or @type='submit' or normalize-space()='Save' or contains(normalize-space(),'Update')]"));
		clickUsingJS(saveBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}