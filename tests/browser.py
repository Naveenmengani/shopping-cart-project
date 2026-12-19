"""Run against a fresh local instance using Chrome and Python Playwright."""
from pathlib import Path
from playwright.sync_api import sync_playwright, expect
import os


def check(browser, width):
    page = browser.new_page(viewport={"width": width, "height": 900})
    errors = []
    page.on("pageerror", lambda error: errors.append(str(error)))
    page.set_default_timeout(10000)
    page.goto("http://127.0.0.1:8090/")
    page.locator("input[name=username]").fill("user")
    page.locator("input[name=password]").fill(os.environ["SPRING_SECURITY_USER_PASSWORD"])
    page.locator("button[type=submit]").click()
    if width == 1280:
        page.locator("#samples").click()
    expect(page.locator("article")).to_have_count(6)
    expect(page.locator("#total")).to_have_text("₹0.00")
    page.get_by_role("button", name="Add Pocket journal").click()
    page.get_by_role("button", name="Increase Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹299.00")
    page.reload()
    expect(page.locator("#total")).to_have_text("₹299.00")
    page.screenshot(path=f"previews/paperlane-{width}.png", full_page=True)
    page.get_by_role("button", name="Remove Pocket journal").click()
    expect(page.locator("#total")).to_have_text("₹0.00")
    page.locator("#search").fill("grid")
    expect(page.locator("article")).to_have_count(1)
    if width == 375:
        page.locator("#new").click()
        for field, value in {"name": "Notes", "category": "Paper", "brand": "Test",
                             "price": "21.50", "inventory": "0"}.items():
            page.locator(f"input[name={field}]").fill(value)
        page.get_by_role("button", name="Save product").click()
        expect(page.get_by_text("Sold out")).to_be_disabled()
    assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
    assert not errors, errors
    page.close()
    print(f"Browser checks passed at {width}px")


with sync_playwright() as pw:
    Path("previews").mkdir(exist_ok=True)
    chrome = pw.chromium.launch(channel="chrome")
    try:
        for width in (1280, 375):
            check(chrome, width)
    finally:
        chrome.close()
