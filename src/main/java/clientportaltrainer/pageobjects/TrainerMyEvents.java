package clientportaltrainer.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class TrainerMyEvents extends AbstractComponent {

	public TrainerMyEvents(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Events'] or .//span[normalize-space()='Sessions'] or .//span[normalize-space()='My Events']] | //button[.//span[normalize-space()='Events'] or .//span[normalize-space()='Sessions'] or .//span[normalize-space()='My Events']]")
	private WebElement myEventsButton;

	@FindBy(xpath = "//h1[contains(.,'Event') or contains(.,'Session')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[normalize-space()='My Events' or normalize-space()='Events']")
	private WebElement eventsTab;

	@FindBy(xpath = "//button[normalize-space()='Results']")
	private WebElement resultsTab;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> eventRows;

	@StepName("Click Trainer My Events")
	public void clickTrainerMyEvents() {
		navigateToClientRoute(myEventsButton, "sessions");
	}

	@StepName("Verify Trainer My Events Page is Loaded")
	public boolean isTrainerMyEventsPageLoaded() {
		return waitUtils.waitForUrlContains("sessions", 2)
				|| waitUtils.waitForUrlContains("events", 2)
				|| !driver.findElements(org.openqa.selenium.By.xpath("//h1[contains(.,'Event') or contains(.,'Session')] | //header//h1")).isEmpty();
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
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get Event Rows Count")
	public int getEventRowsCount() {
		return eventRows.size();
	}

	@StepName("Is Empty Table State Displayed")
	public boolean isEmptyTableStateDisplayed() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//td[contains(.,'No') or contains(.,'found') or @colSpan] | //div[contains(.,'No') and contains(.,'found')] | //*[contains(normalize-space(),'No events match') or contains(normalize-space(),'No events assigned')]")).isEmpty()
				|| getEventRowsCount() == 0;
	}

	@StepName("Filter Trainer Events by Status: {0}")
	public boolean filterByStatus(String statusLabel) {
		org.openqa.selenium.By triggerBy = org.openqa.selenium.By.xpath(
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

	@StepName("Clear Trainer Event Filters")
	public void clearFilters() {
		List<WebElement> clearBtns = driver.findElements(org.openqa.selenium.By.xpath(
				"//button[normalize-space()='Clear all' or normalize-space()='Clear Filters' or normalize-space()='Clear']"));
		if (!clearBtns.isEmpty() && clearBtns.get(0).isDisplayed()) {
			clickUsingJS(clearBtns.get(0));
		} else {
			List<WebElement> inputs = driver.findElements(org.openqa.selenium.By.xpath("//input[contains(@placeholder,'Search')]"));
			if (!inputs.isEmpty()) {
				clearAndType(inputs.get(0), "");
				inputs.get(0).sendKeys(org.openqa.selenium.Keys.ENTER);
			}
		}
	}

	@StepName("Click Refresh on Trainer Events")
	public void clickRefresh() {
		List<WebElement> btns = driver.findElements(org.openqa.selenium.By.xpath(
				"//button[@aria-label='Refresh' or contains(normalize-space(),'Refresh')]"));
		if (!btns.isEmpty()) {
			waitUtils.waitForClickable(btns.get(0));
			try {
				btns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(btns.get(0));
			}
		}
	}

	@StepName("Check if Event is Visible in My Events: {0}")
	public boolean hasEventWithName(String eventName) {
		searchEvents(eventName);
		String safe = eventName.replace("'", "");
		org.openqa.selenium.By rowBy = org.openqa.selenium.By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]");
		try {
			waitUtils.waitUntil(d -> !d.findElements(rowBy).isEmpty(), 8);
			return true;
		} catch (Exception e) {
			// Retry once after clicking Refresh in case Staging just published the event
			clickRefresh();
			try {
				waitUtils.waitUntil(d -> !d.findElements(rowBy).isEmpty(), 8);
				return true;
			} catch (Exception ex) {
				return false;
			}
		}
	}

	@StepName("Open Event Detail by Name: {0}")
	public boolean openEventDetailByName(String eventName) {
		if (!hasEventWithName(eventName)) {
			return false;
		}
		String safe = eventName.replace("'", "");
		org.openqa.selenium.By rowBy = org.openqa.selenium.By.xpath("//table//tbody//tr[.//*[contains(normalize-space(),'" + safe + "')]]");
		WebElement row = waitUtils.waitForVisibility(rowBy);
		List<WebElement> actionBtns = row.findElements(org.openqa.selenium.By.xpath(".//button"));
		if (!actionBtns.isEmpty()) {
			clickUsingJS(actionBtns.get(actionBtns.size() - 1));
		} else {
			clickUsingJS(row);
		}
		return waitUtils.waitForUrlContains("/trainer/sessions/", 8);
	}

	@StepName("Open First Event Detail from My Events")
	public boolean openFirstEventDetail() {
		try {
			waitUtils.waitUntil(d -> !d.findElements(org.openqa.selenium.By.xpath("//table//tbody//tr")).isEmpty(), 6);
		} catch (Exception e) {
			return false;
		}
		List<WebElement> rows = driver.findElements(org.openqa.selenium.By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]"));
		if (rows.isEmpty()) {
			return false;
		}
		List<WebElement> btns = rows.get(0).findElements(org.openqa.selenium.By.xpath(".//button"));
		if (!btns.isEmpty()) {
			clickUsingJS(btns.get(btns.size() - 1));
		} else {
			clickUsingJS(rows.get(0));
		}
		return waitUtils.waitForUrlContains("/trainer/sessions/", 8);
	}

	@StepName("Get Current URL Query String")
	public String getCurrentUrl() {
		return driver.getCurrentUrl();
	}
}
