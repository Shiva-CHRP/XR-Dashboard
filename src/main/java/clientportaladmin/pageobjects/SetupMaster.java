package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class SetupMaster extends AbstractComponent {

	public SetupMaster(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//svg[contains(@class,'lucide-wrench')]] | //button[.//svg[contains(@class,'lucide-wrench')]] | //button[.//span[normalize-space()='Setup']]")
	private WebElement setupMasterNavButton;

	@FindBy(xpath = "//header//h1 | //h1[contains(.,'Master')] | //h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create') or contains(normalize-space(),'Add')]")
	private WebElement createSetupButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> setupRows;

	@StepName("Check if Setup Master is present in sidebar (template-gated)")
	public boolean isSetupMasterPresent() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//button[.//svg[contains(@class,'lucide-wrench')]] | //button[.//span[normalize-space()='Setup']]")).isEmpty();
	}

	@StepName("Click Setup Master from Sidebar")
	public void clickSetupMaster() {
		navigateToClientRoute(setupMasterNavButton, "setup-master");
	}

	@StepName("Verify Setup Master Page is Loaded")
	public boolean isSetupMasterPageLoaded() {
		return waitUtils.waitForUrlContains("setup-master") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Search Setup")
	public void searchSetup(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Search Master Records")
	public void searchMaster(String query) {
		searchSetup(query);
	}

	@StepName("Get Setup Rows Count")
	public int getSetupRowsCount() {
		return setupRows.size();
	}

	@StepName("Create Setup Master Record")
	public ToastResponse createSetup(String name, String description) {
		return performCreateMaster(name, description);
	}

	@StepName("Create Master Record (Generic)")
	public ToastResponse createMaster(String name, String description) {
		return createSetup(name, description);
	}

	@StepName("Edit Setup Master Record")
	public ToastResponse editSetup(String currentName, String newName, String newDescription) {
		return performEditMaster(currentName, newName, newDescription);
	}

	@StepName("Edit Master Record (Generic)")
	public ToastResponse editMaster(String currentName, String newName, String newDescription) {
		return editSetup(currentName, newName, newDescription);
	}

	@StepName("Toggle Setup Status (Deactivate/Reactivate)")
	public ToastResponse toggleStatus(String name) {
		return performToggleMasterStatus(name);
	}

	@StepName("Create Setup Master With Capacity Parameters")
	public ToastResponse createSetupWithCapacity(String name, String description, String hoursPerDay, String eventsPerDay, String targetUtilisationPct) {
		org.openqa.selenium.By createBtnBy = org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Create') or contains(normalize-space(),'Add')]");
		WebElement btn = waitUtils.waitForVisibility(createBtnBy);
		waitUtils.waitForClickable(btn);
		btn.click();
		waitUtils.waitUntil(d -> !d.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']")).isEmpty(), 5);

		WebElement nameInput = waitUtils.waitForVisibility(org.openqa.selenium.By.xpath("//div[@role='dialog']//label[contains(.,'Name')]/..//input | //div[@role='dialog']//input[1]"));
		nameInput.clear();
		nameInput.sendKeys(name);

		fillCapacityFields(hoursPerDay, eventsPerDay, targetUtilisationPct);

		WebElement saveBtn = waitUtils.waitForVisibility(org.openqa.selenium.By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Save')]"));
		waitUtils.waitForClickable(saveBtn);
		saveBtn.click();
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	public void fillCapacityFields(String hoursPerDay, String eventsPerDay, String targetUtilisationPct) {
		if (hoursPerDay != null && !hoursPerDay.isEmpty()) {
			List<WebElement> hrs = driver.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//input[@placeholder='e.g. 8']"));
			if (!hrs.isEmpty()) { hrs.get(0).clear(); hrs.get(0).sendKeys(hoursPerDay); }
		}
		if (eventsPerDay != null && !eventsPerDay.isEmpty()) {
			List<WebElement> evts = driver.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//input[@placeholder='e.g. 4']"));
			if (!evts.isEmpty()) { evts.get(0).clear(); evts.get(0).sendKeys(eventsPerDay); }
		}
		if (targetUtilisationPct != null && !targetUtilisationPct.isEmpty()) {
			List<WebElement> pct = driver.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//input[@placeholder='e.g. 70']"));
			if (!pct.isEmpty()) { pct.get(0).clear(); pct.get(0).sendKeys(targetUtilisationPct); }
		}
	}

	@StepName("Delete Setup Master Record")
	public ToastResponse deleteSetup(String name) {
		return performDeleteMaster(name);
	}
}