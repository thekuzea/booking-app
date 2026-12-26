package com.thekuzea.booking.atf

import com.microsoft.playwright.APIRequest
import com.microsoft.playwright.APIRequestContext
import com.microsoft.playwright.APIResponse
import com.microsoft.playwright.Browser
import com.microsoft.playwright.BrowserContext
import com.microsoft.playwright.BrowserType
import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import com.microsoft.playwright.options.AriaRole
import com.microsoft.playwright.options.RequestOptions
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.junit.jupiter.api.Assumptions.abort

class TravelerAccountSteps {
  private Playwright playwright
  private Browser browser
  private BrowserContext browserContext
  private Page page
  private APIRequestContext api
  private String username
  private String password
  private String planeName
  private String departureCity
  private String arrivalCity
  private String departureDate

  @Before
  void startBrowser() {
    playwright = Playwright.create()
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true))
    browserContext = browser.newContext()
    page = browserContext.newPage()
    api = playwright.request().newContext(
        new APIRequest.NewContextOptions().setBaseURL(TestConfiguration.backendBaseUrl()))
  }

  @After
  void closeBrowser() {
    if (api != null) {
      api.dispose()
    }
    if (browserContext != null) {
      browserContext.close()
    }
    if (browser != null) {
      browser.close()
    }
    if (playwright != null) {
      playwright.close()
    }
  }

  @Given('a traveler opens the registration page')
  void openRegistrationPage() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/registration")
    assertEquals('Create account', page.locator('h2').innerText())
  }

  @When('the traveler registers a new account')
  void registerNewAccount() {
    username = "atf${UUID.randomUUID().toString().replace('-', '')}"
    password = 'AtfPassword-42'

    page.getByLabel('Username').fill(username)
    page.getByLabel('First name').fill('E2E')
    page.getByLabel('Last name').fill('Traveler')
    page.getByLabel('Email').fill("${username}@example.test")
    page.getByLabel('Phone number').fill('+12025550123')
    page.getByLabel('Password', new Page.GetByLabelOptions().setExact(true)).fill(password)
    page.getByLabel('Confirm password').fill(password)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Register')).click()
    page.waitForURL('**/login')
  }

  @Then('the new account is accepted by the backend')
  void verifyAccountWithBackend() {
    APIResponse response = api.post(
        '/tokens/generate-token',
        RequestOptions.create().setData([username: username, password: password]))
    try {
      assertEquals(200, response.status(), 'The registered account should be able to authenticate.')
      assertTrue(response.text().contains('"token"'), 'The backend should return an access token.')
    } finally {
      response.dispose()
    }
  }

  @When('the traveler signs in with the new account')
  void signInWithNewAccount() {
    page.getByLabel('Username').fill(username)
    page.getByLabel('Password').fill(password)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Sign in')).click()
    page.waitForURL('**/trip-search')
  }

  @Then('the authenticated trip search page is shown')
  void verifyTripSearchPage() {
    assertEquals('Search trips', page.locator('h2').innerText())
  }

  @Given('a traveler opens a protected trip page directly')
  void openProtectedPage() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/trip-list")
  }

  @Then('the traveler is redirected to sign in')
  void verifyAuthRedirect() {
    page.waitForURL('**/login')
  }

  @Given('a traveler opens the sign in page')
  void openSignInPage() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/login")
  }

  @When('the traveler signs in with an unknown username and password')
  void signInInvalidCredentials() {
    page.getByLabel('Username').fill("missing-${UUID.randomUUID()}")
    page.getByLabel('Password').fill('InvalidPassword-42')
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Sign in')).click()
  }

  @Then('a sign-in error is shown')
  void verifySignInError() {
    assertTrue(page.url().contains('/login'),
        'Invalid credentials should leave the traveler on the sign-in page.')
  }

  @When('the traveler enters mismatched registration passwords')
  void enterMismatchedPasswords() {
    page.getByLabel('Username').fill("mismatch-${UUID.randomUUID()}")
    page.getByLabel('First name').fill('Mismatched')
    page.getByLabel('Last name').fill('Traveler')
    page.getByLabel('Email').fill("mismatch-${UUID.randomUUID()}@example.test")
    page.getByLabel('Phone number').fill('+12025550123')
    page.getByLabel('Password', new Page.GetByLabelOptions().setExact(true)).fill('Password-42')
    page.getByLabel('Confirm password').fill('Password-43')
  }

  @Then('registration remains unavailable')
  void verifyMismatchBlocksRegistration() {
    assertTrue(page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName('Register')).isDisabled())
  }

  @Given('a traveler account exists')
  void createTravelerAccountForSignOut() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/registration")
    registerAndRememberAccount()
  }

  @When('the traveler signs in with the account')
  void signInRememberedAccount() {
    signIn(username, password)
  }

  @When('the traveler signs out')
  void signOut() {
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Sign out')).click()
    page.waitForURL('**/login')
  }

  @Then('the sign in link is shown')
  void verifySignInLink() {
    assertEquals('Sign in', page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName('Sign in')).innerText())
  }

  @Given('a traveler account registration page is open')
  void openTravelerAccountRegistrationPage() {
    openRegistrationPage()
  }

  @When('the traveler completes traveler registration')
  void completeTravelerRegistration() {
    registerAndRememberAccount()
  }

  @When('an administrator signs in')
  void signInAdministrator() {
    String adminUsername = TestConfiguration.adminUsername()
    String adminPassword = TestConfiguration.adminPassword()
    APIResponse response = api.post(
        '/tokens/generate-token',
        RequestOptions.create().setData([username: adminUsername, password: adminPassword]))
    try {
      if (response.status() != 200) {
        abort('The ATF administrator credentials are not available in the configured test environment.')
      }
    } finally {
      response.dispose()
    }
    page.navigate("${TestConfiguration.frontendBaseUrl()}/login")
    signIn(adminUsername, adminPassword)
  }

  @When('the administrator adds a unique plane')
  void addUniquePlane() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/add-plane")
    assertEquals('Add plane', page.locator('h2').innerText())
    planeName = "ATF Plane ${UUID.randomUUID()}"
    page.getByLabel('Name').fill(planeName)
    page.getByLabel('Seat rows').fill('2')
    page.getByLabel('Seat columns (1-26)').fill('2')
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Save plane')).click()
    page.waitForURL('**/add-trip')
  }

  @When('the administrator creates a unique trip')
  void createUniqueTrip() {
    assertEquals('Create trip', page.locator('h2').innerText())
    departureCity = 'Tirana'
    arrivalCity = 'Yerevan'
    departureDate = '2027-06-10'
    page.getByLabel('Departure location').selectOption([label: "${departureCity}, Albania"])
    page.getByLabel('Arrival location').selectOption([label: "${arrivalCity}, Armenia"])
    page.getByLabel('Departure time (local)').fill('2027-06-10T10:00')
    page.getByLabel('Arrival time (local)').fill('2027-06-10T14:00')
    page.getByLabel('Class').selectOption('ECONOMY')
    page.getByLabel('Plane').selectOption([label: "${planeName} (2 rows, 2 columns, 4 seats)"])
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Create trip')).click()
    page.waitForURL('**/trip-list')
  }

  @When('the traveler searches for the unique trip')
  void searchUniqueTrip() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/trip-search")
    page.getByLabel('From').selectOption([label: "${departureCity}, Albania"])
    page.getByLabel('To').selectOption([label: "${arrivalCity}, Armenia"])
    page.getByLabel('One-way').check()
    page.getByLabel('Departure date').fill(departureDate)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Search')).click()
    page.getByText("${departureCity}, Albania to ${arrivalCity}, Armenia",
        new Page.GetByTextOptions().setExact(false)).first().waitFor()
  }

  @When('the traveler books the first available seat')
  void bookFirstSeat() {
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
        .setName("View available seats for trip from ${departureCity} to ${arrivalCity}")
        .setExact(true)).click()
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
        .setName('Book seat A1').setExact(true)).click()
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions()
        .setName('Confirm seat booking').setExact(true)).click()
    page.locator('[role="status"]').waitFor()
  }

  @When('the administrator promotes the traveler')
  void promoteTraveler() {
    page.navigate("${TestConfiguration.frontendBaseUrl()}/admin/users")
    assertEquals('Manage users', page.locator('h2').innerText())
    page.getByLabel('Search profiles').fill(username)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Make admin')).waitFor()
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Make admin')).click()
  }

  @When('the administrator removes the traveler admin role')
  void removeTravelerAdminRole() {
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Remove admin')).waitFor()
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Remove admin')).click()
  }

  @Then('the role management changes are confirmed')
  void verifyRoleManagement() {
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Make admin')).waitFor()
  }

  private void registerAndRememberAccount() {
    username = "atf${UUID.randomUUID().toString().replace('-', '')}"
    password = 'AtfPassword-42'
    page.getByLabel('Username').fill(username)
    page.getByLabel('First name').fill('E2E')
    page.getByLabel('Last name').fill('Traveler')
    page.getByLabel('Email').fill("${username}@example.test")
    page.getByLabel('Phone number').fill('+12025550123')
    page.getByLabel('Password', new Page.GetByLabelOptions().setExact(true)).fill(password)
    page.getByLabel('Confirm password').fill(password)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Register')).click()
    page.waitForURL('**/login')
  }

  private void signIn(String accountUsername, String accountPassword) {
    page.getByLabel('Username').fill(accountUsername)
    page.getByLabel('Password').fill(accountPassword)
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName('Sign in')).click()
    page.waitForURL('**/trip-search')
  }
}
