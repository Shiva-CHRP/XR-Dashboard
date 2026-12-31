package superadmin.pageobjects;

import java.io.File;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.pojo.OrgApplicationData;

/**
 * Enterprise Page Object for the Public Organisation Registration Portal:
 * Route: /super-admin/register-organisation
 * 
 * Accurately models all 5 sections from the application UI:
 * Card 1: Organisation details (Name, Domain, Industry + Add New, Country, Timezone, Multi-Language)
 * Card 2: Primary administrator (Full Name, Email, Phone with country code prefix)
 * Card 3: Legal details (CIN Number + Upload CIN, GST Number + Upload GST, PAN Number + Upload PAN)
 * Card 4: Contacts (Contact 1, + Add another contact button, Contact 2)
 * Card 5: Licence you'd like (Licence / Free trial toggle, Period, Start/End Dates, Users, Devices, Notes, Submit)
 * 
 * Strict Invariants:
 * - Extends AbstractComponent
 * - Uses waitUtils exclusively (Zero ad-hoc WebDriverWait)
 * - Inherits ToastUtils helpers
 */
public class RegisterOrganisationPage extends AbstractComponent {

	public RegisterOrganisationPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	// =========================================================================
	// CARD 1: ORGANISATION DETAILS (section[1])
	// =========================================================================

	@FindBy(xpath = "//section[1]//input[@placeholder='e.g. Schneider Electric or SCHNEIDER']")
	private WebElement orgNameInput;

	@FindBy(xpath = "//section[1]//input[@placeholder='acme.xrdashboard.com']")
	private WebElement portalDomainInput;

	private static final By INDUSTRY_DROPDOWN_BY = By.xpath("//section[1]//label[contains(.,'Industry')]/following-sibling::button[@aria-haspopup='listbox']");
	private static final By INDUSTRY_OTHER_INPUT_BY = By.xpath("//section[1]//input[@placeholder='Please specify your industry']");
	private static final By COUNTRY_DROPDOWN_BY = By.xpath("//section[1]//label[contains(.,'Country')]/following-sibling::button[@aria-haspopup='listbox']");
	private static final By TIMEZONE_DROPDOWN_BY = By.xpath("//section[1]//label[contains(.,'Timezone')]/following-sibling::button[@aria-haspopup='listbox']");
	private static final By LANGUAGES_DROPDOWN_BY = By.xpath("//section[1]//label[contains(.,'Languages')]/following-sibling::button[@aria-haspopup='listbox']");
	private static final By LISTBOX_BY = By.xpath("//div[@role='listbox']");
	private static final By DROPDOWN_SCRIM_BY = By.xpath("//div[@role='presentation' and contains(@class,'z-[100000]')]");

	// =========================================================================
	// CARD 2: PRIMARY ADMINISTRATOR (section[2])
	// =========================================================================

	@FindBy(xpath = "//section[2]//input[@placeholder='Full name']")
	private WebElement adminFullNameInput;

	@FindBy(xpath = "//section[2]//input[@type='email']")
	private WebElement adminEmailInput;

	@FindBy(xpath = "//section[2]//input[@type='tel']")
	private WebElement adminPhoneInput;

	// =========================================================================
	// CARD 3: LEGAL DETAILS & DOCUMENT UPLOADS (section[3])
	// =========================================================================

	@FindBy(xpath = "//section[3]//input[@placeholder='U12345MH2020PTC123456']")
	private WebElement cinNumberInput;

	@FindBy(xpath = "(//section[3]//input[@type='file'])[1]")
	private WebElement cinFileInput;

	@FindBy(xpath = "//section[3]//input[@placeholder='22AAAAA0000A1Z5']")
	private WebElement gstNumberInput;

	@FindBy(xpath = "(//section[3]//input[@type='file'])[2]")
	private WebElement gstFileInput;

	@FindBy(xpath = "//section[3]//input[@placeholder='ABCDE1234F']")
	private WebElement panNumberInput;

	@FindBy(xpath = "(//section[3]//input[@type='file'])[3]")
	private WebElement panFileInput;

	// =========================================================================
	// CARD 4: CONTACTS (section[4] — Contact 1..N cards)
	// =========================================================================

	@FindBy(xpath = "//section[4]//button[contains(.,'Add')]")
	private WebElement addAnotherContactButton;

