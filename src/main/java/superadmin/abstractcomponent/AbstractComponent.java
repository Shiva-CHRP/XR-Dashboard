package superadmin.abstractcomponent;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import superadmin.annotations.StepName;
import superadmin.utils.ToastResponse;
import superadmin.utils.ToastUtils;
import superadmin.utils.WaitUtils;

public class AbstractComponent {
	protected WebDriver driver;
	protected WaitUtils waitUtils;
	public ToastUtils toastUtils;

	public AbstractComponent(WebDriver driver) {

		this.driver = driver;

		this.waitUtils = new WaitUtils(driver);
		toastUtils = new ToastUtils(driver);
		PageFactory.initElements(driver, this);
	}

	// WAIT WRAPPERS
	public void waitElementToAppear(WebElement element) {

		waitUtils.waitForVisibility(element);
	}

	public void waitElementToBeClickable(WebElement element) {

		waitUtils.waitForClickable(element);
	}

	public void waitElementToBeClickable(By locator) {

		waitUtils.waitForClickable(locator);
	}

	public void waitForElementToDisappear(WebElement element) {

		waitUtils.waitForInvisibility(element);
	}

	public WebElement waitForVisibility(By locator) {

		return waitUtils.waitForVisibility(locator);
	}

	public void waitForVisibility(WebElement element) {

		waitUtils.waitForVisibility(element);
	}

	public <T> T waitUntil(java.util.function.Function<? super WebDriver, T> condition) {

		return waitUtils.waitUntil(condition);
	}

	public void clickUsingJS(WebElement element) {

		waitUtils.clickUsingJS(element);
	}

	// Drop Downs
	public void selectByVisibleText(WebElement element, String text) {

		new Select(element).selectByVisibleText(text);
	}

	public void selectByValue(WebElement element, String value) {

		new Select(element).selectByValue(value);
	}

	public void selectByIndex(WebElement element, int index) {

		new Select(element).selectByIndex(index);
	}

	/**
	 * Shared helper for both native &lt;select&gt; and custom TitanDropdown / Radix Select controls.
	 */
	public void selectDropdownOption(WebElement triggerOrSelect, String optionText) {
		waitUtils.waitForVisibility(triggerOrSelect);
		String tagName = triggerOrSelect.getTagName();
		if ("select".equalsIgnoreCase(tagName)) {
			new Select(triggerOrSelect).selectByVisibleText(optionText);
			return;
		}
		waitUtils.scrollIntoView(triggerOrSelect);
		waitUtils.waitForClickable(triggerOrSelect);
		try {
			triggerOrSelect.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(triggerOrSelect);
		}
		String safe = optionText.replace("'", "");
		By optionBy = By.xpath(
				"//div[@role='listbox']//button[@role='option' and contains(normalize-space(),'" + safe + "')] | " +
				"//button[@role='option' and contains(normalize-space(),'" + safe + "')] | " +
				"//div[@role='option' and contains(normalize-space(),'" + safe + "')] | " +
				"//div[contains(@class,'portal') or contains(@class,'z-50') or contains(@class,'z-[9999]')]//button[contains(normalize-space(),'" + safe + "')]");
		List<WebElement> directMatches = driver.findElements(optionBy);
		if (directMatches.isEmpty()) {
			List<WebElement> searchInputs = driver.findElements(By.xpath(
					"//div[@role='listbox']//input | //div[contains(@class,'z-[9999]') or contains(@class,'z-50')]//input[@type='text' or @type='search']"));
			if (!searchInputs.isEmpty() && searchInputs.get(0).isDisplayed()) {
				searchInputs.get(0).clear();
				searchInputs.get(0).sendKeys(optionText);
			}
		}
		WebElement opt = waitUtils.waitForVisibility(optionBy);
		waitUtils.waitForClickable(opt);
		try {
			opt.click();
		} catch (Exception e) {
			waitUtils.clickUsingJS(opt);
		}
	}

	// Alert
	public void acceptAlert() {

		waitUtils.waitForAlert();

		driver.switchTo().alert().accept();
	}

	public void dismissAlert() {

		waitUtils.waitForAlert();

		driver.switchTo().alert().dismiss();
	}

	public String getAlertText() {

		waitUtils.waitForAlert();

		return driver.switchTo().alert().getText();
	}

