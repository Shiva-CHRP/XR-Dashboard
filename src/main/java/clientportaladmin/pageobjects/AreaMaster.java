package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class AreaMaster extends AbstractComponent {

	public AreaMaster(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//svg[contains(@class,'lucide-map-pin')]] | //button[.//svg[contains(@class,'lucide-map-pin')]] | //button[.//span[normalize-space()='Area'] or .//span[normalize-space()='Mine']]")
	private WebElement areaMasterNavButton;

	@FindBy(xpath = "//header//h1 | //h1[contains(.,'Master')] | //h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create') or contains(normalize-space(),'Add')]")
	private WebElement createAreaButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> areaRows;

	@StepName("Check if Area Master is present in sidebar (template-gated)")
	public boolean isAreaMasterPresent() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//button[.//svg[contains(@class,'lucide-map-pin')]] | //button[.//span[normalize-space()='Area'] or .//span[normalize-space()='Mine']]")).isEmpty();
	}

	@StepName("Click Area / Mine Master from Sidebar")
	public void clickAreaMaster() {
		navigateToClientRoute(areaMasterNavButton, "area-master");
	}

	@StepName("Verify Area Master Page is Loaded")
	public boolean isAreaMasterPageLoaded() {
		return waitUtils.waitForUrlContains("area-master") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Search Area")
	public void searchArea(String query) {
		waitUtils.waitForVisibility(searchInput);
		searchInput.clear();
		searchInput.sendKeys(query);
	}

	@StepName("Search Master Records")
	public void searchMaster(String query) {
		searchArea(query);
	}

	@StepName("Get Area Rows Count")
	public int getAreaRowsCount() {
		return areaRows.size();
	}

	@StepName("Create Area Master Record")
	public ToastResponse createArea(String name, String description) {
		return createAreaWithPlant(null, name, description);
	}

	@StepName("Create Area Master Record under Plant: {0}")
	public ToastResponse createAreaWithPlant(String plantName, String name, String description) {
		clickActionButton("Add", "Create");
		waitUtils.waitForVisibility(org.openqa.selenium.By.xpath("//div[@role='dialog']"));
		// Select mandatory Plant/Area parent picker when present (Mining template plantScoped master)
		List<WebElement> plantTriggers = driver.findElements(org.openqa.selenium.By.xpath(
				"//div[@role='dialog']//button[@role='combobox' or @aria-haspopup='listbox']"));
		if (!plantTriggers.isEmpty() && plantTriggers.get(0).isDisplayed()) {
			clickUsingJS(plantTriggers.get(0));
			org.openqa.selenium.By optionBy = (plantName != null && !plantName.isBlank())
					? org.openqa.selenium.By.xpath("//*[@role='option' and contains(normalize-space(),'" + plantName.replace("'", "") + "')]")
					: org.openqa.selenium.By.xpath("(//*[@role='option'])[1]");
			List<WebElement> opts = driver.findElements(optionBy);
			if (!opts.isEmpty()) {
				clickUsingJS(opts.get(0));
			}
		}
		List<WebElement> nameInputs = driver.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		if (!nameInputs.isEmpty()) {
			clearAndType(nameInputs.get(0), name);
		}
		if (description != null && !description.isEmpty()) {
			List<WebElement> textareas = driver.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//textarea"));
			if (!textareas.isEmpty()) {
				clearAndType(textareas.get(0), description);
			}
		}
		WebElement submitBtn = waitUtils.waitForVisibility(org.openqa.selenium.By.xpath("//div[@role='dialog']//button[@type='submit' or contains(normalize-space(),'Create') or normalize-space()='Save']"));
		clickUsingJS(submitBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Create Master Record (Generic)")
	public ToastResponse createMaster(String name, String description) {
		return createArea(name, description);
	}

	@StepName("Edit Area Master Record")
	public ToastResponse editArea(String currentName, String newName, String newDescription) {
		return performEditMaster(currentName, newName, newDescription);
	}

	@StepName("Edit Master Record (Generic)")
	public ToastResponse editMaster(String currentName, String newName, String newDescription) {
		return editArea(currentName, newName, newDescription);
	}

	@StepName("Toggle Area Status (Deactivate/Reactivate)")
	public ToastResponse toggleStatus(String name) {
		return performToggleMasterStatus(name);
	}

	@StepName("Delete Area Master Record")
	public ToastResponse deleteArea(String name) {
		return performDeleteMaster(name);
	}
}