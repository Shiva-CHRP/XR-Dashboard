package clientportalmanager.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

public class ManagerTrainers extends AbstractComponent {

	public ManagerTrainers(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//button[.//span[normalize-space()='Trainer Performance' or normalize-space()='Trainers']]")
	private WebElement trainersNavButton;

	@FindBy(xpath = "//h1[contains(.,'Performance') or contains(.,'Trainers')] | //header//h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> trainerRows;

	@FindBy(xpath = "//button[contains(normalize-space(),'Export')]")
	private WebElement exportButton;

	@StepName("Click Trainers / Trainer Performance from Sidebar")
	public void clickTrainers() {
		navigateToClientRoute(trainersNavButton, "trainer-performance");
	}

	@StepName("Verify Trainers / Trainer Performance Page is Loaded")
	public boolean isTrainersPageLoaded() {
		return waitUtils.waitForUrlContains("trainer-performance", 3)
				|| waitUtils.waitForUrlContains("trainers", 2)
				|| (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Check if Trainer Search Input Is Visible")
	public boolean isSearchInputVisible() {
		return driver.findElements(org.openqa.selenium.By.xpath("//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]"))
				.stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Check if Empty Trainer List State Is Visible")
	public boolean isEmptyStateVisible() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//*[contains(normalize-space(),'No trainers') or contains(normalize-space(),'No results')]"))
				.isEmpty();
	}

	@StepName("Search Trainers")
	public void searchTrainers(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Get Trainer Rows Count")
	public int getTrainerRowsCount() {
		return trainerRows.size();
	}

	@StepName("Check if Trainer Performance Export Button Is Visible")
	public boolean isExportButtonVisible() {
		return driver.findElements(org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Export')]"))
				.stream().anyMatch(WebElement::isDisplayed);
	}

	@StepName("Open First Trainer Detail View if Available")
	public boolean openFirstTrainerDetail() {
		List<WebElement> rows = driver.findElements(org.openqa.selenium.By.xpath("//main//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]"));
		if (rows.isEmpty()) {
			return false;
		}
		List<WebElement> btns = rows.get(0).findElements(org.openqa.selenium.By.xpath(".//button"));
		if (!btns.isEmpty()) {
			clickUsingJS(btns.get(0));
		} else {
			clickUsingJS(rows.get(0));
		}
		return waitUtils.waitForUrlContains("/trainers/", 6) || waitUtils.waitForUrlContains("/trainer-performance/", 4);
	}
}
