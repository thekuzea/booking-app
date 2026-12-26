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

class TravelerAccountSteps {
  private Playwright playwright
  private Browser browser
  private BrowserContext browserContext
  private Page page
  private APIRequestContext api
  private String username
  private String password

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
}
