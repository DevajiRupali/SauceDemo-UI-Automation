# SauceDemo – E-commerce UI Test Automation

[![Tests](https://github.com/DevajiRupali/SauceDemo-UI-Automation/actions/workflows/tests.yml/badge.svg)](https://github.com/DevajiRupali/SauceDemo-UI-Automation/actions/workflows/tests.yml)

UI automation framework for [SauceDemo](https://www.saucedemo.com) (public demo shop) built with
**Java 17 · Selenium 4 · TestNG · Maven · Page Object Model · Extent Reports · GitHub Actions**.

## What is covered (~40 test runs)

| Area | Scenarios |
|---|---|
| Login | valid login, 7-row Excel matrix (locked user, wrong/blank password, unknown user, case-sensitivity), dismiss error, logout, protected URL after logout, performance-glitch user |
| Products | 6 products with name+price, sort A-Z / Z-A / price low-high / high-low, detail page matches list, Reset App State |
| Cart | add one / many, badge count, button toggles, remove from products / cart, cart persists across pages, empty cart |
| Checkout | end-to-end order, **price maths** (item total = Σ prices, total = item total + 8% tax), required-field validation (Excel), cancel keeps cart |
| Known bugs | `problem_user` tests that are *expected to fail* – shows the suite catches real defects |

## Framework design

```
src/test/java/com/qa/saucedemo
 ├── base/       BaseTest – fresh browser per test (@Parameters browser for cross-browser)
 ├── driver/     DriverFactory – ThreadLocal WebDriver, Chrome/Edge/Firefox, headless
 ├── pages/      Page Objects + HeaderComponent (component object reused on every page)
 ├── tests/      LoginTest, InventoryTest, CartTest, CheckoutTest, ProblemUserTest
 ├── listeners/  TestListener (Extent + screenshot on failure), RetryTransformer
 ├── reports/    ExtentManager, ExtentLogger (every click/type logged as a step)
 └── utils/      ConfigReader (-D / env / file), ExcelReader, ScreenshotUtil
src/test/resources  config.properties · testdata/TestData.xlsx
```

- **Page Object Model + fluent navigation** – `cart.checkout().fillAndContinue(...).finish()`
- **Explicit waits only** – no `Thread.sleep`
- **Data-driven** – login matrix and checkout validation come from Excel
- **Groups** – `smoke`, `sanity`, `regression`, `knownbugs`
- **Reports** – `reports/SauceDemo_Report.html` with steps and embedded screenshots
- **CI** – GitHub Actions runs smoke on every push, regression nightly, report uploaded as artifact

## Suites

| File | Purpose |
|---|---|
| `smoke.xml` | login, catalogue, add to cart, one full purchase |
| `sanity.xml` | smoke + sorting, multi-item cart, price maths |
| `regression.xml` | everything |
| `parallel.xml` | regression, 4 classes in parallel |
| `crossbrowser.xml` | smoke on Chrome + Edge + Firefox |
| `knownbugs.xml` | deliberate-bug users (expected failures) |

## Run

```bash
mvn test                               # regression
mvn test -Dsuite=smoke.xml
mvn test -Dsuite=smoke.xml -Dheadless=true -Dbrowser=firefox
```
Eclipse: right-click a suite file → Run As → TestNG Suite.

## CI (GitHub Actions)

The workflow is in `ci/github-actions-tests.yml`. Before pushing, move it to `.github/workflows/tests.yml`
(GitHub only runs workflows from that folder). It runs smoke on every push/PR, regression nightly,
lets you pick a suite manually, and uploads the Extent report as a build artifact.
