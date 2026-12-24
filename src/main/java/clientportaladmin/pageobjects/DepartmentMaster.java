package clientportaladmin.pageobjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class DepartmentMaster extends AbstractComponent {

	public DepartmentMaster(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside//button[normalize-space()='Department' or .//span[normalize-space()='Department']] | //aside//button[.//svg[contains(@class,'lucide-folder-tree')]]")
	private WebElement departmentMasterNavButton;

	@FindBy(xpath = "//header//h1 | //h1[contains(.,'Master')] | //h1")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//input[contains(@class,'fb-search-input') or contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//button[contains(normalize-space(),'Add') or contains(.,'Create')]")
	private WebElement addDepartmentButton;

	@FindBy(xpath = "//table//tbody//tr")
	private java.util.List<WebElement> departmentRows;

	@StepName("Click Department Master from Sidebar")
	public void clickDepartmentMaster() {
		navigateToClientRoute(departmentMasterNavButton, "department-master");
	}

	@StepName("Verify Department Master Page is Loaded")
	public boolean isDepartmentMasterLoaded() {
		return waitUtils.waitForUrlContains("department-master") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Verify Department Master Page is Loaded")
	public boolean isDepartmentMasterPageLoaded() {
		return isDepartmentMasterLoaded();
	}

	@StepName("Search Department")
	public void searchDepartment(String query) {
		clearAndType(searchInput, query);
		waitForTableSearchSettle(query);
	}

	@StepName("Search Master Records")
	public void searchMaster(String query) {
		searchDepartment(query);
	}

	@StepName("Get Department Rows Count")
	public int getDepartmentRowsCount() {
		return departmentRows.size();
	}

	@StepName("Is Empty Table State Displayed")
	public boolean isEmptyTableStateDisplayed() {
		return !driver.findElements(org.openqa.selenium.By.xpath("//td[contains(.,'No') or contains(.,'found') or @colSpan] | //div[contains(.,'No') and contains(.,'found')]")).isEmpty()
				|| getDepartmentRowsCount() == 0;
	}

	@StepName("Create Department Master Record")
	public ToastResponse createDepartment(String name, String description) {
		return performCreateMaster(name, description);
	}

	@StepName("Create Master Record (Generic)")
	public ToastResponse createMaster(String name, String description) {
		return createDepartment(name, description);
	}

	@StepName("Edit Department Master Record")
	public ToastResponse editDepartment(String currentName, String newName, String newDescription) {
		return performEditMaster(currentName, newName, newDescription);
	}

	@StepName("Edit Master Record (Generic)")
	public ToastResponse editMaster(String currentName, String newName, String newDescription) {
		return editDepartment(currentName, newName, newDescription);
	}

	@StepName("Toggle Department Status (Deactivate/Reactivate)")
	public ToastResponse toggleStatus(String name) {
		return performToggleMasterStatus(name);
	}

	@StepName("Attempt Duplicate Department Creation: {0}")
	public ToastResponse attemptDuplicateDepartment(String existingName, String description) {
		return attemptCreateDuplicateMaster(existingName, description);
	}

	@StepName("Delete Department Master Record")
	public ToastResponse deleteDepartment(String name) {
		return performDeleteMaster(name);
	}
}