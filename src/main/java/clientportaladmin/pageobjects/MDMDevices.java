package clientportaladmin.pageobjects;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;

public class MDMDevices extends AbstractComponent {

	public MDMDevices(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='MDM Devices'] or .//span[normalize-space()='Devices']] | //button[.//span[normalize-space()='MDM Devices'] or .//span[normalize-space()='Devices']]")
	private WebElement mdmDevicesNavButton;

	@FindBy(xpath = "//h1[normalize-space()='MDM Devices'] | //header//h1[contains(.,'Device')]")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[contains(@aria-label,'Register') or contains(normalize-space(),'Register Device') or normalize-space()='Register']")
	private WebElement registerDeviceButton;

	@FindBy(xpath = "//main//input[contains(@placeholder,'Search') or contains(@placeholder,'search')]")
	private WebElement searchInput;

	@FindBy(xpath = "//main//button[normalize-space()='Devices' or (contains(.,'Devices') and not(contains(.,'Register')))]")
	private WebElement devicesTab;

	@FindBy(xpath = "//main//button[contains(.,'Pending Requests') or contains(.,'Pending')]")
	private WebElement pendingRequestsTab;

	@FindBy(xpath = "//main//button[contains(.,'Rejected')]")
	private WebElement rejectedTab;

	@FindBy(xpath = "//main//button[@role='tab' and contains(normalize-space(),'Audit')] | //main//button[contains(normalize-space(),'Audit Logs')]")
	private WebElement auditLogsTab;

	@FindBy(xpath = "//*[@role='dialog']//input[contains(@placeholder,'Training Lab') or @placeholder='Device name' or contains(@placeholder,'Name')]")
	private WebElement deviceNameInput;

	@FindBy(xpath = "//*[@role='dialog']//input[contains(@placeholder,'3a9f21c0') or @placeholder='Hardware ID' or contains(@placeholder,'Hardware')]")
	private WebElement hardwareIdInput;

	@FindBy(xpath = "//*[@role='dialog']//button[contains(normalize-space(),'Send for Approval') or contains(normalize-space(),'Register Device') or normalize-space()='Register']")
	private WebElement submitRegisterButton;

	@FindBy(xpath = "//*[@role='dialog']//button[.//svg or @aria-label='Close' or normalize-space()='Cancel']")
	private WebElement closeRegisterModalButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> deviceRows;

	@StepName("Click MDM Devices from Sidebar")
	public void clickMDMDevices() {
		navigateToClientRoute(mdmDevicesNavButton, "device-registry");
	}

