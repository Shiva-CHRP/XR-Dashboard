package clientportaltrainer.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class TrainerResults extends AbstractComponent {

	public TrainerResults(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@StepName("Switch to Event Results Inner Tab")
	public boolean clickEventResultsTab() {
		return clickResultsInnerTab("Event");
	}

	@StepName("Switch to Offline Results Inner Tab")
	public boolean clickOfflineResultsTab() {
		return clickResultsInnerTab("Offline");
	}

	private boolean clickResultsInnerTab(String labelContains) {
		By tabBy = By.xpath("//main//button[@role='tab' and contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'"
				+ labelContains.toLowerCase() + "')]");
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
		waitForResultsTableToSettle();
		return true;
	}

	@StepName("Search Trainer Results by User: {0}")
	public void searchUser(String query) {
		By searchBy = By.xpath("//main//input[contains(@placeholder,'Search user') or contains(@placeholder,'Search')]");
		WebElement input = waitUtils.waitForVisibility(searchBy);
		clearAndType(input, query);
		input.sendKeys(org.openqa.selenium.Keys.ENTER);
		waitForResultsTableToSettle();
	}

	@StepName("Clear Trainer Results Filters")
	public void clearFilters() {
		List<WebElement> clearBtns = driver.findElements(By.xpath(
				"//main//button[normalize-space()='Clear all' or normalize-space()='Clear Filters' or normalize-space()='Clear']"));
		if (!clearBtns.isEmpty() && clearBtns.get(0).isDisplayed()) {
			clickUsingJS(clearBtns.get(0));
			waitForResultsTableToSettle();
		} else {
			List<WebElement> inputs = driver.findElements(By.xpath("//main//input[contains(@placeholder,'Search')]"));
			if (!inputs.isEmpty()) {
				clearAndType(inputs.get(0), "");
				inputs.get(0).sendKeys(org.openqa.selenium.Keys.ENTER);
				waitForResultsTableToSettle();
			}
		}
	}

	@StepName("Filter Results by Status/Result Option: {0}")
	public boolean filterByResultStatus(String statusLabel) {
		By triggerBy = By.xpath("//main//button[contains(normalize-space(),'All Status') or contains(normalize-space(),'All Results')] | //main//select");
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
					waitForResultsTableToSettle();
					return true;
				}
			}
			return false;
		}
		try {
			selectDropdownOption(trigger, statusLabel);
			waitForResultsTableToSettle();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Check if Export Button Is Visible")
	public boolean isExportButtonVisible() {
		return driver.findElements(By.xpath("//button[contains(normalize-space(),'Export')]"))
				.stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Get Trainer Results KPI Cards Count")
	public int getKpiCardsCount() {
		return driver.findElements(By.xpath("//main//div[contains(@class,'grid')]//div[contains(@class,'portal-card') or contains(@class,'rounded-')]"))
				.size();
	}

	@StepName("Get Trainer Results Data Row Count")
	public int getResultRowsCount() {
		return driver.findElements(By.xpath("//main//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])]")).size();
	}

	@StepName("Is Empty Results State Displayed")
	public boolean isEmptyStateDisplayed() {
		return getResultRowsCount() == 0
				|| !driver.findElements(By.xpath("//*[contains(normalize-space(),'No results found') or contains(normalize-space(),'No data') or contains(normalize-space(),'No matching')]")).isEmpty();
	}

	@StepName("Open First Attempt History Modal if Available")
	public boolean openFirstAttemptHistoryModal() {
		By attemptsBtnBy = By.xpath(
				"(//main//table//tbody//tr[count(td) > 1]//button[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'attempt') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'attempt') or contains(translate(@title,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'attempt')])[1]");
		List<WebElement> btns = driver.findElements(attemptsBtnBy);
		if (btns.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(btns.get(0));
		clickUsingJS(btns.get(0));
		try {
			waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Open First Certificate Modal if Available")
	public boolean openFirstCertificateModal() {
		By certBtnBy = By.xpath(
				"(//main//table//tbody//tr[count(td) > 1]//button[contains(translate(@aria-label,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'certificate') or contains(translate(@title,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'certificate') or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'certificate')])[1]");
		List<WebElement> btns = driver.findElements(certBtnBy);
		if (btns.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(btns.get(0));
		clickUsingJS(btns.get(0));
		try {
			waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Close Open Modal Dialog")
	public void closeActiveModal() {
		closeDialogIfOpen();
	}

	private void waitForResultsTableToSettle() {
		try {
			waitUtils.waitUntil(d -> d.findElements(By.xpath("//main//*[contains(@class,'animate-spin')]")).isEmpty(), 6);
		} catch (Exception ignored) {}
	}
}
