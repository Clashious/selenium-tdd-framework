# Selenium TDD Framework

A complete Test-Driven Development framework built with
Selenium WebDriver 4, TestNG, and Maven for automated
testing of [SauceDemo](https://www.saucedemo.com).

## Tech Stack

| Tool              | Version  | Purpose                    |
|-------------------|----------|----------------------------|
| Java              | 17       | Programming language       |
| Selenium WebDriver| 4.18.1   | Browser automation         |
| TestNG            | 7.9.0    | Test framework             |
| Maven             | 3.9.x    | Build & dependency mgmt    |
| WebDriverManager  | 5.7.0    | Auto driver management     |
| GitHub Actions    | -        | CI/CD pipeline             |

## Project Structuresrc/
├── main/java/com/saucedemo/
│   ├── pages/          # Page Object Model classes
│   ├── utils/          # ConfigReader utility
│   └── testdata/       # Test data constants
└── test/java/com/saucedemo/
├── utils/          # BaseTest (WebDriver setup)
└── tests/          # TestNG test classes## Test Scenarios

### Login Tests (8 cases)
- Valid login redirects to Products page
- Invalid username shows error
- Invalid password shows error
- Empty username shows validation error
- Empty password shows validation error
- Locked out user shows specific error
- Login page title verification
- Logout redirects to login page

### Product & Cart Tests (9 cases)
- Products page title verification
- Products are displayed
- Specific products exist in catalogue
- Add one item updates cart badge to 1
- Add two items updates cart badge to 2
- Cart page title after navigation
- Added product appears in cart
- Two products appear in cart
- Cart item count matches products added

## How to Run

```bash
# Run full test suite
mvn clean test

# Run only login tests
mvn clean test -Dtest=LoginTest

# Run smoke tests only
mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng-smoke.xml
```

## CI/CD

This project uses GitHub Actions for continuous integration.
Pipeline runs automatically on every push to main branch.
Test reports are available as pipeline artifacts.

## Author
Abhishek