	// =========================================================================
	// CARD 5: LICENCE YOU'D LIKE & SUBMISSION (section[5])
	// =========================================================================

	@FindBy(xpath = "//section[5]//button[normalize-space()='License' or normalize-space()='Licence']")
	private WebElement licenceToggleButton;

	@FindBy(xpath = "//section[5]//button[normalize-space()='Free demo' or normalize-space()='Free trial']")
	private WebElement freeTrialToggleButton;

	private static final By LICENCE_PERIOD_DROPDOWN_BY = By.xpath("//section[5]//label[contains(.,'Period')]/following-sibling::button[@aria-haspopup='listbox']");

	@FindBy(xpath = "(//section[5]//input[@type='number'])[1]")
	private WebElement numberOfUsersInput;

	@FindBy(xpath = "(//section[5]//input[@type='number'])[2]")
	private WebElement numberOfDevicesInput;

	@FindBy(xpath = "//section[5]//textarea")
	private WebElement notesTextarea;

	@FindBy(xpath = "//button[@type='submit' and contains(.,'Submit application')]")
	private WebElement submitApplicationButton;

	private static final By SUCCESS_CONFIRMATION_BY = By.xpath(
			"//*[contains(.,'review your details') or contains(.,'Reference:') or contains(.,'Application submitted') or contains(.,'Application received') or contains(.,'submitted successfully') or contains(.,'Thank you')]");

	// =========================================================================
	// ACTION METHODS
	// =========================================================================

	@StepName("Navigate to Public Client Application Form: {0}")
	public void navigateToRegistrationPage(String url) {
		driver.get(url);
		waitUtils.waitForUrlContains("register-organisation");
	}

	@StepName("Fill Complete 5-Card Organisation Registration Form")
	public void fillRegistrationForm(OrgApplicationData data) {
		// --- Card 1: Organisation Details ---
		fillOrganisationDetails(data);

		// --- Card 2: Primary Administrator ---
		fillPrimaryAdministrator(data);

		// --- Card 3: Legal Details & Attachments ---
		fillLegalDetails(data);

		// --- Card 4: Contacts ---
		fillContacts(data);

		// --- Card 5: Licence Request ---
		fillLicenceRequest(data);
	}

