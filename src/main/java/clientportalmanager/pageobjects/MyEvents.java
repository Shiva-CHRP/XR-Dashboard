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

	@StepName("Manager Cancel Event with Reason")
	public ToastResponse cancelEvent(String eventName, String reason) {
		searchEvents(eventName);
		if (getEventRowsCount() == 0) {
			return null;
		}
		By actionMenuBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[.//svg or @aria-haspopup='menu']");
		List<WebElement> menus = driver.findElements(actionMenuBy);
		if (menus.isEmpty()) {
			return null;
		}
		WebElement actionMenu = waitUtils.waitForVisibility(actionMenuBy);
		waitUtils.waitForClickable(actionMenu);
		try {
			actionMenu.click();
		} catch (Exception e) {
			clickUsingJS(actionMenu);
		}

		By cancelItemBy = By.xpath("//div[@role='menuitem' and (contains(.,'Cancel') or contains(.,'Cancel Event'))]");
		WebElement cancelItem = waitUtils.waitForVisibility(cancelItemBy);
		waitUtils.waitForClickable(cancelItem);
		try {
			cancelItem.click();
		} catch (Exception e) {
			clickUsingJS(cancelItem);
		}

		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		By reasonBy = By.xpath("//div[@role='dialog']//textarea");
		List<WebElement> reasonTextareas = driver.findElements(reasonBy);
		if (!reasonTextareas.isEmpty()) {
			reasonTextareas.get(0).clear();
			reasonTextareas.get(0).sendKeys(reason);
		}

		By confirmCancelBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Confirm Cancellation') or contains(.,'Confirm')]");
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
		searchEvents(eventName);
		if (getEventRowsCount() == 0) {
			return null;
		}
		By actionMenuBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[.//svg or @aria-haspopup='menu']");
		WebElement actionMenu = waitUtils.waitForVisibility(actionMenuBy);
		waitUtils.waitForClickable(actionMenu);
		try {
			actionMenu.click();
		} catch (Exception e) {
			clickUsingJS(actionMenu);
		}

		By deleteItemBy = By.xpath("//div[@role='menuitem' and contains(.,'Delete')]");
		WebElement deleteItem = waitUtils.waitForVisibility(deleteItemBy);
		waitUtils.waitForClickable(deleteItem);
		try {
			deleteItem.click();
		} catch (Exception e) {
			clickUsingJS(deleteItem);
		}

		By confirmDeleteBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete Event') or contains(.,'Delete')]");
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
		WebElement submitBtn = waitUtils.waitForVisibility(By.xpath(
				"//button[@type='submit' or contains(normalize-space(),'Create') or contains(normalize-space(),'Publish') or normalize-space()='Save']"));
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

	@StepName("Manager Edit Event/Session: {0} -> {1}")
	public ToastResponse editEvent(String currentName, String updatedName) {
		searchEvents(currentName);
		By actionMenuBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[@aria-haspopup='menu' or .//svg]");
		clickMenuTriggerAndSelect(actionMenuBy, "Edit");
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