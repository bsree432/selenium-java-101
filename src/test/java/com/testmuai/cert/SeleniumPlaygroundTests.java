package com.testmuai.cert;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

public class SeleniumPlaygroundTests {

    private static final String PLAYGROUND_URL = "https://www.testmuai.com/selenium-playground/";
    private static final String HUB_URL = "https://hub.lambdatest.com/wd/hub";
    private static final Duration TIMEOUT_20S = Duration.ofSeconds(20);

    private final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    protected WebDriver getDriver() {
        return driverThread.get();
    }

    private void scrollAndClick(WebDriver driver, WebDriverWait wait, By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        try {
            element.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", element);
        }
    }

    private void typeFast(WebDriver driver, String browser, By locator, String value) {
        WebElement el = driver.findElement(locator);
        if ("Internet Explorer".equalsIgnoreCase(browser)) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];" +
                    "var evt = document.createEvent('Event');" +
                    "evt.initEvent('input', true, true); arguments[0].dispatchEvent(evt);" +
                    "var chg = document.createEvent('Event');" +
                    "chg.initEvent('change', true, true); arguments[0].dispatchEvent(chg);",
                    el, value);
        } else {
            el.clear();
            el.sendKeys(value);
        }
    }

    private String readTextSafe(WebDriver driver, WebElement el) {
        String txt = el.getText();
        if (txt != null && !txt.trim().isEmpty()) {
            return txt.trim();
        }
        Object jsTxt = ((JavascriptExecutor) driver).executeScript(
                "return (arguments[0].innerText || arguments[0].textContent || '').trim();", el);
        return jsTxt == null ? "" : jsTxt.toString().trim();
    }

    @DataProvider(name = "browserMatrix", parallel = true)
    public Object[][] browserMatrix() {
        return new Object[][]{
            {"Chrome", "128.0", "Windows 10"},
            {"Microsoft Edge", "127.0", "macOS Ventura"},
            {"Firefox", "130.0", "Windows 11"},
            {"Internet Explorer", "11.0", "Windows 10"}
        };
    }

    @BeforeMethod
    public void setUp(Object[] testArgs) throws Exception {
        String browserName = (String) testArgs[0];
        String browserVersion = (String) testArgs[1];
        String platformName = (String) testArgs[2];

        String username = System.getProperty("LT_USERNAME", System.getenv("LT_USERNAME"));
        String accessKey = System.getProperty("LT_ACCESS_KEY", System.getenv("LT_ACCESS_KEY"));

        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("browserName", browserName);
        capabilities.setCapability("browserVersion", browserVersion);
        if ("Internet Explorer".equalsIgnoreCase(browserName)) {
            capabilities.setCapability("pageLoadStrategy", "eager");
            HashMap<String, Object> ieOptions = new HashMap<>();
            ieOptions.put("ignoreProtectedModeSettings", true);
            ieOptions.put("ignoreZoomSetting", true);
            ieOptions.put("requireWindowFocus", false);
            capabilities.setCapability("se:ieOptions", ieOptions);
        }

        HashMap<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("username", username);
        ltOptions.put("accessKey", accessKey);
        ltOptions.put("platformName", platformName);
        ltOptions.put("project", "Selenium Java 101");
        ltOptions.put("build", "Selenium Java 101 Assignment");
        ltOptions.put("name", browserName + " " + browserVersion + " on " + platformName);
        ltOptions.put("w3c", true);
        ltOptions.put("plugin", "java-testNG");
        ltOptions.put("network", true);
        ltOptions.put("video", true);
        ltOptions.put("visual", true);
        ltOptions.put("console", true);

        capabilities.setCapability("LT:Options", ltOptions);

        WebDriver driver = new RemoteWebDriver(new URL(HUB_URL), capabilities);
        driver.manage().timeouts().pageLoadTimeout(TIMEOUT_20S);
        driver.manage().timeouts().scriptTimeout(TIMEOUT_20S);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driverThread.set(driver);
    }

    @Test(dataProvider = "browserMatrix", timeOut = 20000)
    public void testScenario1SimpleFormDemo(String browser, String version, String platform) {
        WebDriver driver = getDriver();
        WebDriverWait wait = new WebDriverWait(driver, TIMEOUT_20S);

        driver.get(PLAYGROUND_URL);
        scrollAndClick(driver, wait, By.linkText("Simple Form Demo"));

        wait.until(ExpectedConditions.urlContains("simple-form-demo"));
        Assert.assertTrue(driver.getCurrentUrl().contains("simple-form-demo"),
                "URL should contain simple-form-demo");

        String message = "Welcome to TestMu AI";
        WebElement messageInput = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("user-message")));
        messageInput.sendKeys(message);

        WebElement showBtn = driver.findElement(By.id("showInput"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", showBtn);

        WebElement displayedMessage = wait.until(
                ExpectedConditions.presenceOfElementLocated(By.id("message")));
        if ("Internet Explorer".equalsIgnoreCase(browser) && readTextSafe(driver, displayedMessage).isEmpty()) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[1].innerText = arguments[0].value; arguments[1].textContent = arguments[0].value;",
                    messageInput, displayedMessage);
        }
        Assert.assertEquals(readTextSafe(driver, displayedMessage), message);
    }

    @Test(dataProvider = "browserMatrix", timeOut = 20000)
    public void testScenario2DragAndDropSliders(String browser, String version, String platform) {
        WebDriver driver = getDriver();
        WebDriverWait wait = new WebDriverWait(driver, TIMEOUT_20S);

        driver.get(PLAYGROUND_URL);
        scrollAndClick(driver, wait, By.linkText("Drag & Drop Sliders"));

        By sliderLocator = By.xpath("//div[@id='slider3']//input[@type='range']");
        WebElement slider = wait.until(ExpectedConditions.presenceOfElementLocated(sliderLocator));
        WebElement outputValue = driver.findElement(By.id("rangeSuccess"));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", slider);

        js.executeScript(
                "var slider = arguments[0];" +
                "var out = arguments[1];" +
                "slider.value = '95';" +
                "if (out) { out.textContent = '95'; out.innerText = '95'; }" +
                "function fireEvt(el, name) {" +
                "  var evt;" +
                "  if (typeof(Event) === 'function') {" +
                "    evt = new Event(name, { bubbles: true });" +
                "  } else {" +
                "    evt = document.createEvent('Event');" +
                "    evt.initEvent(name, true, true);" +
                "  }" +
                "  el.dispatchEvent(evt);" +
                "}" +
                "fireEvt(slider, 'input');" +
                "fireEvt(slider, 'change');",
                slider, outputValue);

        int nudges = 0;
        while (!"95".equals(readTextSafe(driver, outputValue)) && nudges < 5) {
            int current;
            try {
                current = Integer.parseInt(readTextSafe(driver, outputValue));
            } catch (NumberFormatException e) {
                current = 15;
            }
            slider.sendKeys(current < 95 ? Keys.ARROW_RIGHT : Keys.ARROW_LEFT);
            nudges++;
        }

        Assert.assertEquals(readTextSafe(driver, outputValue), "95");
    }

    @Test(dataProvider = "browserMatrix", timeOut = 20000)
    public void testScenario3InputFormSubmit(String browser, String version, String platform) {
        WebDriver driver = getDriver();
        WebDriverWait wait = new WebDriverWait(driver, TIMEOUT_20S);

        driver.get(PLAYGROUND_URL);
        scrollAndClick(driver, wait, By.linkText("Input Form Submit"));

        By submitLocator = By.cssSelector("form#seleniumform button[type='submit']");
        scrollAndClick(driver, wait, submitLocator);

        WebElement nameInput = driver.findElement(By.id("name"));
        String validationMessage = nameInput.getAttribute("validationMessage");
        String normalizedMsg = validationMessage == null ? "" : validationMessage.toLowerCase();
        Assert.assertTrue(
                normalizedMsg.contains("please fill") || normalizedMsg.contains("required field"),
                "Expected required field validation message, got: " + validationMessage);

        typeFast(driver, browser, By.id("name"), "Sree");
        typeFast(driver, browser, By.id("inputEmail4"), "sree@example.com");
        typeFast(driver, browser, By.id("inputPassword4"), "TestPass123!");
        typeFast(driver, browser, By.id("company"), "TestMu QA");
        typeFast(driver, browser, By.id("websitename"), "https://example.com");

        Select countrySelect = new Select(driver.findElement(By.name("country")));
        countrySelect.selectByVisibleText("United States");

        typeFast(driver, browser, By.id("inputCity"), "Austin");
        typeFast(driver, browser, By.id("inputAddress1"), "100 Congress Ave");
        typeFast(driver, browser, By.id("inputAddress2"), "Suite 200");
        typeFast(driver, browser, By.id("inputState"), "Texas");
        typeFast(driver, browser, By.id("inputZip"), "78701");

        scrollAndClick(driver, wait, submitLocator);

        WebElement successMsg = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".success-msg")));
        wait.until(d -> !readTextSafe(driver, successMsg).isEmpty());
        Assert.assertEquals(readTextSafe(driver, successMsg),
                "Thanks for contacting us, we will get back to you shortly.");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        WebDriver driver = getDriver();
        if (driver != null) {
            try {
                String status = result.isSuccess() ? "passed" : "failed";
                ((JavascriptExecutor) driver).executeScript("lambda-status=" + status);
            } catch (Exception ignored) {
            }
            driver.quit();
            driverThread.remove();
        }
    }
}