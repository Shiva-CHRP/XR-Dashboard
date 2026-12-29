package clientportaltrainer.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class TrainerSchedule extends AbstractComponent {

	public TrainerSchedule(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//button[.//span[normalize-space()='Schedule']]")
	private WebElement scheduleNavButton;

	@FindBy(xpath = "//h1[contains(.,'Schedule')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//div[contains(@class,'space-y-2')]//div[contains(@class,'cursor-pointer') or contains(@class,'border')]")
	private List<WebElement> scheduledEventCards;

	@StepName("Click Schedule from Sidebar")
	public void clickSchedule() {
		java.util.List<WebElement> navBtns = driver.findElements(org.openqa.selenium.By.xpath("//aside//button[.//span[normalize-space()='Schedule']]"));
		if (!navBtns.isEmpty()) {
			waitUtils.waitForClickable(navBtns.get(0));
			navBtns.get(0).click();
			return;
		}
		try {
			java.net.URI uri = java.net.URI.create(driver.getCurrentUrl());
			driver.get(uri.getScheme() + "://" + uri.getAuthority() + "/trainer/schedule");
		} catch (Exception e) {
			waitUtils.waitForClickable(scheduleNavButton);
			scheduleNavButton.click();
		}
	}

	@StepName("Verify Schedule Page is Loaded")
	public boolean isSchedulePageLoaded() {
		waitUtils.waitForVisibility(pageHeaderTitle);
		return pageHeaderTitle.isDisplayed();
	}

	@StepName("Get Scheduled Event Cards Count")
	public int getScheduledEventCardsCount() {
		return scheduledEventCards.size();
	}

	@StepName("Check if Event Appears on Schedule: {0}")
	public boolean hasEventOnSchedule(String eventName) {
		String safe = eventName.replace("'", "");
		try {
			return waitUtils.waitUntil(d -> !d.findElements(org.openqa.selenium.By.xpath(
					"//main//*[contains(normalize-space(),'" + safe + "')]")).isEmpty(), 6);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click View Event on First Scheduled Card")
	public boolean clickFirstScheduledEventView() {
		List<WebElement> viewBtns = driver.findElements(org.openqa.selenium.By.xpath(
				"//main//button[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'view event')]"));
		if (viewBtns.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(viewBtns.get(0));
		waitUtils.waitForClickable(viewBtns.get(0));
		try {
			viewBtns.get(0).click();
		} catch (Exception e) {
			clickUsingJS(viewBtns.get(0));
		}
		return waitUtils.waitForUrlContains("/trainer/sessions/", 8);
	}
}
