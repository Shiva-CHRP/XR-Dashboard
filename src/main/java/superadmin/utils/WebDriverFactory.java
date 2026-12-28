package superadmin.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

import io.github.bonigarcia.wdm.WebDriverManager;
import superadmin.selenium.listeners.SeleniumListener;

public class WebDriverFactory {
	private static ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    public WebDriver initializeDriver() throws IOException {

        Properties prop = new Properties();

        String path = System.getProperty("user.dir")
                + "/src/main/resources/GlobalData.properties";

        FileInputStream fis = new FileInputStream(path);

        prop.load(fis);

        String sysBrowser = System.getProperty("browser");
        String browserName = (sysBrowser != null && !sysBrowser.trim().isEmpty()) ? sysBrowser : ConfigReader.getBrowser();
        String headless = System.getProperty("headless");
        boolean isHeadless = (headless != null && headless.equalsIgnoreCase("true"));

        if (browserName.equalsIgnoreCase("firefox")) {
            try {
                WebDriverManager.firefoxdriver().setup();
            } catch (Exception e) {
                System.out.println("WebDriverManager Firefox fallback to Selenium Manager: " + e.getMessage());
            }
            FirefoxOptions options = new FirefoxOptions();
            // Automatically allow geolocation in Firefox
            options.addPreference("geo.enabled", true);
            options.addPreference("geo.prompt.testing", true);
            options.addPreference("geo.prompt.testing.allow", true);
            if (isHeadless) {
                options.addArguments("-headless");
            }
            driver.set(new FirefoxDriver(options));
        } else if (browserName.equalsIgnoreCase("edge")) {
            try {
                WebDriverManager.edgedriver().setup();
            } catch (Exception e) {
                System.out.println("WebDriverManager Edge fallback to Selenium Manager: " + e.getMessage());
            }
            EdgeOptions options = new EdgeOptions();
            configureChromeOptions(options, isHeadless);
            EdgeDriver edgeDriver = new EdgeDriver(options);
            configureChromiumGeolocation(edgeDriver);
            driver.set(edgeDriver);
        } else {
            try {
                WebDriverManager.chromedriver().setup();
            } catch (Exception e) {
                System.out.println("WebDriverManager Chrome fallback to Selenium Manager: " + e.getMessage());
            }
            ChromeOptions options = new ChromeOptions();
            configureChromeOptions(options, isHeadless);
            ChromeDriver chromeDriver = new ChromeDriver(options);
            configureChromiumGeolocation(chromeDriver);
            driver.set(chromeDriver);
        }
        SeleniumListener listener = new SeleniumListener();
        EventFiringDecorator<WebDriver> decorator =
                new EventFiringDecorator<>(listener);
        
        WebDriver decoratedDriver = decorator.decorate(driver.get());
        driver.set(decoratedDriver);
       
        if (!isHeadless) {
            try {
                getDriver().manage().window().maximize();
            } catch (Exception ignored) {}
        }

        getDriver().manage().timeouts()
                .implicitlyWait(Duration.ofMillis(500));
        return decoratedDriver;
        //return decorator.decorate(driver.get());
        //return getDriver();
    }

    private static void configureChromeOptions(org.openqa.selenium.chromium.ChromiumOptions<?> options, boolean isHeadless) {
        options.addArguments("--remote-allow-origins=*");
        // Suppress Chrome password manager & leak detection native bubbles that steal Windows CDP input focus post-login
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--disable-features=PasswordLeakDetection");
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.geolocation", 1);
        prefs.put("profile.default_content_setting_values.notifications", 1);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);

        if (isHeadless) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
        }
    }

    private static void configureChromiumGeolocation(ChromiumDriver chromiumDriver) {
        try {
            List<String> permissions = List.of("geolocation", "notifications");
            for (String origin : ConfigReader.getConfiguredOrigins()) {
                Map<String, Object> grantParams = new HashMap<>();
                grantParams.put("origin", origin);
                grantParams.put("permissions", permissions);
                chromiumDriver.executeCdpCommand("Browser.grantPermissions", grantParams);
            }
        } catch (Exception e) {
            System.out.println("CDP Browser.grantPermissions warning: " + e.getMessage());
        }
        try {
            Map<String, Object> geoParams = new HashMap<>();
            geoParams.put("latitude", ConfigReader.getGeoLatitude());
            geoParams.put("longitude", ConfigReader.getGeoLongitude());
            geoParams.put("accuracy", ConfigReader.getGeoAccuracy());
            chromiumDriver.executeCdpCommand("Emulation.setGeolocationOverride", geoParams);
        } catch (Exception e) {
            System.out.println("CDP Emulation.setGeolocationOverride warning: " + e.getMessage());
        }
    }

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void quitDriver() {
        quitDriver(driver.get());
    }

    public static void quitDriver(WebDriver targetDriver) {
        if (targetDriver != null) {
            try {
                targetDriver.quit();
            } finally {
                if (driver.get() == targetDriver) {
                    driver.remove();
                }
            }
        } else if (driver.get() != null) {
            try {
                driver.get().quit();
            } finally {
                driver.remove();
            }
        }
    }
}