	// Scroll
	public void scrollToElement(WebElement element) {

		waitUtils.scrollIntoView(element);
	}

	// Window Handlers
	public boolean switchToWindow(String title) {

		for (String handle : driver.getWindowHandles()) {

			driver.switchTo().window(handle);

			if (driver.getTitle().contains(title)) {
				 return true;
			}
		}
		return false;
	}

	// protected By addBtn = By.xpath("//div[@title='Add']");

	public void clickAddButton() {
		By addBtn = By.xpath("//div[@title='Add']");
		WebElement addElement = waitUtils.waitForVisibility(addBtn);
		waitUtils.scrollIntoView(addElement);
		waitUtils.waitForClickable(addElement);
		addElement.click();
	}

	public void search(String value) {
	    By searchBox = By.xpath("//main//input[contains(translate(@placeholder,'SEARCH','search'),'search')] | //input[contains(translate(@placeholder,'SEARCH','search'),'search')]");
	    WebElement field = waitUtils.waitForVisibility(searchBox);
	    clearAndType(field, value);
	    waitForTableSearchSettle(value);
	}

	/**
	 * Clears a controlled React input reliably (including React's _valueTracker) before typing.
	 */
	protected void clearAndType(WebElement input, String text) {
		waitUtils.waitForVisibility(input);
		waitUtils.scrollIntoView(input);
		try {
			waitUtils.waitForClickable(input);
			input.click();
		} catch (Exception ignored) {
		}
		((JavascriptExecutor) driver).executeScript(
				"var el = arguments[0];" +
				"var proto = (el.tagName === 'TEXTAREA') ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;" +
				"var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;" +
				"if (el._valueTracker) { el._valueTracker.setValue('__reset__'); }" +
				"if (setter) { setter.call(el, ''); } else { el.value = ''; }" +
				"el.dispatchEvent(new Event('input', { bubbles: true }));" +
				"el.dispatchEvent(new Event('change', { bubbles: true }));",
				input);
		try {
			waitUtils.waitUntil(d -> {
				String v = input.getAttribute("value");
				return v == null || v.isEmpty();
			}, 2);
		} catch (Exception ignored) {
		}
		if (text != null && !text.isEmpty()) {
			input.sendKeys(text);
		}
	}

	/**
	 * Sets an input value purely via native React prototype setter + input/change events (ideal for locale-masked input[type="date"]).
	 */
	protected void setNativeInputValue(WebElement input, String value) {
		waitUtils.waitForVisibility(input);
		waitUtils.scrollIntoView(input);
		((JavascriptExecutor) driver).executeScript(
				"var el = arguments[0], val = arguments[1];" +
				"var proto = (el.tagName === 'TEXTAREA') ? window.HTMLTextAreaElement.prototype : window.HTMLInputElement.prototype;" +
				"var setter = Object.getOwnPropertyDescriptor(proto, 'value').set;" +
				"if (el._valueTracker) { el._valueTracker.setValue('__reset__'); }" +
				"if (setter) { setter.call(el, val); } else { el.value = val; }" +
				"el.dispatchEvent(new Event('input', { bubbles: true }));" +
				"el.dispatchEvent(new Event('change', { bubbles: true }));",
				input, value);
	}

	/**
	 * Opens an unset searchable Combobox inside a Radix dialog and selects its first enabled option.
	 */
	protected boolean selectFirstComboboxOptionIfUnset(String keyword) {
		return selectFirstComboboxOptionIfUnset(keyword, 0);
	}

