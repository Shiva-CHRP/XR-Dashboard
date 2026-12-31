package clientportaladmin.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;
import superadmin.utils.ConfigReader;

public class ClientLogin extends AbstractComponent {

	public ClientLogin(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//input[@placeholder='e.g. ACME-CORP' or contains(@placeholder,'ACME')] | //label[normalize-space()='Organisation Code']/following-sibling::input")
	private WebElement organisationCode;

	@FindBy(xpath = "//button[.//span[normalize-space()='Continue'] or normalize-space()='Continue']")
	private WebElement continueButton;

	@FindBy(xpath = "//input[@type='email' or @placeholder='you@company.com'] | //label[normalize-space()='Email address']/following-sibling::input")
	private WebElement emailAddress;

	@FindBy(xpath = "//input[@type='password' or @placeholder='••••••••'] | //label[normalize-space()='Password']/following-sibling::input")
	private WebElement password;

	@FindBy(xpath = "//button[@type='submit' and (normalize-space()='Sign In' or contains(.,'Sign In'))]")
	private WebElement signInButton;

	@FindBy(xpath = "//button[@type='button' and (normalize-space()='Forgot password?' or contains(.,'Forgot'))]")
	private WebElement forgotPassword;

	@FindBy(xpath = "//button[normalize-space()='Change org' or contains(.,'Change org')]")
	private WebElement changeOrganisation;

	@StepName("Switch from Super Admin to Client Application")
	public void switchToClientApplication() {

		driver.switchTo().newWindow(WindowType.WINDOW);

		driver.get(ConfigReader.getClientUrl());
	}

	@StepName("Enter Organisation Code")
	public void enterOrganisationCode(String organisationCodeValue) {
		waitUtils.waitForVisibility(organisationCode);
		try {
			organisationCode.click();
			String existing = organisationCode.getAttribute("value");
			if (existing != null && !existing.isEmpty()) {
				organisationCode.clear();
			}
		} catch (Exception ignored) {
		}
		organisationCode.sendKeys(organisationCodeValue);
		try {
			String typed = organisationCode.getAttribute("value");
			if (typed == null || typed.trim().isEmpty()) {
				organisationCode.click();
				organisationCode.sendKeys(organisationCodeValue);
			}
		} catch (Exception ignored) {
		}
	}

	@StepName("Click Continue")
	public void clickContinue() {
		waitUtils.waitForClickable(continueButton);
		continueButton.click();
	}

	@StepName("Enter Email Address")
	public void enterEmailAddress(String email) {
		waitUtils.waitForVisibility(emailAddress);
		try {
			emailAddress.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		} catch (Exception ignored) {
		}
		emailAddress.sendKeys(email);
	}

	@StepName("Enter Password")
	public void enterPassword(String passwordValue) {
		waitUtils.waitForVisibility(password);
		try {
			password.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		} catch (Exception ignored) {
		}
		password.sendKeys(passwordValue);
	}

	@StepName("Click Sign In")
	public void clickSignIn() {
		waitUtils.waitForClickable(signInButton);
		try {
			signInButton.click();
		} catch (Exception e) {
			clickUsingJS(signInButton);
		}
	}

	@StepName("Click Forgot Password")
	public void clickForgotPassword() {
		forgotPassword.click();
	}

	@StepName("Change Organisation")
	public void clickChangeOrganisation() {
		changeOrganisation.click();
	}

	@StepName("Proceed to Credentials Step")
	public void proceedToCredentialsStep(String orgCode) {
		try {
			waitUtils.waitUntil(d -> isOrganisationCodeFieldDisplayed() || isEmailFieldDisplayed(), 10);
			if (isOrganisationCodeFieldDisplayed()) {
				enterOrganisationCode(orgCode);
				clickContinue();
				try {
					waitUtils.waitUntil(d -> isEmailFieldDisplayed(), 6);
				} catch (Exception retry) {
					try {
						clickUsingJS(continueButton);
						waitUtils.waitUntil(d -> isEmailFieldDisplayed(), 6);
					} catch (Exception ignored) {
					}
				}
			}
		} catch (Exception ignored) {
		}
		try {
			waitUtils.waitUntil(d -> isEmailFieldDisplayed(), 6);
		} catch (Exception ignored) {
		}
	}

	private boolean isAuthenticatedPath(String url) {
		if (url == null || url.isEmpty()) {
			return false;
		}
		try {
			String path = java.net.URI.create(url).getPath();
			if (path == null || path.contains("/login") || path.contains("/verify-certificate")) {
				return false;
			}
			return path.contains("/dashboard") || path.contains("/admin")
					|| path.contains("/org-admin")
					|| path.contains("/manager") || path.contains("/trainer");
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Login to Client Application with Credentials")
	public void loginToClient(String orgCode, String email, String passwordValue) {
		proceedToCredentialsStep(orgCode);
		enterEmailAddress(email);
		enterPassword(passwordValue);
		clickSignIn();
		try {
			waitUtils.waitUntil(d -> {
				if (isSessionLimitReached()) {
					handleSessionLimitIfPresent();
				}
				if (!d.findElements(org.openqa.selenium.By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Device Not Registered') or contains(normalize-space(),'Waiting for Admin Approval') or contains(normalize-space(),'Request Not Approved')]")).isEmpty()) {
					return true;
				}
				return !d.findElements(org.openqa.selenium.By.xpath("//aside//button")).isEmpty()
						|| isAuthenticatedPath(d.getCurrentUrl());
			}, 15);
		} catch (Exception ignored) {
		}
	}

	@StepName("Check if Session Limit Reached Screen is Displayed")
	public boolean isSessionLimitReached() {
		try {
			return !driver.findElements(org.openqa.selenium.By.xpath("//h1[contains(text(),'Session Limit Reached')]")).isEmpty()
					|| (driver.getCurrentUrl() != null && driver.getCurrentUrl().contains("session"));
		} catch (Exception e) {
			return false;
		}
	}

	@StepName("Handle Session Limit if Reached")
	public void handleSessionLimitIfPresent() {
		try {
			if (isSessionLimitReached()) {
				java.util.List<WebElement> logoutButtons = driver.findElements(org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Log Out Device')]"));
				if (!logoutButtons.isEmpty()) {
					waitUtils.waitForClickable(logoutButtons.get(0));
					try {
						logoutButtons.get(0).click();
					} catch (Exception e) {
						clickUsingJS(logoutButtons.get(0));
					}
					try {
						waitUtils.waitUntil(d -> !isSessionLimitReached() && !d.findElements(org.openqa.selenium.By.xpath("//aside//button")).isEmpty(), 15);
					} catch (Exception ignored) {
					}
				}
			}
		} catch (Exception ignored) {
		}
	}

	@StepName("Check if Organisation Code Field is Displayed")
	public boolean isOrganisationCodeFieldDisplayed() {
		return !driver.findElements(By.xpath("//input[@placeholder='e.g. ACME-CORP' or contains(@placeholder,'ACME')] | //label[normalize-space()='Organisation Code']/following-sibling::input")).isEmpty();
	}

	@StepName("Check if Email Field is Displayed")
	public boolean isEmailFieldDisplayed() {
		return !driver.findElements(By.xpath("//input[@type='email' or @placeholder='you@company.com'] | //label[normalize-space()='Email address']/following-sibling::input")).isEmpty();
	}

	@StepName("Clear Organisation Code")
	public void clearOrganisationCode() {
		try {
			waitUtils.waitForVisibility(organisationCode);
			organisationCode.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		} catch (Exception ignored) {
		}
	}

	@StepName("Check if Device Registration Modal is Displayed")
	public boolean isDeviceRegistrationModalDisplayed() {
		return !driver.findElements(By.xpath("//div[@role='dialog']//h2[contains(normalize-space(),'Device Not Registered') or contains(normalize-space(),'Waiting for Admin Approval') or contains(normalize-space(),'Request Not Approved')]")).isEmpty();
	}

	@StepName("Capture Device ID from Registration Modal")
	public String getModalDeviceId() {
		java.util.List<WebElement> codes = driver.findElements(By.xpath("//div[@role='dialog']//code"));
		if (!codes.isEmpty()) {
			return codes.get(0).getText().trim();
		}
		return "";
	}

	@StepName("Submit Device Registration Request if Prompted")
	public String submitDeviceRegistrationRequest() {
		String deviceId = getModalDeviceId();
		By sendBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Send Registration Request') or contains(.,'Send a New Request')]");
		java.util.List<WebElement> sendBtns = driver.findElements(sendBtnBy);
		if (!sendBtns.isEmpty() && sendBtns.get(0).isDisplayed()) {
			waitUtils.scrollIntoView(sendBtns.get(0));
			waitUtils.waitForClickable(sendBtns.get(0));
			try {
				sendBtns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(sendBtns.get(0));
			}
			waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']//button[contains(.,'Check Approval Status') or contains(.,'Continue to Login')]")).isEmpty(), 10);
		}
		By dismissBtnBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Not now' or contains(.,'Continue to Login')]");
		java.util.List<WebElement> dismissBtns = driver.findElements(dismissBtnBy);
		if (!dismissBtns.isEmpty()) {
			waitUtils.waitForClickable(dismissBtns.get(0));
			try {
				dismissBtns.get(0).click();
			} catch (Exception e) {
				clickUsingJS(dismissBtns.get(0));
			}
			try {
				waitUtils.waitUntil(d -> d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
			} catch (Exception ignored) {
			}
		}
		return deviceId;
	}

	@StepName("Clear Credentials")
	public void clearCredentials() {
		try {
			emailAddress.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
			password.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), org.openqa.selenium.Keys.BACK_SPACE);
		} catch (Exception ignored) {
		}
	}
}
