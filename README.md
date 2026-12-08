# Selenium Java 101 Assignment

Automated cross-browser UI test suite built with **Java 17**, **Selenium 4**, and **TestNG**, executed in parallel on the **TestMu AI (LambdaTest) Cloud Grid**.

## Project Structure

```text
selenium-java-101/
├── pom.xml
├── testng.xml
└── src/
    └── test/
        └── java/
            └── com/testmuai/cert/
                └── SeleniumPlaygroundTests.java
```

## Automated Test Scenarios

All scenarios run against `https://www.testmuai.com/selenium-playground/`:

1. **Simple Form Demo (`testScenario1_SimpleFormDemo`)**
   - Navigates to **Simple Form Demo** and verifies the URL contains `simple-form-demo`.
   - Enters `"Welcome to TestMu AI"` into the message input field, clicks **Get Checked Value**, and asserts the displayed message matches.
2. **Drag & Drop Sliders (`testScenario2_DragAndDropSliders`)**
   - Navigates to **Drag & Drop Sliders**.
   - Drags the `"Default value 15"` slider to `95` and verifies the range indicator updates to `95`.
3. **Input Form Submit (`testScenario3_InputFormSubmit`)**
   - Navigates to **Input Form Submit** and submits the empty form to validate the browser's `"Please fill in this field."` validation message.
   - Populates all required fields, selects `"United States"` from the Country dropdown by visible text, submits the form, and verifies the confirmation message: `"Thanks for contacting us, we will get back to you shortly."`

## Cross-Browser & OS Test Matrix

Each scenario is data-driven via TestNG `@DataProvider` across 4 browser/OS combinations (12 total parallel executions):

| Browser | Version | Operating System |
| :--- | :--- | :--- |
| Chrome | 128.0 | Windows 10 |
| Microsoft Edge | 127.0 | macOS Ventura |
| Firefox | 130.0 | Windows 11 |
| Internet Explorer | 11.0 | Windows 10 |

## Prerequisites & Execution

1. **Java 17+** and **Apache Maven** installed.
2. Configure your TestMu AI (LambdaTest) credentials as environment variables:
   ```powershell
   $env:LT_USERNAME="your_username"
   $env:LT_ACCESS_KEY="your_access_key"
   ```
3. Run the TestNG suite via Maven:
   ```powershell
   mvn clean test
   ```