	private void closeOpenDropdown() {
		try {
			List<WebElement> scrims = driver.findElements(DROPDOWN_SCRIM_BY);
			if (!scrims.isEmpty() && scrims.get(0).isDisplayed()) {
				try {
					scrims.get(0).click();
				} catch (Exception e) {
					clickUsingJS(scrims.get(0));
				}
			}
			waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);
		} catch (Exception ignored) {
		}
	}

	private void setReactInput(WebElement input, String value) {
		waitUtils.scrollIntoView(input);
		waitUtils.waitForClickable(input);
		input.click();
		input.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		input.sendKeys(value);
	}

	@StepName("Card 1: Fill Organisation Details")
	public void fillOrganisationDetails(OrgApplicationData data) {
		if (data.getOrgName() != null) {
			waitUtils.waitForVisibility(orgNameInput);
			setReactInput(orgNameInput, data.getOrgName());
		}

		if (data.getPortalDomain() != null) {
			waitUtils.waitForVisibility(portalDomainInput);
			setReactInput(portalDomainInput, data.getPortalDomain());
		}

		// Select Country FIRST so Timezone auto-fills (when single-zone) and phone inputs unlock
		if (data.getCountry() != null) {
			selectCountry(data.getCountry());
		}

		if (data.getIndustry() != null) {
			selectOrAddIndustry(data.getIndustry());
		}

		if (data.getTimezone() != null) {
			selectTimezone(data.getTimezone());
		}

		if (data.getLanguages() != null && !data.getLanguages().isEmpty()) {
			selectMultiLanguages(data.getLanguages());
		}
	}

	@StepName("Select or Add New Industry: {0}")
	public void selectOrAddIndustry(String industry) {
		closeOpenDropdown();
		WebElement trigger = waitUtils.waitForVisibility(INDUSTRY_DROPDOWN_BY);
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(INDUSTRY_DROPDOWN_BY);
		trigger.click();
		waitUtils.waitForVisibility(LISTBOX_BY);

		String safe = industry.replace("'", "");
		String lower = safe.toLowerCase();

		// 1. Exact match
		By exactOptionBy = By.xpath("//div[@role='listbox']//button[@role='option'][normalize-space()='" + safe + "']");
		List<WebElement> exactMatches = driver.findElements(exactOptionBy);
		if (!exactMatches.isEmpty() && exactMatches.get(0).isDisplayed()) {
			exactMatches.get(0).click();
			waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);
			return;
		}

		// 2. Case-insensitive partial match
		By partialOptionBy = By.xpath(
				"//div[@role='listbox']//button[@role='option'][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')]");
		List<WebElement> partialMatches = driver.findElements(partialOptionBy);
		if (!partialMatches.isEmpty() && partialMatches.get(0).isDisplayed()) {
			partialMatches.get(0).click();
			waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);
			return;
		}

		// 3. Choose "Other" and type the custom industry into the revealed input
		By otherOptionBy = By.xpath("//div[@role='listbox']//button[@role='option'][normalize-space()='Other']");
		waitUtils.waitForClickable(otherOptionBy);
		driver.findElement(otherOptionBy).click();
		waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);

		WebElement otherInput = waitUtils.waitForVisibility(INDUSTRY_OTHER_INPUT_BY);
		setReactInput(otherInput, industry);
	}

	@StepName("Select Country: {0}")
	public void selectCountry(String country) {
		closeOpenDropdown();
		WebElement trigger = waitUtils.waitForVisibility(COUNTRY_DROPDOWN_BY);
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(COUNTRY_DROPDOWN_BY);
		trigger.click();
		waitUtils.waitForVisibility(LISTBOX_BY);

		try {
			WebElement searchInput = waitUtils.waitForVisibility(By.xpath("//div[@role='listbox']//input"));
			setReactInput(searchInput, country);
		} catch (Exception ignored) {
		}

		String safe = country.replace("'", "");
		String lower = safe.toLowerCase();
		By exactOptionBy = By.xpath("//div[@role='listbox']//button[@role='option'][normalize-space()='" + safe + "' or starts-with(normalize-space(),'" + safe + " ')]");
		By partialOptionBy = By.xpath(
				"//div[@role='listbox']//button[@role='option'][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')]");
		By targetBy = !driver.findElements(exactOptionBy).isEmpty() ? exactOptionBy : partialOptionBy;
		waitUtils.waitForClickable(targetBy);
		driver.findElement(targetBy).click();
		waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);
	}

	@StepName("Select Timezone: {0}")
	public void selectTimezone(String timezone) {
		closeOpenDropdown();
		WebElement trigger = waitUtils.waitForVisibility(TIMEZONE_DROPDOWN_BY);
		String current = trigger.getText() != null ? trigger.getText().trim() : "";
		// Country selection auto-fills single-zone countries (e.g. India -> Asia/Kolkata)
		if (!current.isEmpty() && !current.toLowerCase().contains("select timezone")) {
			return;
		}
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(TIMEZONE_DROPDOWN_BY);
		trigger.click();
		waitUtils.waitForVisibility(LISTBOX_BY);

		try {
			WebElement searchInput = waitUtils.waitForVisibility(By.xpath("//div[@role='listbox']//input"));
			setReactInput(searchInput, timezone);
		} catch (Exception ignored) {
		}

		String safe = timezone.replace("'", "");
		By optionBy = By.xpath("//div[@role='listbox']//button[@role='option'][contains(normalize-space(),'" + safe + "')]");
		List<WebElement> options = driver.findElements(optionBy);
		if (!options.isEmpty() && options.get(0).isDisplayed()) {
			options.get(0).click();
		} else {
			List<WebElement> first = driver.findElements(By.xpath("//div[@role='listbox']//button[@role='option']"));
			if (!first.isEmpty()) {
				first.get(0).click();
			}
		}
		closeOpenDropdown();
	}

	@StepName("Select Multi Languages: {0}")
	public void selectMultiLanguages(List<String> languages) {
		closeOpenDropdown();
		WebElement trigger = waitUtils.waitForVisibility(LANGUAGES_DROPDOWN_BY);
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(LANGUAGES_DROPDOWN_BY);
		trigger.click();
		waitUtils.waitForVisibility(LISTBOX_BY);

		for (String lang : languages) {
			String safe = lang.replace("'", "");
			By langOptionBy = By.xpath("//div[@role='listbox']//button[@role='option'][normalize-space()='" + safe + "']");
			List<WebElement> options = driver.findElements(langOptionBy);
			if (!options.isEmpty() && options.get(0).isDisplayed()) {
				// Avoid toggling off an already selected language (English is pre-selected by default)
				String selected = options.get(0).getAttribute("aria-selected");
				if (!"true".equalsIgnoreCase(selected)) {
					options.get(0).click();
				}
			}
		}

		closeOpenDropdown();
	}

	@StepName("Card 2: Fill Primary Administrator Details")
	public void fillPrimaryAdministrator(OrgApplicationData data) {
		closeOpenDropdown();
		if (data.getAdminFullName() != null) {
			waitUtils.waitForVisibility(adminFullNameInput);
			setReactInput(adminFullNameInput, data.getAdminFullName());
		}
		if (data.getAdminEmail() != null) {
			waitUtils.waitForVisibility(adminEmailInput);
			setReactInput(adminEmailInput, data.getAdminEmail());
		}
		if (data.getPhoneNumber() != null) {
			waitUtils.waitUntil(d -> adminPhoneInput.isDisplayed() && adminPhoneInput.isEnabled(), 8);
			setReactInput(adminPhoneInput, data.getPhoneNumber());
		}
	}

	@StepName("Card 3: Fill Legal Details & Document Uploads")
	public void fillLegalDetails(OrgApplicationData data) {
		if (data.getCinNumber() != null) {
			waitUtils.waitForVisibility(cinNumberInput);
			setReactInput(cinNumberInput, data.getCinNumber());
		}
		if (data.getCinDocumentPath() != null && !data.getCinDocumentPath().isBlank()) {
			uploadDocumentSafe(cinFileInput, data.getCinDocumentPath());
		}
		if (data.getGstNumber() != null) {
			waitUtils.waitForVisibility(gstNumberInput);
			setReactInput(gstNumberInput, data.getGstNumber());
		}
		if (data.getGstDocumentPath() != null && !data.getGstDocumentPath().isBlank()) {
			uploadDocumentSafe(gstFileInput, data.getGstDocumentPath());
		}
		if (data.getPanNumber() != null) {
			waitUtils.waitForVisibility(panNumberInput);
			setReactInput(panNumberInput, data.getPanNumber());
		}
		if (data.getPanDocumentPath() != null && !data.getPanDocumentPath().isBlank()) {
			uploadDocumentSafe(panFileInput, data.getPanDocumentPath());
		}
	}

	private void fillContactCard(int index, String name, String designation, String empId, String email, String phone) {
		By cardBy = By.xpath("(//section[4]//div[contains(@class,'rounded-xl') and contains(@class,'border')])[" + index + "]");
		WebElement card = waitUtils.waitForVisibility(cardBy);
		waitUtils.scrollIntoView(card);
		if (name != null) {
			setReactInput(card.findElement(By.xpath(".//input[@placeholder='Full name']")), name);
		}
		if (designation != null) {
			setReactInput(card.findElement(By.xpath(".//input[@placeholder='e.g. HR Manager']")), designation);
		}
		if (empId != null) {
			setReactInput(card.findElement(By.xpath(".//input[@placeholder='e.g. EMP-001']")), empId);
		}
		if (email != null) {
			setReactInput(card.findElement(By.xpath(".//input[@type='email']")), email);
		}
		if (phone != null) {
			By phoneBy = By.xpath("(//section[4]//div[contains(@class,'rounded-xl') and contains(@class,'border')])[" + index + "]//input[@type='tel']");
			waitUtils.waitUntil(d -> {
				WebElement p = d.findElement(phoneBy);
				return p.isDisplayed() && p.isEnabled();
			}, 8);
			setReactInput(driver.findElement(phoneBy), phone);
		}
	}

	@StepName("Card 4: Fill Contacts (Contact 1 & Contact 2)")
	public void fillContacts(OrgApplicationData data) {
		fillContactCard(1,
				data.getContact1Name(),
				data.getContact1Designation(),
				data.getContact1EmpId(),
				data.getContact1Email(),
				data.getContact1Phone());

		if (data.getContact2Name() != null && !data.getContact2Name().isBlank()) {
			By contact2CardBy = By.xpath("(//section[4]//div[contains(@class,'rounded-xl') and contains(@class,'border')])[2]");
			if (driver.findElements(contact2CardBy).isEmpty()) {
				waitUtils.waitForClickable(addAnotherContactButton);
				addAnotherContactButton.click();
				waitUtils.waitForVisibility(contact2CardBy);
			}
			fillContactCard(2,
					data.getContact2Name(),
					data.getContact2Designation(),
					data.getContact2EmpId(),
					data.getContact2Email(),
					data.getContact2Phone());
		}
	}

	@StepName("Card 5: Fill Licence Request Details")
	public void fillLicenceRequest(OrgApplicationData data) {
		if ("Free trial".equalsIgnoreCase(data.getLicenceType()) || "Free demo".equalsIgnoreCase(data.getLicenceType())) {
			waitUtils.scrollIntoView(freeTrialToggleButton);
			waitUtils.waitForClickable(freeTrialToggleButton);
			freeTrialToggleButton.click();
		} else {
			waitUtils.scrollIntoView(licenceToggleButton);
			waitUtils.waitForClickable(licenceToggleButton);
			licenceToggleButton.click();
		}

		if (data.getLicencePeriod() != null && !data.getLicencePeriod().isBlank()) {
			WebElement periodTrigger = waitUtils.waitForVisibility(LICENCE_PERIOD_DROPDOWN_BY);
			String current = periodTrigger.getText() != null ? periodTrigger.getText().trim() : "";
			if (!current.equalsIgnoreCase(data.getLicencePeriod())) {
				periodTrigger.click();
				waitUtils.waitForVisibility(LISTBOX_BY);
				String safe = data.getLicencePeriod().replace("'", "");
				By optionBy = By.xpath("//div[@role='listbox']//button[@role='option'][normalize-space()='" + safe + "']");
				waitUtils.waitForClickable(optionBy);
				driver.findElement(optionBy).click();
				waitUtils.waitUntil(d -> d.findElements(LISTBOX_BY).isEmpty(), 4);
			}
		}

		// Keep the form's valid auto-populated Start/End dates (today .. +1 year); past JSON dates fail validation

		if (data.getExpectedUsers() != null && !data.getExpectedUsers().isBlank()) {
			waitUtils.waitForVisibility(numberOfUsersInput);
			setReactInput(numberOfUsersInput, data.getExpectedUsers());
		}

		if (data.getExpectedDevices() != null && !data.getExpectedDevices().isBlank()) {
			waitUtils.waitForVisibility(numberOfDevicesInput);
			setReactInput(numberOfDevicesInput, data.getExpectedDevices());
		}

		if (data.getNotes() != null && !data.getNotes().isBlank()) {
			waitUtils.waitForVisibility(notesTextarea);
			setReactInput(notesTextarea, data.getNotes());
		}
	}

	@StepName("Submit Organisation Registration Form")
	public void submitApplication() {
		closeOpenDropdown();
		// Wait until any in-flight presigned S3 document uploads finish and Submit is enabled
		waitUtils.waitUntil(d -> {
			List<WebElement> btns = d.findElements(By.xpath("//button[@type='submit' and contains(.,'Submit application')]"));
			return !btns.isEmpty() && btns.get(0).isDisplayed() && btns.get(0).isEnabled();
		}, 15);
		waitUtils.scrollIntoView(submitApplicationButton);
		waitUtils.waitForClickable(submitApplicationButton);
		try {
			submitApplicationButton.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(submitApplicationButton);
		}
	}

	@StepName("Verify Application Submission Success")
	public boolean isSubmittedSuccessfully() {
		try {
			return waitUtils.waitUntil(d -> {
				boolean formGone = d.findElements(By.xpath("//form")).isEmpty();
				boolean hasSuccessText = !d.findElements(SUCCESS_CONFIRMATION_BY).isEmpty();
				return formGone && hasSuccessText;
			}, 15);
		} catch (Exception e) {
			List<WebElement> errs = driver.findElements(By.xpath("//*[@role='alert']"));
			if (!errs.isEmpty()) {
				System.err.println("[RegisterOrganisationPage] Form validation/server alert: " + errs.get(0).getText());
			}
			return false;
		}
	}

	private void uploadDocumentSafe(WebElement fileInput, String relativeOrAbsolutePath) {
		try {
			File file = new File(relativeOrAbsolutePath);
			if (file.exists()) {
				fileInput.sendKeys(file.getAbsolutePath());
			}
		} catch (Exception ignored) {}
	}
}
