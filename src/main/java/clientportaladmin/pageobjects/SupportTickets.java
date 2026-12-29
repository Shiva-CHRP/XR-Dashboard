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

public class SupportTickets extends AbstractComponent {

	public SupportTickets(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//aside[contains(@class,'lg:flex')]//button[.//span[normalize-space()='Helpdesk' or normalize-space()='Support & Suggestions' or normalize-space()='Support Tickets' or normalize-space()='Support']] | //button[.//span[normalize-space()='Helpdesk' or normalize-space()='Support & Suggestions' or normalize-space()='Support Tickets' or normalize-space()='Support']]")
	private WebElement supportNavButton;

	@FindBy(xpath = "//h1[normalize-space()='Helpdesk' or normalize-space()='Support & Suggestions' or normalize-space()='Support Tickets'] | //header//h1[contains(.,'Helpdesk') or contains(.,'Support')]")
	private WebElement pageHeaderTitle;

	@FindBy(xpath = "//button[contains(normalize-space(),'Create ticket') or contains(normalize-space(),'New ticket') or contains(normalize-space(),'Raise Ticket') or normalize-space()='Raise']")
	private WebElement raiseTicketButton;

	@FindBy(xpath = "//button[contains(.,'Active')]")
	private WebElement activeTab;

	@FindBy(xpath = "//button[contains(.,'In Progress')]")
	private WebElement inProgressTab;

	@FindBy(xpath = "//button[contains(.,'Resolved')]")
	private WebElement resolvedTab;

	@FindBy(xpath = "(//div[@role='dialog']//input[not(@type='file')])[1]")
	private WebElement ticketSubjectInput;

	@FindBy(xpath = "//div[contains(@class,'modal-content')]//textarea | //*[@role='dialog']//textarea")
	private WebElement ticketDescriptionTextarea;

	@FindBy(xpath = "//div[contains(@class,'modal-content')]//button[normalize-space()='Send' or contains(normalize-space(),'Submit ticket') or normalize-space()='Submit'] | //*[@role='dialog']//button[normalize-space()='Send' or contains(.,'Submit')]")
	private WebElement submitTicketButton;

	@FindBy(xpath = "//div[contains(@class,'modal-content')]//button[@aria-label='Close' or normalize-space()='Cancel'] | //*[@role='dialog']//button[@aria-label='Close' or normalize-space()='Cancel'] | //button[@aria-label='Close']")
	private WebElement closeTicketModalButton;

	@FindBy(xpath = "//table//tbody//tr")
	private List<WebElement> ticketRows;

	@StepName("Click Support Tickets from Sidebar")
	public void clickSupportTickets() {
		navigateToClientRoute(supportNavButton, "support");
	}

	@StepName("Verify Support Tickets Page is Loaded")
	public boolean isSupportTicketsPageLoaded() {
		return waitUtils.waitForUrlContains("support") || (pageHeaderTitle != null && pageHeaderTitle.isDisplayed());
	}

	@StepName("Click Raise / New Ticket")
	public void clickRaiseTicket() {
		By raiseBtnBy = By.xpath("//button[contains(normalize-space(),'Create ticket') or contains(normalize-space(),'New ticket') or contains(normalize-space(),'Raise Ticket') or normalize-space()='Raise']");
		waitUtils.waitForClickable(raiseBtnBy);
		List<WebElement> btns = driver.findElements(raiseBtnBy);
		if (!btns.isEmpty()) {
			waitUtils.scrollIntoView(btns.get(0));
			waitUtils.clickUsingJS(btns.get(0));
		}
		// Ensure modal dialog appears
		waitUtils.waitUntil(d -> {
			try {
				List<WebElement> dialogs = d.findElements(By.xpath("//div[contains(@class,'modal-content')] | //*[@role='dialog']"));
				return !dialogs.isEmpty() && dialogs.stream().anyMatch(WebElement::isDisplayed);
			} catch (org.openqa.selenium.StaleElementReferenceException e) {
				return false;
			}
		});
	}

	@StepName("Fill Raise Ticket Form")
	public void fillRaiseTicketForm(String subject, String description) {
		clearAndType(ticketSubjectInput, subject);
		selectFirstComboboxOptionIfUnset("select category", 5);
		selectFirstComboboxOptionIfUnset("select sub-category", 3);
		waitUtils.waitForVisibility(ticketDescriptionTextarea);
		ticketDescriptionTextarea.clear();
		ticketDescriptionTextarea.sendKeys(description);
	}

	@StepName("Submit Raise Ticket")
	public void submitRaiseTicket() {
		waitUtils.waitForClickable(submitTicketButton);
		submitTicketButton.click();
	}

	@StepName("Close Raise Ticket Modal")
	public void closeRaiseTicketModal() {
		By closeBtnBy = By.xpath("//div[contains(@class,'modal-content')]//button[@aria-label='Close' or normalize-space()='Cancel'] | //*[@role='dialog']//button[@aria-label='Close' or normalize-space()='Cancel'] | //button[@aria-label='Close']");
		List<WebElement> closeBtns = driver.findElements(closeBtnBy);
		if (!closeBtns.isEmpty()) {
			waitUtils.clickUsingJS(closeBtns.get(0));
		}
		waitUtils.waitUntil(d -> {
			try {
				List<WebElement> dialogs = d.findElements(By.xpath("//div[contains(@class,'modal-content')] | //*[@role='dialog']"));
				return dialogs.isEmpty() || dialogs.stream().noneMatch(WebElement::isDisplayed);
			} catch (org.openqa.selenium.StaleElementReferenceException e) {
				return true;
			}
		});
	}

	@StepName("Switch to Active Tab")
	public void switchToActiveTab() {
		waitUtils.waitForClickable(activeTab);
		activeTab.click();
	}

	@StepName("Switch to In Progress Tab")
	public void switchToInProgressTab() {
		List<WebElement> inProg = driver.findElements(By.xpath("//button[contains(.,'In Progress')]"));
		if (!inProg.isEmpty()) {
			inProg.get(0).click();
		}
	}

	@StepName("Switch to Resolved Tab")
	public void switchToResolvedTab() {
		waitUtils.waitForClickable(resolvedTab);
		resolvedTab.click();
	}

	@FindBy(xpath = "//button[contains(normalize-space(),'Reopen ticket') or contains(.,'Reopen ticket')]")
	private WebElement reopenTicketButton;

	@FindBy(xpath = "//div[contains(.,'Support marked this ticket resolved')]")
	private WebElement resolvedNoticeBanner;

	@StepName("Get Ticket Rows Count")
	public int getTicketRowsCount() {
		return ticketRows.size();
	}

	@StepName("Click Ticket Row by Index")
	public void clickTicketRow(int index) {
		if (index >= 0 && index < ticketRows.size()) {
			WebElement row = ticketRows.get(index);
			waitUtils.scrollIntoView(row);
			waitUtils.clickUsingJS(row);
		}
	}

	@StepName("Check if Reopen Ticket Button is Present")
	public boolean isReopenButtonPresent() {
		return !driver.findElements(By.xpath("//button[contains(normalize-space(),'Reopen ticket')]")).isEmpty();
	}

	@StepName("Click Reopen Ticket")
	public void clickReopenTicket() {
		waitUtils.waitForClickable(reopenTicketButton);
		try {
			reopenTicketButton.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(reopenTicketButton);
		}
	}

	@StepName("Verify Ticket Reopened Toast")
	public boolean verifyTicketReopenedToast() {
		ToastResponse toast = toastUtils.captureToast();
		return toast != null && "success".equalsIgnoreCase(toast.getType()) && toast.getMessage().contains("Ticket reopened");
	}

	@StepName("Open First Support Ticket Detail if Available")
	public boolean openFirstTicketDetail() {
		List<WebElement> rows = driver.findElements(By.xpath("//main//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])]"));
		if (rows.isEmpty()) {
			return false;
		}
		waitUtils.scrollIntoView(rows.get(0));
		waitUtils.clickUsingJS(rows.get(0));
		return waitUtils.waitForUrlContains("/support/", 6)
				|| !driver.findElements(By.xpath("//textarea[contains(@placeholder,'Reply') or contains(@placeholder,'message') or contains(@placeholder,'Write')]")).isEmpty();
	}

	@StepName("Open Create Ticket Modal and Cancel Cleanly")
	public void openCreateTicketModalAndCancel() {
		clickRaiseTicket();
		closeRaiseTicketModal();
	}

	@StepName("Raise Support Ticket with Toast Verification")
	public ToastResponse raiseSupportTicket(String subject, String description) {
		clickRaiseTicket();
		fillRaiseTicketForm(subject, description);
		submitRaiseTicket();
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Reply to Support Ticket Row {0}")
	public ToastResponse replyToTicket(int rowIndex, String message) {
		clickTicketRow(rowIndex);
		WebElement replyBox = waitUtils.waitForVisibility(By.xpath("//textarea[contains(@placeholder,'Reply') or contains(@placeholder,'message') or contains(@placeholder,'Write')]"));
		clearAndType(replyBox, message);
		WebElement sendBtn = waitUtils.waitForVisibility(By.xpath("//button[normalize-space()='Send' or contains(@aria-label,'Send')]"));
		clickUsingJS(sendBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	@StepName("Submit Feature Suggestion: {0}")
	public ToastResponse submitSuggestion(String title, String details) {
		clickActionButton("Suggest", "Suggest a change");
		waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']"));
		List<WebElement> inputs = driver.findElements(By.xpath("//div[@role='dialog']//input[@type='text' or not(@type)]"));
		if (!inputs.isEmpty()) clearAndType(inputs.get(0), title);
		List<WebElement> areas = driver.findElements(By.xpath("//div[@role='dialog']//textarea"));
		if (!areas.isEmpty()) clearAndType(areas.get(0), details);
		WebElement sendBtn = waitUtils.waitForVisibility(By.xpath("//div[@role='dialog']//button[normalize-space()='Send' or contains(normalize-space(),'Submit')]"));
		clickUsingJS(sendBtn);
		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}
}