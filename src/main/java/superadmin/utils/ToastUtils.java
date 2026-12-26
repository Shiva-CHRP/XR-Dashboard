package superadmin.utils;

import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ToastUtils {
	private final WebDriver driver;
	private final WaitUtils waitUtils;

	// Supports legacy Sonner (li[@data-sonner-toast]), Super Admin (.toast-card),
	// and Client Portal (.m-toast-card) custom toast implementations centrally.
	private static final By TOAST_LOCATOR = By.xpath(
			"//li[@data-sonner-toast] | //div[(contains(@class,'toast-card') or contains(@class,'m-toast-card')) and not(@data-leaving='true')]");

	public ToastUtils(WebDriver driver) {
		this.driver = driver;
		this.waitUtils = new WaitUtils(driver);
	}

	public ToastResponse captureToast() {
		return captureToast(10);
	}

	public ToastResponse captureToast(int timeoutSeconds) {
		for (int attempt = 0; attempt < 2; attempt++) {
			try {
				WebElement el = waitUtils.waitUntil(d -> {
					List<WebElement> found = d.findElements(TOAST_LOCATOR);
					for (WebElement w : found) {
						try {
							if (w.isDisplayed()) return w;
						} catch (StaleElementReferenceException ignored) {
						}
					}
					return null;
				}, timeoutSeconds);
				String type = resolveToastType(el);
				String message = extractToastMessage(el);
				return new ToastResponse(type, message);
			} catch (StaleElementReferenceException stale) {
				if (attempt == 1) {
					throw stale;
				}
			}
		}
		throw new IllegalStateException("Unable to capture toast notification.");
	}

	public boolean hasVisibleToast() {
		for (WebElement w : driver.findElements(TOAST_LOCATOR)) {
			try {
				if (w.isDisplayed()) {
					return true;
				}
			} catch (StaleElementReferenceException ignored) {
			}
		}
		return false;
	}

	public void waitForToastToDisappear() {
		try {
			waitUtils.waitUntil(d -> !hasVisibleToast(), 5);
		} catch (Exception ignored) {
		}
		if (hasVisibleToast()) {
			try {
				List<WebElement> closeBtns = driver.findElements(By.xpath(
						"//li[@data-sonner-toast]//button | //div[contains(@class,'toast-card') or contains(@class,'m-toast-card')]//button"));
				for (WebElement btn : closeBtns) {
					try {
						if (btn.isDisplayed()) {
							try {
								btn.click();
							} catch (StaleElementReferenceException ignored) {
							} catch (Exception e) {
								waitUtils.clickUsingJS(btn);
							}
						}
					} catch (StaleElementReferenceException ignored) {
					}
				}
			} catch (Exception ignored) {
			}
			try {
				waitUtils.waitUntil(d -> !hasVisibleToast(), 5);
			} catch (Exception ignored) {
			}
		}
	}

	private String resolveToastType(WebElement el) {
		String dataType = el.getAttribute("data-type");
		if (dataType != null && !dataType.trim().isEmpty()) {
			return dataType.trim().toLowerCase(Locale.ROOT);
		}
		String role = el.getAttribute("role");
		if ("alert".equalsIgnoreCase(role)) {
			return "error";
		}
		String style = el.getAttribute("style");
		if (style != null) {
			String s = style.toLowerCase(Locale.ROOT);
			if (s.contains("success") || s.contains("#16a34a") || s.contains("22, 163, 74")) {
				return "success";
			}
			if (s.contains("danger") || s.contains("#dc2626") || s.contains("220, 38, 38")) {
				return "error";
			}
			if (s.contains("warning") || s.contains("#b45309") || s.contains("180, 83, 9")) {
				return "warning";
			}
			if (s.contains("primary") || s.contains("#2563eb") || s.contains("37, 99, 235")) {
				return "info";
			}
		}
		List<WebElement> svgs = el.findElements(By.xpath(".//*[local-name()='svg']"));
		for (WebElement svg : svgs) {
			String cls = svg.getAttribute("class");
			if (cls == null) continue;
			String c = cls.toLowerCase(Locale.ROOT);
			if (c.contains("check-circle") || c.contains("circle-check")) return "success";
			if (c.contains("x-circle") || c.contains("circle-x")) return "error";
			if (c.contains("alert-triangle") || c.contains("triangle-alert")) return "warning";
		}
		return "info";
	}

	private String extractToastMessage(WebElement el) {
		List<WebElement> parts = el.findElements(By.xpath(".//*[contains(@class,'toast-title') or contains(@class,'toast-desc') or contains(@class,'font-semibold') or self::p]"));
		if (!parts.isEmpty()) {
			StringBuilder sb = new StringBuilder();
			for (WebElement p : parts) {
				String txt = p.getText();
				if (txt != null && !txt.trim().isEmpty()) {
					if (sb.length() > 0 && sb.indexOf(txt.trim()) == -1) {
						sb.append(" - ");
					}
					if (sb.indexOf(txt.trim()) == -1) {
						sb.append(txt.trim());
					}
				}
			}
			if (sb.length() > 0) {
				return sb.toString();
			}
		}
		return el.getText() != null ? el.getText().trim() : "";
	}
}