	@StepName("Verify MDM Devices Page is Loaded")
	public boolean isMDMDevicesPageLoaded() {
		return waitUtils.waitForUrlContains("device-registry") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Search Devices")
	public void searchDevices(String query) {
		clearAndType(searchInput, query);
		waitForTableSearchSettle(query);
	}

	@StepName("Switch to Devices Tab")
	public void switchToDevicesTab() {
		waitUtils.waitForClickable(devicesTab);
		try {
			devicesTab.click();
		} catch (Exception e) {
			clickUsingJS(devicesTab);
		}
	}

	@StepName("Switch to Pending Requests Tab")
	public void switchToPendingRequestsTab() {
		waitUtils.waitForVisibility(pendingRequestsTab);
		waitUtils.scrollIntoView(pendingRequestsTab);
		waitUtils.waitForClickable(pendingRequestsTab);
		try {
			pendingRequestsTab.click();
		} catch (Exception e) {
			clickUsingJS(pendingRequestsTab);
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//main//input[contains(@placeholder,'hardware ID') or contains(translate(@placeholder,'SEARCH','search'),'search')]")).isEmpty(), 8);
	}

	@StepName("Switch to Rejected Tab")
	public void switchToRejectedTab() {
		waitUtils.waitForClickable(rejectedTab);
		rejectedTab.click();
	}

	@StepName("Switch to Compliant Tab (Fallback to Devices Tab)")
	public void switchToCompliantTab() {
		List<WebElement> comp = driver.findElements(By.xpath("//button[contains(.,'Compliant')]"));
		if (!comp.isEmpty()) {
			comp.get(0).click();
		} else {
			switchToDevicesTab();
		}
	}

	@StepName("Switch to Non-Compliant Tab (Fallback to Pending Tab)")
	public void switchToNonCompliantTab() {
		List<WebElement> nonComp = driver.findElements(By.xpath("//button[contains(.,'Non-Compliant')]"));
		if (!nonComp.isEmpty()) {
			nonComp.get(0).click();
		} else {
			switchToPendingRequestsTab();
		}
	}

	@StepName("Click Register Device")
	public void clickRegisterDevice() {
		waitUtils.waitForClickable(registerDeviceButton);
		registerDeviceButton.click();
	}

	@StepName("Close Register Device Modal")
	public void closeRegisterDeviceModal() {
		waitUtils.waitForClickable(closeRegisterModalButton);
		closeRegisterModalButton.click();
	}

	@StepName("Get Device Rows Count")
	public int getDeviceRowsCount() {
		return deviceRows.size();
	}

	@StepName("Register MDM Device")
	public ToastResponse registerDevice(String deviceName, String hardwareId) {
		clickRegisterDevice();
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		clearAndType(deviceNameInput, deviceName);
		clearAndType(hardwareIdInput, hardwareId);

		waitUtils.waitForVisibility(submitRegisterButton);
		waitUtils.scrollIntoView(submitRegisterButton);
		waitUtils.waitForClickable(submitRegisterButton);
		try {
			submitRegisterButton.click();
		} catch (Exception e) {
			clickUsingJS(submitRegisterButton);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Approve Pending Device Request")
	public ToastResponse approvePendingDeviceRequest(String deviceId, String requesterEmail) {
		switchToPendingRequestsTab();
		try {
			waitUtils.waitUntil(d -> !d.findElements(By.xpath("//table//tbody//tr")).isEmpty(), 10);
		} catch (Exception ignored) {
		}
		By rowApproveBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[contains(normalize-space(),'Approve')]");
		if (deviceId != null && !deviceId.isBlank()) {
			searchDevices(deviceId);
		}
		if (driver.findElements(rowApproveBy).isEmpty() && requesterEmail != null && !requesterEmail.isBlank()) {
			searchDevices(requesterEmail);
		}

		WebElement rowApproveBtn = waitUtils.waitForVisibility(rowApproveBy);
		waitUtils.scrollIntoView(rowApproveBtn);
		waitUtils.waitForClickable(rowApproveBtn);
		try {
			rowApproveBtn.click();
		} catch (Exception e) {
			clickUsingJS(rowApproveBtn);
		}

		By modalApproveBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Approve &')]");
		WebElement modalApproveBtn = waitUtils.waitForVisibility(modalApproveBtnBy);
		waitUtils.scrollIntoView(modalApproveBtn);
		waitUtils.waitForClickable(modalApproveBtn);
		try {
			modalApproveBtn.click();
		} catch (Exception e) {
			clickUsingJS(modalApproveBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();

		// If additional pending requests remained in the queue, close the dialog cleanly
		By dialogCloseBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or normalize-space()='Close']");
		List<WebElement> remainingCloseBtns = driver.findElements(dialogCloseBy);
		if (!remainingCloseBtns.isEmpty() && remainingCloseBtns.get(0).isDisplayed()) {
			try {
				remainingCloseBtns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(remainingCloseBtns.get(0));
			}
			try {
				waitUtils.waitUntil(d -> d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
			} catch (Exception ignored) {
			}
		}
		return toast;
	}

	@StepName("Switch to Device Registry Audit Logs Tab")
	public void switchToAuditLogsTab() {
		waitUtils.waitForClickable(auditLogsTab);
		try {
			auditLogsTab.click();
		} catch (Exception e) {
			clickUsingJS(auditLogsTab);
		}
	}

	@StepName("Reject Pending Device Request: {0}")
	public ToastResponse rejectPendingDeviceRequest(String deviceIdOrEmail, String reason) {
		switchToPendingRequestsTab();
		if (deviceIdOrEmail != null && !deviceIdOrEmail.isBlank()) {
			searchDevices(deviceIdOrEmail);
		}
		By rowRejectBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[contains(normalize-space(),'Reject')]");
		clickUsingJS(waitUtils.waitForVisibility(rowRejectBy));
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		List<WebElement> areas = driver.findElements(By.xpath("//div[@role='dialog']//textarea"));
		if (!areas.isEmpty() && reason != null) {
			clearAndType(areas.get(0), reason);
		}
		WebElement modalReject = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Reject') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(modalReject);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Delete Registered Device: {0}")
	public ToastResponse deleteRegisteredDevice(String deviceIdOrName) {
		switchToDevicesTab();
		if (deviceIdOrName != null && !deviceIdOrName.isBlank()) {
			searchDevices(deviceIdOrName);
		}
		By rowMenuBy = By.xpath("//table//tbody//tr[count(td) > 1][1]//button[@aria-haspopup='menu' or contains(@aria-label,'Action')]");
		clickUsingJS(waitUtils.waitForVisibility(rowMenuBy));
		clickUsingJS(waitUtils.waitForVisibility(By.xpath("//*[@role='menuitem' and (contains(normalize-space(),'Delete') or contains(normalize-space(),'Remove'))]")));
		WebElement confirmBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Delete') or contains(normalize-space(),'Confirm')]"));
		clickUsingJS(confirmBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Verify Device Audit Logs View Displayed")
	public boolean isAuditLogsLoaded() {
		return !driver.findElements(By.xpath("//table//tbody//tr | //*[contains(normalize-space(),'Audit Logs') or contains(normalize-space(),'No audit')]")).isEmpty();
	}
}