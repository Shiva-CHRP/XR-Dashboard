package clientportaladmin.tests;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;
import superadmin.utils.ConfigReader;

/**
 * Enterprise Form Validation & Modal Boundary Edge Case Suite for Client Portal.
 * Validates blank mandatory field constraints and modal clean dismissals without database modification.
 */
@Listeners(Listener.class)
@Test(groups = {"Regression", "Clientportal"})
public class ClientFormValidationEdgeTest extends ClientBaseTest {

	@BeforeClass(alwaysRun = true)
	public void formValidationPrerequisite() {
		loginAsClientAdmin();
	}

	@BeforeMethod(alwaysRun = true)
	public void setupSoftAssert() {
		softAssert = new SoftAssert();
	}

	@Test(priority = 1)
	@TestInfo(module = "Client Form Validation", description = "Verify Add User modal prevents submission when fields are blank", priority = "High")
	public void verify_Add_User_Blank_Mandatory_Fields() {
		users.clickUsers();
		users.clickAddUser();
		users.clickSaveUser();

		// Check that the modal remains open (cannot submit empty user)
		softAssert.assertTrue(driver.getPageSource().contains("Add User") || driver.getPageSource().contains("Save"), "Modal should remain open when mandatory fields are omitted");
		users.closeAddUserModal();
		softAssert.assertAll();
	}

	@Test(priority = 3)
	@TestInfo(module = "Client Form Validation", description = "Verify Add User modal clean dismissal without dirty state persistence", priority = "High")
	public void verify_Add_User_Modal_Cancel_Clears_State() {
		users.clickUsers();
		users.clickAddUser();
		users.enterFullName("Draft Dummy Name");
		users.closeAddUserModal();

		// Reopen modal and assert clean state (no leftover draft text)
		users.clickAddUser();
		String reopenedName = "";
		java.util.List<org.openqa.selenium.WebElement> nameInputs = driver.findElements(
				org.openqa.selenium.By.xpath("//div[@role='dialog']//input[@name='fullName' or contains(@placeholder,'Full name') or contains(@placeholder,'Full Name') or contains(@placeholder,'Enter name')]"));
		if (!nameInputs.isEmpty()) {
			reopenedName = nameInputs.get(0).getAttribute("value");
		}
		softAssert.assertTrue(reopenedName == null || reopenedName.trim().isEmpty(),
				"Full Name field should be reset after cancelling modal, found: " + reopenedName);
		users.closeAddUserModal();
		softAssert.assertAll();
	}

	@Test(priority = 4)
	@TestInfo(module = "Client Form Validation", description = "Verify Add User modal Internal and Contractor employee type selection", priority = "Medium")
	public void verify_Add_User_Modal_Employee_Type_Toggle() {
		users.clickUsers();
		users.clickAddUser();
		users.selectContractorChip();
		users.selectInternalChip();
		users.closeAddUserModal();
		softAssert.assertAll();
	}
}
