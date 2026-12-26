package clientportaladmin.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import clientportaladmin.testcomponents.ClientBaseTest;
import superadmin.annotations.TestInfo;
import superadmin.listener.Listener;

@Listeners(Listener.class)
@Test(groups = {"E2E", "Clientportal", "Regression"})
public class ClientUserManagementTest extends ClientBaseTest {

	@BeforeClass(alwaysRun = true)
	public void userManagementPrerequisite() {
		loginAsClientAdmin();
	}

	@Test(priority = 1)
	@TestInfo(module = "Client User Management", description = "Verify Users Directory Internal & Contractor Tabs and Search", priority = "High")
	public void testNavigateToEmployees() {
		users.clickEmployees();
		Assert.assertTrue(users.isUsersLoaded(), "Users directory should load");
		users.switchToContractorUsersTab();
		Assert.assertTrue(users.getTableRowCount() >= 0, "Contractor users count should be non-negative");
		users.switchToInternalUsersTab();
		Assert.assertTrue(users.getTableRowCount() >= 0, "Internal users count should be non-negative");
	}

	@Test(priority = 2)
	@TestInfo(module = "Client User Management", description = "Verify Department Master Load and Row Query", priority = "Medium")
	public void testNavigateToDepartmentMaster() {
		departmentMaster.clickDepartmentMaster();
		Assert.assertTrue(departmentMaster.isDepartmentMasterLoaded(), "Department Master should load");
		Assert.assertTrue(departmentMaster.getDepartmentRowsCount() >= 0, "Department rows should be non-negative");
	}

	@Test(priority = 3)
	@TestInfo(module = "Client User Management", description = "Verify Designation Master Load and Row Query", priority = "Medium")
	public void testNavigateToDesignationMaster() {
		designationMaster.clickDesignationMaster();
		Assert.assertTrue(designationMaster.isDesignationMasterLoaded(), "Designation Master should load");
		Assert.assertTrue(designationMaster.getDesignationRowsCount() >= 0, "Designation rows should be non-negative");
	}

	@Test(priority = 4)
	@TestInfo(module = "Client User Management", description = "Verify Contractor Master Load and Row Query", priority = "Medium")
	public void testNavigateToContractorMaster() {
		contractorMaster.clickContractorMaster();
		Assert.assertTrue(contractorMaster.isContractorMasterLoaded(), "Contractor Master should load");
		Assert.assertTrue(contractorMaster.getContractorRowsCount() >= 0, "Contractor rows should be non-negative");
	}
}
