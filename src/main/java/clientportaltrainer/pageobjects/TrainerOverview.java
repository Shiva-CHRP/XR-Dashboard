package clientportaltrainer.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class TrainerOverview extends AbstractComponent {

	public TrainerOverview(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[.//span[normalize-space()='Overview'] or .//span[normalize-space()='Dashboard']] | //button[.//span[normalize-space()='Overview'] or .//span[normalize-space()='Dashboard']]")
	private WebElement overviewButton;

	@FindBy(xpath = "//h1[contains(.,'Dashboard') or contains(.,'Overview')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[contains(normalize-space(),'View All Events')]")
	private WebElement viewAllEventsButton;

	@FindBy(xpath = "//div[contains(@class,'grid')]//div[contains(@class,'cursor-pointer') or contains(@class,'portal-card')]")
	private List<WebElement> kpiCards;

	@StepName("Click Trainer Overview")
	public void clickTrainerOverview() {
		navigateToClientRoute(overviewButton, "dashboard");
	}

	@StepName("Verify Trainer Overview Page is Loaded")
	public boolean isTrainerOverviewPageLoaded() {
		try {
			return waitUtils.waitUntil(d -> {
				String url = d.getCurrentUrl();
				return url != null && !url.contains("/login")
						&& !d.findElements(org.openqa.selenium.By.xpath("//aside//button[.//span[normalize-space()='Overview'] or .//span[normalize-space()='Dashboard']]")).isEmpty();
			}, 12);
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Click View All Events Button")
	public void clickViewAllEvents() {
		waitUtils.waitForClickable(viewAllEventsButton);
		viewAllEventsButton.click();
	}

	@StepName("Get KPI Cards Count")
	public int getKPICardsCount() {
		return kpiCards.size();
	}

	@StepName("Select Training Trends Range: {0}")
	public void selectTrendsRange(String label) {
		org.openqa.selenium.By rangeBtn = org.openqa.selenium.By.xpath(
				"//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ label.toLowerCase() + "')]");
		List<WebElement> matches = driver.findElements(rangeBtn);
		if (!matches.isEmpty()) {
			waitUtils.scrollIntoView(matches.get(0));
			waitUtils.waitForClickable(matches.get(0));
			try {
				matches.get(0).click();
			} catch (Exception e) {
				clickUsingJS(matches.get(0));
			}
			waitUtils.waitUntil(d -> d.findElements(org.openqa.selenium.By.xpath("//*[contains(@class,'animate-spin')]")).isEmpty(), 6);
		}
	}

	@StepName("Select Leaderboard Tab: {0}")
	public boolean selectLeaderboardTab(String label) {
		org.openqa.selenium.By tabBy = org.openqa.selenium.By.xpath(
				"//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
						+ label.toLowerCase() + "')]");
		List<WebElement> matches = driver.findElements(tabBy);
		if (matches.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(matches.get(0));
		waitUtils.waitForClickable(matches.get(0));
		try {
			matches.get(0).click();
		} catch (Exception e) {
			clickUsingJS(matches.get(0));
		}
		return true;
	}

	@StepName("Click View All Recent Results")
	public boolean clickViewAllRecentResults() {
		List<WebElement> btns = driver.findElements(org.openqa.selenium.By.xpath(
				"//button[normalize-space()='View All' or contains(normalize-space(),'View All Results')]"));
		if (btns.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(btns.get(0));
		waitUtils.waitForClickable(btns.get(0));
		try {
			btns.get(0).click();
		} catch (Exception e) {
			clickUsingJS(btns.get(0));
		}
		return waitUtils.waitForUrlContains("sessions", 5);
	}

	@StepName("Check if Dashboard Sections are Rendered")
	public boolean areDashboardSectionsVisible() {
		return !driver.findElements(org.openqa.selenium.By.xpath(
				"//*[contains(normalize-space(),'Training Trends') or contains(normalize-space(),'Event Status Overview') or contains(normalize-space(),'Recent Results') or contains(normalize-space(),'Leaderboards')]"))
				.isEmpty();
	}
}
