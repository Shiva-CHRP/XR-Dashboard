package clientportaladmin.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import superadmin.abstractcomponent.AbstractComponent;
import superadmin.annotations.StepName;

/**
 * Page Object for Public QR Certificate Verification (/verify-certificate/:certificateId).
 */
public class CertificateVerifyPage extends AbstractComponent {

	public CertificateVerifyPage(WebDriver driver) {
		super(driver);
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//h1 | //h2[normalize-space()='Certificate Not Found' or contains(.,'verify right now')]")
	private WebElement statusHeading;

	@FindBy(xpath = "//button[@aria-label='View full size']")
	private WebElement viewFullSizeButton;

	@FindBy(xpath = "//button[@aria-label='Close full size']")
	private WebElement closeFullSizeButton;

	@FindBy(xpath = "//button[@aria-label='Download PDF certificate']")
	private WebElement downloadPdfButton;

	@FindBy(xpath = "//*[@data-testid='certificate-updated-notice']")
	private WebElement updatedNoticeBanner;

	@StepName("Navigate to Public Certificate Verify URL: {0}")
	public void openVerifyUrl(String fullUrl) {
		driver.get(fullUrl);
		waitUtils.waitUntil(d -> d.findElements(By.xpath("//*[contains(text(),'Verifying certificate')]")).isEmpty(), 15);
	}

	@StepName("Get Displayed Verification Heading")
	public String getStatusHeadingText() {
		waitUtils.waitForVisibility(statusHeading);
		return statusHeading.getText().trim();
	}

	@StepName("Check if Certificate Not Found Screen is Displayed")
	public boolean isCertificateNotFoundDisplayed() {
		return !driver.findElements(By.xpath("//h2[normalize-space()='Certificate Not Found']")).isEmpty();
	}

	@StepName("Check if Verified Certificate Screen is Displayed")
	public boolean isVerifiedCertificateDisplayed() {
		return !driver.findElements(By.xpath("//h1[normalize-space()='Verified Certificate']")).isEmpty();
	}

	@StepName("Check if Certificate Expired or Revoked Banner is Displayed")
	public boolean isExpiredOrRevokedDisplayed() {
		return !driver.findElements(By.xpath("//h1[normalize-space()='Certificate Expired' or normalize-space()='Certificate Revoked']")).isEmpty();
	}

	@StepName("Check if Error Retry State is Displayed")
	public boolean isRetryErrorDisplayed() {
		return !driver.findElements(By.xpath("//h2[contains(.,'verify right now')]")).isEmpty();
	}

	@StepName("Open and Close Full Size Certificate Preview")
	public void toggleFullSizePreview() {
		waitUtils.waitForClickable(viewFullSizeButton);
		viewFullSizeButton.click();
		waitUtils.waitForClickable(closeFullSizeButton);
		closeFullSizeButton.click();
	}

	@StepName("Check if Updated Notice Is Present")
	public boolean isUpdatedNoticePresent() {
		return !driver.findElements(By.xpath("//*[@data-testid='certificate-updated-notice']")).isEmpty();
	}
}