	protected boolean selectFirstComboboxOptionIfUnset(String keyword, int waitTriggerSeconds) {
		try {
			String lower = keyword.toLowerCase();
			By comboBy = By.xpath(
					"//div[@role='dialog']//button[@role='combobox' and not(@disabled) and contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'select') and contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + lower + "')]");
			if (waitTriggerSeconds > 0 && driver.findElements(comboBy).isEmpty()) {
				try {
					waitUtils.waitUntil(d -> !d.findElements(comboBy).isEmpty(), waitTriggerSeconds);
				} catch (Exception ignored) {
				}
			}
			List<WebElement> triggers = driver.findElements(comboBy);
			if (triggers.isEmpty()) {
				return false;
			}
			WebElement trigger = triggers.get(0);
			waitUtils.scrollIntoView(trigger);
			waitUtils.waitForClickable(trigger);
			try {
				trigger.click();
			} catch (Exception e) {
				clickUsingJS(trigger);
			}
			By optBy = By.xpath("//*[@role='listbox']//*[@role='option' and not(@aria-disabled='true')] | //*[@cmdk-list]//*[@cmdk-item and not(@aria-disabled='true')]");
			List<WebElement> options = driver.findElements(optBy);
			if (options.isEmpty()) {
				try {
					waitUtils.waitUntil(d -> !d.findElements(optBy).isEmpty(), 4);
					options = driver.findElements(optBy);
				} catch (Exception ignored) {
				}
			}
			if (!options.isEmpty()) {
				try {
					options.get(0).click();
				} catch (Exception e) {
					clickUsingJS(options.get(0));
				}
				return true;
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	/**
	 * Waits for a debounced table search to settle on matching data rows or empty state.
	 */
	protected void waitForTableSearchSettle(String query) {
		try {
			if (query != null && !query.isBlank()) {
				String needle = query.replace("'", "").toLowerCase();
				waitUtils.waitUntil(d -> !d.findElements(By.xpath(
						"//table//tbody//tr[count(td) > 1 and contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + needle + "')]")).isEmpty()
						|| !d.findElements(By.xpath("//table//tbody//tr[count(td) = 1 or .//td[@colSpan or @colspan]]")).isEmpty(), 5);
			} else {
				waitUtils.waitUntil(d -> !d.findElements(By.xpath("//table//tbody//tr")).isEmpty(), 3);
			}
		} catch (Exception ignored) {
		}
	}

	/**
	 * Opens the first data row's Radix action menu with re-render retry and clicks the requested item.
	 */
	protected void clickFirstRowMenuItem(By menuItemBy) {
		By explicitMenuBy = By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])][1]//button[@aria-haspopup='menu' or @aria-label='Row actions']");
		By fallbackMenuBy = By.xpath("//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan or @colspan])][1]//button[.//svg]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				List<WebElement> existingItems = driver.findElements(menuItemBy);
				if (!existingItems.isEmpty() && existingItems.get(0).isDisplayed()) {
					break;
				}
				By targetBy = !driver.findElements(explicitMenuBy).isEmpty() ? explicitMenuBy : fallbackMenuBy;
				WebElement actionMenu = waitUtils.waitForVisibility(targetBy);
				waitUtils.scrollIntoView(actionMenu);
				waitUtils.waitForClickable(actionMenu);
				if (attempt == 0) {
					actionMenu.click();
				} else if (attempt == 1) {
					new org.openqa.selenium.interactions.Actions(driver).moveToElement(actionMenu).click().perform();
				} else {
					clickUsingJS(actionMenu);
				}
				waitUtils.waitUntil(d -> {
					List<WebElement> items = d.findElements(menuItemBy);
					return !items.isEmpty() && items.get(0).isDisplayed();
				}, 3);
				break;
			} catch (Exception ignored) {
			}
		}
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				WebElement item = waitUtils.waitForVisibility(menuItemBy);
				waitUtils.waitForClickable(item);
				try {
					item.click();
				} catch (org.openqa.selenium.StaleElementReferenceException stale) {
					throw stale;
				} catch (Exception e) {
					clickUsingJS(item);
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
	}

	// ================= TOAST NOTIFICATION HELPERS =================
	public ToastResponse captureToast() {
		return toastUtils.captureToast();
	}

	public String getToastMessage() {
		return toastUtils.captureToast().getMessage();
	}

	public String getToastType() {
		return toastUtils.captureToast().getType();
	}

	public void waitForToastToDisappear() {
		toastUtils.waitForToastToDisappear();
	}

	// ================= MASTER LABEL RESOLUTION HELPERS =================
	public String getDynamicMasterLabel(String key) {
		try {
			JavascriptExecutor js = (JavascriptExecutor) driver;
			String label = (String) js.executeScript(
					"try {" +
					"  const raw = localStorage.getItem('master-labels-v1');" +
					"  if (!raw) return '';" +
					"  return JSON.parse(raw)['" + key + "'] || '';" +
					"} catch (e) { return ''; }");
			return (label != null && !label.isEmpty()) ? label : key;
		} catch (Exception e) {
			return key;
		}
	}

	// ================= CLIENT ROUTE NAVIGATION HELPER =================
	public void navigateToClientRoute(WebElement navButton, String relativeRoute) {
		String cleanRoute = relativeRoute.replaceAll("^/", "");
		if (waitUtils.waitForUrlContains(cleanRoute, 1)) {
			return;
		}
		boolean clicked = false;
		try {
			if (navButton != null) {
				waitUtils.waitForClickable(navButton);
				waitUtils.scrollIntoView(navButton);
				try {
					navButton.click();
					clicked = true;
				} catch (Exception clickEx) {
					waitUtils.clickUsingJS(navButton);
					clicked = true;
				}
			}
		} catch (Exception e) {
			// Proxy element resolution fallback
		}

		if (!clicked || !waitUtils.waitForUrlContains(cleanRoute, 3)) {
			try {
				String label = cleanRoute.replace("-master", "").replace("-", " ").trim().toLowerCase();
				java.util.List<WebElement> matchingButtons = driver.findElements(org.openqa.selenium.By.xpath(
						"//aside//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + label + "')]"));
				if (!matchingButtons.isEmpty()) {
					waitUtils.scrollIntoView(matchingButtons.get(0));
					waitUtils.clickUsingJS(matchingButtons.get(0));
				}
			} catch (Exception ignored) {
			}
		}
		if (!driver.findElements(org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Log Out Device')]")).isEmpty()) {
			try {
				driver.findElements(org.openqa.selenium.By.xpath("//button[contains(normalize-space(),'Log Out Device')]")).get(0).click();
				waitUtils.waitUntil(d -> !d.findElements(org.openqa.selenium.By.xpath("//aside//button")).isEmpty(), 15);
				if (!waitUtils.waitForUrlContains(cleanRoute, 2)) {
					String label = cleanRoute.replace("-master", "").replace("-", " ").trim().toLowerCase();
					java.util.List<WebElement> matchingButtons = driver.findElements(org.openqa.selenium.By.xpath(
							"//aside//button[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + label + "')]"));
					if (!matchingButtons.isEmpty()) {
						waitUtils.scrollIntoView(matchingButtons.get(0));
						waitUtils.clickUsingJS(matchingButtons.get(0));
					}
				}
			} catch (Exception ignored) {
			}
		}
		waitUtils.waitForUrlContains(cleanRoute, 5);
	}

	/**
	 * Opens the unified top-right AccountPill popover/sheet shared across Stage 4 Client Portal and Staging 3 Super Admin.
	 */
	@StepName("Open Account Pill Popover")
	public void openAccountPopover() {
		By exactPillBy = By.xpath("//button[@data-testid='account-pill']");
		By fallbackPillBy = By.xpath("//header//button[contains(@class,'tb-pill')] | (//header//button[@aria-haspopup='dialog'])[last()]");
		By popoverBy = By.xpath(
				"//*[@data-testid='account-popover' or @data-testid='account-sheet' or @role='dialog'][.//*[@data-testid='account-footer'] or .//*[@data-testid='role-section']] | " +
				"//*[@role='menu' or @role='dialog'][.//button[contains(normalize-space(),'Sign out') or contains(normalize-space(),'Sign Out')]]");
		if (!driver.findElements(popoverBy).isEmpty() && driver.findElements(popoverBy).get(0).isDisplayed()) {
			return;
		}
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				By targetBy = !driver.findElements(exactPillBy).isEmpty() ? exactPillBy : fallbackPillBy;
				WebElement trigger = waitUtils.waitForVisibility(targetBy);
				waitUtils.scrollIntoView(trigger);
				waitUtils.waitForClickable(trigger);
				if (attempt == 0) {
					trigger.click();
				} else if (attempt == 1) {
					new org.openqa.selenium.interactions.Actions(driver).moveToElement(trigger).click().perform();
				} else {
					clickUsingJS(trigger);
				}
				waitUtils.waitUntil(d -> !d.findElements(popoverBy).isEmpty(), 3);
				return;
			} catch (Exception ignored) {
			}
		}
		waitUtils.waitForVisibility(popoverBy);
	}

	/**
	 * Switches role via the AccountPill role section (segmented buttons or searchable command list).
	 */
	@StepName("Switch Role via Account Pill")
	public void switchRoleViaAccountPill(String targetRoleLabel) {
		openAccountPopover();
		String safe = targetRoleLabel.replace("'", "");
		By roleBtnBy = By.xpath(
				"//*[@data-testid='role-section']//button[contains(normalize-space(),'" + safe + "')] | " +
				"//*[@data-testid='role-section']//*[@cmdk-item and contains(normalize-space(),'" + safe + "')] | " +
				"//*[@data-testid='account-popover']//button[contains(normalize-space(),'" + safe + "')]");
		List<WebElement> matches = driver.findElements(roleBtnBy);
		if (matches.isEmpty()) {
			List<WebElement> filterInputs = driver.findElements(By.xpath(
					"//*[@data-testid='role-section']//input | //*[@data-testid='account-popover']//input"));
			if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed()) {
				clearAndType(filterInputs.get(0), targetRoleLabel);
				waitUtils.waitUntil(d -> !d.findElements(roleBtnBy).isEmpty(), 5);
			}
		}
		WebElement roleBtn = waitUtils.waitForVisibility(roleBtnBy);
		waitUtils.scrollIntoView(roleBtn);
		waitUtils.waitForClickable(roleBtn);
		try {
			roleBtn.click();
		} catch (Exception e) {
			clickUsingJS(roleBtn);
		}
	}

	/**
	 * Signs out cleanly via AccountPill (handles both single-step Sign Out and Stage 4 / Staging 3 two-step SignOutConfirm).
	 */
	@StepName("Sign Out via Account Pill")
	public void signOutViaAccountPill() {
		openAccountPopover();
		By firstSignOutBy = By.xpath(
				"//*[@data-testid='account-footer']//button[contains(normalize-space(),'Sign out') or contains(normalize-space(),'Sign Out')] | " +
				"//*[@role='menuitem'][contains(normalize-space(),'Sign out')] | " +
				"//button[contains(normalize-space(),'Sign out') or contains(normalize-space(),'Sign Out')]");
		WebElement signOutBtn = waitUtils.waitForVisibility(firstSignOutBy);
		waitUtils.waitForClickable(signOutBtn);
		try {
			signOutBtn.click();
		} catch (Exception e) {
			clickUsingJS(signOutBtn);
		}

		if (waitUtils.waitForUrlContains("/login", 2)) {
			return;
		}
		By confirmSignOutBy = By.xpath(
				"//*[@data-testid='signout-confirm']//button[contains(normalize-space(),'Sign out') or contains(normalize-space(),'Sign Out') or contains(normalize-space(),'Confirm')]");
		try {
			waitUtils.waitUntil(d -> d.getCurrentUrl().contains("/login") || !d.findElements(confirmSignOutBy).isEmpty(), 4);
		} catch (Exception ignored) {
		}
		if (!driver.getCurrentUrl().contains("/login")) {
			List<WebElement> confirms = driver.findElements(confirmSignOutBy);
			if (!confirms.isEmpty()) {
				WebElement confirmBtn = confirms.get(0);
				waitUtils.waitForClickable(confirmBtn);
				try {
					confirmBtn.click();
				} catch (Exception e) {
					clickUsingJS(confirmBtn);
				}
			}
		}
		waitUtils.waitForUrlContains("/login", 10);
	}

	/**
	 * Opens the Client Portal top header account menu and clicks Sign out to return to /login.
	 */
	@StepName("Sign Out from Client Portal")
	public void signOutFromClientPortal() {
		signOutViaAccountPill();
	}

	/**
	 * Clicks a primary CTA button supporting Stage 4/Staging 3 verb-only text + aria-label fullLabel.
	 */
	public void clickActionButton(String verbText, String fullLabelSubstring) {
		String v = verbText.replace("'", "");
		String f = fullLabelSubstring.replace("'", "");
		By btnBy = By.xpath(
				"//button[normalize-space()='" + v + "' or contains(@aria-label,'" + f + "') or contains(normalize-space(),'" + f + "')]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement btn = waitUtils.waitForVisibility(btnBy);
				waitUtils.scrollIntoView(btn);
				waitUtils.waitForClickable(btn);
				try {
					btn.click();
				} catch (org.openqa.selenium.StaleElementReferenceException stale) {
					throw stale;
				} catch (Exception e) {
					clickUsingJS(btn);
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 2) {
					throw stale;
				}
			}
		}
	}

	/**
	 * Switches across PillTabs, UnderlineTabs, or ChipTabs matching exact or partial tab label.
	 */
	public void selectTabByLabel(String labelText) {
		String safe = labelText.replace("'", "");
		By tabBy = By.xpath(
				"//button[@role='tab' and (normalize-space()='" + safe + "' or contains(normalize-space(),'" + safe + "'))] | " +
				"//*[@role='tablist']//button[contains(normalize-space(),'" + safe + "')]");
		By plainTabBy = By.xpath(
				"//main//button[(normalize-space()='" + safe + "' or contains(normalize-space(),'" + safe + "')) and not(@aria-haspopup='menu')]");
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				List<WebElement> roleTabs = driver.findElements(tabBy);
				WebElement tab;
				if (!roleTabs.isEmpty()) {
					tab = roleTabs.get(0);
				} else {
					List<WebElement> plainTabs = driver.findElements(plainTabBy);
					tab = !plainTabs.isEmpty() ? plainTabs.get(0) : waitUtils.waitForVisibility(tabBy);
				}
				waitUtils.scrollIntoView(tab);
				waitUtils.waitForClickable(tab);
				try {
					tab.click();
				} catch (org.openqa.selenium.StaleElementReferenceException stale) {
					throw stale;
				} catch (Exception e) {
					clickUsingJS(tab);
				}
				return;
			} catch (org.openqa.selenium.StaleElementReferenceException stale) {
				if (attempt == 2) {
					throw stale;
				}
			}
		}
	}

	/**
	 * Opens a Radix UI DropdownMenu or popup trigger reliably (native click + Actions fallback so pointerdown fires).
	 */
	public void clickDropdownTrigger(WebElement trigger) {
		waitUtils.scrollIntoView(trigger);
		waitUtils.waitForClickable(trigger);
		try {
			trigger.click();
		} catch (Exception e) {
			clickUsingJS(trigger);
		}
		if (driver.findElements(By.xpath("//*[@role='menuitem' or @role='menu'] | //div[contains(@class,'p4-menu') or (contains(@class,'fixed') and contains(@class,'z-50'))]//button")).isEmpty()) {
			try {
				new Actions(driver).moveToElement(trigger).click().perform();
			} catch (Exception ignored) {
				clickUsingJS(trigger);
			}
		}
	}

	/**
	 * Opens a menu trigger by locator and clicks the first visible menuitem/button matching any provided label.
	 */
	public void clickMenuTriggerAndSelect(By triggerBy, String... itemLabels) {
		WebElement trigger = waitUtils.waitForVisibility(triggerBy);
		clickDropdownTrigger(trigger);
		StringBuilder pred = new StringBuilder();
		for (int i = 0; i < itemLabels.length; i++) {
			if (i > 0) pred.append(" or ");
			String safeLower = itemLabels[i].replace("'", "").toLowerCase();
			pred.append("contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + safeLower + "')");
		}
		By itemBy = By.xpath(
				"(//*[@role='menuitem'] | //*[@role='menu']//button | //div[contains(@class,'fixed') or contains(@class,'shadow') or contains(@class,'z-50') or contains(@class,'z-[80]') or contains(@class,'z-[100]') or contains(@class,'z-[130]')]//button)[" + pred + "]");
		WebElement item = waitUtils.waitForVisibility(itemBy);
		waitUtils.waitForClickable(item);
		try {
			item.click();
		} catch (Exception e) {
			clickUsingJS(item);
		}
	}

	// ================= MASTER ENTITY CRUD HELPERS =================
	public ToastResponse performCreateMaster(String name, String description) {
		By createBtnBy = By.xpath(
				"//button[normalize-space()='Create' or contains(@aria-label,'Create') or contains(normalize-space(),'Add Master') or (contains(normalize-space(),'Add') and not(contains(.,'User')))]");
		WebElement btn = waitUtils.waitForVisibility(createBtnBy);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);

		By nameInputBy = By.xpath("//div[@role='dialog']//label[contains(.,'Name')]/..//input | //div[@role='dialog']//input[1]");
		WebElement nameInput = waitUtils.waitForVisibility(nameInputBy);
		nameInput.clear();
		nameInput.sendKeys(name);

		if (description != null && !description.isEmpty()) {
			By descInputBy = By.xpath("//div[@role='dialog']//label[contains(.,'Description')]/..//input | //div[@role='dialog']//input[2]");
			List<WebElement> descInputs = driver.findElements(descInputBy);
			if (!descInputs.isEmpty()) {
				descInputs.get(0).clear();
				descInputs.get(0).sendKeys(description);
			}
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Save') or normalize-space()='Save']");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.waitForClickable(saveBtn);
		try {
			saveBtn.click();
		} catch (Exception e) {
			clickUsingJS(saveBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	public ToastResponse performEditMaster(String currentName, String newName, String newDescription) {
		search(currentName);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(.,'Edit')]"));
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);

		By nameInputBy = By.xpath("//div[@role='dialog']//input[1]");
		WebElement nameInput = waitUtils.waitForVisibility(nameInputBy);
		clearAndType(nameInput, newName);

		if (newDescription != null && !newDescription.isEmpty()) {
			By descInputBy = By.xpath("//div[@role='dialog']//input[2]");
			List<WebElement> descInputs = driver.findElements(descInputBy);
			if (!descInputs.isEmpty()) {
				clearAndType(descInputs.get(0), newDescription);
			}
		}

		By saveBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Save Changes') or contains(.,'Save')]");
		WebElement saveBtn = waitUtils.waitForVisibility(saveBtnBy);
		waitUtils.waitForClickable(saveBtn);
		try {
			saveBtn.click();
		} catch (Exception e) {
			clickUsingJS(saveBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	public ToastResponse performToggleMasterStatus(String name) {
		search(name);
		By statusMenuItemBy = By.xpath("//div[@role='menuitem' and (contains(.,'Deactivate') or contains(.,'Reactivate') or contains(.,'Activate'))]");
		By actionMenuBy = By.xpath("(//table//tbody//tr[count(td) > 1 and not(.//td[@colSpan])])[1]//button[@aria-haspopup='menu' or .//*[local-name()='svg' and (contains(@class,'ellipsis') or contains(@class,'more'))]]");
		String clickedLabel = "";
		for (int attempt = 0; attempt < 3; attempt++) {
			try {
				WebElement actionMenu = waitUtils.waitForVisibility(actionMenuBy);
				waitUtils.scrollIntoView(actionMenu);
				waitUtils.waitForClickable(actionMenu);
				if (attempt == 0) {
					actionMenu.click();
				} else {
					new Actions(driver).moveToElement(actionMenu).click().perform();
				}
				waitUtils.waitUntil(d -> {
					List<WebElement> items = d.findElements(statusMenuItemBy);
					return !items.isEmpty() && items.get(0).isDisplayed();
				}, 2);
				break;
			} catch (Exception ignored) {
			}
		}
		WebElement item = waitUtils.waitForVisibility(statusMenuItemBy);
		clickedLabel = item.getText() == null ? "" : item.getText().trim().toLowerCase();
		waitUtils.waitForClickable(item);
		try {
			item.click();
		} catch (Exception e) {
			clickUsingJS(item);
		}

		// Only Deactivate opens a confirmation modal; Reactivate/Activate triggers the API immediately.
		if (clickedLabel.contains("deactivate")) {
			By confirmBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Deactivate') or contains(.,'Confirm') or contains(.,'Yes')]");
			try {
				waitUtils.waitUntil(d -> !d.findElements(confirmBtnBy).isEmpty(), 3);
			} catch (Exception ignored) {
			}
			List<WebElement> confirmBtns = driver.findElements(confirmBtnBy);
			if (!confirmBtns.isEmpty()) {
				try {
					confirmBtns.get(0).click();
				} catch (Exception e) {
					clickUsingJS(confirmBtns.get(0));
				}
			}
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	public ToastResponse performDeleteMaster(String name) {
		search(name);
		clickFirstRowMenuItem(By.xpath("//div[@role='menuitem' and contains(.,'Delete')]"));

		By confirmDeleteBtnBy = By.xpath("//div[@role='dialog']//button[contains(.,'Delete') or contains(.,'Confirm')]");
		WebElement confirmBtn = waitUtils.waitForVisibility(confirmDeleteBtnBy);
		waitUtils.waitForClickable(confirmBtn);
		try {
			confirmBtn.click();
		} catch (Exception e) {
			clickUsingJS(confirmBtn);
		}

		ToastResponse toast = toastUtils.captureToast();
		toastUtils.waitForToastToDisappear();
		return toast;
	}

	/**
	 * Attempts to capture either an inline dialog validation error (role=alert / danger text) or a toast notification.
	 * Useful for duplicate validation assertions where frontends may render either inline errors or 409 error toasts.
	 */
	public ToastResponse captureValidationErrorOrToast(int timeoutSeconds) {
		By inlineErrBy = By.xpath("//div[@role='dialog']//*[@role='alert'] | //div[@role='dialog']//*[self::p or self::span][contains(@class,'danger') or contains(@class,'text-red') or contains(@style,'220, 38, 38') or contains(@style,'#DC2626') or contains(@style,'#dc2626')]");
		waitUtils.waitUntil(d -> {
			for (WebElement e : d.findElements(inlineErrBy)) {
				String txt = e.getText() == null ? "" : e.getText().trim();
				if (e.isDisplayed() && txt.length() > 2) return true;
			}
			return toastUtils.hasVisibleToast();
		}, timeoutSeconds);
		for (WebElement e : driver.findElements(inlineErrBy)) {
			String txt = e.getText() == null ? "" : e.getText().trim();
			if (e.isDisplayed() && txt.length() > 2) {
				try {
					if (toastUtils.hasVisibleToast()) {
						toastUtils.waitForToastToDisappear();
					}
				} catch (Exception ignored) {
				}
				return new ToastResponse("error", txt);
			}
		}
		ToastResponse resp = toastUtils.captureToast(3);
		try {
			toastUtils.waitForToastToDisappear();
		} catch (Exception ignored) {
		}
		return resp;
	}

	/**
	 * Closes an active Radix dialog cleanly via Cancel or Close button if still open.
	 */
	public void closeDialogIfOpen() {
		By closeBy = By.xpath("//div[@role='dialog']//button[normalize-space()='Cancel' or normalize-space()='Close' or @aria-label='Close']");
		List<WebElement> btns = driver.findElements(closeBy);
		for (WebElement b : btns) {
			if (b.isDisplayed()) {
				try {
					b.click();
				} catch (Exception e) {
					clickUsingJS(b);
				}
				try {
					waitUtils.waitUntil(d -> d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 3);
				} catch (Exception ignored) {
				}
				return;
			}
		}
	}

	/**
	 * Submits a duplicate master record creation inside the standard master modal and returns error/toast response.
	 */
	public ToastResponse attemptCreateDuplicateMaster(String existingName, String description) {
		By createBtnBy = By.xpath(
				"//button[normalize-space()='Create' or contains(@aria-label,'Create') or contains(normalize-space(),'Add Master') or (contains(normalize-space(),'Add') and not(contains(.,'User')))]");
		WebElement btn = waitUtils.waitForVisibility(createBtnBy);
		waitUtils.waitForClickable(btn);
		try {
			btn.click();
		} catch (Exception e) {
			clickUsingJS(btn);
		}
		waitUtils.waitUntil(d -> !d.findElements(By.xpath("//div[@role='dialog']")).isEmpty(), 5);
		By nameInputBy = By.xpath("//div[@role='dialog']//label[contains(.,'Name')]/..//input | //div[@role='dialog']//input[1]");
		clearAndType(waitUtils.waitForVisibility(nameInputBy), existingName);
		if (description != null && !description.isEmpty()) {
			List<WebElement> descInputs = driver.findElements(By.xpath("//div[@role='dialog']//label[contains(.,'Description')]/..//input | //div[@role='dialog']//input[2]"));
			if (!descInputs.isEmpty()) {
				clearAndType(descInputs.get(0), description);
			}
		}
		By saveBtnBy = By.xpath("//div[@role='dialog']//button[contains(normalize-space(),'Save') or normalize-space()='Save']");
		clickUsingJS(waitUtils.waitForVisibility(saveBtnBy));
		ToastResponse resp = captureValidationErrorOrToast(8);
		closeDialogIfOpen();
		return resp;
	}
}